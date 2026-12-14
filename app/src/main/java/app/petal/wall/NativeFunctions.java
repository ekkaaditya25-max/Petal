package app.petal.wall;

import static app.petal.wall.Kode.*;

import android.app.ActivityManager;
import android.app.KeyguardManager;
import android.content.Context;
import android.content.res.Configuration;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.os.*;
import android.util.DisplayMetrics;
import java.text.*;
import java.util.*;
import java.util.regex.*;

/**
 * Local functions. Never evaluate code, request a remote URL, or read a file named by a formula.
 */
final class NativeFunctions {
  static final Pattern PART = Pattern.compile("([ar]?)([0-9]{1,10})([ydMhmws])");
  static final int[] FIELD = {
    Calendar.YEAR,
    Calendar.DATE,
    Calendar.MONTH,
    Calendar.HOUR_OF_DAY,
    Calendar.MINUTE,
    Calendar.WEEK_OF_YEAR,
    Calendar.SECOND
  };

  static Calendar when(Calendar base, String input) {
    Calendar c = (Calendar) base.clone();
    if (input == null || input.isEmpty() || input.equalsIgnoreCase("now")) return c;
    if (input.matches("[0-9]{9,13}")) {
      long t = Long.parseLong(input);
      c.setTimeInMillis(input.length() <= 10 ? t * 1000L : t);
      return c;
    }
    Matcher m = PART.matcher(input);
    int pos = 0, dir = 0;
    while (m.find()) {
      if (m.start() != pos) throw new IllegalArgumentException("Invalid offset");
      pos = m.end();
      int v = Integer.parseInt(m.group(2)), f = FIELD["ydMhmws".indexOf(m.group(3))];
      if (!m.group(1).isEmpty()) dir = m.group(1).equals("a") ? 1 : -1;
      if (dir == 0) c.set(f, f == Calendar.MONTH ? v - 1 : v);
      else c.add(f, v * dir);
    }
    if (pos != input.length()) throw new IllegalArgumentException("Invalid date");
    return c;
  }

  static String duration(Calendar now, String input, String pattern) {
    long t =
        input.matches("-?\\d{1,8}")
            ? Long.parseLong(input)
            : (when(now, input).getTimeInMillis() - now.getTimeInMillis()) / 1000;
    long seconds = Math.abs(t);
    if (pattern.isEmpty())
      return seconds >= 86400
          ? seconds / 86400 + "d " + seconds / 3600 % 24 + "h"
          : seconds >= 3600
              ? seconds / 3600 + "h " + seconds / 60 % 60 + "m"
              : seconds >= 60 ? seconds / 60 + "m " + seconds % 60 + "s" : seconds + "s";
    StringBuilder out = new StringBuilder();
    boolean quote = false, prior = false;
    for (int i = 0; i < pattern.length() && i < 200; i++) {
      char ch = pattern.charAt(i);
      if (ch == 39) {
        quote = !quote;
        continue;
      }
      int ix = "wdhms".indexOf(Character.toLowerCase(ch));
      if (quote || ix < 0) {
        out.append(ch);
        continue;
      }
      int unit = new int[] {604800, 86400, 3600, 60, 1}[ix],
          mod = new int[] {10000000, 7, 24, 60, 60}[ix];
      long v = seconds / unit;
      if (prior && !Character.isUpperCase(ch)) v %= mod;
      prior = true;
      if (i + 1 < pattern.length() && pattern.charAt(i + 1) == ch) {
        if (v < 10) out.append("0");
        i++;
      }
      out.append(v);
    }
    return out.toString();
  }

  static String hex(int i) {
    return String.format(Locale.US, "#%08X", i);
  }

  static int channel(double x) {
    return Math.min(255, Math.max(0, (int) Math.round(x)));
  }

  static String make(List<String> a) {
    boolean hsv = a.get(a.size() - 1).equalsIgnoreCase("h");
    int count = a.size() - (hsv || a.get(a.size() - 1).equalsIgnoreCase("r") ? 1 : 0);
    if (count != 3 && count != 4) throw new IllegalArgumentException();
    int alpha = count == 4 ? channel(n(a.get(0))) : 255;
    double r = n(a.get(count - 3)), g = n(a.get(count - 2)), b = n(a.get(count - 1));
    return hex(
        hsv
            ? Color.HSVToColor(alpha, new float[] {(float) r, (float) g / 100, (float) b / 100})
            : Color.argb(alpha, channel(r), channel(g), channel(b)));
  }

