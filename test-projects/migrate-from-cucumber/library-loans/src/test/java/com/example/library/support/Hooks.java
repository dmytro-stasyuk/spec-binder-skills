package com.example.library.support;

import com.example.library.loans.Loan;
import com.example.library.loans.LoanDesk;
import com.example.library.staff.Role;
import com.example.library.staff.Staff;
import io.cucumber.java.After;
import io.cucumber.java.AfterAll;
import io.cucumber.java.AfterStep;
import io.cucumber.java.Before;
import io.cucumber.java.BeforeAll;
import io.cucumber.java.BeforeStep;
import io.cucumber.java.Scenario;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.stream.Collectors;

/** Opens the library for each scenario and reports on it afterwards. */
public class Hooks {

    /** Every scenario plays on the same Monday, so due dates in the specs never depend on the real date. */
    private static final LocalDate LIBRARY_DAY = LocalDate.of(2026, 3, 2);

    private final LibraryWorld world;
    private final LoanDesk desk;

    public Hooks(LibraryWorld world, LoanDesk desk) {
        this.world = world;
        this.desk = desk;
    }

    @BeforeAll
    public static void announceRun() {
        System.out.println("Library acceptance tests: every scenario plays on " + LIBRARY_DAY);
    }

    @AfterAll
    public static void announceEnd() {
        System.out.println("Library acceptance tests finished");
    }

    @Before(order = 10)
    public void startTheDay() {
        world.startDay(LIBRARY_DAY);
    }

    /** Needs the day to have started, so it runs after {@link #startTheDay()}. */
    @Before(order = 20)
    public void openTheDesk() {
        world.openDesk(new Staff("Robin", Role.FRONT_DESK));
    }

    /** Runs after the desk is open (default order), and puts an administrator behind it. */
    @Before("@admin")
    public void handTheDeskToTheHeadLibrarian() {
        world.handOverDesk(new Staff("Morgan", Role.ADMINISTRATOR));
    }

    @BeforeStep
    public void countStep() {
        world.stepStarted();
    }

    @AfterStep
    public void noteFailingStep(Scenario scenario) {
        if (scenario.isFailed()) {
            scenario.log("Failed at step " + world.stepsStarted());
        }
    }

    @After
    public void reportOnTheScenario(Scenario scenario) {
        scenario.log(String.join("\n", world.deskLog()));
        if (scenario.isFailed()) {
            String loans = desk.allLoans().stream().map(Loan::toString).collect(Collectors.joining("\n"));
            byte[] dump = (loans.isEmpty() ? "No loans" : loans).getBytes(StandardCharsets.UTF_8);
            scenario.attach(dump, "text/plain", "Loans at the desk");
        }
    }

    @After
    public void closeTheDesk() {
        world.closeDesk();
    }
}
