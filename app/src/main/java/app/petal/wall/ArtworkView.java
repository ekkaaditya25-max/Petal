package app.petal.wall;

import android.content.Context;
import android.graphics.*;
import android.view.*;
import java.text.SimpleDateFormat;
import java.util.*;

/** A phone-shaped sample. The sample OS clock is drawn in this View only. */
final class ArtworkView extends View {
  Bitmap image;
  boolean full, systemClock, shade;
  final float density = getResources().getDisplayMetrics().density;
  final Paint p = Renderer.brush();
  final RectF box = new RectF();
  int clockColor = 0xff242027;

  ArtworkView(Context c, boolean full) {
    super(c);
    this.full = full;
    setContentDescription(full ? "Close full preview" : "Open full preview");
    setFocusable(true);
  }

  void show(Bitmap b, boolean example, boolean shade) {
    this.shade = shade;
    image = b;
    systemClock = example;
    if (b != null) {
      long bright = 0;
      for (int u = 1; u < 10; u++)
        for (int v = 1; v < 6; v++) {
          int color = b.getPixel(b.getWidth() * u / 10, b.getHeight() * v / 22);
          bright += (Color.red(color) * 3 + Color.green(color) * 6 + Color.blue(color)) / 10;
        }
      clockColor = bright > 45 * 148 ? 0xff25212a : 0xfffcf8fa;
    }
    invalidate();
  }

  void sparkle(Canvas canvas, float x, float y, float s) {
    Path path = new Path();
    path.moveTo(0, -s);
    path.quadTo(0, 0, s, 0);
    path.quadTo(0, 0, 0, s);
    path.quadTo(0, 0, -s, 0);
    path.quadTo(0, 0, 0, -s);
    canvas.save();
    canvas.translate(x, y);
    canvas.drawPath(path, p);
    canvas.restore();
  }

  void backdrop(Canvas canvas, float w, float h) {
    Path clip = new Path();
    clip.addRoundRect(0, 0, w, h, 28 * density, 28 * density, Path.Direction.CW);
    canvas.save();
    canvas.clipPath(clip);
    p.setStyle(Paint.Style.FILL);
    p.setShader(
        new LinearGradient(
            0,
            0,
            w,
            h,
            new int[] {0xffeedff4, 0xfff9e4e1, 0xffe7dcf1},
            null,
            Shader.TileMode.CLAMP));
    canvas.drawRect(0, 0, w, h, p);
    p.setShader(null);
    p.setColor(0x31ffffff);
    for (int i = 0; i < 2; i++) {
      canvas.save();
      canvas.translate(i == 0 ? -w * .1f : w * 1.13f, i == 0 ? h * .77f : h * .24f);
      canvas.rotate(i == 0 ? -32 : 16);
      for (int j = 0; j < 6; j++) {
        canvas.drawOval(0, -w * .112f, w * .445f, w * .112f, p);
        canvas.rotate(60);
      }
      canvas.restore();
    }
    p.setColor(0xdfffffff);
    sparkle(canvas, w * .128f, h * .208f, 10 * density);
    sparkle(canvas, w * .168f, h * .166f, 4 * density);
    sparkle(canvas, w * .864f, h * .681f, 8 * density);
    canvas.restore();
    float r = 18 * density;
    canvas.save();
    canvas.translate(w - r - 14 * density, h - r - 14 * density);
    p.setColor(0xeaffffff);
    canvas.drawCircle(0, 0, r, p);
    canvas.scale(density, density);
    Glyph.paint(canvas, p, "expand", 0xff44264e, 17);
    canvas.restore();
  }

  @Override
  protected void onDraw(Canvas c) {
    super.onDraw(c);
    float w = getWidth(), h = getHeight();
    if (!full) backdrop(c, w, h);
    else c.drawColor(0xff141116);
    if (image == null) return;
    float gap = full ? 0 : density * 22, aspect = (float) image.getWidth() / image.getHeight();
    float fh = Math.max(1, Math.min(h - 2 * gap, (w - 2 * gap) / aspect)), fw = fh * aspect;
    float x = (w - fw) / 2,
        y = (h - fh) / 2,
        edge = full ? 0 : Math.max(1.5f * density, fw * .016f),
        radius = full ? 0 : fw * .132f;
    box.set(x, y, x + fw, y + fh);
    if (!full) {
      p.setStyle(Paint.Style.FILL);
      p.setColor(0xff252127);
      p.setShadowLayer(density * 10, 0, 7 * density, 0x41291436);
      c.drawRoundRect(
          x - edge, y - edge, x + fw + edge, y + fh + edge, radius + edge, radius + edge, p);
      p.clearShadowLayer();
    }
    c.save();
    Path cut = new Path();
    cut.addRoundRect(box, radius, radius, Path.Direction.CW);
    c.clipPath(cut);
    p.setAlpha(255);
    c.drawBitmap(image, null, box, p);
    if (shade && !systemClock) {
      c.save();
      c.translate(x, y);
      LockLayout.topBand(c, Math.round(fw), Math.round(fh));
      c.restore();
    }
    if (systemClock) {
      c.translate(x, y);
      c.scale(fw / 720f, fw / 720f);
      if (shade) LockLayout.shade(c, 720, Math.round(fh / fw * 720));
      float center = Math.min(265, fh / fw * 720 * .163f);
      p.setTextAlign(Paint.Align.CENTER);
      p.setColor(shade ? 0xfffffbff : clockColor);
      p.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
      p.setTextSize(36);
      Date now = new Date();
      c.drawText(
          new SimpleDateFormat("EEE, d MMM", Locale.getDefault()).format(now), 360, center - 89, p);
      boolean tf = android.text.format.DateFormat.is24HourFormat(getContext());
      p.setTypeface(Typeface.create("serif", Typeface.NORMAL));
      p.setTextSize(174);
      c.drawText(
          new SimpleDateFormat(tf ? "HH:mm" : "h:mm", Locale.getDefault()).format(now),
          360,
          center + 73,
          p);
      p.setTextAlign(Paint.Align.LEFT);
    }
    c.restore();
  }
}
