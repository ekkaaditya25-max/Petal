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
    a.system.performClick();
    assertFalse(a.controls.apply.isEnabled());
    assertFalse(a.controls.restore.isEnabled());
    capturePanel(a.controls.sheet.list, "system-panel");
    a.controls.connect.performClick();
    assertFalse(a.controls.apply.isEnabled());
    a.controls.sheet.dialog.dismiss();
    Shadows.shadowOf(android.os.Looper.getMainLooper()).idle();
    assertEquals("Rose Paper V2", a.title.getText().toString());
    assertTrue(a.usingLive);
    assertTrue(a.first());
    assertTrue(a.firstSwitch.isChecked());
    assertFalse(a.art.systemClock);
    assertFalse(a.tinted());
    assertSame(a.firstFrame, a.current());
    a.enlarge();
    assertFalse(a.zoom.systemClock);
    assertNotNull(a.sourceButton);
    a.sourceButton.performClick();
    a.worker.submit(() -> {}).get(20, java.util.concurrent.TimeUnit.SECONDS);
    Shadows.shadowOf(android.os.Looper.getMainLooper()).idle();
    AlertDialog reference = org.robolectric.shadows.ShadowAlertDialog.getLatestAlertDialog();
    assertEquals("Original thumbnail", Shadows.shadowOf(reference).getTitle());
    reference.dismiss();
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

  private Scene sample(PresetKind kind, String body) throws Exception {
    return Scene.add(
        RuntimeEnvironment.getApplication(),
        fixture(
            kind == PresetKind.KOMP ? "komponent.json" : "preset.json",
            ("{'preset_info':{'title':'Petal study'},'preset_root':{'internal_type':'"
                    + (kind == PresetKind.KOMP ? "KomponentModule" : "RootLayerModule")
                    + "','viewgroup_items':["
                    + body
                    + "]}}")
                .replace((char) 39, (char) 34)),
        kind);
  }

  private final String timeAndDay =
      "{'internal_type':'TextModule','text_expression':'$df(HH:mm)$','text_size':74},"
          + "{'internal_type':'TextModule','text_expression':'$df(EEE)$','position_offset_y':120}";

  @Test
  public void formatRulesAndPersistence() throws Exception {
    Application app = RuntimeEnvironment.getApplication();
    assertEquals(PresetKind.KUSTOM, PresetKind.fromName("fake.klwp.exe"));
    assertEquals(PresetKind.KUSTOM, PresetKind.fromName(null));
    for (PresetKind k :
        new PresetKind[] {
          PresetKind.KLCK, PresetKind.KLWP, PresetKind.KWGT, PresetKind.KOMP, PresetKind.KWCH
        }) {
      assertEquals(k, PresetKind.fromName("name." + k.name().toLowerCase(java.util.Locale.ROOT)));
      assertEquals(k, PresetKind.fromName("name." + k + ".ZiP"));
      Scene s = sample(k, timeAndDay);
      assertEquals(k, Scene.load(app, s.id).kind);
      assertEquals(2, s.plan.layers.size());
      assertEquals(2, Renderer.frame(app, s, 360, 800, true).drawn);
      assertEquals(k == PresetKind.KLCK ? 1 : 2, Renderer.first(app, s, 360, 800, null).drawn);
      s.plan.save(0, "$bi(level)$%");
      Scene edited = Scene.load(app, s.id);
      assertEquals("$bi(level)$%", edited.plan.layers.get(0).getString("text_expression"));
      assertEquals(k, edited.kind);
      assertTrue(Scene.commitLive(app, LockLayout.select(s.id, true, false), 3));
      assertEquals(k, Scene.load(app, Scene.fileId(Scene.active(app))).kind);
    }
  }

  @Test
  public void widgetBoundsAndBackground() throws Exception {
    Application app = RuntimeEnvironment.getApplication();
    Scene s =
        sample(
            PresetKind.KWGT,
            "{'internal_type':'ShapeModule','shape_type':'RECT','shape_width':1200,'shape_height':600,'position_offset_y':500,'paint_color':'#ffde1144'}");
    Bitmap frame = Renderer.first(app, s, 360, 800, null).bitmap(360, 800);
    assertEquals(0xffde1144, frame.getPixel(180, 400));
    assertEquals(0xffde1144, frame.getPixel(31, 400));
    assertEquals(WidgetFit.COLOR[0], frame.getPixel(22, 400));
    assertEquals(WidgetFit.COLOR[0], frame.getPixel(180, 480));
    new WidgetFit(s).save(s, 0, 0, 2);
    Scene again = Scene.load(app, s.id);
    Bitmap moved = Renderer.first(app, again, 360, 800, null).bitmap(360, 800);
    assertEquals(WidgetFit.COLOR[2], moved.getPixel(180, 400));
    assertEquals(0xffde1144, moved.getPixel(180, 185));
    assertEquals(2, new WidgetFit(again).backdrop);
    assertEquals(0, new WidgetFit(sample(PresetKind.KWGT, timeAndDay)).backdrop);
  }

  @Test
  public void validateComponentRoots() throws Exception {
    Application app = RuntimeEnvironment.getApplication();
    for (String body :
        new String[] {
          "{'internal_type':'KomponentModule','internal_locked':true}",
          "{'internal_type':'Invalid'}",
          "{'internal_type':'RootLayerModule'}"
        }) {
      try {
        Scene.add(
            app,
            fixture(
                "komponent.json", ("{'preset_root':" + body + "}").replace((char) 39, (char) 34)),
            PresetKind.KOMP);
        fail("Invalid component");
      } catch (IOException expected) {
      }
    }
    ByteArrayOutputStream b = new ByteArrayOutputStream();
    try (java.util.zip.ZipOutputStream zip = new java.util.zip.ZipOutputStream(b)) {
      for (String n : new String[] {"folder/preset.json", "komponent.json"}) {
        zip.putNextEntry(new java.util.zip.ZipEntry(n));
        zip.write("{}".getBytes("UTF-8"));
        zip.closeEntry();
      }
    }
    try {
      Scene.add(app, new ByteArrayInputStream(b.toByteArray()), PresetKind.KWGT);
      fail("Conflicting manifests");
    } catch (IOException expected) {
      assertTrue(expected.getMessage().contains("Duplicate"));
    }
  }

  @Test
  public void analogRotationAndRing() throws Exception {
    Scene s =
        sample(
            PresetKind.KLWP,
            "{'internal_type':'ShapeModule','shape_type':'RECT','shape_width':20,'shape_height':200,'shape_rotate_mode':'CLOCK_SECOND','position_padding_bottom':200},"
                + "{'internal_type':'ProgressModule','style_style':'CIRCLE','style_size':500,'style_height':20,'color_fgcolor':'#ff881144','color_bgcolor':'#00000000'}");
    java.util.Calendar now = new java.util.GregorianCalendar(2026, 11, 14, 9, 45, 15);
    Renderer r = new Renderer(s, 1600, true, 25, false, true, now);
    assertTrue(s.plan.seconds);
    assertEquals(90f, r.roots.get(0).angle, .001f);
    Bitmap b = r.bitmap(720, 1600);
    assertEquals(0xff881144, b.getPixel(530, 630));
    assertEquals(0xff000000, b.getPixel(190, 630));
    assertEquals(0, Renderer.frame(RuntimeEnvironment.getApplication(), s, 360, 800, false).drawn);
  }

  @Test
  public void widgetEditorAndLiveService() throws Exception {
    Application app = RuntimeEnvironment.getApplication();
    Scene s = sample(PresetKind.KWGT, timeAndDay);
    Scene.select(app, s.id);
    org.robolectric.android.controller.ActivityController<MainActivity> ac =
        Robolectric.buildActivity(MainActivity.class);
    MainActivity a = ac.get();
    a.setTheme(android.R.style.Theme_Material_Light_NoActionBar);
    ac.setup();
    a.worker.submit(() -> {}).get(20, java.util.concurrent.TimeUnit.SECONDS);
    Shadows.shadowOf(android.os.Looper.getMainLooper()).idle();
    assertTrue(a.usingLive && a.first());
    assertTrue(a.sub.getText().toString().contains("KWGT"));
    assertEquals("Layout", a.custom.getText().toString());
    a.custom.performClick();
    assertTrue(a.options.dialog.isShowing());
    capturePanel(a.options.list, "fit-panel");
    ((android.widget.Spinner) a.options.list.getChildAt(2)).setSelection(2);
    a.options.list.getChildAt(8).performClick();
    a.worker.submit(() -> {}).get(20, java.util.concurrent.TimeUnit.SECONDS);
    Shadows.shadowOf(android.os.Looper.getMainLooper()).idle();
    assertEquals(2, new WidgetFit(a.scene).placement);
    a.apply.performClick();
    assertEquals("first_" + s.id, Scene.state(a).getString("pending", ""));
    org.robolectric.android.controller.ServiceController<PetalWallpaper> sc =
        Robolectric.buildService(PetalWallpaper.class).create();
    PetalWallpaper p = sc.get();
    PetalWallpaper.ArtEngine engine = (PetalWallpaper.ArtEngine) p.onCreateEngine();
    engine.preview = true;
    engine.previewId = "first_" + s.id;
    assertEquals(2, engine.layout(engine.choice(), Scene.load(app, s.id), 360, 800).drawn);
    sc.destroy();
    ac.pause().stop().destroy();
  }

  @Test
  public void externalKustomExamplesIfPresent() throws Exception {
    String dir = System.getenv("KUSTOM_EXAMPLES");
    org.junit.Assume.assumeTrue(dir != null);
    Application app = RuntimeEnvironment.getApplication();
    File[] files = new File(dir).listFiles();
    assertNotNull(files);
    java.util.Arrays.sort(files);
    for (File file : files) {
      String name = file.getName();
      PresetKind kind = PresetKind.fromName(name);
      if (!file.isFile() || kind == PresetKind.KUSTOM) continue;
      try (InputStream in = new FileInputStream(file)) {
        Scene s;
        try {
          s = Scene.add(app, in, kind);
        } catch (IOException e) {
          if (e.getMessage().contains("Protected preset")) {
            System.out.println("PROTECTED " + name);
            continue;
          }
          throw e;
        }
        assertEquals(kind, s.kind);
        Scene.select(app, s.id);
        Renderer live = Renderer.first(app, s, 360, 800, null);
        Bitmap image = live.bitmap(360, 800);
        int pixels = 0;
        for (int y = 0; y < 800; y += 3)
          for (int x = 0; x < 360; x += 3)
            if (image.getPixel(x, y) != image.getPixel(0, 0)) pixels++;
        System.out.println("SAMPLE " + name + " " + live.drawn + " " + pixels + " " + s.notes);
        if (name.matches(
            "(ClassicDigital.kwgt|Analog.klwp.zip|DigitalAndBattery.kwgt|MnmlClock.klwp.zip)"))
          assertTrue(name, live.drawn > 0 && pixels > 150);
        save(image, "test-" + name);
      }
    }
  }

  @Test
  public void seriesTextAndDefaultClock() throws Exception {
    Application app = RuntimeEnvironment.getApplication();
    Scene s =
        sample(
            PresetKind.KWGT,
            "{'internal_type':'SeriesModule','series_series':'CUSTOM','series_count':24,'series_current':'$df(H)$','series_formula':'$tc(lpad,"
                + " index, 2, 0)$','style_style':'CIRCLE'},"
                + "{'internal_type':'TextModule','internal_title':'Time'},"
                + "{'internal_type':'CurvedTextModule','text_expression':'$df(EEE)$'}");
    Renderer r = Renderer.first(app, s, 360, 800, null);
    assertEquals(3, r.drawn);
    assertEquals("03", r.roots.get(0).series.labels[3]);
    assertTrue(r.roots.get(1).text.contains(":"));
    assertTrue(s.notes.contains("Curved text flattened"));
    assertEquals(2, s.plan.layers.size());
    assertTrue(s.plan.originals.get(0).contains("df"));
  }

  @Test
  public void importExamplesThroughDocumentPicker() throws Exception {
    Application app = RuntimeEnvironment.getApplication();
    Scene included = Scene.add(app, new FileInputStream("app/src/main/assets/rose.klck"));
    Scene.select(app, included.id);
    org.robolectric.android.controller.ActivityController<MainActivity> ac =
        Robolectric.buildActivity(MainActivity.class);
    MainActivity a = ac.get();
    a.setTheme(android.R.style.Theme_Material_Light_NoActionBar);
    ac.setup();
    a.worker.submit(() -> {}).get(20, java.util.concurrent.TimeUnit.SECONDS);
    Shadows.shadowOf(android.os.Looper.getMainLooper()).idle();
    assertFalse(a.diagnostics.enabled());
    a.diagnostics.enable(true);
    int index = 0;
    for (String file : new String[] {"Dusk.klwp", "Sorbet.kwgt", "Orbit.komp", "Night.kwch"}) {
      a.choose.performClick();
      android.content.Intent pick = Shadows.shadowOf(a).getNextStartedActivity();
      assertEquals(android.content.Intent.ACTION_OPEN_DOCUMENT, pick.getAction());
      assertEquals(android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION, pick.getFlags());
      File src = new File("examples", file);
      byte[] original = java.nio.file.Files.readAllBytes(src.toPath());
      org.robolectric.shadows.ShadowContentResolver resolver =
          Shadows.shadowOf(a.getContentResolver());
      android.net.Uri uri = android.net.Uri.parse("content://test.presets/items/" + (++index));
      org.robolectric.fakes.RoboCursor cursor = new org.robolectric.fakes.RoboCursor();
      cursor.setColumnNames(
          java.util.Collections.singletonList(android.provider.OpenableColumns.DISPLAY_NAME));
      cursor.setResults(new Object[][] {{file + (index == 1 ? ".zip" : "")}});
      resolver.setCursor(uri, cursor);
      resolver.registerInputStream(uri, new FileInputStream("examples/" + file));
      a.onActivityResult(
          MainActivity.PICK, Activity.RESULT_OK, new android.content.Intent().setData(uri));
      a.worker.submit(() -> {}).get(20, java.util.concurrent.TimeUnit.SECONDS);
      Shadows.shadowOf(android.os.Looper.getMainLooper()).idle();
      assertEquals(PresetKind.fromName(file), a.scene.kind);
      assertEquals(index, a.diagnostics.count(Diagnostics.Event.IMPORT));
      String digest =
          String.format(
              java.util.Locale.ROOT,
              "%064x",
              new java.math.BigInteger(
                  1, java.security.MessageDigest.getInstance("SHA-256").digest(original)));
      assertEquals(digest, a.scene.sourceHash);
      byte[] before = java.nio.file.Files.readAllBytes(a.scene.assets.get("preset.json").toPath());
      a.scene.plan.save(0, "test");
      Scene read = Scene.load(app, a.scene.id);
      assertEquals(digest, read.sourceHash);
      assertEquals("test", read.plan.layers.get(0).optString("text_expression"));
      read.plan.save(0, null);
      assertArrayEquals(
          before, java.nio.file.Files.readAllBytes(read.assets.get("preset.json").toPath()));
      assertArrayEquals(original, java.nio.file.Files.readAllBytes(src.toPath()));
      assertTrue(a.first());
      assertFalse(a.art.systemClock);
      assertTrue(a.apply.isEnabled());
      assertEquals(a.scene.id, Scene.selected(app));
      capture(a, "petal-" + a.scene.kind, 1080, 2394);
      save(Renderer.first(app, a.scene, 360, 800, null).bitmap(360, 800), "sample-" + a.scene.kind);
    }
    String selected = Scene.selected(a);
    android.net.Uri bad = android.net.Uri.parse("content://test.presets/files/secret.klck");
    Shadows.shadowOf(a.getContentResolver())
        .registerInputStream(bad, new ByteArrayInputStream(new byte[] {4, 5}));
    a.onActivityResult(
        MainActivity.PICK, Activity.RESULT_OK, new android.content.Intent().setData(bad));
    a.worker.submit(() -> {}).get(20, java.util.concurrent.TimeUnit.SECONDS);
    Shadows.shadowOf(android.os.Looper.getMainLooper()).idle();
    assertEquals(selected, Scene.selected(a));
    assertEquals(1, a.diagnostics.count(Diagnostics.Event.READ_ERROR));
    assertFalse(app.getSharedPreferences("local_counts", 0).getAll().toString().contains("secret"));
    org.robolectric.shadows.ShadowAlertDialog.getLatestAlertDialog().dismiss();
    ac.pause().stop().destroy();
  }

  @Test
  public void componentOffsetsArePreserved() throws Exception {
    Application app = RuntimeEnvironment.getApplication();
    Scene s =
        sample(
            PresetKind.KOMP,
            "{'internal_type':'ShapeModule','shape_width':300,'paint_color':'#ff334455'},"
                + "{'internal_type':'ShapeModule','shape_width':60,'position_offset_y':-100,'paint_color':'#ff99aa11'},"
                + "{'internal_type':'ShapeModule','shape_width':60,'position_offset_y':100,'paint_color':'#ff123412'}");
    Bitmap b = Renderer.first(app, s, 360, 800, null).bitmap(360, 800);
    assertEquals(0xff99aa11, b.getPixel(180, 300));
    assertEquals(0xff334455, b.getPixel(180, 400));
    assertEquals(0xff123412, b.getPixel(180, 500));
  }

  static final class FakeSettings implements Appearance.Link {
    final String[] values = {"null", "0", "1.0"};
    boolean ignoreWrites;
    int writes;

    public String read(int i) {
      return values[i];
    }

    public void write(int i, String value) {
      assertTrue(Appearance.valid(i, value));
      if (!ignoreWrites) values[i] = value;
      writes++;
    }
  }

  @Test
  public void restoreAppearanceAfterReconnect() throws Exception {
    android.content.SharedPreferences p =
        RuntimeEnvironment.getApplication().getSharedPreferences("test", 0);
    FakeSettings fake = new FakeSettings();
    Appearance a = new Appearance(p, fake);
    assertEquals("", a.restore(0));
    a.apply(0, 1);
    a.apply(1, 1);
    a.apply(2, 0);
    a.apply(2, 2);
    assertArrayEquals(new String[] {"1", "1", "1.5"}, fake.values);
    Appearance reconnect = new Appearance(p, fake);
    for (int i = 0; i < 3; i++) assertTrue(reconnect.restore(i).contains("restored"));
    assertArrayEquals(new String[] {"null", "0", "1.0"}, fake.values);
    assertTrue(p.getAll().isEmpty());
  }

  @Test
  public void appearanceDoesNotOverwriteExternalChanges() throws Exception {
    android.content.SharedPreferences p =
        RuntimeEnvironment.getApplication().getSharedPreferences("test", 0);
    FakeSettings fake = new FakeSettings();
    Appearance a = new Appearance(p, fake);
    a.apply(2, 0);
    fake.values[2] = "2";
    assertTrue(a.restore(2).contains("Skipped"));
    assertTrue(a.apply(2, 1).contains("Skipped"));
    assertEquals("2", fake.values[2]);
    fake.ignoreWrites = true;
    assertThrows(IOException.class, () -> a.apply(0, 1));
    assertTrue(p.contains("before0"));
    a.restore(0);
    assertFalse(p.contains("before0"));
    fake.values[1] = "unrecognised";
    assertThrows(IOException.class, () -> a.apply(1, 1));
    assertEquals(2, fake.writes);
  }

  @Test
  public void fixedSettingsOnly() {
    assertArrayEquals(
        new String[] {
          "/system/bin/settings",
          "--user",
          "0",
          "put",
          "system",
          "status_bar_show_battery_percent",
          "1"
        },
        PetalSettingsService.command(0, "1"));
    assertEquals("delete", PetalSettingsService.command(1, "null")[3]);
    assertEquals("get", PetalSettingsService.command(2, null)[3]);
    for (String s :
        new String[] {"", "1 1", "0\n1", "NaN", "11", "10.9", "untrusted", "-1", "$df(H)$"})
      assertThrows(IllegalArgumentException.class, () -> PetalSettingsService.command(2, s));
    assertThrows(IllegalArgumentException.class, () -> PetalSettingsService.command(1, "0.5"));
    assertThrows(IllegalArgumentException.class, () -> PetalSettingsService.command(3, null));
    assertThrows(IllegalArgumentException.class, () -> PetalSettingsService.command(-1, "1"));
  }

  @Test
  public void watchFaceStaysCircularAndMovesWithItsLayout() throws Exception {
    Application app = RuntimeEnvironment.getApplication();
    try (InputStream in = new FileInputStream("examples/Night.kwch")) {
      Scene s = Scene.add(app, in, PresetKind.KWCH);
      assertNull(s.thumbnail());
      WidgetFit layout = new WidgetFit(s);
      layout.save(s, 0, 0, 2);
      Bitmap top = Renderer.first(app, s, 360, 800, null).bitmap(360, 800);
      layout.save(s, 0, 2, 2);
      Bitmap bottom = Renderer.first(app, s, 360, 800, null).bitmap(360, 800);
      assertEquals(WidgetFit.COLOR[2], top.getPixel(0, 0));
      assertNotEquals(WidgetFit.COLOR[2], top.getPixel(180, 168));
      assertEquals(WidgetFit.COLOR[2], top.getPixel(95, 83));
      assertEquals(WidgetFit.COLOR[2], bottom.getPixel(180, 168));
      assertNotEquals(WidgetFit.COLOR[2], bottom.getPixel(180, 632));
    }
  }

  @Test
  public void privateCountersAreOptInAndErasable() {
    Application app = RuntimeEnvironment.getApplication();
    Diagnostics d = new Diagnostics(app);
    assertFalse(d.enabled());
    for (Diagnostics.Event e : Diagnostics.Event.values()) {
      d.record(e);
      assertEquals(0, d.count(e));
    }
    assertTrue(app.getSharedPreferences("local_counts", 0).getAll().isEmpty());
    d.enable(true);
    for (Diagnostics.Event e : Diagnostics.Event.values()) d.record(e);
    Diagnostics next = new Diagnostics(app);
    for (Diagnostics.Event e : Diagnostics.Event.values()) assertEquals(1, next.count(e));
    assertEquals(
        Diagnostics.Event.values().length + 1,
        app.getSharedPreferences("local_counts", 0).getAll().size());
    next.reset();
    assertTrue(next.enabled());
    for (Diagnostics.Event e : Diagnostics.Event.values()) assertEquals(0, next.count(e));
    next.record(Diagnostics.Event.READ_ERROR);
    next.enable(false);
    assertTrue(app.getSharedPreferences("local_counts", 0).getAll().isEmpty());
  }

  @Test
  public void pruneProtectsHomeLockAndPendingAndSelection() throws Exception {
    Application app = RuntimeEnvironment.getApplication();
    Scene[] s = new Scene[6];
    for (int i = 0; i < s.length; i++) {
      s[i] = sample(PresetKind.KWGT, timeAndDay);
      s[i].plan.save(0, "private-" + i);
      new WidgetFit(s[i]).save(s[i], 1, 1, 0);
    }
    android.content.SharedPreferences prefs = Scene.state(app);
    prefs
        .edit()
        .putString("selected", s[0].id)
        .putString("homeId", "auto_" + s[1].id)
        .putString("lockId", "firstBand_" + s[2].id)
        .putString("active", "first_" + s[3].id)
        .putString("pending", "shade_" + s[4].id)
        .apply();
    assertEquals(1, Scene.prune(app, null));
    for (int i = 0; i < 5; i++) {
      assertEquals(s[i].id, Scene.load(app, s[i].id).id);
      assertTrue(prefs.contains("formula_" + s[i].id));
      assertTrue(prefs.contains("fit_" + s[i].id));
    }
    assertFalse(prefs.contains("formula_" + s[5].id));
    assertFalse(prefs.contains("fit_" + s[5].id));
    assertFalse(new File(Scene.home(app), s[5].id).exists());
    assertEquals(0, Scene.prune(app, null));
  }

  @Test
  public void signedApkContainsAllLegalDocuments() throws Exception {
    try (java.util.zip.ZipFile z = new java.util.zip.ZipFile("out/Petal.apk")) {
      assertEquals(8, HelpCenter.Doc.values().length);
      for (HelpCenter.Doc d : HelpCenter.Doc.values()) {
        java.util.zip.ZipEntry entry = z.getEntry("assets/" + d.path);
        assertNotNull(d.title, entry);
        String actual = HelpCenter.read(z.getInputStream(entry));
        assertEquals(HelpCenter.read(new FileInputStream("app/src/main/assets/" + d.path)), actual);
        assertTrue(d.title, actual.length() > 800);
        if (d == HelpCenter.Doc.PRIVACY || d == HelpCenter.Doc.TERMS)
          assertTrue(actual.contains(HelpCenter.ISSUES));
        if (d == HelpCenter.Doc.PETAL) assertTrue(actual.contains("written permission"));
      }
    }
  }

  @Test
  public void firstRunAndOfflinePrivacyAndPublicSupport() throws Exception {
    Application app = RuntimeEnvironment.getApplication();
    // A manifest-free Robolectric test does not mount app assets automatically.
    android.content.res.AssetManager assets = app.getAssets();
    int cookie =
        (Integer)
            assets
                .getClass()
                .getMethod("addAssetPath", String.class)
                .invoke(assets, new File("out/Petal.apk").getAbsolutePath());
    assertNotEquals(0, cookie);
    org.robolectric.android.controller.ActivityController<MainActivity> ac =
        Robolectric.buildActivity(MainActivity.class);
    MainActivity a = ac.get();
    a.setTheme(android.R.style.Theme_Material_Light_NoActionBar);
    ac.setup();
    a.worker.submit(() -> {}).get(20, java.util.concurrent.TimeUnit.SECONDS);
    Shadows.shadowOf(android.os.Looper.getMainLooper()).idle();
    assertNotNull(a.scene);
    assertTrue(a.center.dialog.isShowing());
    assertEquals(HelpCenter.INTRO, a.center.screen);
    assertFalse(a.diagnostics.enabled());
    capturePanel(a.center.page, "welcome24");
    a.center.back.performClick();
    a.help.performClick();
    HelpCenter h = a.center;
    assertEquals(HelpCenter.HOME, h.screen);
    capturePanel(h.page, "help24");
    h.navigate(HelpCenter.DATA);
    assertFalse(h.toggle.isChecked());
    h.toggle.performClick();
    assertTrue(a.diagnostics.enabled());
    assertEquals(0, a.diagnostics.count(Diagnostics.Event.START));
    capturePanel(h.page, "data24");
    h.toggle.performClick();
    h.back();
    h.navigate(HelpCenter.LEGAL);
    capturePanel(h.page, "legal24");
    for (HelpCenter.Doc doc : HelpCenter.Doc.values()) {
      h.open(doc);
      assertTrue(doc.title, h.page.getChildCount() > 2);
      if (doc == HelpCenter.Doc.PRIVACY) capturePanel(h.page, "privacy24");
      h.back();
    }
    h.back();
    h.support();
    h.confirm.getButton(AlertDialog.BUTTON_NEGATIVE).performClick();
    Shadows.shadowOf(android.os.Looper.getMainLooper()).idle();
    assertNull(Shadows.shadowOf(a).getNextStartedActivity());
    h.support();
    h.confirm.getButton(AlertDialog.BUTTON_POSITIVE).performClick();
    Shadows.shadowOf(android.os.Looper.getMainLooper()).idle();
    android.content.Intent support = Shadows.shadowOf(a).getNextStartedActivity();
    assertEquals(android.content.Intent.ACTION_VIEW, support.getAction());
    assertEquals(HelpCenter.ISSUES, support.getDataString());
    assertNull(support.getExtras());
    h.dialog.dismiss();
    ac.pause().stop().destroy();
    assertTrue(Scene.state(app).getBoolean("introduced", false));
  }
}
