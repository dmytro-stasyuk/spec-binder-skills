package com.example.library.members;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class FullNameTest {

    @Test
    void theCardShortensTheMiddleNameToItsInitial() {
        assertEquals("Grace B. Hopper", new FullName("Grace", "Brewster", "Hopper").cardName());
    }

    @Test
    void aNameWithoutAMiddleNameIsPrintedAsIs() {
        assertEquals("Alan Turing", new FullName("Alan", null, "Turing").cardName());
    }

    @Test
    void parsingTakesTheFirstAndLastWords() {
        FullName name = FullName.parse("  Ada  King Lovelace ");

        assertEquals(new FullName("Ada", "King", "Lovelace"), name);
    }

    @Test
    void aSingleNameHasNoLastName() {
        FullName name = FullName.parse("Sam");

        assertNull(name.last());
        assertEquals("Sam", name.cardName());
    }
}
