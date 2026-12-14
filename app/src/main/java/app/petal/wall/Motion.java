package app.petal.wall;

import android.graphics.*;
import java.util.*;
import org.json.JSONObject;

/**
 * Converts native preset directions, hit regions and scroll animations into Android Canvas units.
 */
final class Motion {
  static final class Zone {
    final RectF bounds;
    final String type;

    Zone(RectF bounds, String type) {
      this.bounds = bounds;
      this.type = type;
    }
  }

  final List<Zone> zones = new ArrayList<>();
  final List<JSONObject> root;
  final Set<String> directions = new LinkedHashSet<>();
  final String preferred;
  final boolean adapt;
  String direction;
  float progress, dock;

  Motion(Scene scene, String override) {
    root = Adapt.list(scene.root, "internal_events");
    adapt = override == null || override.isEmpty() || override.equals("AUTO");
    if (adapt) directions.addAll(scene.plan.directions);
    if (directions.isEmpty()) directions.add(adapt ? "TOP" : Adapt.dir(override));
    direction = preferred = directions.iterator().next();
  }

  boolean horizontal() {
    return "RIGHT".equals(direction) || "LEFT".equals(direction);
  }

  int sign() {
    return direction.equals("TOP") || direction.equals("LEFT") ? -1 : 1;
  }

  float drag(float dx, float dy, float width, float height) {
    String d =
        Math.abs(dx) > Math.abs(dy) ? (dx > 0 ? "RIGHT" : "LEFT") : (dy > 0 ? "BOTTOM" : "TOP");
    if (!directions.contains(d)) return progress = 0;
    direction = d;
    return progress =
        Math.min(
            1,
            Math.abs(horizontal() ? dx : dy)
                / Math.max(1, (horizontal() ? width * .34f : height * .215f)));
  }

  static String kind(JSONObject e) {
    String t = e.optString("type", "SINGLE_TAP");
    if (t.equals("LONG_CLICK") || t.equals("LONG_TAP")) return "LONG_PRESS";
    if (t.equals("TAP")) return "SINGLE_TAP";
    return t;
  }

  void begin() {
    zones.clear();
    for (JSONObject e : root)
      if (Adapt.unlock(e) && !kind(e).startsWith("SCROLL"))
        zones.add(new Zone(new RectF(0, 0, 720, 4000), kind(e)));
  }

  void add(List<JSONObject> events, float x, float y, float w, float h) {
    for (JSONObject e : events)
      if (Adapt.unlock(e) && !kind(e).startsWith("SCROLL")) {
        RectF hit = new RectF(x, y, x + w, y + h);
        hit.inset(-Math.max(0, (62 - w) / 2), -Math.max(0, (62 - h) / 2));
        zones.add(new Zone(hit, kind(e)));
      }
  }

  boolean responds(String type, float x, float y) {
    for (Zone zone : zones) if (zone.type.equals(type) && zone.bounds.contains(x, y)) return true;
    return false;
  }

  void transform(Canvas c, Renderer.Layer layer) {
    if (progress <= 0) return;
    float alpha = 1, scale = 1, sx = 0, sy = 0, angle = 0;
    List<JSONObject> rules = layer.animations;
    if (rules.isEmpty()) {
      if (layer.image == null && layer.h < 500) {
        alpha = 1 - progress * .9f;
        if (horizontal()) sx = progress * sign() * 120;
        else sy = progress * sign() * 135;
      }
    } else
      for (JSONObject a : rules) {
        String axis = a.optString("type", "SCROLL");
        if (!axis.startsWith("SCROLL")) continue;
        if (adapt && axis.equals("SCROLL_Y") == horizontal()) continue;
        float factor = (float) Math.max(0, Math.min(5, a.optDouble("speed", 100) / 100));
        float p = Math.min(1, progress * factor);
        float move = (horizontal() ? 275 : 320) * factor * progress * sign();
        switch (a.optString("action", "SCROLL")) {
          case "SCROLL_INVERTED":
            move = -move;
          case "SCROLL":
            if (horizontal()) sx += move;
            else sy += move;
            break;
          case "FADE":
            alpha *= 1 - p;
            break;
          case "SCALE_INVERTED":
            scale *= 1 - p * .75f;
            break;
          case "SCALE":
            scale *= 1 + p * .5f;
            break;
          case "ROTATE":
            angle += p * 90 * sign();
            break;
        }
      }
    c.translate(sx, sy);
    c.rotate(angle, layer.w / 2, layer.h / 2);
    c.scale(scale, scale, layer.w / 2, layer.h / 2);
    if (alpha < 1) c.saveLayerAlpha(-4, -4, layer.w + 4, layer.h + 4, Math.round(alpha * 255));
  }
}
