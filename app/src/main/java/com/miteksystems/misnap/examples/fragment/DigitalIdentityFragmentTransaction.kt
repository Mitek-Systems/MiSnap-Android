package com.miteksystems.misnap.examples.fragment

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentTransaction
import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModelProvider
import com.miteksystems.misnap.R
import com.miteksystems.misnap.apputil.LicenseFetcher
import com.miteksystems.misnap.core.MiSnapSettings
import com.miteksystems.misnap.digitalidentity.MiSnapDigitalIdentityBridge
import com.miteksystems.misnap.examples.digitalidentity.MyApplication
import com.miteksystems.misnap.examples.digitalidentity.MySessionCoordinator
import com.miteksystems.misnap.workflow.MiSnapFinalResult
import com.miteksystems.misnap.workflow.MiSnapWorkflowError
import com.miteksystems.misnap.workflow.fragment.MiSnapWorkflowViewModel
import com.miteksystems.misnap.workflow.fragment.NavigationAction
import com.miteksystems.misnap.workflow.fragment.NavigationError
import com.miteksystems.misnap.workflow.fragment.digitalidentity.DigitalIdentityProviderConfirmFragment
import com.miteksystems.misnap.workflow.fragment.digitalidentity.DigitalIdentityProviderConfirmRequirementsFragment
import com.miteksystems.misnap.workflow.fragment.digitalidentity.DigitalIdentityProvidersFragment
import com.miteksystems.misnap.workflow.fragment.digitalidentity.DigitalIdentityVerificationStatusFragment

/**
 * This example assumes that you use an app server, which we call your backend, that routes the
 * interaction between your app and the Mitek Identity Cloud API.
 *
 * This example demonstrates an activity-less integration of the MiSnap SDK using [FragmentTransaction]s
 * that is best suited for developers that follow the single-activity architecture, that don't want
 * to launch another activity to invoke the MiSnap SDK and that can't use Jetpack Navigation.
 *
 * Internally, the MiSnap SDK will always use Jetpack Navigation navgraphs to orchestrate the navigation
 * between fragments. When it's not possible to use Jetpack Navigation, the SDK will emit a
 * [NavigationError] through the [MiSnapWorkflowViewModel.navigationErrors] [LiveData] with the appropriate
 * context so that the navigation can be handled manually, in this case, through [FragmentTransaction]s.
 *
 * > NOTE: This sample requires a backend and is not a runnable end-to-end integration. Configure
 * > [MiSnapDigitalIdentityBridge] before starting, in a long-lived component such as your
 * > Application class.
 *
 * > NOTE: When working with the [MiSnapWorkflowViewModel] it is important to ensure that the view
 * > model is acquired through the activity's [ViewModelProvider].
 *
 * Steps:
 * 1. Get [MiSnapWorkflowViewModel] from the [ViewModelProvider].
 * 2. Load the providers catalog from your backend. Then call [MiSnapDigitalIdentityBridge.reset],
 *    set [com.miteksystems.misnap.digitalidentity.DigitalIdentityConfiguration.providers], call
 *    [MiSnapWorkflowViewModel.applySettings] with [MiSnapSettings.UseCase.DIGITAL_IDENTITY], and
 *    show [DigitalIdentityProvidersFragment] to see the list of providers.
 * 3. Observe [MiSnapWorkflowViewModel.navigationErrors] and show the next Digital Identity screen.
 * 4. Observe [MiSnapWorkflowViewModel.results] and [MiSnapWorkflowViewModel.error].
 *
 * > TIP: For the best experience, show the Digital Identity screens full screen.
 *
 * Redirect return: after the user finishes on the provider's web page, the browser opens your
 * redirect URI. Register this Activity with an `intent-filter` for that URI so Android opens this
 * Activity again. The MiSnap screens must still be running: do not finish or recreate this
 * Activity. Use a `launchMode` such as `singleTop` so the existing instance is reused, and handle
 * the deeplink in [onNewIntent]. The URI must match
 * [com.miteksystems.misnap.digitalidentity.DigitalIdentityConfiguration.redirectUri]:
 *
 * ```xml
 * <activity
 *     android:name=".fragment.DigitalIdentityFragmentTransaction"
 *     android:exported="true"
 *     android:launchMode="singleTop">
 *     <intent-filter>
 *         <action android:name="android.intent.action.VIEW" />
 *         <category android:name="android.intent.category.DEFAULT" />
 *         <category android:name="android.intent.category.BROWSABLE" />
 *         <data
 *             android:scheme="yourapp"
 *             android:host="digitalidentity"
 *             android:path="/redirect" />
 *     </intent-filter>
 * </activity>
 * ```
 *
 * @see DigitalIdentityFragmentNavigation for a Jetpack Navigation variant.
 * @see MySessionCoordinator for calling your backend's Start endpoint and polling the
 * session status.
 *
 * NOTE: Ensure that the provided license has all the necessary features enabled for the target
 *  MiSnap session.
 */
