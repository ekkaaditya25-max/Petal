package app.petal.wall;

import android.graphics.*;
import java.util.List;

/** Map an entire widget to one box, so offsets, font proportions and circular dials stay intact. */
final class WidgetFit {
  static final int[] WIDTH = {52, 68, 84, 94};
  static final int[] COLOR = {0xff1e1725, 0xff111214, 0xfff6eee9, 0xff173349};
  static final String[] COLORS = {"Plum", "Ink", "Paper", "Midnight blue"};
  final int size, placement, backdrop;
  final String key;

  WidgetFit(Scene s) {
    key = "fit_" + s.id;
    int pref = Scene.state(s.context).getInt(key, 2 + 4);
    size = pref & 3;
    placement = Math.min(2, (pref >> 2) & 3);
    backdrop = (pref >> 4) & 3;
  }

  void save(Scene s, int newSize, int newPosition, int newColor) {
    if (newSize < 0
        || newSize >= WIDTH.length
        || newPosition < 0
        || newPosition > 2
        || newColor < 0
        || newColor >= COLOR.length) return;
    Scene.state(s.context)
        .edit()
        .putInt(key, newSize + (newPosition << 2) + (newColor << 4))
        .apply();
  }

  void placeFace(Canvas c, int h) {
    float sizePx = Math.min(720f * WIDTH[size] / 100f, h * .72f);
    c.translate(360, h * .5f + (placement - 1) * Math.max(0, (h - sizePx) * .38f));
    c.scale(sizePx / 720, sizePx / 720);
    c.translate(-360, -360);
  }

  void place(Canvas c, List<Renderer.Layer> layers, int h) {
    RectF extent = new RectF();
    for (Renderer.Layer layer : layers) {
      float x = layer.x(), y = layer.y(h);
      if (layer.analog) {
        float cx = x + layer.width() / 2 + (layer.right - layer.left) / 2;
        float cy = y + layer.height() / 2 + (layer.bottom - layer.top) / 2;
        float radius = (float) Math.hypot(layer.wide() / 2, layer.tall() / 2);
        extent.union(cx - radius, cy - radius, cx + radius, cy + radius);
      } else extent.union(x, y, x + layer.width(), y + layer.height());
    }
    if (extent.isEmpty()) return;
    float z = Math.min(720f * WIDTH[size] / 100f / extent.width(), h * .57f / extent.height());
    float margin = (h - z * extent.height()) * .5f;
    float shift = (placement - 1) * Math.max(0f, margin - .14f * h) * .8f;
    c.translate(360, h * .5f + shift);
    c.scale(z, z);
    c.translate(-extent.centerX(), -extent.centerY());
  }
}
