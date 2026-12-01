package ch.admin.foitt.wallet.platform.passphraseInput.presentation

import android.view.View
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.autofill.AutofillManager
import androidx.compose.ui.platform.LocalView

/**
 * Disables auto-fill for the current view, so that password managers don't get triggered
 * (if the password manager uses the row above the keyboard to show suggestions, this is not disabled)
 */
@Composable
fun DisableAutofill() {
    val view = LocalView.current
    DisposableEffect(view) {
        val previous = view.importantForAutofill
        view.importantForAutofill = View.IMPORTANT_FOR_AUTOFILL_NO_EXCLUDE_DESCENDANTS
        view.context.getSystemService(AutofillManager::class.java)?.cancel()
        onDispose { view.importantForAutofill = previous }
    }
}
