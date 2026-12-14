package app.petal.wall;

import android.app.*;
import android.content.*;
import android.content.res.ColorStateList;
import android.graphics.*;
import android.graphics.drawable.*;
import android.net.Uri;
import android.os.*;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.*;
import android.widget.*;
import java.io.*;
import java.util.*;
import java.util.concurrent.*;

/** Select a local preset, inspect what is supported, then apply to Android. */
public final class MainActivity extends Activity {
  static final int BG = 0xfffaf8f5,
      INK = 0xff251c29,
      DIM = 0xff665b6a,
      ACCENT = 0xff482752,
      TINT = 0xffefe7f1;
  static final int PICK = 40, CHOOSE = 41, MATCH = -1, WRAP = -2;
  final ExecutorService worker = Executors.newSingleThreadExecutor();
  final Handler ui = new Handler(Looper.getMainLooper());
  LinearLayout page, choice;
  TextView title, sub, help, choose, lock, live, apply, detail;
  TextView lab, custom;
  Switch shade, firstSwitch;
  boolean chooseClock, band;
  Diagnostics diagnostics;
  HelpCenter center;
  Workbench options;
  SystemControls controls;
  TextView system, sourceButton;
  boolean homeView;
  ArtworkView art, zoom;
  Dialog viewer;
  ProgressBar progress;
  Scene scene;
  Bitmap still, animated, trimmed, firstFrame;
  boolean usingLive, boost, busy, themeHasClock, waiting, plainLock;
  int screenW, screenH;
  String stateMessage;

  int dp(float n) {
    return Math.round(n * getResources().getDisplayMetrics().density);
  }

  int fs(int size) {
    return Math.round(dp(size) * Math.min(1.25f, getResources().getConfiguration().fontScale));
  }

  LinearLayout row() {
    LinearLayout r = new LinearLayout(this);
    r.setGravity(Gravity.CENTER_VERTICAL);
    return r;
  }

  LinearLayout.LayoutParams size(int w, int h) {
    return new LinearLayout.LayoutParams(w, h);
  }

  LinearLayout.LayoutParams weight(int h) {
    return new LinearLayout.LayoutParams(0, h, 1);
  }

  void add(View v, int h, int gap) {
    LinearLayout.LayoutParams a = size(MATCH, h);
    a.topMargin = dp(gap);
    page.addView(v, a);
  }

  TextView text(String s, int n, int col, boolean bold) {
    TextView v = new TextView(this);
    v.setText(s);
    v.setTextColor(col);
    v.setTextSize(TypedValue.COMPLEX_UNIT_PX, fs(n));
    v.setTypeface(Typeface.create(Typeface.SANS_SERIF, bold ? 700 : 400, false));
    v.setGravity(Gravity.CENTER_VERTICAL);
    v.setIncludeFontPadding(false);
    return v;
  }

  GradientDrawable round(int fill, float r, int border) {
    GradientDrawable shape = new GradientDrawable();
    shape.setColor(fill);
    shape.setCornerRadius(dp(r));
    if (border != 0) shape.setStroke(Math.max(1, dp(1)), border);
    return shape;
  }

  void button(
      TextView v,
      int bg,
      int color,
      float radius,
      int stroke,
      String symbol,
      int width,
      boolean after) {
    v.setTextColor(color);
    v.setGravity(Gravity.CENTER);
    v.setSingleLine(true);
    v.setHorizontallyScrolling(false);
    v.setEllipsize(TextUtils.TruncateAt.END);
    v.setBackground(
        new RippleDrawable(
            ColorStateList.valueOf(0x1d997bb1),
            round(bg, radius, stroke),
            round(0xffffffff, radius, 0)));
    v.setFocusable(true);
    v.setCompoundDrawablePadding(dp(8));
    Glyph icon = symbol == null ? null : new Glyph(symbol, color, dp(width));
    v.setCompoundDrawables(after ? null : icon, null, after ? icon : null, null);
    v.setPadding(dp(8), 0, dp(8), 0);
    if (v == apply && symbol != null) v.setPadding(dp(47), 0, dp(19), 0);
    if (v == lock || v == live) centerTab(v);
    v.setAccessibilityDelegate(
        new View.AccessibilityDelegate() {
          @Override
          public void onInitializeAccessibilityNodeInfo(
              View view, android.view.accessibility.AccessibilityNodeInfo info) {
            super.onInitializeAccessibilityNodeInfo(view, info);
            info.setClassName(Button.class.getName());
          }
        });
  }

  void centerTab(TextView v) {
    if (v.getWidth() < 1) return;
    int free =
        v.getWidth() - dp(27) - (int) Math.ceil(v.getPaint().measureText(v.getText().toString()));
    int pad = Math.max(dp(2), free / 2);
    v.setPadding(pad, 0, pad, 0);
  }