  static String edit(int color, String op, double amt) {
    float[] hsv = new float[3];
    Color.colorToHSV(color, hsv);
    int a = Color.alpha(color), r = Color.red(color), g = Color.green(color), b = Color.blue(color);
    float f = (float) Math.max(0, Math.min(1, amt / 100));
    switch (op.toLowerCase(Locale.ROOT)) {
      case "invert":
        return hex(Color.argb(a, 255 - r, 255 - g, 255 - b));
      case "contrast":
        return Color.luminance(color) > .179 ? "#FF000000" : "#FFFFFFFF";
      case "alpha":
        return hex(Color.argb(channel(f * 255), r, g, b));
      case "comp":
        hsv[0] = (hsv[0] + 180) % 360;
        break;
      case "sat":
        hsv[1] = f;
        break;
      case "lum":
      case "val":
        hsv[2] = f;
        break;
      case "hue":
        hsv[0] = (float) ((amt % 360 + 360) % 360);
        break;
      case "a":
        return str(a);
      case "r":
        return str(r);
      case "g":
        return str(g);
      case "b":
        return str(b);
      default:
        if (!op.startsWith("#")) throw new IllegalArgumentException();
        int end = Renderer.color(op, color);
        return hex(
            Color.argb(
                channel(a + (Color.alpha(end) - a) * f),
                channel(r + (Color.red(end) - r) * f),
                channel(g + (Color.green(end) - g) * f),
                channel(b + (Color.blue(end) - b) * f)));
    }
    return hex(Color.HSVToColor(a, hsv));
  }

  static String palette(Kode k, String mode, String src, String alt) {
    if ((k.budget -= 550) < 0) throw new IllegalArgumentException();
    Bitmap bm = k.scene.image(src);
    if (bm == null) return alt;
    Map<Integer, Integer> counts = new HashMap<>();
    int best = 0, chosen = 0;
    float[] hsv = new float[3];
    for (int i = 0; i < 20; i++)
      for (int j = 0; j < 20; j++) {
        int pixel = bm.getPixel(i * bm.getWidth() / 20, j * bm.getHeight() / 20);
        if (Color.alpha(pixel) < 160) continue;
        Color.colorToHSV(pixel, hsv);
        if ((mode.contains("vibrant") && hsv[1] < .35f) || (mode.contains("muted") && hsv[1] > .5f))
          continue;
        int key = pixel & 0xf0f0f0;
        int tally = counts.getOrDefault(key, 0) + 1;
        counts.put(key, tally);
        if (tally > best) {
          best = tally;
          chosen = pixel;
        }
      }
    if (best == 0) return alt;
    return mode.endsWith("bc") || mode.endsWith("tc") ? edit(chosen, "contrast", 0) : hex(chosen);
  }

