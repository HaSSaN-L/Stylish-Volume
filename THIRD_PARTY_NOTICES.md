# Style references

Volume++ by noel-digital-fan, MIT license:
https://github.com/noel-digital-fan/volume_plus_plus

Reference files: app/src/main/java/com/volume_plus_plus/app/overlay/OverlayStyle.kt and VolumeSlider.kt.
Reference screenshots: docs/screenshots/panel-android11.png, panel-android12.png, panel-android15.png.
Geometry used: Android 11 line/thumb; Android 12 40dp capsule growing over a thin center stick with minimum capsule diameter; Android 15 40dp filled-pill track.
Colors remain controlled by the user's Monet choice. Horizontal layouts and app mixing are adaptations, not exact OEM panel reproductions.
The upstream MIT notice is retained in app/src/main/assets/volume-plus-plus-LICENSE.txt.

One UI community reference (visual inspiration only, no code copied):
https://github.com/thejaustin/SuperShade
Its documented 44dp pill-shaped slider is used as a geometry reference. No official Samsung SystemUI code or proprietary assets are included.
Samsung design guidance was also reviewed:
https://design.samsung.com/global/contents/one-ui/download/oneui_design_guide_eng.pdf

Midnight, Paper and Aurora were color themes over classic line/thumb geometry and were removed in v0.8. Android 11 and OxygenOS remain separate choices.
OxygenOS reference: https://github.com/DHD2280/Oxygen-Customizer (GPL-3.0; VolumePanel.java reviewed only, no code copied). OnePlus announcement: https://community.oneplus.com/thread/1596573338673610760 . The OSS hook customizes the OEM renderer rather than publishing its geometry, so the OxygenOS entry is explicitly an approximation, with a narrower pill and press-state contraction. It is not an exact OEM implementation.
Additional visual references:
- Nothing dots: https://github.com/AgentKosticka/Amply ; screenshot docs/assets/amply-overlay-collapsed.png. A 16-dot grayscale progress column with rounded dark housing was inspected. Our independently drawn implementation adapts it to both directions and app mixing.
- The separate Nothing app theme uses independently chosen AMOLED black surfaces, white text, red accents and Android's built-in monospace font. It does not bundle Nothing branding assets or proprietary fonts and does not select a panel style.
- HyperOS glass visual reference: https://github.com/Houssam-2021/Blur . This reference is source-available under PolyForm Noncommercial, not a permissive open-source renderer. No renderer or shader code from it is included. Our independently drawn glass-inspired theme does not capture the screen or implement refraction. The v0.8 geometry review is documented below.

## v0.8 visual review

- OxygenOS: primary community screenshot inspected at https://community.oneplus.com/thread/1628873626121928704 (image https://forumstatic.oneplusmobile.com/opforum-gl/upload/image/app/thread/20240629/3230026401671638901/1628847591556907012/1628847591556907012.jpg). The reference shows white fill clipped to a rounded rail, a flat fill boundary and bottom-aligned glyphs. This release independently adapts that structure; dimensions are our own.
- HyperOS: Xiaomi's own Xiaomi 14T Pro volume guide and screenshot inspected at https://www.mi.com/th/support/faq/details/KA-505960/ (image https://xiaomiknowledge.blob.core.windows.net/image/1a8e13da-d992-ef11-8a6a-000d3ac87f33.png). The wider rounded media rail, neutral translucent surface and matching rounded actions inform the redesign. The glass treatment remains an adaptation, not exact OEM rendering or refraction.
- One UI: Samsung slider guidance https://design.samsung.com/global/contents/one-ui/download/oneui_design_guide_eng.pdf was reviewed. The app uses an independently dimensioned slim rail and neutral/Monet fill, with separate rounded actions. This is an inspired layout rather than a claim to reproduce every One UI version.
- Android 11/12/15: local copies of the Volume++ reference screenshots were reviewed again. The Android 12 center stick and Android 15 full track remain separate; the capsule glyph now follows the leading end of the fill.
- Button shapes, stream glyphs and the new clipped/gradient rails are independently drawn. No additional third-party code, images, fonts or logos are bundled.
- Window blur behavior follows Android's documented API and runtime limitations: https://source.android.com/docs/core/display/window-blurs . Screen content is not captured.
