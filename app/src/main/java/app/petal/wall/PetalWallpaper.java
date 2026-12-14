package app.petal.wall;

import android.annotation.TargetApi;
import android.app.WallpaperColors;
import android.app.wallpaper.WallpaperDescription;
import android.content.*;
import android.graphics.*;
import android.os.*;
import android.service.wallpaper.WallpaperService;
import android.view.SurfaceHolder;

/** No activity over keyguard. This is a surface owned and composited by Android. */
public final class PetalWallpaper extends WallpaperService {
  @Override
  public Engine onCreateEngine() {
    return Build.VERSION.SDK_INT >= 36 ? new Android16Engine(null) : new ArtEngine(null);
  }

  @Override
  @TargetApi(36)
  public Engine onCreateEngine(WallpaperDescription description) {
    return new Android16Engine(description == null ? null : description.getId());
  }

  @TargetApi(36)
  final class Android16Engine extends ArtEngine {
    Android16Engine(String id) {
      super(id);
    }

    @Override
    public WallpaperDescription onApplyWallpaper(int which) {
      String id = choice();
      Scene.commitLive(PetalWallpaper.this, id, which);
      return new WallpaperDescription.Builder().setId(id).build();
    }
  }

  class ArtEngine extends Engine implements SharedPreferences.OnSharedPreferenceChangeListener {
    final HandlerThread thread = new HandlerThread("Petal paint");
    final String persisted;
    final Handler ui = new Handler(Looper.getMainLooper());
    Handler painter;
    volatile boolean visible, ready, gone, preview;
    volatile String previewId;
    volatile int destination;
    volatile long layoutVersion;
    volatile WallpaperColors colors;
    volatile SurfaceHolder surface;
    Scene scene;
    volatile boolean force;
    boolean seconds;
    boolean monitoring;
    final BroadcastReceiver changes =
        new BroadcastReceiver() {
          private int lastLevel = -1, lastStatus = -1;

          @Override
          public void onReceive(Context c, Intent i) {
            if (!visible || gone) return;
            if (Intent.ACTION_BATTERY_CHANGED.equals(i.getAction())) {
              int level = i.getIntExtra(BatteryManager.EXTRA_LEVEL, -1);
              int status = i.getIntExtra(BatteryManager.EXTRA_STATUS, -1);
              if (lastLevel == level && lastStatus == status) return;
              lastLevel = level;
              lastStatus = status;
              if (isInitialStickyBroadcast()) return;
            }
            refresh();
          }
        };

    void monitor(boolean enabled) {
      if (monitoring == enabled) return;
      try {
        if (enabled) {
          IntentFilter f = new IntentFilter(Intent.ACTION_TIME_CHANGED);
          f.addAction(Intent.ACTION_TIMEZONE_CHANGED);
          f.addAction(Intent.ACTION_DATE_CHANGED);
          f.addAction(Intent.ACTION_BATTERY_CHANGED);
          if (Build.VERSION.SDK_INT >= 33)
            registerReceiver(changes, f, Context.RECEIVER_NOT_EXPORTED);
          else registerReceiver(changes, f);
        } else unregisterReceiver(changes);
        monitoring = enabled;
      } catch (RuntimeException ignored) {
        /* The regular wake and timer updates still run. */
      }
    }

    ArtEngine(String id) {
      persisted = Scene.validVariant(id) ? id : null;
    }

    @Override
    public void onCreate(SurfaceHolder holder) {
      super.onCreate(holder);
      thread.start();
      painter = new Handler(thread.getLooper());
      setTouchEventsEnabled(false);
      preview = isPreview();
      if (Build.VERSION.SDK_INT >= 34) destination = getWallpaperFlags();
      if (preview) previewId = Scene.state(PetalWallpaper.this).getString("pending", null);
      Scene.state(PetalWallpaper.this).registerOnSharedPreferenceChangeListener(this);
    }

    String choice() {
      if (preview && Scene.validVariant(previewId)) return previewId;
      if (persisted != null) return persisted;
      return Scene.active(PetalWallpaper.this);
    }

    @Override
    public void onSharedPreferenceChanged(SharedPreferences p, String key) {
      if (key != null && (key.startsWith("formula_") || key.startsWith("fit_"))) {
        force = true;
        refresh();
      }
      if (!preview && "active".equals(key) && persisted == null) refresh();
    }

