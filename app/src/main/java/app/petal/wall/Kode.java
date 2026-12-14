package app.petal.wall;

import java.text.SimpleDateFormat;
import java.util.*;
import java.util.regex.*;
import org.json.*;

/**
 * A small bounded interpreter, rebuilt per frame. Only local, read-only functions are implemented.
 */
final class Kode {
  final Scene scene;
  final Calendar now;
  final int height, battery;
  final boolean charging, h24, rose;
  final Map<String, String> local = new HashMap<>();
  final Deque<JSONObject> scopes = new ArrayDeque<>();
  int budget = 50000, links = 0, index = 0, count = 0, loops = 0;
  boolean interactive = false, systemClock;
  int dateReads, calendarReads, timeReads;
  boolean noDates;
  static final Pattern DATE_PART = Pattern.compile("[EyYMdDLFcufwoe]");
  static final Pattern TIME_PART = Pattern.compile("[hHkKmsaAW]");
  static final Pattern token =
      Pattern.compile(
          "\"[^\"]*\"|[0-9]+[a-zA-Z][a-zA-Z0-9]*|[0-9]+(?:\\.[0-9]+)?|#(?:[0-9A-Fa-f]{8}|[0-9A-Fa-f]{6}|[0-9A-Fa-f]{3,4})\\b|#?[a-zA-Z_][a-zA-Z0-9_:]*|>=|<=|!=|[^\\s]");
  static final Pattern dateArg = Pattern.compile("(?i)\\bdf\\(([^,()\"]{1,80})(?=[,)])");
  static final Pattern shift = Pattern.compile("([ar])([0-9]{1,5})([ydMhmws])");
  static final Pattern literal = Pattern.compile("[+-]?([0-9]+(?:\\.[0-9]*)?|\\.[0-9]+)");

  Kode(Scene scene, int height, int battery, boolean charging, boolean h24, Calendar now) {
    this.scene = scene;
    this.height = height;
    this.battery = battery;
    this.charging = charging;
    this.h24 = h24;
    this.now = now;
    rose =
        scene.globals.has("al2020")
            && scene.globals.has("status")
            && scene.file("Garden.png") != null;
  }

  static double number(String s, double alt) {
    if (s == null || s.length() > 40 || !literal.matcher(s).matches()) return alt;
    try {
      double x = Double.parseDouble(s);
      return Double.isFinite(x) ? x : alt;
    } catch (Exception e) {
      return alt;
    }
  }

  static double n(String s) {
    return number(s, 0);
  }

  static String str(double d) {
    return !Double.isFinite(d) ? "" : d == (long) d ? Long.toString((long) d) : Double.toString(d);
  }

  static boolean yes(String s) {
    return !(s.isEmpty()
        || s.equalsIgnoreCase("false")
        || s.equalsIgnoreCase("no")
        || number(s, 1) == 0);
  }

  static String at(List<String> a, int i) {
    return i >= a.size() ? "" : a.get(i);
  }

  String global(String name, String alt) {
    if (rose && name.equals("status"))
      return "0"; // Android draws real network and status indicators
    JSONObject g = null;
    for (JSONObject scope : scopes) {
      g = scope.optJSONObject(name.toLowerCase(Locale.ROOT));
      if (g != null) break;
    }
    if (g == null) g = scene.globals.optJSONObject(name.toLowerCase(Locale.ROOT));
    if (g == null) g = scene.globals.optJSONObject(name);
    if (g == null) return alt;
    if (links > 9 || --budget < 0) throw new IllegalArgumentException();
    links++;
    try {
      String v = g.optString("global_formula", "");
      if (v.isEmpty()) v = g.optString("value", alt);
      if (rose && name.equals("phone") && "iPhone 12 mini".equalsIgnoreCase(v)) {
        String model = android.os.Build.MODEL;
        if (model != null && !model.isEmpty() && !"unknown".equalsIgnoreCase(model)) {
          if ("Nothing".equalsIgnoreCase(android.os.Build.MANUFACTURER)
              && "A001T".equalsIgnoreCase(model)) return "Nothing 3a Lite";
          if ("Nothing".equalsIgnoreCase(android.os.Build.MANUFACTURER)
              && !model.toLowerCase(Locale.ROOT).contains("nothing")) return "Nothing " + model;
          return model;
        }
      }
      return v.contains("$") ? expand(v) : v;
    } finally {
      links--;
    }
  }

  String get(JSONObject o, String key, String alt) {
    JSONObject formulas = o.optJSONObject("internal_formulas"),
        globals = o.optJSONObject("internal_globals");
    try {
      if (globals != null && globals.has(key)) return global(globals.optString(key), alt);
      String x =
          formulas != null && formulas.has(key) ? formulas.optString(key) : o.optString(key, alt);
      return x.indexOf('$') >= 0 ? expand(x) : x;
    } catch (RuntimeException e) {
      scene.notes.add("Unsupported formula");
      return alt;
    }
  }

