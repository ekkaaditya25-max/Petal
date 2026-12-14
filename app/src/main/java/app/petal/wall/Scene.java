package app.petal.wall;

import android.content.*;
import android.graphics.*;
import java.io.*;
import java.util.*;
import java.util.zip.*;
import org.json.*;

/** Read-only local presets. Never resolve an external URL, run a command or follow a ZIP path. */
final class Scene {
  static final String BUILTIN = "rose1";
  static final int MB = 1024 * 1024;
  final String id, title;
  final Context context;
  final Adapt plan;
  final JSONObject root, globals;
  final Map<String, File> assets = new HashMap<>();
  final Map<String, Bitmap> pictures = new HashMap<>();
  final Map<String, Typeface> fonts = new HashMap<>();
  final Set<String> notes = new LinkedHashSet<>();
  private long pixels;

  static SharedPreferences state(Context c) {
    return c.getSharedPreferences("shelf", Context.MODE_PRIVATE);
  }

  static File home(Context c) {
    return new File(c.getFilesDir(), "themes");
  }

  static String selected(Context c) {
    return state(c).getString("selected", BUILTIN);
  }

  static String active(Context c) {
    return state(c).getString("active", BUILTIN);
  }

  static String fileId(String variant) {
    return LockLayout.id(variant);
  }

  static boolean validVariant(String variant) {
    return isId(fileId(variant));
  }

  static boolean isId(String id) {
    return id != null && (BUILTIN.equals(id) || id.matches("[a-f0-9-]{36}"));
  }

  static synchronized Scene load(Context c, String id) throws Exception {
    if (!isId(id)) throw new IOException("Theme unavailable.");
    File dir = new File(home(c), id);
    if (BUILTIN.equals(id) && !new File(dir, "index.json").isFile()) {
      try (InputStream in = c.getAssets().open("rose.klck")) {
        return extract(c, id, in);
      }
    }
    return new Scene(c, dir);
  }

  static synchronized Scene add(Context c, InputStream in) throws Exception {
    if (in == null) throw new IOException("Could not open this document.");
    return extract(c, UUID.randomUUID().toString(), in);
  }

  static void clean(File d) {
    File[] kids = d.listFiles();
    if (kids != null) for (File k : kids) k.delete();
    d.delete();
  }

  static synchronized void select(Context c, String id) {
    SharedPreferences s = state(c);
    String old = selected(c);
    s.edit().putString("selected", id).apply();
    File[] dirs = home(c).listFiles();
    if (dirs != null)
      for (File d : dirs) {
        String n = d.getName();
        if (isId(n)
            && !n.equals(id)
            && !n.equals(old)
            && !n.equals(BUILTIN)
            && !n.equals(fileId(active(c)))
            && !n.equals(fileId(s.getString("pending", "")))
            && !n.equals(fileId(s.getString("lockId", "")))
            && !n.equals(fileId(s.getString("homeId", "")))) clean(d);
      }
  }

  static boolean commitLive(Context c, String id, int which) {
    if (!validVariant(id)) return false;
    SharedPreferences.Editor ed = state(c).edit().putString("active", id);
    if ((which & 1) != 0) ed.putString("homeId", id);
    if ((which & 2) != 0) ed.putString("lockId", id);
    return ed.remove("pending").commit();
  }

  private static int copy(InputStream in, File dest, int limit) throws IOException {
    try (OutputStream out = new BufferedOutputStream(new FileOutputStream(dest))) {
      byte[] buf = new byte[32768];
      int n, total = 0;
      while ((n = in.read(buf)) != -1) {
        if (Thread.currentThread().isInterrupted() || (total += n) > limit)
          throw new IOException("Theme exceeds the import size limit.");
        out.write(buf, 0, n);
      }
      return total;
    }
  }

  static String read(File f) throws IOException {
    long len = f.length();
    if (len <= 0 || len > 3 * MB) throw new IOException("Missing or oversized preset data.");
    byte[] bytes = new byte[(int) len];
    try (DataInputStream in = new DataInputStream(new FileInputStream(f))) {
      in.readFully(bytes);
    }
    return new String(bytes, "UTF-8");
  }

