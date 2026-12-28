package com.miteksystems.misnap.examples.science

import android.content.ActivityNotFoundException
import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.browser.customtabs.CustomTabsIntent
import com.miteksystems.misnap.apputil.LicenseFetcher
import com.miteksystems.misnap.core.MiSnapSettings
import com.miteksystems.misnap.digitalidentity.DigitalIdentityConfiguration
import com.miteksystems.misnap.digitalidentity.DigitalIdentityProvider
import com.miteksystems.misnap.digitalidentity.DigitalIdentityVerificationSession
import com.miteksystems.misnap.digitalidentity.MiSnapDigitalIdentityController

/**
 * This example assumes that you use an app server, which we call your backend, that routes the
 * interaction between your app and the Mitek Identity Cloud API.
 *
 * This example demonstrates a direct integration with MiSnap SDK's Digital Identity controller,
 * this type of integration is best suited for developers that want to build their own Digital
 * Identity screens (providers list, user data form and waiting screen).
 *
 * The MiSnap SDK reads the providers list, validates the user data, builds the encrypted data to
 * start the verification and reads the start verification response. It makes no network calls.
 * Your app builds the screens, talks to your backend, opens the provider's web page or app (E.g. wallet), and
 * checks the session status until the session ends.
 *
 * NOTE: This example cannot run a session on its own, a real session also needs your backend and
 *  the screens you build.
 *
 * Steps:
 * 1. Create the controller with the providers list returned by your backend.
 * 2. Show the providers the user can choose from.
 * 3. When the user picks a provider, collect the data it requires.
 * 4. Build the encrypted data and send it to your backend to start the verification.
 * 5. Read the start verification response.
 * 6. Open the provider's web page or app, or show the Push code.
 * 7. Check the session status through your backend until the session ends.
 * 8. Handle the end of the session.
 *
 * Redirect flows: declare an `intent-filter` for [REDIRECT_URI] on the Activity that shows your
 * waiting screen. It **must** bring that Activity back without recreating it, so your waiting
 * screen and the local MiSnap session it holds keep running.
 *
 * > NOTE: "MiSnap session" here means the local [MiSnapDigitalIdentityController] and
 * > [DigitalIdentityVerificationSession] in your app, not the verification session on your
 * > backend. Recreating the Activity does not cancel or break the backend session, but it does
 * > drop your controller, session object, and status checks.
 *
 * One way is a `launchMode` such as `singleTop` or similar:
 *
 * ```xml
 * <activity
 *     android:name=".science.MyDigitalIdentityVerification"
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
 * NOTE: Ensure that the provided license has all the necessary features enabled for the target
 *  MiSnap session.
 */
class MyDigitalIdentityVerification : AppCompatActivity() {

    /**
     * Fetch the Misnap SDK license.
     * Good practice: Handle the license in a way that it is remotely updatable.
     */
    private val license by lazy {
        LicenseFetcher.fetch()
    }

    /**
     * Use one controller for exactly one verification session.
     *
     * Good practice: keep the controller, the session and your status checks in a ViewModel.
     * A ViewModel survives configuration changes and stays alive while the user is on the provider's
     * page or app. It is cleared only when this Activity finishes, for example when the user
     * goes back and leaves the verification, which is usually when you want to stop the session.
     *
     * Use an application-scoped object instead if your screens span more than one Activity, or
     * if your status checks must keep running after this Activity finishes.
     */
    private var controller: MiSnapDigitalIdentityController? = null

