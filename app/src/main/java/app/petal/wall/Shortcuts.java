package app.petal.wall;

import android.Manifest;
import android.content.*;
import android.content.pm.PackageManager;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.drawable.*;
import android.hardware.camera2.*;
import android.provider.MediaStore;
import android.view.*;
import android.widget.*;

/** Local opt-ins only. No action or intent is read from an archive. */
final class Shortcuts extends LinearLayout {
  static final int PERMISSION = 64;
  static final String CAMERA = "Camera", HOME = "Home", TORCH = "Torch";
  static final String[] NAMES = {CAMERA, HOME, TORCH};
  final SwipeActivity a;
  ImageButton torch;
  String ownedLight;
  CameraManager cameras;
  boolean listening;

  static String key(String name) {
    return "session_button_" + name;
  }

  static boolean permitted(Context c) {
    return c.checkSelfPermission(Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED;
  }

  static boolean enabled(Context c, String name) {
    return Scene.state(c).getBoolean(key(name), false) && (!TORCH.equals(name) || permitted(c));
  }

  static Intent cameraIntent(boolean locked) {
    return new Intent(
            locked
                ? MediaStore.INTENT_ACTION_STILL_IMAGE_CAMERA_SECURE
                : MediaStore.INTENT_ACTION_STILL_IMAGE_CAMERA)
        .addFlags(Intent.FLAG_ACTIVITY_EXCLUDE_FROM_RECENTS);
  }

  int dp(int d) {
    return Math.round(d * getResources().getDisplayMetrics().density);
  }

  Shortcuts(SwipeActivity a) {
    super(a);
    this.a = a;
    setOrientation(HORIZONTAL);
    setGravity(Gravity.CENTER);
    for (String name : NAMES) {
      if (!enabled(a, name)) continue;
      ImageButton b = new ImageButton(a);
      b.setContentDescription(name);
      b.setScaleType(ImageView.ScaleType.CENTER);
      b.setPadding(0, 0, 0, 0);
      if (TORCH.equals(name)) torch = b;
      style(b, name, false);
      b.setOnClickListener(v -> activate(name));
      LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(dp(50), dp(50));
      params.leftMargin = params.rightMargin = dp(7);
      addView(b, params);
    }
    if (getChildCount() == 0) setVisibility(GONE);
  }

  void style(ImageButton b, String name, boolean active) {
    GradientDrawable circle = new GradientDrawable();
    circle.setShape(GradientDrawable.OVAL);
    circle.setColor(active ? 0xffffebba : 0xe01c1820);
    circle.setStroke(dp(1), active ? Color.WHITE : 0x56ffffff);
    b.setBackground(new RippleDrawable(ColorStateList.valueOf(0x59ffffff), circle, null));
    b.setImageDrawable(new Glyph(name, active ? 0xff2e1d19 : Color.WHITE, dp(23)));
    b.setSelected(active);
    b.setContentDescription(
        name.equals(TORCH) ? active ? "Turn torch off" : "Turn torch on" : name);
  }

  void say(String text) {
    Toast.makeText(a, text, Toast.LENGTH_SHORT).show();
  }

  void activate(String name) {
    if (a.awaiting || !a.resumed || a.view.committing || a.isFinishing() || !enabled(a, name))
      return;
    if (a.demo) {
      say(name + " · preview only");
      return;
    }
    switch (name) {
      case HOME:
        a.request(true);
        break;
      case CAMERA:
        try {
          off();
          a.startActivity(
              cameraIntent(a.keyguard.isKeyguardLocked() || a.keyguard.isDeviceLocked()));
        } catch (RuntimeException e) {
          say("Camera unavailable. Unlock to use your camera app.");
        }
        break;
      case TORCH:
        if (ownedLight != null) {
          off();
          return;
        }
        try {
          if (cameras != null) {
            for (String id : cameras.getCameraIdList()) {
              CameraCharacteristics data = cameras.getCameraCharacteristics(id);
              if (Boolean.TRUE.equals(data.get(CameraCharacteristics.FLASH_INFO_AVAILABLE))
                  && Integer.valueOf(CameraCharacteristics.LENS_FACING_BACK)
                      .equals(data.get(CameraCharacteristics.LENS_FACING))) {
                cameras.setTorchMode(id, true);
                ownedLight = id;
                style(torch, TORCH, true);
                return;
              }
            }
          }
        } catch (CameraAccessException | RuntimeException unavailable) {
        }
        say("Torch unavailable. Check camera access or try again.");
        break;
    }
  }

  final CameraManager.TorchCallback callback =
      new CameraManager.TorchCallback() {
        @Override
        public void onTorchModeChanged(String id, boolean on) {
          if (id.equals(ownedLight) && !on) clear();
        }

        @Override
        public void onTorchModeUnavailable(String id) {
          if (id.equals(ownedLight)) clear();
        }
      };

  void resume() {
    if (torch == null || a.demo || listening) return;
    torch.setVisibility(enabled(a, TORCH) ? VISIBLE : GONE);
    if (!enabled(a, TORCH)) return;
    try {
      cameras = a.getSystemService(CameraManager.class);
      if (cameras != null) {
        cameras.registerTorchCallback(callback, a.main);
        listening = true;
      }
    } catch (RuntimeException unavailable) {
    }
  }

  void clear() {
    ownedLight = null;
    if (torch != null) style(torch, TORCH, false);
  }

  void off() {
    if (ownedLight == null) return;
    try {
      cameras.setTorchMode(ownedLight, false);
    } catch (CameraAccessException | RuntimeException inaccessible) {
      say("Check torch in Quick Settings.");
    }
    clear();
  }

  void pause() {
    off();
    if (listening) {
      try {
        cameras.unregisterTorchCallback(callback);
      } catch (RuntimeException ignored) {
      }
      listening = false;
    }
  }
}
