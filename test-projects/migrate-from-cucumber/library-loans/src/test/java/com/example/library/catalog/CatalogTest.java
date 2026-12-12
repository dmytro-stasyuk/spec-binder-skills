package com.example.library.catalog;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CatalogTest {

    private final Catalog catalog = new Catalog();

    @BeforeEach
    void stockTheShelves() {
        catalog.add(new Book("Neuromancer", "William Gibson", "science-fiction", 4.2));
        catalog.add(new Book("dune", "Frank Herbert", "science-fiction", 4.6), 2);
        catalog.add(new Book("The Hobbit", "J.R.R. Tolkien", "fantasy", 4.8));
    }

    @Test
    void searchIgnoresCaseAndSortsByTitle() {
        assertEquals(List.of("dune", "Neuromancer", "The Hobbit"),
                catalog.search("E").stream().map(Book::title).toList());
    }

    @Test
    void searchMatchesAuthors() {
        assertEquals(List.of("The Hobbit"), catalog.search("tolkien").stream().map(Book::title).toList());
    }

    @Test
    void lendingTheLastCopyEmptiesTheShelf() {
        catalog.lendCopy("Dune");
        catalog.lendCopy("Dune");

        assertEquals(0, catalog.availableCopies("Dune"));
        assertThrows(NoCopyAvailableException.class, () -> catalog.lendCopy("Dune"));
    }

    @Test
    void cannotOwnFewerCopiesThanAreOnLoan() {
        catalog.lendCopy("Dune");
        catalog.lendCopy("Dune");

        assertThrows(IllegalArgumentException.class, () -> catalog.setCopies("Dune", 1));
    }
}
