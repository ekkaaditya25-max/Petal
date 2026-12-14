package app.petal.wall;

import static org.junit.Assert.*;

import android.app.*;
import android.graphics.*;
import java.io.*;
import org.junit.*;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.annotation.*;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 36, qualifiers = "w412dp-h915dp-xxhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class PetalTest {
  @Before
  public void sampleModel() {
    org.robolectric.shadows.ShadowBuild.setManufacturer("Nothing");
    org.robolectric.shadows.ShadowBuild.setModel("Phone (3a) Lite");
    Shadows.shadowOf(
            RuntimeEnvironment.getApplication().getSystemService(android.os.BatteryManager.class))
        .setIntProperty(android.os.BatteryManager.BATTERY_PROPERTY_CAPACITY, 28);
  }

  @Test
  public void archive() throws Exception {
    Application app = RuntimeEnvironment.getApplication();
    Scene s = Scene.add(app, new FileInputStream("app/src/main/assets/rose.klck"));
    assertEquals("Rose Paper V2", s.title);
    assertEquals(1254, s.image("Garden.png").getWidth());
    assertNotNull(s.font("GardenText.ttf"));
    Kode k =
        new Kode(s, 1596, 48, false, false, new java.util.GregorianCalendar(2026, 11, 13, 11, 13));
    for (org.json.JSONObject layer : Scene.children(s.root))
      if (layer.optString("internal_title").startsWith("Calendar"))
        assertEquals(
            "12月13日周日 · 丙午年冬月初五", k.get(Scene.children(layer).get(1), "text_expression", ""));
  }

  void save(Bitmap b, String name) throws Exception {
    try (FileOutputStream out = new FileOutputStream("out/" + name + ".png")) {
      assertTrue(b.compress(Bitmap.CompressFormat.PNG, 100, out));
    }
  }

  @Test
  public void renderWallpaper() throws Exception {
    Application app = RuntimeEnvironment.getApplication();
    Scene s = Scene.add(app, new FileInputStream("app/src/main/assets/rose.klck"));
    Renderer live =
        new Renderer(
            s, 1596, true, 48, false, false, new java.util.GregorianCalendar(2026, 11, 13, 11, 13));
    System.out.println("Live " + live.drawn + " " + s.notes);
    assertTrue(live.hasClock);
    save(live.bitmap(720, 1596), "render");
    Renderer art = Renderer.frame(app, s, 720, 1596, false);
    assertFalse(art.hasClock);
    assertEquals(2, art.drawn);
    Bitmap wall = art.bitmap(720, 1596);
    save(wall, "lock");
    assertEquals(0xfff5f5f5, wall.getPixel(360, 100));
    org.robolectric.shadows.ShadowWallpaperManager wm =
        org.robolectric.Shadows.shadowOf(android.app.WallpaperManager.getInstance(app));
    wm.setIsWallpaperSupported(true);
    wm.setIsSetWallpaperAllowed(true);
    Renderer.applyLock(app, wall);
    assertNotNull(wm.getBitmap(android.app.WallpaperManager.FLAG_LOCK));
    assertNull(wm.getBitmap(android.app.WallpaperManager.FLAG_SYSTEM));
  }

  void capture(MainActivity a, String name, int w, int h) throws Exception {
    android.view.View root = a.findViewById(android.R.id.content);
    root.measure(
        android.view.View.MeasureSpec.makeMeasureSpec(w, 1073741824),
        android.view.View.MeasureSpec.makeMeasureSpec(h, 1073741824));
    root.layout(0, 0, w, h);
    root.requestLayout();
    root.measure(
        android.view.View.MeasureSpec.makeMeasureSpec(w, 1073741824),
        android.view.View.MeasureSpec.makeMeasureSpec(h, 1073741824));
    root.layout(0, 0, w, h);
    int outW = w / 2, outH = h / 2;
    Bitmap shot = Bitmap.createBitmap(outW, outH, Bitmap.Config.ARGB_8888);
    Canvas c = new Canvas(shot);
    c.scale(.5f, .5f);
    root.draw(c);
    save(shot, name);
    System.out.println(
        "Screen "
            + name
            + " page "
            + a.page.getHeight()
            + " art "
            + a.art.getHeight()
            + " apply "
            + a.apply.getBottom()
            + " width "
            + root.getWidth());
  }

  void capturePanel(android.view.View panel, String name) throws Exception {
    panel.measure(
        android.view.View.MeasureSpec.makeMeasureSpec(960, 1073741824),
        android.view.View.MeasureSpec.makeMeasureSpec(0, 0));
    panel.layout(0, 0, 960, panel.getMeasuredHeight());
    Bitmap settings = Bitmap.createBitmap(480, panel.getHeight() / 2, Bitmap.Config.ARGB_8888);
    Canvas panelCanvas = new Canvas(settings);
    panelCanvas.drawColor(MainActivity.BG);
    panelCanvas.scale(.5f, .5f);
    panel.draw(panelCanvas);
    save(settings, name);
  }

  @Test
  public void screen() throws Exception {
    Application app = RuntimeEnvironment.getApplication();
    Scene s = Scene.add(app, new FileInputStream("app/src/main/assets/rose.klck"));
    File built = new File(Scene.home(app), Scene.BUILTIN);
    if (built.exists()) Scene.clean(built);
    assertTrue(new File(Scene.home(app), s.id).renameTo(built));
    Scene.select(app, Scene.BUILTIN);
    Shadows.shadowOf(app.getSystemService(android.os.BatteryManager.class))
        .setIntProperty(android.os.BatteryManager.BATTERY_PROPERTY_CAPACITY, 48);
    org.robolectric.android.controller.ActivityController<MainActivity> ac =
        Robolectric.buildActivity(MainActivity.class);
    MainActivity a = ac.get();
    a.setTheme(android.R.style.Theme_Material_Light_NoActionBar);
    ac.setup();
    a.worker.submit(() -> {}).get(20, java.util.concurrent.TimeUnit.SECONDS);
    Shadows.shadowOf(android.os.Looper.getMainLooper()).idle();
    assertNotNull(a.still);
    assertTrue(a.apply.isEnabled());
    capture(a, "screen", 1080, 2394);
    assertEquals("Rose Paper V2", a.title.getText().toString());
    assertTrue(a.usingLive);
    assertTrue(a.first());
    assertTrue(a.firstSwitch.isChecked());
    assertFalse(a.art.systemClock);
    assertFalse(a.tinted());
    assertSame(a.firstFrame, a.current());
    a.enlarge();
    assertFalse(a.zoom.systemClock);
    a.viewer.dismiss();
    a.apply.performClick();
    assertEquals(
        android.app.WallpaperManager.ACTION_CHANGE_LIVE_WALLPAPER,
        Shadows.shadowOf(a).getNextStartedActivity().getAction());
    assertEquals("first_" + Scene.BUILTIN, Scene.state(a).getString("pending", ""));
    a.onActivityResult(MainActivity.CHOOSE, Activity.RESULT_CANCELED, null);
    a.shade.performClick();
    assertTrue(a.band);
    assertTrue(a.art.shade);
    capture(a, "screen-band", 1080, 2394);
    a.shade.performClick();
    a.firstSwitch.performClick();
    assertFalse(a.first());
    assertTrue(a.art.systemClock);
    Workbench lab = new Workbench(a);
    lab.formulas();
    Shadows.shadowOf(android.os.Looper.getMainLooper()).idle();
    assertTrue(lab.dialog.isShowing());
    android.widget.EditText edit = (android.widget.EditText) lab.list.getChildAt(3);
    assertEquals("$df(hh:mm)$", edit.getText().toString());
    edit.setText("$df(HH:mm)$");
    Shadows.shadowOf(android.os.Looper.getMainLooper()).idleFor(java.time.Duration.ofMillis(350));
    a.worker.submit(() -> {}).get(20, java.util.concurrent.TimeUnit.SECONDS);
    Shadows.shadowOf(android.os.Looper.getMainLooper()).idle();
    assertTrue(lab.list.getChildAt(6).isEnabled());
    capturePanel(lab.list, "formula-lab");
    edit.setText("$pt(height)$");
    Shadows.shadowOf(android.os.Looper.getMainLooper()).idleFor(java.time.Duration.ofMillis(350));
    a.worker.submit(() -> {}).get(20, java.util.concurrent.TimeUnit.SECONDS);
    Shadows.shadowOf(android.os.Looper.getMainLooper()).idle();
    assertTrue(lab.list.getChildAt(6).isEnabled());
    lab.dialog.dismiss();
    Workbench session = new Workbench(a);
    session.session();
    assertTrue(session.dialog.isShowing());
    assertFalse(session.torch.isChecked());
    capturePanel(session.list, "shortcuts");
    session.torch.performClick();
    assertFalse(session.torch.isChecked());
    assertFalse(Shortcuts.enabled(a, "Torch"));
    assertFalse(Shortcuts.enabled(a, Shortcuts.CAMERA));
    for (int i = 0; i < session.list.getChildCount(); i++) {
      android.view.View item = session.list.getChildAt(i);
      if (item instanceof android.widget.Switch
          && ((android.widget.Switch) item).getText().toString().equals("Camera"))
        item.performClick();
    }
    assertTrue(Shortcuts.enabled(a, Shortcuts.CAMERA));
    assertFalse(Shortcuts.enabled(a, Shortcuts.HOME));
    session.dialog.dismiss();
    a.choose.performClick();
    assertEquals(
        android.content.Intent.ACTION_OPEN_DOCUMENT,
        Shadows.shadowOf(a).getNextStartedActivity().getAction());
    a.live.performClick();
    assertTrue(a.usingLive);
    capture(a, "screen-live", 1080, 2394);
    assertTrue(a.art.systemClock);
    assertTrue(a.boost);
    assertSame(a.trimmed, a.current());
    a.shade.setChecked(false);
    assertFalse(a.art.shade);
    a.enlarge();
    assertTrue(a.viewer.isShowing());
    assertTrue(a.zoom.systemClock);
    a.viewer.dismiss();
    capture(a, "screen-phone", 1080, 2394);
    a.apply.performClick();
    android.content.Intent intent = Shadows.shadowOf(a).getNextStartedActivity();
    assertEquals(android.app.WallpaperManager.ACTION_CHANGE_LIVE_WALLPAPER, intent.getAction());
    assertEquals("auto_" + Scene.BUILTIN, Scene.state(a).getString("pending", ""));
    a.onActivityResult(MainActivity.CHOOSE, Activity.RESULT_CANCELED, null);
    assertFalse(Scene.state(a).contains("pending"));
    assertEquals(Scene.BUILTIN, Scene.active(a));
    a.lock.performClick();
    assertFalse(a.usingLive);
    capture(a, "screen-still", 1080, 2394);
    capture(a, "small", 960, 1650);
    assertTrue(a.art.getHeight() > 450);
    a.live.performClick();
    a.shade.setChecked(true);
    a.apply.performClick();
    a.onActivityResult(MainActivity.CHOOSE, Activity.RESULT_OK, null);
    assertEquals("shade_" + Scene.BUILTIN, Scene.active(a));
    ac.pause().stop().destroy();
  }

  static InputStream fixture(String path, String text) throws Exception {
    ByteArrayOutputStream b = new ByteArrayOutputStream();
    try (java.util.zip.ZipOutputStream out = new java.util.zip.ZipOutputStream(b)) {
      out.putNextEntry(new java.util.zip.ZipEntry(path));
      out.write(text.getBytes("UTF-8"));
      out.closeEntry();
    }
    return new ByteArrayInputStream(b.toByteArray());
  }

  @Test
  public void invalidDocuments() throws Exception {
    Application app = RuntimeEnvironment.getApplication();
    String prior = Scene.selected(app);
    for (InputStream f :
        new InputStream[] {
          fixture("../preset.json", "{}"),
          fixture("preset.json", "{invalid"),
          fixture("preset.json", "{\"preset_info\":{\"locked\":true}}"),
          fixture("readme.txt", "abc"),
          new ByteArrayInputStream(new byte[] {0, 1, 3})
        }) {
      try {
        Scene.add(app, f);
        fail("Invalid preset accepted");
      } catch (IOException expected) {
      }
      assertEquals(prior, Scene.selected(app));
    }
  }

  @Test
  public void genericPreset() throws Exception {
    Application app = RuntimeEnvironment.getApplication();
    String json =
        "{\"preset_root\":{\"globals_list\":{\"ink\":{\"value\":\"#FFCC6600\"}},\"viewgroup_items\":[{\"internal_type\":\"ShapeModule\",\"shape_type\":\"CIRCLE\",\"shape_width\":300,\"internal_globals\":{\"paint_color\":\"ink\"}},{\"internal_type\":\"TextModule\",\"text_expression\":\"$df(h:mm)$\",\"position_anchor\":\"TOP\"}]}}";
    Scene s = Scene.add(app, fixture("folder/preset.json", json));
    Renderer art = Renderer.frame(app, s, 360, 800, false);
    assertEquals(1, art.drawn);
    assertEquals(0xffcc6600, art.bitmap(360, 800).getPixel(180, 400));
    Renderer time = Renderer.frame(app, s, 360, 800, true);
    assertTrue(time.hasClock);
    assertEquals(2, time.drawn);
    assertEquals(1, Renderer.frame(app, s, 360, 800, true, true).drawn);
    Kode k =
        new Kode(s, 1596, 48, false, false, new java.util.GregorianCalendar(2026, 11, 13, 11, 13));
    assertEquals("13 Dec 2026", k.expand("$df(d MMM yyyy)$"));
    assertEquals("11:13", k.expand("$df(hh:mm)$"));
    assertEquals(
        "12:17",
        new Kode(s, 1596, 48, false, false, new java.util.GregorianCalendar(2026, 11, 13, 12, 17))
            .expand("$df(hh:mm)$"));
    assertEquals("48%", k.expand("$bi(level)$%"));
    assertEquals("14", k.expand("$df(dd,a1d)$"));
    assertEquals("", k.expand("$sh(ignored)$"));
    assertTrue(Scene.commitLive(app, "os_" + s.id, 2));
    assertEquals("os_" + s.id, Scene.active(app));
    assertEquals(s.id, Scene.load(app, Scene.fileId(Scene.active(app))).id);
  }

  @Test
  public void serviceSelectionOnAndroid16() throws Exception {
    Application app = RuntimeEnvironment.getApplication();
    Scene s = Scene.add(app, new FileInputStream("app/src/main/assets/rose.klck"));
    org.robolectric.android.controller.ServiceController<PetalWallpaper> sc =
        Robolectric.buildService(PetalWallpaper.class).create();
    PetalWallpaper service = sc.get();
    PetalWallpaper.Android16Engine preview =
        (PetalWallpaper.Android16Engine) service.onCreateEngine();
    preview.preview = true;
    preview.previewId = "os_" + s.id;
    android.app.wallpaper.WallpaperDescription desc = preview.onApplyWallpaper(2);
    assertEquals("os_" + s.id, desc.getId());
    assertEquals(desc.getId(), Scene.active(service));
    assertEquals(desc.getId(), ((PetalWallpaper.ArtEngine) service.onCreateEngine(desc)).choice());
    sc.destroy();
  }

  @Test
  public void externalSamplesIfPresent() throws Exception {
    String path = System.getenv("SAMPLES");
    org.junit.Assume.assumeTrue(path != null);
    Application app = RuntimeEnvironment.getApplication();
    for (String name : new String[] {"Micro", "Swipe_Dark", "Rose_Paper_HC1000"}) {
      Scene s = Scene.add(app, new FileInputStream(path + "/" + name + ".klck"));
      Renderer r = Renderer.frame(app, s, 720, 1596, true);
      System.out.println(name + " visible " + r.drawn + " skipped " + s.notes);
      assertTrue(r.drawn > 0);
      save(r.bitmap(360, 798), name);
      if (name.equals("Swipe_Dark")) assertEquals("RIGHT", new Motion(s, "AUTO").preferred);
    }
  }

  @Test
  public void petalFunctions() throws Exception {
    Application app = RuntimeEnvironment.getApplication();
    Scene s = Scene.add(app, new FileInputStream("app/src/main/assets/rose.klck"));
    Kode k =
        new Kode(
            s, 1596, 48, false, false, new java.util.GregorianCalendar(2026, 11, 13, 11, 13, 0));
    assertEquals("1596", k.expand("$pt(height)$"));
    assertEquals("100", k.expand("$pt(clamp,154,2,100)$"));
    assertEquals("123", k.expand("$mu(h2d,7B)$"));
    assertEquals("01 Jan 2027", k.expand("$df(dd MMM yyyy,01M01d0h0m0sa1y)$"));
    assertEquals("12:47:00", k.expand("$tf(0h0m0sa1d,hh:mm:ss)$"));
    assertEquals("13", k.expand("$df(dd,dp(0h0m0s))$"));
    assertEquals("1 2 3 4", k.expand("$fl(1,4,\"i+1\",\"i\",\" \")$"));
    assertEquals("MonTueWed", k.expand("$fl(1,3,\"i+1\",\"df(EEE, a + i + d)\")$"));
    assertEquals("#80FF0000", k.expand("$ce(#FF0000,alpha,50)$"));
    assertEquals("#FFFFFFFF", k.expand("$ce(#000000,invert)$"));
    assertEquals("#FF00FF00", k.expand("$cm(0,255,0)$"));
    assertEquals("Rose", k.expand("$tc(cut,\"Rose Paper\",4)$"));
    assertEquals("er", k.expand("$tc(cut,\"Rose Paper\",-2)$"));
    assertEquals("007", k.expand("$tc(lpad,7,3)$"));
    assertEquals("XL", k.expand("$tc(roman,40)$"));
    assertEquals("th", k.expand("$tc(ord,12)$"));
    assertEquals("6", k.expand("$mu(round,5.8)$"));
    assertTrue(s.plan.functions.contains("df"));
    assertTrue(s.plan.unavailable.contains("aq"));
    assertTrue(s.plan.animations > 0);
    String orig = s.plan.originals.get(0);
    s.plan.save(0, "$df(HH:mm)$");
    Scene update = Scene.load(app, s.id);
    assertEquals("$df(HH:mm)$", update.plan.layers.get(0).optString("text_expression"));
    update.plan.save(0, null);
    assertEquals(orig, Scene.load(app, s.id).plan.layers.get(0).optString("text_expression"));
  }

  @Test
  public void gestureConversion() throws Exception {
    Application app = RuntimeEnvironment.getApplication();
    Scene s = Scene.add(app, new FileInputStream("app/src/main/assets/rose.klck"));
    Motion motion = new Motion(s, "AUTO");
    assertEquals("TOP", motion.direction);
    assertEquals(1, s.plan.gestures);
    Renderer r =
        new Renderer(
            s,
            1596,
            true,
            48,
            false,
            false,
            new java.util.GregorianCalendar(2026, 11, 13, 11, 13),
            false,
            motion);
    Bitmap a = r.bitmap(720, 1596);
    save(a, "gesture");
    assertTrue(motion.responds("SINGLE_TAP", 360, 1460));
    assertFalse(motion.responds("SINGLE_TAP", 80, 210));
    assertEquals(0, motion.drag(120, 0, 720, 1596), .01);
    assertEquals(.5, motion.drag(0, -172, 720, 1596), .01);
    Bitmap b = r.bitmap(720, 1596);
    save(b, "drag");
    assertFalse(a.sameAs(b));
    assertEquals(1, motion.drag(0, -500, 720, 1596), 0);
    Motion override = new Motion(s, "LEFT");
    assertEquals(1, override.drag(-300, 0, 720, 1596), 0);
  }

  @Test
  public void sessionActivity() throws Exception {
    Application app = RuntimeEnvironment.getApplication();
    Scene s = Scene.add(app, new FileInputStream("app/src/main/assets/rose.klck"));
    android.content.Intent intent =
        new android.content.Intent(app, SwipeActivity.class)
            .putExtra("scene", s.id)
            .putExtra("demo", true);
    org.robolectric.android.controller.ActivityController<SwipeActivity> ac =
        Robolectric.buildActivity(SwipeActivity.class, intent);
    SwipeActivity a = ac.get();
    a.setTheme(android.R.style.Theme_Material_Light_NoActionBar);
    ac.setup();
    a.view.layout(0, 0, 720, 1596);
    a.worker.submit(() -> {}).get(20, java.util.concurrent.TimeUnit.SECONDS);
    Shadows.shadowOf(android.os.Looper.getMainLooper()).idle();
    assertNotNull(a.view.frame);
    assertEquals(0, a.shortcuts.getChildCount());
    a.view.draw(new Canvas(Bitmap.createBitmap(720, 1596, Bitmap.Config.ARGB_8888)));
    a.view.onTouchEvent(android.view.MotionEvent.obtain(0, 5, 0, 360, 1450, 0));
    a.view.onTouchEvent(android.view.MotionEvent.obtain(0, 100, 2, 360, 1010, 0));
    a.view.onTouchEvent(android.view.MotionEvent.obtain(0, 145, 1, 360, 900, 0));
    Shadows.shadowOf(android.os.Looper.getMainLooper()).idleFor(java.time.Duration.ofMillis(400));
    assertTrue(a.isFinishing());
    ac.pause().stop().destroy();
  }

  @Test
  public void firstFrameAndUpgrade() throws Exception {
    Application app = RuntimeEnvironment.getApplication();
    Scene s = Scene.add(app, new FileInputStream("app/src/main/assets/rose.klck"));
    for (String prefix : new String[] {"", "os_", "auto_", "shade_"}) {
      String variant = prefix + s.id;
      assertTrue(Scene.validVariant(variant));
      assertEquals(s.id, Scene.fileId(variant));
      for (int which :
          new int[] {
            0, WallpaperManager.FLAG_LOCK, WallpaperManager.FLAG_LOCK | WallpaperManager.FLAG_SYSTEM
          }) {
        assertTrue(LockLayout.reserve(variant, which, false));
      }
      assertTrue(LockLayout.reserve(variant, 1, true));
      assertEquals("os_".equals(prefix), LockLayout.reserve(variant, 1, false));
    }
    assertFalse(Scene.validVariant("shade_auto_" + s.id));
    Renderer safe = Renderer.frame(app, s, 720, 1596, true, true);
    Renderer home = Renderer.frame(app, s, 720, 1596, true, false);
    assertFalse(safe.hasClock);
    assertTrue(home.hasClock);
    assertEquals("Nothing Phone (3a) Lite", safe.k.expand("$gv(phone)$"));
    assertEquals("lock", safe.k.expand("$pt(surface)$"));
    assertEquals("1", safe.k.expand("$pt(phoneclock)$"));
    assertEquals("home", home.k.expand("$pt(surface)$"));
    assertEquals("0", home.k.expand("$pt(phoneclock)$"));
    Bitmap lock = safe.bitmap(720, 1596);
    Bitmap full = home.bitmap(720, 1596);
    int marks = 0;
    for (int y = 0; y < 356; y += 2)
      for (int x = 0; x < 720; x += 2) {
        assertEquals("clear area y " + y, 0xfff5f5f5, lock.getPixel(x, y));
        if (lock.getPixel(x, y) != full.getPixel(x, y)) marks++;
      }
    assertTrue(marks > 2000);
    int original = lock.getPixel(123, 1200);
    LockLayout.shade(new Canvas(lock), 720, 1596);
    assertTrue(Color.red(lock.getPixel(45, 34)) < 127);
    assertTrue(Color.red(lock.getPixel(350, 235)) < 131);
    assertEquals(original, lock.getPixel(123, 1200));
    save(lock, "first-wake");
    org.robolectric.android.controller.ServiceController<PetalWallpaper> sc =
        Robolectric.buildService(PetalWallpaper.class).create();
    PetalWallpaper.ArtEngine engine = (PetalWallpaper.ArtEngine) sc.get().onCreateEngine();
    engine.onWallpaperFlagsChanged(1);
    assertFalse(LockLayout.reserve(s.id, engine.destination, false));
    engine.onWallpaperFlagsChanged(3);
    assertTrue(LockLayout.reserve(s.id, engine.destination, false));
    engine.onWallpaperFlagsChanged(0);
    assertTrue(LockLayout.reserve(s.id, engine.destination, false));
    sc.destroy();
  }

  @Test
  public void filterImportedDateAndDecorations() throws Exception {
    Application app = RuntimeEnvironment.getApplication();
    String json =
        "{'preset_root':{'globals_list':{'date':{'value':'$df(EEEE)$'}},'viewgroup_items':["
            + "{'internal_type':'ShapeModule','internal_title':'Status bar'},"
            + "{'internal_type':'ShapeModule','internal_title':'Camera shortcut'},"
            + "{'internal_type':'ShapeModule','internal_title':'Home indicator'},"
            + "{'internal_type':'ShapeModule','internal_title':'Dynamic Island'},"
            + "{'internal_type':'TextModule','text_expression':'$df(dd)$'},"
            + "{'internal_type':'TextModule','text_expression':'$gv(date)$'},"
            + "{'internal_type':'TextModule','internal_formulas':{'text_expression':'$df(yyyy)$'}},"
            + "{'internal_type':'TextModule','text_expression':'$bi(level)$%'},"
            + "{'internal_type':'TextModule','text_expression':'Home sweet home'}]}}";
    Scene s = Scene.add(app, fixture("preset.json", json.replace((char) 39, (char) 34)));
    assertEquals(5, Renderer.frame(app, s, 720, 1596, true, false).drawn);
    assertEquals(2, Renderer.frame(app, s, 720, 1596, true, true).drawn);
    assertEquals(1, Renderer.frame(app, s, 720, 1596, false).drawn);
  }

  @Test
  public void shortcutPrivacy() {
    Application app = RuntimeEnvironment.getApplication();
    assertEquals(
        android.provider.MediaStore.INTENT_ACTION_STILL_IMAGE_CAMERA_SECURE,
        Shortcuts.cameraIntent(true).getAction());
    assertEquals(
        android.provider.MediaStore.INTENT_ACTION_STILL_IMAGE_CAMERA,
        Shortcuts.cameraIntent(false).getAction());
    for (String name : Shortcuts.NAMES) assertFalse(Shortcuts.enabled(app, name));
    Scene.state(app).edit().putBoolean(Shortcuts.key("Torch"), true).apply();
    Shadows.shadowOf(app).denyPermissions(android.Manifest.permission.CAMERA);
    assertFalse(Shortcuts.enabled(app, "Torch"));
    Shadows.shadowOf(app).grantPermissions(android.Manifest.permission.CAMERA);
    assertTrue(Shortcuts.enabled(app, "Torch"));
    assertFalse(Shortcuts.enabled(app, "Home"));
    assertFalse(Shortcuts.enabled(app, "Camera"));
  }

  @Test
  public void demoDockAndWake() throws Exception {
    Application app = RuntimeEnvironment.getApplication();
    Scene s = Scene.add(app, new FileInputStream("app/src/main/assets/rose.klck"));
    for (String name : Shortcuts.NAMES)
      Scene.state(app).edit().putBoolean(Shortcuts.key(name), true).apply();
    Shadows.shadowOf(app).grantPermissions(android.Manifest.permission.CAMERA);
    android.content.Intent intent =
        new android.content.Intent(app, SwipeActivity.class)
            .putExtra("scene", s.id)
            .putExtra("demo", true);
    org.robolectric.android.controller.ActivityController<SwipeActivity> ac =
        Robolectric.buildActivity(SwipeActivity.class, intent);
    SwipeActivity a = ac.get();
    a.setTheme(android.R.style.Theme_Material_Light_NoActionBar);
    ac.setup();
    android.view.View root = a.findViewById(android.R.id.content);
    for (int i = 0; i < 2; i++) {
      root.measure(
          android.view.View.MeasureSpec.makeMeasureSpec(1080, 1073741824),
          android.view.View.MeasureSpec.makeMeasureSpec(2394, 1073741824));
      root.layout(0, 0, 1080, 2394);
    }
    a.worker.submit(() -> {}).get(20, java.util.concurrent.TimeUnit.SECONDS);
    Shadows.shadowOf(android.os.Looper.getMainLooper()).idle();
    assertEquals(3, a.shortcuts.getChildCount());
    assertTrue(
        (a.getWindow().getAttributes().flags
                & android.view.WindowManager.LayoutParams.FLAG_FULLSCREEN)
            != 0);
    Bitmap shot = Bitmap.createBitmap(720, 1596, Bitmap.Config.ARGB_8888);
    Canvas c = new Canvas(shot);
    c.scale(2f / 3, 2f / 3);
    root.draw(c);
    save(shot, "session-buttons");
    assertTrue(a.motion.dock > 100);
    assertEquals("session", a.view.frame.k.expand("$pt(surface)$"));
    assertFalse(a.motion.zones.isEmpty());
    for (Motion.Zone z : a.motion.zones)
      assertTrue(z.bounds.bottom < a.shortcuts.getTop() * 2f / 3);
    for (int i = 0; i < 3; i++) a.shortcuts.getChildAt(i).performClick();
    assertNull(Shadows.shadowOf(a).getNextStartedActivity());
    assertFalse(a.isFinishing());
    assertNull(a.shortcuts.ownedLight);
    ac.pause().stop().restart().start().resume();
    a.onWindowFocusChanged(true);
    assertEquals(0f, a.motion.progress, 0);
    assertFalse(a.awaiting);
    ac.pause().stop().destroy();
  }

  @Test
  public void lockedCameraAndHome() throws Exception {
    Application app = RuntimeEnvironment.getApplication();
    Scene s = Scene.add(app, new FileInputStream("app/src/main/assets/rose.klck"));
    Scene.state(app)
        .edit()
        .putBoolean(Shortcuts.key("Home"), true)
        .putBoolean(Shortcuts.key("Camera"), true)
        .apply();
    android.content.Intent intent =
        new android.content.Intent(app, SwipeActivity.class).putExtra("scene", s.id);
    org.robolectric.android.controller.ActivityController<SwipeActivity> ac =
        Robolectric.buildActivity(SwipeActivity.class, intent);
    SwipeActivity a = ac.get();
    a.setTheme(android.R.style.Theme_Material_Light_NoActionBar);
    ac.setup();
    org.robolectric.shadows.ShadowKeyguardManager guard = Shadows.shadowOf(a.keyguard);
    guard.setIsDeviceLocked(true);
    guard.setKeyguardLocked(true);
    a.shortcuts.activate("Camera");
    android.content.Intent camera = Shadows.shadowOf(a).getNextStartedActivity();
    assertNotNull(camera);
    assertEquals(
        android.provider.MediaStore.INTENT_ACTION_STILL_IMAGE_CAMERA_SECURE, camera.getAction());
    a.shortcuts.activate("Home");
    assertTrue(a.awaiting);
    assertNull(Shadows.shadowOf(a).getNextStartedActivity());
    guard.setKeyguardLocked(true); // request cancelled
    assertFalse(a.awaiting);
    assertFalse(a.isFinishing());
    assertNull(Shadows.shadowOf(a).getNextStartedActivity());
    a.shortcuts.activate("Home");
    guard.setIsDeviceLocked(false);
    guard.setKeyguardLocked(false); // simulate Android's onDismissSucceeded
    android.content.Intent home = Shadows.shadowOf(a).getNextStartedActivity();
    assertNotNull(home);
    assertTrue(home.hasCategory(android.content.Intent.CATEGORY_HOME));
    assertTrue(a.isFinishing());
    ac.pause().stop().destroy();
  }

  @Test
  public void themeClockFirstAndNoCalendar() throws Exception {
    Application app = RuntimeEnvironment.getApplication();
    org.robolectric.shadows.ShadowBuild.setModel("A001T");
    Scene s = Scene.add(app, new FileInputStream("app/src/main/assets/rose.klck"));
    java.util.Calendar t = new java.util.GregorianCalendar(2026, 11, 14, 1, 11);
    Renderer time = new Renderer(s, 1596, true, 21, false, false, t, false, null, true);
    assertEquals("Nothing 3a Lite", time.k.expand("$gv(phone)$"));
    assertEquals("lock", time.k.expand("$pt(surface)$"));
    assertEquals("0", time.k.expand("$pt(phoneclock)$"));
    assertEquals("1", time.k.expand("$pt(hidedates)$"));
    assertTrue(time.hasTime);
    assertTrue(time.hasClock);
    assertEquals(0, time.k.calendarReads);
    for (Renderer.Layer layer : time.roots) {
      String title = layer.o.optString("internal_title");
      assertFalse(LockLayout.roseDate(title));
      assertFalse(title.contains("Swipe"));
    }
    Bitmap b = time.bitmap(720, 1596);
    save(b, "rose-first");
    Bitmap reference =
        new Renderer(s, 1596, true, 21, false, false, t, false, null).bitmap(720, 1596);
    Bitmap phone = new Renderer(s, 1596, true, 21, false, false, t, true, null).bitmap(720, 1596);
    int ink = 0;
    for (int y = 0; y < 360; y += 2)
      for (int x = 0; x < 720; x += 2) {
        if (y < 176) assertEquals(0xfff5f5f5, b.getPixel(x, y));
        else {
          assertEquals(reference.getPixel(x, y), b.getPixel(x, y));
          if (b.getPixel(x, y) != phone.getPixel(x, y)) ink++;
        }
      }
    assertTrue(ink > 2000);
    t.add(java.util.Calendar.MINUTE, 1);
    Bitmap next =
        new Renderer(s, 1596, true, 21, false, false, t, false, null, true).bitmap(720, 1596);
    assertFalse(next.sameAs(b));
    for (int x = 0; x < 720; x += 10)
      for (int y = 360; y < 1596; y += 10) assertEquals(b.getPixel(x, y), next.getPixel(x, y));
    LockLayout.topBand(new Canvas(b), 720, 1596);
    assertTrue(Color.red(b.getPixel(250, 90)) < 160);
    assertEquals(reference.getPixel(180, 255), b.getPixel(180, 255));
    save(b, "rose-band");
  }

  @Test
  public void newWallpaperChoicesPersistOnFirstLock() throws Exception {
    Application app = RuntimeEnvironment.getApplication();
    Scene s = Scene.add(app, new FileInputStream("app/src/main/assets/rose.klck"));
    org.robolectric.android.controller.ServiceController<PetalWallpaper> sc =
        Robolectric.buildService(PetalWallpaper.class).create();
    PetalWallpaper.Android16Engine preview =
        (PetalWallpaper.Android16Engine) sc.get().onCreateEngine();
    preview.preview = true;
    for (boolean shaded : new boolean[] {true, false}) {
      String variant = LockLayout.select(s.id, true, shaded);
      assertTrue(Scene.validVariant(variant));
      assertEquals(s.id, Scene.fileId(variant));
      assertFalse(LockLayout.reserve(variant, 0, true));
      preview.previewId = variant;
      android.app.wallpaper.WallpaperDescription d = preview.onApplyWallpaper(3);
      assertEquals(variant, d.getId());
      PetalWallpaper.ArtEngine engine = (PetalWallpaper.ArtEngine) sc.get().onCreateEngine(d);
      // Exercise the service's first actual Canvas submission before visibility or flags are known.
      Bitmap surface = Bitmap.createBitmap(360, 798, Bitmap.Config.ARGB_8888);
      final int[] submissions = new int[1];
      engine.surface =
          (android.view.SurfaceHolder)
              java.lang.reflect.Proxy.newProxyInstance(
                  PetalTest.class.getClassLoader(),
                  new Class<?>[] {android.view.SurfaceHolder.class},
                  (proxy, method, args) -> {
                    switch (method.getName()) {
                      case "getSurfaceFrame":
                        return new Rect(0, 0, 360, 798);
                      case "lockCanvas":
                        return new Canvas(surface);
                      case "unlockCanvasAndPost":
                        submissions[0]++;
                        return null;
                      default:
                        return null;
                    }
                  });
      engine.ready = true;
      engine.painter = new android.os.Handler(android.os.Looper.getMainLooper());
      engine.scene = s;
      engine.colors = new WallpaperColors(Color.valueOf(Color.WHITE), null, null);
      engine.drawFrame.run();
      assertEquals(1, submissions[0]);
      assertEquals(shaded, Color.red(surface.getPixel(123, 35)) < 175);
      int digits = 0;
      for (int y = 94; y < 170; y++)
        for (int x = 15; x < 345; x++) if (Color.red(surface.getPixel(x, y)) < 60) digits++;
      assertTrue(digits > 1100);
      engine.ready = false;
      for (int flags : new int[] {0, 2, 3, 1, 2}) {
        engine.onWallpaperFlagsChanged(flags);
        assertEquals(variant, engine.choice());
        assertFalse(LockLayout.reserve(variant, flags, false));
        Renderer frame = engine.layout(engine.choice(), s, 720, 1596);
        assertTrue(frame.hasTime);
        assertEquals(0, frame.k.calendarReads);
        assertFalse(frame.phoneClock);
      }
    }
    assertFalse(Scene.validVariant("first_os_" + s.id));
    sc.destroy();
  }

  @Test
  public void genericClockWithoutDate() throws Exception {
    Application app = RuntimeEnvironment.getApplication();
    String json =
        "{'preset_root':{'globals_list':{'day':{'value':'$df(EEE)$'}},'viewgroup_items':["
            + "{'internal_type':'TextModule','text_expression':'$gv(day)$'},"
            + "{'internal_type':'TextModule','text_expression':'$df(d MMMM yyyy)$'},"
            + "{'internal_type':'TextModule','text_expression':'$df(HH:mm)$'},"
            + "{'internal_type':'TextModule','text_expression':'$bi(level)$%'}]}}";
    Scene s = Scene.add(app, fixture("preset.json", json.replace((char) 39, (char) 34)));
    Renderer first = Renderer.first(app, s, 720, 1596, null);
    assertEquals(2, first.drawn);
    assertTrue(first.hasTime);
    assertTrue(first.roots.get(0).text.contains(":"));
    assertTrue(first.roots.get(1).text.contains("%"));
    assertEquals(1, Renderer.frame(app, s, 720, 1596, true, true).drawn);
    assertEquals(4, Renderer.frame(app, s, 720, 1596, true, false).drawn);
  }
}
