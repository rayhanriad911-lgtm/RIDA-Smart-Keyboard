package com.rida.smartkeyboard;

import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Offline Bengali phonetic input engine.
 * Converts common Avro-style Latin sequences into Bengali letters and vowel signs.
 * It is intentionally offline and does not transmit typed text.
 */
public final class BengaliTransliterator {
    private static final Map<String, String> WORDS = new LinkedHashMap<>();
    private static final String[][] CONSONANTS = {
        {"ksh","ক্ষ"},{"ngksh","ঙ্ক্ষ"},{"ng","ঙ"},{"nj","ঞ্জ"},{"nc","ঞ্চ"},
        {"chh","ছ"},{"ch","চ"},{"sh","শ"},{"ss","ষ"},{"s","স"},
        {"kh","খ"},{"gh","ঘ"},{"jh","ঝ"},{"th","থ"},{"dh","ধ"},
        {"ph","ফ"},{"bh","ভ"},{"th","থ"},{"rh","ঢ়"},{"rh","ঢ়"},
        {"kkh","ক্ষ"},{"gy","জ্ঞ"},{"gn","জ্ঞ"},{"k","ক"},{"g","গ"},
        {"j","জ"},{"t","ত"},{"d","দ"},{"n","ন"},{"p","প"},{"f","ফ"},
        {"b","ব"},{"m","ম"},{"r","র"},{"l","ল"},{"h","হ"},{"ড়","ড়"},
        {"R","ড়"},{"ঢ়","ঢ়"},{"y","য়"},{"w","ও"},{"v","ভ"},{"x","ক্স"},
        {"q","ক"},{"z","য"}
    };
    private static final String[][] VOWELS = {
        {"au","ঔ","ৌ"},{"ou","ঔ","ৌ"},{"oi","ঐ","ৈ"},{"ai","ঐ","ৈ"},
        {"aa","আ","া"},{"a","অ","া"},{"ee","ঈ","ী"},{"ii","ঈ","ী"},
        {"i","ই","ি"},{"uu","ঊ","ূ"},{"oo","ঊ","ূ"},{"u","উ","ু"},
        {"ri","ঋ","ৃ"},{"e","এ","ে"},{"O","ও","ো"},{"o","ও","ো"}
    };

    static {
        add("ami","আমি"); add("tumi","তুমি"); add("apni","আপনি");
        add("valo","ভালো"); add("bhalo","ভালো"); add("bangla","বাংলা");
        add("bangladesh","বাংলাদেশ"); add("kemon","কেমন"); add("achi","আছি");
        add("ache","আছে"); add("korbo","করবো"); add("koro","করো");
        add("korte","করতে"); add("amar","আমার"); add("tomar","তোমার");
        add("dhonnobad","ধন্যবাদ"); add("hoy","হয়"); add("na","না");
        add("ki","কি"); add("theke","থেকে"); add("jonno","জন্য");
        add("ekta","একটা"); add("eta","এটা"); add("sob","সব");
        add("manush","মানুষ"); add("বাংলা","বাংলা"); add("bari","বাড়ি");
        add("kotha","কথা"); add("kaj","কাজ"); add("somoy","সময়");
        add("dorkar","দরকার"); add("chai","চাই"); add("hobe","হবে");
        add("hoyechhe","হয়েছে"); add("hoche","হচ্ছে"); add("keno","কেন");
        add("kintu","কিন্তু"); add("ami ki","আমি কি");
    }
    private static void add(String latin, String bangla) { WORDS.put(latin, bangla); }
    private BengaliTransliterator() {}

    public static String convert(String input) {
        if (input == null || input.isEmpty()) return "";
        String original = input;
        String lower = input.toLowerCase(Locale.ROOT);
        String known = WORDS.get(lower);
        if (known != null) return known;

        StringBuilder out = new StringBuilder();
        int i = 0;
        boolean previousConsonant = false;
        while (i < lower.length()) {
            if (!Character.isLetter(lower.charAt(i))) {
                out.append(lower.charAt(i++));
                previousConsonant = false;
                continue;
            }
            Match vowel = match(VOWELS, lower, i);
            if (vowel != null) {
                out.append(previousConsonant ? vowel.dependent : vowel.independent);
                i += vowel.key.length();
                previousConsonant = false;
                continue;
            }
            Match consonant = match(CONSONANTS, lower, i);
            if (consonant != null) {
                out.append(consonant.independent);
                i += consonant.key.length();
                previousConsonant = true;
                continue;
            }
            out.append(lower.charAt(i++));
            previousConsonant = false;
        }
        return out.toString();
    }

    /** Returns distinct local word candidates for the current Latin prefix. */
    public static String[] suggestions(String prefix) {
        if (prefix == null || prefix.isEmpty()) return new String[0];
        String p = prefix.toLowerCase(Locale.ROOT);
        java.util.ArrayList<String> result = new java.util.ArrayList<>();
        String exact = WORDS.get(p);
        if (exact != null) result.add(exact);
        for (Map.Entry<String, String> entry : WORDS.entrySet()) {
            if (entry.getKey().startsWith(p) && !result.contains(entry.getValue())) {
                result.add(entry.getValue());
            }
            if (result.size() >= 4) break;
        }
        String phonetic = convert(prefix);
        if (!result.contains(phonetic)) result.add(phonetic);
        if (!result.contains(p)) result.add(p);
        return result.toArray(new String[0]);
    }

    private static Match match(String[][] table, String text, int at) {
        for (String[] row : table) {
            if (text.startsWith(row[0].toLowerCase(Locale.ROOT), at)) {
                if (row.length == 3) return new Match(row[0], row[1], row[2]);
                return new Match(row[0], row[1], row[1]);
            }
        }
        return null;
    }
    private static final class Match {
        final String key, independent, dependent;
        Match(String key, String independent, String dependent) {
            this.key = key; this.independent = independent; this.dependent = dependent;
        }
    }
}
