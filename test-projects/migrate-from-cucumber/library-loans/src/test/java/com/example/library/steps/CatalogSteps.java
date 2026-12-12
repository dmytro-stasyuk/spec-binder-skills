package com.example.library.steps;

import com.example.library.catalog.AvailabilityLine;
import com.example.library.catalog.Book;
import com.example.library.catalog.Catalog;
import com.example.library.support.ExportFolder;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class CatalogSteps {

    private final Catalog catalog;
    private final ExportFolder exportFolder;
    private List<Book> results = List.of();
    private Path export;

    public CatalogSteps(Catalog catalog, ExportFolder exportFolder) {
        this.catalog = catalog;
        this.exportFolder = exportFolder;
    }

    @Given("the catalog holds these books:")
    public void theCatalogHolds(List<Book> books) {
        books.forEach(catalog::add);
    }

    @Given("the library has {int} copy/copies of {string}")
    public void theLibraryHasCopiesOf(int copies, String title) {
        catalog.setCopies(title, copies);
    }

    @When("the member searches for {string}")
    public void theMemberSearchesFor(String text) {
        results = catalog.search(text);
    }

    @When("the member browses the {word} shelf")
    public void theMemberBrowsesTheShelf(String genre) {
        results = catalog.onShelf(genre);
    }

    @When("the member looks for books rated at least {double}")
    public void theMemberLooksForBooksRatedAtLeast(double rating) {
        results = catalog.ratedAtLeast(rating);
    }

    @Then("the results are, in order:")
    public void theResultsAre(List<String> titles) {
        assertEquals(titles, results.stream().map(Book::title).toList());
    }

    @Then("there are no results")
    public void thereAreNoResults() {
        assertTrue(results.isEmpty(), "Expected no results, got " + results);
    }

    @Then("{int} copy/copies of {string} is/are available")
    public void copiesAreAvailable(int copies, String title) {
        assertEquals(copies, catalog.availableCopies(title));
    }

    @Then("the availability report reads:")
    public void theAvailabilityReportReads(List<List<String>> expected) {
        List<List<String>> actual = new ArrayList<>();
        actual.add(expected.getFirst());
        for (AvailabilityLine line : catalog.availability()) {
            actual.add(List.of(line.title(), Integer.toString(line.available()), Integer.toString(line.onLoan())));
        }
        assertEquals(expected, actual);
    }

    @When("the librarian exports the catalog")
    public void theLibrarianExportsTheCatalog() throws IOException {
        export = exportFolder.file("catalog.csv");
        catalog.exportCsv(export);
    }

    @Then("the export lists {int} book(s)")
    public void theExportLists(int books) throws IOException {
        assertEquals(books, exportedLines().size() - 1, "lines after the header");
    }

    @Then("the export starts with the line {string}")
    public void theExportStartsWith(String header) throws IOException {
        assertEquals(header, exportedLines().getFirst());
    }

    private List<String> exportedLines() throws IOException {
        return Files.readAllLines(export, StandardCharsets.UTF_8);
    }
}
