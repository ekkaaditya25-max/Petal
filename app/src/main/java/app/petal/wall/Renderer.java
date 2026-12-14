package app.petal.wall;

import android.content.*;
import android.graphics.*;
import android.os.*;
import java.util.*;
import org.json.*;

/**
 * Layout in Kustom's portrait 720-unit coordinate space. The same code draws the preview and
 * wallpaper.
 */
final class Renderer {
  static final int W = 720;
  final Scene scene;
  final Kode k;
  final boolean live, phoneClock;
  final int height;
  final ArrayList<Layer> roots = new ArrayList<>();
  int background, drawn, face;
  Bitmap paper;
  boolean hasClock, hasTime;
  Motion motion;
  final WidgetFit fit;

  static Renderer frame(Context c, Scene scene, int w, int h, boolean live) {
    return frame(c, scene, w, h, live, false);
  }

  static Renderer frame(Context c, Scene scene, int w, int h, boolean live, boolean phoneClock) {
    return create(c, scene, w, h, live, phoneClock, null);
  }

  static Renderer create(
      Context c, Scene scene, int w, int h, boolean live, boolean phoneClock, Motion motion) {
    return create(c, scene, w, h, live, phoneClock, motion, false);
  }

  static Renderer first(Context c, Scene scene, int w, int h, Motion motion) {
    return create(c, scene, w, h, true, false, motion, true);
  }

