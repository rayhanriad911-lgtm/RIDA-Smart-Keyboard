package com.rida.smartkeyboard;

import org.junit.Test;
import static org.junit.Assert.*;

public class BengaliTransliteratorTest {
    @Test public void convertsCommonBanglaWords() {
        assertEquals("আমি", BengaliTransliterator.convert("ami"));
        assertEquals("তুমি", BengaliTransliterator.convert("tumi"));
        assertEquals("বাংলা", BengaliTransliterator.convert("bangla"));
        assertEquals("বাংলাদেশ", BengaliTransliterator.convert("bangladesh"));
        assertEquals("ভালো", BengaliTransliterator.convert("bhalo"));
        assertEquals("ধন্যবাদ", BengaliTransliterator.convert("dhonnobad"));
    }
    @Test public void convertsIndependentAndDependentVowels() {
        assertEquals("ক", BengaliTransliterator.convert("k"));
        assertEquals("কা", BengaliTransliterator.convert("ka"));
        assertEquals("কি", BengaliTransliterator.convert("ki"));
        assertEquals("কে", BengaliTransliterator.convert("ke"));
        assertEquals("কো", BengaliTransliterator.convert("ko"));
    }
    @Test public void handlesEmptyAndUnknownInput() {
        assertEquals("", BengaliTransliterator.convert(""));
        assertEquals("@", BengaliTransliterator.convert("@"));
    }
    @Test public void suggestionsAreUniqueAndIncludeBanglaCandidate() {
        String[] choices = BengaliTransliterator.suggestions("ami");
        assertTrue(java.util.Arrays.asList(choices).contains("আমি"));
        assertEquals(choices.length, new java.util.HashSet<>(java.util.Arrays.asList(choices)).size());
    }
}
