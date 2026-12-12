package com.example.library.catalog;

import java.util.Objects;

/**
 * A title in the library's catalog. The library can own several copies of the same book: the
 * {@link Catalog} keeps count of them.
 */
public record Book(String title, String author, String genre, double rating) {

    public Book {
        Objects.requireNonNull(title, "title");
        if (title.isBlank()) {
            throw new IllegalArgumentException("A book needs a title");
        }
        if (rating < 0 || rating > 5) {
            throw new IllegalArgumentException("A rating is between 0 and 5, got " + rating);
        }
    }
}
