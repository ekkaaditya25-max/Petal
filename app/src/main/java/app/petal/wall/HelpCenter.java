package app.petal.wall;

import android.app.*;
import android.content.*;
import android.graphics.Color;
import android.net.Uri;
import android.provider.Settings;
import android.view.*;
import android.widget.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

/** Local guide, privacy controls and the exact notices shipped with this build. */
final class HelpCenter {
  static final String ISSUES = "https://github.com/ekkaaditya25-max/Petal/issues";
  static final String VERSION = "2.4 preview";
  static final int HOME = 0, GUIDE = 1, DATA = 2, LEGAL = 3, INTRO = 4;

  enum Doc {
    PRIVACY("Privacy policy", "legal/privacy.txt"),
    TERMS("Terms of use", "legal/terms.txt"),
    SAFETY("Data safety", "legal/data.txt"),
    PETAL("Petal licence", "legal/petal.txt"),
    NOTICE("Third-party notices", "legal/notices.txt"),
    SHIZUKU("Shizuku API · MIT", "licenses/Shizuku.txt"),
    INTER("Inter · SIL OFL", "legal/inter.txt"),
    NOTO("Noto Sans SC · SIL OFL", "legal/noto.txt");
    final String title, path;

    Doc(String title, String path) {
      this.title = title;
      this.path = path;
    }
  }

  final MainActivity a;
  final Dialog dialog;
  final ScrollView scroll;
  final LinearLayout page;
  final TextView back;
  final ArrayDeque<Integer> history = new ArrayDeque<>();
  int screen;
  AlertDialog confirm;
  TextView stats;
  Switch toggle;
  boolean erasing;
  private final int ink = MainActivity.INK, dim = MainActivity.DIM, plum = MainActivity.ACCENT;

