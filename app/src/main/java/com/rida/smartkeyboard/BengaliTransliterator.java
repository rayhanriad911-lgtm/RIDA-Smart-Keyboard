package com.rida.smartkeyboard;

import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

/** Offline, privacy-friendly phonetic transliteration helper. */
public final class BengaliTransliterator {
    private static final Map<String, String> WORDS = new LinkedHashMap<>();
    private static final String[][] TOKENS = {
        {"ksh","ক্ষ"},{"chh","ছ"},{"sh","শ"},{"kh","খ"},{"gh","ঘ"},{"ch","চ"},{"jh","ঝ"},
        {"th","থ"},{"dh","ধ"},{"ph","ফ"},{"bh","ভ"},{"ng","ং"},{"ny","ঞ"},
        {"aa","আ"},{"ee","ঈ"},{"ii","ঈ"},{"oo","ঊ"},{"ou","ঔ"},
        {"a","অ"},{"b","ব"},{"c","চ"},{"d","দ"},{"e","এ"},{"f","ফ"},{"g","গ"},{"h","হ"},
        {"i","ই"},{"j","জ"},{"k","ক"},{"l","ল"},{"m","ম"},{"n","ন"},{"o","ও"},{"p","প"},
        {"q","ক"},{"r","র"},{"s","স"},{"t","ত"},{"u","উ"},{"v","ভ"},{"w","ও"},{"x","ক্স"},
        {"y","য়"},{"z","জ"}
    };
    static {
        WORDS.put("ami","আমি"); WORDS.put("tumi","তুমি"); WORDS.put("apni","আপনি");
        WORDS.put("valo","ভালো"); WORDS.put("bhalo","ভালো"); WORDS.put("bangla","বাংলা");
        WORDS.put("kemon","কেমন"); WORDS.put("achi","আছি"); WORDS.put("ache","আছে");
        WORDS.put("korbo","করবো"); WORDS.put("koro","করো"); WORDS.put("korte","করতে");
        WORDS.put("amar","আমার"); WORDS.put("tomar","তোমার"); WORDS.put("dhonnobad","ধন্যবাদ");
        WORDS.put("hoy","হয়"); WORDS.put("na","না"); WORDS.put("ki","কি");
        WORDS.put("theke","থেকে"); WORDS.put("jonno","জন্য"); WORDS.put("ekta","একটা");
        WORDS.put("eta","এটা"); WORDS.put("sob","সব"); WORDS.put("manush","মানুষ");
    }
    private BengaliTransliterator() {}
    public static String convert(String input) {
        if (input == null || input.isEmpty()) return "";
        String word = input.toLowerCase(Locale.ROOT);
        String known = WORDS.get(word);
        if (known != null) return known;
        StringBuilder out = new StringBuilder();
        for (int i = 0; i < word.length();) {
            boolean matched = false;
            for (String[] token : TOKENS) {
                if (word.startsWith(token[0], i)) {
                    out.append(token[1]); i += token[0].length(); matched = true; break;
                }
            }
            if (!matched) { out.append(word.charAt(i)); i++; }
        }
        return out.toString();
    }
}
