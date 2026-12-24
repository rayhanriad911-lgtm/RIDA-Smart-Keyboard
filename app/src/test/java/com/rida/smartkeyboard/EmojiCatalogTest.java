package com.rida.smartkeyboard;

import org.junit.Test;
import static org.junit.Assert.*;

public class EmojiCatalogTest {
    @Test public void categoriesHaveMatchingIcons() {
        assertEquals(EmojiCatalog.NAMES.length, EmojiCatalog.ICONS.length);
        assertEquals("Recent", EmojiCatalog.NAMES[0]);
        assertEquals(9, EmojiCatalog.NAMES.length);
    }

    @Test public void recentCategoryStartsEmpty() {
        assertEquals(0, EmojiCatalog.get(0).length);
    }

    @Test public void everyStaticCategoryContainsEmoji() {
        for (int category = 1; category < EmojiCatalog.NAMES.length; category++) {
            assertTrue("Empty category: " + EmojiCatalog.NAMES[category],
                    EmojiCatalog.get(category).length > 0);
        }
    }

    @Test public void returnedCategoryIsDefensiveCopy() {
        String[] first = EmojiCatalog.get(1);
        String original = EmojiCatalog.get(1)[0];
        first[0] = "changed";
        assertEquals(original, EmojiCatalog.get(1)[0]);
    }

    @Test public void outOfRangeCategoryIsSafelyClamped() {
        assertArrayEquals(EmojiCatalog.get(8), EmojiCatalog.get(100));
        assertArrayEquals(EmojiCatalog.get(1), EmojiCatalog.get(-1));
    }
}
