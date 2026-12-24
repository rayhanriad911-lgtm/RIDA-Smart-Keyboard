package com.rida.smartkeyboard;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

/** Small offline English suggestion and typo-correction engine. */
public final class SmartTypingEngine {
    private static final String[] WORDS = (
        "about above after again all also always am an and any are around as ask at " +
        "back because become before best better between big but by call can change " +
        "check come could day different do does doing done down each even every " +
        "example feel few find first for from get give go good great had has have " +
        "he help her here him his home how I if in into is it its just know like " +
        "little long look made make many may me more most much my new no not now " +
        "of off often on one only or other our out over people place please point " +
        "right said same say see she should show small so some something still " +
        "such take tell than that the their them then there these they thing think " +
        "this those through time to too try two under up us use very want was way " +
        "we well were what when where which who why will with without would yes you " +
        "your hello thanks thank welcome today tomorrow yesterday morning evening " +
        "keyboard typing phone android bangladesh bangla english avro"
    ).split("\\s+");

    private static final Map<String,String> CORRECTIONS = new LinkedHashMap<>();
    static {
        CORRECTIONS.put("teh", "the");
        CORRECTIONS.put("adn", "and");
        CORRECTIONS.put("becuase", "because");
        CORRECTIONS.put("recieve", "receive");
        CORRECTIONS.put("definately", "definitely");
        CORRECTIONS.put("seperate", "separate");
        CORRECTIONS.put("thier", "their");
        CORRECTIONS.put("wierd", "weird");
        CORRECTIONS.put("dont", "don't");
        CORRECTIONS.put("cant", "can't");
        CORRECTIONS.put("wont", "won't");
        CORRECTIONS.put("im", "I'm");
    }

    private SmartTypingEngine() {}

    public static String correct(String word) {
        if (word == null) return null;
        String replacement = CORRECTIONS.get(word.toLowerCase(Locale.ROOT));
        if (replacement == null) return word;
        if (!word.isEmpty() && Character.isUpperCase(word.charAt(0))
                && !replacement.isEmpty()) {
            return Character.toUpperCase(replacement.charAt(0)) + replacement.substring(1);
        }
        return replacement;
    }

    public static String[] suggestions(String prefix) {
        if (prefix == null || prefix.isEmpty()) return new String[0];
        String p = prefix.toLowerCase(Locale.ROOT);
        ArrayList<String> result = new ArrayList<>();
        for (String word : WORDS) {
            if (word.startsWith(p) && !result.contains(word)) {
                result.add(word);
                if (result.size() == 3) break;
            }
        }
        String corrected = correct(p);
        if (!corrected.equals(p) && !result.contains(corrected)) result.add(0, corrected);
        return result.toArray(new String[0]);
    }
}
