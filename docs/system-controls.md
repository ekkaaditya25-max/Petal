# Optional phone controls

Normal import, preview and wallpaper use do not need Shizuku, ADB, an overlay, or access to all files. Use one control method at a time on a device you manage. These controls affect the phone outside Petal. They do not remove the operating system’s date, replace its status bar or change authentication.

| Choice | Settings key | Offered values |
|---|---|---|
| Battery percentage | system / status_bar_show_battery_percent | Off or on |
| Status clock seconds | secure / clock_seconds | Off or on |
| Animator duration | global / animator_duration_scale | 0.5×, 1× or 1.5× |

Android can accept a setting while the manufacturer’s interface ignores it. A verified value only confirms the settings database. The animator duration is device-wide and can affect apps and other users. Settings for accessibility, device policies, Android security and other apps are outside these controls.

## In Petal with Shizuku

1. On the owner profile with Shizuku already running in ADB mode, tap **System → Connect Shizuku**. Decide whether to grant the optional permission. Shizuku is a separate app with broad privileges. Declining leaves wallpaper use available.
2. Select only the changes you want. Tap **Apply selected settings**. Petal saves the prior values in private storage first, then reads the settings back. Check what changed on the phone.
3. Use **Restore saved settings** in the same panel before clearing Petal data or uninstalling. If disconnected, reconnect first. Closing the panel releases the helper. Revoke Petal access from Shizuku when finished.

## From a computer with ADB

Use Python 3.9+ and Android Platform Tools with a single already-authorised phone. Extract the Petal pack, open its folder and use the commands below. The status command reads only. The example changes only the battery indicator. Run restore to undo changes made by this tool.

~~~sh
python3 tools/petal-adb.py status
python3 tools/petal-adb.py apply --battery on
python3 tools/petal-adb.py restore
~~~

You can choose --seconds on or off, --battery on or off and --speed 0.5, 1 or 1.5. Omitted options stay unchanged. Run the tool from the same computer with the same ADB serial or connection as before. A wireless port change can yield a different serial. The helper never grants Petal a persistent settings permission.

## Recovery and limits

The two methods keep independent backups. Restore using the same method. If Petal sees a different value from another tool or the phone, it skips that setting to protect the newer choice. A failed read-back may mean a partial change. Check the phone, retain your backup and retry Restore after reconnecting. Clearing app data loses the Shizuku backup. The ADB helper keeps its own local backup under ~/.petal-appearance, named using a SHA-256 hash of the connection serial.

**Hinglish** — Theme ke liye System kholna zaroori nahi hai. Battery percent, clock seconds ya animation speed badalni ho toh ek hi tareeka chunein. Jis tareeke se change kiya, usi se restore karein. Uninstall ya clear data karne se pehle restore karein. Nothing OS in settings ko ignore kar sakta hai. Petal ka preview Android ka lock, fingerprint aur system date control nahi karta.
