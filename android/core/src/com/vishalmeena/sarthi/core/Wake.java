package com.vishalmeena.sarthi.core;

import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Whether somebody speaks to Zoya. While the microphone is on, talk in the room and the television are heard too, so
 * a sentence only counts when it begins with her name: "Zoya, open the clock", "hey Zoya", "suno Zoya ji".
 * A name later in the sentence does not count, because "call Zoya" may well be about somebody else.
 */
public final class Wake {
    public static final String NAME = "Zoya";

    /** The name as speech recognisers write it. Not "soya", which is Hindi for slept. */
    private static final String HEARD = "zoya+h?|zoiya|zoia|zoea|zoyya|joya|jhoya"
            + "|(?:\u091c\u093c|\u095b|\u091c)\u094b(?:\u092f\u093c?|\u095f)?(?:\u093e|\u0906)";
    private static final String BEFORE = "(?:(?:hey|hay|hi|hello|ok|okay|oh|o|suno|sun|sunno|are|arre|arey|acha|accha|haan|please|namaste"
            + "|\u0939\u0947|\u0939\u093e\u092f|\u0939\u0947\u0932\u094b|\u0913\u0915\u0947|\u0913|\u0938\u0941\u0928\u094b|\u0938\u0941\u0928|\u0905\u0930\u0947|\u0905\u091a\u094d\u091b\u093e|\u0928\u092e\u0938\u094d\u0924\u0947)[\\s,]+){0,2}";
    private static final Pattern CALLED = Pattern.compile("^\\s*" + BEFORE + "(?:" + HEARD + ")(?=[\\s,.!?:\u0964-]|$)(?:\\s+(?:ji|\u091c\u0940)(?=[\\s,.!?\u0964]|$))?[\\s,.!?:\u0964-]*(.*)$", Pattern.DOTALL);

    private Wake() {}

    /** What was said after her name, empty when only the name was said, or null when nobody spoke to her. */
    public static String after(String said) {
        if (said == null) return null;
        // Only the letters' size changes, so the rest can be cut from what was really said.
        Matcher m = CALLED.matcher(said.toLowerCase(Locale.ROOT));
        if (!m.matches()) return null;
        return said.length() == said.toLowerCase(Locale.ROOT).length() ? said.substring(m.start(1)).trim() : m.group(1).trim();
    }

    /**
     * The same for a sentence in which the little listener on the phone has already heard her name. A recogniser may then
     * still write it as another word, but only a sentence that begins with that word is for her: "soya, open the clock",
     * and not "main kal soya nahi".
     */
    public static String called(String said) {
        String s = after(said);
        if (s != null || said == null) return s;
        Matcher m = ALMOST.matcher(said.toLowerCase(Locale.ROOT));
        return m.matches() ? said.length() == said.toLowerCase(Locale.ROOT).length() ? said.substring(m.start(1)).trim() : m.group(1).trim() : null;
    }

    private static final Pattern ALMOST = Pattern.compile("^\\s*" + BEFORE + "(?:soya|soyaa|soia|zoey?|zoe ya|zora|joy ?a|goya|zoha|\u0938\u094b\u092f\u093e|\u091c\u094b \u0906\u092f\u093e|\u091c\u093c\u094b\u0939\u093e)(?=[\\s,.!?:\u0964-]|$)[\\s,.!?:\u0964-]*(.*)$", Pattern.DOTALL);

    /** The same, looking also at the other ways the recogniser may have heard it. */
    public static String after(String said, List<String> others) {
        String s = after(said);
        if (s != null || others == null) return s;
        for (String o : others) if ((s = after(o)) != null) return s;
        return null;
    }
}
