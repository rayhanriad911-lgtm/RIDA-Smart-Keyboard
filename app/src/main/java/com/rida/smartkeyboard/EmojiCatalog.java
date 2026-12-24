package com.rida.smartkeyboard;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;

/** Compact Unicode emoji categories used by the in-keyboard picker. */
public final class EmojiCatalog {
    public static final String[] NAMES = {"Recent","Smileys & People","Animals & Nature","Food & Drink","Activities","Travel & Places","Objects","Symbols","Flags"};
    public static final String[] ICONS = {"◷","😀","🐻","🍎","⚽","🚗","💡","❤️","🏳️"};
    private static final String[][] DATA = {
        {},
        {"😀","😃","😄","😁","😆","😅","😂","🤣","😊","😍","🥰","😘","😎","🥳","😭","😡","🤔","🙏","👍","👏","👋","💪","🫶","👨","👩","👶","👪"},
        {"🐶","🐱","🐭","🐹","🐰","🦊","🐻","🐼","🐨","🐯","🦁","🐮","🐷","🐸","🐵","🐔","🐧","🦆","🦅","🦉","🦋","🐝","🐢","🐍","🐙","🐬","🐳","🦈","🌸","🌹","🌻","🌳","🍀","🌈"},
        {"🍏","🍎","🍐","🍊","🍋","🍌","🍉","🍇","🍓","🫐","🍒","🍑","🥭","🍍","🥥","🥝","🍅","🥑","🥦","🥕","🌽","🍞","🧀","🥚","🍳","🍔","🍟","🍕","🌭","🍿","🍩","🍪","🎂","🍫","☕","🧋"},
        {"⚽","🏀","🏈","⚾","🎾","🏐","🏉","🥏","🎱","🏓","🏸","🥊","🥋","🎯","🏆","🥇","🎮","🎲","🎸","🎹","🎤","🎧","🎨","🎬"},
        {"🚗","🚕","🚌","🚎","🏎️","🚓","🚑","🚒","🚲","🏍️","✈️","🚀","🚢","⛵","🚉","🚆","🚇","🚁","🌍","🌎","🌏","🗺️","🏖️","🏕️","🏠","🏰","🕌","🛕"},
        {"⌚","📱","💻","⌨️","🖥️","🖨️","📷","📹","📺","📻","🔋","💡","🔦","💰","💳","🔧","🔨","⚙️","📚","✉️","📦","🎁","🛒"},
        {"❤️","🧡","💛","💚","💙","🩵","💜","🖤","🤍","🤎","💔","💕","💞","💓","💗","💖","💘","💝","☮️","✝️","☪️","🕉️","♻️","⚠️","✅","❌","⭐","✨","🔥","💯","©️","®️"},
        {"🏳️","🏴","🏁","🚩","🇧🇩","🇺🇸","🇬🇧","🇮🇳","🇵🇰","🇨🇦","🇦🇺","🇯🇵","🇰🇷","🇨🇳","🇸🇦","🇦🇪","🇹🇷","🇫🇷","🇩🇪","🇮🇹","🇧🇷","🇳🇵","🇱🇰"}
    };
    public static String[] get(int category) {
        if (category == 0) return new String[0];
        return Arrays.copyOf(DATA[Math.max(1, Math.min(category, DATA.length-1))], DATA[Math.max(1, Math.min(category, DATA.length-1))].length);
    }
    private EmojiCatalog() {}
}