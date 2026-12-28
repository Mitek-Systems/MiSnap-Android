# MiSnap SDK v5.14.0 Fragment Integration Guide

This guide is targeted towards developers who want to integrate the MiSnap SDK in **single-activity architecture** applications. Please see the in-code documentation for the full list of `Fragment`s available in the MiSnap SDK.

Please see the [customization guide](./customization_guide.md) for information on how to customize the SDK.

# Table of Contents

[Dependencies](#dependencies)

[Integration using Navigation Graphs (recommended)](#integration-using-navigation-graphs) 
  * [Overview](#overview)
  * [Integration](#integration)

[Integration using Fragment Transaction](#integration-using-fragment-transactions)
  * [Overview](#overview-1)
  * [Integration](#integration-1)

[Digital Identity](#digital-identity)
* [What you need to build](#what-you-need-to-build)
* [Integration steps](#integration-steps)
* [Step 1: Configure the bridge](#step-1-configure-the-bridge)
* [Step 2: Handle the redirect back to your app](#step-2-handle-the-redirect-back-to-your-app)
* [Step 3: Host the flow and start a session](#step-3-host-the-flow-and-start-a-session)
* [Step 4: Poll the session and finish it](#step-4-poll-the-session-and-finish-it)
* [Step 5: Handle results and errors](#step-5-handle-results-and-errors)

- - - -

# Dependencies

The easiest way to integrate the MiSnap SDK is to add the following to the integrating module's `build.gradle`:
```groovy
dependencies {
    // Use this for check + id sessions
    implementation "com.miteksystems.misnap:document:5.14.0"

    // Use this for document classification
    implementation "com.miteksystems.misnap:classifier:5.14.0"

    // Use this for barcode sessions
    implementation "com.miteksystems.misnap:barcode:5.14.0"

    // Use this for selfie + voice sessions
    implementation "com.miteksystems.misnap:biometric:5.14.0"

    // Use this for selfie sessions
    implementation "com.miteksystems.misnap:face:5.14.0"

    // Use this for voice sessions
    implementation "com.miteksystems.misnap:voice:5.14.0"

    // Use this for automatically getting the nfc credentials and then reading the chip
    implementation "com.miteksystems.misnap:combined-nfc:5.14.0"

    // Use this for only reading the nfc chip
    implementation "com.miteksystems.misnap:nfc:5.14.0"

    // Use this for Digital Identity sessions
    implementation "com.miteksystems.misnap:digital-identity:5.14.0"
}
```
> NOTE: a typical MiSnap SDK integration won't need all of the above dependencies, it is advised to only include the dependencies needed for the features you plan to use from the MiSnap SDK to reduce the size of your application.

To integrate the MiSnap SDK without having access to an external Maven server, please see [this FAQ](../README.md#how-to-integrate-the-misnap-sdk-without-having-access-to-a-remote-maven-repository).

- - - -

# Integration using Navigation Graphs

## Overview

The MiSnap SDK provides out-of-the-box support for `Jetpack Navigation`. The `workflow` module comes with the following navigation graphs:

* **barcode_session_flow** - includes the help, barcode analysis, failover, and review screens.
* **document_session_flow** - includes the help, document analysis, failover, and review screens.
* **face_session_flow** - includes the help, face analysis, failover, and review screens.
* **nfc_reader_flow** - includes the NFC selection, manual entry/review, and NFC reader screens.
* **voice_session_flow** - includes the help, password phrase selection and voice analysis screens.
* **digital_identity_flow** - includes the providers, confirm, and verification status screens.

## Integration

1. Include the existing navigation graphs.

2. Create a `MiSnapSettings` instance containing a valid MiSnap license and apply it to the `MiSnapWorkflowViewModel`.

3. Register to observe `LiveData` updates from `results` and `errors` from the `MiSnapWorkflowViewModel`.

4. Call the start destination of the included navigation graph.

Please see `examples/fragment/AnalysisFragmentNavigation.kt` for the full code sample.

Please see the in-code documentation for more details and the full API.

- - - -

# Integration using Fragment Transactions

## Overview
Although it is recommended to integrate the MiSnap SDK with `Jetpack Navigation`, it can alternatively be integrated using a `FragmentManager` and creating `FragmentTransactions` with `workflow` module's standalone fragments.

Internally, the MiSnap SDK uses navigation graphs to conduct the fragments navigation. When a navigation fails, the MiSnap SDK produces a `NavigationError` event which can be observed to drive the navigation manually.

## Integration
1. Create a `MiSnapSettings` instance containing a valid MiSnap license and apply it to the `MiSnapWorkflowViewModel`.

2. Register to observe `LiveData` updates from `navigationErrors`, `results`, and `errors` from the `MiSnapWorkflowViewModel`.

3. Start the workflow by performing a `FragmentTransaction` with the initial fragment destination, e.g. `HelpFragment`.

4. Handle the `NavigationError` events from the `MiSnapWorkflowViewModel` to determine the next fragment destination and perform a new `FragmentTransaction` accordingly.

Please see `examples/fragment/AnalysisFragmentTransaction.kt` for the full code sample.

Please see the in-code documentation for more details and the full API.

- - - -

# Digital Identity

Digital Identity lets your users prove who they are with an identity they already have, such as a
national electronic ID, a bank ID, or a digital identity wallet. If this is your first time with
Digital Identity, read [Digital Identity Basics](./digital_identity_basics.md) first: it explains
who takes part, how a session works, and the verification flow types.

> NOTE: **Digital Identity is different from the other MiSnap use cases.** A Digital Identity
> session **cannot complete without your backend**: your app must talk to your backend while the
> session is running, and your backend talks to the Mitek Identity Cloud API.

## What you need to build

The MiSnap SDK owns the screens and the hand-off to the identity provider. Your app and backend own
everything that needs a network connection.

| Area | Owner |
|---|---|
| Providers, user data form, confirmation, and waiting screens | MiSnap SDK |
| Encrypted request data for the Start call | MiSnap SDK |
| Opening the provider's page, wallet app, or showing the Push code | MiSnap SDK |
| Backend endpoints that call the Mitek Identity Cloud API (providers, Start, session status, user info) | Your backend |
| Connecting the MiSnap SDK to your backend through `MiSnapDigitalIdentityBridge` | Your app |
| Hosting the Digital Identity screens in your Activity | Your app |
| Polling the session status and telling the SDK when the session ends | Your app |
| Bringing the user back to the session after a Redirect flow | Your app |

> NOTE: The code samples under `examples/fragment/DigitalIdentityFragmentNavigation.kt`,
> `examples/fragment/DigitalIdentityFragmentTransaction.kt`, and `examples/digitalidentity/` are
> reference skeletons. They need a backend and are not runnable end to end.

## Integration steps

Add the `com.miteksystems.misnap:digital-identity` dependency (see [Dependencies](#dependencies)),
then follow these steps. The diagram shows where each MiSnap SDK API is used during a session.

> NOTE: In the diagram, **Your backend** is your app server. For each call shown, your backend
> talks to the Mitek Identity Cloud API endpoint and returns that respective response
> to your app.

```mermaid
sequenceDiagram
  participant App as Your app
  participant SDK as MiSnap SDK
  participant Backend as Your backend
  App->>Backend: GET providers
  App->>SDK: MiSnapDigitalIdentityBridge.reset() + configuration.providers
  App->>SDK: Navigate to digital_identity_flow (DIGITAL_IDENTITY use case)
  SDK->>App: startVerificationHandler(encrypted payload)
  App->>Backend: POST Start
  Backend-->>App: Start response JSON
  App-->>SDK: Result.success(Start response JSON)
  SDK->>App: onVerificationStarted(DigitalIdentityVerificationSession)
  loop until a terminal status
    App->>Backend: GET session status
  end
  App->>SDK: MiSnapDigitalIdentityBridge.finishSession()
  SDK-->>App: MiSnapWorkflowViewModel.results: MiSnapFinalResult.DigitalIdentitySession
  alt status is COMPLETED
    App->>Backend: POST User Info
  else any other terminal status
    App->>App: Show that the user was not verified
  end
```

## Step 1: Configure the bridge

`MiSnapDigitalIdentityBridge` connects the MiSnap SDK to your app. Configure it once in a
long-lived component, such as your `Application`. Do not configure it in an Activity or Fragment,
because their lifecycle can end while the session is still running.

1. Set `MiSnapDigitalIdentityBridge.configuration` to a `DigitalIdentityConfiguration`.
2. Set `MiSnapDigitalIdentityBridge.startVerificationHandler`. The SDK calls it with the encrypted
   request data when the user confirms a provider. Your app:
   - sends the data to your backend, which calls the Mitek Identity Cloud API Start endpoint;
   - returns `Result.success` with the **raw, unmodified** Start response JSON, or `Result.failure`
     to end the session.
3. Set `MiSnapDigitalIdentityBridge.onVerificationStarted`. The SDK calls it after it opened the
   provider's page or app, with a `DigitalIdentityVerificationSession` object. This is the signal to
   start polling (see [Step 4](#step-4-poll-the-session-and-finish-it)).

`DigitalIdentityConfiguration` options:

| Property | Required | Purpose |
|---|---|---|
| `providers` | Yes, set before each session | Raw providers catalog JSON returned by your backend. |
| `redirectUri` | Yes, when the catalog has Redirect providers | Your app's redirect URI (see [Step 2](#step-2-handle-the-redirect-back-to-your-app)). |
| `startVerificationTimeoutMs` | No | How long the SDK waits for `MiSnapDigitalIdentityBridge.startVerificationHandler` to return. |
| `providerFilter` | No | Shows only providers for the listed countries (`ProviderFilter.countries`). |

> NOTE: The SDK expects `providers` to keep the shape and format of the Mitek Identity Cloud API
> providers endpoint response. You may filter which providers
> are in the list before you pass it, but do not change the JSON structure, otherwise the session
> fails to start.

Please see `examples/digitalidentity/MyApplication.kt` for a sample suggestion.

## Step 2: Handle the redirect back to your app

In a Redirect flow, the provider's web page sends the user to `DigitalIdentityConfiguration.redirectUri`
when they finish. Your app must catch that URI and bring the user back to the running session.

To do that you **must** declare an `intent-filter` for
`DigitalIdentityConfiguration.redirectUri` on an Activity. That Activity **must** bring back the
Activity that hosts the MiSnap screens **without terminating or recreating the ongoing MiSnap
workflow**.

In a Fragment-based integration, the simplest way is to use your host Activity as the redirect
target:

1. Declare the `intent-filter` on your host Activity with an app-owned URI, for example
   `yourapp://digitalidentity/redirect`, and use the same value in
   `DigitalIdentityConfiguration.redirectUri`.
2. Set the host Activity's `launchMode` (E.g. to `singleTop` or similar), so the
   redirect reuses the existing instance instead of creating a new one. Pick the mode that fits
   your app.
3. Handle the redirect in `onNewIntent` (and in `onCreate` on a fresh start). Do not navigate to the
   Digital Identity flow again, the MiSnap waiting screen should still be there.

Alternatively, use a small redirect Activity that starts your host Activity with
`FLAG_ACTIVITY_CLEAR_TOP | FLAG_ACTIVITY_SINGLE_TOP` and then finishes.

> WARNING: Ignore any query parameters on the redirect URI. Only your backend's polling decides the
> outcome of the session.

> NOTE: QR and Push flows cannot send the user back to your app. The waiting screen stays up until
> polling reports that the session ended or the user leaves the workflow.

Please see `examples/fragment/DigitalIdentityFragmentNavigation.kt` for the code sample.

## Step 3: Host the flow and start a session

1. Get `MiSnapWorkflowViewModel` from the **Activity** `ViewModelProvider`.
2. Load the providers catalog through your backend.
3. Make sure nothing from a previous session is still running: stop checking the status of the
   previous session, and ignore any request to start a verification that is still waiting for an
   answer. Then call `MiSnapDigitalIdentityBridge.reset()`.
4. Set `MiSnapDigitalIdentityBridge.configuration.providers` to the raw providers catalog JSON
   obtained from your backend.
5. Apply `MiSnapSettings` with `MiSnapSettings.UseCase.DIGITAL_IDENTITY` to the
   `MiSnapWorkflowViewModel`, then navigate to `@navigation/digital_identity_flow` included in your
   nav graph, as described in [Integration using Navigation Graphs](#integration-using-navigation-graphs).

If you use Fragment transactions instead, observe `MiSnapWorkflowViewModel.navigationErrors` and
show the Digital Identity screens yourself, as described in
[Integration using Fragment Transactions](#integration-using-fragment-transactions).

> TIP: For the best experience, show the Digital Identity screens full screen in your host Activity.

> NOTE: Use `MiSnapDigitalIdentityBridge.reset()` between sessions. Use
> `MiSnapDigitalIdentityBridge.clear()` only when you want to remove the configuration and both
> `MiSnapDigitalIdentityBridge.startVerificationHandler` and
> `MiSnapDigitalIdentityBridge.onVerificationStarted`.

> NOTE: A Digital Identity session is designed to verify the user on its own, with their identity
provider. If you also need other steps, for example a selfie session, you can still add Digital
Identity as one step of a combined workflow. See
`examples/advanced/CombinedWorkflowIntegrationActivity.kt` for a combined workflow example.

Please see `examples/fragment/DigitalIdentityFragmentNavigation.kt` and
`examples/fragment/DigitalIdentityFragmentTransaction.kt` for the code samples.

## Step 4: Poll the session and finish it

After `MiSnapDigitalIdentityBridge.onVerificationStarted` is called it is time to start polling,
while the user is busy with the identity provider verification and your app is often in the
background. **Polling** is how your app learns the status of the current session: your app asks
your backend for the session status at a fixed interval until the status is terminal. The MiSnap
SDK passes the interval and the maximum polling time to
`MiSnapDigitalIdentityBridge.onVerificationStarted`, in
`DigitalIdentityVerificationSession.polling` (`intervalMs`, `maxDurationMs`). See
`DigitalIdentityVerificationSession.Status` for the status values; `COMPLETED`, `FAILED`,
`EXPIRED`, and `CANCELLED` are terminal. Your app **must** poll through your backend until a
terminal status comes.

1. Wait one `DigitalIdentityVerificationSession.polling.intervalMs` before the first status check,
   and keep that interval between checks.
2. On each status check, act on the status your backend returns:

   | Status | What it means | What your app does |
   |---|---|---|
   | `AWAITING_USER_ACTION`, `AUTHENTICATING`, `PROCESSING` | The session is still running: the user is still with the provider, or the Mitek Identity Cloud API is still processing the result. | Keep polling. Check again after `intervalMs`. |
   | `COMPLETED`, `FAILED`, `EXPIRED`, `CANCELLED` | The session ended (terminal status). | Stop polling and finish the session (see item 4). |

   If a status check itself fails (for example, there is no network), it is not an outcome. The
   session is still running on the Mitek Identity Cloud API, so keep polling at the next interval.
3. Stop when `DigitalIdentityVerificationSession.polling.maxDurationMs` has passed without a
   terminal status, and call `MiSnapDigitalIdentityBridge.finishSession()` so the waiting screen
   closes. Treat it as not verified.
4. When the status is terminal (`COMPLETED`, `FAILED`, `EXPIRED`, or `CANCELLED`), call
   `MiSnapDigitalIdentityBridge.finishSession()`.
   > TIP: For Redirect flows, defer `finishSession` until the redirect brings your app back (see
   > [Step 2](#step-2-handle-the-redirect-back-to-your-app)). For QR and Push, you can call it as
   > soon as polling reaches a terminal status. If your app handles the MiSnap result with code that
   > is not lifecycle-aware (for example `observeForever`), consider waiting until your app is in
   > the foreground before calling it.

Please see `examples/digitalidentity/MySessionCoordinator.kt` for the code sample.

## Step 5: Handle results and errors

Once the session ended, the results arrive through the `MiSnapWorkflowViewModel` `LiveData` you
observe: `MiSnapWorkflowViewModel.results` for success and `MiSnapWorkflowViewModel.error` for
errors.

* **Session ended:** `MiSnapWorkflowViewModel.results` emits
  `MiSnapFinalResult.DigitalIdentitySession`, with the `sessionId` of the verification session. It
  arrives for every terminal status, so check your polling outcome: only when the status was
  `COMPLETED`, use that `sessionId` to request the verified user data (User Info) through your
  backend. The MiSnap SDK result does not include the user data.
* **User leaves:** The MiSnap SDK cannot tell when the user gives up with the provider, for example
  by closing the provider's page, returning from the wallet app without approving, or ignoring the
  Push request. Users who give up usually press Back on the waiting screen. Your host Activity
  handles that Back press, and the MiSnap SDK sends no result for it, so stop your polling there.
* **Digital Identity errors:** `MiSnapWorkflowError.DigitalIdentity` subtypes. The most common ones:

| Error | What happened | What you can do |
|---|---|---|
| `MissingProviders` | `DigitalIdentityConfiguration.providers` was not set. | Set the providers catalog before each session. |
| `ProvidersParsing`, `EmptyProviders` | The catalog could not be read, or no provider is left after filtering. | Check the catalog your backend returns and `DigitalIdentityConfiguration.providerFilter`. |
| `MissingRedirectUri`, `InvalidRedirectUri` | The catalog has Redirect providers but `DigitalIdentityConfiguration.redirectUri` is missing or invalid. | Set a valid redirect URI. |
| `StartVerificationHandlerMissing`, `OnVerificationStartedMissing` | The bridge handlers are not registered. | Set both handlers. |
| `StartVerificationFailed` | The verification could not be started or completed (Start handler failed, the provider page or app could not be opened, or `finishSession` was called too early). | Check your Start handler and flow launch. |
| `StartVerificationTimeout` | `MiSnapDigitalIdentityBridge.startVerificationHandler` did not return in time. | Check your backend, or raise `DigitalIdentityConfiguration.startVerificationTimeoutMs`. |
| `SessionDataInvalidJson`, `SessionDataInvalidPayload` | The Start response returned to the SDK could not be read. | Return the Start response body exactly as received. |

Please see the in-code documentation of `MiSnapWorkflowError.DigitalIdentity` for the full list.

- - - -
