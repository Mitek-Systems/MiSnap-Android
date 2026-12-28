package com.miteksystems.misnap.examples.fragment

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.NavHostFragment
import com.miteksystems.misnap.R
import com.miteksystems.misnap.apputil.LicenseFetcher
import com.miteksystems.misnap.core.MiSnapSettings
import com.miteksystems.misnap.digitalidentity.MiSnapDigitalIdentityBridge
import com.miteksystems.misnap.examples.digitalidentity.MyApplication
import com.miteksystems.misnap.examples.digitalidentity.MySessionCoordinator
import com.miteksystems.misnap.workflow.MiSnapFinalResult
import com.miteksystems.misnap.workflow.MiSnapWorkflowError
import com.miteksystems.misnap.workflow.fragment.MiSnapWorkflowViewModel

/**
 * This example assumes that you use an app server, which we call your backend, that routes the
 * interaction between your app and the Mitek Identity Cloud API.
 *
 * This example demonstrates a Fragment-based Digital Identity integration using Jetpack Navigation
 * and `@navigation/digital_identity_flow`. It is best suited for developers that follow the
 * single-activity architecture and already use Jetpack Navigation to host MiSnap screens in their
 * own Activity.
 *
 * Use it as a guide, and adapt it to your app's needs. It is not a required pattern. If you cannot
 * use Jetpack Navigation, see [DigitalIdentityFragmentTransaction] instead.
 *
 * > NOTE: This sample requires a backend and is not a runnable end-to-end integration. Configure
 * > [MiSnapDigitalIdentityBridge] before starting, in a long-lived component such as your
 * > Application class.
 *
 * Steps:
 * 1. Include `@navigation/digital_identity_flow` in your nav graph.
 * 2. Get [MiSnapWorkflowViewModel] from the [ViewModelProvider].
 * 3. Load the providers catalog from your backend. Then call [MiSnapDigitalIdentityBridge.reset],
 *    set [com.miteksystems.misnap.digitalidentity.DigitalIdentityConfiguration.providers], call
 *    [MiSnapWorkflowViewModel.applySettings] with [MiSnapSettings.UseCase.DIGITAL_IDENTITY], and
 *    navigate to `digital_identity_flow`.
 * 4. Observe [MiSnapWorkflowViewModel.results] and [MiSnapWorkflowViewModel.error].
 *
 * > TIP: For the best experience, show the Digital Identity screens full screen.
 *
 * > NOTE: When working with the [MiSnapWorkflowViewModel] it is important to ensure that the view
 * > model is acquired through the activity's [ViewModelProvider].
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
 *     android:name=".fragment.DigitalIdentityFragmentNavigation"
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
 * @see DigitalIdentityFragmentTransaction for a FragmentTransaction variant.
 * @see MySessionCoordinator for a sample implementation of a coordinator that calls
 * your backend's Start endpoint and polls the session status.
 *
 * NOTE: Ensure that the provided license has all the necessary features enabled for the target
 *  MiSnap session.
 */
class DigitalIdentityFragmentNavigation : AppCompatActivity() {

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
        // Replace with your layout that hosts a NavHostFragment including digital_identity_flow.
        // setContentView(...)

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
     * [MiSnapDigitalIdentityBridge], set the providers catalog, and navigate to the Digital
     * Identity screens.
     */
    private fun startSession(providersJson: String) {
        myApplication.mySessionCoordinator.stopPolling()
        MiSnapDigitalIdentityBridge.reset()
        MiSnapDigitalIdentityBridge.configuration?.providers = providersJson

        workflowViewModel.applySettings(
            MiSnapSettings(MiSnapSettings.UseCase.DIGITAL_IDENTITY, license)
        )

        val navHost =
            supportFragmentManager.findFragmentById(R.id.fragmentContainer) as? NavHostFragment
                ?: return

        // It is time to navigate into the Digital Identity screens.
        // With @navigation/digital_identity_flow included in your graph, navigate to its
        // id or use your own action that points to it.
        // navHost.navController.navigate(R.id.digitalIdentityFlow)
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
}
