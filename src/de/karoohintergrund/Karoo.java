package de.karoohintergrund;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.Bundle;
import android.os.IBinder;
import android.util.Log;

import org.json.JSONObject;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

import io.hammerhead.karooext.aidl.IHandler;
import io.hammerhead.karooext.aidl.IKarooSystem;

/** Schlanker Client für das Karoo-System. Spricht dasselbe Protokoll wie karoo-ext 1.1.x (AIDL + JSON). */
final class Karoo {
    static final String TAG = "KarooBild";
    static final String MODELS = "io.hammerhead.karooext.models.";

    abstract static class Ereignis {
        abstract void an(JSONObject json) throws Exception;

        /** Das Karoo-System hat das Abo beendet. */
        void ende(String fehler) { }
    }

    private static final class Abo {
        String params;
        IHandler handler;
    }

    private final Context ctx;
    private final Map<String, Abo> abos = new LinkedHashMap<String, Abo>();
    private IKarooSystem system;
    private boolean gebunden;

    Karoo(Context c) { ctx = c.getApplicationContext(); }

    private final ServiceConnection verbindung = new ServiceConnection() {
        @Override public void onServiceConnected(ComponentName name, IBinder binder) {
            synchronized (Karoo.this) {
                system = IKarooSystem.Stub.asInterface(binder);
                for (Map.Entry<String, Abo> e : abos.entrySet()) anmelden(e.getKey(), e.getValue());
            }
        }

        @Override public void onServiceDisconnected(ComponentName name) {
            synchronized (Karoo.this) { system = null; }
        }

        // Ab Android 8; ohne @Override, weil gegen API 23 gebaut wird.
        public void onBindingDied(ComponentName name) {
            synchronized (Karoo.this) { system = null; gebunden = false; }
            try { ctx.unbindService(this); } catch (Exception ignored) { }
            verbinde();
        }
    };

    synchronized void verbinde() {
        if (gebunden) return;
        Intent i = new Intent("KarooSystem");
        i.setComponent(new ComponentName("io.hammerhead.appstore", "io.hammerhead.appstore.service.AppStoreService"));
        i.putExtra("package", ctx.getPackageName());
        try {
            gebunden = ctx.bindService(i, verbindung, Context.BIND_AUTO_CREATE);
            if (!gebunden) ctx.unbindService(verbindung);
        } catch (Exception e) {
            Log.w(TAG, "Karoo-System nicht erreichbar", e);
        }
    }

    synchronized void trenne() {
        if (gebunden) try { ctx.unbindService(verbindung); } catch (Exception ignored) { }
        gebunden = false;
        system = null;
    }

    /** Gibt false zurück, wenn das Karoo-System nicht verbunden ist. */
    synchronized boolean sende(String json) {
        if (system == null) return false;
        try { system.dispatchEffect(bundle(ctx, json)); return true; }
        catch (Exception e) { Log.w(TAG, "Nicht gesendet", e); return false; }
    }

    synchronized boolean verbunden() { return system != null; }

    static Bundle bundle(Context c, String json) {
        Bundle b = new Bundle();
        b.putString("value", json);
        b.putString("package", c.getPackageName());
        return b;
    }

    static String typ(String name) { return "{\"type\":\"" + MODELS + name + "\"}"; }

    synchronized String abonniere(String params, final Ereignis ziel) {
        final String id = UUID.randomUUID().toString();
        Abo a = new Abo();
        a.params = params;
        a.handler = new IHandler.Stub() {
            @Override public void onNext(Bundle b) {
                try {
                    String s = b.getString("value");
                    if (s != null) ziel.an(new JSONObject(s));
                } catch (Throwable t) {
                    Log.w(TAG, "Ereignis nicht lesbar", t);
                }
            }

            @Override public void onError(String msg) {
                Log.w(TAG, "Karoo meldet: " + msg);
                kuendige(id);
                ziel.ende(msg);
            }

            @Override public void onComplete() { kuendige(id); ziel.ende(null); }
        };
        abos.put(id, a);
        if (system != null) anmelden(id, a);
        return id;
    }

    private void anmelden(String id, Abo a) {
        try { system.addEventConsumer(id, bundle(ctx, a.params), a.handler); }
        catch (Exception e) { Log.w(TAG, "Abo fehlgeschlagen", e); }
    }

    synchronized void kuendige(String id) {
        if (abos.remove(id) == null || system == null) return;
        try { system.removeEventConsumer(id); } catch (Exception ignored) { }
    }
}
