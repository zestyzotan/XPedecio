package hu.bme.aut.android.xpedicio.domain

import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flow
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime

/**
 * Today's date, emitted again just after every midnight, so screens that stay open roll over
 * to the new day. Screens collect it only while visible; when they come back, collection
 * restarts and the date is read afresh, even if the device slept through midnight.
 */
fun currentDate(): Flow<LocalDate> = flow {
    while (true) {
        val now = LocalDateTime.now()
        emit(now.toLocalDate())
        val nextMidnight = now.toLocalDate().plusDays(1).atStartOfDay()
        // A little extra, so the clock has surely passed midnight when it is read again.
        delay(Duration.between(now, nextMidnight).toMillis() + 500)
    }
}.distinctUntilChanged()