  @Override
  public void onCreate(Bundle saved) {
    super.onCreate(saved);
    if (Build.VERSION.SDK_INT >= 30) getWindow().setDecorFitsSystemWindows(false);
    getWindow()
        .getDecorView()
        .setSystemUiVisibility(
            View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR
                | View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR
                | View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION);
    Point dims = new Point();
    getWindowManager().getDefaultDisplay().getRealSize(dims);
    screenW = Math.min(dims.x, dims.y);
    screenH = Math.max(dims.x, dims.y);
    if (screenW < 1) {
      screenW = 1080;
      screenH = 2394;
    }
    if (saved != null) {
      waiting = saved.getBoolean("waiting");
      usingLive = saved.getBoolean("live");
    }
    diagnostics = new Diagnostics(this);
    if (saved == null) diagnostics.record(Diagnostics.Event.START);
    SharedPreferences shelf = Scene.state(this);
    boolean welcome = !shelf.contains("selected") && !shelf.getBoolean("introduced", false);
    buildUI();
    open(null, Scene.selected(this), false);
    if (welcome && saved == null) {
      center = new HelpCenter(this, true);
      shelf.edit().putBoolean("introduced", true).apply();
    }
  }

  @Override
  public void onSaveInstanceState(Bundle state) {
    super.onSaveInstanceState(state);
    state.putBoolean("waiting", waiting);
    state.putBoolean("live", usingLive);
  }

  void styleSwitch(Switch toggle) {
    int[][] states = new int[][] {new int[] {android.R.attr.state_checked}, new int[] {}};
    toggle.setThumbTintList(new ColorStateList(states, new int[] {ACCENT, 0xfffcf6fd}));
    toggle.setTrackTintList(new ColorStateList(states, new int[] {0xffd6bfdc, 0xffcbc4cd}));
  }

