package com.example.library.catalog;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.TreeMap;
import java.util.function.Predicate;

/** The books the library owns, how many copies of each, and how many of those are out on loan. */
public class Catalog {

    static final String EXPORT_HEADER = "title,author,genre,rating,copies";

    private final Map<String, Holding> holdings = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);

    /** Adds a book with a single copy. */
    public void add(Book book) {
        add(book, 1);
    }

    public void add(Book book, int copies) {
        if (copies < 1) {
            throw new IllegalArgumentException("A book is added with at least one copy");
        }
        Holding existing = holdings.get(book.title());
        if (existing != null) {
            existing.copies += copies;
        } else {
            holdings.put(book.title(), new Holding(book, copies));
        }
    }

    /** Sets how many copies of a book the library owns, for instance after buying more. */
    public void setCopies(String title, int copies) {
        Holding holding = holding(title);
        if (copies < holding.onLoan) {
            throw new IllegalArgumentException(
                    "Cannot own " + copies + " copies of " + title + " while " + holding.onLoan + " are on loan");
        }
        holding.copies = copies;
    }

    public Optional<Book> findByTitle(String title) {
        return Optional.ofNullable(holdings.get(title)).map(holding -> holding.book);
    }

    public Book book(String title) {
        return holding(title).book;
    }

    /** Books whose title or author contains the text, ignoring case, sorted by title. */
    public List<Book> search(String text) {
        String wanted = text.toLowerCase(Locale.ROOT);
        return books(book -> book.title().toLowerCase(Locale.ROOT).contains(wanted)
                || book.author().toLowerCase(Locale.ROOT).contains(wanted));
    }

    /** Books of one genre, sorted by title. */
    public List<Book> onShelf(String genre) {
        return books(book -> book.genre().equalsIgnoreCase(genre));
    }

    /** Books rated at least the given rating, sorted by title. */
    public List<Book> ratedAtLeast(double rating) {
        return books(book -> book.rating() >= rating);
    }

    public int availableCopies(String title) {
        Holding holding = holding(title);
        return holding.copies - holding.onLoan;
    }

    public int copiesOnLoan(String title) {
        return holding(title).onLoan;
    }

    /** Takes a copy off the shelf to lend it. */
    public void lendCopy(String title) {
        if (availableCopies(title) == 0) {
            throw new NoCopyAvailableException(title);
        }
        holding(title).onLoan++;
    }

    /** Puts a copy that was on loan back on the shelf. */
    public void returnCopy(String title) {
        Holding holding = holding(title);
        if (holding.onLoan == 0) {
            throw new IllegalStateException("No copy of " + title + " is on loan");
        }
        holding.onLoan--;
    }

    /** One line per book, sorted by title. */
    public List<AvailabilityLine> availability() {
        List<AvailabilityLine> lines = new ArrayList<>();
        for (Holding holding : holdings.values()) {
            lines.add(new AvailabilityLine(holding.book.title(), holding.copies - holding.onLoan, holding.onLoan));
        }
        return lines;
    }

    /** Writes the catalog as a CSV file with a header line, one book per line, sorted by title. */
    public void exportCsv(Path file) throws IOException {
        List<String> lines = new ArrayList<>();
        lines.add(EXPORT_HEADER);
        for (Holding holding : holdings.values()) {
            Book book = holding.book;
            lines.add(String.join(",",
                    csv(book.title()),
                    csv(book.author()),
                    csv(book.genre()),
                    String.format(Locale.ROOT, "%.1f", book.rating()),
                    Integer.toString(holding.copies)));
        }
        Files.write(file, lines, StandardCharsets.UTF_8);
    }

    public int size() {
        return holdings.size();
    }

    private List<Book> books(Predicate<Book> filter) {
        return holdings.values().stream().map(holding -> holding.book).filter(filter).toList();
    }

    private Holding holding(String title) {
        Holding holding = holdings.get(title);
        if (holding == null) {
            throw new NoSuchElementException("The catalog has no book titled " + title);
        }
        return holding;
    }

    private static String csv(String value) {
        if (value.contains(",") || value.contains("\"")) {
            return '"' + value.replace("\"", "\"\"") + '"';
        }
        return value;
    }

    private static final class Holding {

        private final Book book;
        private int copies;
        private int onLoan;

        private Holding(Book book, int copies) {
            this.book = book;
            this.copies = copies;
        }
    }
}
