package com.miteksystems.misnap.examples.digitalidentity

import android.app.Application
import com.miteksystems.misnap.digitalidentity.DigitalIdentityConfiguration
import com.miteksystems.misnap.digitalidentity.MiSnapDigitalIdentityBridge

/**
 * This example assumes that you use an app server, which we call your backend, that routes the
 * interaction between your app and the Mitek Identity Cloud API.
 *
 * This example demonstrates how to configure [MiSnapDigitalIdentityBridge] in your [Application].
 * It is best suited for Activity-based and Fragment-based integrations that use the default MiSnap
 * Digital Identity workflow. The Activity and Fragment samples in this package share this setup.
 *
 * Use it as a guide, and adapt it to your app's needs. It is not a required pattern. Register the
 * bridge in a long-lived component such as [Application]. Do not rely on Activity or Fragment
 * lifecycle for these callbacks, because that lifecycle can end while the session is still running.
 *
 * > NOTE: This sample requires a backend and is not a runnable end-to-end integration.
 *
 * See the [Digital Identity integration section](documentation/activity_integration_guide.md#digital-identity)
 * for context details.
 *
 * Steps:
 * 1. Set [MiSnapDigitalIdentityBridge.configuration].
 * 2. Set [MiSnapDigitalIdentityBridge.startVerificationHandler] to POST Start and return the raw
 *    Start JSON. Do not start polling there.
 * 3. Set [MiSnapDigitalIdentityBridge.onVerificationStarted] so you can start polling when the
 *    provider verification opens (see [MySessionCoordinator]).
 *
 * See [com.miteksystems.misnap.examples.activity.MyRedirectActivity] for the
 * redirect-return Activity.
 */
class MyApplication : Application() {

    val mySessionCoordinator: MySessionCoordinator by lazy {
        MySessionCoordinator()
    }

    override fun onCreate() {
        super.onCreate()

        MiSnapDigitalIdentityBridge.configuration =
            DigitalIdentityConfiguration().apply {
                // Required for Redirect providers. Must match the redirect intent-filter.
                redirectUri = REDIRECT_URI

                // Optional: timeout for the Start handoff (milliseconds).
                // startVerificationTimeoutMs = 60_000L

                // Optional: filter the providers catalog by country codes.
                // providerFilter = DigitalIdentityConfiguration.ProviderFilter().apply {
                //     countries = listOf("nl")
                // }
            }

        // POST Start with the SDK payload. Return the raw, unmodified Start JSON.
        MiSnapDigitalIdentityBridge.startVerificationHandler = { payload ->
            mySessionCoordinator.start(payload)
        }

        // SDK launched Redirect / QR / Push. Start polling.
        MiSnapDigitalIdentityBridge.onVerificationStarted = { session ->
            mySessionCoordinator.onVerificationStarted(session)
        }
    }

    companion object {
        // Must match the intent-filter on
        // [com.miteksystems.misnap.examples.activity.DigitalIdentityRedirectActivity].
        const val REDIRECT_URI = "yourapp://digitalidentity/redirect"
    }
}
