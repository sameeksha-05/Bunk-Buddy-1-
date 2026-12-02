package com.attend.tracker;

public class BunkCalculator {
    // Recursion: classes to attend in a row to reach 75%
    public static int classesNeeded(int attended, int total) {
        if (attended * 100 >= total * 75) return 0;
        return 1 + classesNeeded(attended + 1, total + 1);
    }

    // Recursion: classes that can be missed and still stay at 75%
    public static int classesCanMiss(int attended, int total) {
        if (attended * 100 < (total + 1) * 75) return 0;
        return 1 + classesCanMiss(attended, total + 1);
    }
}
