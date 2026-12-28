package com.miteksystems.misnap.examples.digitalidentity

import com.miteksystems.misnap.digitalidentity.DigitalIdentityProvider
import com.miteksystems.misnap.digitalidentity.DigitalIdentityVerificationSession
import com.miteksystems.misnap.digitalidentity.MiSnapDigitalIdentityBridge

/**
 * This example assumes that you use an app server, which we call your backend, that routes the
 * interaction between your app and the Mitek Identity Cloud API.
 *
 * This example demonstrates a host-side coordinator that calls your backend's Start endpoint, polls
 * the session status, and call the session finish.
 * It is best suited for Activity-based and Fragment-based integrations that use
 * [MiSnapDigitalIdentityBridge].
 *
 * Use it as a guide, and adapt it to your app's needs. It is not a required pattern. Wire it from
 * [MyApplication] through [MiSnapDigitalIdentityBridge.startVerificationHandler] and
 * [MiSnapDigitalIdentityBridge.onVerificationStarted].
 *
 * > NOTE: This sample requires a backend and is not a runnable end-to-end integration.
 * > Replace every stub method with your implementation.
 *
 * Contract:
 * 1. [start] is invoked from [MiSnapDigitalIdentityBridge.startVerificationHandler]. POST Start results,
 *    should return the raw Start JSON response.
 * 2. [onVerificationStarted] is invoked from [MiSnapDigitalIdentityBridge.onVerificationStarted]
 *    after the SDK has parsed Start response and launched the verification flow. From that response use
 *    [DigitalIdentityVerificationSession.sessionId] and
 *    [DigitalIdentityVerificationSession.polling] (`intervalMs` / `maxDurationMs`) to set up the polling
 *    calls to you backend's endpoint.
 * 3. Wait one `polling.intervalMs` before the first poll. Stop polling after
 *    `polling.maxDurationMs` without a terminal status.
 * 4. On terminal status (`COMPLETED`, `FAILED`, `EXPIRED`, `CANCELLED`) response from polling: store it in
 *    [lastTerminalStatus] and call [MiSnapDigitalIdentityBridge.finishSession], or
 *    Call [stopPolling] when the workflow Activity returns before polling ends.
 * 5. At this point [MiSnapWorkflowActivity.Result] contains the Digital Identity result (`sessionId`)
 *    which you can use to get the user information from the User Info end-point from you backend.
 *
 * > TIP: For Redirect flows, defer [MiSnapDigitalIdentityBridge.finishSession] until the redirect
 * > brings your app back (see [onRedirectReturned]). For QR and Push, you can call it as soon as
 * > polling reaches a terminal status. If your app handles the MiSnap result with code that is not
 * > lifecycle-aware (for example `observeForever`), consider waiting until your app is in the
 * > foreground before calling it.
 */
class MySessionCoordinator {

    /**
     * True from [onVerificationStarted] until [stopPolling] or [MiSnapDigitalIdentityBridge.finishSession]
     * is called. Stays true while a Redirect terminal finish waits for [onRedirectReturned].
     */
    @Volatile
    var hasActiveSession: Boolean = false
        private set

    /**
     * Terminal status reported by the last polling run, or `null` while polling has not reached one.
     * Read it when the MiSnap result is ready: request User Info only when it is `COMPLETED`.
     */
    @Volatile
    var lastTerminalStatus: DigitalIdentityVerificationSession.Status? = null
        private set

    @Volatile
    private var isAwaitingRedirectReturn: Boolean = false

    /**
     * Called from [MiSnapDigitalIdentityBridge.startVerificationHandler].
     * POST Start through your backend and return the raw Start JSON. Do not begin polling here.
     */
    suspend fun start(payload: String): Result<String> {
        stopPolling()
        lastTerminalStatus = null

        val startResponseJson = callStartEndpoint(payload).getOrElse { error ->
            return Result.failure(error)
        }
        return Result.success(startResponseJson)
    }

