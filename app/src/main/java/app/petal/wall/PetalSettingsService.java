package app.petal.wall;

import android.os.Binder;
import android.os.IBinder;
import android.os.Parcel;
import android.os.RemoteException;
import java.io.IOException;
import java.io.InputStream;
import java.util.concurrent.TimeUnit;

/** A private, short-lived Shizuku user service. No exported Android service or command endpoint. */
public final class PetalSettingsService extends Binder {
  private static final String TOKEN = "app.petal.wall.appearance";
  private static final int READ = FIRST_CALL_TRANSACTION, WRITE = READ + 1;

  public PetalSettingsService() {}

  static String[] command(int index, String value) {
    if (index < 0
        || index >= Appearance.KEYS.length
        || (value != null && !Appearance.valid(index, value))) throw new IllegalArgumentException();
    String area = Appearance.AREAS[index], key = Appearance.KEYS[index];
    String verb = value == null ? "get" : Appearance.ABSENT.equals(value) ? "delete" : "put";
    // No interactive shell, no script, and no input from documents or the network.
    if (verb.equals("put"))
      return new String[] {"/system/bin/settings", "--user", "0", verb, area, key, value};
    return new String[] {"/system/bin/settings", "--user", "0", verb, area, key};
  }

  private static String run(int index, String value) throws Exception {
    Process p = new ProcessBuilder(command(index, value)).redirectErrorStream(true).start();
    try {
      if (!p.waitFor(3, TimeUnit.SECONDS) || p.exitValue() != 0) throw new IOException();
      if (value != null) return "";
      byte[] buf = new byte[64];
      int total = 0, n;
      try (InputStream in = p.getInputStream()) {
        while (total < buf.length && (n = in.read(buf, total, buf.length - total)) != -1)
          total += n;
      }
      String result = new String(buf, 0, total, "UTF-8").trim();
      if (total == buf.length || !Appearance.valid(index, result)) throw new IOException();
      return result;
    } finally {
      if (p.isAlive()) p.destroyForcibly();
    }
  }

  @Override
  protected synchronized boolean onTransact(int code, Parcel in, Parcel reply, int flags)
      throws RemoteException {
    if (android.os.Process.myUid() != 2000) return false;
    if (code == 16777115) {
      System.exit(0);
      return true;
    }
    if (code != READ && code != WRITE) return super.onTransact(code, in, reply, flags);
    if (reply == null) return false;
    in.enforceInterface(TOKEN);
    int index = in.readInt();
    String value = code == READ ? null : in.readString();
    if (code == WRITE && !Appearance.valid(index, value)) throw new IllegalArgumentException();
    try {
      String result = run(index, value);
      reply.writeNoException();
      reply.writeString(result);
    } catch (Exception error) {
      reply.writeException(new IllegalStateException("Android settings unavailable"));
    }
    return true;
  }

  static final class Remote implements Appearance.Link {
    final IBinder binder;

    Remote(IBinder service) {
      binder = service;
    }

    private String call(int index, String value) throws Exception {
      Parcel data = Parcel.obtain(), reply = Parcel.obtain();
      try {
        data.writeInterfaceToken(TOKEN);
        data.writeInt(index);
        if (value != null) data.writeString(value);
        if (!binder.transact(value == null ? READ : WRITE, data, reply, 0)) throw new IOException();
        reply.readException();
        return reply.readString();
      } finally {
        data.recycle();
        reply.recycle();
      }
    }

    public String read(int index) throws Exception {
      return call(index, null);
    }

    public void write(int index, String value) throws Exception {
      if (!Appearance.valid(index, value)) throw new IllegalArgumentException();
      call(index, value);
    }
  }
}