  void buildUI() {
    ScrollView scroll = new ScrollView(this);
    scroll.setBackgroundColor(BG);
    scroll.setFillViewport(true);
    scroll.setVerticalScrollBarEnabled(false);
    scroll.setOnApplyWindowInsetsListener(
        (v, ins) -> {
          v.setPadding(
              ins.getSystemWindowInsetLeft(),
              ins.getSystemWindowInsetTop(),
              ins.getSystemWindowInsetRight(),
              ins.getSystemWindowInsetBottom());
          return ins;
        });
    page = new LinearLayout(this);
    page.setOrientation(LinearLayout.VERTICAL);
    page.setGravity(Gravity.CENTER_HORIZONTAL);
    page.setPadding(dp(20), dp(8), dp(20), dp(16));
    scroll.addView(page, new FrameLayout.LayoutParams(MATCH, WRAP, Gravity.CENTER_HORIZONTAL));
    scroll.addOnLayoutChangeListener(
        (v, l, t, r, b, ol, ot, orr, ob) -> {
          int pad = Math.max(dp(20), (r - l - dp(500)) / 2);
          if (page.getPaddingLeft() != pad) page.setPadding(pad, dp(8), pad, dp(16));
        });
    LinearLayout header = row();
    TextView word = text("Petal", 27, INK, true);
    word.setLetterSpacing(-.045f);
    word.setCompoundDrawablePadding(dp(7));
    word.setCompoundDrawables(new Glyph("flower", ACCENT, dp(33)), null, null, null);
    header.addView(word, weight(MATCH));
    system = text("System", 14, ACCENT, true);
    button(system, TINT, ACCENT, 22, 0, null, 0, false);
    system.setOnClickListener(v -> controls = new SystemControls(this));
    header.addView(system, size(dp(90), dp(46)));
    help = text("", 16, ACCENT, true);
    button(help, 0x00ffffff, ACCENT, 24, 0, "info", 24, false);
    help.setCompoundDrawablePadding(0);
    help.setPadding(dp(12), 0, 0, 0);
    help.setContentDescription("Help, privacy and licences");
    help.setOnClickListener(v -> center = new HelpCenter(this, false));
    header.addView(help, size(dp(48), dp(48)));
    add(header, dp(54), 0);
    FrameLayout panel = new FrameLayout(this);
    art = new ArtworkView(this, false);
    art.setOnClickListener(v -> enlarge());
    panel.addView(art, new FrameLayout.LayoutParams(MATCH, MATCH));
    progress = new ProgressBar(this);
    progress.setIndeterminateTintList(ColorStateList.valueOf(ACCENT));
    panel.addView(progress, new FrameLayout.LayoutParams(dp(38), dp(38), Gravity.CENTER));
    panel.setMinimumHeight(dp(180));
    art.setMinimumHeight(dp(180));
    LinearLayout.LayoutParams main = new LinearLayout.LayoutParams(MATCH, dp(180), 1);
    main.topMargin = dp(10);
    // A ScrollView measures children unbounded first. Give the illustration a meaningful minimum.
    page.addView(panel, main);
    LinearLayout meta = row(), names = new LinearLayout(this);
    names.setOrientation(LinearLayout.VERTICAL);
    title = text("Opening theme…", 23, INK, true);
    title.setLetterSpacing(-.035f);
    title.setSingleLine();
    title.setEllipsize(TextUtils.TruncateAt.END);
    names.addView(title, size(MATCH, WRAP));
    sub = text("Kustom preset", 13, DIM, false);
    sub.setSingleLine();
    sub.setEllipsize(TextUtils.TruncateAt.END);
    LinearLayout.LayoutParams subtitle = size(MATCH, WRAP);
    subtitle.topMargin = dp(4);
    names.addView(sub, subtitle);
    names.setPadding(0, 0, dp(8), 0);
    meta.addView(names, weight(WRAP));
    choose = text("Import preset", 14, ACCENT, true);
    button(choose, 0xfffdfbf9, ACCENT, 26, 0xffd6cbd8, "folder", 18, false);
    choose.setPadding(dp(15), 0, dp(15), 0);
    choose.setOnClickListener(v -> selectFile());
    meta.addView(choose, size(WRAP, dp(48)));
    meta.setMinimumHeight(dp(54));
    add(meta, WRAP, 18);
    TextView formats = text("KLCK  ·  KLWP  ·  KWGT  ·  KOMP  ·  KWCH", 12, DIM, false);
    formats.setGravity(Gravity.CENTER);
    formats.setLetterSpacing(.025f);
    add(formats, WRAP, 9);
    choice = row();
    choice.setBackground(round(0xffeee9ee, 26, 0));
    choice.setPadding(dp(4), dp(4), dp(4), dp(4));
    lock = text("Still image", 14, ACCENT, true);
    live = text("Live theme", 14, ACCENT, true);
    for (TextView tab : new TextView[] {lock, live})
      tab.addOnLayoutChangeListener((v, l, t, r, b, ol, ot, orr, ob) -> centerTab(tab));
    lock.setOnClickListener(v -> mode(false));
    live.setOnClickListener(v -> mode(true));
    choice.addView(lock, weight(MATCH));
    choice.addView(live, weight(MATCH));
    add(choice, dp(54), 9);
    firstSwitch = new Switch(this);
    firstSwitch.setText("Theme clock on first lock");
    styleSwitch(firstSwitch);
    firstSwitch.setTextSize(14);
    firstSwitch.setTextColor(INK);
    firstSwitch.setPadding(dp(4), 0, dp(4), 0);
    firstSwitch.setVisibility(View.GONE);
    firstSwitch.setOnCheckedChangeListener(
        (v, value) -> {
          if (value == chooseClock || scene == null || firstFrame == null) return;
          chooseClock = value;
          Scene.state(this).edit().putBoolean("firstClock_" + scene.id, value).apply();
          stateMessage = null;
          update();
        });
    add(firstSwitch, dp(44), 4);
    shade = new Switch(this);
    shade.setText("Shade behind white clock");
    styleSwitch(shade);
    shade.setTextSize(14);
    shade.setTextColor(INK);
    shade.setPadding(dp(4), 0, dp(4), 0);
    shade.setVisibility(View.GONE);
    shade.setOnCheckedChangeListener(
        (view, value) -> {
          if (value != tinted()) {
            boolean shortBand = first();
            if (shortBand) band = value;
            else boost = value;
            if (scene != null)
              Scene.state(this)
                  .edit()
                  .putBoolean((shortBand ? "firstBand_" : "boost_") + scene.id, value)
                  .apply();
            stateMessage = null;
            update();
          }
        });
    add(shade, dp(44), 5);
    detail = text("", 13, DIM, false);
    detail.setGravity(Gravity.CENTER);
    detail.setMinLines(2);
    detail.setLineSpacing(dp(2), 1);
    detail.setPadding(dp(1), dp(5), dp(1), dp(5));
    detail.setOnClickListener(v -> explain());
    detail.setMinHeight(dp(50));
    add(detail, WRAP, 5);
    apply = text("Apply", 17, Color.WHITE, true);
    apply.setAutoSizeTextTypeUniformWithConfiguration(
        dp(12), Math.max(dp(13), fs(17)), 1, TypedValue.COMPLEX_UNIT_PX);
    apply.setOnClickListener(v -> apply());
    add(apply, dp(56), 5);
    LinearLayout tools = row();
    lab = text("Formula Lab", 14, ACCENT, true);
    custom = text("Swipe session", 14, ACCENT, true);
    for (TextView tool : new TextView[] {lab, custom}) {
      button(tool, TINT, ACCENT, 23, 0, null, 0, false);
      if (tool == custom) tools.addView(new Space(this), size(dp(10), dp(4)));
      tools.addView(tool, weight(MATCH));
    }
    add(tools, dp(47), 10);
    lab.setOnClickListener(v -> new Workbench(this).formulas());
    custom.setOnClickListener(
        v -> {
          options = new Workbench(this);
          if (scene.kind.compact()) options.layout();
          else options.session();
        });
    TextView legal = text("Privacy, terms & support", 14, ACCENT, true);
    button(legal, 0, ACCENT, 22, 0, null, 0, false);
    legal.setOnClickListener(v -> center = new HelpCenter(this, false));
    add(legal, dp(48), 6);
    setContentView(scroll);
    update();
  }

