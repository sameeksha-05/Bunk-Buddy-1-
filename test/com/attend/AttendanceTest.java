package com.attend;

import static org.junit.jupiter.api.Assertions.*;

import com.attend.exception.*;
import com.attend.subject.*;
import com.attend.tracker.*;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class AttendanceTest {
    @Test
    void percentage() {
        TheoryCourse c = new TheoryCourse("JAVA");
        c.markAttendance(true);
        c.markAttendance(false);
        assertEquals(50.0, c.computeAttendancePercent(), 0.001);
    }

    @Test
    void recursion() {
        assertEquals(4, BunkCalculator.classesNeeded(14, 20));
        assertEquals(1, BunkCalculator.classesCanMiss(4, 4));
    }

    @Test
    void parsing() throws InvalidPeriodException {
        AttendanceRecord r = AttendanceRecord.parse("3, present");
        assertEquals(3, r.getPeriod());
        assertEquals(AttendanceStatus.PRESENT, r.getStatus());
    }

    @Test
    void invalidInput() {
        assertThrows(InvalidPeriodException.class, () -> AttendanceRecord.parse("8,PRESENT"));
        assertThrows(IllegalArgumentException.class, () -> AttendanceRecord.parse("PRESENT"));
        assertThrows(IllegalArgumentException.class, () -> AttendanceRecord.parse("3,LATE"));
    }

    @Test
    void overloadedConstructorAndState() {
        assertEquals("SAFE", new TheoryCourse("A", 9, 10).getState());
        assertEquals("RISKY", new TheoryCourse("B", 8, 10).getState());
        assertEquals("SHORTAGE", new IntegratedCourse("C", 7, 10).getState());
        assertThrows(IllegalArgumentException.class, () -> new TheoryCourse("D", 2, 1));
    }

    @Test
    void timetable() throws InvalidPeriodException {
        assertEquals("JAVA:LAB", Timetable.slot(LocalDate.of(2026, 12, 1), 3, 0)); // Tuesday
        assertEquals("JAVA", Timetable.slot(LocalDate.of(2026, 12, 7), 3, 0));     // Monday
        assertEquals("MATHS", Timetable.slot(LocalDate.of(2026, 12, 5), 4, 4));    // Saturday follows Friday
        assertEquals("COMMUNITY", Timetable.slot(LocalDate.of(2026, 12, 5), 6, 0));
        assertThrows(InvalidPeriodException.class,
                () -> Timetable.slot(LocalDate.of(2026, 12, 6), 1, 0));            // Sunday
    }
}
