package app.petal.wall;

import android.app.*;
import android.content.*;
import android.graphics.*;
import android.os.*;
import android.text.*;
import android.view.*;
import android.widget.*;
import java.util.*;
import org.json.*;

/** Two explicit local tools. Neither one starts an activity from the background. */
final class Workbench {
  final MainActivity a;
  final Scene scene;
  final Adapt plan;
  final LinearLayout list;
  final ScrollView scroll;
  AlertDialog dialog;
  int job;
  Switch torch;

  Workbench(MainActivity activity) {
    a = activity;
    scene = a.scene;
    plan = scene == null ? null : scene.plan;
    list = new LinearLayout(a);
    list.setOrientation(LinearLayout.VERTICAL);
    list.setPadding(a.dp(22), a.dp(4), a.dp(22), a.dp(10));
    scroll = new ScrollView(a);
    scroll.addView(list);
  }

  void add(View v, int h, int gap) {
    LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, h);
    p.topMargin = a.dp(gap);
    list.addView(v, p);
  }

  TextView words(String text, int size, boolean strong, int gap) {
    TextView v = a.text(text, size, strong ? MainActivity.INK : MainActivity.DIM, strong);
    v.setLineSpacing(a.dp(2), 1f);
    add(v, -2, gap);
    return v;
  }

  TextView tool(String text, boolean primary) {
    TextView v = a.text(text, 15, MainActivity.INK, true);
    a.button(
        v,
        primary ? MainActivity.ACCENT : MainActivity.TINT,
        primary ? Color.WHITE : MainActivity.ACCENT,
        25,
        0,
        null,
        0,
        false);
    add(v, a.dp(48), 10);
    return v;
  }

  Spinner menu(List<String> entries, int start) {
    Spinner sp = new Spinner(a);
    ArrayAdapter<String> data =
        new ArrayAdapter<>(a, android.R.layout.simple_spinner_item, entries);
    data.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
    sp.setAdapter(data);
    sp.setSelection(start);
    add(sp, a.dp(49), 0);
    return sp;
  }

  void show(String name) {
    dialog =
        new AlertDialog.Builder(a)
            .setTitle(name)
            .setView(scroll)
            .setNegativeButton("Close", null)
            .create();
    dialog.show();
  }

  void layout() {
    WidgetFit fit = new WidgetFit(scene);
    words(
        "This "
            + scene.kind.name()
            + " design sits on your wallpaper. Android still controls its own clock and shortcuts.",
        14,
        false,
        10);
    words("Position", 13, true, 16);
    Spinner pos = menu(Arrays.asList("Upper", "Centre", "Lower"), fit.placement);
    words("Width", 13, true, 10);
    Spinner width = menu(Arrays.asList("52%", "68%", "84%", "94%"), fit.size);
    words("Background", 13, true, 10);
    Spinner bg = menu(Arrays.asList(WidgetFit.COLORS), fit.backdrop);
    words(
        "Tall designs shrink to fit. Changes also update this preset if it is already live.",
        13,
        false,
        8);
    tool("Save layout", true)
        .setOnClickListener(
            v -> {
              fit.save(
                  scene,
                  width.getSelectedItemPosition(),
                  pos.getSelectedItemPosition(),
                  bg.getSelectedItemPosition());
              dialog.dismiss();
              a.open(null, scene.id, false);
            });
    show("Wallpaper layout");
  }

  void session() {
    words(
        "Swipe "
            + Adapt.label(plan.direction())
            + "  ·  "
            + plan.gestures
            + (plan.gestures == 1 ? " touch action" : " touch actions"),
        14,
        true,
        10);
    words(
        "Start a session, then press power to lock. On wake, swipe to continue. Android handles"
            + " authentication.",
        14,
        false,
        10);
    words(
        "Only works while Petal is in front. Back exits. For one system swipe, use the wallpaper"
            + " alone.",
        13,
        false,
        8);
    words("Gesture", 13, true, 18);
    List<String> dirs = Arrays.asList("AUTO", "TOP", "BOTTOM", "LEFT", "RIGHT");
    String key = "dir_" + scene.id;
    Spinner select =
        menu(
            Arrays.asList(
                "Auto · swipe " + Adapt.label(plan.direction()),
                "Swipe up",
                "Swipe down",
                "Swipe left",
                "Swipe right"),
            Math.max(0, dirs.indexOf(Scene.state(a).getString(key, "AUTO"))));
    words("Session shortcuts", 14, true, 12);
    words("Optional. Your phone’s lock screen buttons are separate.", 13, false, 4);
    for (String name : Shortcuts.NAMES) {
      Switch toggle = toggle(name, Shortcuts.enabled(a, name), name);
      if (Shortcuts.TORCH.equals(name)) torch = toggle;
      toggle.setOnCheckedChangeListener(
          (item, checked) -> {
            if (checked && Shortcuts.TORCH.equals(name) && !Shortcuts.permitted(a)) {
              item.setChecked(false);
              a.requestPermissions(
                  new String[] {android.Manifest.permission.CAMERA}, Shortcuts.PERMISSION);
              return;
            }
            Scene.state(a).edit().putBoolean(Shortcuts.key(name), checked).apply();
          });
    }
    words(
        "Torch needs Android’s camera permission. Petal uses it only to switch the light on and"
            + " off.",
        12,
        false,
        3);
    Switch feedback =
        toggle("Swipe feedback", Scene.state(a).getBoolean("gesture_feedback", true), null);
    feedback.setOnCheckedChangeListener(
        (item, value) -> Scene.state(a).edit().putBoolean("gesture_feedback", value).apply());
    TextView start = tool("Start session", true), demo = tool("Try gesture", false);
    View.OnClickListener listener =
        v -> {
          String direction = dirs.get(select.getSelectedItemPosition());
          Scene.state(a).edit().putString(key, direction).apply();
          dialog.dismiss();
          a.startActivity(
              new Intent(a, SwipeActivity.class)
                  .putExtra("scene", scene.id)
                  .putExtra("noDates", a.first())
                  .putExtra("direction", direction)
                  .putExtra("demo", v == demo));
        };
    start.setOnClickListener(listener);
    demo.setOnClickListener(listener);
    TextView androidSettings = words("Edit phone shortcuts  ↗", 14, true, 8);
    androidSettings.setMinHeight(a.dp(46));
    androidSettings.setGravity(Gravity.CENTER);
    androidSettings.setTextColor(MainActivity.ACCENT);
    androidSettings.setOnClickListener(v -> a.systemButtons());
    show("Swipe session");
  }

  Switch toggle(String label, boolean initial, String icon) {
    Switch t = new Switch(a);
    t.setText(label);
    a.styleSwitch(t);
    t.setTextColor(MainActivity.INK);
    t.setTextSize(15);
    if (icon != null) {
      t.setCompoundDrawables(new Glyph(icon, MainActivity.ACCENT, a.dp(20)), null, null, null);
      t.setCompoundDrawablePadding(a.dp(12));
    }
    t.setChecked(initial);
    add(t, a.dp(48), 0);
    return t;
  }

  void permissionResult() {
    if (torch == null || dialog == null || !dialog.isShowing()) return;
    boolean granted = Shortcuts.permitted(a);
    torch.setChecked(granted);
    if (!granted)
      Toast.makeText(a, "Torch is off. Other shortcuts still work.", Toast.LENGTH_SHORT).show();
  }

  void formulas() {
    words(plan.report(a.screenW, a.screenH), 13, false, 12);
    words("Text layer", 13, true, 16);
    if (plan.layers.isEmpty()) {
      words("There are no editable text layers in this file.", 14, false, 6);
      show("Formula Lab");
      return;
    }
    int start = 0;
    for (int i = 0; i < plan.layers.size(); i++)
      if (plan.originals.get(i).toLowerCase(Locale.ROOT).contains("df(h")) {
        start = i;
        break;
      }
    for (int i = 0; i < plan.layers.size(); i++)
      if (plan.layers.get(i).optString("internal_title").equals("Display clock")) start = i;
    Spinner select = menu(plan.titles, start);
    EditText expression = new EditText(a);
    expression.setTextSize(14);
    expression.setTypeface(Typeface.MONOSPACE);
    expression.setTextColor(MainActivity.INK);
    expression.setMinLines(2);
    expression.setMaxLines(5);
    expression.setInputType(
        InputType.TYPE_CLASS_TEXT
            | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS
            | InputType.TYPE_TEXT_FLAG_MULTI_LINE);
    expression.setGravity(Gravity.TOP);
    expression.setHint("Enter text or a $formula$");
    expression.setFilters(new InputFilter[] {new InputFilter.LengthFilter(4096)});
    add(expression, -2, 4);
    TextView result = words("", 15, true, 6);
    result.setTextIsSelectable(true);
    result.setBackground(a.round(MainActivity.TINT, 13, 0));
    result.setPadding(a.dp(12), a.dp(12), a.dp(12), a.dp(12));
    words(
        "Try $df(HH:mm)$, $bi(level)$% or $pt(height)$. Fonts and placement come from the chosen"
            + " layer. Save changes the local copy only.",
        13, false, 10);
    TextView save = tool("Save formula", true), reset = tool("Restore original", false);
    save.setEnabled(false);
    expression.addTextChangedListener(
        new TextWatcher() {
          @Override
          public void beforeTextChanged(CharSequence c, int start, int count, int after) {}

          @Override
          public void onTextChanged(CharSequence c, int start, int before, int count) {}

          @Override
          public void afterTextChanged(Editable field) {
            String value = field.toString();
            int ticket = ++job;
            save.setEnabled(false);
            save.setAlpha(.5f);
            result.setText("Checking…");
            a.ui.postDelayed(
                () -> {
                  if (job != ticket || a.isGone() || dialog == null || !dialog.isShowing()) return;
                  a.worker.submit(
                      () -> {
                        String label;
                        boolean ok = false;
                        try {
                          Scene test = Scene.load(a, scene.id);
                          Kode k = Renderer.frame(a, test, a.screenW, a.screenH, true).k;
                          k.local.clear();
                          test.notes.clear();
                          k.budget = 30000;
                          if ((value.chars().filter(i -> i == '$').count() & 1) != 0)
                            throw new IllegalArgumentException();
                          String output = k.expand(value);
                          ok = !output.isEmpty() && output.length() <= 2048;
                          label = ok ? output : "No value available";
                          if (!test.notes.isEmpty())
                            label += "\n" + TextUtils.join(", ", test.notes);
                        } catch (Exception | OutOfMemoryError e) {
                          label = "Check the formula, quotes and brackets.";
                        }
                        final String status = label;
                        final boolean valid = ok;
                        a.ui.post(
                            () -> {
                              if (job == ticket && dialog != null && dialog.isShowing()) {
                                result.setText(status);
                                save.setEnabled(valid);
                                save.setAlpha(valid ? 1f : .5f);
                              }
                            });
                      });
                },
                230);
          }
        });
    select.setOnItemSelectedListener(
        new AdapterView.OnItemSelectedListener() {
          public void onItemSelected(AdapterView<?> parent, View v, int index, long id) {
            expression.setText(plan.layers.get(index).optString("text_expression"));
          }

          public void onNothingSelected(AdapterView<?> p) {}
        });
    View.OnClickListener commit =
        v -> {
          int index = select.getSelectedItemPosition();
          try {
            plan.save(index, v == reset ? null : expression.getText().toString());
            dialog.dismiss();
            a.usingLive = true;

            a.open(null, scene.id, false);
          } catch (Exception e) {
            result.setText("Could not save this edit.");
          }
        };
    save.setOnClickListener(commit);
    reset.setOnClickListener(commit);
    show("Formula Lab");
    expression.setText(plan.layers.get(start).optString("text_expression"));
  }
}