  boolean isGone() {
    return isFinishing() || isDestroyed();
  }

  void mode(boolean live) {
    if (busy || scene == null) return;
    usingLive = live;
    Scene.state(this).edit().putBoolean("liveTab_" + scene.id, live).apply();
    if (live) {
      ui.removeCallbacks(minute);
      ui.post(minute);
    }
    stateMessage = null;
    update();
  }

  boolean first() {
    return usingLive && chooseClock && firstFrame != null;
  }

  boolean tinted() {
    return first() ? band : boost;
  }

  Bitmap current() {
    return !usingLive ? still : first() ? firstFrame : trimmed;
  }

  void refreshZoom() {
    if (zoom == null) return;
    zoom.show(homeView ? animated : current(), !homeView && !first(), !homeView && tinted());
  }

  @Override
  public void onRequestPermissionsResult(int request, String[] permissions, int[] results) {
    super.onRequestPermissionsResult(request, permissions, results);
    if (request == Shortcuts.PERMISSION && options != null) options.permissionResult();
  }

  void update() {
    if (isGone()) return;
    boolean ready = scene != null;
    progress.setVisibility(busy ? View.VISIBLE : View.GONE);
    choose.setEnabled(!busy && !waiting);
    choose.setAlpha(busy ? .55f : 1);
    system.setEnabled(!busy && !waiting);
    lab.setEnabled(!busy && ready && !waiting);
    custom.setEnabled(!busy && ready && !waiting);
    lock.setEnabled(!busy && ready && still != null);
    lock.setAlpha(still != null ? 1f : .45f);
    live.setEnabled(!busy && ready && trimmed != null);
    live.setAlpha(trimmed != null ? 1f : .45f);
    shade.setEnabled(!busy && !waiting);
    firstSwitch.setEnabled(!busy && !waiting);
    boolean compact = ready && scene.kind.compact();
    boolean keepPreset = ready && scene.kind != PresetKind.KLCK;
    custom.setText(compact ? "Layout" : "Swipe session");
    firstSwitch.setText(keepPreset ? "Keep preset clock and date" : "Theme clock on first lock");
    firstSwitch.setVisibility(
        ready && usingLive && firstFrame != null && (!keepPreset || (themeHasClock && !plainLock))
            ? View.VISIBLE
            : View.GONE);
    firstSwitch.setChecked(chooseClock);
    shade.setText(first() ? "Shade behind system row" : "Shade behind white clock");
    button(lock, !usingLive ? Color.WHITE : 0, !usingLive ? ACCENT : DIM, 24, 0, "lock", 17, false);
    button(live, usingLive ? Color.WHITE : 0, usingLive ? ACCENT : DIM, 24, 0, "live", 18, false);
    lock.setSelected(!usingLive);
    live.setSelected(usingLive);
    shade.setVisibility(ready && current() != null ? View.VISIBLE : View.GONE);
    shade.setChecked(tinted());
    if (ready) {
      title.setText(scene.title);
      sub.setText(
          (Scene.BUILTIN.equals(scene.id) ? "Included" : "Imported") + "  ·  " + scene.kind.name());
    }
    Bitmap b = current();
    art.show(b, !first(), tinted());
    refreshZoom();
    boolean enabled = ready && b != null && !busy && !waiting;
    boolean done = stateMessage != null && stateMessage.startsWith("Applied");
    apply.setEnabled(enabled);
    apply.setText(
        busy
            ? "Please wait…"
            : done ? "Applied" : usingLive ? "Apply live theme" : "Apply to lock screen");
    button(
        apply,
        done ? 0xff275944 : ACCENT,
        Color.WHITE,
        30,
        0,
        busy ? null : done ? "check" : "arrow",
        20,
        true);
    apply.setAlpha(enabled ? 1 : .55f);
    String message = "Import a Kustom preset to preview it here.";
    if (ready) {
      if (!usingLive)
        message =
            b == null
                ? "No static art. Try Live theme or Swipe session."
                : "One phone clock over still artwork. Tap for lock screen help.";
      else if (b == null) message = "No live artwork. Try Swipe session.";
      else if (first() && compact)
        message = "Fitted to your wallpaper. Use Layout to change size, position and background.";
      else if (first() && keepPreset)
        message = "Live preset on one page. Android may add its own clock and date.";
      else if (first())
        message =
            "Theme dates hidden. Hide the phone clock in Settings. Android may still show its"
                + " date.";
      else if (plainLock)
        message =
            "Only the background remains behind your phone clock. Try Swipe session for the"
                + " design.";
      else if (themeHasClock && Build.VERSION.SDK_INT >= 34)
        message = "Lock screen uses the phone clock. Tap the preview to compare Home.";
      else message = "Live artwork with your phone clock. Tap for details.";
      if (!Scene.BUILTIN.equals(scene.id) && !scene.notes.isEmpty())
        sub.setText(scene.kind.name() + "  ·  Partial support");
    }
    if (stateMessage != null && !busy) message = stateMessage;
    detail.setText(message);
    detail.setTextColor(done ? 0xff275944 : DIM);
  }

