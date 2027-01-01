package de.karoohintergrund;

import android.content.ContentProvider;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.MatrixCursor;
import android.net.Uri;
import android.os.Binder;
import android.os.ParcelFileDescriptor;
import android.os.Process;
import android.provider.OpenableColumns;

import java.io.File;
import java.io.FileNotFoundException;

/** Gibt genau ein Bild, den Hintergrund, nur lesend an das Karoo-System heraus. */
public class BildAnbieter extends ContentProvider {
    static File datei(Context c) { return new File(c.getFilesDir(), "hintergrund.jpg"); }

    @Override public boolean onCreate() { return true; }

    @Override public String getType(Uri u) { return "image/jpeg"; }

    @Override public ParcelFileDescriptor openFile(Uri u, String modus) throws FileNotFoundException {
        if (!"r".equals(modus)) throw new FileNotFoundException("nur lesen");
        ParcelFileDescriptor p = ParcelFileDescriptor.open(datei(getContext()), ParcelFileDescriptor.MODE_READ_ONLY);
        // Merken, dass ein anderes Programm das Bild geholt hat.
        if (Binder.getCallingUid() != Process.myUid()) {
            getContext().getSharedPreferences("b", 0).edit().putLong("geholt", System.currentTimeMillis()).apply();
        }
        return p;
    }

    @Override public Cursor query(Uri u, String[] spalten, String w, String[] wa, String s) {
        String[] k = spalten == null ? new String[] {OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE} : spalten;
        Object[] r = new Object[k.length];
        for (int i = 0; i < k.length; i++) {
            if (OpenableColumns.DISPLAY_NAME.equals(k[i])) r[i] = "hintergrund.jpg";
            else if (OpenableColumns.SIZE.equals(k[i])) r[i] = datei(getContext()).length();
        }
        MatrixCursor c = new MatrixCursor(k);
        c.addRow(r);
        return c;
    }

    @Override public Uri insert(Uri u, ContentValues v) { return null; }

    @Override public int delete(Uri u, String w, String[] a) { return 0; }

    @Override public int update(Uri u, ContentValues v, String w, String[] a) { return 0; }
}
