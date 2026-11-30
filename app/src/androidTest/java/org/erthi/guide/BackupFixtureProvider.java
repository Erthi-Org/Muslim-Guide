package org.erthi.guide;

import android.content.ContentProvider;
import android.content.ContentValues;
import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.os.ParcelFileDescriptor;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;

public final class BackupFixtureProvider extends ContentProvider {
    static final String AUTHORITY = "org.erthi.guide.test.backup-fixture";
    private static final String VALID = "{\"schema\":1,\"favorites\":[],\"goals\":[],\"finishedGoals\":[],"
        + "\"completedActivities\":[],\"completedReadings\":[],\"bookmarks\":[\"2:43\"],\"positions\":{}}";

    static boolean supports(Uri uri) {
        if (!AUTHORITY.equals(uri.getAuthority()) || uri.getPathSegments().size() != 1) return false;
        return Arrays.asList("Valid", "Truncated", "Malformed", "Oversized", "Duplicate", "Interrupted",
            "Incompatible", "Export")
            .contains(uri.getLastPathSegment());
    }

    @Override public boolean onCreate() { return true; }

    @Override
    public ParcelFileDescriptor openFile(Uri uri, String mode) throws FileNotFoundException {
        if (!supports(uri)) throw new FileNotFoundException();
        if ("Export".equals(uri.getLastPathSegment())) {
            File output = new File(getContext().getCacheDir(), "fixture-export.json");
            if ("r".equals(mode)) return ParcelFileDescriptor.open(output, ParcelFileDescriptor.MODE_READ_ONLY);
            if ("wt".equals(mode)) return ParcelFileDescriptor.open(output, ParcelFileDescriptor.MODE_WRITE_ONLY
                | ParcelFileDescriptor.MODE_CREATE | ParcelFileDescriptor.MODE_TRUNCATE);
            throw new FileNotFoundException();
        }
        if (!"r".equals(mode)) throw new FileNotFoundException();
        try {
            ParcelFileDescriptor[] pipe = ParcelFileDescriptor.createReliablePipe();
            new Thread(() -> writeFixture(uri, pipe[1]), "fixture-backup-stream").start();
            return pipe[0];
        } catch (IOException cause) {
            FileNotFoundException error = new FileNotFoundException("Could not create fixture pipe");
            error.initCause(cause);
            throw error;
        }
    }

    private void writeFixture(Uri uri, ParcelFileDescriptor writer) {
        String fixture = uri.getLastPathSegment();
        try (ParcelFileDescriptor.AutoCloseOutputStream stream =
                new ParcelFileDescriptor.AutoCloseOutputStream(writer)) {
            switch (fixture) {
                case "Truncated":
                case "Interrupted":
                    stream.write(VALID.substring(0, VALID.length() - 2).getBytes(StandardCharsets.UTF_8));
                    if ("Interrupted".equals(fixture)) {
                        getContext().revokeUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION);
                        writer.closeWithError("Fixture provider stopped during transfer");
                    }
                    break;
                case "Malformed":
                    stream.write('[');
                    break;
                case "Duplicate":
                    stream.write(VALID.replace("[\"2:43\"]", "[\"2:43\",\"2:43\"]").getBytes(StandardCharsets.UTF_8));
                    break;
                case "Incompatible":
                    stream.write(VALID.replace("\"schema\":1", "\"schema\":2").getBytes(StandardCharsets.UTF_8));
                    break;
                case "Oversized":
                    byte[] chunk = new byte[4096];
                    Arrays.fill(chunk, (byte) ' ');
                    for (int i = 0; i < 16; i++) stream.write(chunk);
                    break;
                default:
                    stream.write(VALID.getBytes(StandardCharsets.UTF_8));
            }
        } catch (IOException ignored) {
            // A bounded reader may close its end while the provider is still writing.
        }
    }

    @Override public String getType(Uri uri) { return "application/json"; }
    @Override public Cursor query(Uri uri, String[] projection, String selection, String[] args, String order) {
        return null;
    }
    @Override public Uri insert(Uri uri, ContentValues values) { throw new UnsupportedOperationException(); }
    @Override public int delete(Uri uri, String selection, String[] args) { throw new UnsupportedOperationException(); }
    @Override public int update(Uri uri, ContentValues values, String selection, String[] args) {
        throw new UnsupportedOperationException();
    }
}
