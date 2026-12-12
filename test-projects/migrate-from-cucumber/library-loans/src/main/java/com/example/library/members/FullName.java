package com.example.library.members;

import java.util.Arrays;
import java.util.Objects;
import java.util.StringJoiner;

/** A member's name. The middle and last names are optional: some members have a single name. */
public record FullName(String first, String middle, String last) {

    public FullName {
        Objects.requireNonNull(first, "first");
        if (first.isBlank()) {
            throw new IllegalArgumentException("A name needs at least a first name");
        }
    }

    /** Splits a name on spaces: the first word is the first name, the last word the last name. */
    public static FullName parse(String name) {
        String[] words = name.trim().split("\\s+");
        if (words.length == 1) {
            return new FullName(words[0], null, null);
        }
        String middle = words.length > 2
                ? String.join(" ", Arrays.copyOfRange(words, 1, words.length - 1))
                : null;
        return new FullName(words[0], middle, words[words.length - 1]);
    }

    /** The name as printed on the library card: the middle name shortened to its initial. */
    public String cardName() {
        StringJoiner name = new StringJoiner(" ");
        name.add(first);
        if (middle != null) {
            name.add(middle.charAt(0) + ".");
        }
        if (last != null) {
            name.add(last);
        }
        return name.toString();
    }

    @Override
    public String toString() {
        StringJoiner name = new StringJoiner(" ");
        name.add(first);
        if (middle != null) {
            name.add(middle);
        }
        if (last != null) {
            name.add(last);
        }
        return name.toString();
    }
}
