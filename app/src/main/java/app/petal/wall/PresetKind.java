package app.petal.wall;

import android.content.Context;
import android.database.Cursor;
import android.net.Uri;
import android.provider.OpenableColumns;
import java.util.Locale;

/** File names are layout hints only. Scene always validates the manifest and the module tree. */
enum PresetKind {
  KLCK,
  KLWP,
  KWGT,
  KOMP,
  KWCH,
  KUSTOM;

  boolean compact() {
    return this == KWGT || this == KOMP || this == KWCH;
  }

  static PresetKind fromName(String name) {
    if (name == null) return KUSTOM;
    String file = name.trim().toLowerCase(Locale.ROOT);
    if (file.endsWith(".zip")) file = file.substring(0, file.length() - 4);
    for (PresetKind k : values())
      if (file.endsWith("." + k.name().toLowerCase(Locale.ROOT))) return k;
    return KUSTOM;
  }

  static PresetKind fromDocument(Context c, Uri uri) {
    try (Cursor cur =
        c.getContentResolver()
            .query(uri, new String[] {OpenableColumns.DISPLAY_NAME}, null, null, null)) {
      if (cur != null && cur.moveToFirst()) {
        int i = cur.getColumnIndex(OpenableColumns.DISPLAY_NAME);
        PresetKind kind = fromName(i >= 0 ? cur.getString(i) : null);
        if (kind != KUSTOM) return kind;
      }
    } catch (RuntimeException ignored) {
      /* Some document providers expose only a stream. */
    }
    return fromName(uri.getLastPathSegment());
  }
}