    @Override
    @TargetApi(34)
    public void onWallpaperFlagsChanged(int which) {
      destination = which;
      layoutVersion++;
      colors = null;
      refresh();
    }

    @Override
    public void onVisibilityChanged(boolean state) {
      visible = state;
      monitor(state);
      if (state && Build.VERSION.SDK_INT >= 34 && getWallpaperFlags() != destination) {
        onWallpaperFlagsChanged(getWallpaperFlags());
      }
      if (state) refresh();
      else if (painter != null) painter.removeCallbacks(drawFrame);
    }

    @Override
    public void onSurfaceCreated(SurfaceHolder h) {
      surface = h;
      ready = true;
      refresh();
    }

    @Override
    public void onSurfaceChanged(SurfaceHolder h, int f, int w, int height) {
      surface = h;
      ready = true;
      refresh();
    }

    @Override
    public void onSurfaceRedrawNeeded(SurfaceHolder h) {
      refresh();
    }

    @Override
    public void onSurfaceDestroyed(SurfaceHolder h) {
      ready = false;
      surface = null;
      if (painter != null) painter.removeCallbacks(drawFrame);
    }

    void refresh() {
      if (painter == null || gone || !ready) return;
      painter.removeCallbacks(drawFrame);
      painter.post(drawFrame);
    }

    Renderer layout(String variant, Scene source, int w, int h) {
      if (LockLayout.custom(variant))
        return Renderer.first(PetalWallpaper.this, source, w, h, null);
      return Renderer.frame(
          PetalWallpaper.this,
          source,
          w,
          h,
          true,
          LockLayout.reserve(variant, destination, preview));
    }

    void tint(String variant, Canvas c) {
      if (variant.startsWith(LockLayout.FIRST_BAND))
        LockLayout.topBand(c, c.getWidth(), c.getHeight());
      else if (variant.startsWith(LockLayout.SHADE)
          && LockLayout.reserve(variant, destination, preview))
        LockLayout.shade(c, c.getWidth(), c.getHeight());
    }

    final Runnable drawFrame =
        new Runnable() {
          @Override
          public void run() {
            painter.removeCallbacks(this);
            SurfaceHolder target = surface;
            if (gone || !ready || target == null) return;
            long requested = layoutVersion;
            try {
              String variant = choice(), id = Scene.fileId(variant);
              if (force || scene == null || !id.equals(scene.id)) {
                force = false;
                scene = Scene.load(PetalWallpaper.this, id);
                seconds = scene.plan.seconds;
                colors = null;
              }
              if (gone || !ready || target != surface) return;
              Rect bounds = target.getSurfaceFrame();
              if (bounds.width() < 1 || bounds.height() < 1) return;
              Renderer frame = layout(variant, scene, bounds.width(), bounds.height());
              if (requested != layoutVersion || gone || !ready || surface != target) return;
              Canvas canvas = null;
              try {
                canvas = target.lockCanvas();
                if (canvas != null) {
                  frame.paint(canvas, canvas.getWidth(), canvas.getHeight());
                  tint(variant, canvas);
                }
              } finally {
                if (canvas != null) target.unlockCanvasAndPost(canvas);
              }
              if (colors == null) {
                Bitmap small = frame.bitmap(90, Math.max(1, frame.height / 8));
                tint(variant, new Canvas(small));
                if (requested != layoutVersion) {
                  small.recycle();
                  return;
                }
                colors = WallpaperColors.fromBitmap(small);
                small.recycle();
                ui.post(
                    () -> {
                      if (!gone) notifyColorsChanged();
                    });
              }
            } catch (Exception | OutOfMemoryError e) {
              if (!gone && ready && visible) painter.postDelayed(this, 15000);
              return;
            }
            if (!gone && ready && visible) {
              long step = seconds ? 1000 : 60000;
              if (requested != layoutVersion) return;
              painter.postDelayed(this, step - System.currentTimeMillis() % step + 60);
            }
          }
        };

    @Override
    public WallpaperColors onComputeColors() {
      return colors;
    }

    @Override
    public void onDestroy() {
      gone = true;
      monitor(false);
      ready = false;
      Scene.state(PetalWallpaper.this).unregisterOnSharedPreferenceChangeListener(this);
      if (painter != null) painter.removeCallbacksAndMessages(null);
      thread.quitSafely();
      super.onDestroy();
    }
  }
}
