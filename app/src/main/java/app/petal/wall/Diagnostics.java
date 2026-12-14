package app.petal.wall;

import android.content.Context;
import android.content.SharedPreferences;

/** Fixed counters only. No messages, paths, identifiers or network channel. */
final class Diagnostics {
  enum Event {
    START("App starts"),
    IMPORT("Imports completed"),
    LIVE("Live selections confirmed"),
    STILL("Still wallpapers applied"),
    READ_ERROR("Import errors"),
    PICKER_ERROR("Picker unavailable"),
    APPLY_ERROR("Wallpaper errors");

    final String label;

    Event(String label) {
      this.label = label;
    }
  }

  private final SharedPreferences store;

  Diagnostics(Context c) {
    store = c.getSharedPreferences("local_counts", Context.MODE_PRIVATE);
  }

  boolean enabled() {
    return store.getBoolean("optedIn", false);
  }

  void enable(boolean on) {
    if (on) store.edit().putBoolean("optedIn", true).apply();
    else store.edit().clear().apply();
  }

  void reset() {
    store.edit().clear().putBoolean("optedIn", enabled()).apply();
  }

  int count(Event e) {
    return store.getInt(e.name(), 0);
  }

  void record(Event e) {
    if (!enabled()) return;
    int count = count(e);
    if (count < Integer.MAX_VALUE) store.edit().putInt(e.name(), count + 1).apply();
  }
}
