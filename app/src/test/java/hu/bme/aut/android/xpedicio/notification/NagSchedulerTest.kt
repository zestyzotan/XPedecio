package hu.bme.aut.android.xpedicio.notification

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

class NagSchedulerTest {

    private val day = LocalDate.of(2026, 12, 4)

    private fun at(hour: Int, minute: Int = 0): LocalDateTime = day.atTime(hour, minute)

    @Test
    fun earlyMorningGivesFirstTimeToday() {
        assertEquals(day.atTime(NagScheduler.NAG_TIMES.first()), NagScheduler.nextNagTime(at(7)))
    }

    @Test
    fun betweenTimesGivesTheNextOne() {
        assertEquals(at(13), NagScheduler.nextNagTime(at(11, 30)))
    }

    @Test
    fun exactlyAtATimeGivesTheFollowingOne() {
        // The alarm that fires at 13:00 must not plan itself again for 13:00.
        assertEquals(at(16), NagScheduler.nextNagTime(at(13)))
    }

    @Test
    fun afterLastTimeGivesTomorrowsFirst() {
        val expected = day.plusDays(1).atTime(NagScheduler.NAG_TIMES.first())
        assertEquals(expected, NagScheduler.nextNagTime(at(22)))
    }

    @Test
    fun nextTimeIsAlwaysInTheFuture() {
        var time = day.atStartOfDay()
        while (time.toLocalDate() == day) {
            val next = NagScheduler.nextNagTime(time)
            assertTrue("$next is not after $time", next.isAfter(time))
            assertTrue("$next is not a nag time", next.toLocalTime() in NagScheduler.NAG_TIMES)
            time = time.plusMinutes(15)
        }
    }

    @Test
    fun timesAreInOrder() {
        assertEquals(NagScheduler.NAG_TIMES.sorted(), NagScheduler.NAG_TIMES)
        assertTrue(NagScheduler.NAG_TIMES.all { it.isAfter(LocalTime.of(6, 0)) })
    }
}
