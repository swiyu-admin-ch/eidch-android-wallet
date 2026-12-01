package ch.admin.foitt.wallet.platform.credentialStatus.domain.usecase.implementation

import ch.admin.foitt.didResolver.domain.DidResolverHelper
import ch.admin.foitt.openid4vc.domain.model.jwt.JwtError
import ch.admin.foitt.openid4vc.domain.usecase.jwt.ValidateJwt
import ch.admin.foitt.wallet.platform.actorEnvironment.domain.model.ActorEnvironment
import ch.admin.foitt.wallet.platform.actorEnvironment.domain.usecase.GetActorEnvironment
import ch.admin.foitt.wallet.platform.credentialStatus.domain.model.CredentialStatusError
import ch.admin.foitt.wallet.platform.credentialStatus.domain.model.TokenStatusList
import ch.admin.foitt.wallet.platform.credentialStatus.domain.model.TokenStatusListResponse
import ch.admin.foitt.wallet.platform.credentialStatus.domain.usecase.ValidateTokenStatusList
import ch.admin.foitt.wallet.util.SafeJsonTestInstance.safeJson
import ch.admin.foitt.wallet.util.assertErrorType
import ch.admin.foitt.wallet.util.assertOk
import com.github.michaelbull.result.Err
import com.github.michaelbull.result.Ok
import io.mockk.MockKAnnotations
import io.mockk.coEvery
import io.mockk.every
import io.mockk.impl.annotations.MockK
import io.mockk.unmockkAll
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.SerializationException
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertInstanceOf
import java.text.ParseException

class ValidateTokenStatusListImplTest {
    @MockK
    private lateinit var mockValidateJwt: ValidateJwt

    @MockK
    private lateinit var mockDidResolverHelper: DidResolverHelper

    @MockK
    private lateinit var mockGetActorEnvironment: GetActorEnvironment

    private lateinit var useCase: ValidateTokenStatusList

    @BeforeEach
    fun setup() {
        MockKAnnotations.init(this)

        useCase = ValidateTokenStatusListImpl(
            validateJwt = mockValidateJwt,
            didResolverHelper = mockDidResolverHelper,
            getActorEnvironment = mockGetActorEnvironment,
            safeJson = safeJson,
        )

        coEvery { mockValidateJwt(any()) } returns Ok(Unit)
        every { mockDidResolverHelper.getDidStringFromAbsoluteKeyId(KEY_ID) } returns Ok(ISSUER)
        coEvery { mockGetActorEnvironment(ISSUER) } returns ActorEnvironment.PRODUCTION
    }

    @AfterEach
    fun tearDown() {
        unmockkAll()
    }

    @Test
    fun `Validating token status list which is valid returns response`(): Unit = runTest {
        val result = useCase(ISSUER, JWT, SUBJECT).assertOk()
        assertEquals(tokenResponse, result)
    }

    @Test
    fun `Validating token status list which is not a JWT returns error`(): Unit = runTest {
        val result = useCase(ISSUER, "invalidJwt", SUBJECT)

        val error = result.assertErrorType(CredentialStatusError.General::class)
        assertInstanceOf<ParseException>(error.errorOccurrence.throwable)
    }

    @Test
    fun `Validating token status list maps jwt validation error`(): Unit = runTest {
        coEvery { mockValidateJwt(any()) } returns Err(JwtError.createExpiredError())

        useCase(ISSUER, JWT, SUBJECT).assertErrorType(CredentialStatusError.InvalidJwt::class)
    }

    @Test
    fun `Validating token status list with missing keyId returns error`(): Unit = runTest {
        useCase(ISSUER, JWT_WITHOUT_KEY_ID, SUBJECT).assertErrorType(CredentialStatusError.InvalidJwt::class)
    }

    @Test
    fun `Validating token status list maps errors from did resolver`(): Unit = runTest {
        val exception = IllegalStateException("did error")
        every {
            mockDidResolverHelper.getDidStringFromAbsoluteKeyId(KEY_ID)
        } returns Err(exception)

        val result = useCase(ISSUER, JWT, SUBJECT)

        val error = result.assertErrorType(CredentialStatusError.General::class)
        assertInstanceOf<IllegalStateException>(error.errorOccurrence.throwable)
    }

    @Test
    fun `Validating token status list with wrong type returns error`(): Unit = runTest {
        useCase(ISSUER, JWT_WITH_WRONG_TYPE, SUBJECT).assertErrorType(CredentialStatusError.InvalidJwt::class)
    }

    @Test
    fun `Validating token status list with missing iat returns error`(): Unit = runTest {
        useCase(ISSUER, JWT_WITHOUT_IAT, SUBJECT).assertErrorType(CredentialStatusError.InvalidJwt::class)
    }

    @Test
    fun `Validating token status list with missing subject returns error`(): Unit = runTest {
        useCase(ISSUER, JWT_WITHOUT_SUBJECT, SUBJECT).assertErrorType(CredentialStatusError.InvalidJwt::class)
    }

