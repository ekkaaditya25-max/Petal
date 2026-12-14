package app.petal.wall;

import android.graphics.*;
import android.graphics.drawable.Drawable;

final class Glyph extends Drawable {
  final Paint p = Renderer.brush();
  final int size, ink;
  final String symbol;

  Glyph(String symbol, int ink, int size) {
    this.symbol = symbol;
    this.ink = ink;
    this.size = size;
    setBounds(0, 0, size, size);
  }

  @Override
  public void draw(Canvas c) {
    c.save();
    c.translate(getBounds().exactCenterX(), getBounds().exactCenterY());
    paint(c, p, symbol, ink, getBounds().width());
    c.restore();
  }

  static void paint(Canvas c, Paint p, String what, int ink, int size) {
    c.save();
    c.scale(size / 24f, size / 24f);
    p.setColor(ink);
    p.setStrokeWidth(1.9f);
    p.setStyle(Paint.Style.STROKE);
    p.setStrokeCap(Paint.Cap.ROUND);
    p.setStrokeJoin(Paint.Join.ROUND);
    Path path = new Path();
    switch (what) {
      case Shortcuts.CAMERA:
        path.moveTo(-10, -5);
        path.lineTo(-5, -5);
        path.lineTo(-3, -8);
        path.lineTo(3, -8);
        path.lineTo(5, -5);
        path.lineTo(9, -5);
        path.quadTo(10, -5, 10, -4);
        path.lineTo(10, 7);
        path.quadTo(10, 8, 9, 8);
        path.lineTo(-9, 8);
        path.quadTo(-10, 8, -10, 7);
        path.close();
        c.drawPath(path, p);
        c.drawCircle(0, 1.4f, 3.5f, p);
        break;
      case Shortcuts.HOME:
        path.moveTo(-9, -1);
        path.lineTo(0, -9);
        path.lineTo(9, -1);
        path.lineTo(9, 9);
        path.lineTo(3, 9);
        path.lineTo(3, 2);
        path.lineTo(-3, 2);
        path.lineTo(-3, 9);
        path.lineTo(-9, 9);
        path.close();
        c.drawPath(path, p);
        break;
      case Shortcuts.TORCH:
        path.moveTo(-6, -9);
        path.lineTo(6, -9);
        path.lineTo(6, -4);
        path.lineTo(3, 0);
        path.lineTo(3, 9);
        path.lineTo(-3, 9);
        path.lineTo(-3, 0);
        path.lineTo(-6, -4);
        path.close();
        c.drawPath(path, p);
        c.drawLine(-6, -5, 6, -5, p);
        c.drawPoint(0, 3, p);
        break;
      case "folder":
        path.moveTo(-10, -6);
        path.quadTo(-10, -8, -8, -8);
        path.lineTo(-3, -8);
        path.lineTo(0, -5);
        path.lineTo(8, -5);
        path.quadTo(10, -5, 10, -3);
        path.lineTo(10, 6);
        path.quadTo(10, 8, 8, 8);
        path.lineTo(-8, 8);
        path.quadTo(-10, 8, -10, 6);
        path.close();
        c.drawPath(path, p);
        c.drawLine(-10, -1, 10, -1, p);
        break;
      case "lock":
        c.drawRoundRect(-7.5f, -1.5f, 7.5f, 10, 2.6f, 2.6f, p);
        c.drawArc(-5, -10, 5, 0, 180, 180, false, p);
        c.drawLine(-5, -5, -5, -2, p);
        c.drawLine(5, -5, 5, -2, p);
        c.drawLine(0, 3, 0, 5, p);
        break;
      case "live":
        c.drawCircle(0, 0, 2, p);
        for (int i = 0; i < 2; i++) {
          c.drawArc(-6, -6, 6, 6, -47, 94, false, p);
          c.drawArc(-10, -10, 10, 10, -52, 104, false, p);
          c.rotate(180);
        }
        break;
      case "info":
        c.drawCircle(0, 0, 10, p);
        c.drawLine(0, -.6f, 0, 5, p);
        p.setStyle(Paint.Style.FILL);
        c.drawCircle(0, -4.7f, 1.3f, p);
        break;
      case "arrow":
        c.drawLine(-9, 0, 9, 0, p);
        c.drawLine(2, -7, 9, 0, p);
        c.drawLine(2, 7, 9, 0, p);
        break;
      case "expand":
        for (int j = 0; j < 2; j++) {
          c.drawLine(9, -9, 0, 0, p);
          c.drawLine(9, -9, 0, -9, p);
          c.drawLine(9, -9, 9, 0, p);
          c.rotate(180);
        }
        break;
      case "check":
        path.moveTo(-8, 0);
        path.lineTo(-2, 6);
        path.lineTo(9, -6);
        c.drawPath(path, p);
        break;
      case "flower":
        p.setStyle(Paint.Style.FILL);
        path.moveTo(-.3f, -.3f);
        path.cubicTo(-14, -.3f, -14, -10, -8, -10);
        path.cubicTo(-2, -10, -.3f, -5, -.3f, -.3f);
        for (int col : new int[] {0xffa16da7, 0xfff09880, 0xff623871, 0xffd57793}) {
          p.setColor(col);
          c.drawPath(path, p);
          c.rotate(90);
        }
        break;
    }
    p.setStyle(Paint.Style.FILL);
    c.restore();
  }

  @Override
  public int getIntrinsicHeight() {
    return size;
  }

  @Override
  public int getIntrinsicWidth() {
    return size;
  }

  @Override
  public void setAlpha(int a) {
    p.setAlpha(a);
  }

  @Override
  public void setColorFilter(ColorFilter f) {
    p.setColorFilter(f);
  }

  @Override
  public int getOpacity() {
    return PixelFormat.TRANSLUCENT;
  }
}
