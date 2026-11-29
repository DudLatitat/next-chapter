package com.dudlatitat.nextchapter.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ExamDayTest {
    private val d = java.time.LocalDate.of(2027, 1, 16).toEpochDay()
    private fun withExam(iso: String) = Career.withDate(AppState(), "aplus1", iso)

    @Test fun phases() {
        assertEquals(ExamDay.Phase.EVE, ExamDay.now(withExam("2027-01-17"), d)!!.phase)
        assertEquals(ExamDay.Phase.DAY, ExamDay.now(withExam("2027-01-16"), d)!!.phase)
        assertEquals(ExamDay.Phase.AFTER, ExamDay.now(withExam("2027-01-14"), d)!!.phase)
        assertNull("a week out is just a countdown", ExamDay.now(withExam("2027-01-23"), d))
        assertNull("long past is left alone", ExamDay.now(withExam("2027-01-10"), d))
        assertEquals("A+ Core 1", ExamDay.now(withExam("2027-01-16"), d)!!.name)
    }

    @Test fun passedIsQuiet() {
        val s = Career.withPassed(withExam("2027-01-15"), "aplus1", true)
        assertNull(ExamDay.now(s, d))
    }
}

class AfterCallTest {
    @org.junit.Test fun onlyRightAfterTheCall() {
        org.junit.Assert.assertFalse("never during the call", NowPlan.afterCall(19 * 60 + 30))
        org.junit.Assert.assertTrue(NowPlan.afterCall(20 * 60))
        org.junit.Assert.assertTrue(NowPlan.afterCall(20 * 60 + 44))
        org.junit.Assert.assertFalse(NowPlan.afterCall(20 * 60 + 45))
    }
}
