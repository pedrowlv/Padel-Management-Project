package pt.isel.ls.domain

class Duration(val time: Pair<Int, Int>) {
    val startTime: Int
        get() = time.first

    val endTime: Int
        get() = time.second

    init {
        require(time.first in 0..24) { "Start time must be between 0 and 24 hours" }
        require(time.second in 0..24) { "End time must be between 0 and 24 hours" }
        require(time.first < time.second) { "Start time must be before end time" }
    }
}
