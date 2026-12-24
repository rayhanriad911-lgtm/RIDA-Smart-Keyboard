package com.rida.smartkeyboard;

import org.junit.Test;
import static org.junit.Assert.*;

public class BengaliTransliteratorTest {
    @Test public void convertsCommonBanglaWords() {
        assertEquals("আমি", BengaliTransliterator.convert("ami"));
        assertEquals("তুমি", BengaliTransliterator.convert("tumi"));
        assertEquals("বাংলা", BengaliTransliterator.convert("bangla"));
        assertEquals("ভালো", BengaliTransliterator.convert("bhalo"));
        assertEquals("ধন্যবাদ", BengaliTransliterator.convert("dhonnobad"));
        assertEquals("খুব ভালো", BengaliTransliterator.convert("khub bhalo"));
    }
    @Test public void appliesAvroImplicitVowelAndConjunctRules() {
        assertEquals("হবে", BengaliTransliterator.convert("hobe"));
        assertEquals("মন", BengaliTransliterator.convert("mon"));
        assertEquals("কর", BengaliTransliterator.convert("kor"));
        assertEquals("বসেন", BengaliTransliterator.convert("bosen"));
        assertEquals("ক", BengaliTransliterator.convert("ko")); // Avro implicit অ rule
        assertEquals("ড", BengaliTransliterator.convert("D")); // Avro Shift-specific consonant
    }
    @Test public void convertsFullPhraseAndPreservesSpaces() {
        assertEquals("আমার সোনার বাংলা", BengaliTransliterator.convert("amar sonar bangla"));
        assertEquals("আমি বাংলায় গান গাই", BengaliTransliterator.convert("ami banglay gan gai"));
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
