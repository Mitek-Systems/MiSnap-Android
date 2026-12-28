# MiSnap SDK v5.14.0 Science Integration Guide

This guide is targeted towards customers who want to integrate **MiSnap's base processing** without the default workflow shipped with the MiSnap SDK.

# Table of Contents
[Introduction](#introduction)
[Checks Analysis](#checks-analysis)
* [Dependencies](#dependencies)
* [Start Image Analysis](#start-image-analysis)

[Identity Documents Analysis](#identity-documents-analysis)
* [Dependencies](#dependencies-1)
* [Start Image Analysis](#start-image-analysis-1)

[Barcode Analysis](#barcode-analysis)
* [Dependencies](#dependencies-2)
* [Start Image Analysis](#start-image-analysis-2)

[Face Analysis](#face-analysis)
* [Dependencies](#dependencies-3)
* [Start Image Analysis](#start-image-analysis-3)

[Voice Processing](#voice-processing)
* [Dependencies](#dependencies-4)
* [Starting Voice Processing](#starting-voice-processing)

[NFC Reading](#nfc-reading)
* [Dependencies](#dependencies-5)
* [Start Reading NFC](#start-reading-nfc)

[Getting Device Metadata](#getting-device-metadata)
* [Dependencies](#dependencies-6)
* [Retrieve the Device Metadata](#retrieve-the-device-metadata)

[Digital Identity](#digital-identity)
* [What you need to build](#what-you-need-to-build)
* [Dependencies](#dependencies-7)
* [Integration steps](#integration-steps)
* [Step 1: Create the controller](#step-1-create-the-controller)
* [Step 2: Handle the redirect back to your app](#step-2-handle-the-redirect-back-to-your-app)
* [Step 3: Show the providers and start the verification](#step-3-show-the-providers-and-start-the-verification)
* [Step 4: Poll the session and end it](#step-4-poll-the-session-and-end-it)
* [Step 5: Handle results and errors](#step-5-handle-results-and-errors)

- - - -

# Introduction

Document, barcode, and face analysis use `MiSnapController` in the `controller` module to determine whether the provided frame is good enough or not. The `controller` module is built on top of the `document-analysis`, `barcode-analysis`, and `face-analysis` science modules and provides an easy opt-out option with a consistent API and additional business logic for the selection of a high quality frame.

Developers can, however, choose to integrate the science modules alone, but in doing so lose the high quality frame selection capabilities as the science modules only return the raw Image Quality Analysis (IQA) values. This guide provides the integration steps for an integration at the `controller` level.

_Warning: These integrations methods are not compatible with the `Real-Time Security` feature._

# Checks Analysis

Check analysis uses `MiSnapController` with the `document-analysis` science module.

## Dependencies

Add the following to your `build.gradle`:

```groovy
dependencies {
    implementation "com.miteksystems.misnap:controller:5.14.0"
    implementation "com.miteksystems.misnap:document-analysis:5.14.0"
}
```

## Start Image Analysis

1. Create a `MiSnapSettings` instance with the appropriate `MiSnapSettings.UseCase` (e.g., `MiSnapSettings.UseCase.CHECK_FRONT`) and a valid MiSnap license.
2. Create a `MiSnapController` instance with the `MiSnapSettings` from the previous step.
3. Register to listen for `LiveData` updates for `MiSnapController.feedbackResult`, `MiSnapController.frameResult`, and `MiSnapController.errorResult`.
4. Create a `Frame` instance and call `MiSnapController.analyzeFrame` to start the analysis. The analysis will be performed asynchronously and the appropriate `LiveData` will start receiving updates.

See `examples/science/CheckAnalysis.kt` for a full code sample.

# Identity Documents Analysis

Identity documents analysis uses `MiSnapController` with the `document-analysis` science module.
You may optionally add `barcode-analysis` for barcode scanning, `feature-detector` for MRZ detection and `document-classifier` for document type classification.

## Dependencies

```groovy
dependencies {
    implementation "com.miteksystems.misnap:controller:5.14.0"
    implementation "com.miteksystems.misnap:document-analysis:5.14.0"

    // Optional barcode scanner dependency
    implementation "com.miteksystems.misnap:barcode-analysis:5.14.0"
    
    // Optional MRZ detector dependency
    implementation "com.miteksystems.misnap:feature-detector:5.14.0"

    // Optional document classifier dependency
    implementation "com.miteksystems.misnap:document-classifier:5.14.0"
}
```

## Start Image Analysis

1. Create a `MiSnapSettings` instance with the appropriate `MiSnapSettings.UseCase` (e.g., `MiSnapSettings.UseCase.ID_FRONT`, `MiSnapSettings.UseCase.ID_BACK`, `MiSnapSettings.UseCase.PASSPORT`) and a valid MiSnap license.
2. Create a `MiSnapController` instance with the `MiSnapSettings` from the previous step.
3. Register to listen for `LiveData` updates for `MiSnapController.feedbackResult`, `MiSnapController.frameResult`, and `MiSnapController.errorResult`.
4. Create a `Frame` instance and call `MiSnapController.analyzeFrame` to start the analysis. The analysis will be performed asynchronously and the appropriate `LiveData` will start receiving updates.

See `examples/science/IdentityDocumentAnalysis.kt` for a full code sample.

# Barcode Analysis

Barcode analysis uses the `controller` module with the `barcode-analysis` science module.

## Dependencies

```groovy
dependencies {
    implementation "com.miteksystems.misnap:controller:5.14.0"
    implementation "com.miteksystems.misnap:barcode-analysis:5.14.0"
}
```

## Start Image Analysis

1. Create a `MiSnapSettings` instance with `MiSnapSettings.UseCase.BARCODE` and a valid MiSnap license.
2. Create a `MiSnapController` instance with the `MiSnapSettings` from the previous step.
3. Register to listen for `LiveData` updates for `MiSnapController.feedbackResult`, `MiSnapController.frameResult`, and `MiSnapController.errorResult`.
4. Create a `Frame` instance and call `MiSnapController.analyzeFrame` to start the analysis. The analysis will be performed asynchronously and the appropriate `LiveData` will start receiving updates.

See `examples/science/BarcodeAnalysis.kt` for a full code sample.

# Face Analysis

Face analysis uses the `controller` module with the `face-analysis` science module.

## Dependencies

```groovy
dependencies {
    implementation "com.miteksystems.misnap:controller:5.14.0"
    implementation "com.miteksystems.misnap:face-analysis:5.14.0"
}
```

## Start Image Analysis

1. Create a `MiSnapSettings` instance with `MiSnapSettings.UseCase.FACE` and a valid MiSnap license.
2. Create a `MiSnapController` instance with the `MiSnapSettings` from the previous step.
3. Register to listen for `LiveData` updates for `MiSnapController.feedbackResult`, `MiSnapController.frameResult`, and `MiSnapController.errorResult`.
4. Create a `Frame` instance and call `MiSnapController.analyzeFrame` to start the analysis. The analysis will be performed asynchronously and the appropriate `LiveData` will start receiving updates.

See `examples/science/FaceAnalysis.kt` for a full code sample.

# Voice Processing

Voice sessions don't go through the `MiSnapController` as they don't require a camera frame to work. Hence, the `voice-processor` module can directly be integrated into the customer's application without the `controller` module.

## Dependencies

The easiest way to integrate voice processing is to add the following to the integrating module's `build.gradle`:
```groovy
dependencies {
    implementation "com.miteksystems.misnap:voice-processor:5.14.0"
}
```

To integrate the MiSnap SDK without having access to an external Maven server, please see [this FAQ](../README.md#how-to-integrate-the-misnap-sdk-without-having-access-to-a-remote-maven-repository).

## Starting Voice Processing

1. Create a `MiSnapSettings` instance with the use case `UseCase.VOICE` and a valid MiSnap license.  Additionally, specify the `MiSnapSettings.Voice.Flow` for this session.

2. Create a `MiSnapVoiceProcessor` instance with the `MiSnapSettings` from the previous step.

3. Register to listen for `LiveData` updates for `MiSnapVoiceProcessor.events` and `MiSnapVoiceProcessor.results`.

Please see `examples/science/VoiceRecord.kt` for the full code sample.

Please see the in-code documentation for more details and the full API.
- - - -

# NFC Reading

NFC sessions don't go through the `MiSnapController` as they don't require a camera frame to work. Hence, the `nfc-reader` module can directly be integrated into the customer's application without the `controller` module.

## Dependencies

The easiest way to integrate NFC reading is to add the following to the integrating module's `build.gradle`:
```groovy
dependencies {
    implementation "com.miteksystems.misnap:nfc-reader:5.14.0"
}
```

To integrate the MiSnap SDK without having access to an external Maven server, please see [this FAQ](../README.md#how-to-integrate-the-misnap-sdk-without-having-access-to-a-remote-maven-repository).

## Start Reading NFC

1. Create a `MiSnapSettings` instance with the use case `UseCase.NFC` and a valid MiSnap license, and configure it with the appropriate `Mrz`; use `MrzData` for Passports and ID cards (including Resident Permits), use `Mrz1Line` for European Union Driver's Licenses.

2. Create a `MiSnapNfcReader` instance with the `MiSnapSettings` from the previous step.

3. Register to listen for `LiveData` updates for `MiSnapNfcReader.events`, `MiSnapNfcReader.completedEvent`, and `MiSnapNfcReader.errorEvents`.

4. Call `MiSnapNfcReader.start()` by passing an `Activity` and the `MiSnapSettings` from step 1. The appropriate `LiveData`s will start receiving updates during the reading process. 


Please see `examples/science/NfcRead.kt` for the full code sample.

Please see the in-code documentation for more details and the full API.

- - - -

# Getting Device Metadata
The MiSnap SDK provides the `DeviceInfoUtil` class to retrieve device metadata that adds an additional layer of security without adding additional friction by enrolling a device to be bound to a biometric in Mitek server products.

## Dependencies
The `DeviceInfoUtil` class is part of the `core` module of the MiSnap SDK, the `core` module of MiSnap is fundamental for the MiSnap SDK to work and as such it is available on all integration types.

## Retrieve the Device Metadata

1. Call the `DeviceInfoUtil.getDeviceInfo()` function and provide a valid MiSnap license.
2. Determine if the result is `DeviceInfoResult.Success` in which case the `deviceInfo` property will contain the device metadata, otherwise, handle the `DeviceInfoResult.Failure` accordingly.

Please see `examples/science/DeviceInfo.kt` for the full code sample.

Please see the in-code documentation for more details and the full API.

Please see this [FAQ](../README.md#what-device-info-is-collected-when-using-deviceinfoutil) for more information on how the device metadata collection works.
- - - -

# Digital Identity

Digital Identity lets your users prove who they are with an identity they already have, such as a
national electronic ID, a bank ID, or a digital identity wallet. If this is your first time with
Digital Identity, read [Digital Identity Basics](./digital_identity_basics.md) first: it explains
who takes part, how a session works, and the verification flow types.

In a Science integration you use `MiSnapDigitalIdentityController` and build your own
screens. The MiSnap SDK makes no network
calls and does not need the `INTERNET` permission.

> NOTE: **Digital Identity is different from the other MiSnap use cases.** A Digital Identity
> session **cannot complete without your backend**: your app must talk to your backend while the
> session is running, and your backend talks to the Mitek Identity Cloud API.

## What you need to build

Below are the responsibility tasks and the ownership of the components, 
distributed in the three phases described in
[How a Digital Identity session works](./digital_identity_basics.md#how-a-digital-identity-session-works).

| Phase | What happens | Who does it |
|---|---|---|
| 1. Choose a provider | Get the list of identity providers from your backend. | Your app |
| | Process the raw providers list and pass it as processed providers list. | MiSnap SDK |
| | Show the providers to user. | Your app |
| | If the provider needs user data, allow the user to input required data (E.g. In a form). | Your app |
| | Validate user data. | MiSnap SDK |
| 2. Start the verification | Turn the user's choice into encrypted request data. | MiSnap SDK |
| | Send the encrypted request data to backend to start the verification. | Your app |
| | Read the start verification response and tell your app how to open the provider. | MiSnap SDK |
| | Show a waiting screen and open the provider's web page or app (or show the Push code). | Your app |
| | After a Redirect flow, bring the user back to the waiting screen. | Your app |
| 3. Wait for the outcome | Check the session status until it ends (polling). | Your app, through your backend |
| | Close the waiting screen and get the verified user data. | Your app, through your backend |

> NOTE: The code sample `examples/science/MyDigitalIdentityVerification.kt` shows where each step of
> this guide goes in your code. It is a starting point, not a complete app: it cannot run a session
> on its own, because a real session also needs your backend and the screens you build.

## Dependencies

```groovy
dependencies {
    implementation "com.miteksystems.misnap:core:5.14.0"
    implementation "com.miteksystems.misnap:digital-identity-core:5.14.0"
}
```

Do not add `com.miteksystems.misnap:digital-identity` or `com.miteksystems.misnap:workflow`. They
contain the default Digital Identity screens, which a Science integration does not use.

> TIP: Custom Tabs (`androidx.browser`) is one way to open the provider's web page in a Redirect
> flow. You may use any approach that opens the URL.

## Integration steps

Add the dependencies above, then follow these steps. The diagram shows where each MiSnap SDK API is
used during a session.

> NOTE: In the diagram, **Your backend** is your app server. For each call shown, your backend
> forwards the request to the matching Mitek Identity Cloud API endpoint and returns that response
> to your app.

```mermaid
sequenceDiagram
  participant App as Your app
  participant SDK as MiSnap SDK
  participant Backend as Your backend
  App->>Backend: GET providers
  App->>SDK: MiSnapDigitalIdentityController.create(configuration, settings)
  App->>SDK: getProviders()
  opt the provider needs user data
    App->>App: Collect user data in your form
    App->>SDK: validateUserDataField(field, value) (optional)
  end
  App->>SDK: getVerificationSessionStartPayload(providerId, userData)
  SDK-->>App: Encrypted payload
  App->>Backend: POST Start
  Backend-->>App: Start response JSON
  App->>SDK: getVerificationSessionData(Start response JSON)
  SDK-->>App: DigitalIdentityVerificationSession
  App->>App: Open the Redirect, QR, or Push flow
  loop until a terminal status
    App->>Backend: GET session status
  end
  alt status is COMPLETED
    App->>Backend: POST User Info
  else any other terminal status
    App->>App: Show that the user was not verified
  end
```

## Step 1: Create the controller

1. Make sure nothing from a previous session is still running: stop checking the status of the
   previous session, and ignore any request to start a verification that is still waiting for an
   answer. Each session needs its own controller, so do not reuse the previous one.
2. Load the providers catalog through your backend.
3. Create a `DigitalIdentityConfiguration` with the options below.
4. Call `MiSnapDigitalIdentityController.create` with the configuration and `MiSnapSettings` with
   `MiSnapSettings.UseCase.DIGITAL_IDENTITY`. Handle every
   `MiSnapDigitalIdentityController.CreateResult.Failure` (see
   [Step 5](#step-5-handle-results-and-errors)).

`DigitalIdentityConfiguration` options:

| Property | Required | Purpose |
|---|---|---|
| `providers` | Yes | Raw providers catalog JSON returned by your backend. |
| `redirectUri` | Yes, when the catalog has Redirect providers | Your app's redirect URI (see [Step 2](#step-2-handle-the-redirect-back-to-your-app)). |
| `providerFilter` | No | Shows only providers for the listed countries (`ProviderFilter.countries`). |

> NOTE: The SDK expects `providers` to keep the shape and format of the Mitek Identity Cloud API
> providers endpoint response. You may filter which providers
> are in the list before you pass it, but do not change the JSON structure, otherwise
> `MiSnapDigitalIdentityController.create` fails.

> NOTE: `DigitalIdentityConfiguration.startVerificationTimeoutMs` is not used in a Science
> integration. It applies only to integrations that use `MiSnapDigitalIdentityBridge`.

## Step 2: Handle the redirect back to your app

In a Redirect flow, the provider's web page sends the user to `DigitalIdentityConfiguration.redirectUri`
when they finish. Your app must catch that URI and bring the user back to the running session.

To do that you **must** declare an `intent-filter` for
`DigitalIdentityConfiguration.redirectUri` on an Activity. That Activity **must** bring back the
Activity that shows your waiting screen **without terminating or recreating the ongoing session**.

The simplest way is to use the Activity that shows your waiting screen as the redirect target:

1. Declare the `intent-filter` on that Activity with an app-owned URI, for example
   `yourapp://digitalidentity/redirect`, and use the same value in
   `DigitalIdentityConfiguration.redirectUri`.
2. Set the Activity's `launchMode` (for example `singleTop`, `singleTask`, or `singleInstance`), so
   the redirect reuses the existing instance instead of creating a new one. Pick the mode that fits
   your app.
3. Handle the redirect in `onNewIntent` (and in `onCreate` on a fresh start). Do not start a new
   session; your waiting screen and polling should still be running.

Alternatively, use a small redirect Activity that starts your Activity with
`FLAG_ACTIVITY_CLEAR_TOP | FLAG_ACTIVITY_SINGLE_TOP` and then finishes.

> WARNING: Ignore any query parameters on the redirect URI. Only your backend's polling decides the
> outcome of the session (see [Step 4](#step-4-poll-the-session-and-end-it)).

> NOTE: QR and Push flows cannot send the user back to your app. The waiting screen stays up until
> polling reports that the session ended or the user leaves your waiting screen.

## Step 3: Show the providers and start the verification

1. Call `MiSnapDigitalIdentityController.getProviders` and show the list in your UI.
2. Optional: call `MiSnapDigitalIdentityController.isProviderSupported` before you collect user
   data, to check that the chosen provider can start a session.
3. If the provider asks for user data, your app needs to collect that data. Optional: call
   `MiSnapDigitalIdentityController.validateUserDataField` for each field while the user edits.
   Cross-field rules (`required`, `oneOf`, `anyOf`, `dependentRequired`) are checked only in the
   next step.
4. Call `MiSnapDigitalIdentityController.getVerificationSessionStartPayload` and handle
   `MiSnapDigitalIdentityController.StartPayloadResult.Failure`. `InvalidUserData` reports all the
   form errors together.
5. Send the encrypted payload to your backend's Start endpoint.
6. Pass the **raw, unmodified** Start response JSON to
   `MiSnapDigitalIdentityController.getVerificationSessionData` and handle
   `MiSnapDigitalIdentityController.SessionDataResult.Failure`.
7. Show your waiting screen and use the details from `DigitalIdentityVerificationSession.flowDetails` to open the provider's  verification flow:
   E.g. For:
   - Redirect: open `FlowDetails.Redirect.toRedirectUri()`, for example in a Custom Tab.
   - QR: open `FlowDetails.Qr.toDeepLinkUri()` with an `Intent.ACTION_VIEW` Intent.
   - Push: show `FlowDetails.Push.verificationCode` on your waiting screen, when present.

## Step 4: Poll the session and end it

After you open the provider's flow it is time to start polling, while the user is busy with the
identity provider verification and your app is often in the background. **Polling** is how your app
learns the status of the current session: your app asks your backend for the session status at a
fixed interval until the status is terminal. The interval and the maximum polling time are in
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
   | `COMPLETED`, `FAILED`, `EXPIRED`, `CANCELLED` | The session ended (terminal status). | Stop polling, close your waiting screen, and handle the outcome (see [Step 5](#step-5-handle-results-and-errors)). |

   If a status check itself fails (for example, there is no network), it is not an outcome. The
   session is still running on the Mitek Identity Cloud API, so keep polling at the next interval.
3. Stop when `DigitalIdentityVerificationSession.polling.maxDurationMs` has passed without a
   terminal status, and close your waiting screen.

## Step 5: Handle results and errors

When polling ends the results could be:

* **Success (`COMPLETED`):** use `DigitalIdentityVerificationSession.sessionId` to request the
  verified user data (User Info) through your backend.
* **Any other end of polling:** the user was not verified. Show it in your UI and let the user
  start a new session.

Please see the in-code documentation of each result type for details.

Please see `examples/science/MyDigitalIdentityVerification.kt` for the code sample.
- - - -
