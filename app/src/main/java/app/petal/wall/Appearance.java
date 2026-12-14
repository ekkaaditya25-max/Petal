package app.petal.wall;

import android.content.SharedPreferences;
import java.io.IOException;

/** Cosmetic choices are fixed in code. Imported data never reaches this interface. */
final class Appearance {
  static final String ABSENT = "null";
  static final String[] KEYS = {
    "status_bar_show_battery_percent", "clock_seconds", "animator_duration_scale"
  };
  static final String[] AREAS = {"system", "secure", "global"};
  static final String[] LABELS = {
    "Battery percentage", "Status clock seconds", "Animator duration"
  };
  static final String[][] VALUES = {{"0", "1"}, {"0", "1"}, {"0.5", "1", "1.5"}};

  interface Link {
    String read(int index) throws Exception;

    void write(int index, String value) throws Exception;
  }

  static boolean valid(int i, String value) {
    if (i < 0 || i >= KEYS.length || value == null) return false;
    if (ABSENT.equals(value)) return true;
    return i == 2
        ? value.matches("(?:[0-9]|10)(?:\\.[0-9]{1,6})?") && Double.parseDouble(value) <= 10
        : value.equals("0") || value.equals("1");
  }

  static boolean same(int i, String a, String b) {
    return valid(i, a)
        && valid(i, b)
        && (a.equals(b)
            || (i == 2
                && !ABSENT.equals(a)
                && !ABSENT.equals(b)
                && Double.parseDouble(a) == Double.parseDouble(b)));
  }

  private final SharedPreferences prefs;
  private final Link link;

  Appearance(SharedPreferences prefs, Link link) {
    this.prefs = prefs;
    this.link = link;
  }

  /** Journal each change before the call. Interrupted writes remain recoverable on the next run. */
  synchronized String apply(int i, int choice) throws Exception {
    if (i < 0 || i >= KEYS.length || choice < 0 || choice >= VALUES[i].length)
      throw new IllegalArgumentException();
    String next = VALUES[i][choice], now = link.read(i), old = prefs.getString("before" + i, now);
    if (!valid(i, now) || !valid(i, old)) throw new IOException();
    if (same(i, now, next)) return LABELS[i] + " already set.";
    if (!same(i, now, old)
        && !same(i, now, prefs.getString("last" + i, null))
        && !same(i, now, prefs.getString("previous" + i, null)))
      return LABELS[i] + " changed outside Petal. Skipped.";
    if (!prefs
        .edit()
        .putString("before" + i, old)
        .putString("last" + i, next)
        .putString("previous" + i, now)
        .commit()) throw new IOException();
    link.write(i, next);
    if (!same(i, link.read(i), next)) throw new IOException();
    if (same(i, next, old)) clear(i);
    else if (!prefs.edit().remove("previous" + i).commit()) throw new IOException();
    return LABELS[i] + " saved.";
  }

  private void clear(int i) throws IOException {
    if (!prefs.edit().remove("before" + i).remove("last" + i).remove("previous" + i).commit())
      throw new IOException();
  }

  synchronized String restore(int i) throws Exception {
    String old = prefs.getString("before" + i, null);
    if (old == null) return "";
    if (!valid(i, old)) throw new IOException();
    String now = link.read(i);
    if (!same(i, now, old)) {
      if (!same(i, now, prefs.getString("last" + i, null))
          && !same(i, now, prefs.getString("previous" + i, null)))
        return LABELS[i] + " changed outside Petal. Skipped.";
      link.write(i, old);
      if (!same(i, link.read(i), old)) throw new IOException();
    }
    clear(i);
    return LABELS[i] + " restored.";
  }
}
