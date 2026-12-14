# Formula Lab and Swipe session

The app interprets a subset of the Kustom syntax in Java. The parser does not invoke Kustom or a command interpreter. Only the original app knows how to execute every proprietary module, and some data needs network access, credentials, external providers or Android permissions. No new permission is requested to resolve an unavailable formula.

## Editing an imported theme

Tap **Formula Lab** for the screen size, detected swipe, touch targets and an import report. Select a text layer, edit it and inspect the result. Tap **Save formula** to change Petal's local copy. The app selects Live theme. Inspect an edited time layer in Theme clock on first lock or Try gesture. A date layer can be intentionally hidden in the first-lock layout. A running Petal Live service can also refresh a saved edit. **Restore original** removes the override on this layer. The original archive is never modified. A second import creates a new copy.

If the typeface is a digits-only clock font, keep the expression numeric or choose another layer. A preview can differ from a complex source theme. Unsupported layers, external media and permission-dependent data can be omitted.

## Examples

| Expression | What it does |
|---|---|
| `$df(HH:mm)$` | Time using fixed 24-hour digits |
| `$df(EEE, a1d)$` | Tomorrow's weekday |
| `$tf(0h0m0sa1d, hh:mm:ss)$` | Countdown until midnight |
| `$bi(level)$%` | Phone battery |
| `$if(bi(charging), "Charging", "On battery")$` | Conditional text |
| `$tc(lpad,7,3)$` | Pad a value to three digits |
| `$fl(1,4,"i+1","i"," ")$` | Bounded sequence |
| `$ce(#FF0000,alpha,50)$` | Return a translucent red colour string |
| `$pt(height)$` | Canvas height in a 720-unit coordinate system |
| `$pt(fit,180,1560)$` | Scale an original vertical distance to this screen height |
| `$pt(percent,si(rwidth),25)$` | One quarter of the canvas width |
| `$pt(clamp,bi(level),10,80)$` | Limit a value to a range |
| `$pt(fallback,aq(index),"—")$` | Provide text for missing data |
| `$pt(mode)$` | session or wallpaper |
| `$pt(surface)$` | lock, home or session according to the current render layout |
| `$pt(phoneclock)$` | 1 when space is reserved for the phone clock, otherwise 0 |
| `$pt(hidedates)$` | 1 when using the first-lock theme clock layout without the theme dates, otherwise 0 |

The new pt function also has width, cx, cy and ratio. Implemented families include selected df, dp, tf, if, lv, gv, fl, tc, mu, cm, ce, bp, tu, bi, si and rm operations. Functions are bounded. Date and text patterns cover common cases. Palette and colour adjustments are approximations. Loops are limited to 100 iterations. Timer updates are sampled. Arbitrary regular expressions, commands, web calls, media control, location, fitness, notifications, AQI, weather feeds and private data are excluded. The report detects function names by syntax. It does not certify that every argument of a recognized function is supported.

## Foreground gesture mode

Pick **Swipe session**. The default is the imported SCROLL_END direction, with up as the fallback. An explicit direction can be saved for this app copy. Try gesture opens a demonstration only. Start session opens a foreground activity that may be shown while the device is locked. Use the power button to lock the phone while this activity is in front. It never locks the device on its own. Android controls whether the activity stays in front on wake. It can be closed with Back.

In this mode, recognized UNLOCK events use directional distance or a short deliberate fling. Supported tap actions use the layer bounds. Transformed hit areas are approximated by axis-aligned boxes. A tap, double tap or held tap is handled on release. Scroll, fade, scale and rotation are approximated using Android Canvas. Petal ignores other preset actions. It never executes arbitrary intents from a preset.

When locked, a completed gesture calls the official KeyguardManager.requestDismissKeyguard API. Android owns every credential prompt. A cancelled prompt leaves the device locked. On an unlocked phone, the gesture ends the foreground session. Android controls the system lock screen outside of this session. There is no boot startup or screen-on activity launcher and no overlay permission.

## Session controls

Camera, Home and Torch are three separate switches in Swipe session, initially off. The switches stay local to Petal and are independent of imported actions. Camera requests Android’s secure still camera if either lock check is true. There is no fallback to an unlocked camera intent while locked. Home waits for Android’s dismissal callback when locked. Torch uses the Android camera permission and a rear flash. Petal attempts to switch off a torch it started when the session pauses. The optional swipe feedback uses the system haptic setting. Gesture previews do not start other apps, light the flash or dismiss the keyguard.

Petal uses the immersive activity APIs on start, resume and focus. The shade option affects only the lock wallpaper. No shortcut or swipe hint is burned into the wallpaper by Petal. A preset that draws these inside a picture may still show them.

## References

- [Kustom function reference](https://docs.kustom.rocks/docs/reference/functions/)
- [Android foreground activity visibility](https://developer.android.com/reference/android/app/Activity#setShowWhenLocked(boolean))
- [Android keyguard authentication](https://developer.android.com/reference/android/app/KeyguardManager#requestDismissKeyguard(android.app.Activity,%20android.app.KeyguardManager.KeyguardDismissCallback))
