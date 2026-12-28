package com.miteksystems.misnap.examples.serverconnection

import com.miteksystems.misnap.core.serverconnection.DigitalIdentityV2StartRequest
import com.miteksystems.misnap.core.serverconnection.DigitalIdentityV2UserInfoRequest

/**
 * This example demonstrates how to build HTTP request payloads that can be used with the Mobile
 * Verify Digital Identity V2 API.
 *
 * Two calls need a request body:
 * - Start the verification: `POST /api/verify/v2/eid/start`, body from
 *   [DigitalIdentityV2StartRequest].
 * - Get the verified user data: `POST /api/verify/v2/eid/sessions/{sessionId}/userinfo`, body from
 *   [DigitalIdentityV2UserInfoRequest].
 *
 * The other two calls are GET requests and need no body:
 * - Get the providers list: `GET /api/verify/v2/eid/providers`.
 * - Check the session status: `GET /api/verify/v2/eid/sessions/{sessionId}`.
 *
 * @see [DigitalIdentityV2StartRequest] and [DigitalIdentityV2UserInfoRequest] for the full list of
 *  properties used to build each payload.
 */
object DigitalIdentityV2RequestExamples {

    /**
     * Builds the body to start the verification.
     *
     * [encryptedPayload] is the encrypted data MiSnap SDK creates from the user's choice:
     * - Activity and Fragment integrations receive it in
     *   [com.miteksystems.misnap.digitalidentity.MiSnapDigitalIdentityBridge.startVerificationHandler].
     * - Science integrations get it from
     *   [com.miteksystems.misnap.digitalidentity.MiSnapDigitalIdentityController.getVerificationSessionStartPayload].
     *
     * The other values are optional. Leave them `null` if you don't use them.
     */
    fun buildStartRequestBody(
        encryptedPayload: String,
        requestedLoa: String? = null,
        requestedClaims: List<String>? = null,
        customerReferenceId: String? = null,
    ): String {
        val requestBody = DigitalIdentityV2StartRequest(
            encryptedPayload = encryptedPayload,
            requestedLoa = requestedLoa,
            requestedClaims = requestedClaims,
            customerReferenceId = customerReferenceId,
        ).getRequest()
        // Replace with your implementation: POST requestBody to /api/verify/v2/eid/start.
        // Give the response JSON back to MiSnap SDK exactly as received from that endpoint.
        return requestBody
    }

    /**
     * Builds the body to get the verified user data.
     *
     * Call this only when the session status is `COMPLETED`. The [sessionId] goes in the URL, not
     * in the body. [customerReferenceId] is optional.
     */
    fun buildUserInfoRequestBody(
        sessionId: String,
        customerReferenceId: String? = null,
    ): String {
        val requestBody = DigitalIdentityV2UserInfoRequest(
            customerReferenceId = customerReferenceId,
        ).getRequest()
        val userInfoPath = "/api/verify/v2/eid/sessions/$sessionId/userinfo"
        // Replace with your implementation: POST requestBody to userInfoPath.
        return requestBody
    }
}
