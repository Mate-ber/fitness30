package com.example.fitness30.util

import com.example.fitness30.model.DayStatus

fun computeMaxCompletedStreak(statuses: List<DayStatus>): Int {
    var maxStreak = 0
    var current = 0
    for (s in statuses) {
        if (s == DayStatus.COMPLETED) {
            current += 1
            if (current > maxStreak) maxStreak = current
        } else {
            current = 0
        }
    }
    return maxStreak
}