  float val(JSONObject o, String key, float alt) {
    return (float) Math.max(-20000, Math.min(20000, number(get(o, key, ""), alt)));
  }

  String expand(String expr) {
    if (expr.length() > 16384) throw new IllegalArgumentException();
    StringBuilder result = new StringBuilder();
    int start = 0;
    while (start < expr.length()) {
      int a = expr.indexOf('$', start);
      if (a < 0) {
        result.append(expr.substring(start));
        break;
      }
      int b = expr.indexOf('$', a + 1);
      if (b < 0) {
        result.append(expr.substring(start));
        break;
      }
      result.append(expr, start, a);
      String e = expr.substring(a + 1, b);
      if (e.isEmpty()) result.append('$');
      else {
        Parser p = new Parser(e);
        String value = p.parse(0, 0);
        if (p.i != p.items.size()) throw new IllegalArgumentException();
        result.append(value);
      }
      start = b + 1;
      if (result.length() > 16384 || --budget < 0) throw new IllegalArgumentException();
    }
    return result.toString();
  }

  static int priority(String op) {
    if (op.equals("|")) return 1;
    if (op.equals("&")) return 2;
    if (Arrays.asList("=", "!=", ">", ">=", "<", "<=").contains(op)) return 3;
    if (op.equals("+") || op.equals("-")) return 4;
    if (op.equals("*") || op.equals("/") || op.equals("%")) return 5;
    if (op.equals("^")) return 6;
    return 0;
  }

  class Parser {
    final List<String> items = new ArrayList<>();
    int i;

    Parser(String e) {
      // In Kustom df(d MMM yyyy), spaces inside the pattern are significant.
      String[] chunks = e.split("\"", -1);
      for (int part = 0; part < chunks.length; part += 2) {
        chunks[part] = dateArg.matcher(chunks[part]).replaceAll("df(\"$1\"");
      }
      Matcher m = token.matcher(String.join("\"", chunks));
      while (m.find()) {
        if (--budget < 0 || items.size() > 1800) throw new IllegalArgumentException();
        items.add(m.group());
      }
    }

    String peek() {
      return i < items.size() ? items.get(i) : "";
    }

    String next() {
      return items.get(i++);
    }

    String parse(int level, int depth) {
      if (depth > 45 || --budget < 0) throw new IllegalArgumentException();
      String t = next(), value;
      if (t.equals("(")) {
        value = parse(0, depth + 1);
        if (!next().equals(")")) throw new IllegalArgumentException();
      } else if (t.equals("-")) value = str(-n(parse(6, depth + 1)));
      else if (t.equals("!")) value = yes(parse(6, depth + 1)) ? "0" : "1";
      else if (t.startsWith("\"")) value = t.substring(1, t.length() - 1);
      else if (t.startsWith("#")) value = local.getOrDefault(t.substring(1), t);
      else if (peek().equals("(")) {
        next();
        List<String> args = new ArrayList<>();
        if (!peek().equals(")")) {
          while (true) {
            args.add(parse(0, depth + 1));
            if (!peek().equals(",")) break;
            next();
          }
        }
        if (!next().equals(")")) throw new IllegalArgumentException();
        value = call(t.toLowerCase(Locale.ROOT), args);
      } else value = t;
      while (priority(peek()) > level) {
        String op = next();
        value = operation(op, value, parse(priority(op), depth + 1));
        if (value.length() > 16384) throw new IllegalArgumentException();
      }
      return value;
    }
  }

  static String operation(String op, String a, String b) {
    double x = number(a, Double.NaN), y = number(b, Double.NaN);
    boolean both = Double.isFinite(x) && Double.isFinite(y);
    boolean eq = both ? x == y : a.equalsIgnoreCase(b);
    switch (op) {
      case "+":
        return both ? str(x + y) : a + b;
      case "-":
        return str(n(a) - n(b));
      case "*":
        return str(x * y);
      case "/":
        return str(x / y);
      case "^":
        return str(Math.pow(x, y));
      case "%":
        return str(x % y);
      case "=":
        return eq ? "1" : "0";
      case "!=":
        return !eq ? "1" : "0";
      case "<":
        return x < y ? "1" : "0";
      case ">":
        return x > y ? "1" : "0";
      case "<=":
        return x <= y ? "1" : "0";
      case ">=":
        return x >= y ? "1" : "0";
      case "&":
        return yes(a) && yes(b) ? "1" : "0";
      case "|":
        return yes(a) || yes(b) ? "1" : "0";
      default:
        return "";
    }
  }

