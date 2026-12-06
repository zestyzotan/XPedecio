package hu.bme.aut.android.xpedicio.model

/** How often a habit reminds the user on the days it is due. */
enum class ReminderMode {
    /** Once, at the reminder time. */
    ONCE,

    /** Repeatedly, from the reminder time until the end time, at a fixed interval. */
    INTERVAL,

    /** At each of a list of times. */
    TIMES,
}
