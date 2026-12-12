package com.example.library.support;

import com.example.library.members.Member;
import com.example.library.staff.Staff;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

/**
 * What one scenario knows so far: the day it plays on, who is at the desk, the members it has met and the
 * last thing the library refused. PicoContainer creates one per scenario and hands the same instance to
 * every step definition class that asks for it.
 */
public class LibraryWorld {

    private LocalDate today;
    private Staff staffOnDuty;
    private final Map<String, Member> membersByName = new HashMap<>();
    private Member currentMember;
    private RuntimeException lastRefusal;
    private final List<String> deskLog = new ArrayList<>();
    private int stepsStarted;

    public LocalDate today() {
        if (today == null) {
            throw new IllegalStateException("The library day has not started: no date is set");
        }
        return today;
    }

    public void startDay(LocalDate day) {
        this.today = day;
    }

    /** Opens the desk for the day. The day must have started, so a hook that sets the date runs first. */
    public void openDesk(Staff staff) {
        this.staffOnDuty = staff;
        deskLog.add("Desk opened on " + today() + " by " + staff.name());
    }

    public void handOverDesk(Staff staff) {
        if (staffOnDuty == null) {
            throw new IllegalStateException("The desk is not open yet");
        }
        deskLog.add(staffOnDuty.name() + " handed the desk over to " + staff.name());
        this.staffOnDuty = staff;
    }

    public void closeDesk() {
        deskLog.add("Desk closed after " + stepsStarted + " steps");
    }

    public Staff staffOnDuty() {
        if (staffOnDuty == null) {
            throw new IllegalStateException("The desk is not open yet");
        }
        return staffOnDuty;
    }

    /** Remembers a member by the name the spec uses and makes them "the member" of the following steps. */
    public void meet(String name, Member member) {
        membersByName.put(name, member);
        currentMember = member;
    }

    public Member member(String name) {
        Member member = membersByName.get(name);
        if (member == null) {
            throw new NoSuchElementException("No member called " + name + " in this scenario");
        }
        return member;
    }

    /** The member the scenario last introduced. */
    public Member member() {
        if (currentMember == null) {
            throw new IllegalStateException("The scenario has not introduced a member yet");
        }
        return currentMember;
    }

    public void refused(RuntimeException refusal) {
        this.lastRefusal = refusal;
        deskLog.add("Refused: " + refusal.getMessage());
    }

    public RuntimeException lastRefusal() {
        return lastRefusal;
    }

    public void stepStarted() {
        stepsStarted++;
    }

    public int stepsStarted() {
        return stepsStarted;
    }

    public List<String> deskLog() {
        return List.copyOf(deskLog);
    }
}