  String date(String fmt, String delta) {
    Calendar c = NativeFunctions.when(now, delta);
    if (fmt.equals("f")) return str((c.get(Calendar.DAY_OF_WEEK) + 5) % 7 + 1);
    if (fmt.equals("e")) return str(c.get(Calendar.DAY_OF_WEEK));
    if (fmt.equals("o")) return str(c.getActualMaximum(Calendar.DATE));
    if (fmt.equals("S")) return str(c.getTimeInMillis() / 1000);
    if (fmt.equals("Z")) return str(c.getTimeZone().getOffset(c.getTimeInMillis()) / 1000);
    if (fmt.equals("W")) fmt = "HH:mm";
    if (fmt.length() > 80) throw new IllegalArgumentException();
    if (h24 && !rose) fmt = fmt.replace('h', 'H').replace("a", "");
    fmt = fmt.replace('A', 'a');
    return new SimpleDateFormat(fmt, Locale.ENGLISH).format(c.getTime()).trim();
  }

  String call(String fn, List<String> a) {
    String k = at(a, 0), v = at(a, 1), b = at(a, 2), d = at(a, 3);
    double x = n(v), y = n(b);
    switch (fn) {
      case "if":
        for (int i = 0; i + 1 < a.size(); i += 2) if (yes(a.get(i))) return a.get(i + 1);
        return a.size() % 2 == 1 ? a.get(a.size() - 1) : "";
      case "gv":
        return global(k, v);
      case "lv":
        if (v.length() <= 8192 && local.size() < 100) local.put(k, v);
        return "";
      case "df":
        dateReads++;
        if (DATE_PART.matcher(k).find()) calendarReads++;
        if (TIME_PART.matcher(k).find()) timeReads++;
        return date(k, v);
      case "si":
        switch (k) {
          case "width":
          case "rwidth":
            return "720";
          case "height":
          case "rheight":
            return str(height);
          case "model":
            return android.os.Build.MODEL;
          case "man":
            return android.os.Build.MANUFACTURER;
          case "is12h":
            return h24 ? "0" : "1";
        }
        break;
      case "bi":
        if (k.equals("level")) return str(battery);
        if (k.equals("charging")) return charging ? "1" : "0";

        break;
      case "aq":
        scene.notes.add("Air quality data");
        return k.equals("level") ? "NA" : "";
      case "nc":
        if (!rose) scene.notes.add("Network indicators");
        return "";
      case "tc":
        switch (k) {
          case "len":
            return str(v.length());
          case "up":
            return v.toUpperCase(Locale.getDefault());
          case "low":
            return v.toLowerCase(Locale.getDefault());
          case "cut":
            {
              if (d.isEmpty() && y >= 0) return v.substring(0, Math.min(v.length(), (int) y));
              int start = (int) y;
              if (start < 0) start = v.length() + start;
              start = Math.max(0, Math.min(v.length(), start));
              int end = d.isEmpty() ? v.length() : start + Math.min(16384, (int) Math.max(0, n(d)));
              return v.substring(start, Math.min(end, v.length()));
            }
          case "split":
            {
              if (b.isEmpty()) return "";
              String[] p = v.split(Pattern.quote(b), -1);
              int at = (int) n(d);
              if (at < 0) at += p.length;
              return at >= 0 && at < p.length ? p[at] : "";
            }
          case "utf":
            return new String(Character.toChars(Integer.parseInt(v, 16)));
        }
        break;
      case "mu":
        switch (k) {
          case "pi":
            return str(Math.PI);
          case "min":
          case "max":
            for (int i = 2; i < a.size(); i++)
              x = k.equals("max") ? Math.max(x, n(a.get(i))) : Math.min(x, n(a.get(i)));
            return str(x);
          case "abs":
            return str(Math.abs(x));
          case "ceil":
            return str(Math.ceil(x));
          case "floor":
            return str(Math.floor(x));
          case "sqrt":
            return str(Math.sqrt(x));
          case "round":
            double p = Math.pow(10, Math.min(8, y));
            return str(Math.round(x * p) / p);
          case "pow":
            return str(Math.pow(x, y));
          case "sin":
            return str(Math.sin(Math.toRadians(x)));
          case "cos":
            return str(Math.cos(Math.toRadians(x)));
          case "tan":
            return str(Math.tan(Math.toRadians(x)));
        }
        break;
      case "wi":
      case "wf":
        scene.notes.add("Weather data");
        return "";
      case "ni":
      case "mi":
        scene.notes.add("Media or notifications");
        return "";
    }
    return NativeFunctions.aux(this, fn, a);
  }
}
