package com.miteksystems.misnap.examples.activity

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import com.miteksystems.misnap.examples.digitalidentity.MyApplication
import com.miteksystems.misnap.workflow.MiSnapWorkflowActivity

/**
 * This example assumes that you use an app server, which we call your backend, that routes the
 * interaction between your app and the Mitek Identity Cloud API.
 *
 * This example demonstrates a lightweight redirect Activity for Activity-based Digital Identity
 * integrations. It is best suited when you launch [MiSnapWorkflowActivity] and your providers
 * catalog includes Redirect providers: the browser must return to your app, and that return must
 * bring back the running workflow instead of starting a new one.
 *
 * Use it as a guide, and adapt it to your app's needs. It is not a required pattern. The Activity
 * opened by the redirect `intent-filter` **must** bring back the running [MiSnapWorkflowActivity]
 * **without terminating or recreating the ongoing MiSnap workflow**. This sample starts
 * [MiSnapWorkflowActivity] with `FLAG_ACTIVITY_CLEAR_TOP | FLAG_ACTIVITY_SINGLE_TOP` and finishes.
 *
 * > NOTE: This sample requires a backend and is not a runnable end-to-end integration.
 *
 * Register this Activity in your AndroidManifest for the same URI as
 * [MyApplication.REDIRECT_URI] /
 * [com.miteksystems.misnap.digitalidentity.DigitalIdentityConfiguration.redirectUri]:
 *
 * ```xml
 * <activity
 *     android:name=".activity.MyRedirectActivity"
 *     android:exported="true"
 *     android:theme="@android:style/Theme.NoDisplay">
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
 * Behavior:
 * 1. If a Digital Identity poll is still active, bring [MiSnapWorkflowActivity] back.
 * 2. Otherwise open your preferred app's screen (E.g. your main activity). Do not start a new Digital Identity
 *    session from a redirect.
 * 3. Call your session coordinator's `onRedirectReturned()` method so a deferred
 *    [com.miteksystems.misnap.digitalidentity.MiSnapDigitalIdentityBridge.finishSession] can run.
 * 4. Finish immediately after starting the target.
 */
class MyRedirectActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val application = application as MyApplication
        val sessionCoordinator = application.mySessionCoordinator
        val returnToWorkflow = sessionCoordinator.hasActiveSession

        val targetIntent = if (returnToWorkflow) {
            Intent(this, MiSnapWorkflowActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            }
        } else {
            packageManager.getLaunchIntentForPackage(packageName)
        }
        targetIntent?.let(::startActivity)

        if (returnToWorkflow) {
            sessionCoordinator.onRedirectReturned()
        }
        finish()
    }
}
