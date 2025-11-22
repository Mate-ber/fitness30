package com.example.fitness30.model

enum class DayStatus(val code: Char) {
    NONE('0'),
    COMPLETED('1'),
    MISSED('2');

    companion object {
        fun fromCode(c: Char): DayStatus = values().firstOrNull { it.code == c } ?: NONE
    }
}
