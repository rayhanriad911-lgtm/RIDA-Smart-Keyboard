package com.rida.smartkeyboard;

import org.junit.Test;
import static org.junit.Assert.assertEquals;

public class BengaliTransliteratorTest {
    @Test public void convertsCommonBanglaWords() {
        assertEquals("আমি", BengaliTransliterator.convert("ami"));
        assertEquals("তুমি", BengaliTransliterator.convert("tumi"));
        assertEquals("বাংলা", BengaliTransliterator.convert("bangla"));
        assertEquals("ভালো", BengaliTransliterator.convert("bhalo"));
        assertEquals("ধন্যবাদ", BengaliTransliterator.convert("dhonnobad"));
    }
    @Test public void handlesEmptyAndUnknownInput() {
        assertEquals("", BengaliTransliterator.convert(""));
        assertEquals("xyz", BengaliTransliterator.convert("xyz"));
    }
}
