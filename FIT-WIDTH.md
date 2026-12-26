# XNotes Fit

The release build installs as **XNotes Fit** (`com.xnotes.fit`). It has a separate app identity, preferences and folder grant. Keep a separate folder for testing. Editing the same file concurrently in two apps can lose changes.

## Reading a mixed-width document

Use **Single** with **Vertical scrolling** on and **Free movement** off. Tap **Fit width** once if the note reopens at a manual zoom. The page crossing the viewport midpoint sets the scale. Ordinary scrolling stays centered. A manual zoom leaves this mode and Fit width restores it. A zoom floor can still make a page wider than the screen.

Page rectangles already contain rotation, added margins and room. Layout detects unequal widths. Scrolling reuses those rectangles and a cached page index. Jumps use a binary search. A scale change preserves the reading line and invalidates the zoom caches. No background job, PDF decoding or file format change is needed for width selection. Spreads and paginated mode retain upstream behavior.

## Updating

Keep the feature on `fit-current-page` and the unmodified upstream history separate. In a clone of this fork, add the upstream remote once with `git remote add upstream https://github.com/shardulvs/xnotes-android.git`. Fetch tags and merge the desired upstream release into a temporary branch based on `fit-current-page`. Review changes to CanvasState, InteractionController, package identifiers and signing before building.

Use the upstream Android SDK and JDK requirements. Keep the same private release keystore and local keystore.properties outside version control. Run the tests and build with

```sh
./gradlew :app:testReleaseUnitTest :app:assembleRelease
```

Check the APK package is `com.xnotes.fit` and the signing certificate matches the previous Fit release. Update with `adb install -r app/build/outputs/apk/release/app-release.apk`. Test narrow → wide → narrow scrolling, manual zoom, margin changes and reopening before merging the update. Never uninstall to bypass a signing mismatch. Official XNotes updates are independent and do not update this build.
