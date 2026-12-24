package com.rida.smartkeyboard;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Offline Avro-style Bengali phonetic engine.
 *
 * Pattern and dictionary data are derived from @subhesadek/avro-phonetic
 * under the Mozilla Public License 2.0. See the included notices.
 */
public final class BengaliTransliterator {
    private static final Map<String, String> WORDS = new LinkedHashMap<>();
    static {
        for (String[] entry : AvroPatternData.DICTIONARY) WORDS.put(entry[0], entry[1]);
    }

    private BengaliTransliterator() {}

    public static String convert(String input) {
        if (input == null || input.isEmpty()) return "";
        StringBuilder result = new StringBuilder();
        int index = 0;
        while (index < input.length()) {
            int start = index;
            boolean latin = isAsciiLetter(input.charAt(index));
            while (index < input.length() && isAsciiLetter(input.charAt(index)) == latin) index++;
            String token = input.substring(start, index);
            if (latin) {
                String known = WORDS.get(token.toLowerCase(Locale.ROOT));
                result.append(known != null ? known : phoneticParse(token));
            } else {
                result.append(phoneticParse(token));
            }
        }
        String output = result.toString().replace(AvroPatternData.IMPLICIT_A_MARKER, "");
        return Normalizer.normalize(output, Normalizer.Form.NFC);
    }

    public static String[] suggestions(String prefix) {
        if (prefix == null || prefix.isEmpty()) return new String[0];
        String p = prefix.toLowerCase(Locale.ROOT);
        ArrayList<String> result = new ArrayList<>();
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

    private static String phoneticParse(String input) {
        StringBuilder bangla = new StringBuilder();
        int pos = 0;
        while (pos < input.length()) {
            String[] match = findMatch(input, pos);
            if (match == null) {
                char current = input.charAt(pos);
                if (current >= 'A' && current <= 'Z') {
                    String lowered = input.substring(0, pos) +
                            Character.toLowerCase(current) + input.substring(pos + 1);
                    match = findMatch(lowered, pos);
                }
            }
            if (match == null) {
                bangla.append(input.charAt(pos++));
                continue;
            }
            String replacement = match[1];
            if (!match[2].isEmpty() && conditionMatches(match, input, pos)) {
                replacement = match[6];
            }
            if (endsInBanglaConsonant(bangla) && startsWithBanglaConsonant(replacement)) {
                bangla.append('্');
            }
            bangla.append(replacement);
            pos += match[0].length();
        }
        return bangla.toString();
    }

    private static String[] findMatch(String input, int pos) {
        for (String[] pattern : AvroPatternData.PATTERNS) {
            String find = pattern[0];
            if (input.startsWith(find, pos)) return pattern;
        }
        return null;
    }

    private static boolean conditionMatches(String[] pattern, String input, int pos) {
        String type = pattern[2], scope = pattern[3], value = pattern[4];
        int check = type.equals("prefix") ? pos - 1 : pos + pattern[0].length();
        String ch = check < 0 || check >= input.length() ? "" : String.valueOf(input.charAt(check));
        boolean result;
        switch (scope) {
            case "vowel": result = isVowel(ch); break;
            case "consonant": result = isConsonant(ch); break;
            case "punctuation": result = isPunctuation(ch); break;
            case "exact": result = ch.equals(value); break;
            default: result = false;
        }
        return Boolean.parseBoolean(pattern[5]) ? !result : result;
    }

    private static boolean isVowel(String value) {
        return value.length() == 1 && "aeiouAEIOU".indexOf(value.charAt(0)) >= 0;
    }
    private static boolean isConsonant(String value) {
        return value.length() == 1 && isAsciiLetter(value.charAt(0)) && !isVowel(value);
    }
    private static boolean isPunctuation(String value) {
        return value.isEmpty() || !isAsciiLetter(value.charAt(0));
    }
    private static boolean isAsciiLetter(char c) {
        return (c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z');
    }
    private static boolean isBanglaConsonant(char c) {
        return (c >= 'ক' && c <= 'হ') || c == 'ড়' || c == 'ঢ়' || c == 'য়';
    }
    private static boolean endsInBanglaConsonant(StringBuilder text) {
        if (text.length() == 0) return false;
        char last = text.charAt(text.length() - 1);
        if (isBanglaConsonant(last)) return true;
        return last == '়' && text.length() >= 2 && isBanglaConsonant(text.charAt(text.length() - 2));
    }
    private static boolean startsWithBanglaConsonant(String text) {
        return text != null && !text.isEmpty() && isBanglaConsonant(text.charAt(0));
    }
}
