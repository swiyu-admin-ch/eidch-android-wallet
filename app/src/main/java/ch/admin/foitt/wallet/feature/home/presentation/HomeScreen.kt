package ch.admin.foitt.wallet.feature.home.presentation

import androidx.annotation.StringRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.pullrefresh.PullRefreshDefaults
import androidx.compose.material.pullrefresh.PullRefreshIndicator
import androidx.compose.material.pullrefresh.pullRefresh
import androidx.compose.material.pullrefresh.rememberPullRefreshState
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfoV2
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ch.admin.foitt.wallet.R
import ch.admin.foitt.wallet.feature.home.presentation.composables.AnnouncementCard
import ch.admin.foitt.wallet.feature.home.presentation.composables.EIdRequestCard
import ch.admin.foitt.wallet.feature.home.presentation.model.HomeContainerState
import ch.admin.foitt.wallet.feature.home.presentation.model.HomeScreenState
import ch.admin.foitt.wallet.platform.announcement.domain.model.Announcement
import ch.admin.foitt.wallet.platform.composables.Buttons
import ch.admin.foitt.wallet.platform.composables.ToastAnimated
import ch.admin.foitt.wallet.platform.composables.presentation.WindowWidthClass
import ch.admin.foitt.wallet.platform.composables.presentation.layout.LazyColumn
import ch.admin.foitt.wallet.platform.composables.presentation.layout.WalletLayouts
import ch.admin.foitt.wallet.platform.composables.presentation.nonFocusableAccessibilityAnchor
import ch.admin.foitt.wallet.platform.composables.presentation.windowWidthClass
import ch.admin.foitt.wallet.platform.credential.presentation.credentialCardListItems
import ch.admin.foitt.wallet.platform.credential.presentation.mock.CredentialMocks
import ch.admin.foitt.wallet.platform.credential.presentation.model.CredentialCardState
import ch.admin.foitt.wallet.platform.eIdApplicationProcess.domain.model.SIdRequestDisplayData
import ch.admin.foitt.wallet.platform.eIdApplicationProcess.domain.model.SIdRequestDisplayStatus
import ch.admin.foitt.wallet.platform.preview.AllCompactScreensPreview
import ch.admin.foitt.wallet.platform.preview.AllLargeScreensPreview
import ch.admin.foitt.wallet.platform.preview.ComposableWrapper
import ch.admin.foitt.wallet.platform.utils.OnPauseEventHandler
import ch.admin.foitt.wallet.platform.utils.OnResumeEventHandler
import ch.admin.foitt.wallet.platform.utils.TestTags
import ch.admin.foitt.wallet.platform.utils.TraversalIndex
import ch.admin.foitt.wallet.platform.utils.setIsTraversalGroup
import ch.admin.foitt.wallet.theme.Sizes
import ch.admin.foitt.wallet.theme.WalletTexts
import ch.admin.foitt.wallet.theme.WalletTheme

@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
) {
    val uiMode = LocalConfiguration.current.uiMode
    LaunchedEffect(uiMode) {
        viewModel.screenContentState.refreshData()
    }

    OnResumeEventHandler(viewModel::onResume)
    OnPauseEventHandler(viewModel::onPause)

    HomeScreenContent(
        screenState = viewModel.screenContentState.stateFlow.collectAsStateWithLifecycle().value,
        containerState = viewModel.homeContainerState.collectAsStateWithLifecycle().value,
        isRefreshing = viewModel.isRefreshing.collectAsStateWithLifecycle().value,
        eventMessage = viewModel.eventMessage.collectAsStateWithLifecycle().value,
        announcements = viewModel.announcements.collectAsStateWithLifecycle().value,
        onMenu = viewModel::onMenu,
        onEidNotificationAction = viewModel::onEidNotificationAction,
        onCloseEId = viewModel::onCloseEId,
        onAnnouncementMoreInfo = viewModel::onAnnouncementMoreInfo,
        onCloseAnnouncement = viewModel::onCloseAnnouncement,
        onCloseToast = viewModel::onCloseToast,
        onRefresh = viewModel::onRefresh,
    )
}

