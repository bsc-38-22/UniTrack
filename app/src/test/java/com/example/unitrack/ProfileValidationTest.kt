package com.example.unitrack

import org.junit.Assert.assertEquals
import org.junit.Test

class ProfileValidationTest {

    @Test
    fun blankName_becomesStudent() {
        val result = cleanProfile(StudentProfile(name = "   "))
        assertEquals("Student", result.name)
    }

    @Test
    fun name_isTrimmed() {
        val result = cleanProfile(StudentProfile(name = "  Harriet  "))
        assertEquals("Harriet", result.name)
    }

    @Test
    fun otherFields_areTrimmed() {
        val result = cleanProfile(
            StudentProfile(
                name = "Harriet",
                studentId = "  BSC-38-22 ",
                course = " B.Sc. Computer Science ",
                year = " Year 4 "
            )
        )
        assertEquals("BSC-38-22", result.studentId)
        assertEquals("B.Sc. Computer Science", result.course)
        assertEquals("Year 4", result.year)
    }
}