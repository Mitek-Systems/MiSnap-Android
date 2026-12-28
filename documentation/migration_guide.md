# MiSnap SDK v5.14.0 Migration Guide

## Upgrading the MiSnap SDK from v5.13.0 to v5.14.0

### API Changes

New enum values and sealed subtypes were added. Handle those cases to prevent compilation errors:

* `MiSnapSettings.UseCase.DIGITAL_IDENTITY`
* `MiSnapFinalResult.DigitalIdentitySession`
* `MiSnapWorkflowError.DigitalIdentity` (and its subtypes)
* `MiSnapTransactionResult.DigitalIdentityResult`
* `NavigationAction.DigitalIdentityProviders`, `NavigationAction.DigitalIdentityConfirm`, and
  `NavigationAction.NavigateDigitalIdentitySession` (only if you handle
  `MiSnapWorkflowViewModel.navigationErrors` in a Fragment Transactions integration)

### Dependency Changes

`workflow` now has a new `api` dependency on `androidx.browser:browser` (1.8.0). Apps that use
`workflow` get it transitively.

* If your app does not declare `androidx.browser` itself, no action is needed.
* If your app declares an older `androidx.browser` version, Gradle resolves it to 1.8.0. Update your
  declaration to 1.8.0 or later (or remove it), and retest any feature in your app that uses this dependency.

## Upgrading the MiSnap SDK from v5.12.1 to v5.13.0

### Session timeout and failover

#### MANUAL sessions with video recording
Document, Face, and Barcode sessions that use a **MANUAL** trigger and have session video recording enabled now time out and navigate to `FailoverFragment`, matching AUTO session behavior.

