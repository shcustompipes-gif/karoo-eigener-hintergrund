package de.karoohintergrund;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.os.Handler;
import android.text.InputType;
import android.view.View;
import android.view.WindowManager;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;

import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.security.SecureRandom;
import java.util.Collections;

/** Nimmt ein Bild aus dem Browser entgegen und setzt es als Startbildschirm-Hintergrund. */
public class MainActivity extends Activity implements Empfang.Ziel {
    private final Handler uhr = new Handler();
    private final String code = String.format(java.util.Locale.ROOT, "%04d", new SecureRandom().nextInt(10000));
    private Karoo karoo;
    private SharedPreferences prefs;
    private Empfang empfang;
    private TextView adresse, stand;
    private ImageView bild;
    private String meldung = "";

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.start);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        prefs = getSharedPreferences("b", 0);
        karoo = new Karoo(this);
        karoo.verbinde();
        adresse = (TextView) findViewById(R.id.adresse);
        stand = (TextView) findViewById(R.id.stand);
        bild = (ImageView) findViewById(R.id.bild);
        findViewById(R.id.setzen).setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { setze(); zeige(); }
        });
        findViewById(R.id.netzadresse).setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { netzadresse(); }
        });
        findViewById(R.id.zurueck).setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                boolean ok = karoo.sende("{\"type\":\"" + Karoo.MODELS + "ApplyLauncherBackground\"}");
                prefs.edit().remove("gesetzt").apply();
                meldung = ok ? "Der normale Hintergrund ist wieder angefordert." : "Karoo-System nicht verbunden. Bitte noch einmal tippen.";
                zeige();
            }
        });
        vorschau();
    }

    @Override protected void onStart() {
        super.onStart();
        try {
            empfang = new Empfang(code, lies(getResources().openRawResource(R.raw.seite)), this);
            empfang.starte(Empfang.PORT);
        } catch (IOException e) {
            empfang = null;
            meldung = "Empfang nicht möglich: " + e.getMessage();
        }
        takt.run();
    }

    @Override protected void onStop() {
        uhr.removeCallbacks(takt);
        if (empfang != null) empfang.stoppe();
        super.onStop();
    }

    @Override protected void onDestroy() { karoo.trenne(); super.onDestroy(); }

    private final Runnable takt = new Runnable() {
        @Override public void run() { zeige(); uhr.removeCallbacks(this); uhr.postDelayed(this, 2000); }
    };

    private void zeige() {
        String ip = ip();
        adresse.setText(ip == null ? "Bitte WLAN am Karoo einschalten." : "http://" + ip + ":" + Empfang.PORT + "/" + code);
        long gesetzt = prefs.getLong("gesetzt", 0);
        String s = meldung;
        if (gesetzt > 0) {
            s += (s.isEmpty() ? "" : "\n") + (prefs.getLong("geholt", 0) >= gesetzt
                    ? "Der Karoo hat das Bild abgeholt."
                    : "Der Karoo hat das Bild noch nicht abgeholt. Geh kurz zum Startbildschirm und komm zurück.");
        }
        stand.setText(s);
    }

    /** Aus dem Empfangs-Thread. */
    @Override public String bild(byte[] d) {
        BitmapFactory.Options o = new BitmapFactory.Options();
        o.inJustDecodeBounds = true;
        BitmapFactory.decodeByteArray(d, 0, d.length, o);
        if (o.outWidth <= 0 || o.outWidth > 2400 || o.outHeight > 2400) return "Das ist kein passendes Bild.";
        Bitmap b = BitmapFactory.decodeByteArray(d, 0, d.length);
        if (b == null) return "Das Bild ist nicht lesbar.";
        File f = BildAnbieter.datei(this), t = new File(f.getPath() + ".neu");
        try {
            FileOutputStream a = new FileOutputStream(t);
            try {
                if (!b.compress(Bitmap.CompressFormat.JPEG, 92, a)) throw new IOException("nicht speicherbar");
                a.getFD().sync();
            } finally {
                a.close();
            }
            if (!t.renameTo(f)) throw new IOException("nicht speicherbar");
        } catch (IOException e) {
            t.delete();
            return "Speichern fehlgeschlagen.";
        }
        runOnUiThread(new Runnable() {
            @Override public void run() { vorschau(); setze(); zeige(); }
        });
        return null;
    }

    private void vorschau() {
        File f = BildAnbieter.datei(this);
        bild.setVisibility(f.exists() ? View.VISIBLE : View.GONE);
        if (f.exists()) bild.setImageBitmap(BitmapFactory.decodeFile(f.getPath()));
        findViewById(R.id.setzen).setEnabled(f.exists());
    }

    private void setze() {
        // Wechselnde Adresse, damit der Karoo kein altes Bild aus dem Zwischenspeicher zeigt.
        sende("content://de.karoohintergrund.bild/" + System.currentTimeMillis() + ".jpg", true);
    }

    private void sende(String url, boolean eigenes) {
        // Vor dem Senden merken, sonst kann eine sehr schnelle Abholung verloren gehen.
        if (eigenes) prefs.edit().putLong("gesetzt", System.currentTimeMillis()).remove("geholt").commit();
        else prefs.edit().remove("gesetzt").apply();
        boolean ok = karoo.sende("{\"type\":\"" + Karoo.MODELS + "ApplyLauncherBackground\",\"url\":" + JSONObject.quote(url) + "}");
        if (!ok) prefs.edit().remove("gesetzt").apply();
        meldung = ok ? "An den Karoo übergeben." : "Karoo-System nicht verbunden. Bitte auf „Bild setzen“ tippen.";
    }

    private void netzadresse() {
        final EditText e = new EditText(this);
        e.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_URI);
        e.setText("https://");
        new AlertDialog.Builder(this).setTitle("Bild aus dem Internet").setView(e)
                .setPositiveButton("Setzen", new DialogInterface.OnClickListener() {
                    @Override public void onClick(DialogInterface d, int w) {
                        String s = e.getText().toString().trim();
                        if (s.startsWith("https://") && s.length() > 12) sende(s, false);
                        else meldung = "Bitte eine vollständige https-Adresse eingeben.";
                        zeige();
                    }
                }).setNegativeButton("Abbrechen", null).show();
    }

    private static String ip() {
        try {
            String ersatz = null;
            for (NetworkInterface n : Collections.list(NetworkInterface.getNetworkInterfaces())) {
                if (!n.isUp() || n.isLoopback()) continue;
                for (InetAddress a : Collections.list(n.getInetAddresses())) {
                    if (!(a instanceof Inet4Address) || !a.isSiteLocalAddress()) continue;
                    if (n.getName().startsWith("wlan")) return a.getHostAddress();
                    ersatz = a.getHostAddress();
                }
            }
            return ersatz;
        } catch (Exception e) {
            return null;
        }
    }

    private static byte[] lies(InputStream in) throws IOException {
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        byte[] p = new byte[8192];
        int n;
        while ((n = in.read(p)) > 0) o.write(p, 0, n);
        in.close();
        return o.toByteArray();
    }
}
