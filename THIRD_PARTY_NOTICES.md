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

Midnight, Paper and Aurora are color themes over the classic line/thumb geometry, rather than claims of a manufacturer style. Android 11 and OxygenOS remain separate choices.
OxygenOS reference: https://github.com/DHD2280/Oxygen-Customizer (GPL-3.0; VolumePanel.java reviewed only, no code copied). OnePlus announcement: https://community.oneplus.com/thread/1596573338673610760 . The OSS hook customizes the OEM renderer rather than publishing its geometry, so the OxygenOS entry is explicitly an approximation, with a narrower pill and press-state contraction. It is not an exact OEM implementation.
Additional visual references:
- Nothing dots: https://github.com/AgentKosticka/Amply ; screenshot docs/assets/amply-overlay-collapsed.png. A 16-dot grayscale progress column with rounded dark housing was inspected. Our independently drawn implementation adapts it to both directions and app mixing.
- The separate Nothing app theme uses independently chosen AMOLED black surfaces, white text, red accents and Android's built-in monospace font. It does not bundle Nothing branding assets or proprietary fonts and does not select a panel style.
- HyperOS glass visual reference: https://github.com/Houssam-2021/Blur . This reference is source-available under PolyForm Noncommercial, not a permissive open-source renderer. No renderer or shader code from it is included. Our glass-inspired theme reuses the existing Volume++-referenced pill engine with independently chosen translucency and border colors. It does not capture the screen or implement refraction.