    /**
     * The verification that is running now.
     */
    private var session: DigitalIdentityVerificationSession? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Replace with your screens. Get the providers list from your backend, then call
        // createController(providersJson) .
        handleRedirect(intent)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleRedirect(intent)
    }

    /**
     * Step 1: Create the controller with the providers list returned by your backend.
     */
    private fun createController(providersJson: String) {
        val configuration = DigitalIdentityConfiguration().apply {
            providers = providersJson
            // Required when the providers list has Redirect providers.
            redirectUri = REDIRECT_URI
            // Optionally filter the providers by country.
            // providerFilter = DigitalIdentityConfiguration.ProviderFilter().apply {
            //     countries = listOf("nl")
            // }
        }

        // Set up the MiSnapSettings use case
        val misnapSettings = MiSnapSettings(MiSnapSettings.UseCase.DIGITAL_IDENTITY, license)

        controller = when (
            val result = MiSnapDigitalIdentityController.create(this, configuration, misnapSettings)
        ) {
            is MiSnapDigitalIdentityController.CreateResult.Success -> result.controller
            is MiSnapDigitalIdentityController.CreateResult.Failure -> {
                when (result) {
                    /**
                     * NOTE: This example groups the errors for convenience, however it is not
                     * required to follow the same pattern.
                     */

                    // Providers list returned by your backend.
                    is MiSnapDigitalIdentityController.CreateResult.Failure.MissingProviders,
                    is MiSnapDigitalIdentityController.CreateResult.Failure.ProvidersParsing,
                    is MiSnapDigitalIdentityController.CreateResult.Failure.InvalidProviders,
                    is MiSnapDigitalIdentityController.CreateResult.Failure.EmptyProviders -> {
                        // Check the providers list and the providerFilter.
                    }

                    // Redirect URI.
                    is MiSnapDigitalIdentityController.CreateResult.Failure.MissingRedirectUri,
                    is MiSnapDigitalIdentityController.CreateResult.Failure.InvalidRedirectUri -> {
                        // Check redirectUri. It must match your redirect intent-filter.
                    }

                    // Other errors.
                    is MiSnapDigitalIdentityController.CreateResult.Failure.LibraryLoad -> {
                        // Handle accordingly.
                    }
                }
                null
            }
        }
    }

    /**
     * Step 2: Show the providers the user can choose from.
     */
    private fun showProviders(controller: MiSnapDigitalIdentityController) {
        // Show the providers from controller.getProviders(). See DigitalIdentityProvider for the
        // available properties. Keep provider.id to know which provider the user chose.
    }

    /**
     * Step 3: Called when the user chose a provider.
     *
     * Some providers need extra data from the user (for example a document number) before the
     * verification can start. Others need nothing.
     */
    private fun onProviderSelected(controller: MiSnapDigitalIdentityController, providerId: String) {

        val requirements = controller.getProvider(providerId)?.userDataRequirements
        if (requirements == null || requirements.fields.isEmpty()) {
            // This provider needs no data from the user, so start the verification right away.
            startVerification(controller, providerId, emptyMap())
            return
        }

        // Give the user the capability to enter the required data for each field from requirements.fields
        // Each field provides information about its type and allowed values. See
        // DigitalIdentityProvider.UserDataRequirements.Field.
    }

    /**
     * Optionally: Check one field value while the user types.
     */
    private fun onFieldChanged(
        controller: MiSnapDigitalIdentityController,
        field: DigitalIdentityProvider.UserDataRequirements.Field,
        value: String,
    ) {
        val error = controller.validateUserDataField(field, value)
        if (error == null) {
            // The value is valid.
        } else {
            // Show an error on this input, based on error.reason (for example the value is empty
            // or does not match the expected format).
        }
    }

    /**
     * Step 4: Build the encrypted data and send it to your backend to start the verification.
     *
     * Call this once the user has entered all the data. All the values are checked together here,
     * including the rules between fields (for example "fill in field A or field B").
     *
     * Put in [userData] only the fields the user filled in, keyed by field key. Every value you
     * pass is checked, so an empty value for an optional field is reported as an error.
     */
    private fun startVerification(
        controller: MiSnapDigitalIdentityController,
        providerId: String,
        userData: Map<String, Any>,
    ) {
        when (val result = controller.getVerificationSessionStartPayload(providerId, userData)) {
            is MiSnapDigitalIdentityController.StartPayloadResult.Success -> {
                // Send result.encryptedPayload to your backend. Your backend must call the Mitek
                // Identity Cloud API Start endpoint and return that
                // Start response body unchanged to onStartVerificationResponse.
            }
            is MiSnapDigitalIdentityController.StartPayloadResult.Failure.InvalidUserData -> {
                // Some values are missing or invalid. result.errors lists all the problems
                // together, so you can show them to the user.
            }
            is MiSnapDigitalIdentityController.StartPayloadResult.Failure -> {
                // The provider cannot start a session. See
                // MiSnapDigitalIdentityController.StartPayloadResult.Failure for each case.
            }
        }
    }

    /**
     * Step 5: Read the start verification response, then send the user to the provider to verify
     * (see [openProvider]) and start checking the session status.
     *
     * Pass the Mitek Identity Cloud API Start response JSON exactly as your backend received it.
     * If your backend reshapes that body, [getVerificationSessionData] cannot parse it and the
     * session cannot continue.
     */
    private fun onStartVerificationResponse(responseJson: String) {
        when (val result = controller?.getVerificationSessionData(responseJson)) {
            is MiSnapDigitalIdentityController.SessionDataResult.Success -> {
                // The verification session has started: it is time to send the user to the provider and to
                // start checking the session status.
                session = result.verificationSession
                // Show your waiting screen.
                if (openProvider(result.verificationSession)) {
                    startStatusChecks(result.verificationSession)
                } else {
                    // The user cannot reach the provider. Handle the issue accordingly, E.g. close
                    // your waiting screen and tell the user.
                    session = null
                }
            }
            is MiSnapDigitalIdentityController.SessionDataResult.Failure, null -> {
                // The response cannot be used to continue. See
                // MiSnapDigitalIdentityController.SessionDataResult.Failure for each case.
            }
        }
    }

    /**
     * Step 6: Open the provider's web page or app, or show the Push code.
     *
     * @return `true` when the user can continue with the provider, `false` otherwise.
     */
    private fun openProvider(session: DigitalIdentityVerificationSession): Boolean =
        try {
            when (val details = session.flowDetails) {
                is DigitalIdentityVerificationSession.FlowDetails.Redirect -> {
                    val uri = details.toRedirectUri()
                    if (uri != null) {
                        // Open the URI in web, E.g. a Custom Tab
                        CustomTabsIntent.Builder().build().launchUrl(this, uri)
                    }
                    uri != null
                }
                is DigitalIdentityVerificationSession.FlowDetails.Qr -> {
                    val uri = details.toDeepLinkUri()
                    if (uri != null) {
                        // Open the URI in another app, E.g. a Wallet
                        startActivity(Intent(Intent.ACTION_VIEW, uri))
                    }
                    uri != null
                }
                is DigitalIdentityVerificationSession.FlowDetails.Push -> {
                    // Show details.verificationCode on your waiting screen, when present.
                    true
                }
            }
        } catch (e: ActivityNotFoundException) {
            // No browser or provider app can open the URI.
            false
        }

    /**
     * Step 7: Check the session status through your backend until the session ends.
     */
    private fun startStatusChecks(session: DigitalIdentityVerificationSession) {
        // Replace with your implementation. Suggestions:
        // - Ask your backend for the status of session.sessionId every session.polling.intervalMs,
        //   and wait one interval before the first check. session.polling may be missing, if so use
        //   your own fallback values.
        // - AWAITING_USER_ACTION, AUTHENTICATING, PROCESSING or UNKNOWN: the session is still
        //   running, check again later.
        // - COMPLETED, FAILED, EXPIRED or CANCELLED: the session ended, stop checking and call
        //   onSessionEnded.
        // - If a check fails (for example, no network), the session is still running, check again
        //   at the next interval.
        // - Stop after session.polling.maxDurationMs without a terminal status and close your waiting
        //   screen.
        // - The user is often in the provider's page or app while you check, so your app may be in
        //   the background.
    }

    /**
     * Call this when the user abandons the verification before the session ends, for example from
     * a Cancel action.
     *
     * The important work is to stop your status checks. Clearing [controller] and [session] here
     * only matters when they live outside this Activity (ViewModel or application-scoped object).
     * If they are fields on this Activity and Back finishes it, they are already gone with the
     * Activity instance.
     */
    private fun onUserAbandonedVerification() {
        // Stop your status checks.
        // If the controller and session live outside this Activity, clear them for the next session.
    }

    /**
     * Step 8: Handle the end of the session.
     *
     * In a Redirect flow the provider's page may still be open when the session ends. One option
     * is to wait until the redirect brings the user back (see [handleRedirect]) before you show
     * the result.
     */
    private fun onSessionEnded(status: DigitalIdentityVerificationSession.Status) {
        // Close your waiting screen.
        if (status == DigitalIdentityVerificationSession.Status.COMPLETED) {
            // Request User Info end-point through your backend for session?.sessionId and show the verified
            // user data.
        } else {
            // The user was not verified.
        }
        // Create a new controller for the next session.
        controller = null
        session = null
    }

    /**
     * Called when the provider's web page sends the user back to [REDIRECT_URI].
     */
    private fun handleRedirect(intent: Intent?) {
        val isRedirectReturn = intent?.action == Intent.ACTION_VIEW &&
            intent.data?.toString()?.startsWith(REDIRECT_URI) == true
        if (!isRedirectReturn) {
            return
        }
        // Ignore any query parameters on the redirect URI. Only your backend's polling decides the
        // outcome of the session.
        // Do not start a new session here. Your waiting screen and status checks keep running.
        // If the session already ended, keep showing your current screen.
    }

    companion object {
        const val REDIRECT_URI = "yourapp://digitalidentity/redirect"
    }
}