  void selectFile() {
    Intent pick =
        new Intent(Intent.ACTION_OPEN_DOCUMENT)
            .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            .setType("*/*")
            .addCategory(Intent.CATEGORY_OPENABLE);
    try {
      startActivityForResult(pick, PICK);
    } catch (ActivityNotFoundException e) {
      diagnostics.record(Diagnostics.Event.PICKER_ERROR);
      error("Android’s file picker is unavailable.");
    }
  }

  @Override
  protected void onActivityResult(int code, int result, Intent data) {
    super.onActivityResult(code, result, data);
    if (code == PICK && result == RESULT_OK && data != null && data.getData() != null) {
      open(data.getData(), null, true);
      return;
    }
    if (code == CHOOSE) {
      if (waiting && result == RESULT_OK) diagnostics.record(Diagnostics.Event.LIVE);
      waiting = false;
      String pending = Scene.state(this).getString("pending", null);
      if (result == RESULT_OK && pending != null) Scene.commitLive(this, pending, 0);
      if (result != RESULT_OK && pending != null)
        Scene.state(this).edit().remove("pending").apply();
      stateMessage =
          result == RESULT_OK
              ? "Applied. If you see two lock screens, turn off Lock Screen in KLCK."
              : pending == null
                  ? "Wallpaper saved by Android."
                  : "Preview closed. No new wallpaper selected.";
      update();
    }
  }

  void open(Uri uri, String id, boolean reset) {
    boolean initTab = reset || scene == null;
    busy = true;
    stateMessage = null;
    update();
    worker.submit(
        () -> {
          try {
            Scene s;
            if (uri == null) s = Scene.load(this, id);
            else
              try (InputStream in = getContentResolver().openInputStream(uri)) {
                s = Scene.add(this, in, PresetKind.fromDocument(this, uri));
              }
            int w = 640, h = Math.min(2400, Math.round((float) w * screenH / screenW));
            Renderer a = Renderer.frame(this, s, w, h, false),
                l = Renderer.frame(this, s, w, h, true);
            boolean has = l.hasClock;
            if (a.drawn == 0 && l.drawn == 0 && s.kind.compact())
              throw new IOException(
                  "No supported visible layers. This "
                      + s.kind.name()
                      + " may rely on protected components or unavailable data. Your wallpaper is"
                      + " unchanged.");
            if (a.drawn == 0
                && l.drawn == 0
                && Renderer.create(this, s, w, h, true, false, new Motion(s, "AUTO")).drawn == 0)
              throw new IOException(
                  "No supported artwork or live layers. Your wallpaper has not changed.");
            Bitmap stillFrame = a.drawn == 0 ? null : a.bitmap(w, h);
            Bitmap liveFrame = l.drawn == 0 ? null : l.bitmap(w, h);
            Renderer nativeClock = Renderer.frame(this, s, w, h, true, true);
            Bitmap hidden =
                nativeClock.drawn == 0 && liveFrame == null ? null : nativeClock.bitmap(w, h);
            boolean keep = s.kind != PresetKind.KLCK;
            Renderer clock =
                !keep && (l.hasTime || l.k.rose) ? Renderer.first(this, s, w, h, null) : null;
            Bitmap timeOnly =
                keep
                    ? liveFrame
                    : clock != null && clock.drawn > 0 && (clock.hasTime || l.k.rose)
                        ? clock.bitmap(w, h)
                        : null;
            SharedPreferences prefs = Scene.state(this);
            boolean shadeChoice = prefs.getBoolean("boost_" + s.id, l.k.rose);
            boolean firstChoice =
                timeOnly != null
                    && ((keep && (nativeClock.drawn == 0 || !has))
                        || prefs.getBoolean("firstClock_" + s.id, keep || l.k.rose));
            boolean useBand = prefs.getBoolean("firstBand_" + s.id, false);
            boolean liveTab = prefs.getBoolean("liveTab_" + s.id, firstChoice);
            if (isGone()) return;
            Scene.select(this, s.id);
            ui.post(
                () -> {
                  if (isGone()) return;
                  if (uri != null) diagnostics.record(Diagnostics.Event.IMPORT);
                  scene = s;
                  still = stillFrame;
                  animated = liveFrame;
                  trimmed = hidden;
                  firstFrame = timeOnly;
                  chooseClock = firstChoice;
                  band = useBand;
                  themeHasClock = has;
                  plainLock = nativeClock.drawn == 0;
                  boost = shadeChoice;
                  if (initTab) usingLive = liveTab;
                  if (still == null) usingLive = true;
                  if (trimmed == null) usingLive = false;
                  busy = false;
                  update();
                });
          } catch (Exception | OutOfMemoryError e) {
            ui.post(
                () -> {
                  if (isGone()) return;
                  busy = false;
                  if (uri != null) diagnostics.record(Diagnostics.Event.READ_ERROR);
                  if (scene == null && id != null && !Scene.BUILTIN.equals(id))
                    open(null, Scene.BUILTIN, true);
                  else
                    error(
                        e instanceof IOException
                            ? e.getMessage()
                            : "Could not read this theme. Choose a smaller, unlocked Kustom"
                                + " export.");
                });
          }
        });
  }

