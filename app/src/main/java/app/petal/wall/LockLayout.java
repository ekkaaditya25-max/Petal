package app.petal.wall;

import android.app.WallpaperManager;
import android.graphics.*;
import java.util.Locale;

/**
 * The live wallpaper keeps the chosen layout from the first frame, even when both destinations
 * share one surface or the phone hasn't supplied the destination yet.
 */
final class LockLayout {
  static final String LIGHT = "auto_", SHADE = "shade_", LEGACY = "os_";
  static final String FIRST = "first_", FIRST_BAND = "firstBand_";

  static boolean custom(String variant) {
    return variant != null && (variant.startsWith(FIRST) || variant.startsWith(FIRST_BAND));
  }

  static String select(String id, boolean first, boolean darken) {
    return (first ? darken ? FIRST_BAND : FIRST : darken ? SHADE : LIGHT) + id;
  }

  static boolean roseDate(String title) {
    return title.startsWith("Calendar •")
        || title.equals("Five-day calendar")
        || title.startsWith("Yesterday")
        || title.startsWith("Today");
  }

  static String id(String variant) {
    if (variant == null) return null;
    for (String prefix : new String[] {LIGHT, SHADE, LEGACY, FIRST, FIRST_BAND})
      if (variant.startsWith(prefix)) return variant.substring(prefix.length());
    return variant;
  }

  static boolean reserve(String variant, int flags, boolean preview) {
    if (custom(variant)) return false;
    // API 34+ distinguishes home-only. A preview and unknown flags use the lock layout.
    return preview || flags != WallpaperManager.FLAG_SYSTEM || variant.startsWith(LEGACY);
  }

  static boolean control(String name) {
    String key = name.toLowerCase(Locale.ROOT).replace('_', ' ').replace('-', ' ').trim();
    return key.equals("status bar")
        || key.startsWith("status bar ")
        || key.equals("statusbar")
        || key.equals("system bar")
        || key.equals("navigation bar")
        || key.equals("home indicator")
        || key.equals("gesture bar")
        || key.equals("dynamic island")
        || key.equals("home bar")
        || key.matches("(?:torch|flashlight|camera|home)(?: button| shortcut| icon)");
  }

  static void topBand(Canvas c, int w, int h) {
    // Ends above the Rose time, below the compact OS row seen on the 3a Lite.
    float end = Math.min(h * .116f, w * .26f);
    Paint p = new Paint();
    p.setShader(
        new LinearGradient(
            0,
            0,
            0,
            end,
            new int[] {0xbb332338, 0xaa392537, 0x8c392537, 0x00392537},
            new float[] {0, .63f, .82f, 1},
            Shader.TileMode.CLAMP));
    c.drawRect(0, 0, w, end, p);
  }

  static void shade(Canvas c, int w, int h) {
    // A neutral plum tint under white system icons and time. Leave the flowers intact.
    Paint p = new Paint();
    float end = Math.min(h * .322f, w * .70f);
    p.setShader(
        new LinearGradient(
            0,
            0,
            0,
            end,
            new int[] {
              0xc02e1e34, 0xb5372535, 0x9e352338, 0x84352437, 0x4e493142, 0x195c3e4c, 0x005c3e4c
            },
            new float[] {0, .25f, .54f, .68f, .79f, .90f, 1},
            Shader.TileMode.CLAMP));
    c.drawRect(0, 0, w, end, p);
  }
}
