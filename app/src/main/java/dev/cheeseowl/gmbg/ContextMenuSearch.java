package dev.cheeseowl.gmbg;

import android.app.SearchManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import java.net.URLEncoder;

/**
 * Context-menu "搜索" bypasses the normal QSB engine/browser path:
 * XiaomiSearch builds ACTION_SEARCH for the Xiaomi browser and calls V2.p1.F directly.
 * Rewrite only that exact final intent, and only when the user enabled engine takeover.
 */
final class ContextMenuSearch {
    private static final String BROWSER_PACKAGE = "com.android.browser";
    private static final String BROWSER_ACTIVITY = "com.android.browser.BrowserActivity";

    static Object[] rewrite(FeatureState flags, Object contextObj, Object intentObj) {
        if (!(contextObj instanceof Context) || !(intentObj instanceof Intent)) return null;
        Intent intent = (Intent) intentObj;
        String action = intent.getAction();
        if (!Intent.ACTION_SEARCH.equals(action) && !Intent.ACTION_WEB_SEARCH.equals(action)) return null;
        ComponentName target = intent.getComponent();
        boolean browserTarget = (target != null && BROWSER_PACKAGE.equals(target.getPackageName())) ||
            BROWSER_PACKAGE.equals(intent.getPackage());
        if (!browserTarget) return null;
        if (target != null && target.getClassName() != null &&
            !BROWSER_ACTIVITY.equals(target.getClassName())) return null;
        String query = intent.getStringExtra(SearchManager.QUERY);
        if (!validQuery(query) || flags == null || !flags.valid() || !flags.engine()) return null;

        Intent out = new Intent(Intent.ACTION_VIEW, Uri.parse(
            flags.choice().template.replace("{searchTerms}", encode(query))));
        if (!flags.browser()) out.setClassName(BROWSER_PACKAGE, BROWSER_ACTIVITY);
        out.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        return new Object[]{contextObj, out};
    }

    private static boolean validQuery(String value) {
        if (value == null || value.isEmpty() || value.length() > 4096) return false;
        for (int i = 0; i < value.length(); i++) {
            char ch = value.charAt(i);
            if (ch == '\0' || Character.isISOControl(ch)) return false;
        }
        return true;
    }

    private static String encode(String value) {
        try {
            return URLEncoder.encode(value, "UTF-8");
        } catch (java.io.UnsupportedEncodingException impossible) {
            throw new AssertionError(impossible);
        }
    }

    private ContextMenuSearch() {}
}