    @Test
    fun `Validating token status list with wrong subject returns error`(): Unit = runTest {
        useCase(ISSUER, JWT, "https://other.example.com/statuslist").assertErrorType(CredentialStatusError.InvalidJwt::class)
    }

    @Test
    fun `Validating token status list where actor is not in registries returns an error`() = runTest {
        coEvery { mockGetActorEnvironment(ISSUER) } returns ActorEnvironment.EXTERNAL

        useCase(ISSUER, JWT, SUBJECT).assertErrorType(CredentialStatusError.UnknownRegistry::class)
    }

    @Test
    fun `Validating token status list with wrong issuer returns error`(): Unit = runTest {
        useCase("otherIssuer", JWT, SUBJECT).assertErrorType(CredentialStatusError.InvalidJwt::class)
    }

    @Test
    fun `Validating token status list with wrong trust statement issuer returns error`(): Unit = runTest {
        every {
            mockDidResolverHelper.getDidStringFromAbsoluteKeyId(KEY_ID)
        } returns Ok("otherIssuer")
        coEvery { mockGetActorEnvironment("otherIssuer") } returns ActorEnvironment.PRODUCTION

        useCase(ISSUER, JWT, SUBJECT).assertErrorType(CredentialStatusError.InvalidJwt::class)
    }

    @Test
    fun `Validating token status list with invalid payload returns error`(): Unit = runTest {
        val result = useCase(ISSUER, JWT_WITHOUT_BITS, SUBJECT)

        val error = result.assertErrorType(CredentialStatusError.General::class)
        assertInstanceOf<SerializationException>(error.errorOccurrence.throwable)
    }

    @OptIn(ExperimentalSerializationApi::class)
    @Test
    fun `Validating token status list with missing status_list returns error`(): Unit = runTest {
        val result = useCase(ISSUER, JWT_WITHOUT_STATUS_LIST, SUBJECT)

        val error = result.assertErrorType(CredentialStatusError.General::class)
        assertInstanceOf<SerializationException>(error.errorOccurrence.throwable)
    }