  void apply() {
    if (busy || scene == null || current() == null || waiting) return;
    if (usingLive) {
      Intent intent = new Intent(WallpaperManager.ACTION_CHANGE_LIVE_WALLPAPER);
      intent.putExtra(
          WallpaperManager.EXTRA_LIVE_WALLPAPER_COMPONENT,
          new ComponentName(this, PetalWallpaper.class));
      String id = LockLayout.select(scene.id, first(), tinted());
      Scene.state(this).edit().putString("pending", id).apply();
      waiting = true;
      update();
      try {
        startActivityForResult(intent, CHOOSE);
      } catch (Exception e) {
        Scene.state(this).edit().remove("pending").apply();
        waiting = false;
        diagnostics.record(Diagnostics.Event.PICKER_ERROR);
        error("This phone has no live wallpaper picker. Try Still image.");
      }
      return;
    }
    final Scene selected = scene;
    final boolean darken = boost;
    busy = true;
    stateMessage = null;
    update();
    worker.submit(
        () -> {
          Bitmap b = null;
          try {
            float sample = Math.min(1f, (float) Math.sqrt(4900000d / ((double) screenW * screenH)));
            b =
                Renderer.lock(
                    this, selected, Math.round(screenW * sample), Math.round(screenH * sample));
            if (darken) LockLayout.shade(new Canvas(b), b.getWidth(), b.getHeight());
            int result = Renderer.applyLock(this, b);
            if (result == 0) throw new IOException();
            ui.post(
                () -> {
                  if (!isGone()) {
                    busy = false;
                    diagnostics.record(Diagnostics.Event.STILL);
                    stateMessage =
                        "Applied to Lock only. Turn off KLCK Lock Screen if you see a second"
                            + " swipe.";
                    update();
                  }
                });
          } catch (Exception | OutOfMemoryError e) {
            ui.post(
                () -> {
                  if (!isGone()) {
                    busy = false;
                    diagnostics.record(Diagnostics.Event.APPLY_ERROR);
                    error(
                        "Android could not set the lock wallpaper. Check whether this device allows"
                            + " wallpaper changes.");
                  }
                });
          } finally {
            if (b != null) b.recycle();
          }
        });
  }

  void error(String message) {
    update();
    if (isGone()) return;
    new AlertDialog.Builder(this)
        .setTitle("Couldn’t complete that")
        .setMessage(message)
        .setPositiveButton("OK", null)
        .show();
  }

