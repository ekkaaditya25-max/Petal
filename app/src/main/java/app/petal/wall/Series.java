package app.petal.wall;

import android.graphics.*;
import java.util.*;

/** Bounded clock and calendar labels. The labels are painted from the current local frame. */
final class Series {
  final String[] labels;
  final boolean dial;
  final int current, foreground, muted;
  final float regular, grow, length, cross, turn;

  Series(Renderer.Layer l, Kode k) {
    String source = l.get("series_series", "MINS");
    int count, active;
    Calendar now = k.now;
    boolean days = false;
    switch (source) {
      case "DAY_OF_MONTH_SHORT":
      case "DAY_OF_MONTH":
        count = now.getActualMaximum(Calendar.DAY_OF_MONTH);
        active = now.get(Calendar.DAY_OF_MONTH) - 1;
        days = true;
        break;
      case "DAY_OF_WEEK":
        count = 7;
        active = (now.get(Calendar.DAY_OF_WEEK) + 5) % 7;
        break;
      case "HOURS":
        count = 24;
        active = now.get(Calendar.HOUR_OF_DAY);
        break;
      case "MINS":
        count = 60;
        active = now.get(Calendar.MINUTE);
        break;
      case "CUSTOM":
        count = (int) Renderer.clamp(l.value("series_count", 12), 1, 120);
        active = (int) l.value("series_current", 0);
        break;
      default:
        throw new IllegalArgumentException();
    }
    current = active;
    regular = Renderer.clamp(l.value("style_tsize", 18), 3, 220);
    grow = Renderer.clamp(l.value("style_grow", 0), 0, 120);
    turn = l.value("style_rotate", 0);
    dial = l.get("style_style", "").equals("CIRCLE");
    foreground = Renderer.color(l.get("color_fgcolor", "#FFFFFFFF"), Color.WHITE);
    muted = Renderer.color(l.get("color_bgcolor", "#70FFFFFF"), 0x70ffffff);
    labels = new String[count];
    l.p.setTypeface(k.scene.font(l.get("style_tfamily", "")));
    l.p.setTextAlign(Paint.Align.CENTER);
    String formula = l.o.optString("series_formula", "index");
    if (formula.length() > 512) throw new IllegalArgumentException();
    Calendar date = (Calendar) now.clone();
    date.set(Calendar.DAY_OF_MONTH, 1);
    float widest = 0, max = regular + grow;
    for (int i = 0; i < count; i++) {
      if (source.equals("CUSTOM")) {
        labels[i] = k.expand(formula.replaceAll("(?i)\\bindex\\b", Integer.toString(i)));
      } else if (days) {
        date.set(Calendar.DAY_OF_MONTH, i + 1);
        labels[i] = String.format(Locale.ENGLISH, "%02d %ta", i + 1, date);
      } else if (source.equals("DAY_OF_WEEK")) {
        labels[i] =
            new String[] {
                  "Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday"
                }
                [i];
      } else labels[i] = String.format(Locale.ROOT, "%02d", i);
      if (labels[i].length() > 128) throw new IllegalArgumentException();
      l.p.setTextSize(regular + (current == i ? grow : 0));
      widest = Math.max(widest, l.p.measureText(labels[i]));
    }
    boolean vertical = Math.abs(Math.sin(Math.toRadians(turn))) > .6;
    cross = vertical ? widest : max * 1.25f;
    length =
        Renderer.clamp(
            l.value(
                "style_size",
                dial ? 340 : count * ((vertical ? regular : widest) + l.value("style_spacing", 3))),
            1,
            20000);
  }

  void paint(Canvas c, Paint p) {
    for (int i = 0; i < labels.length; i++) {
      p.setColor(current == i ? foreground : muted);
      p.setTextSize(regular + (current == i ? grow : 0));
      c.save();
      if (dial) {
        c.translate(length / 2, length / 2);
        c.rotate(i * 360f / labels.length);
        c.translate(0, -length / 2 + (regular + grow) / 2);
      } else c.translate(length * (i + .5f) / labels.length, cross / 2);
      c.rotate(turn);
      c.drawText(labels[i], 0, -(p.ascent() + p.descent()) / 2, p);
      c.restore();
    }
  }
}