    private companion object {
        const val ISSUER = "issuerDid"
        const val KEY_ID = "$ISSUER#key-01"
        const val SUBJECT = "https://trust-reg.trust-infra.swiyu.admin.ch/api/v1/statuslist/1"
        val statusList = TokenStatusList(bits = 2, lst = "lst")
        val tokenResponse = TokenStatusListResponse(timeToLive = 43200, statusList = statusList)
        const val JWT =
            "eyJhbGciOiJFUzI1NiIsImtpZCI6Imlzc3VlckRpZCNrZXktMDEiLCJ0eXAiOiJzdGF0dXNsaXN0K2p3dCJ9.eyJleHAiOjIyOTE3MjAxNzAsImlhdCI6MTY4NjkyMDE3MCwic3RhdHVzX2xpc3QiOnsiYml0cyI6MiwibHN0IjoibHN0In0sInN1YiI6Imh0dHBzOi8vdHJ1c3QtcmVnLnRydXN0LWluZnJhLnN3aXl1LmFkbWluLmNoL2FwaS92MS9zdGF0dXNsaXN0LzEiLCJ0dGwiOjQzMjAwfQ.gXrlWbVZP9kVov0codVUcS1cfs5x47CMrmjd3iG491k4YLSFCBUL6q5StysHp7WKX27HHFtfxiX-uHxAbGvXug"
        const val JWT_WITHOUT_KEY_ID =
            "eyJhbGciOiJFUzI1NiIsInR5cCI6InN0YXR1c2xpc3Qrand0In0.eyJleHAiOjIyOTE3MjAxNzAsImlhdCI6MTY4NjkyMDE3MCwic3RhdHVzX2xpc3QiOnsiYml0cyI6MiwibHN0IjoibHN0In0sInN1YiI6Imh0dHBzOi8vdHJ1c3QtcmVnLnRydXN0LWluZnJhLnN3aXl1LmFkbWluLmNoL2FwaS92MS9zdGF0dXNsaXN0LzEiLCJ0dGwiOjQzMjAwfQ.m1fT8QSg23X4z-DQCSfXGfpogsb1eC4MymKdiBvSaZr6yFm49_niL2GON6qWOGDPKrOFMfQ4HMcW--eTY7iLNA"
        const val JWT_WITHOUT_BITS =
            "eyJhbGciOiJFUzI1NiIsImtpZCI6Imlzc3VlckRpZCNrZXktMDEiLCJ0eXAiOiJzdGF0dXNsaXN0K2p3dCJ9.eyJleHAiOjIyOTE3MjAxNzAsImlhdCI6MTY4NjkyMDE3MCwic3RhdHVzX2xpc3QiOnsibHN0IjoibHN0In0sInN1YiI6Imh0dHBzOi8vdHJ1c3QtcmVnLnRydXN0LWluZnJhLnN3aXl1LmFkbWluLmNoL2FwaS92MS9zdGF0dXNsaXN0LzEiLCJ0dGwiOjQzMjAwfQ.gr4WYIWLjukT7yLoKOk4qIvWUNhzZAEZwV8ZmKpfMdZ98xOivqgYGT_Rlg1Lc57wQMtVyC7oHVoEpHwgrp6idA"
        const val JWT_WITHOUT_SUBJECT =
            "eyJhbGciOiJFUzI1NiIsImtpZCI6Imlzc3VlckRpZCNrZXktMDEiLCJ0eXAiOiJzdGF0dXNsaXN0K2p3dCJ9.eyJleHAiOjIyOTE3MjAxNzAsImlhdCI6MTY4NjkyMDE3MCwic3RhdHVzX2xpc3QiOnsiYml0cyI6MiwibHN0IjoibHN0In0sInR0bCI6NDMyMDB9.t9nMIvOEDYP51sXO4NOYGZB5v5oe9aAFRmMylk7VFjOl4xHqAwQyY2K3GLQkSv5yTmXYo8QCEDQHAfwJdVBk4Q"
        const val JWT_WITHOUT_IAT =
            "eyJhbGciOiJFUzI1NiIsImtpZCI6Imlzc3VlckRpZCNrZXktMDEiLCJ0eXAiOiJzdGF0dXNsaXN0K2p3dCJ9.eyJleHAiOjIyOTE3MjAxNzAsInN0YXR1c19saXN0Ijp7ImJpdHMiOjIsImxzdCI6ImxzdCJ9LCJzdWIiOiJodHRwczovL3RydXN0LXJlZy50cnVzdC1pbmZyYS5zd2l5dS5hZG1pbi5jaC9hcGkvdjEvc3RhdHVzbGlzdC8xIiwidHRsIjo0MzIwMH0.dqnyBP5dKorZfvqSHN8V-_u2Lg8TBVpaZI1713wi1mPgmpiyeiERddW-LGueuKuJidgpqHl4lNv6s7Bv6p4vkg"
        const val JWT_WITH_WRONG_TYPE =
            "eyJhbGciOiJFUzI1NiIsImtpZCI6Imlzc3VlckRpZCNrZXktMDEiLCJ0eXAiOiJ3cm9uZ1R5cGUifQ.eyJleHAiOjIyOTE3MjAxNzAsImlhdCI6MTY4NjkyMDE3MCwic3RhdHVzX2xpc3QiOnsiYml0cyI6MiwibHN0IjoibHN0In0sInN1YiI6Imh0dHBzOi8vdHJ1c3QtcmVnLnRydXN0LWluZnJhLnN3aXl1LmFkbWluLmNoL2FwaS92MS9zdGF0dXNsaXN0LzEiLCJ0dGwiOjQzMjAwfQ.vidOXtn8e8f74eumYGw5F5LQmsMdYUPufZkJhy4S_F5CPpnesSOOv-016YxOpKSE9_uWNEvsbx4yLNaIdE7N7Q"
        const val JWT_WITHOUT_STATUS_LIST =
            "eyJhbGciOiJFUzI1NiIsImtpZCI6Imlzc3VlckRpZCNrZXktMDEiLCJ0eXAiOiJzdGF0dXNsaXN0K2p3dCJ9.eyJleHAiOjIyOTE3MjAxNzAsImlhdCI6MTY4NjkyMDE3MCwic3ViIjoiaHR0cHM6Ly90cnVzdC1yZWcudHJ1c3QtaW5mcmEuc3dpeXUuYWRtaW4uY2gvYXBpL3YxL3N0YXR1c2xpc3QvMSIsInR0bCI6NDMyMDB9.vk6udoxiGpJsmRaDGYowY2EcRW3HdrKBGA2cVU3XGtZGCyzpWcwtBBpIxgoO_X4EKMqUCafIPZVj8rgU6P7Rtg"
/*
JWT Header is:
{
    "alg": "ES256",
    "kid": "issuerDid#key-01",
    "typ": "statuslist+jwt"
}
JWT payload is: {
                  "exp": 2291720170,
                  "iat": 1686920170,
                  "status_list": {
                    "bits": 2,
                    "lst": "lst"
                  },
                  "sub": "https://trust-reg.trust-infra.swiyu.admin.ch/api/v1/statuslist/1",
                  "ttl": 43200
                }
-----BEGIN PUBLIC KEY-----
MFkwEwYHKoZIzj0CAQYIKoZIzj0DAQcDQgAERqVXn+o+6zEOpWEsGw5CsB+wd8zO
jxu0uASGpiGP+wYfcc1unyMxcStbDzUjRuObY8DalaCJ9/J6UrkQkZBtZw==
-----END PUBLIC KEY-----
-----BEGIN PRIVATE KEY-----
MIGHAgEAMBMGByqGSM49AgEGCCqGSM49AwEHBG0wawIBAQQglBnO+qn+RecAQ31T
jBklNu+AwiFN5eVHBFbnjecmMryhRANCAARGpVef6j7rMQ6lYSwbDkKwH7B3zM6P
G7S4BIamIY/7Bh9xzW6fIzFxK1sPNSNG45tjwNqVoIn38npSuRCRkG1n
-----END PRIVATE KEY-----
*/
    }
}
