package com.miteksystems.misnap.examples.activity

import android.os.Bundle
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.miteksystems.misnap.apputil.LicenseFetcher
import com.miteksystems.misnap.core.MiSnapSettings
import com.miteksystems.misnap.digitalidentity.DigitalIdentityConfiguration
import com.miteksystems.misnap.digitalidentity.DigitalIdentityVerificationSession
import com.miteksystems.misnap.digitalidentity.MiSnapDigitalIdentityBridge
import com.miteksystems.misnap.examples.digitalidentity.MyApplication
import com.miteksystems.misnap.workflow.MiSnapFinalResult
import com.miteksystems.misnap.workflow.MiSnapWorkflowActivity
import com.miteksystems.misnap.workflow.MiSnapWorkflowError
import com.miteksystems.misnap.workflow.MiSnapWorkflowStep
import kotlinx.coroutines.launch

/**
 * This example assumes that you use an app server, which we call your backend, that routes the
 * interaction between your app and the Mitek Identity Cloud API.
 *
 * This example demonstrates an Activity-based Digital Identity integration that launches
 * [MiSnapWorkflowActivity] with [MiSnapSettings.UseCase.DIGITAL_IDENTITY]. It is best suited for
 * developers that want the default MiSnap Digital Identity screens and are fine starting MiSnap in
 * its own Activity. That is the most common and recommended integration path.
 *
 * Use it as a guide, and adapt it to your app's needs. It is not a required pattern. Pair it with
 * [MyApplication] for bridge setup, [MySessionCoordinator] for Start and polling, and
 * [MyRedirectActivity] when your catalog has Redirect providers.
 *
 * > NOTE: This sample requires a backend and is not a runnable end-to-end integration.
 * > It is not wired into the sample app UI.
 *
 * See the [Digital Identity integration section](documentation/activity_integration_guide.md#digital-identity)
 * for context details.
 *
 * Steps:
 * 1. Load the providers catalog JSON from your backend.
 * 2. Start with a fresh session: stop any previous polling or in-flight Start work for Digital
 *    Identity, then call [MiSnapDigitalIdentityBridge.reset].
 * 3. Configure Digital Identity by setting [MiSnapDigitalIdentityBridge.configuration] to a
 *    [DigitalIdentityConfiguration]. With:
 *    - [DigitalIdentityConfiguration.providers] with the providers for this session.
 *    - [DigitalIdentityConfiguration.redirectUri] (optional) for Redirect providers.
 *    - [DigitalIdentityConfiguration.startVerificationTimeoutMs] (optional) to set a different start verification timeout
 *    - [DigitalIdentityConfiguration.providerFilter] (optional) to filter providers.
 * 4. Launch [MiSnapWorkflowActivity] with [MiSnapSettings.UseCase.DIGITAL_IDENTITY].
 * 5. Your app calls the Start endpoint through your backend
 *    ([com.miteksystems.misnap.examples.digitalidentity.MySessionCoordinator.start])
 *    and returns the response JSON to the SDK;
 *    [com.miteksystems.misnap.examples.digitalidentity.MySessionCoordinator.onVerificationStarted]
 *    signals it is time to start polling; on terminal status call [MiSnapDigitalIdentityBridge.finishSession].
 * 6. Read [MiSnapFinalResult.DigitalIdentitySession] from [MiSnapWorkflowActivity.Result]. If
 *    polling reported `COMPLETED`
 *    ([com.miteksystems.misnap.examples.digitalidentity.MySessionCoordinator.lastTerminalStatus]),
 *    use its `sessionId` to request User Info through your backend.
 *
 * NOTE: Ensure that the provided license has all the necessary features enabled for the target
 *  MiSnap session.
 */
class MyDigitalIdentityIntegrationActivity : AppCompatActivity() {

    /**
     * Fetch the Misnap SDK license.
     * Good practice: Handle the license in a way that it is remotely updatable.
     */
    private val license by lazy {
        LicenseFetcher.fetch()
    }

    private val myApplication: MyApplication
        get() = application as MyApplication

    private val registerForActivityResult =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {
            if (myApplication.mySessionCoordinator.hasActiveSession) {
                myApplication.mySessionCoordinator.stopPolling()
            }

            MiSnapWorkflowActivity.Result.results.forEach { stepResult ->
                when (stepResult) {
                    is MiSnapWorkflowStep.Result.Success -> {
                        when (val result = stepResult.result) {
                            is MiSnapFinalResult.DigitalIdentitySession -> {
                                val sessionCoordinator =
                                    myApplication.mySessionCoordinator
                                if (sessionCoordinator.lastTerminalStatus ==
                                    DigitalIdentityVerificationSession.Status.COMPLETED
                                ) {
                                    lifecycleScope.launch {
                                        sessionCoordinator.requestUserInfo(result.sessionId)
                                    }
                                } else {
                                    // The user was not verified. Show the outcome; the user can start a new session.
                                }
                            }

                            else -> Unit
                        }
                    }

                    is MiSnapWorkflowStep.Result.Error -> {
                        when (val error = stepResult.errorResult.error) {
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


                            is MiSnapWorkflowError.Cancelled -> {
                                // User cancelled.
                            }

                            // Other errors.
                            is MiSnapWorkflowError.DigitalIdentity.LibraryLoad,
                            is MiSnapWorkflowError.DigitalIdentity.ControllerMissing,
                            is MiSnapWorkflowError.DigitalIdentity.StartSessionFailure,
                            is MiSnapWorkflowError.DigitalIdentity.EncryptionFailed -> {
                                // Handle accordingly.
                            }

                            else -> {
                                // Handle any other errors.
                            }
                        }
                    }
                }
            }
            MiSnapWorkflowActivity.Result.clearResults()
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (savedInstanceState == null) {
            lifecycleScope.launch {
                // Replace with your implementation: GET providers through your backend.
                val providersJson = loadProvidersJson().getOrElse { return@launch }

                // Start with a fresh session: stop previous polling / in-flight Start work, then reset.
                myApplication.mySessionCoordinator.stopPolling()
                MiSnapDigitalIdentityBridge.reset()

                // Use MiSnapDigitalIdentityBridge to configure Digital Identity for this session.
                MiSnapDigitalIdentityBridge.configuration =
                    DigitalIdentityConfiguration().apply {
                        providers = providersJson
                        redirectUri = MyApplication.REDIRECT_URI
                        // Optional: startVerificationTimeoutMs = 60_000L
                        // Optional: providerFilter = DigitalIdentityConfiguration.ProviderFilter().apply {
                        //     countries = listOf("nl")
                        // }
                    }

                registerForActivityResult.launch(
                    MiSnapWorkflowActivity.buildIntent(
                        this@MyDigitalIdentityIntegrationActivity,
                        MiSnapWorkflowStep(
                            MiSnapSettings(MiSnapSettings.UseCase.DIGITAL_IDENTITY, license)
                        )
                    )
                )
            }
        }
    }

    /**
     * Replace with your implementation: GET the providers catalog through your backend.
     * Returns the raw JSON catalog body.
     */
    private suspend fun loadProvidersJson(): Result<String> =
        Result.failure(
            UnsupportedOperationException("Replace loadProvidersJson() with your backend call")
        )
}
