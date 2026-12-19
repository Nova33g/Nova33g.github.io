package eg.istamea.app;

import android.content.ContentProvider;
import android.content.ContentValues;
import android.database.Cursor;
import android.database.MatrixCursor;
import android.net.Uri;
import android.os.ParcelFileDescriptor;
import android.provider.OpenableColumns;

import java.io.File;

/** Shares the downloaded update APK with the system installer (only that one file). */
public class ApkProvider extends ContentProvider {
    public static final String AUTHORITY = "eg.istamea.app.files";
    public static final String FILE_NAME = "update.apk";

    public static Uri uriFor(File f) {
        return new Uri.Builder().scheme("content").authority(AUTHORITY).appendPath(f.getName()).build();
    }

    private File fileFor(Uri uri) throws java.io.FileNotFoundException {
        String name = uri.getLastPathSegment();
        // only the single update file is served; anything else is refused
        if (name == null || !FILE_NAME.equals(name)) throw new java.io.FileNotFoundException("not served");
        File f = new File(getContext().getFilesDir(), FILE_NAME);
        try {
            String base = getContext().getFilesDir().getCanonicalPath();
            if (!f.getCanonicalPath().startsWith(base + File.separator)) {
                throw new java.io.FileNotFoundException("outside app dir");
            }
        } catch (java.io.IOException e) {
            throw new java.io.FileNotFoundException("bad path");
        }
        return f;
    }

    @Override public boolean onCreate() { return true; }

    @Override public ParcelFileDescriptor openFile(Uri uri, String mode) throws java.io.FileNotFoundException {
        return ParcelFileDescriptor.open(fileFor(uri), ParcelFileDescriptor.MODE_READ_ONLY);
    }

    @Override public Cursor query(Uri uri, String[] projection, String selection, String[] args, String sort) {
        String[] cols = projection != null ? projection : new String[]{OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE};
        MatrixCursor c = new MatrixCursor(cols, 1);
        Object[] row = new Object[cols.length];
        File f = null;
        try { f = fileFor(uri); } catch (Exception ignored) { }
        for (int i = 0; i < cols.length; i++) {
            if (OpenableColumns.DISPLAY_NAME.equals(cols[i])) row[i] = FILE_NAME;
            else if (OpenableColumns.SIZE.equals(cols[i])) row[i] = f != null ? f.length() : 0;
            else row[i] = null;
        }
        c.addRow(row);
        return c;
    }

    @Override public String getType(Uri uri) { return "application/vnd.android.package-archive"; }

    @Override public Uri insert(Uri uri, ContentValues values) { return null; }

    @Override public int delete(Uri uri, String selection, String[] args) { return 0; }

    @Override public int update(Uri uri, ContentValues values, String selection, String[] args) { return 0; }
}