  HelpCenter(MainActivity activity, boolean fresh) {
    a = activity;
    dialog = new Dialog(a, android.R.style.Theme_Material_Light_NoActionBar);
    LinearLayout body = new LinearLayout(a);
    body.setOrientation(LinearLayout.VERTICAL);
    body.setBackgroundColor(MainActivity.BG);
    body.setOnApplyWindowInsetsListener(
        (v, i) -> {
          v.setPadding(
              i.getSystemWindowInsetLeft(),
              i.getSystemWindowInsetTop(),
              i.getSystemWindowInsetRight(),
              i.getSystemWindowInsetBottom());
          return i;
        });
    LinearLayout top = a.row();
    top.setPadding(a.dp(12), a.dp(4), a.dp(12), 0);
    back = a.text("", 15, plum, true);
    a.button(back, 0, plum, 24, 0, null, 0, false);
    back.setOnClickListener(v -> back());
    top.addView(back, a.size(-2, a.dp(48)));
    top.addView(new Space(a), a.weight(1));
    TextView brand = a.text("Petal", 19, ink, true);
    brand.setCompoundDrawablePadding(a.dp(5));
    brand.setCompoundDrawables(new Glyph("flower", plum, a.dp(25)), null, null, null);
    top.addView(brand, a.size(-2, a.dp(48)));
    top.setPadding(a.dp(12), 0, a.dp(23), 0);
    body.addView(top, a.size(-1, a.dp(58)));
    scroll = new ScrollView(a);
    page = new LinearLayout(a);
    page.setOrientation(LinearLayout.VERTICAL);
    page.setPadding(a.dp(22), a.dp(8), a.dp(22), a.dp(30));
    scroll.addView(page, new FrameLayout.LayoutParams(-1, -2));
    scroll.addOnLayoutChangeListener(
        (v, l, t, r, b, ol, ot, orr, ob) -> {
          int pad = Math.max(a.dp(22), (r - l - a.dp(500)) / 2);
          if (page.getPaddingLeft() != pad) page.setPadding(pad, a.dp(8), pad, a.dp(30));
        });
    body.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));
    dialog.setContentView(body);
    dialog.setOnKeyListener(
        (d, k, event) -> {
          if (k != KeyEvent.KEYCODE_BACK) return false;
          if (event.getAction() == KeyEvent.ACTION_UP) back();
          return true;
        });
    dialog.setOnDismissListener(
        d -> {
          if (confirm != null) confirm.dismiss();
        });
    show(fresh ? INTRO : HOME);
    dialog.show();
    dialog.getWindow().setLayout(-1, -1);
    if (android.os.Build.VERSION.SDK_INT >= 33)
      dialog
          .getOnBackInvokedDispatcher()
          .registerOnBackInvokedCallback(
              android.window.OnBackInvokedDispatcher.PRIORITY_DEFAULT, this::back);
  }

  void back() {
    if (!history.isEmpty()) show(history.pop());
    else dialog.dismiss();
  }

  void navigate(int next) {
    history.push(screen);
    show(next);
  }

  void open(Doc doc) {
    navigate(10 + doc.ordinal());
  }

  void add(View v, int gap) {
    LinearLayout.LayoutParams p = a.size(-1, -2);
    p.topMargin = a.dp(gap);
    page.addView(v, p);
  }

  TextView text(String message, int size, int color, boolean bold, int gap) {
    TextView t = a.text(message, size, color, bold);
    t.setLineSpacing(a.dp(3), 1f);
    add(t, gap);
    return t;
  }

  void intro(String title, String summary) {
    TextView h = text(title, 28, ink, true, 0);
    h.setLetterSpacing(-.035f);
    h.setAccessibilityHeading(true);
    dialog.setTitle(title);
    if (!summary.isEmpty()) text(summary, 15, dim, false, 6);
  }

  void section(String title) {
    TextView h = text(title, 13, plum, true, 22);
    h.setLetterSpacing(.035f);
    h.setAccessibilityHeading(true);
  }

  TextView action(String label, boolean primary, Runnable run) {
    TextView v = a.text(label, 15, ink, true);
    a.button(
        v,
        primary ? plum : Color.WHITE,
        primary ? Color.WHITE : ink,
        primary ? 28 : 16,
        primary ? 0 : 0xffe8e0e5,
        null,
        0,
        false);
    v.setSingleLine(false);
    v.setMaxLines(3);
    v.setMinHeight(a.dp(53));
    v.setPadding(a.dp(16), a.dp(10), a.dp(16), a.dp(10));
    if (!primary) {
      v.setGravity(Gravity.START | Gravity.CENTER_VERTICAL);
      v.setCompoundDrawables(null, null, new Glyph("arrow", plum, a.dp(17)), null);
    }
    v.setOnClickListener(x -> run.run());
    add(v, 9);
    return v;
  }

  void step(String n, String heading, String description) {
    LinearLayout row = a.row();
    row.setGravity(Gravity.TOP);
    TextView num = a.text(n, 15, plum, true);
    num.setGravity(Gravity.CENTER);
    num.setBackground(a.round(MainActivity.TINT, 22, 0));
    row.addView(num, a.size(a.dp(39), a.dp(39)));
    LinearLayout lines = new LinearLayout(a);
    lines.setOrientation(LinearLayout.VERTICAL);
    lines.setPadding(a.dp(14), 0, 0, 0);
    lines.addView(a.text(heading, 17, ink, true));
    TextView desc = a.text(description, 15, dim, false);
    desc.setPadding(0, a.dp(4), 0, 0);
    desc.setLineSpacing(a.dp(3), 1f);
    lines.addView(desc);
    row.addView(lines, a.weight(-2));
    add(row, 23);
  }

  void show(int next) {
    screen = next;
    page.removeAllViews();
    scroll.scrollTo(0, 0);
    back.setText(!history.isEmpty() ? "‹  Back" : next == INTRO ? "Skip" : "Close");
    switch (next) {
      case INTRO:
      case GUIDE:
        intro(
            next == INTRO ? "Welcome to Petal" : "Quick start",
            "Your wallpaper runs offline. No account or overlay needed.");
        step(
            "1",
            "Choose your theme",
            "Start with Rose Paper or import a preset. Petal saves edits separately from your"
                + " original file.");
        step(
            "2",
            "Check the lock screen",
            "Tap the preview to enlarge it. Keep private details off the lock screen. Android may"
                + " add a clock and date.");
        step(
            "3",
            "Apply in Android",
            "Pick Live theme for a moving clock. Choose Lock screen if offered. Home + Lock changes"
                + " both wallpapers.");
        section("YOUR CONTROLS");
        text(
            "Your usual PIN and biometrics stay with Android. Torch and Shizuku are optional."
                + " Diagnostics start off.",
            14,
            dim,
            false,
            5);
        action(
            next == INTRO ? "Start with Rose Paper" : "Return to wallpaper",
            true,
            () -> dialog.dismiss());
        action("Privacy policy", false, () -> open(Doc.PRIVACY));
        action("Terms of use", false, () -> open(Doc.TERMS));
        action("Licences & notices", false, () -> navigate(LEGAL));
        break;
      case HOME:
        intro("Help & privacy", "Petal " + VERSION + "   ·   Offline wallpaper");
        section("GET STARTED");
        action("Quick start", false, () -> navigate(GUIDE));
        action(
            "Clock, shortcuts & preset details",
            false,
            () -> {
              dialog.dismiss();
              a.explain();
            });
        section("YOUR DATA");
        action("Data controls", false, () -> navigate(DATA));
        action("Privacy policy", false, () -> open(Doc.PRIVACY));
        action("Data safety", false, () -> open(Doc.SAFETY));
        section("TERMS & SUPPORT");
        action("Terms of use", false, () -> open(Doc.TERMS));
        action("Licences & notices", false, () -> navigate(LEGAL));
        action("Support on GitHub ↗", false, this::support);
        text("GitHub Issues is public. Petal never attaches your data.", 13, dim, false, 12);
        break;
      case LEGAL:
        intro(
            "Licences & notices",
            "Petal is free to use and share unchanged with the required notices. Get written"
                + " permission before modifying the app itself.");
        section("PROJECT");
        action(Doc.PETAL.title, false, () -> open(Doc.PETAL));
        action(Doc.NOTICE.title, false, () -> open(Doc.NOTICE));
        section("LIBRARY & FONTS");
        for (Doc d : new Doc[] {Doc.SHIZUKU, Doc.INTER, Doc.NOTO})
          action(d.title, false, () -> open(d));
        break;
      case DATA:
        data();
        break;
      default:
        reader(Doc.values()[next - 10]);
    }
    scroll.post(() -> scroll.scrollTo(0, 0));
  }

  void data() {
    intro("Data controls", "Your presets and preferences stay on this phone.");
    section("LOCAL DIAGNOSTICS");
    text(
        "Count app starts, successful imports, wallpaper selections and handled errors on this"
            + " device. No files, names, times or reports are sent. Turning this off deletes the"
            + " counts.",
        14,
        dim,
        false,
        6);
    toggle = new Switch(a);
    toggle.setText("Keep local counts");
    toggle.setTextColor(ink);
    toggle.setTextSize(16);
    toggle.setMinHeight(a.dp(52));
    a.styleSwitch(toggle);
    toggle.setChecked(a.diagnostics.enabled());
    add(toggle, 6);
    stats = text("", 14, ink, false, 6);
    stats.setBackground(a.round(MainActivity.TINT, 16, 0));
    stats.setPadding(a.dp(15), a.dp(12), a.dp(15), a.dp(12));
    TextView reset =
        action(
            "Reset counts",
            false,
            () -> {
              a.diagnostics.reset();
              counts();
            });
    reset.setVisibility(toggle.isChecked() ? View.VISIBLE : View.GONE);
    toggle.setOnCheckedChangeListener(
        (b, on) -> {
          a.diagnostics.enable(on);
          reset.setVisibility(on ? View.VISIBLE : View.GONE);
          counts();
        });
    counts();
    section("STORAGE");
    text(
        "Remove unused private copies and their edits. Your original files, included theme, current"
            + " selection and active or pending wallpapers stay in place.",
        14,
        dim,
        false,
        6);
    action("Clear unused imports", false, this::cleanup);
    section("PERMISSIONS");
    text(
        "Manage Torch access in Android and revoke Shizuku in its own app. Restore any phone"
            + " changes before clearing app storage or uninstalling.",
        14,
        dim,
        false,
        6);
    action(
        "Android app settings ↗",
        false,
        () ->
            external(
                new Intent(
                    Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                    Uri.parse("package:" + a.getPackageName()))));
  }

  void counts() {
    boolean on = a.diagnostics.enabled();
    stats.setVisibility(on ? View.VISIBLE : View.GONE);
    StringBuilder body = new StringBuilder();
    for (Diagnostics.Event e : Diagnostics.Event.values())
      body.append(e.label).append("    ").append(a.diagnostics.count(e)).append('\n');
    stats.setText(on ? body.toString().trim() : "");
  }

  void cleanup() {
    if (erasing || a.busy || a.waiting) {
      Toast.makeText(a, "Finish the current operation first.", Toast.LENGTH_SHORT).show();
      return;
    }
    confirm =
        new AlertDialog.Builder(a)
            .setTitle("Clear unused imports?")
            .setMessage(
                "Unused copies and their local edits will be permanently deleted. You can import"
                    + " the original files again.")
            .setNegativeButton("Cancel", null)
            .setPositiveButton(
                "Clear",
                (d, w) -> {
                  erasing = true;
                  a.worker.execute(
                      () -> {
                        int n = Scene.prune(a, null);
                        a.ui.post(
                            () -> {
                              erasing = false;
                              if (!a.isGone())
                                Toast.makeText(
                                        a,
                                        n < 0
                                            ? "Some files could not be removed."
                                            : n == 0
                                                ? "No unused imports."
                                                : "Removed " + n + " unused import(s).",
                                        Toast.LENGTH_LONG)
                                    .show();
                            });
                      });
                })
            .show();
  }

  void support() {
    confirm =
        new AlertDialog.Builder(a)
            .setTitle("Open GitHub Issues?")
            .setMessage(
                "GitHub opens outside Petal. Issues are public. Leave out private screenshots,"
                    + " device IDs and personal details. Petal sends no report.\n\n"
                    + ISSUES)
            .setNegativeButton("Cancel", null)
            .setPositiveButton(
                "Open GitHub",
                (d, w) -> external(new Intent(Intent.ACTION_VIEW, Uri.parse(ISSUES))))
            .show();
  }

  void external(Intent intent) {
    try {
      a.startActivity(intent);
    } catch (RuntimeException e) {
      Toast.makeText(a, "No app available to open this link.", Toast.LENGTH_LONG).show();
    }
  }

  static String read(InputStream stream) throws IOException {
    try (BufferedReader in =
        new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8))) {
      StringBuilder s = new StringBuilder();
      String line;
      while ((line = in.readLine()) != null) s.append(line).append('\n');
      return s.toString();
    }
  }

  void reader(Doc d) {
    intro(d.title, "");
    try {
      String raw = read(a.getAssets().open(d.path));
      render(raw);
    } catch (IOException ex) {
      text(
          "Document unavailable. Look for the matching document in the Petal release package.",
          15,
          dim,
          false,
          12);
    }
  }

  void render(String raw) {
    for (String part : raw.trim().split("\\n\\s*\\n")) {
      if (part.startsWith("# ")) continue;
      if (part.startsWith("## ")) {
        section(part.substring(3));
        continue;
      }
      TextView p = text(part, 15, ink, false, 13);
      p.setTextIsSelectable(true);
    }
  }
}
