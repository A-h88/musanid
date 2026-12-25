package com.musanid.helpdesk.ai;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Splits English or Arabic text into lower-case words and removes stop words. */
public final class Tokenizer {

    private static final Pattern WORD = Pattern.compile("[\\p{L}\\p{N}]+");

    private static final Set<String> STOP_WORDS = Set.of(
            "the", "a", "an", "is", "are", "was", "my", "i", "to", "of", "and", "in", "on",
            "it", "not", "for", "with", "me", "this", "that", "at", "be", "can", "from",
            "في", "من", "على", "عن", "الى", "إلى", "مع", "هذا", "هذه", "ما", "لا", "تم");

    private Tokenizer() {
    }

    public static List<String> tokenize(String text) {
        List<String> tokens = new ArrayList<>();
        if (text == null) {
            return tokens;
        }
        Matcher m = WORD.matcher(text.toLowerCase(Locale.ROOT));
        while (m.find()) {
            String w = m.group();
            if (w.length() > 1 && !STOP_WORDS.contains(w)) {
                tokens.add(stem(w));
            }
        }
        return tokens;
    }

    /**
     * Very light stemming so that "crashes", "crashing" and "crash" count as one word,
     * and Arabic "الطابعة" matches "طابعة".
     */
    static String stem(String w) {
        if (w.chars().allMatch(ch -> ch < 128)) {
            for (String suffix : new String[]{"ing", "ed", "es", "s"}) {
                if (w.length() > suffix.length() + 3 && w.endsWith(suffix)) {
                    return w.substring(0, w.length() - suffix.length());
                }
            }
            return w;
        }
        String r = w;
        if (r.startsWith("ال") && r.length() > 4) {
            r = r.substring(2);
        }
        if (r.endsWith("ة")) {
            r = r.substring(0, r.length() - 1) + "ه";
        }
        return r;
    }
}
