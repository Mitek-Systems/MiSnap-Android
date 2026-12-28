# MiSnap SDK v5.14.0 Digital Identity Basics

This page introduces Digital Identity: what it is, who takes part, and how a session works. Please read it
before you follow the Digital Identity steps in your integration guide:

* [Activity-based Integration Guide](./activity_integration_guide.md#digital-identity)
* [Fragment Integration Guide](./fragment_integration_guide.md#digital-identity)
* [Science Integration Guide](./science_integration_guide.md#digital-identity)

- - - -

# Table of Contents

* [What is Digital Identity](#what-is-digital-identity)
* [Who takes part in a Digital Identity session](#who-takes-part-in-a-digital-identity-session)
* [How a Digital Identity session works](#how-a-digital-identity-session-works)
* [Verification flow types](#verification-flow-types)

- - - -

## What is Digital Identity

Digital Identity lets your users prove who they are with an identity they already have, instead
of scanning a document or taking a selfie. Examples are a national electronic ID, a bank ID, or a
digital identity wallet. We call each of these an **identity provider**.

The user picks an identity provider in the MiSnap SDK screens (or in your own screens in a Science
integration) and verifies with that provider, for example on the provider's web page or in the
provider's app. The provider confirms the result to the Mitek Identity Cloud API, and your backend
reads the verified data from it.

> NOTE: **Digital Identity is different from the other MiSnap use cases.** Document, face, voice,
> and NFC sessions run entirely on the device and return their results when the session ends.
> A Digital Identity session **cannot complete without your backend**: your app must talk to your
> backend while the session is running, and your backend talks to the Mitek Identity Cloud API.
>
> In these guides, **your backend** means an app server that your app talks to. That server calls
> the Mitek Identity Cloud API on behalf of your app.

## Who takes part in a Digital Identity session

| Participant | Role |
|---|---|
| User | Picks an identity provider and approves the verification with that provider. |
| Your app | Hosts the MiSnap SDK and connects it to your backend. |
| MiSnap SDK | Reads the providers catalog, checks the user data a provider needs, prepares the encrypted request data, and reads the Start response. In Activity and Fragment integrations it also shows the Digital Identity screens and opens the provider's verification page or app. It makes **no** network calls. |
| Your backend | Uses the Mitek Identity Cloud API to drive the verification for your app. |
| Mitek Identity Cloud API | Mitek's service that runs the Digital Identity verification session with the identity provider. |
| Identity provider | The service the user signs in with (for example a bank ID or a digital identity wallet). |

The MiSnap SDK never connects to the internet.

## How a Digital Identity session works

The diagrams below show a full session from the point of view of your app. Your backend forwards
each call to the Mitek Identity Cloud API.

### Activity and Fragment integrations

```mermaid
sequenceDiagram
  actor User
  participant App as Your app
  participant SDK as MiSnap SDK
  participant Backend as Your backend
  participant Provider as Identity provider web/app

  Note over User,Provider: 1. Choose a provider
  App->>Backend: Get the providers catalog
  App->>SDK: Start Digital Identity with the catalog
  User->>SDK: Pick a provider

  Note over User,Provider: 2. Start the verification
  SDK->>App: Gives encrypted request data
  App->>Backend: Starts the verification
  Backend-->>App: Session details
  App->>SDK: Forward session details
  SDK->>User: Show the waiting screen
  SDK->>Provider: Open the provider's page or app
  User->>Provider: Sign in and approve

  Note over User,Provider: 3. Wait for the outcome
  loop Until a terminal status arrives
    App->>Backend: Poll the session status
  end
  App->>SDK: Finish the session
  SDK-->>App: Session result (sessionId)
  App->>Backend: Get the verified user data
```

### Science integration

In a Science integration your app shows all the screens and opens the provider itself. The MiSnap
SDK only prepares and reads data, and there is no finish step or SDK result.

```mermaid
sequenceDiagram
  actor User
  participant App as Your app
  participant SDK as MiSnap SDK
  participant Backend as Your backend
  participant Provider as Identity provider web/app

  Note over User,Provider: 1. Choose a provider
  App->>Backend: Get the providers catalog
  App->>SDK: Create Digital Identity with the catalog
  SDK-->>App: Providers list
  App->>User: Show the providers
  User->>App: Pick a provider

  Note over User,Provider: 2. Start the verification
  App->>SDK: Request encrypted data for the provider
  SDK-->>App: Encrypted request data
  App->>Backend: Starts the verification
  Backend-->>App: Session details
  App->>SDK: Forward session details
  SDK-->>App: Verification session (sessionId, flow details)
  App->>User: Show the waiting screen
  App->>Provider: Open the provider's page or app
  User->>Provider: Sign in and approve

  Note over User,Provider: 3. Wait for the outcome
  loop Until a terminal status arrives
    App->>Backend: Poll the session status
  end
  App->>Backend: Get the verified user data
```

### Summary

A session has three phases:

1. **Choose a provider.** Your app loads the providers catalog through your backend and passes it
   to the MiSnap SDK. The SDK shows the providers and collects the user's choice (in a Science
   integration, your app shows them). Some providers also need data from the user, such as a
   document number. The SDK shows a form to collect it and checks the values before the
   verification starts (in a Science integration, your app shows the user input method and the SDK checks the
   values).
2. **Start the verification.** The SDK gives your app an encrypted request. Your app sends it
   through your backend to the Mitek Identity Cloud API and returns the response to the SDK. The SDK then opens
   the provider's page or app and shows a waiting screen (in a Science integration, your app does
   this).
3. **Wait for the outcome.** While the user signs in with the provider, your app checks the session
   status through your backend (polling). When the session ends, your app tells the SDK to finish
   (not needed in a Science integration), and your backend reads the verified user data from the
   Mitek Identity Cloud API.

> NOTE: The outcome of the verification always comes from your backend's polling. The MiSnap SDK
> cannot know on its own when the session is over. In Activity and Fragment integrations, the
> MiSnap SDK result arrives because your app told the SDK to finish the session
> (`MiSnapDigitalIdentityBridge.finishSession()`), and it only gives you the `sessionId`. It does
> not tell you whether the user was verified. In a Science integration you already have the
> `sessionId` from the Start response.

## Verification flow types

Each identity provider uses one of three flow types.

| Flow type | What the user does |
|---|---|
| Redirect | Signs in on the provider's web page. |
| QR | Approves in a digital identity wallet app, opened through a deeplink. |
| Push | Approves in the provider's own app; the waiting screen may show a verification code to compare. |

> NOTE: In Activity and Fragment integrations, the MiSnap SDK opens each flow type for you, and your
> app does not need to know in advance which one a provider uses. In a Science integration, your app
> is responsible for opening the flow type that the provider uses.

- - - -
