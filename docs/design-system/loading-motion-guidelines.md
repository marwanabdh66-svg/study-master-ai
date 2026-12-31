# Takharruji — Loading & Motion Guidelines

## Status
Approved visual specification for implementation on the active work branch. This document describes intended behavior and the current implementation boundary; it is not a claim that device-level animation QA has passed.

## Brand mark
Use the approved `app/src/main/assets/takharruji_logo.png` artwork. Do not redraw, recolor, crop, blur, or apply shimmer to the logo.

- Royal blue: `#1E70E7` (RGB 30, 112, 231).
- Warm gold/orange: `#F2A024` (RGB 242, 160, 36).
- Preserve the original logo proportions and transparent margins.

## Loading motion
1. Entrance: 700 ms, smooth reveal.
2. Idle: gentle 100%–103% breathing pulse, 2.5-second cycle.
3. Sparkles: small, alternating blue/gold glints with low visual intensity; keep them outside the logo artwork.
4. Success: a brief 1.055 stretch/jump cue, followed by a 400 ms fade/exit.
5. Never show a success outro unless the associated operation actually completed. Indeterminate operations must remain in the idle state and provide an error/retry state on failure.

## Mascot-layer animation requirement
The currently shipped logo is one raster image. Its smile, eyes, cap, shoulder and tassel are not separate animation layers. Therefore, eye wink and independent tassel sway must not be faked by scaling or distorting the complete logo. To implement those two motions faithfully, provide approved transparent assets/layers for:
- smile;
- left eye and right eye;
- cap;
- tassel;
- blue shoulder/support.

Until those assets are available, preserve the official artwork and use only whole-logo breathing, reveal, subtle sparkles and success transition.

## Loading copy and progress
- Optional Arabic messages: «نُجهّز لك متعة التعلم...»، «لحظات ونبدأ معاً...»، «الذكاء الاصطناعي يُحضّر درسك...».
- Do not display invented percentages. A progress bar is shown only when the operation reports measurable progress; otherwise use the branded indeterminate indicator.
- Keep the splash screen free of extra copy unless a specific flow requires status text.
- On failure, stop the success animation and show a clear retry/error state.

## Screen transitions
- Use a short, soft fade combined with a small vertical movement.
- Avoid abrupt full-screen slides, strong bounce between pages, and simultaneous competing animations.
- Preserve RTL direction and keep navigation controls stable during transitions.
- Respect system animation/ accessibility settings where supported.

## Pre-build visual and behavior QA checklist

### Brand and loading
- [ ] Official logo asset is present, sharp, uncropped and unchanged in color.
- [ ] Splash entrance completes in approximately 700 ms.
- [ ] Breathing pulse stays within 100%–103% and repeats every 2.5 seconds.
- [ ] Sparkles remain subtle and use only the approved blue/gold palette.
- [ ] Success animation runs only after real completion, then exits in approximately 400 ms.
- [ ] No fake percentage is shown for indeterminate work.
- [ ] Failure state stops loading and offers a usable retry path.
- [ ] Eye wink and tassel sway are only enabled after separate transparent animation layers are supplied.

### Navigation and layout
- [ ] Page transitions are smooth, short and do not flash blank content.
- [ ] RTL order, back behavior and selected navigation state remain correct.
- [ ] Header and bottom navigation do not jump or duplicate during transitions.
- [ ] Small phone, large phone and wide-screen layouts remain readable.
- [ ] Text scaling and system font size do not clip buttons or labels.

### Reader
- [ ] Local EPUB opens and restores the correct profile/book reading position.
- [ ] Local PDF opens and restores its saved page.
- [ ] Search, table of contents, bookmarks, notes and highlights work on real files.
- [ ] Toolbar remains reachable on narrow screens and does not cover reading content.
- [ ] Missing, corrupt and unsupported files show a clear recoverable error.
- [ ] The fallback/demo reader is never presented as a real textbook.

### Downloads
- [ ] Queue states (queued, downloading, paused, completed, failed, cancelled) are accurate.
- [ ] Byte counts and percentages reflect actual task values.
- [ ] Pause, resume, retry and delete behave correctly.
- [ ] Offline state is clear; partial downloads are not marked complete.
- [ ] Completed files open from app-private storage.

### Backup and restore
- [ ] Backup includes the intended local database and user files.
- [ ] Export cancellation and storage permission errors are handled.
- [ ] Restore validates archive contents before replacing current data.
- [ ] Restore failure leaves the existing data intact.
- [ ] User receives a clear warning before replacement and a completion result afterward.
- [ ] Backup is verified by restoring a test copy, not merely by checking that a ZIP was created.

### Release gate
- [ ] Static source review completed.
- [ ] Gradle build and automated checks pass.
- [ ] Install and launch on a physical Android device.
- [ ] Visual QA performed on the physical device.
- [ ] Reader/download/backup end-to-end checks pass.
- [ ] No merge to `main` or APK release until explicitly requested.
