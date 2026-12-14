package app.petal.wall;

import android.animation.*;
import android.app.*;
import android.content.*;
import android.graphics.*;
import android.os.*;
import android.view.*;
import android.view.animation.DecelerateInterpolator;
import android.widget.FrameLayout;
import android.widget.Toast;
import java.util.concurrent.*;

/** Explicit foreground session. Only Android may authenticate and dismiss its keyguard. */
public final class SwipeActivity extends Activity {
  final ExecutorService worker = Executors.newSingleThreadExecutor();
  final Handler main = new Handler(Looper.getMainLooper());
  SessionView view;
  Shortcuts shortcuts;
  int bottomGap;
  boolean buzz;
  boolean demo, resumed, awaiting;
  Scene scene;
  Motion motion;
  KeyguardManager keyguard;
  String dir, id;
  int version;
  final Runnable tick = () -> drawNewFrame();

  @Override
  protected void onCreate(Bundle saved) {
    super.onCreate(saved);
    demo = getIntent().getBooleanExtra("demo", false);
    dir = getIntent().getStringExtra("direction");
    id = getIntent().getStringExtra("scene");
    if (!Scene.isId(id)) {
      finish();
      return;
    }
    keyguard = getSystemService(KeyguardManager.class);
    if (!demo) setShowWhenLocked(true);
    buzz = Scene.state(this).getBoolean("gesture_feedback", true);
    Window window = getWindow();
    window.addFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN);
    if (Build.VERSION.SDK_INT >= 30) window.setDecorFitsSystemWindows(false);
    if (Build.VERSION.SDK_INT >= 29) window.setNavigationBarContrastEnforced(false);
    view = new SessionView(this);
    FrameLayout container = new FrameLayout(this);
    container.addView(view, new FrameLayout.LayoutParams(-1, -1));
    shortcuts = new Shortcuts(this);
    FrameLayout.LayoutParams dock =
        new FrameLayout.LayoutParams(-2, -2, Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);
    bottomGap = dock.bottomMargin = shortcuts.dp(25);
    container.addView(shortcuts, dock);
    container.setOnApplyWindowInsetsListener(
        (v, i) -> {
          int gesture =
              Build.VERSION.SDK_INT >= 30
                  ? i.getInsetsIgnoringVisibility(WindowInsets.Type.navigationBars()).bottom
                  : i.getStableInsetBottom();
          int margin = Math.max(shortcuts.dp(25), gesture + shortcuts.dp(6));
          if (bottomGap != margin) {
            bottomGap = dock.bottomMargin = margin;
            shortcuts.setLayoutParams(dock);
            view.invalidate();
          }
          return i;
        });
    setContentView(container);
    fullscreen();
    if (!keyguard.isKeyguardLocked())
      Toast.makeText(
              this,
              demo
                  ? "Try the gesture • Back to close"
                  : "Press power to lock while this screen is open",
              Toast.LENGTH_SHORT)
          .show();
  }

  void fullscreen() {
    if (isFinishing() || isDestroyed() || awaiting) return;
    Window w = getWindow();
    if (Build.VERSION.SDK_INT >= 30) {
      WindowInsetsController controller = w.getInsetsController();
      if (controller != null) {
        controller.setSystemBarsBehavior(
            WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE);
        controller.hide(WindowInsets.Type.systemBars());
      }
    } else {
      w.getDecorView()
          .setSystemUiVisibility(
              View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                  | View.SYSTEM_UI_FLAG_FULLSCREEN
                  | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                  | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                  | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                  | View.SYSTEM_UI_FLAG_LAYOUT_STABLE);
    }
  }

  @Override
  public void onWindowFocusChanged(boolean focus) {
    super.onWindowFocusChanged(focus);
    if (focus && resumed) fullscreen();
  }

  @Override
  protected void onResume() {
    super.onResume();
    resumed = true;
    if (view != null) {
      fullscreen();
      shortcuts.resume();
      view.reset();
      view.post(this::fullscreen);
      drawNewFrame();
    }
  }

  @Override
  protected void onPause() {
    resumed = false;
    if (shortcuts != null) shortcuts.pause();
    version++;
    main.removeCallbacks(tick);
    if (view != null) view.reset();
    super.onPause();
  }

  @Override
  protected void onDestroy() {
    main.removeCallbacksAndMessages(null);
    worker.shutdownNow();
    super.onDestroy();
  }

  void drawNewFrame() {
    main.removeCallbacks(tick);
    if (!resumed || view == null || view.getWidth() < 2 || view.getHeight() < 2) return;
    int job = ++version, w = view.getWidth(), h = view.getHeight();
    worker.submit(
        () -> {
          try {
            if (scene == null) {
              scene = Scene.load(this, id);
              motion = new Motion(scene, dir);
            }
            Renderer r =
                getIntent().getBooleanExtra("noDates", false)
                    ? Renderer.first(this, scene, w, h, motion)
                    : Renderer.create(this, scene, w, h, true, false, motion);
            if (r.drawn == 0) throw new IllegalArgumentException();
            main.post(
                () -> {
                  if (job != version || isDestroyed() || !resumed) return;
                  view.frame = r;
                  view.setContentDescription(
                      "Swipe " + Adapt.label(motion.preferred) + " to continue");
                  view.invalidate();
                  long interval = scene.plan.seconds ? 1000 : 60000;
                  main.postDelayed(tick, interval - System.currentTimeMillis() % interval + 35);
                });
          } catch (Exception | OutOfMemoryError e) {
            main.post(
                () -> {
                  if (!isDestroyed()) {
                    Toast.makeText(this, "Could not render this session", Toast.LENGTH_SHORT)
                        .show();
                    finish();
                  }
                });
          }
        });
  }

  void request() {
    request(false);
  }

  void request(boolean home) {
    if (awaiting || !resumed || isFinishing()) return;
    if (demo) {
      finish();
      return;
    }
    if (!keyguard.isKeyguardLocked() && !keyguard.isDeviceLocked()) {
      leave(home);
      return;
    }
    awaiting = true;
    try {
      keyguard.requestDismissKeyguard(
          this,
          new KeyguardManager.KeyguardDismissCallback() {
            @Override
            public void onDismissSucceeded() {
              leave(home);
            }

            @Override
            public void onDismissCancelled() {
              awaiting = false;
              if (!isDestroyed()) {
                view.reset();
                if (resumed) fullscreen();
              }
            }

            @Override
            public void onDismissError() {
              systemLock();
            }
          });
    } catch (RuntimeException e) {
      systemLock();
    }
  }

  void systemLock() {
    awaiting = false;
    if (isFinishing() || isDestroyed()) return;
    setShowWhenLocked(false);
    finish();
  }

  void leave(boolean home) {
    if (isFinishing() || isDestroyed()) return;
    awaiting = false;
    setShowWhenLocked(false);
    if (home && !keyguard.isDeviceLocked()) {
      try {
        startActivity(
            new Intent(Intent.ACTION_MAIN)
                .addCategory(Intent.CATEGORY_HOME)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
      } catch (RuntimeException ignored) {
        moveTaskToBack(true);
      }
    } else moveTaskToBack(true);
    finish();
  }

  final class SessionView extends View {
    Renderer frame;
    float sx, sy, previousX, previousY;
    long start, lastTap;
    boolean moved, committing, ticked;
    ValueAnimator anim;
    final Paint label = Renderer.brush();
    final float slop;

    SessionView(Context c) {
      super(c);
      setClickable(true);
      setFocusable(true);
      slop = ViewConfiguration.get(c).getScaledTouchSlop();
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
      if (resumed) drawNewFrame();
    }

    void reset() {
      if (anim != null) {
        anim.removeAllListeners();
        anim.cancel();
        anim = null;
      }
      moved = committing = ticked = false;
      if (shortcuts != null) shortcuts.setAlpha(1);
      if (frame != null) {
        motion.direction = motion.preferred;
        motion.progress = 0;
      }
      invalidate();
    }

    @Override
    protected void onDraw(Canvas c) {
      if (frame == null) {
        c.drawColor(0xff221828);
        return;
      }
      motion.dock =
          shortcuts.getVisibility() == VISIBLE
              ? (bottomGap + shortcuts.dp(64)) * frame.height / (float) Math.max(1, getHeight())
              : 0;
      shortcuts.setAlpha(1 - motion.progress);
      frame.paint(c, getWidth(), getHeight());
      if (motion.zones.isEmpty()) {
        float factor = getWidth() / 720f;
        c.save();
        c.scale(factor, factor);
        String hint = "Swipe " + Adapt.label(motion.preferred);
        float y = frame.height - Math.max(105, motion.dock + 32) - motion.progress * 70;
        label.setTextAlign(Paint.Align.CENTER);
        label.setTextSize(25);
        label.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        label.setColor(Color.BLACK);
        label.setAlpha((int) (153 * (1 - motion.progress)));
        c.drawRoundRect(250, y - 32, 470, y + 32, 32, 32, label);
        label.setColor(Color.WHITE);
        label.setAlpha((int) (255 * (1 - motion.progress)));
        c.drawText(hint, 360, y + 9, label);
        c.restore();
      }
    }

    void settle(boolean success) {
      if (committing) return;
      if (anim != null) {
        anim.removeAllListeners();
        anim.cancel();
      }
      committing = success;
      anim = ValueAnimator.ofFloat(motion.progress, success ? 1 : 0);
      anim.setDuration(success ? 140 : 190);
      anim.setInterpolator(new DecelerateInterpolator());
      anim.addUpdateListener(
          a -> {
            motion.progress = (float) a.getAnimatedValue();
            invalidate();
          });
      anim.addListener(
          new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator a) {
              if (success) request();
              else reset();
            }
          });
      anim.start();
    }

    @Override
    public boolean performClick() {
      super.performClick();
      if (frame != null && !awaiting) settle(true);
      return true;
    }

    @Override
    public boolean onTouchEvent(MotionEvent e) {
      if (frame == null || committing || awaiting) return true;
      float x = e.getX(), y = e.getY(), dx = x - sx, dy = y - sy;
      switch (e.getActionMasked()) {
        case MotionEvent.ACTION_DOWN:
          reset();
          start = e.getEventTime();
          sx = x;
          sy = y;
          break;
        case MotionEvent.ACTION_MOVE:
          if (Math.hypot(dx, dy) > slop) moved = true;
          if (moved) {
            float progress = motion.drag(dx, dy, getWidth(), getHeight());
            if (progress >= .78f && !ticked) {
              ticked = true;
              if (buzz) performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
            } else if (progress < .55f) ticked = false;
            invalidate();
          }
          break;
        case MotionEvent.ACTION_CANCEL:
          reset();
          break;
        case MotionEvent.ACTION_UP:
          long dt = Math.max(1, e.getEventTime() - start);
          if (moved || Math.hypot(dx, dy) > slop) {
            float progress = motion.drag(dx, dy, getWidth(), getHeight());
            settle(progress >= .78f || (progress >= .42f && dt < 260));
          } else {
            float ax = x * 720 / getWidth(), ay = y * frame.height / getHeight();
            boolean two =
                lastTap > 0
                    && e.getEventTime() - lastTap < ViewConfiguration.getDoubleTapTimeout()
                    && Math.hypot(x - previousX, y - previousY) < slop * 4;
            boolean accepted =
                motion.responds("SINGLE_TAP", ax, ay)
                    || (two && motion.responds("DOUBLE_TAP", ax, ay))
                    || (dt >= ViewConfiguration.getLongPressTimeout()
                        && motion.responds("LONG_PRESS", ax, ay));
            lastTap = e.getEventTime();
            previousX = x;
            previousY = y;
            if (accepted) performClick();
            else reset();
          }
          break;
        default:
          break;
      }
      return true;
    }
  }
}