@Composable
private fun HomeScreenContent(
    screenState: HomeScreenState,
    containerState: HomeContainerState,
    isRefreshing: Boolean,
    onMenu: (Boolean) -> Unit,
    onEidNotificationAction: (caseId: String, status: SIdRequestDisplayStatus) -> Unit,
    onCloseEId: (caseId: String) -> Unit,
    announcements: List<Announcement>,
    onAnnouncementMoreInfo: (announcement: Announcement) -> Unit,
    onCloseAnnouncement: (announcement: Announcement) -> Unit,
    onCloseToast: () -> Unit,
    onRefresh: () -> Unit,
    @StringRes eventMessage: Int?,
    windowWidthClass: WindowWidthClass = currentWindowAdaptiveInfoV2().windowWidthClass()
) = WalletLayouts.HomeContainer(
    windowWidthClass = windowWidthClass,
    containerState = containerState,
    onMenu = onMenu,
) { stickyBottomHeightDp ->
    val topPadding = if (containerState.isProximityEngagementEnabled) {
        0.dp
    } else {
        WindowInsets.safeDrawing.only(WindowInsetsSides.Top).asPaddingValues().calculateTopPadding()
    }

    val paddingValues = PaddingValues(
        top = topPadding,
        bottom = stickyBottomHeightDp,
    )

    when (screenState) {
        is HomeScreenState.Initial -> {
        }

        is HomeScreenState.CredentialList -> Credentials(
            credentialsState = screenState.credentials,
            isRefreshing = isRefreshing,
            announcements = announcements,
            onAnnouncementMoreInfo = onAnnouncementMoreInfo,
            onCloseAnnouncement = onCloseAnnouncement,
            ongoingEIdRequests = screenState.eIdRequests,
            onEidNotificationAction = onEidNotificationAction,
            onCloseEId = onCloseEId,
            paddingValues = paddingValues,
            onCredentialClick = screenState.onCredentialClick,
            onRefresh = onRefresh,
        )

        is HomeScreenState.NoCredential -> WalletEmptyWithEIdRequestsContent(
            paddingValues = paddingValues,
            isRefreshing = isRefreshing,
            announcements = announcements,
            onAnnouncementMoreInfo = onAnnouncementMoreInfo,
            onCloseAnnouncement = onCloseAnnouncement,
            ongoingEIdRequests = screenState.eIdRequests,
            onEidNotificationAction = onEidNotificationAction,
            onCloseEId = onCloseEId,
            showEIdRequestButton = containerState.showEIdRequestButton,
            showBetaIdRequestButton = containerState.showBetaIdRequestButton,
            onRequestEId = containerState.onGetEId,
            onRequestBetaId = containerState.onGetBetaId,
            onRefresh = onRefresh,
        )

        is HomeScreenState.WalletEmpty -> WalletEmptyContent(
            paddingValues = paddingValues,
            announcements = announcements,
            onAnnouncementMoreInfo = onAnnouncementMoreInfo,
            onCloseAnnouncement = onCloseAnnouncement,
            showEIdRequestButton = containerState.showEIdRequestButton,
            showBetaIdRequestButton = containerState.showBetaIdRequestButton,
            onRequestEId = containerState.onGetEId,
            onRequestBetaId = containerState.onGetBetaId,
        )

        HomeScreenState.UnexpectedError -> {
        }
    }

    ToastAnimated(
        isVisible = eventMessage != null,
        isSnackBarDesign = true,
        message = eventMessage,
        onCloseToast = onCloseToast,
        iconEnd = R.drawable.wallet_ic_cross,
        contentBottomPadding = paddingValues.calculateBottomPadding() + Sizes.s06
    )
}

