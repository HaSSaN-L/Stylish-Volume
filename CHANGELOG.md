# Changelog

## 0.9.2
- Save bounded Java crash details and recent app/audio/blur errors locally. Restore crash notices after restart and keep the panel off on recovery to avoid a restart loop.
- Add Diagnostics with Copy logs, Share logs and Clear logs. Share a text attachment through the free Android share sheet, with read-only access to that report.
- Include app/device information, selected settings and Android 11+ recent process-exit history. Omit saved per-app level lists and collect no global logcat.
- Bound and rotate logs, deduplicate repeated errors, limit exported files, and preserve unrelated files/settings when clearing logs.

## 0.9.1
- Move current volume numbers inside slider tracks and remove separate value rows/labels. Use native levels for system streams and 0-100 for apps.
- Keep numbers readable across all styles, with a compact value badge for line/dotted tracks, contrast-aware colors and fitting text.
- Keep stream icons with labels and preserve accessible current values, position grids, gestures and volume-key behavior.

## 0.9
- Apply the approved icon: two slider bars forming a V, a red level accent, and a small speaker at the top between the bars.
- Add adaptive regular/round launcher icons and an Android 13+ monochrome layer for system Themed icons / Monet.
- Supply an original vector source, launcher-size previews and a monochrome notification variant. Document launcher-controlled theming in About and README.

## 0.8.12
- Apply blur strength immediately while dragging, avoiding repeatedly restarted animations. Update native radius and frost opacity together and redraw the backdrop.
- Make compact/extended previews temporary overrides that work with saved blur switches off. Clear overrides when hidden or opened normally; keep saved switches unchanged.
- Use full-width, aligned preview buttons with feedback when the panel service is off.
- Add Reset all blur settings: restore switches off, widths zero, strengths 16 and animation on. Clear legacy blur preferences while preserving unrelated settings.

## 0.8.11
- Tighten the minimum blur width to the visible slider and icon faces, excluding empty control-column gutters.
- Track visible bounds during layout, expansion and rail scrolling. Keep height, controls and touch targets unchanged.
- Reduce extra blur width to 0-16 dp per side and keep independent strength settings.

## 0.8.10
- Replace all-around blur area controls with independent compact/extended blur widths. Change only left/right space; height stays fixed.
- Set the minimum to the full panel and icon border. Remove negative insets that could shrink blur inside controls.
- Preserve independent strengths and positive old area values as width defaults; clamp old negative values to zero extra width.

## 0.8.9
- Allow -32 to +32 dp blur areas independently for compact and extended panels. Negative values shrink the backdrop inside panel bounds.
- Separate the non-touchable blur backdrop from the transparent control window, preserving all controls and touch targets at negative sizes.
- Keep positive surroundings, independent strengths, screen-bound clamping, transitions and dismissal behavior.

## 0.8.8
- Add separate compact and extended blur area sizes (0-32 dp around the panel) and strengths (0-80 dp softness).
- Preserve previous blur strength for both states and default extra area to zero. Each control previews its matching panel.
- Fit extra blur space inside safe screen bounds while retaining control width and adapting track height. Tap the surrounding blur to dismiss.
- Zero strength removes extra blur space for that state and respects the expanded background setting.

## 0.8.7
- Replace blur scope controls with independent Blur panel and Blur extended panel switches. Either or both can be enabled; preserve existing choices and preview the matching state.
- Add optional Per-app volume in Volume controls. Disable app detection and controls, restore applied player gains, and retain saved app levels while keeping system sliders available.
- Allow system-panel use without Shizuku when per-app volume is off, and skip its guided setup step in this mode.

## 0.8.6
- Use neutral Android 11/12/15 fills, rails, surfaces and text when wallpaper colors are off; keep wallpaper palettes when on.
- Unify One UI slider and accent roles, follow light/dark device appearance, and use the same contrast rule for button and slider icons.
- Add Blur only when expanded. Compact panels stay clear, and blur/frosted fallback returns when expanded. Preview opens expanded controls when needed.

## 0.8.5
- Make Expand point inward from the selected screen edge in both slider orientations.
- Put Collapse below the panels, on the same row as playback status, at the physical edge with an outward arrow.
- Restore full track width and reserve footer height in adaptive landscape sizing.

## 0.8.4
- Put expanded Collapse beside the slider tracks at the physical screen edge, pointing outward. Keep collapsed Expand below the main slider.
- Apply wallpaper palettes to every style, including One UI, HyperOS glass, Nothing dots and Nothing app accents. Refresh panel surfaces and controls when Android palette colors change.
- Simplify Android 11/12/15 style labels, removing OSS and Monet from the names.
- Distinguish Ring with a ringing-phone icon and Notifications with a bell using official Material vectors.

## 0.8.3
- Use arrows rather than dots in every panel style: expand points down and collapse points up.
- Keep the footer under the sliders and center it on the measured main track, including horizontal layout and rail scrolling; clamp it within the panel.
- Add Medium haptics between Light and Strong, preserving existing saved intensity choices.
- Simplify recent GitHub release notes by removing the prototype banner, repeated 1.0 paragraph and verification section; use clean ASCII headings.

## 0.8.2 (prototype)
- Final build/lint and 110 tests passed; phone checks remain pending.
- Dismiss outside touches at the Dialog dispatch boundary, with explicit non-modal/outside-touch flags and native outside-cancel fallback.
- Accept level taps and intentional drags beginning on the painted track/thumb; ignore padding and labels. Cross-axis swipes release the gesture for scrolling, and canceled/multi-pointer gestures cannot jump the level.
- Return the Collapse control below the sliders with an up arrow; reserve footer space in adaptive landscape layouts.
- Add Default / First (after main) positioning for the single recent app.
- Detect cellular/VoIP call audio modes independently of Shizuku availability. Temporarily make Call the primary control and restore the configured main stream when the call ends.
- Route custom hardware volume steps to the call stream while in a call; ringing and screening modes keep normal Android key handling.
- Add 2-101 total slider positions, including minimum and maximum, for app sliders. Cap system sliders to their real levels; volume buttons follow the selected grid. Custom positions are off by default.
- Add a short sound-mode icon fade/scale and selected-mode pulse, respecting the general/system animation settings.
- Retain the 0.x prototype prerelease status; 1.0 remains reserved.