class DigitalIdentityFragmentTransaction : AppCompatActivity() {

    /**
     * Fetch the Misnap SDK license.
     * Good practice: Handle the license in a way that it is remotely updatable.
     */
    private val license by lazy {
        LicenseFetcher.fetch()
    }

    private val myApplication: MyApplication
        get() = application as MyApplication

    private val workflowViewModel: MiSnapWorkflowViewModel by lazy {
        ViewModelProvider(this)[MiSnapWorkflowViewModel::class.java]
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Replace with your layout that has a container for the Digital Identity screens.
        // setContentView(...)

        // navigationErrors keeps its last value. After a recreation (e.g. rotation) the system
        // already restored the screens shown for that value, so it must not be handled again.
        val restoredNavigationError =
            if (savedInstanceState != null) workflowViewModel.navigationErrors.value else null

        workflowViewModel.navigationErrors.observe(this) { navigationError ->
            navigationError ?: return@observe
            if (navigationError === restoredNavigationError) return@observe
            handleNavigation(navigationError)
        }

        workflowViewModel.results.observe(this) { result ->
            result ?: return@observe
            when (result) {
                is MiSnapFinalResult.DigitalIdentitySession -> {
                    // The session ended. This result arrives for every terminal status, so request
                    // User Info with result.sessionId through your backend only when your polling
                    // reported COMPLETED (see MySessionCoordinator.lastTerminalStatus).
                }
                else -> Unit
            }
            workflowViewModel.clearResults()
        }

        workflowViewModel.error.observe(this) { errorResult ->
            errorResult ?: return@observe
            if (myApplication.mySessionCoordinator.hasActiveSession) {
                myApplication.mySessionCoordinator.stopPolling()
            }
            when (errorResult.error) {
                /**
                 * NOTE: This example groups the Digital Identity errors for convenience,
                 * however it is not required to follow the same pattern.
                 */

                // Providers catalog and configuration.
                is MiSnapWorkflowError.DigitalIdentity.MissingProviders,
                is MiSnapWorkflowError.DigitalIdentity.ProvidersParsing,
                is MiSnapWorkflowError.DigitalIdentity.InvalidProviders,
                is MiSnapWorkflowError.DigitalIdentity.EmptyProviders,
                is MiSnapWorkflowError.DigitalIdentity.MissingRedirectUri,
                is MiSnapWorkflowError.DigitalIdentity.InvalidRedirectUri,
                is MiSnapWorkflowError.DigitalIdentity.ProviderNotFound,
                is MiSnapWorkflowError.DigitalIdentity.ProviderNotSupported -> {
                    // Check the catalog, providerFilter, and redirectUri.
                }

                // Bridge setup, Start handoff, or Start response.
                is MiSnapWorkflowError.DigitalIdentity.StartVerificationHandlerMissing,
                is MiSnapWorkflowError.DigitalIdentity.OnVerificationStartedMissing,
                is MiSnapWorkflowError.DigitalIdentity.StartVerificationFailed,
                is MiSnapWorkflowError.DigitalIdentity.StartVerificationTimeout,
                is MiSnapWorkflowError.DigitalIdentity.SessionDataInvalidJson,
                is MiSnapWorkflowError.DigitalIdentity.SessionDataInvalidPayload,
                is MiSnapWorkflowError.DigitalIdentity.SessionDataUnsupportedFlowType,
                is MiSnapWorkflowError.DigitalIdentity.SessionDataMissingFlowDetails -> {
                    // Check both bridge handlers, your Start response, and startVerificationTimeoutMs.
                }

                // Other errors.
                is MiSnapWorkflowError.DigitalIdentity.LibraryLoad,
                is MiSnapWorkflowError.DigitalIdentity.ControllerMissing,
                is MiSnapWorkflowError.DigitalIdentity.StartSessionFailure,
                is MiSnapWorkflowError.DigitalIdentity.EncryptionFailed -> {
                    // Handle accordingly.
                }

                else -> {
                    // Handle other workflow errors.
                }
            }
        }

        if (savedInstanceState == null) {
            handleRedirectReturn(intent)
            // Replace with your implementation: load providers, then startSession(providersJson).
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleRedirectReturn(intent)
    }

    /**
     * Replace with your implementation: stop any previous poll, reset
     * [MiSnapDigitalIdentityBridge], set the providers catalog, apply settings,
     * and show the first Digital Identity screen.
     */
    private fun startSession(providersJson: String) {
        myApplication.mySessionCoordinator.stopPolling()
        MiSnapDigitalIdentityBridge.reset()
        MiSnapDigitalIdentityBridge.configuration?.providers = providersJson

        workflowViewModel.applySettings(
            MiSnapSettings(MiSnapSettings.UseCase.DIGITAL_IDENTITY, license)
        )

        // It is time to show the first Digital Identity screen.
        showFragment(DigitalIdentityProvidersFragment())
    }

    /**
     * Shows the next Digital Identity screen for the [NavigationAction] the MiSnap SDK reported.
     */
    private fun handleNavigation(navigationError: NavigationError) {
        when (navigationError.action) {
            // The user selected a provider that needs no extra fields: show the confirm screen
            // on top of the providers list. DigitalIdentityProviderConfirmFragment is a
            // BottomSheetDialogFragment, so it is shown over the current screen instead of
            // replacing it.
            is NavigationAction.DigitalIdentityProviders.NavigateProviderConfirm -> {
                if (supportFragmentManager.findFragmentByTag(PROVIDER_CONFIRM_TAG) == null) {
                    DigitalIdentityProviderConfirmFragment()
                        .show(supportFragmentManager, PROVIDER_CONFIRM_TAG)
                }
            }

            // The user selected a provider that needs extra fields: show the requirements screen.
            is NavigationAction.DigitalIdentityProviders.NavigateProviderConfirmRequirements -> {
                showFragment(DigitalIdentityProviderConfirmRequirementsFragment())
            }

            // The user left the requirements screen: show the providers list again.
            is NavigationAction.DigitalIdentityConfirm.NavigateProvidersList -> {
                showFragment(DigitalIdentityProvidersFragment())
            }

            // The user confirmed a provider: close the confirm screen if it is open, then show
            // the waiting screen.
            is NavigationAction.DigitalIdentityConfirm.NavigateVerificationStatus -> {
                (supportFragmentManager.findFragmentByTag(PROVIDER_CONFIRM_TAG) as? DialogFragment)
                    ?.dismiss()
                showFragment(DigitalIdentityVerificationStatusFragment())
            }

            else -> Unit
        }
    }

    /**
     * Replace with your implementation: show [fragment] in your container with a
     * [FragmentTransaction].
     */
    private fun showFragment(fragment: Fragment) {
        supportFragmentManager
            .beginTransaction()
            .replace(R.id.fragmentContainer, fragment)
            .commit()
    }

    /**
     * Called when the user comes back from the provider's web page through the redirect deeplink.
     * Tells [MySessionCoordinator] so it can call
     * [MiSnapDigitalIdentityBridge.finishSession] when polling has ended.
     *
     * > NOTE: Ignore any query parameters on the redirect URI. Only your backend's polling decides
     * > the outcome of the session.
     */
    private fun handleRedirectReturn(intent: Intent?) {
        val redirectUri = MyApplication.REDIRECT_URI
        val isRedirectReturn = intent?.action == Intent.ACTION_VIEW &&
            intent.data?.toString()?.startsWith(redirectUri) == true
        if (!isRedirectReturn) {
            return
        }

        val sessionCoordinator = myApplication.mySessionCoordinator
        if (sessionCoordinator.hasActiveSession) {
            sessionCoordinator.onRedirectReturned()
        }
    }

    private companion object {
        const val PROVIDER_CONFIRM_TAG = "DigitalIdentityProviderConfirm"
    }
}
