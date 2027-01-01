package pl.marecki.nawigacja45;

import android.content.Context;
import android.os.ParcelFileDescriptor;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;

/** Usluga uzytkownika Shizuku (proces shell, uid 2000).
 *  Dostaje plik APK przez ParcelFileDescriptor (shell nie czyta prywatnych
 *  danych programu), kopiuje go do /data/local/tmp i instaluje poleceniem
 *  pm install -r -i com.android.vending, dzieki czemu wpis instalatora
 *  zostaje Google Play i program nie znika z listy Android Auto. */
public class UpdateService extends IUpdateService.Stub {

    public UpdateService() {
    }

    public UpdateService(Context context) {
    }

    @Override
    public String installApk(ParcelFileDescriptor apk) {
        File tmp = new File("/data/local/tmp/nawigacja45-update.apk");
        try {
            try (InputStream in = new FileInputStream(apk.getFileDescriptor());
                 FileOutputStream out = new FileOutputStream(tmp)) {
                byte[] buf = new byte[65536];
                int n;
                while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
            }
            Process p = new ProcessBuilder("pm", "install", "-r",
                    "-i", "com.android.vending", tmp.getAbsolutePath())
                    .redirectErrorStream(true).start();
            StringBuilder sb = new StringBuilder();
            try (InputStream in = p.getInputStream()) {
                byte[] buf = new byte[4096];
                int n;
                while ((n = in.read(buf)) > 0)
                    sb.append(new String(buf, 0, n, "UTF-8"));
            }
            int code = p.waitFor();
            String out = sb.toString().trim();
            if (out.isEmpty()) out = "pm install: kod " + code;
            return out;
        } catch (Exception e) {
            return "Failure [BLAD: " + e.getMessage() + "]";
        } finally {
            try { tmp.delete(); } catch (Exception ignored) { }
            try { apk.close(); } catch (Exception ignored) { }
        }
    }

    @Override
    public void destroy() {
        System.exit(0);
    }
}