  static String aux(Kode env, String fn, List<String> a) {
    String k = at(a, 0), v = at(a, 1), b = at(a, 2), d = at(a, 3);
    double x = n(v), y = n(b);
    int m = (int) x, t = (int) y;
    switch (fn) {
      case "pt":
        switch (k) {
          case "width":
            return "720";
          case "height":
            return str(env.height);
          case "cx":
            return "360";
          case "cy":
            return str(env.height / 2d);
          case "ratio":
            return str(env.height / 720d);
          case "percent":
            return str(x * y / 100);
          case "clamp":
            return str(Math.max(y, Math.min(n(d), x)));
          case "surface":
            return env.interactive ? "session" : (env.systemClock || env.noDates) ? "lock" : "home";
          case "hidedates":
            return env.noDates ? "1" : "0";
          case "phoneclock":
            return env.systemClock ? "1" : "0";
          case "mode":
            return env.interactive ? "session" : "wallpaper";
          case "fit":
            return str(x * env.height / Math.max(1, y));
          case "fallback":
            return v.isEmpty() || v.equalsIgnoreCase("NA") ? b : v;
        }
        break;
      case "cm":
        return make(a);
      case "ce":
        return edit(Renderer.color(k, 0), v, y);
      case "bp":
        return palette(env, k, v, b);
      case "tf":
        return duration(env.now, k, v);
      case "dp":
        if (v.isEmpty()) return str(when(env.now, k).getTimeInMillis() / 1000);
        try {
          if (v.equals("auto")) return str(java.time.Instant.parse(k).getEpochSecond());
          if (v.length() > 96) throw new IllegalArgumentException();
          return str(new SimpleDateFormat(v, Locale.ENGLISH).parse(k).getTime() / 1000);
        } catch (Exception e) {
          throw new IllegalArgumentException();
        }
      case "tu":
        {
          long bucket = env.now.getTimeInMillis() / (long) Math.max(1000, x * 60000);
          int min = (int) Math.min(y, n(d)), max = (int) Math.max(y, n(d));
          int range = (int) Math.min(1000000L, 1L + max - min);
          if (k.equals("seq")) return str(min + Math.floorMod(bucket, (long) range));
          if (k.equals("rnd")) return str(min + new Random(bucket).nextInt(range));
          break;
        }
      case "fl":
        {
          if (env.loops > 0 || b.length() > 200 || d.length() > 200)
            throw new IllegalArgumentException();
          StringBuilder r = new StringBuilder();
          env.loops++;
          try {
            int i = (int) n(k), step = i <= m ? 1 : -1;
            for (int j = 0; j < 100 && step * (long) i <= step * (long) m; j++) {
              if (j > 0) r.append(at(a, 4));
              String val = d.replaceAll("\\bi\\b", Integer.toString(i));
              r.append(
                  val.contains("(") || val.matches("[0-9 +*/.-]+")
                      ? env.expand("$" + val + "$")
                      : val);
              int next =
                  (int) n(env.expand("$" + b.replaceAll("\\bi\\b", Integer.toString(i)) + "$"));
              if (next == i || r.length() > 4096) break;
              i = next;
            }
            return r.toString();
          } finally {
            env.loops--;
          }
        }
      case "tc":
        {
          switch (k) {
            case "u":
              return v.toUpperCase(Locale.getDefault());
            case "l":
              return v.toLowerCase(Locale.getDefault());
            case "c":
            case "cap":
              {
                StringBuilder s = new StringBuilder();
                boolean up = true;
                for (int i = 0; i < v.length(); i++) {
                  char ch = v.charAt(i);
                  s.append(up ? Character.toUpperCase(ch) : Character.toLowerCase(ch));
                  up = Character.isWhitespace(ch);
                }
                return s.toString();
              }
            case "lines":
              return str(v.split("\n", -1).length);
            case "count":
              return b.isEmpty() ? "0" : str((v.length() - v.replace(b, "").length()) / b.length());
            case "lpad":
            case "rpad":
              {
                String fill = d.isEmpty() ? "0" : d;
                int count = Math.max(0, Math.min(2048, t) - v.length());
                StringBuilder pad = new StringBuilder();
                while (pad.length() < count) pad.append(fill);
                String content = pad.substring(0, count);
                return k.equals("lpad") ? content + v : v + content;
              }
            case "ell":
              return v.length() <= t ? v : v.substring(0, Math.max(0, t)) + "…";
            case "ord":
              int u = Math.abs(m % 100);
              return u >= 11 && u <= 13
                  ? "th"
                  : u % 10 == 1 ? "st" : u % 10 == 2 ? "nd" : u % 10 == 3 ? "rd" : "th";
            case "roman":
              {
                if (m < 1 || m > 3999) return v;
                int[] vals = {1000, 900, 500, 400, 100, 90, 50, 40, 10, 9, 5, 4, 1};
                String[] names = {
                  "M", "CM", "D", "CD", "C", "XC", "L", "XL", "X", "IX", "V", "IV", "I"
                };
                StringBuilder r = new StringBuilder();
                for (int i = 0; i < vals.length; i++)
                  while (m >= vals[i]) {
                    m -= vals[i];
                    r.append(names[i]);
                  }
                return r.toString();
              }
            case "nfmt":
              return NumberFormat.getNumberInstance().format(x);
            case "html":
              return android.text.Html.fromHtml(v, android.text.Html.FROM_HTML_MODE_LEGACY)
                  .toString();
            case "url":
              return android.net.Uri.encode(v);
            case "asort":
            case "nsort":
              {
                String sep = b.isEmpty() ? " " : b;
                String[] list = v.split(Pattern.quote(sep));
                if (list.length > 512) throw new IllegalArgumentException();
                Comparator<String> comp =
                    k.equals("nsort")
                        ? Comparator.comparingDouble(Kode::n)
                        : String.CASE_INSENSITIVE_ORDER;
                Arrays.sort(list, d.equalsIgnoreCase("desc") ? comp.reversed() : comp);
                return String.join(sep, list);
              }
          }
          break;
        }
      case "mu":
        switch (k) {
          case "log":
            return str(Math.log10(x));
          case "ln":
            return str(Math.log(x));
          case "asin":
            return str(Math.toDegrees(Math.asin(x)));
          case "acos":
            return str(Math.toDegrees(Math.acos(x)));
          case "atan":
            return str(Math.toDegrees(Math.atan(x)));
          case "atan2":
            return str(Math.toDegrees(Math.atan2(x, y)));
          case "rnd":
            return str(Math.floor(Math.random() * (Math.abs(x - y) + 1)) + Math.min(x, y));
          case "d2h":
            return Integer.toHexString(m).toUpperCase(Locale.ROOT);
          case "h2d":
            return str(Long.parseLong(v, 16));
        }
        break;
      case "si":
        if (k.equals("rratio")) return str(env.height / 720d);
        if (k.equals("mindex")) return str(env.index);
        if (k.equals("mcount")) return str(env.count);
        if (k.equals("land")) return env.height < 720 ? "1" : "0";
        if (k.equals("visible")) return "1";
        if (k.equals("aver")) return Build.VERSION.RELEASE;
        if (k.equals("build")) return Build.DISPLAY;
        if (k.equals("boot"))
          return str((System.currentTimeMillis() - SystemClock.elapsedRealtime()) / 1000);
        break;
    }
    Context ctx = env.scene.context;
    if (ctx != null) {
      DisplayMetrics dm = ctx.getResources().getDisplayMetrics();
      if (fn.equals("si")) {
        switch (k) {
          case "swidth":
            return str(dm.widthPixels / dm.density);
          case "sheight":
            return str(dm.heightPixels / dm.density);
          case "sdpi":
            return str(dm.densityDpi);
          case "sdensity":
            return str(dm.density);
          case "skpi":
            return str(dm.widthPixels / 720d);
          case "darkmode":
            return (ctx.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)
                    == Configuration.UI_MODE_NIGHT_YES
                ? "1"
                : "0";
          case "powersave":
            return ctx.getSystemService(PowerManager.class).isPowerSaveMode() ? "1" : "0";
          case "locked":
            return ctx.getSystemService(KeyguardManager.class).isKeyguardLocked() ? "1" : "0";
        }
      }
      if (fn.equals("bi")) {
        android.content.Intent i =
            ctx.registerReceiver(
                null,
                new android.content.IntentFilter(android.content.Intent.ACTION_BATTERY_CHANGED));
        if (i != null)
          switch (k) {
            case "temp":
              return str(i.getIntExtra("temperature", 0) / 10d);
            case "volt":
              return str(i.getIntExtra("voltage", 0));
            case "source":
              int src = i.getIntExtra("plugged", 0);
              return src == 1 ? "AC" : src == 2 ? "USB" : src == 4 ? "WIRELESS" : "NONE";
            case "status":
              int st = i.getIntExtra("status", 0);
              return st == 5
                  ? "FULL"
                  : st == 2 ? "CHARGING" : st == 3 ? "DISCHARGING" : "NOT_CHARGING";
          }
      }
      if (fn.equals("rm")) {
        ActivityManager.MemoryInfo mem = new ActivityManager.MemoryInfo();
        ctx.getSystemService(ActivityManager.class).getMemoryInfo(mem);
        StatFs stat = new StatFs(ctx.getFilesDir().getPath());
        switch (k) {
          case "mtot":
            return str(mem.totalMem / 1048576);
          case "mfree":
            return str(mem.availMem / 1048576);
          case "mused":
            return str((mem.totalMem - mem.availMem) / 1048576);
          case "fstot":
            return str(stat.getTotalBytes() / 1048576);
          case "fsfree":
            return str(stat.getAvailableBytes() / 1048576);
          case "fsused":
            return str((stat.getTotalBytes() - stat.getAvailableBytes()) / 1048576);
        }
      }
    }
    env.scene.notes.add("Unsupported function · " + fn + "()");
    return "";
  }
}
