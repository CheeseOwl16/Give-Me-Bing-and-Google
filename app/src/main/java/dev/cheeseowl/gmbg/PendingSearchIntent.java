package dev.cheeseowl.gmbg;

import android.app.Activity;
import android.content.Intent;

/**
 * XiaomiSearch.onCreate hands the browser intent to a caller-supplied PendingIntent when the
 * extra {@code web_search_pendingintent} is present, which bypasses V2.p1.F and therefore the
 * engine/browser takeover. Dropping the extra makes the activity fall back to its normal
 * p1.F path, where ContextMenuSearch already rewrites the final browser intent.
 */
final class PendingSearchIntent {
    private static final String EXTRA = "web_search_pendingintent";

    static void strip(FeatureState flags, Object activityObj) {
        if (!(activityObj instanceof Activity)) return;
        if (flags == null || !flags.valid() || !flags.engine()) return;
        Intent intent = ((Activity) activityObj).getIntent();
        if (intent == null) return;
        String action = intent.getAction();
        if (!Intent.ACTION_SEARCH.equals(action) && !Intent.ACTION_WEB_SEARCH.equals(action)) return;
        if (intent.hasExtra(EXTRA)) intent.removeExtra(EXTRA);
    }

    private PendingSearchIntent() {}
}