  private static Renderer create(
      Context c,
      Scene scene,
      int w,
      int h,
      boolean live,
      boolean phoneClock,
      Motion motion,
      boolean noDates) {
    int battery = 0;
    boolean charging = false;
    try {
      BatteryManager bm = c.getSystemService(BatteryManager.class);
      if (bm != null) {
        battery =
            Math.max(0, Math.min(100, bm.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY)));
        charging = bm.isCharging();
      }
    } catch (Exception ignored) {
    }
    return new Renderer(
        scene,
        Math.max(240, Math.min(3200, Math.round(720f * h / Math.max(1, w)))),
        live,
        battery,
        charging,
        android.text.format.DateFormat.is24HourFormat(c),
        Calendar.getInstance(),
        phoneClock,
        motion,
        noDates);
  }

  Renderer(
      Scene scene, int h, boolean live, int battery, boolean charging, boolean h24, Calendar now) {
    this(scene, h, live, battery, charging, h24, now, false);
  }

  Renderer(
      Scene scene,
      int h,
      boolean live,
      int battery,
      boolean charging,
      boolean h24,
      Calendar now,
      boolean phoneClock) {
    this(scene, h, live, battery, charging, h24, now, phoneClock, null);
  }

  Renderer(
      Scene scene,
      int h,
      boolean live,
      int battery,
      boolean charging,
      boolean h24,
      Calendar now,
      boolean phoneClock,
      Motion motion) {
    this(scene, h, live, battery, charging, h24, now, phoneClock, motion, false);
  }

  Renderer(
      Scene scene,
      int h,
      boolean live,
      int battery,
      boolean charging,
      boolean h24,
      Calendar now,
      boolean phoneClock,
      Motion motion,
      boolean noDates) {
    this.motion = motion;
    this.phoneClock = phoneClock;
    this.scene = scene;
    fit = scene.kind.compact() ? new WidgetFit(scene) : null;
    noDates = noDates && scene.kind == PresetKind.KLCK;
    height = h;
    this.live = live;
    k = new Kode(scene, scene.kind == PresetKind.KWCH ? W : h, battery, charging, h24, now);
    k.interactive = motion != null;
    k.noDates = noDates;
    k.systemClock = phoneClock || !live;
    JSONObject o = scene.root;
    background = color(k.get(o, "background_color", "#FF000000"), Color.BLACK);
    face = background;
    if (fit != null) background = WidgetFit.COLOR[fit.backdrop];
    String bg = k.get(o, "background_bitmap", "");
    if (bg.isEmpty()) bg = k.get(o, "background_image", "");
    if (!bg.isEmpty() && !k.get(o, "background_type", "BITMAP").equals("SOLID"))
      paper = scene.image(bg);
    if (paper != null) drawn++;
    List<JSONObject> rootsList = Scene.children(o);
    k.count = rootsList.size();
    int at = 0;
    for (JSONObject item : rootsList) {
      k.index = at++;
      String title = item.optString("internal_title");
      if (k.rose && noDates && LockLayout.roseDate(title)) continue;
      if (k.rose
          && phoneClock
          && (title.startsWith("Calendar •") || title.startsWith("Rose Noire"))) continue;
      if (k.rose && !live && !(title.equals("Sunlit roses") || title.startsWith("Paper •")))
        continue;
      if (k.rose
          && (title.equals("Cell outline")
              || title.equals("Cell charge")
              || title.startsWith("Cell •")
              || title.equals("Wi-Fi")
              || title.startsWith("Status •"))) continue;
      Layer child = new Layer(item);
      if (child.visible) roots.add(child);
    }
    // Count only reachable leaves. A hidden analogue group can otherwise leave
    // an empty still wallpaper enabled after its hands have been filtered.
    if (scene.kind != PresetKind.KLCK) drawn = (paper != null ? 1 : 0) + countDrawn(roots);
  }

  private static int countDrawn(List<Layer> layers) {
    int total = 0;
    for (Layer l : layers) {
      if (!l.visible || l.alpha <= 0 || l.scale <= 0) continue;
      if (l.children != null) total += countDrawn(l.children);
      else if (l.p.getAlpha() > 0 || l.image != null) total++;
    }
    return total;
  }

  static int color(String txt, int fallback) {
    try {
      if (txt.startsWith("#")) {
        if (txt.length() == 4 || txt.length() == 5) {
          String s = "#";
          for (int i = 1; i < txt.length(); i++) {
            s += txt.charAt(i);
            s += txt.charAt(i);
          }
          txt = s;
        }
        return Color.parseColor(txt);
      }
      if (txt.matches("-?[0-9]+")) return (int) Long.parseLong(txt);
      return Color.parseColor(txt);
    } catch (Exception e) {
      return fallback;
    }
  }

  static float clamp(float x, float a, float b) {
    return Math.max(a, Math.min(b, x));
  }

  static Paint brush() {
    return new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG | Paint.SUBPIXEL_TEXT_FLAG);
  }

  static float anchor(String a, boolean horiz, float space, float start, float end) {
    if (a.contains(horiz ? "LEFT" : "TOP")) return start;
    if (a.contains(horiz ? "RIGHT" : "BOTTOM")) return space - end;
    return (space + start - end) * .5f;
  }

  static void cover(Canvas c, Bitmap b, float w, float h, Paint p) {
    float z = Math.max(w / b.getWidth(), h / b.getHeight()),
        x = (w - b.getWidth() * z) / 2f,
        y = (h - b.getHeight() * z) / 2f;
    c.drawBitmap(b, null, new RectF(x, y, w - x, h - y), p);
  }

  void paint(Canvas c, int w, int h) {
    c.save();
    c.drawColor(Color.BLACK);
    c.scale(w / 720f, h / (float) height);
    c.drawColor(background);
    int designHeight = height;
    if (scene.kind == PresetKind.KWCH) {
      designHeight = W;
      fit.placeFace(c, height);
      Path circle = new Path();
      circle.addCircle(360, 360, 360, Path.Direction.CW);
      c.clipPath(circle);
      c.drawColor(face);
    } else if (fit != null) fit.place(c, roots, height);
    if (paper != null) cover(c, paper, W, designHeight, brush());
    if (motion != null) motion.begin();
    for (Layer l : roots) {
      float x = l.x(), y = l.y(designHeight);
      if (motion != null
          && motion.dock > 0
          && l.anchor.contains("BOTTOM")
          && l.height() < 280
          && (l.o.optString("internal_title").toLowerCase(Locale.ROOT).contains("unlock")
              || !l.events.isEmpty())) y = Math.min(y, height - motion.dock - l.height());
      l.draw(c, x, y, 0, 0, 1, true);
    }
    c.restore();
  }

  Bitmap bitmap(int w, int h) {
    Bitmap result = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
    paint(new Canvas(result), w, h);
    return result;
  }

  static Bitmap lock(Context c, Scene s, int w, int h) {
    Renderer r = frame(c, s, w, h, false);
    if (r.drawn == 0)
      throw new IllegalArgumentException("No static artwork. Choose Live theme or another file.");
    return r.bitmap(w, h);
  }

  static int applyLock(Context c, Bitmap bmp) throws Exception {
    android.app.WallpaperManager wm = android.app.WallpaperManager.getInstance(c);
    if (!wm.isWallpaperSupported() || !wm.isSetWallpaperAllowed())
      throw new java.io.IOException("Wallpaper changes are unavailable on this device.");
    return wm.setBitmap(bmp, null, false, android.app.WallpaperManager.FLAG_LOCK);
  }

  final class Layer {
    final JSONObject o;
    final List<JSONObject> animations, events;
    final Paint p = brush();
    String type, anchor, shape, text = "", stack = "", prefix = "";
    boolean visible = true, analog;
    int progressBackground;
    float ringWidth;

    float x() {
      return anchor(anchor, true, W - width(), 0, 0) + (anchor.contains("RIGHT") ? -dx : dx);
    }

    float y(int h) {
      return anchor(anchor, false, h - height(), 0, 0) + (anchor.contains("BOTTOM") ? -dy : dy);
    }

    float w,
        h,
        left,
        right,
        top,
        bottom,
        dx,
        dy,
        angle,
        rad,
        margin,
        scale = 1,
        alpha = 1,
        progress = 0;
    Bitmap image;
    Series series;
    String suffix = "";
    float suffixScale = 1f;
    ArrayList<Layer> children;

    float value(String key, float def) {
      return k.val(o, key, def);
    }

    String get(String key, String def) {
      return k.get(o, key, def);
    }

    float width() {
      return w * scale;
    }

    float height() {
      return h * scale;
    }

    float wide() {
      return width() + left + right;
    }

    float tall() {
      return height() + top + bottom;
    }

    void hide() {
      visible = false;
    }

    Layer(JSONObject o) {
      this.o = o;
      animations = motion == null ? Collections.emptyList() : Adapt.list(o, "internal_animations");
      events = motion == null ? Collections.emptyList() : Adapt.list(o, "internal_events");
      type = o.optString("internal_type", "");
      String title = o.optString("internal_title").toLowerCase(Locale.ROOT);
      anchor = get("position_anchor", "CENTER");
      if (o.optBoolean("internal_locked")) {
        scene.notes.add("Protected components");
        hide();
        return;
      }
      if (scene.kind == PresetKind.KLCK && LockLayout.control(title)) {
        hide();
        return;
      }
      if (motion == null
          && (title.contains("unlock")
              || title.contains("swipe")
              || title.startsWith("lock icon"))) {
        hide();
        return;
      }
      JSONArray events = o.optJSONArray("internal_events");
      if (motion == null && events != null)
        for (int i = 0; i < events.length(); i++) {
          JSONObject e = events.optJSONObject(i);
          if (e != null && "UNLOCK".equals(e.optString("kustom_action"))) {
            hide();
            return;
          }
        }
      String vis = get("config_visible", get("config_visibility", "ALWAYS"));
      if (vis.equals("NEVER") || vis.equals("REMOVE") || vis.equals("0")) {
        hide();
        return;
      }
      dx = value("position_offset_x", 0);
      dy = value("position_offset_y", 0);
      left = value("position_padding_left", 0);
      right = value("position_padding_right", 0);
      top = value("position_padding_top", 0);
      bottom = value("position_padding_bottom", 0);
      p.setColor(color(get("paint_color", "#FFFFFFFF"), Color.WHITE));
      if (get("paint_style", "FILL").equals("STROKE")) {
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(clamp(value("paint_stroke", 1), .1f, 250));
      }
      if (!live && o.has("internal_formulas")) {
        String raw = o.optString("internal_formulas", "").toLowerCase(Locale.ROOT);
        if (raw.matches("(?s).*(bi|mi|df|wi|wf|ni|aq|nc|tf)\\(.*")) {
          hide();
          return;
        }
      }
      if (o.has("fx_gradient") || o.has("fx_shadow") || o.has("fx_mask"))
        scene.notes.add("Layer effects");
      switch (type) {
        case "OverlapLayerModule":
        case "StackLayerModule":
        case "KomponentModule":
          {
            if (type.equals("KomponentModule") && o != scene.root)
              scene.notes.add("Component styling");
            children = new ArrayList<>();
            margin = value("config_margin", 0);
            if (type.equals("StackLayerModule")) stack = get("config_stacking", "VERTICAL_CENTER");
            scale = clamp(value("config_scale_value", 100) / 100f, 0, 6);
            alpha = clamp(value("config_alpha", 100) / 100f, 0, 1);
            JSONObject scope = o.optJSONObject("globals_list");
            if (scope != null) k.scopes.push(scope);
            int parentIndex = k.index, parentCount = k.count, idx = 0;
            List<JSONObject> kids = Scene.children(o);
            k.count = kids.size();
            for (JSONObject sub : kids) {
              k.index = idx++;
              Layer l = new Layer(sub);
              if (!l.visible) continue;
              if (stack.startsWith("HORIZONTAL")) {
                w += l.wide() + (children.isEmpty() ? 0 : margin);
                h = Math.max(h, l.tall());
              } else if (stack.startsWith("VERTICAL")) {
                h += l.tall() + (children.isEmpty() ? 0 : margin);
                w = Math.max(w, l.wide());
              } else {
                w = Math.max(w, l.wide());
                h = Math.max(h, l.tall());
              }
              children.add(l);
            }
            k.index = parentIndex;
            k.count = parentCount;
            if (scope != null) k.scopes.pop();
            if (children.isEmpty() || w > 30000 || h > 30000) {
              hide();
              return;
            }
            prefix = "config";
            break;
          }
        case "BitmapModule":
          {
            prefix = "bitmap";
            String src = get("bitmap_bitmap", "");
            image = scene.image(src);
            if (image == null) {
              scene.notes.add("Image source");
              hide();
              return;
            }
            w = value("bitmap_width", W);
            h = w * (image.getHeight() / (float) image.getWidth());
            if (o.has("bitmap_height") && get("bitmap_mode", "").equals("STRETCH"))
              h = value("bitmap_height", h);
            p.setAlpha((int) (clamp(value("bitmap_alpha", 100), 0, 100) * 2.55f + .5f));
            break;
          }
        case "ShapeModule":
          {
            prefix = "shape";
            shape = get("shape_type", "SQUARE");
            w = value("shape_width", 100);
            h =
                shape.equals("CIRCLE") || shape.equals("SQUARE") || shape.equals("SLICE")
                    ? w
                    : value("shape_height", w);
            rad = value("shape_corners", 0);
            String uri = get("fx_bitmap", "");
            if (!uri.isEmpty()) image = scene.image(uri);
            if (!Arrays.asList(
                    "RECT",
                    "RECTANGLE",
                    "SQUARE",
                    "CIRCLE",
                    "OVAL",
                    "ELLIPSE",
                    "TRIANGLE",
                    "LINE",
                    "SLICE",
                    "ARC")
                .contains(shape)) {
              scene.notes.add("Custom shapes");
              hide();
              return;
            }
            break;
          }
        case "SeriesModule":
          if (!live || phoneClock || (k.noDates && get("series_series", "").startsWith("DAY"))) {
            hide();
            return;
          }
          prefix = "series";
          try {
            series = new Series(this, k);
            w = series.length;
            h = series.dial ? w : series.cross;
            hasClock = true;
            if (!get("series_series", "").startsWith("DAY")) hasTime = true;
            scene.notes.add("Series spacing");
          } catch (RuntimeException unsupported) {
            scene.notes.add("Series formula");
            hide();
            return;
          }
          break;
        case "CurvedTextModule":
          scene.notes.add("Curved text flattened");
        // Fall through to normal text so the value and typeface can still be edited.
        case "TextModule":
        case "MorphingTextModule":
          {
            prefix = "text";
            String raw = o.optString("text_expression", ""), lower = raw.toLowerCase(Locale.ROOT);
            if (motion == null && lower.contains("swipe") && lower.contains("unlock")) {
              hide();
              return;
            }
            if (!live && raw.contains("$")) {
              hide();
              return;
            }
            if (lower.matches("(?s).*(wi|wf|li|mi|ni|wg|sh)\\(.*")) {
              scene.notes.add("External or private data");
              hide();
              return;
            }
            // Track actual date reads, including df through gv, internal formula fields,
            // mixed-case month names and date-only formats. Preserve Rose's small calendar.
            int before = k.dateReads, calendarBefore = k.calendarReads, timeBefore = k.timeReads;
            text = get("text_expression", "");
            if (k.noDates && k.calendarReads != calendarBefore) {
              // Discard complete mixed date expressions instead of leaving stray punctuation.
              hide();
              return;
            }
            if (k.timeReads != timeBefore && !text.isEmpty()) hasTime = true;
            if (k.dateReads != before
                && (!k.rose
                    || title.equals("display clock")
                    || title.contains("lunar")
                    || title.contains("solar"))) {
              hasClock = true;
              if (phoneClock || !live) {
                hide();
                return;
              }
            }
            if (motion == null
                && text.toLowerCase(Locale.ROOT).contains("swipe")
                && text.toLowerCase(Locale.ROOT).contains("unlock")) {
              hide();
              return;
            }
            if (motion != null && !motion.adapt)
              text =
                  text.replaceAll(
                      "(?i)swipe (up|down|left|right)", "Swipe " + Adapt.label(motion.preferred));
            if (text.isEmpty() || text.length() > 2048) {
              hide();
              return;
            }
            if (text.contains("[s=") && text.endsWith("[/s]") && !text.contains("\n")) {
              int open = text.indexOf("[s="), close = text.indexOf("]", open);
              if (open > 0 && close > open + 3 && close < text.length() - 4) {
                suffixScale =
                    clamp((float) Kode.number(text.substring(open + 3, close), 1), .1f, 4);
                suffix = text.substring(close + 1, text.length() - 4);
                text = text.substring(0, open);
              }
            }
            boolean bold = text.startsWith("[b]") && text.endsWith("[/b]");
            if (bold) text = text.substring(3, text.length() - 4);
            if (text.contains("[")) {
              text = text.replaceAll("\\[/?[a-zA-Z]+(?:=[^\\]]*)?\\]", "");
              scene.notes.add("Rich text styles");
            }
            String filter = get("text_filter", "");
            if (filter.contains("UP")) text = text.toUpperCase(Locale.getDefault());
            if (filter.contains("LOW")) text = text.toLowerCase(Locale.getDefault());
            p.setTypeface(scene.font(get("text_family", "")));
            if (bold) p.setTypeface(Typeface.create(p.getTypeface(), Typeface.BOLD));
            p.setTextSize(clamp(value("text_size", 32), .5f, 600));
            if (o.has("text_letter_spacing"))
              p.setLetterSpacing(clamp(value("text_letter_spacing", 0) / 100f, -.3f, 2));
            if (type.equals("CurvedTextModule")) {
              p.setTextScaleX(clamp(1 + value("text_ratio", 0) / 100f, .25f, 3f));
              p.setLetterSpacing(clamp(value("text_spacing", 0) / p.getTextSize(), -.3f, 2));
            }
            for (String line : text.split("\n")) w = Math.max(w, p.measureText(line));
            w += p.measureText(suffix) * suffixScale;
            if (get("text_size_type", "").contains("FIXED_WIDTH") && w > 0) {
              float goal = clamp(value("text_width", w), 0, 1440);
              p.setTextSize(Math.min(720, p.getTextSize() * goal / w));
              w = goal;
            }
            h = p.getTextSize() + (text.split("\n").length - 1) * p.getFontSpacing();
            break;
          }
        case "FontIconModule":
          {
            prefix = "icon";
            shape = get("icon_icon", "");
            w = h = value("icon_size", 36);
            if (!shape.equals("favorite")
                && !shape.equals("star")
                && !shape.equals("lock_open")
                && !shape.equals("keyboard_arrow_up")) {
              scene.notes.add("Icon packs");
              hide();
              return;
            }
            break;
          }
        case "ProgressModule":
          {
            if (!live) {
              hide();
              return;
            }
            String src = get("progress_type", get("progress_progress", "BATTERY"));
            if (src.contains("BATTERY")) progress = k.battery / 100f;
            else if (src.contains("MINUTE")) progress = k.now.get(Calendar.MINUTE) / 60f;
            else if (src.contains("HOUR")) progress = k.now.get(Calendar.HOUR_OF_DAY) / 24f;
            else {
              scene.notes.add("Custom progress");
              hide();
              return;
            }
            w = value("style_size", value("progress_width", 200));
            h = value("style_height", value("progress_height", 12));
            shape = get("style_style", "RECT");
            p.setColor(color(get("color_fgcolor", ""), p.getColor()));
            progressBackground =
                color(get("color_bgcolor", ""), (p.getColor() & 0xffffff) | 0x33000000);
            if (shape.equals("CIRCLE")) {
              ringWidth = clamp(h, 1, w / 2);
              h = w;
            } else if (!shape.equals("RECT")) scene.notes.add("Progress styling");
            rad = h / 2;
            break;
          }
        default:
          scene.notes.add("Other layer types");
          hide();
          return;
      }
      angle = value(prefix + "_rotate_offset", 0);
      if (motion != null && !motion.adapt && "keyboard_arrow_up".equals(shape)) {
        switch (motion.preferred) {
          case "LEFT":
            angle -= 90;
            break;
          case "RIGHT":
            angle += 90;
            break;
          case "BOTTOM":
            angle += 180;
            break;
        }
      }
      String rotate = get(prefix + "_rotate_mode", "");
      if (rotate.startsWith("CLOCK_")) {
        if (!live || phoneClock) {
          hide();
          return;
        }
        int sec = k.now.get(Calendar.SECOND), min = k.now.get(Calendar.MINUTE);
        boolean smooth = rotate.endsWith("_SMOOTH");
        analog = true;
        hasClock = hasTime = true;
        if (rotate.startsWith("CLOCK_HOUR"))
          angle += 30f * (k.now.get(Calendar.HOUR) + (smooth ? min / 60f : 0));
        else if (rotate.startsWith("CLOCK_MINUTE")) angle += 6f * (min + (smooth ? sec / 60f : 0));
        else if (rotate.startsWith("CLOCK_SECOND")) angle += 6f * sec;
        else scene.notes.add("Rotation mode");
      }
      if (rotate.startsWith("DEG")) angle += Kode.number(rotate.substring(3), 0);
      if (!(w > 0 && h > 0) || w > 30000 || h > 30000) {
        hide();
        return;
      }
      if (children == null && p.getAlpha() > 0) drawn++;
    }

    void draw(
        Canvas c, float x, float y, float parentX, float parentY, float factor, boolean isRoot) {
      if (!visible || alpha == 0 || scale == 0) return;
      int checkpoint = c.save();
      c.translate(x, y);
      float ox = parentX + x * factor, oy = parentY + y * factor;
      if (motion != null) {
        motion.add(events, ox, oy, width() * factor, height() * factor);
        if (isRoot || !animations.isEmpty()) motion.transform(c, this);
      }
      c.scale(scale, scale);
      if (angle != 0)
        c.rotate(
            angle,
            w / 2 + (analog ? (right - left) / (2 * scale) : 0),
            h / 2 + (analog ? (bottom - top) / (2 * scale) : 0));
      if (children != null) {
        if (alpha < 1) c.saveLayerAlpha(null, Math.round(alpha * 255));
        float pos = 0;
        for (Layer l : children) {
          float px, py;
          if (stack.startsWith("HORIZONTAL")) {
            px = pos + l.left;
            py = anchor(stack, false, h - l.height(), l.top, l.bottom);
            pos += l.wide() + margin;
          } else if (stack.startsWith("VERTICAL")) {
            py = pos + l.top;
            px = anchor(stack, true, w - l.width(), l.left, l.right);
            pos += l.tall() + margin;
          } else {
            px = anchor(l.anchor, true, w - l.width(), l.left, l.right);
            py = anchor(l.anchor, false, h - l.height(), l.top, l.bottom);
            if (scene.kind != PresetKind.KLCK) {
              px += l.anchor.contains("RIGHT") ? -l.dx : l.dx;
              py += l.anchor.contains("BOTTOM") ? -l.dy : l.dy;
            }
          }
          l.draw(c, px, py, ox, oy, factor * scale, false);
        }
        if (alpha < 1) c.restore();
      } else if (series != null) {
        series.paint(c, p);
      } else if (type.equals("BitmapModule")) {
        c.drawBitmap(image, null, new RectF(0, 0, w, h), p);
      } else if (type.equals("ProgressModule")) {
        int col = p.getColor();
        p.setColor(progressBackground);
        if (shape.equals("CIRCLE")) {
          p.setStyle(Paint.Style.STROKE);
          p.setStrokeWidth(ringWidth);
          float inset = ringWidth / 2;
          c.drawCircle(w / 2, h / 2, (w - ringWidth) / 2, p);
          p.setColor(col);
          c.drawArc(inset, inset, w - inset, h - inset, -90, 360 * progress, false, p);
        } else {
          c.drawRoundRect(0, 0, w, h, rad, rad, p);
          p.setColor(col);
          c.drawRoundRect(0, 0, w * progress, h, rad, rad, p);
        }
      } else if (type.equals("FontIconModule")) {
        if (shape.equals("keyboard_arrow_up")) {
          Path arrow = new Path();
          arrow.moveTo(.25f * w, .615f * h);
          arrow.lineTo(.5f * w, .365f * h);
          arrow.lineTo(.75f * w, .615f * h);
          p.setStyle(Paint.Style.STROKE);
          p.setStrokeWidth(w * .09f);
          p.setStrokeCap(Paint.Cap.ROUND);
          p.setStrokeJoin(Paint.Join.ROUND);
          c.drawPath(arrow, p);
        } else if (shape.equals("lock_open")) {
          p.setStyle(Paint.Style.STROKE);
          p.setStrokeWidth(w * .08f);
          c.drawRoundRect(.17f * w, .42f * h, .83f * w, .94f * h, w * .1f, w * .1f, p);
          c.drawArc(.28f * w, .05f * h, .72f * w, .5f * h, 170, 190, false, p);
          c.drawLine(.28f * w, .27f * h, .28f * w, .42f * h, p);
        } else {
          p.setTextSize(h * .91f);
          p.setTextAlign(Paint.Align.CENTER);
          c.drawText(
              shape.equals("favorite") ? "♥" : shape.equals("star") ? "★" : "⌃",
              w / 2,
              h / 2 - (p.ascent() + p.descent()) / 2,
              p);
        }
      } else if (type.equals("ShapeModule")) {
        Path path = new Path();
        switch (shape) {
          case "CIRCLE":
          case "ELLIPSE":
          case "OVAL":
            path.addOval(0, 0, w, h, Path.Direction.CW);
            break;
          case "TRIANGLE":
            if (scene.kind == PresetKind.KLCK) {
              path.moveTo(w / 2, 0);
              path.lineTo(w, h);
              path.lineTo(0, h);
            } else {
              path.moveTo(0, 0);
              path.lineTo(w, h / 2);
              path.lineTo(0, h);
            }
            path.close();
            break;
          case "LINE":
            path.moveTo(0, 0);
            path.lineTo(w, h);
            p.setStyle(Paint.Style.STROKE);
            break;
          case "SLICE":
            path.moveTo(w / 2, h / 2);
            path.arcTo(0, 0, w, h, value("shape_start", -90), value("shape_angle", 90), false);
            path.close();
            break;
          case "ARC":
            path.addArc(0, 0, w, h, value("shape_start", 0), value("shape_sweep", 180));
            break;
          default:
            path.addRoundRect(0, 0, w, h, rad, rad, Path.Direction.CW);
        }
        if (image == null) c.drawPath(path, p);
        else {
          c.clipPath(path);
          cover(c, image, w, h, p);
        }
      } else {
        float base = p.getTextSize() / 2 - (p.ascent() + p.descent()) / 2;
        String align = get("text_align", "LEFT");
        for (String line : text.split("\n")) {
          float gap = w - p.measureText(line) - p.measureText(suffix) * suffixScale;
          float origin = align.equals("CENTER") ? gap / 2 : align.equals("RIGHT") ? gap : 0;
          c.drawText(line, origin, base, p);
          if (!suffix.isEmpty()) {
            float sz = p.getTextSize(), end = origin + p.measureText(line);
            p.setTextSize(sz * suffixScale);
            c.drawText(suffix, end, base, p);
            p.setTextSize(sz);
          }
          base += p.getFontSpacing();
        }
      }
      c.restoreToCount(checkpoint);
    }
  }
}
