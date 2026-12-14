package app.petal.wall;

import android.content.*;
import android.content.pm.PackageManager;
import android.os.IBinder;
import android.widget.*;
import java.util.*;
import rikka.shizuku.Shizuku;

/** All Shizuku calls originate with an explicit tap on this panel. */
final class SystemControls implements ServiceConnection {
  final MainActivity a;
  final Workbench sheet;
  final Spinner[] choices = new Spinner[3];
  final TextView connect, apply, restore, status;
  final Shizuku.UserServiceArgs args;
  final Shizuku.OnRequestPermissionResultListener callback;
  final Runnable timeout;
  private IBinder connected;
  private boolean closed, binding, working, listening;

  SystemControls(MainActivity activity) {
    a = activity;
    sheet = new Workbench(a);
    args =
        new Shizuku.UserServiceArgs(new ComponentName(a, PetalSettingsService.class))
            .daemon(false)
            .processNameSuffix("appearance")
            .version(6);
    callback =
        (code, result) -> {
          if (code == 323 && !closed) {
            if (result == PackageManager.PERMISSION_GRANTED) connect();
            else message("Permission declined. Themes still work.");
          }
        };
    timeout =
        () -> {
          if (binding && connected == null && !closed) {
            disconnect();
            message("Connection timed out. Check Shizuku and try again.");
          }
        };
    sheet.words(
        "Optional phone settings. These affect other apps too. Some phones ignore clock seconds."
            + " Presets cannot change these settings.",
        14,
        false,
        8);
    connect = sheet.tool("Connect Shizuku", true);
    connect.setOnClickListener(v -> connect());
    status =
        sheet.words(
            "Use an authorised Shizuku session in ADB mode on the owner profile. Petal only"
                + " requests access when you connect.",
            13,
            false,
            10);
    for (int i = 0; i < 3; i++) {
      sheet.words(Appearance.LABELS[i], 13, true, 12);
      choices[i] =
          sheet.menu(
              i == 2
                  ? Arrays.asList("Leave unchanged", "0.5×", "1×", "1.5×")
                  : Arrays.asList("Leave unchanged", "Off", "On"),
              0);
    }
    apply = sheet.tool("Apply selected settings", true);
    restore = sheet.tool("Restore saved settings", false);
    apply.setOnClickListener(v -> change(false));
    restore.setOnClickListener(v -> change(true));
    sheet.words(
        "Restore before clearing Petal data or uninstalling. Restore skips values changed outside"
            + " Petal.",
        13,
        false,
        12);
    sheet.words("Prefer ADB on your computer?", 14, true, 16);
    sheet.words(
        "The Petal pack includes tools/petal-adb.py. Start with python3 tools/petal-adb.py status"
            + " on an already authorised connection. Use the same tool to restore ADB changes.",
        13,
        false,
        6);
    update();
    sheet.show("System controls");
    sheet.dialog.setOnDismissListener(d -> close());
  }

  void message(String s) {
    if (!closed) {
      status.setText(s);
      update();
    }
  }

  void update() {
    boolean ready = connected != null;
    connect.setText(ready ? "Shizuku connected" : binding ? "Connecting…" : "Connect Shizuku");
    connect.setEnabled(!working && !binding && !ready);
    apply.setEnabled(ready && !working);
    restore.setEnabled(ready && !working);
    for (Spinner sp : choices) sp.setEnabled(!working);
    for (TextView v : new TextView[] {apply, restore}) v.setAlpha(v.isEnabled() ? 1f : .5f);
  }

  void connect() {
    if (closed || binding || connected != null) return;
    try {
      if (android.os.Process.myUid() >= 100000 || !Shizuku.pingBinder()) {
        message(
            "No Shizuku connection. Start Shizuku in ADB mode on the owner profile, then retry.");
        return;
      }
      if (Shizuku.checkSelfPermission() != PackageManager.PERMISSION_GRANTED) {
        if (!listening) {
          Shizuku.addRequestPermissionResultListener(callback);
          listening = true;
        }
        message("Allow Petal in Shizuku to enable the controls.");
        Shizuku.requestPermission(323);
        return;
      }
      if (Shizuku.getUid() != 2000) {
        message("Only Shizuku in ADB mode is supported.");
        return;
      }
      binding = true;
      update();
      a.ui.postDelayed(timeout, 10000);
      Shizuku.bindUserService(args, this);
    } catch (RuntimeException e) {
      disconnect();
      message("Shizuku unavailable. Check its permission and retry.");
    }
  }

  @Override
  public void onServiceConnected(ComponentName name, IBinder service) {
    if (closed || !binding) return;
    a.ui.removeCallbacks(timeout);
    connected = service;
    message("Ready. Choose the settings you want to change, then tap Apply.");
  }

  @Override
  public void onServiceDisconnected(ComponentName name) {
    connected = null;
    binding = false;
    message("Disconnected. Reconnect to apply or restore.");
  }

  void change(boolean undo) {
    if (closed || working || connected == null) return;
    int[] selected = new int[choices.length];
    for (int i = 0; i < choices.length; i++) selected[i] = choices[i].getSelectedItemPosition() - 1;
    if (!undo && Arrays.equals(selected, new int[] {-1, -1, -1})) {
      message("Choose at least one change.");
      return;
    }
    Appearance settings =
        new Appearance(
            a.getSharedPreferences("appearance", Context.MODE_PRIVATE),
            new PetalSettingsService.Remote(connected));
    working = true;
    sheet.dialog.setCancelable(false);
    sheet.dialog.getButton(android.app.AlertDialog.BUTTON_NEGATIVE).setEnabled(false);
    message("Checking settings…");
    a.worker.execute(
        () -> {
          StringBuilder results = new StringBuilder();
          for (int i = 0; i < selected.length && !Thread.currentThread().isInterrupted(); i++) {
            if (!undo && selected[i] < 0) continue;
            try {
              String s = undo ? settings.restore(i) : settings.apply(i, selected[i]);
              if (!s.isEmpty()) results.append(s).append("\n");
            } catch (Exception e) {
              results
                  .append(Appearance.LABELS[i])
                  .append(" could not be verified. Check Shizuku and use Restore.\n");
            }
          }
          a.ui.post(
              () -> {
                if (closed || a.isGone()) return;
                working = false;
                sheet.dialog.setCancelable(true);
                sheet.dialog.getButton(android.app.AlertDialog.BUTTON_NEGATIVE).setEnabled(true);
                for (Spinner sp : choices) sp.setSelection(0);
                message(
                    results.length() == 0
                        ? "No saved settings to restore."
                        : results.toString().trim());
                sheet.scroll.smoothScrollTo(0, 0);
              });
        });
  }

  private void disconnect() {
    a.ui.removeCallbacks(timeout);
    boolean unbind = binding;
    binding = false;
    connected = null;
    if (unbind)
      try {
        Shizuku.unbindUserService(args, this, true);
      } catch (RuntimeException ignored) {
      }
  }

  void close() {
    if (closed) return;
    closed = true;
    if (listening) Shizuku.removeRequestPermissionResultListener(callback);
    disconnect();
    if (sheet.dialog.isShowing()) sheet.dialog.dismiss();
  }
}