@OptIn(ExperimentalMaterialApi::class)
@Composable
fun WalletEmptyWithEIdRequestsContent(
    paddingValues: PaddingValues,
    isRefreshing: Boolean,
    announcements: List<Announcement>,
    onAnnouncementMoreInfo: (announcement: Announcement) -> Unit,
    onCloseAnnouncement: (announcement: Announcement) -> Unit,
    ongoingEIdRequests: List<SIdRequestDisplayData>,
    onEidNotificationAction: (caseId: String, status: SIdRequestDisplayStatus) -> Unit,
    onCloseEId: (caseId: String) -> Unit,
    showEIdRequestButton: Boolean,
    showBetaIdRequestButton: Boolean,
    onRequestEId: () -> Unit,
    onRequestBetaId: () -> Unit,
    onRefresh: () -> Unit,
) {
    val pullRefreshState = rememberPullRefreshState(
        refreshing = isRefreshing,
        refreshingOffset = pullToRefreshTopPadding(),
        onRefresh = onRefresh,
    )
    WalletLayouts.LazyColumn(
        useTopInsets = false,
        useBottomInsets = false,
        state = rememberLazyListState(),
        contentPadding = paddingValues,
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxSize()
            .pullRefresh(
                state = pullRefreshState,
            )
            .setIsTraversalGroup(index = TraversalIndex.HIGH1),
    ) {
        item {
            Spacer(modifier = Modifier.height(Sizes.s04))
        }

        if (announcements.isNotEmpty()) {
            item {
                Announcements(
                    announcements = announcements,
                    onAnnouncementMoreInfo = onAnnouncementMoreInfo,
                    onCloseAnnouncement = onCloseAnnouncement,
                    modifier = Modifier.padding(bottom = Sizes.s06),
                )
            }
        }

        items(ongoingEIdRequests) { eIdRequest: SIdRequestDisplayData ->
            Box(modifier = Modifier.padding(horizontal = Sizes.s03)) {
                EIdRequestCard(
                    eIdRequest = eIdRequest,
                    onMainButton = { onEidNotificationAction(eIdRequest.caseId, eIdRequest.status) },
                    onClose = { onCloseEId(eIdRequest.caseId) }
                )
            }
            Spacer(modifier = Modifier.height(Sizes.s02))
        }

        item {
            Column(
                modifier = Modifier.padding(vertical = Sizes.s04),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Spacer(modifier = Modifier.height(80.dp))
                WalletEmptyContent(
                    showEIdRequestButton = showEIdRequestButton,
                    showBetaIdRequestButton = showBetaIdRequestButton,
                    onRequestEId = onRequestEId,
                    onRequestBetaId = onRequestBetaId,
                )
                Spacer(modifier = Modifier.height(80.dp))
            }
        }
    }
    Box(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = Alignment.TopCenter,
    ) {
        PullRefreshIndicator(
            refreshing = isRefreshing,
            state = pullRefreshState,
        )
    }
}

@Composable
fun WalletEmptyContent(
    paddingValues: PaddingValues,
    announcements: List<Announcement>,
    onAnnouncementMoreInfo: (announcement: Announcement) -> Unit,
    onCloseAnnouncement: (announcement: Announcement) -> Unit,
    showEIdRequestButton: Boolean,
    showBetaIdRequestButton: Boolean,
    onRequestEId: () -> Unit,
    onRequestBetaId: () -> Unit,
) = BoxWithConstraints(
    modifier = Modifier
        .fillMaxSize()
        .padding(top = paddingValues.calculateTopPadding()),
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .verticalScroll(rememberScrollState())
            .heightIn(min = maxHeight)
            .fillMaxWidth(),
    ) {
        if (announcements.isNotEmpty()) {
            Announcements(
                announcements = announcements,
                onAnnouncementMoreInfo = onAnnouncementMoreInfo,
                onCloseAnnouncement = onCloseAnnouncement,
                modifier = Modifier.padding(top = Sizes.s06),
            )
        }
        Spacer(modifier = Modifier.weight(1f))
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .padding(bottom = paddingValues.calculateBottomPadding())
                .padding(start = Sizes.s06, end = Sizes.s06, top = Sizes.s04, bottom = Sizes.s06)
                .widthIn(max = Sizes.maxTextWidth)
                .setIsTraversalGroup(index = TraversalIndex.HIGH1),
        ) {
            WalletEmptyContent(
                showEIdRequestButton = showEIdRequestButton,
                showBetaIdRequestButton = showBetaIdRequestButton,
                onRequestEId = onRequestEId,
                onRequestBetaId = onRequestBetaId,
            )
        }
        Spacer(modifier = Modifier.weight(1f))
    }
}