* `DocumentAnalysisFragment`, `FaceAnalysisFragment` and `BarcodeAnalysisFragment` use the existing workflow `timeoutDuration`. See [Adjusting the Session Timeout](customization_guide.md#adjusting-the-session-timeout).
* MANUAL sessions **without** video recording are unchanged and the session doesn't time out.
* On the failover screen, only MANUAL session retries are allowed after a timeout from a MANUAL session.

#### Barcode AUTO failover
`UseCase.BARCODE` AUTO sessions now time out and show the `FailoverFragment`. Session duration is controlled by the new `timeoutDuration` setting on `BarcodeAnalysisFragment.WorkflowSettings`. See [Adjusting the Session Timeout](customization_guide.md#adjusting-the-session-timeout).

If you use the SDK-provided `barcode_session_flow`, no action is required.

If you maintain a **custom barcode navigation graph**, add the same failover wiring used by document/face flows:
* A `failoverFragment` destination
* A `navigateFailover` action from the barcode analysis destination

Without a failover destination, timeout either posts a navigation error with `NavigationAction.BarcodeAnalysis.NavigateFailover` or falls back to seamless MANUAL mode if a destination is not provided. Update exhaustive `NavigationAction` / navigation-error handlers for the new `NavigateFailover` type and handle accordingly.

#### Session timeout duration clamp
`timeoutDuration` on `DocumentAnalysisFragment`, `FaceAnalysisFragment`, and `BarcodeAnalysisFragment` is clamped to a maximum of `120_000` milliseconds (120 seconds). Values above this maximum are reduced to 120 seconds.

When session video recording is enabled, set `timeoutDuration` so the session (and therefore recording) cannot run indefinitely.

### API Changes

#### Barcode Analysis

`MiSnapBarcodeAnalyzer.Result.Failure.Execution` is a new failure subtype returned when the underlying barcode scanner cannot process a frame. If you handle `MiSnapBarcodeAnalyzer.Result.Failure` and handle specific types, add a branch for the new error type.

### Dependency Changes

If you deploy MiSnap SDK artifacts to **private repositories**, note that MiSnap 5.13.0 adds a new module dependency: `barcode-analysis` now depends on `barcode-scanner`. Make sure to publish `barcode-scanner` alongside the other MiSnap SDK artifacts so that dependency resolution succeeds.

Consumers using the official GitHub package registry do not need to take any extra action.

### Video Recording Settings
* The default `MiSnapSettings.Camera.VideoRecord.videoQuality` is now **HD (720p)**. Previously it was FHD (1080p). If your integration relied on the previous default and you need 1080p, set `videoQuality` to `FHD` explicitly.
* Recorded videos in MiSnap now have a limited output duration. `MiSnapSettings.Camera.VideoRecord.videoRecordingDuration` configures the target length of the video in milliseconds after the session ends; the resulting video is trimmed to the last portion of the session. This setting does not stop recording while the session is active. Values outside the supported range are clamped to the nearest bound.
* `MiSnapSettings.Camera.VideoRecord.videoBitrate` is constrained to a specific range to balance video quality and size (bits per second). The default is now `1300000` (1.3 Mbps); previously it was `1000000` (1 Mbps). Values outside the supported range are clamped to the nearest bound.

See [Configuring Session Video Recording](customization_guide.md#configuring-session-video-recording).

### Non-terminal session warnings

Workflow results now expose `nonTerminalWarnings` for issues that occurred during the session without ending it. For example, video recording problems are reported as `SessionWarning.VideoRecordingWarning` entries instead of failing the session. If you handle workflow results, consider reading `nonTerminalWarnings` when present.

## Upgrading the MiSnap SDK from v5.12.0 to v5.12.1
Starting with MiSnap SDK v5.12.1, the `nfc`, `combined-nfc` and `nfc-reader` modules depend on Bouncy Castle 1.86, which addresses security vulnerabilities in earlier versions.

This upgrade continues to use the following transitive dependencies:
* `org.bouncycastle:bcprov-jdk18on`
* `org.bouncycastle:bcutil-jdk18on`

In addition to the OSGI metadata files (`OSGI-INF/MANIFEST.MF`) introduced in Bouncy Castle 1.78+, both libraries now also include `META-INF/LICENSE.md` (added in Bouncy Castle 1.86).

Consumers of the above modules must add the following packaging options into the `android` block of their application module's `build.gradle` file to avoid build issues:
```groovy
android {
  packaging {
    resources {
      pickFirsts += [
        'META-INF/versions/9/OSGI-INF/MANIFEST.MF',
        'META-INF/LICENSE.md'
      ]
    }
  }
}
```
These license and manifest files are not relevant in Android builds, but are treated as duplicate resources when both libraries are merged into an app, causing the build to fail unless handled explicitly due to limitations of the gradle build system.

## Upgrading the MiSnap SDK from v5.11.x to v5.12.0

### Orientation and analysis behavior

#### Platform orientation locks

If your integration relies on **portrait-only** UX or on `MiSnapSettings.Workflow.forceOrientation` to keep sessions in portrait, re-test on **Android 16+ large-screen devices (mostly tablets)** when your app targets API 36+. The platform might [ignore orientation locks](https://developer.android.com/about/versions/16/behavior-changes-16#ignore-orientation); sessions can rotate to landscape and **portrait-only UX cannot be guaranteed**.

#### Face sessions

Face sessions now display correctly in **landscape** when the device is not locked to portrait (for example on affected tablets). **Prepare your integration for landscape face capture**: re-test face workflows on large-screen devices.

If you customize the face `GuideView`, set `guideViewUnalignedScalePercentage` for landscape in `FaceAnalysisFragment.buildWorkflowSettings` (portrait uses `guideViewScalePercentage`) — see the [customization guide](customization_guide.md) (GuideView section).

If you also customize face analysis thresholds in `MiSnapSettings.Analysis.Face.Advanced`, portrait tuning typically includes `minHorizontalFill` (with `guideViewScalePercentage`). After upgrading to 5.12.0, add or review `minVerticalFill` for landscape (with `guideViewUnalignedScalePercentage`). If you customize edge padding, review `minPadding` for portrait and `minVerticalPadding` for landscape.

#### Document analysis

The combination `MiSnapSettings.Analysis.Document.Orientation.PORTRAIT` with an **effective device orientation of landscape** is not supported for document capture. MiSnap 5.12.0 **remaps analysis orientation to DEVICE** in that scenario instead of running portrait document analysis while the device is in landscape.

If you previously relied on portrait document analysis while the device could be in landscape, expect this behavior change after upgrading.

#### Barcode sessions

`UseCase.BARCODE` sessions can now **scan barcodes in any direction**, regardless of `MiSnapSettings.Analysis.Barcode.orientation`. If you previously set barcode orientation expecting it to restrict scanning on a specific orientation, that no longer applies after upgrading to 5.12.0.

`MiSnapSettings.Analysis.Barcode.orientation` is still used to **present the workflow UI** in the correct orientation (for example, guide view, help content).

To avoid reaching this scenario in the first place:
- Prefer the default **`MiSnapSettings.Analysis.Document.Orientation.DEVICE`**.
- Set **`Orientation.PORTRAIT` only on devices where orientation lock is expected to work**

For full orientation settings, incompatible combinations, and activity vs fragment behavior, see the [customization guide](customization_guide.md) (Orientations section).

### Build changes

#### AGP 9.x — convenience module namespaces

The barcode, document, face, voice, biometric, nfc, combined-nfc, and classifier Maven artifacts now use unique namespaces (`com.miteksystems.misnap.bundle.*`) instead of `com.miteksystems.misnap`. Maven coordinates and SDK behavior are unchanged; no action is expected for standard integrations.

If you explicitly referenced `com.miteksystems.misnap.R` from a convenience artifact, replace it with the corresponding `com.miteksystems.misnap.bundle.*.R`, `com.miteksystems.misnap.workflow.R`, or your app's `R` class.

## Upgrading the MiSnap SDK from v5.10.x to v5.11.0

### Customization changes
The "permission rationale" `AlertDialog`s are now created with the `MaterialAlertDialogBuilder` class and themed with the standard `R.style.MiSnapTheme_Dialog` MiSnap SDK style matching other dialogs within the SDK.

If you previously customized those dialogs via styles or themes that no longer apply, move your customizations onto a style that extends MiSnapTheme.Dialog, or override that style in your app resources as documented in the [customization guide](customization_guide.md).

## Upgrading the MiSnap SDK from v5.9.1 to v5.10.0

### Customization changes

A new accessibility tutorial is presented to visually impaired users by default when a screen reader is enabled on the device during document sessions.

If you're using a custom layout for `HelpFragment` and wish to continue displaying your own content after MiSnap's upgrade, disable the new tutorial by setting `enableAccessibilityTutorial` in `HelpFragment.WorkflowSettings` to `false`.

Some hint messages have been updated for better user guidance. The affected resources are:
- `misnapWorkflowDocumentAnalysisFragmentHintViewHoldStillMessage`
- `misnapWorkflowDocumentAnalysisFragmentHintViewReduceGlareMessage`
- `misnapWorkflowDocumentAnalysisFragmentHintViewStraightenMessage`
- `misnapWorkflowDocumentAnalysisFragmentHintViewTooBrightMessage`
- `misnapWorkflowDocumentAnalysisFragmentHintViewUseDarkBackgroundMessage`
- `misnapWorkflowDocumentAnalysisFragmentHintViewWrongDocumentPassportMessage`
- `misnapWorkflowDocumentAnalysisFragmentHintViewWrongDocumentIdFrontMessage`
- `misnapWorkflowDocumentAnalysisFragmentHintViewWrongDocumentIdBackMessage`
- `misnapWorkflowDocumentAnalysisFragmentHintViewNotFoundMessage`
- `misnapWorkflowDocumentAnalysisFragmentHintViewMrzNotFoundMessage`

`LicenseUtil.checkLicenseStatus()` API has been added as a unified method to verify license status. This method returns a `LicenseStatus` enum and optionally validates a specific feature.

The following methods are now deprecated:
- `LicenseUtil.isExpired()`
- `LicenseUtil.featureEnabled()`
Please refer to the code examples for further details.

## Upgrading the MiSnap SDK from v5.8.2 to v5.9.0

### Customisation Changes

The `misnapWorkflowNfcReaderFragmentHelpPopupMessage` string resource has been deprecated, if you currently override that string, make sure to override the new strings so that your custom content displays as expected:
- `misnapWorkflowNfcReaderFragmentHelpBulletOnePopupMessage`
- `misnapWorkflowNfcReaderFragmentHelpBulletTwoPopupMessage`
- `misnapWorkflowNfcReaderFragmentHelpBulletThreePopupMessage`

This change enhances accessibility by allowing each message to be treated as a distinct element by screen readers.

The `misnapWorkflowReviewFragmentPreviewContentDescription` string resource has been deprecated, if you currently override that string, make sure to override the new strings so that your custom content behaves as expected:
- `misnapWorkflowReviewFragmentPreviewDocumentContentDescription`
- `misnapWorkflowReviewFragmentPreviewSelfieContentDescription`
- `misnapWorkflowReviewFragmentPreviewCheckContentDescription`
- `misnapWorkflowReviewFragmentPreviewBarcodeContentDescription`

This change provides more specific content descriptions for different types of preview images, enhancing accessibility and clarity for users relying on screen readers.

## Upgrading the MiSnap SDK from v5.8.1 to v5.8.2
Starting with MiSnap SDK v5.8.2, the `nfc`, `combined-nfc` or `nfc-reader` modules depend on JMRTD v0.7.42, which addresses security vulnerabilities by updating to Bouncy Castle 1.78.

This upgrade introduces two new transitive dependencies:
* `org.bouncycastle:bcprov-jdk18on`
* `org.bouncycastle:bcutil-jdk18on`

Both of these include OSGI metadata files (OSGI-INF/MANIFEST.MF) that are intended for modular Java environments.

Consumers of any of the above modules must add the following packaging options into the `android` block of their application module's `build.gradle` file to avoid build issues:
```groovy
// For AGP < 8.0
android {
    packagingOptions {
        pickFirst 'META-INF/versions/9/OSGI-INF/MANIFEST.MF'
    }
}

// For AGP >= 8.0
android {
  packaging {
    resources {
      pickFirsts += ['META-INF/versions/9/OSGI-INF/MANIFEST.MF']
    }
  }
}
```
These manifest files are not relevant in Android builds but are treated as duplicate resources when both libraries are merged into an app, causing the build to fail unless handled explicitly due to limitations of the gradle build system.

## Upgrading the MiSnap SDK from v5.7.x to v5.8.0
### Customisation Changes
MiSnap 5.8.0 introduces several changes to existing screens and resources to provide greater customization flexibility and to make the design more accessible, which affect the default UI/UX and may affect your existing customizations, the following tables describe the affected elements.

#### Added
The following resources are additions that provide greater flexibility for customization and that have been introduced to improve the default workflow accessibility. Use this list of resources to extend your existing customization of the MiSnap SDK so that you cover the additional elements that may have shared resources in the past and that can be customized independently now.

| Resource Name                 | Type        | Description      |
|:------------------------------| :---------- | :---------- |
|MiSnapTheme.TextAppearance.Headline.Small| style| An alternative `textAppearance` for default text in limited space layouts. |
|MiSnapTheme.TextAppearance.FailoverReason| style| A `textAppearance` for customizing the failover messages in the `FailoverFragment`.|
|MiSnapTheme.TextAppearance.HelpMessage.Compact| style| An alternative `textAppearance` for customizing messages in limited space tutorial layouts. |
|MiSnapTheme.CheckBox| style| Customizes the `CheckBox` styles within the MiSnap SDK.|
|MiSnapTheme.TextAppearance.RecordingIconView| style| A `textAppearance` to customize the text of the `RecordingIconView`.|
|MiSnapTheme.View.RecordingIconView| style| A style to customize the appearance of the `RecordingiconView`.|
|colorFaceSessionGuideViewLowLightConditionsOnError|color| A color to signal an error state in the `FaceAnalysisFragment` when the `adaptive brightness` feature is enabled and active.|
|colorGuideViewBorder| color| A color to define the border color of the default guide images.|
|misnapWorkflowCancelButtonIconSize| dimen| A dimension to customize the size of `the cancel button` in a session.|

#### Updated
The following resources have updated values to improve the default workflow accessibility. Use this list of resources to verify your existing customizations if you've overridden the MiSnap SDK resources, or to verify the default UI/UX if you haven't.

| Resource Name                 | Type        | Description      |
|:------------------------------| :---------- | :---------- |
|MiSnapTheme.TextAppearance.Headline.Medium| style| Primary `textAppearance` used within the MiSnap SDK for regular text across screens. |
|MiSnapTheme.Button.Outlined| style| Displays the button border of the `colorPrimary` color.|
|MiSnapTheme.TextAppearance.DocumentLabel| style| Uses the color `colorOnLightBackgroundMessage` for the text.|
|MiSnapTheme.TextAppearance.BarcodeLabel| style| Uses the color `colorOnLightBackgroundMessage` for the text.|
|MiSnapTheme.TextAppearance.HintView| style| Uses the color `colorOnLightBackgroundMessage` for the text.|
|MiSnapTheme.TextAppearance.SuccessView| style| Uses the color `colorOnLightBackgroundMessage` for the text.|
|MiSnapTheme.TextAppearance.ManualTriggerProgressIndicator| style| Uses the color `colorOnLightBackgroundMessage` for the text.|
|misnap_guide*| drawable| Adjustments to the color for better contrast, guide images are all `VectorDrawables` now and display a border.|
|misnap_help_face_oval| drawable| Displays an oval to illustrate the alignment within the guide image.|
|colorPrimary| color| Adjustments for better contrast in dark/light mode.|
|colorSecondary| color| Adjustments for better contrast in dark/light mode.|
|colorDefaultHumanSkin| color| Adjustments for better contrast in dark/light mode.|
|colorDefaultHumanSkinShadow| color| Adjustments for better contrast in dark/light mode.|
|colorDefaultHumanHair| color| Adjustments for better contrast in dark/light mode.|
|colorDefaultHumanClothes| color| Adjustments for better contrast in dark/light mode.|
|colorHelpFaceFeatures| color| Adjustments for better contrast in dark/light mode.|
|colorBackgroundManualTriggerProgressIndicator| color| Adjustments for better contrast in dark/light mode.|
|colorSuccess| color| Adjustments for better contrast in dark/light mode.|
|colorFaceSessionGuideViewOnError| color| Adjustments for better contrast in dark/light mode, applicable to the selfie guide image.|
|colorGuideImage| color| Adjustments for better contrast in dark/light mode, applicable to all the guide images.|
|colorGuideViewVignette| color| Adjustments for better contrast in dark/light mode, applicable to all the guide images when vignette is enabled.|
|colorRecordingIcon| color| Adjustments for better contrast in dark/light mode.|
|colorBackgroundSuccessMessage| color| Adjustments for better contrast in dark/light mode.|
|colorBackgroundHintViewMessage| color| Adjustments for better contrast in dark/light mode.|
|colorBackgroundDocumentLabel| color| Adjustments for better contrast in dark/light mode.|
|colorBackgroundBarcodeLabel| color| Adjustments for better contrast in dark/light mode.|
|misnapWorkflowHelpButtonIconSize| dimen| Adjustments for improved accessibility.|
|misnapWorkflowTorchViewIconSize| dimen| Adjustments for improved accessibility.|
|misnapWorkflowSuccessViewMessagePadding| dimen| Adjustments for improved accessibility.|

#### Deprecated
The following resources are still part of the MiSnap SDK but they are no longer used within the SDK. Use this list to update your existing customizations to use relevant resources and avoid using the elements from this list in the future.

| Resource Name                 | Type        | Description      |
|:------------------------------| :---------- | :---------- |
|MiSnapTheme.TextAppearance.Display1| style| Not used|
|MiSnapTheme.TextAppearance.Headline| style| Not used|
|MiSnapTheme.TextAppearance.Small| style| Not used|
|misnap_help_face_smile| drawable| Not used|
|misnap_help_face_neutral| drawable| Not used|
|misnap_help_face_masked| drawable| Not used|
|misnap_help_face_manual| drawable| Not used|
|misnap_help_face_hat_glasses| drawable| Not used|
|misnap_failover_timer_icon| drawable| Not used|
|misnap_help_voice_avoid_noisy_environments| drawable| Not used|
|misnap_help_voice_no_bluetooth_headsets| drawable| Not used|
|colorHelpVoiceHeadset*| color| Not used|
|colorHelpVoiceDialog*| color| Not used|
|colorHelpVoiceDoNotSymbol| color| Not used|
|colorHelpVoiceProfileSilhouettes| color| Not used|
|colorHelpVoiceBluetooth| color| Not used|
|colorHelpFaceFeatures| color| Not used|
|colorHelpFaceFeaturesDetail| color| Not used|
|colorHelpFaceHandIconBorder| color| Not used|

#### Other Relevant UI/UX Changes
* The `UseCase.CHECK_FRONT` now use a more accurate sharpness detection method and the default threshold was changed accordingly, if you've set a custom threshold using the `MiSnapSettings.Analysis.Document.Advanced.minSharpness` you must validate and adjust it to ensure optimal performance. **For best results and ongoing compatibility, we strongly recommend reverting to the default threshold, which is optimized for the latest improvements.**
* The `HintView` class is now considered `ACCESSIBILITY_LIVE_REGION_ASSERTIVE`, to announce a different message than the one displayed you should call `HintView.setContentDescription` before calling `HintView.setText`, the accessibility message will match the `text` set by default otherwise.
* By default, when `MiSnapSettings.Analysis.getEnableAiBasedRts` is set to `true` for `UseCase.FACE` sessions and `MiSnapSettings.Analysis.Face.Trigger.AUTO` is used, the `CountDown` timer in `FaceAnalysisFragment` will be displayed.
* By default, the `timeoutDuration` setting in `DocumentAnalysisFragment.WorkflowSettings` and `FaceAnalysisFragment.WorkflowSettings` is set to `120_000`(120 seconds) when screen readers are enabled if the value is not explicitly set.
* By default, the `hintViewInitialHintDelay` setting in `DocumentAnalysisFragment.WorkflowSettings` and `FaceAnalysisFragment.WorkflowSettings` is set to `5_000`(5 seconds) when screen readers are enabled if the value is not explicitly set.
* By default, the `maxReasons` setting in `FailoverFragment.WorkflowSettings` has been reduced from 3 to 2.
* A significant number of string resources have been updated to improve clarity, accessibility, and consistency across the UI.
    * These updates include reworded messages, refined instructions, and adjusted labels for better alignment with user expectations and accessibility guidelines.

## Upgrading the MiSnap SDK from v5.4.x to v5.6.1
### Project Configuration Changes
Starting with MiSnap 5.6.1, the `CameraX library` used for camera access has been upgraded to a version that may result in a build error due to an upgrade of `androidx` to `JDK21` that is not handled correctly in `AGP 8.0.1 and lower`. To fix this issue, please follow these steps:
1. Add the `R8` releases repository to the **project level** `build.gradle`:
```groovy
    repositories {
        maven {
            url = uri("https://storage.googleapis.com/r8-releases/raw")
        }
    }
```
2. Add the following to the `dependencies` block of the **project level** `build.gradle`:
```groovy
    dependencies {
        classpath("com.android.tools:r8:8.1.44")
    }
```
The above steps will ensure that the `R8` compiler that includes the fix for the `JDK21` issue is used in the build process when working with AGP 8.0.1 and lower.


## Upgrading the MiSnap SDK from v5.3.x to v5.4.0
### API Changes
* The `UserAction` class has been moved from the `MiSnapController.FeedbackResult` class in the `com.miteksystems.misnap.controller` package to the `com.miteksystems.misnap.core` package. 
If you're working directly with the `UserAction` class, you'll need to update the import statements from `com.miteksystems.misnap.controller.MiSnapController.FeedbackResult.UserAction` to `com.miteksystems.misnap.core.UserAction`.
* The `mrz` property of the MiSnap document session result classes has been moved inside the `extraction` property of the MiSnap document session result classes.
  * If you're working directly with the `MiSnapController.DocumentAnalysis.mrz` property you must instead change the access to `MiSnapController.DocumentAnalysis.extraction.mrz`.
  * If you're working directly with the `MiSnapFinalResult.DocumentSession.mrz` property you must instead change the access to `MiSnapFinalResult.DocumentSession.extraction.mrz`.
  * If you're working directly with the `MiSnapDocumentAnalyzer.Result.Processed.extractedData` property you must instead change the access to `MiSnapDocumentAnalyzer.Result.Processed.extraction.mrz`.
* The `ExtractedDataCorners` class has been moved from the `MiSnapDocumentAnalyzer.Result.Processed` class in the `com.miteksystems.misnap.document` package to the `com.miteksystems.misnap.core` package. If you're working directly with the `ExtractedDataCorners` class, you'll need to update the import statements from `com.miteksystems.misnap.document.MiSnapDocumentAnalyzer.Result.Processed.ExtractedDataCorners` to `com.miteksystems.misnap.core.ExtractedDataCorners`.
* The `extractedDataCorners` property of the `MiSnapDocumentAnalyzer.Result.Processed` class has been moved inside the `extraction` property of the same class. If you're working directly with the `extractedDataCorners` property, you must instead change the access to `extraction.extractedDataCorners`.

## Upgrading the MiSnap SDK from v5.1.x/v5.2.x to v5.3.0
### API Changes
* The `startMiSnapSession` method of the `MiSnapView` now optionally takes the boolean parameter `requireTakePictureCapability` which starts the camera with or without the capability to take manual pictures.
  * When the option is not specified, the `MiSnapView` will infer if the capability is needed according to the trigger mode specified in the `MiSnapSettings` object. If the `DocumentAnalysisFragment` is used, the `manualButtonVisible` option from the `WorkflowSettings` will be also considered to determine whether to request the capability or not.
  * When working directly with the `MiSnapView`, it is necessary to determine if the capability should be requested or not. E.g. if the session has been configured to start in auto mode but the custom UI includes a shutter button to call for a manual picture, it is necessary to specify that the manual picture capability should be enabled, otherwise the action to take a picture won't work.
* The `startCamera` method of the `CameraView` now optionally takes the boolean parameter `requireTakePictureCapability` which defaults to true. If set to false, the camera will start without the take picture capability.
* The `mibiData` property of the `com.miteksystems.misnap.controller.MiSnapController.FrameResult` class types has been changed to `misnapMibiData`.
* The `mibiData` property of the `com.miteksystems.misnap.nfc.MiSnapNfcReader.Result` class has been changed to `misnapMibiData`.
* The `mibiData` property of the `com.miteksystems.misnap.workflow.MiSnapErrorResult` class has been changed to `misnapMibiData`. 
* The `mibiData` property of the `com.miteksystems.misnap.workflow.MiSnapFinalResult` class types has been changed to `misnapMibiData`.  
* The `com.miteksystems.misnap.voice.AudioUtil` class functions that received a `mibiData` string now require a `misnapMibiData` object.

## Upgrading the MiSnap SDK from v5.0.0 to v5.1.0

### API Changes
* The `com.miteksystems.misnap.nfc.NfcReader` was renamed to `com.miteksystems.misnap.nfc.MiSnapNfcReader`. 
* The `com.miteksystems.misnap.controller.MiSnapController` constructor has been removed and now the instances of this class must be created through the factory method `MiSnapController.create`.
* The server transaction utilities `com.miteksystems.misnap.core.serverconnection.FaceComparisonV3Request`, `com.miteksystems.misnap.examples.serverconnection.MobileVerifyV2Request` and `com.miteksystems.misnap.examples.serverconnection.MobileVerifyV3Request` APIs were updated to work with concrete implementations of `com.miteksystems.misnap.core.serverconnection.MiSnapTransactionResult`.

## Upgrading the MiSnap SDK from v4.x to v5.0.0
This new version of the MiSnap SDK introduces a variety of improvements over past versions, and it comes with a long list of breaking changes. For this reason, this is not a step-by-step guide on how to migrate your existing integration, but a collection of important differences to consider while upgrading.

If you prefer to start fresh with a MiSnap SDK v5.0.0 integration instead, please follow the guide that best suits your needs from the [integration guides](activity_integration_guide.md) section.

### Project Configuration
The project configuration and requirements have changed. Please look into the [system requirements](../README.md#system-requirements) section for more details.

### Module Changes
Most of the APIs in the existing modules were refactored into improved APIs. Some of the existing modules were removed, shifted around or merged with others. The most relevant changes are:
* The `cardio` and `creditcardcontroller` modules were removed.
* The `api`, `imageutils`, and `mibidata` modules were restructured and unified into the `core` module.
* The `barcodecontroller`, `misnapcontroller`, `misnapextractioncontroller`, and `misnaphybridcontroller` modules were unified into the `controller` module.
* All the science modules are now optional and integrators can take only the ones that are appropriate for their needs.

Please look into the `Dependencies` section of your preferred [integration guide](activity_integration_guide.md) for more information on the available modules and the in-code documentation for details on the APIs.

### Sourceless Integration
The MiSnap SDK doesn't expose any module as source code for customizations and no longer supports source code integration. All modules must be integrated through Maven or as Android Archive(.aar) files.

Please look into the `Dependencies` section of your preferred [integration guide](activity_integration_guide.md) for more information on the available modules and how to integrate them into your project.

### I/O API Changes
This version of the MiSnap SDK introduces changes the way a session is started and how the results are retrieved. The most relevant changes are:
* Previous API classes such as `MiSnapApi` and `ScienceApi` and parameter manager classes such as `ScienceParamMgr` and `BarcodeParamMgr` were all replaced with `MiSnapSettings`, the latter being the single source of truth for specifying a session configuration.
* The `Activity` classes in `misnapworkflow` and `misnapworkflow_UX2` modules were replaced by the `MiSnapWorkflowActivity` in `workflow`'s module.
* The session results are no longer in the results intent, the session results can be retrieved from the `MiSnapWorkflowActivity.Result` singleton instead.

Please look into the [integration guides](activity_integration_guide.md) for more details and examples on the various ways of starting a session.

### MiSnap SDK Customizations
The MiSnap SDK introduces an improved API to enable integrators to customize the UI and the workflow to their needs. The customization through the modification of source files in the MiSnap SDK modules is deprecated.

There are several ways of customizing the SDK workflow and UI depending on the integration type.

Please see the [customization guide](./customization_guide.md) for information on how to customize the SDK.