    /**
     * Called from [MiSnapDigitalIdentityBridge.onVerificationStarted] after the SDK opened the
     * provider's verification (Redirect, QR, or Push).
     */
    fun onVerificationStarted(session: DigitalIdentityVerificationSession) {
        hasActiveSession = true
        isAwaitingRedirectReturn =
            session.flowType == DigitalIdentityProvider.FlowType.REDIRECT
        // Wait one polling.intervalMs before the first poll.
        // Stop polling after polling.maxDurationMs without a terminal status.
        startPolling(session)
    }

    /**
     * Stop polling and clear session flags.
     */
    fun stopPolling() {
        hasActiveSession = false
        isAwaitingRedirectReturn = false

        // Replace with your implementation: cancel the background poll mechanism you started.
    }

    /**
     * Call when your app receives the redirect deeplink, that is, when the user comes back from the
     * provider's web page. Call it after the MiSnap workflow is back in the foreground.
     * If polling already reached a terminal status, this calls [MiSnapDigitalIdentityBridge.finishSession]
     * now. Otherwise polling keeps running and the next terminal status calls it right away.
     */
    fun onRedirectReturned() {
        isAwaitingRedirectReturn = false
        if (!hasActiveSession || lastTerminalStatus == null) {
            return
        }
        hasActiveSession = false
        MiSnapDigitalIdentityBridge.finishSession()
    }

    /**
     * Replace with your implementation: Call to Start end-point through your backend.
     */
    private suspend fun callStartEndpoint(payload: String): Result<String> {
        // Replace with your implementation: Call to your backend's Start endpoint.
        return Result.success("Start JSON response")
    }

    /**
     * Replace with your implementation: poll the session status through your backend.
     *
     * Guidelines:
     * - Wait one `session.polling.intervalMs` before the first poll, and keep that interval between
     *   polls. Some providers reject status checks that come too early or too often.
     * - Stop when `session.polling.maxDurationMs` elapses without a terminal status. The session is
     *   not expected to end after that time.
     * - Run the status checks in the background, with the approach that fits your app. The user is
     *   with the provider while you poll, so your app is often in the background.
     * - `AWAITING_USER_ACTION`, `AUTHENTICATING`, `PROCESSING`: the session is still running; check
     *   again after `session.polling.intervalMs`.
     * - A failed status check (for example no network) is not an outcome: the session is still
     *   running, so keep polling at the next interval.
     * - On a terminal status: call [handleTerminalStatus] with that status.
     */
    private fun startPolling(session: DigitalIdentityVerificationSession) {
        // Replace with your implementation: schedule the first poll after
        // session.polling.intervalMs. session.sessionId / session.polling are available here.
    }

    /**
     * Replace with your implementation: request User Info end-point through your backend. Call it only after
     * the MiSnap result arrived and [lastTerminalStatus] is `COMPLETED`. Pass [sessionId] to your
     * backend so it can request the verified user data.
     */
    suspend fun requestUserInfo(sessionId: String): Result<String> {
        // Replace with your implementation: request User Info end-point for [sessionId] through your backend.
        return Result.success("User Info JSON response")
    }

    /**
     * Call when polling reports a terminal status (`COMPLETED`, `FAILED`, `EXPIRED`, or `CANCELLED`).
     * Stores it in [lastTerminalStatus]. If this is a Redirect flow and the user has not returned yet,
     * keep [hasActiveSession] true so [onRedirectReturned] can call
     * [MiSnapDigitalIdentityBridge.finishSession] later. Otherwise call finishSession now.
     */
    private fun handleTerminalStatus(status: DigitalIdentityVerificationSession.Status) {
        lastTerminalStatus = status
        if (isAwaitingRedirectReturn) {
            // Replace with your implementation: clear the session id so an interrupted poll does
            // not reschedule, but keep hasActiveSession true until onRedirectReturned.
            return
        }
        hasActiveSession = false
        MiSnapDigitalIdentityBridge.finishSession()
    }
}