  private static Scene extract(Context c, String id, InputStream in) throws Exception {
    File dir = new File(home(c), id);
    if (!dir.mkdirs() && !dir.isDirectory()) throw new IOException("No space for theme.");
    boolean done = false;
    try {
      File raw = new File(dir, "pack");
      copy(in, raw, 80 * MB);
      JSONObject index = new JSONObject();
      int total = 0, count = 0;
      try (ZipFile archive = new ZipFile(raw)) {
        Enumeration<? extends ZipEntry> list = archive.entries();
        while (list.hasMoreElements()) {
          if (++count > 800) throw new IOException("Too many assets in preset.");
          ZipEntry e = list.nextElement();
          if (e.isDirectory()) continue;
          String path = e.getName().replace('\\', '/').toLowerCase(Locale.ROOT);
          if (path.length() > 512
              || path.startsWith("/")
              || Arrays.asList(path.split("/")).contains(".."))
            throw new IOException("Invalid theme path.");
          String name = path.substring(path.lastIndexOf('/') + 1);
          boolean preset = name.equals("preset.json");
          if (!preset
              && !("/" + path).contains("/bitmaps/")
              && !("/" + path).contains("/fonts/")
              && !name.matches(".+\\.(ttf|otf|png|jpg|webp|jpeg|gif|bmp)")) continue;
          String key = preset ? "preset.json" : path;
          if (index.has(key)) throw new IOException("Duplicate preset or asset.");
          // The physical file name never contains input from the archive.
          String file = "asset" + count;
          int max = Math.min(120 * MB - total, preset ? 3 * MB : 28 * MB);
          if (e.getSize() > max) throw new IOException("Preset is too large.");
          try (InputStream stream = archive.getInputStream(e)) {
            total += copy(stream, new File(dir, file), max);
          }
          index.put(key, file);
        }
      } catch (ZipException e) {
        throw new IOException("Choose a readable .klck or .klck.zip preset.");
      }
      raw.delete();
      if (!index.has("preset.json"))
        throw new IOException("No preset.json in this file. Choose a KLCK preset.");
      try (FileOutputStream f = new FileOutputStream(new File(dir, "index.json"))) {
        f.write(index.toString().getBytes("UTF-8"));
      }
      Scene result = new Scene(c, dir);
      done = true;
      return result;
    } finally {
      if (!done) clean(dir);
    }
  }

  static JSONObject object(String json) throws Exception {
    int depth = 0;
    boolean str = false, esc = false;
    for (int i = 0; i < json.length(); i++) {
      char ch = json.charAt(i);
      if (str) {
        if (esc) esc = false;
        else if (ch == '\\') esc = true;
        else if (ch == '"') str = false;
        continue;
      }
      if (ch == '"') str = true;
      if (ch == '{' || ch == '[') {
        if (++depth > 70) throw new IOException("Preset nesting is too deep.");
      } else if (ch == '}' || ch == ']') depth--;
    }
    try {
      return new JSONObject(json);
    } catch (JSONException | StackOverflowError e) {
      throw new IOException("Unreadable or protected KLCK data.");
    }
  }

