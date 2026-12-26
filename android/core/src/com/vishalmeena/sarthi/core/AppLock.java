package com.vishalmeena.sarthi.core;

import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Tells the lock in front of an app: the one a phone maker offers, a separate app lock, or the app's own. Only the person
 * opens it. Zoya never types into it, tries it or goes around it. She waits, and goes on when it is open.
 */
public final class AppLock {
    private static final Pattern LOCKERS = Pattern.compile("(?i).*(app\\.?lock(er)?|applock|lockapp|securitycenter|safecenter|oppo\\.safe|iqoo\\.secure|vivo\\.(secure|abe)|oplus\\.(safecenter|applock)|sp\\.protector|privacysafe).*");
    private static final Pattern WORDS = Pattern.compile("(?s).*\\b((enter|draw|confirm|type|use|verify|scan|touch)( with)?( your| the| app| screen| lock| phone| device| or| fingerprint| face){0,4} (pin|pattern|password|passcode|fingerprint|finger|face|fingerprint sensor)"
            + "|app ?lock|(is|app|whatsapp|telegram|signal) locked|unlock (to|with|using|app)|unlock [a-z0-9 .]{2,24} to (continue|use|open)|forgot (pattern|password|pin)|use (pin|pattern|password)|fingerprint sensor)\\b.*");

    private AppLock() {}

    /** app is what is in front, wanted the app that was to be opened. A lock has little on it, and a page that only mentions one has more. */
    public static boolean is(Screen s, String wanted) {
        if (s == null) return false;
        String app = s.app == null ? "" : s.app;
        if (!app.equals(wanted) && LOCKERS.matcher(app).matches()) return true;
        StringBuilder all = new StringBuilder();
        int said = 0;
        for (Screen.Element e : s.elements) {
            if (Text.blank(e.text) && Text.blank(e.hint)) continue;
            // The keys of a number pad do not count.
            if (!Text.blank(e.text) && e.text.trim().length() < 3) continue;
            said++;
            all.append(' ').append(e.text == null ? "" : e.text).append(' ').append(e.hint == null ? "" : e.hint);
        }
        return said > 0 && said <= 9 && WORDS.matcher(all.toString().toLowerCase(Locale.ROOT)).matches();
    }
}