  void enlarge() {
    if (current() == null || busy) return;
    viewer = new Dialog(this, android.R.style.Theme_Material_NoActionBar_Fullscreen);
    zoom = new ArtworkView(this, true);
    homeView = false;
    refreshZoom();
    zoom.setOnClickListener(v -> viewer.dismiss());
    LinearLayout body = new LinearLayout(this);
    body.setOrientation(LinearLayout.VERTICAL);
    body.setBackgroundColor(0xff141116);
    body.setOnApplyWindowInsetsListener(
        (v, i) -> {
          v.setPadding(
              i.getSystemWindowInsetLeft(),
              i.getSystemWindowInsetTop(),
              i.getSystemWindowInsetRight(),
              i.getSystemWindowInsetBottom());
          return i;
        });
    body.addView(zoom, new LinearLayout.LayoutParams(MATCH, 0, 1));
    TextView note = text("", 13, 0xffeee2ef, false);
    note.setGravity(Gravity.CENTER);
    note.setPadding(dp(18), dp(8), dp(18), dp(8));
    body.addView(note, size(MATCH, WRAP));
    LinearLayout controls = row();
    controls.setPadding(dp(14), dp(4), dp(14), dp(14));
    TextView key = text("Lock", 14, ACCENT, true),
        home = text("Home", 14, ACCENT, true),
        close = text("Done", 14, Color.WHITE, true);
    boolean compare = usingLive && !first() && animated != null && Build.VERSION.SDK_INT >= 34;
    Runnable chooseView =
        () -> {
          button(key, homeView ? 0 : TINT, homeView ? Color.WHITE : ACCENT, 25, 0, null, 0, false);
          button(home, homeView ? TINT : 0, homeView ? ACCENT : Color.WHITE, 25, 0, null, 0, false);
          key.setSelected(!homeView);
          home.setSelected(homeView);
          note.setText(
              first()
                  ? "Live wallpaper only. Your phone can add its own status bar, date and"
                      + " fingerprint prompt."
                  : homeView
                      ? "Home only. If both screens share one wallpaper, the Lock layout stays on"
                          + " both."
                      : "Sample phone clock. Android chooses its style, buttons and position.");
          refreshZoom();
        };
    if (compare) {
      controls.addView(key, weight(dp(48)));
      controls.addView(home, weight(dp(48)));
      key.setOnClickListener(
          v -> {
            homeView = false;
            chooseView.run();
          });
      home.setOnClickListener(
          v -> {
            homeView = true;
            chooseView.run();
            ui.removeCallbacks(minute);
            ui.post(minute);
          });
    }
    chooseView.run();
    if (scene.thumbnail() != null) {
      sourceButton = text("Source", 14, Color.WHITE, true);
      button(sourceButton, 0, Color.WHITE, 24, 0, null, 0, false);
      sourceButton.setContentDescription("View original preset thumbnail");
      controls.addView(sourceButton, weight(dp(48)));
      final Dialog target = viewer;
      final Scene currentScene = scene;
      final TextView trigger = sourceButton;
      trigger.setOnClickListener(
          v -> {
            trigger.setEnabled(false);
            worker.submit(
                () -> {
                  Bitmap still = currentScene.reference();
                  ui.post(
                      () -> {
                        if (isGone() || viewer != target || !target.isShowing()) return;
                        trigger.setEnabled(true);
                        if (still == null) {
                          Toast.makeText(this, "No readable thumbnail.", Toast.LENGTH_SHORT).show();
                          return;
                        }
                        ImageView image = new ImageView(this);
                        image.setAdjustViewBounds(true);
                        image.setMaxHeight(
                            (int) (getResources().getDisplayMetrics().heightPixels * .55f));
                        image.setScaleType(ImageView.ScaleType.FIT_CENTER);
                        image.setImageBitmap(still);
                        image.setContentDescription("Static image embedded in the imported file");
                        new AlertDialog.Builder(this)
                            .setTitle("Original thumbnail")
                            .setMessage(
                                "A still image saved by the author. The live preview may differ.")
                            .setView(image)
                            .setPositiveButton("Back to Petal", null)
                            .show();
                      });
                });
          });
    }
    button(close, 0, Color.WHITE, 24, 0, null, 0, false);
    close.setOnClickListener(v -> viewer.dismiss());
    controls.addView(close, weight(dp(48)));
    body.addView(controls, size(MATCH, WRAP));
    viewer.setContentView(body);
    viewer.setOnDismissListener(
        v -> {
          sourceButton = null;
          zoom = null;
          homeView = false;
          viewer = null;
        });
    viewer.show();
    viewer.getWindow().setLayout(MATCH, MATCH);
  }

  void systemButtons() {
    // Optional shortcut into Settings. OEMs may not provide a lock-screen panel.
    Intent general = new Intent(android.provider.Settings.ACTION_SETTINGS);
    try {
      ComponentName settings = general.resolveActivity(getPackageManager());
      if (settings != null) {
        startActivity(
            new Intent("android.settings.LOCK_SCREEN_SETTINGS")
                .setPackage(settings.getPackageName()));
        return;
      }
    } catch (RuntimeException unavailable) {
    }
    try {
      startActivity(general);
      Toast.makeText(this, "Search Settings for Lock screen or Shortcuts", Toast.LENGTH_LONG)
          .show();
    } catch (RuntimeException unavailable) {
      Toast.makeText(this, "Open Settings and search for Lock screen", Toast.LENGTH_LONG).show();
    }
  }

