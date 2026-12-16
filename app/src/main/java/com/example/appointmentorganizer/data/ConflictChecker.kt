package com.example.appointmentorganizer.data

// finds appointments that overlap in time (double bookings).
// plain kotlin, no android stuff, so it's easy to unit test
object ConflictChecker {

    // two appointments overlap if one starts before the other one ends.
    // ending exactly when the next one starts is fine
    fun overlaps(a: Appointment, b: Appointment): Boolean =
        a.dateTime.isBefore(b.endTime) && b.dateTime.isBefore(a.endTime)

    // the scheduled appointments that clash with [candidate] (not counting itself)
    fun conflictsFor(candidate: Appointment, others: List<Appointment>): List<Appointment> =
        others.filter {
            it.id != candidate.id &&
                    it.status == Status.SCHEDULED &&
                    overlaps(candidate, it)
        }

    // ids of every scheduled appointment that clashes with at least one other
    fun idsWithConflicts(appointments: List<Appointment>): Set<Int> {
        val scheduled = appointments.filter { it.status == Status.SCHEDULED }.sortedBy { it.dateTime }
        val result = mutableSetOf<Int>()
        for (i in scheduled.indices) {
            for (j in i + 1 until scheduled.size) {
                // sorted by start, so once the next one starts after this one ends we can stop
                if (!scheduled[j].dateTime.isBefore(scheduled[i].endTime)) break
                result += scheduled[i].id
                result += scheduled[j].id
            }
        }
        return result
    }
}
