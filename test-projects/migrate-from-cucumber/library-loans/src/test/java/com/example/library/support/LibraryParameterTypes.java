package com.example.library.support;

import com.example.library.catalog.Book;
import com.example.library.loans.LoanStatus;
import com.example.library.members.MemberProfile;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.MapperFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.json.JsonMapper;
import io.cucumber.java.DataTableType;
import io.cucumber.java.DocStringType;
import io.cucumber.java.ParameterType;

import java.time.LocalDate;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;

/** How the specs' words, tables and doc strings become library objects. */
public class LibraryParameterTypes {

    private final LibraryWorld world;
    private final ObjectMapper json = JsonMapper.builder()
            .enable(MapperFeature.ACCEPT_CASE_INSENSITIVE_ENUMS)
            .build();

    public LibraryParameterTypes(LibraryWorld world) {
        this.world = world;
    }

    /** {@code active}, {@code overdue} or {@code returned}: the spec spells the status the way the enum does. */
    @ParameterType("active|overdue|returned")
    public LoanStatus loanStatus(String status) {
        return LoanStatus.valueOf(status.toUpperCase(Locale.ROOT));
    }

    /** A day relative to the scenario's today: today, tomorrow, yesterday, in 3 days, 2 days ago. */
    @ParameterType("today|tomorrow|yesterday|in \\d+ days?|\\d+ days? ago")
    public LocalDate relativeDate(String when) {
        LocalDate today = world.today();
        return switch (when) {
            case "today" -> today;
            case "tomorrow" -> today.plusDays(1);
            case "yesterday" -> today.minusDays(1);
            default -> {
                int days = Integer.parseInt(when.replaceAll("\\D", ""));
                yield when.startsWith("in ") ? today.plusDays(days) : today.minusDays(days);
            }
        };
    }

    /** A row of a book table. The genre and rating columns are optional. */
    @DataTableType
    public Book book(Map<String, String> row) {
        return new Book(
                row.get("title"),
                row.get("author"),
                Objects.requireNonNullElse(row.get("genre"), "general"),
                Double.parseDouble(Objects.requireNonNullElse(row.get("rating"), "0")));
    }

    /** A member profile as the registration page posts it. */
    @DocStringType(contentType = "json")
    public MemberProfile memberProfile(String profile) throws JsonProcessingException {
        return json.readValue(profile, MemberProfile.class);
    }
}