@Composable
fun WalletEmptyContent(
    showEIdRequestButton: Boolean,
    showBetaIdRequestButton: Boolean,
    onRequestEId: () -> Unit,
    onRequestBetaId: () -> Unit,
) {
    NoCredentialIcon()
    Spacer(modifier = Modifier.height(Sizes.s06))
    WalletTexts.TitleLarge(
        text = stringResource(id = R.string.tk_getBetaId_firstUse_title),
        textAlign = TextAlign.Center,
        modifier = Modifier
            .nonFocusableAccessibilityAnchor()
    )
    if (showBetaIdRequestButton) {
        Spacer(modifier = Modifier.height(Sizes.s01))
        WalletTexts.Body(
            text = stringResource(id = R.string.tk_getBetaId_firstUse_body),
            textAlign = TextAlign.Center,
        )
    }
    if (showBetaIdRequestButton || showEIdRequestButton) {
        Spacer(modifier = Modifier.height(Sizes.s06))
        Column(
            verticalArrangement = Arrangement.spacedBy(Sizes.s04),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            if (showEIdRequestButton) {
                Buttons.FilledTertiary(
                    text = stringResource(R.string.tk_global_getEid_greenButton),
                    onClick = onRequestEId,
                    startIcon = painterResource(id = R.drawable.wallet_ic_next_button),
                    isSmall = true
                )
            }
            if (showBetaIdRequestButton) {
                Buttons.FilledTertiary(
                    text = stringResource(R.string.getBetaId_button),
                    onClick = onRequestBetaId,
                    startIcon = painterResource(id = R.drawable.wallet_ic_next_button),
                    isSmall = true
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterialApi::class)
@Composable
private fun Credentials(
    credentialsState: List<CredentialCardState>,
    isRefreshing: Boolean,
    paddingValues: PaddingValues,
    announcements: List<Announcement>,
    onAnnouncementMoreInfo: (announcement: Announcement) -> Unit,
    onCloseAnnouncement: (announcement: Announcement) -> Unit,
    ongoingEIdRequests: List<SIdRequestDisplayData>,
    onEidNotificationAction: (caseId: String, status: SIdRequestDisplayStatus) -> Unit,
    onCloseEId: (id: String) -> Unit,
    onCredentialClick: (credentialState: CredentialCardState) -> Unit,
    onRefresh: () -> Unit,
) {
    val pullRefreshState = rememberPullRefreshState(
        refreshing = isRefreshing,
        refreshingOffset = pullToRefreshTopPadding(),
        onRefresh = onRefresh,
    )
    WalletLayouts.LazyColumn(
        useTopInsets = false,
        useBottomInsets = false,
        modifier = Modifier
            .setIsTraversalGroup()
            .fillMaxHeight()
            .pullRefresh(state = pullRefreshState)
            .testTag(TestTags.CREDENTIAL_LIST.name),
        contentPadding = PaddingValues(
            top = paddingValues.calculateTopPadding() + Sizes.s06,
            bottom = paddingValues.calculateBottomPadding() + Sizes.s06
        )
    ) {
        if (announcements.isNotEmpty()) {
            item {
                Announcements(
                    announcements = announcements,
                    onAnnouncementMoreInfo = onAnnouncementMoreInfo,
                    onCloseAnnouncement = onCloseAnnouncement,
                    modifier = Modifier.padding(bottom = Sizes.s04),
                )
            }
        }

        if (ongoingEIdRequests.isNotEmpty()) {
            items(ongoingEIdRequests) { eIdRequest: SIdRequestDisplayData ->
                Box(modifier = Modifier.padding(horizontal = Sizes.s04)) {
                    EIdRequestCard(
                        eIdRequest = eIdRequest,
                        onMainButton = { onEidNotificationAction(eIdRequest.caseId, eIdRequest.status) },
                        onClose = { onCloseEId(eIdRequest.caseId) },
                    )
                }
                Spacer(modifier = Modifier.height(Sizes.s04))
            }
        }

        credentialCardListItems(
            credentialCardStates = credentialsState,
            paddingValues = PaddingValues(horizontal = Sizes.s04),
            onClick = onCredentialClick,
        )
    }
    Box(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = Alignment.TopCenter,
    ) {
        PullRefreshIndicator(
            refreshing = isRefreshing,
            state = pullRefreshState,
        )
    }
}

@Composable
private fun Announcements(
    announcements: List<Announcement>,
    onAnnouncementMoreInfo: (announcement: Announcement) -> Unit,
    onCloseAnnouncement: (announcement: Announcement) -> Unit,
    modifier: Modifier = Modifier,
) = Column(
    modifier = modifier.padding(horizontal = Sizes.s03),
    verticalArrangement = Arrangement.spacedBy(Sizes.s02),
) {
    announcements.forEach { announcement ->
        AnnouncementCard(
            title = stringResource(id = announcement.title),
            body = stringResource(id = announcement.body),
            onMoreInfo = { onAnnouncementMoreInfo(announcement) },
            onClose = { onCloseAnnouncement(announcement) },
        )
    }
}

@Composable
private fun NoCredentialIcon() = Box(
    contentAlignment = Alignment.Center,
) {
    Image(
        painter = painterResource(id = R.drawable.wallet_ic_nocredential_bg),
        contentDescription = null,
        modifier = Modifier
            .width(Sizes.noCredentialThumbnailWidth)
            .testTag(TestTags.NO_CREDENTIAL_ICON.name)
    )
    Image(
        painter = painterResource(id = R.drawable.wallet_ic_nocredential_line),
        contentDescription = null,
        modifier = Modifier.width(Sizes.s20)
    )
}

private class HomePreviewParams : PreviewParameterProvider<ComposableWrapper<HomeScreenState>> {
    override val values: Sequence<ComposableWrapper<HomeScreenState>> = sequenceOf(
        ComposableWrapper {
            HomeScreenState.CredentialList(
                eIdRequests = emptyList(),
                credentials = CredentialMocks.cardStates.toList().map { it.value() },
                onCredentialClick = { _ -> },
            )
        },
        ComposableWrapper {
            HomeScreenState.CredentialList(
                eIdRequests = listOf(
                    SIdRequestDisplayData(
                        status = SIdRequestDisplayStatus.QUEUEING,
                        firstName = "Seraina",
                        lastName = "Muster",
                        caseId = "1",
                        createdAt = 1L,
                    ),
                    SIdRequestDisplayData(
                        status = SIdRequestDisplayStatus.AV_READY,
                        firstName = "Seraina",
                        lastName = "Muster",
                        caseId = "2",
                        createdAt = 2L,
                    )
                ),
                credentials = CredentialMocks.cardStates.toList().map { it.value() },
                onCredentialClick = { _ -> },
            )
        },
        ComposableWrapper {
            HomeScreenState.NoCredential(
                eIdRequests = emptyList(),
            )
        },
        ComposableWrapper {
            HomeScreenState.NoCredential(
                eIdRequests = listOf(
                    SIdRequestDisplayData(
                        status = SIdRequestDisplayStatus.QUEUEING,
                        firstName = "Seraina",
                        lastName = "Muster",
                        caseId = "1",
                        createdAt = 1L,

                    ),
                    SIdRequestDisplayData(
                        status = SIdRequestDisplayStatus.AV_READY,
                        firstName = "Seraina",
                        lastName = "Muster",
                        caseId = "2",
                        createdAt = 2L,
                    )
                ),
            )
        },
    )
}

@OptIn(ExperimentalMaterialApi::class)
@Composable
private fun pullToRefreshTopPadding() = PullRefreshDefaults.RefreshingOffset +
    WindowInsets.safeDrawing.only(WindowInsetsSides.Top).asPaddingValues().calculateTopPadding()

@AllCompactScreensPreview
@Composable
private fun HomeScreenCompactPreview(
    @PreviewParameter(HomePreviewParams::class) state: ComposableWrapper<HomeScreenState>,
) {
    WalletTheme {
        HomeScreenContent(
            screenState = state.value(),
            containerState = HomeContainerState.EMPTY,
            windowWidthClass = WindowWidthClass.COMPACT,
            isRefreshing = true,
            eventMessage = R.string.tk_home_notification_credential_declined,
            announcements = emptyList(),
            onMenu = {},
            onEidNotificationAction = { _, _ -> },
            onCloseEId = {},
            onAnnouncementMoreInfo = {},
            onCloseAnnouncement = {},
            onRefresh = {},
            onCloseToast = {},
        )
    }
}

@AllLargeScreensPreview
@Composable
private fun HomeScreenLargePreview(
    @PreviewParameter(HomePreviewParams::class) state: ComposableWrapper<HomeScreenState>,
) {
    WalletTheme {
        HomeScreenContent(
            screenState = state.value(),
            containerState = HomeContainerState.EMPTY,
            windowWidthClass = WindowWidthClass.EXPANDED,
            isRefreshing = false,
            eventMessage = R.string.tk_home_notification_credential_declined,
            announcements = emptyList(),
            onMenu = {},
            onEidNotificationAction = { _, _ -> },
            onCloseEId = {},
            onAnnouncementMoreInfo = {},
            onCloseAnnouncement = {},
            onRefresh = {},
            onCloseToast = {},
        )
    }
}