  void explain() {
    String missing =
        scene == null || scene.notes.isEmpty()
            ? ""
            : "\n\nUnavailable or simplified in this file\n" + TextUtils.join(" · ", scene.notes);
    String msg =
        "Kustom presets\n"
            + "Import one unlocked KLCK, KLWP, KWGT, KOMP or KWCH file. The .zip suffix is"
            + " supported. Widgets, components and watch faces become wallpaper designs. Use Layout"
            + " to fit them. Formula Lab lists missing features.\n\n"
            + "First unlock\n"
            + "For one swipe, turn off Lock Screen in KLCK if it is active. Apply in Petal and use"
            + " your phone’s usual unlock. Swipe session is optional.\n\n"
            + "Theme clock on first lock\n"
            + "For KLCK this shows time without the theme date. Other formats keep both. Hide the"
            + " large phone clock in system settings first. The small Android time and date may"
            + " remain. Petal cannot change them.\n\n"
            + "Choose Lock screen or Home + Lock in Android. Home + Lock changes both screens. No"
            + " Swipe session is needed.\n\n"
            + "Phone clock\n"
            + "Turn this switch off to leave the main clock area for Android. Still image applies"
            + " only the artwork to Lock.\n\n"
            + "Shortcuts\n"
            + "Petal’s switches affect Swipe session only. To edit system shortcuts, look in your"
            + " phone’s lock screen customisation and choose None for each side if available.\n\n"
            + "Open presets only. Text in pictures and custom layouts may still overlap. Tap the"
            + " picture for a larger preview.\n\n"
            + "Read-only import\n"
            + "Petal saves edits separately. Your source file stays unchanged."
            + (scene == null || scene.sourceHash.isEmpty()
                ? ""
                : "\n\nSource SHA-256\n" + scene.sourceHash)
            + missing;
    AlertDialog.Builder b =
        new AlertDialog.Builder(this)
            .setTitle("How Petal works")
            .setNegativeButton("Phone settings", (d, w) -> systemButtons())
            .setMessage(msg)
            .setPositiveButton("Done", null);
    if (scene != null && !Scene.BUILTIN.equals(scene.id) && !busy && !waiting)
      b.setNeutralButton("Load Rose Paper", (d, w) -> open(null, Scene.BUILTIN, true));
    b.show();
  }

  final Runnable minute =
      new Runnable() {
        @Override
        public void run() {
          if (!busy && scene != null && usingLive && !waiting) {
            final Scene old = scene;
            final boolean alsoHome = homeView;
            final boolean refreshFirst = firstFrame != null;
            worker.submit(
                () -> {
                  try {
                    int w = 640, h = Math.min(2400, Math.round((float) w * screenH / screenW));
                    Bitmap fresh =
                        Renderer.frame(MainActivity.this, old, w, h, true, true).bitmap(w, h);
                    Bitmap freshFirst =
                        refreshFirst
                            ? Renderer.first(MainActivity.this, old, w, h, null).bitmap(w, h)
                            : null;
                    Bitmap freshHome =
                        alsoHome
                            ? Renderer.frame(MainActivity.this, old, w, h, true, false).bitmap(w, h)
                            : null;
                    ui.post(
                        () -> {
                          if (old == scene && !isGone()) {
                            trimmed = fresh;
                            if (freshFirst != null) firstFrame = freshFirst;
                            if (freshHome != null) animated = freshHome;
                            update();
                          }
                        });
                  } catch (Exception | OutOfMemoryError ignored) {
                  }
                });
          } else {
            art.invalidate();
            if (zoom != null) zoom.invalidate();
          }
          ui.postDelayed(this, 60050 - System.currentTimeMillis() % 60000);
        }
      };

  @Override
  protected void onResume() {
    super.onResume();
    ui.removeCallbacks(minute);
    ui.post(minute);
  }

  @Override
  protected void onPause() {
    ui.removeCallbacks(minute);
    super.onPause();
  }

  @Override
  protected void onDestroy() {
    if (center != null) center.dialog.dismiss();
    if (controls != null) controls.close();
    if (viewer != null) viewer.dismiss();
    if (options != null && options.dialog != null) options.dialog.dismiss();
    ui.removeCallbacksAndMessages(null);
    worker.shutdownNow();
    super.onDestroy();
  }
}