## 0.8.1 (prototype)
- Final build/lint and 89 tests passed; phone checks remain pending.
- Replace improvised Sound/Vibrate/Silent glyphs with official Apache-2.0 Google Material icons, converted to Android vectors without changing their paths.
- Center the 24-unit icon viewport, style face and ripple mask together; keep ripple feedback off the label area.
- Replace full-screen blur/dimming with rounded, floating-window background blur limited to the panel. Blur remains optional and off by default.
- Add a separate Animate blur toggle with gentle 180 ms changes and 120 ms dismissal; respect the general/system animation settings.
- Use a local frosted surface when Android disables blur, leaving the rest of the screen clear.
- Move expanded collapse actions beside the sliders, aligned to the measured main track; point vertical arrows inward to expand and outward to collapse.
- Adapt to landscape and display resizing with current overlay-window metrics, safe system-bar/cutout bounds, clamped placement and shortened vertical tracks.
- Leave the existing left/right placement options unchanged.
- Add an MIT license for original code, retain necessary third-party licenses, trim unrelated design-reference prose and expose bundled license texts in About.
- Keep this a 0.x prerelease; reserve 1.0 for the first user release.

## 0.8.0
- Final build/lint and 69 tests passed; phone checks remain pending.
- Limit recent audio to one app, with no one-minute timeout. Restore it across service restarts until another recent app replaces it.
- Keep all simultaneous audio apps directly after the main slider; preserve the chosen active-app slot when only one app plays.
- Align mode and expand buttons to the main slider column at all width presets; align icon/value rows in expanded rails.
- Match button backgrounds and symbols to each panel style and show them in style previews.
- Remove Midnight, Paper and Aurora. Preserve existing remaining style IDs; removed selections fall back to Android 12 / Monet.
- Distinguish One UI, Android 11/12/15, OxygenOS, Nothing and HyperOS through shape, fill, icon placement and track geometry.
- Rework HyperOS as a broader rounded glass rail with a flat fill boundary and translucent gradients. Preserve alpha in custom slider drawing.
- Add media/ring/notification/alarm/call glyphs that match each stream.
- Make blur strength continuously adjustable from 0-80 dp without dismissing the panel. Add live preview, live availability status, hardware-accelerated window rendering and a dim fallback when Android disables blur.
- Narrow compact vertical panels, reduce default edge distance and allow 0 dp placement; migrate existing placement 10 dp closer once.
- Publish feature-focused commits instead of one combined commit.

## 0.7.0
- Final build/lint and 55 tests passed; hardware checks remain pending.
- Keep Enable Stylish Volume at the top of every settings page; disable stops the mixer/panel and restores attenuation while retaining preferences.
- Split settings into focused pages, keeping the current page and scroll position when preferences change.
- Separate app appearance from panel styles and provide independent wallpaper-color switches.
- Add Pure Black and Nothing app themes. Nothing keeps an AMOLED black canvas, white text, red accents and monospace details.
- Replace text-heavy sound-mode and expand controls with consistent drawn icons and selected-state feedback.
- Add optional soft expanded background and native Android 12+ blur with configurable strength and system-availability fallback.
- Add light page/open/expand motion and press feedback; respect Android's animation setting.
- Replace package-specific sorting with one automatic Active audio app slot, migrating the old app position. Any newly playing app uses it without setup; paused/muted controls remain recoverable.
- Expose real started/paused player metadata without relying on audibility, so muted playback still counts as active.
- Add regression tests for app switching, legacy sorting, simultaneous audio, pause retention, playback metadata and independent app themes.

## 0.6.0
- Remove the bottom close button and the floating panel's outer background/shadow.
- Keep expand/collapse at the bottom; dismiss by touching outside.
- Clarify the main volume control selector and keep that control pinned first.
- Reorder remaining system/app panels with saved up/down ordering.
- Refresh the order editor when detected apps or visible streams change.
- Add a haptic on/off switch independent from intensity, retaining old Off choices.
- Add independent 96-320 dp vertical slider height.
- Build/lint and 36 tests passed. Phone layout checks remain pending.

## 0.5.0
- Stylish Volume application, notification, accessibility and setup branding.
- Preserve package ID, preferences and update signer.
- Build/lint and 26 tests passed.

## 0.4.0
- Ten visual themes and horizontal preview cards.
- Source-referenced Android geometry and documented inspired styles.
- Size and positioning options, system-slider switches and haptics.
- Bottom expand/close controls and guided permission setup.
- Build/lint and 26 tests passed.

## 0.3.0
- Compact expansion, independent orientation, selectable main stream.
- Expanded system volume controls and Sound/Vibrate/Silent.
- Paused/recent app retention.
- Build/lint and 14 tests passed.

## 0.2.0
- Material You, Monet and new slider shapes.
- Zero-volume recovery and system-muted player visibility.
- Held-key repeat without duplicate-event steps.
- Build/lint and 6 tests passed.

## 0.1.0
- Custom panel and automatic privileged per-app gain.
- Shizuku/Sui, saved levels, foreground notification and cleanup.
- Initial themes and optional volume-key handling.
- Build/lint passed; user later confirmed root-started Shizuku operation.

History reconstructed from saved archives. Publication timestamps are current, not original development dates.