  private Scene(Context c, File dir) throws Exception {
    context = c.getApplicationContext();
    id = dir.getName();
    JSONObject idx = object(read(new File(dir, "index.json")));
    Iterator<String> keys = idx.keys();
    while (keys.hasNext()) {
      String name = keys.next();
      File f = new File(dir, idx.getString(name));
      assets.put(name, f);
      assets.put(name.substring(name.lastIndexOf('/') + 1), f);
    }
    File preset = assets.get("preset.json");
    if (preset == null) throw new IOException("Missing preset.json.");
    JSONObject p = object(read(preset)), info = p.optJSONObject("preset_info");
    if (info != null && info.optBoolean("locked"))
      throw new IOException("Protected preset. Open it in KLCK or choose an unlocked export.");
    root = p.optJSONObject("preset_root");
    if (root == null
        || !root.optString("internal_type", "RootLayerModule").equals("RootLayerModule"))
      throw new IOException("This preset has no readable KLCK root.");
    if (modules(root, 0) > 900) throw new IOException("This preset has too many layers.");
    globals =
        root.optJSONObject("globals_list") == null
            ? new JSONObject()
            : root.optJSONObject("globals_list");
    String t =
        info == null
            ? ""
            : info.optString("title").replaceAll("[\\p{Cntrl}\\u202a-\\u202e]", " ").trim();
    title = t.isEmpty() ? "Untitled theme" : t.substring(0, Math.min(80, t.length()));
    plan = new Adapt(this);
  }

  static int modules(JSONObject n, int depth) throws IOException {
    if (depth > 24) throw new IOException("Too many nested groups.");
    int count = 1;
    for (JSONObject child : children(n)) {
      count += modules(child, depth + 1);
      if (count > 900) break;
    }
    return count;
  }

  static List<JSONObject> children(JSONObject n) {
    ArrayList<JSONObject> result = new ArrayList<>();
    JSONArray a = n.optJSONArray("viewgroup_items");
    if (a != null)
      for (int i = 0; i < Math.min(a.length(), 901); i++) {
        JSONObject o = a.optJSONObject(i);
        if (o != null) result.add(o);
      }
    JSONObject m = n.optJSONObject("viewgroup_items");
    if (m != null) {
      Iterator<String> it = m.keys();
      while (it.hasNext() && result.size() < 902) {
        JSONObject o = m.optJSONObject(it.next());
        if (o != null) result.add(o);
      }
    }
    return result;
  }

  File file(String uri) {
    String key =
        uri.toLowerCase(Locale.ROOT)
            .replace("kfile://org.kustom.provider/", "")
            .replace("%20", " ");
    File f = assets.get(key);
    return f != null ? f : assets.get(key.substring(key.lastIndexOf('/') + 1));
  }

  Bitmap image(String uri) {
    if (uri.isEmpty()) return null;
    if (pictures.containsKey(uri)) return pictures.get(uri);
    File f = file(uri);
    Bitmap b = null;
    if (f != null && pixels < 11500000L) {
      BitmapFactory.Options op = new BitmapFactory.Options();
      op.inJustDecodeBounds = true;
      BitmapFactory.decodeFile(f.getPath(), op);
      op.inJustDecodeBounds = false;
      op.inSampleSize = 1;
      if (op.outWidth > 0 && op.outHeight > 0 && op.outWidth <= 24576 && op.outHeight <= 24576) {
        while ((long) (op.outWidth / op.inSampleSize) * (op.outHeight / op.inSampleSize)
            > Math.min(4900000L, 11500000L - pixels)) op.inSampleSize *= 2;
        b = BitmapFactory.decodeFile(f.getPath(), op);
        if (b != null) pixels += (long) b.getWidth() * b.getHeight();
      }
    }
    if (b == null) notes.add("Missing or oversized image");
    pictures.put(uri, b);
    return b;
  }

  Typeface font(String name) {
    if (fonts.containsKey(name)) return fonts.get(name);
    File f = file(name);
    if (f != null && fonts.size() < 24 && f.length() < 20 * MB)
      try {
        Typeface t = Typeface.createFromFile(f);
        fonts.put(name, t);
        return t;
      } catch (RuntimeException ignored) {
      }
    if (name.contains("://") && !name.contains("Roboto")) notes.add("Substituted font");
    String s = name.toLowerCase(Locale.ROOT);
    return Typeface.create(
        s.contains("thin")
            ? "sans-serif-thin"
            : s.contains("light")
                ? "sans-serif-light"
                : s.contains("serif") && !s.contains("sans") ? "serif" : "sans-serif",
        s.contains("bold") || s.contains("black") ? Typeface.BOLD : Typeface.NORMAL);
  }
}
