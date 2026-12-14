package app.petal.wall;

import android.text.TextUtils;
import java.util.*;
import java.util.regex.*;
import org.json.*;

/** Import plan. Copies text overrides into this read of the JSON only. */
final class Adapt {
  static final Pattern CALL = Pattern.compile("(?i)\\b([a-z]{2,10})\\s*\\(");
  static final Set<String> LOCAL =
      new HashSet<>(
          Arrays.asList(
              "df", "dp", "tf", "if", "fl", "tc", "mu", "ce", "cm", "bp", "si", "rm", "bi", "tu",
              "gv", "lv", "pt"));
  final ArrayList<JSONObject> layers = new ArrayList<>();
  final ArrayList<String> originals = new ArrayList<>(), titles = new ArrayList<>();
  final Set<String> functions = new TreeSet<>(),
      unavailable = new TreeSet<>(),
      directions = new LinkedHashSet<>();
  final Scene scene;
  int animations, gestures, actionCount, modules;
  boolean hint, seconds, anyAnimation;
  final String key;
  final JSONObject overrides;

  Adapt(Scene scene) {
    this.scene = scene;
    key = "formula_" + scene.id;
    JSONObject saved;
    try {
      saved = Scene.object(Scene.state(scene.context).getString(key, "{}"));
    } catch (Exception e) {
      saved = new JSONObject();
    }
    overrides = saved;
    visit(scene.root);
    scan(scene.root.toString());
  }

  void scan(String s) {
    Matcher m = CALL.matcher(s);
    while (m.find()) {
      String name = m.group(1).toLowerCase(Locale.ROOT);
      if (LOCAL.contains(name)) functions.add(name);
      else if (name.length() <= 3) unavailable.add(name);
    }
    seconds =
        s.contains("CLOCK_SECOND")
            || s.contains("CLOCK_MINUTE_SMOOTH")
            || s.contains(":ss")
            || s.contains("df(ss")
            || s.contains("df(s)")
            || s.contains("tf(")
            || s.contains("tu(");
  }

  static List<JSONObject> list(JSONObject n, String key) {
    List<JSONObject> out = new ArrayList<>();
    JSONArray arr = n.optJSONArray(key);
    if (arr != null)
      for (int i = 0; i < Math.min(96, arr.length()); i++) {
        JSONObject a = arr.optJSONObject(i);
        if (a != null) out.add(a);
      }
    JSONObject map = n.optJSONObject(key);
    if (map != null) {
      if (map.has("type")) out.add(map);
      else {
        Iterator<String> keys = map.keys();
        while (keys.hasNext() && out.size() < 96) {
          JSONObject val = map.optJSONObject(keys.next());
          if (val != null) out.add(val);
        }
      }
    }
    return out;
  }

  static boolean unlock(JSONObject e) {
    return "UNLOCK".equalsIgnoreCase(e.optString("kustom_action"))
        && "KUSTOM_ACTION".equals(e.optString("action", "KUSTOM_ACTION"));
  }

  static String dir(String raw) {
    switch (raw.toUpperCase(Locale.ROOT)) {
      case "LEFT":
      case "RIGHT":
        return raw.toUpperCase(Locale.ROOT);
      case "BOTTOM":
      case "DOWN":
        return "BOTTOM";
      default:
        return "TOP";
    }
  }

  static String label(String dir) {
    return dir.equals("TOP") ? "up" : dir.equals("BOTTOM") ? "down" : dir.toLowerCase(Locale.ROOT);
  }

  String direction() {
    return directions.isEmpty() ? "TOP" : directions.iterator().next();
  }

  void visit(JSONObject o) {
    if (o.optBoolean("internal_locked")) return;
    modules++;
    if (o.optString("internal_type").endsWith("TextModule")) {
      String field = String.valueOf(layers.size());
      JSONObject expressions = o.optJSONObject("internal_formulas");
      JSONObject globalRefs = o.optJSONObject("internal_globals");
      if (!o.has("text_expression")
          && scene.kind != PresetKind.KLCK
          && (expressions == null || !expressions.has("text_expression"))
          && (globalRefs == null || !globalRefs.has("text_expression"))) {
        // Some Kustom exports omit the stock digital clock expression.
        try {
          o.put("text_expression", "$df(hh:mm)$");
        } catch (JSONException impossible) {
          throw new AssertionError(impossible);
        }
        scene.notes.add("Default time text");
      }
      String original = o.optString("text_expression");
      String title = o.optString("internal_title").trim();
      if (title.isEmpty()) title = "Text " + (layers.size() + 1);
      layers.add(o);
      originals.add(original);
      titles.add((layers.size()) + "  ·  " + title.substring(0, Math.min(56, title.length())));
      if (overrides.has(field))
        try {
          o.put("text_expression", overrides.getString(field));
          for (String key : new String[] {"internal_formulas", "internal_globals"})
            if (o.optJSONObject(key) != null) o.optJSONObject(key).remove("text_expression");
        } catch (JSONException ignored) {
        }
    }
    for (JSONObject e : list(o, "internal_events")) {
      if (!unlock(e)) {
        actionCount++;
        continue;
      }
      if (e.optString("type").startsWith("SCROLL")) directions.add(dir(e.optString("scroll_dir")));
      else {
        gestures++;
        if (o != scene.root) hint = true;
      }
    }
    if (o.has("internal_animations") && !list(o, "internal_animations").isEmpty())
      anyAnimation = true;
    for (JSONObject x : list(o, "internal_animations"))
      if (x.optString("type").startsWith("SCROLL")) animations++;
    for (JSONObject child : Scene.children(o)) visit(child);
  }

  void save(int index, String value) throws Exception {
    if (value == null || value.equals(originals.get(index)))
      overrides.remove(String.valueOf(index));
    else overrides.put(String.valueOf(index), value);
    String raw = overrides.toString();
    if (raw.length() > 60000) throw new IllegalArgumentException("Too many edits.");
    Scene.state(scene.context).edit().putString(key, raw).apply();
  }

  String report(int width, int height) {
    String local =
        functions.isEmpty() ? "No local formulas detected" : TextUtils.join(", ", functions);
    String missing =
        unavailable.isEmpty()
            ? ""
            : "\nUnavailable sources or functions · " + TextUtils.join(", ", unavailable);
    String issues =
        scene.notes.isEmpty()
            ? ""
            : "\nSkipped or simplified · " + TextUtils.join(", ", scene.notes);
    return scene.kind.name()
        + "  ·  "
        + (modules - 1)
        + " layers  ·  "
        + width
        + " × "
        + height
        + " px\nSwipe "
        + label(direction())
        + (directions.isEmpty() ? " (default)" : "")
        + "  ·  "
        + gestures
        + " touch actions  ·  "
        + animations
        + " motion rules\nLocal functions · "
        + local
        + missing
        + issues
        + (actionCount > 0 ? "\nOther actions skipped · " + actionCount : "");
  }
}
