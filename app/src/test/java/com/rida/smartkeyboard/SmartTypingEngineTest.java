package com.rida.smartkeyboard;

import org.junit.Test;
import static org.junit.Assert.*;

public class SmartTypingEngineTest {
    @Test public void correctsCommonTypingMistakes() {
        assertEquals("the", SmartTypingEngine.correct("teh"));
        assertEquals("Because", SmartTypingEngine.correct("Becuase"));
        assertEquals("don't", SmartTypingEngine.correct("dont"));
        assertEquals("hello", SmartTypingEngine.correct("hello"));
    }
    @Test public void suggestsWordsFromPrefix() {
        String[] suggestions = SmartTypingEngine.suggestions("th");
        assertTrue(java.util.Arrays.asList(suggestions).contains("the"));
        assertTrue(suggestions.length <= 3);
    }
    @Test public void handlesEmptyPrefix() {
        assertEquals(0, SmartTypingEngine.suggestions("").length);
    }
}
