package org.erthi.guide;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.os.ResultReceiver;

public final class BackupFixtureGrantActivity extends Activity {
    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        Intent request = getIntent();
        ResultReceiver reply = request.getParcelableExtra("reply");
        try {
            Uri uri = Uri.parse("content://" + BackupFixtureProvider.AUTHORITY + "/" + request.getStringExtra("fixture"));
            if (!BackupFixtureProvider.supports(uri)) {
                if (reply != null) reply.send(RESULT_CANCELED, null);
                return;
            }
            int grant = Intent.FLAG_GRANT_READ_URI_PERMISSION;
            if ("Export".equals(uri.getLastPathSegment())) grant |= Intent.FLAG_GRANT_WRITE_URI_PERMISSION;
            if (request.getBooleanExtra("revoke", false)) {
                revokeUriPermission(uri, grant);
            } else {
                grantUriPermission("org.erthi.guide", uri, grant);
            }
            if (reply != null) reply.send(RESULT_OK, null);
        } finally {
            finish();
        }
    }
}
