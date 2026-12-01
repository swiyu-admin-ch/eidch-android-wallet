package ch.admin.foitt.errorhandling.domain.model

/**
 * Base interface for all errors.
 */
interface AppError {
    val errorOccurrence: ErrorOccurrence
}

/**
 * Generic mapper from one AppError implementation to another.
 * Carries original error occurrence and automatically adds this mapping step to [ErrorOccurrence.steps]
 *
 * Supports bare constructor references: `oldError.mapTo(ErrorInterface2::SpecificError)`.
 */
inline fun <reified T : AppError> AppError.mapTo(factory: (ErrorOccurrence) -> T): T =
    factory(appendStep<T>())

/**
 * Mapper from one AppError implementation to another that carries the [responseUri] and [state] of a presentation request.
 * Carries original error occurrence and automatically adds this mapping step to [ErrorOccurrence.steps]
 */
inline fun <reified T : AppError> AppError.mapTo(
    responseUri: String?,
    state: String?,
    factory: (String?, String?, ErrorOccurrence) -> T,
): T = factory(responseUri, state, appendStep<T>())

/**
 * Carries the original error occurrence forward and appends this mapping step to [ErrorOccurrence.steps].
 */
inline fun <reified T : AppError> AppError.appendStep(): ErrorOccurrence {
    val step = Step(
        description = "${getStepName(this::class.java.name)} -> ${getStepName(T::class.java.name)}"
    )
    return errorOccurrence.copy(steps = errorOccurrence.steps + step)
}

fun getStepName(packageName: String): String {
    return packageName.substringAfterLast('.').replace('$', '.')
}
