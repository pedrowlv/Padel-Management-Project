package Domain

import java.util.*

data class Rental(val rid: Int, val date: Date, val duration: Int, val user: User, val court: Court) {
    init {
        require(rid > 0) { "Rental ID (rid) must be greater than zero" }
        require(duration in 1..24) { "Rental duration must be between 1 and 24 hours" }

        val currentDate = getCurrentDate()
        //require(date.date >= currentDate) { "Rental date must not be in the past" }
    }

    private fun getCurrentDate(): String {
        val calendar = Calendar.getInstance()
        val day = calendar.get(Calendar.DAY_OF_MONTH).toString().padStart(2, '0')
        val month = (calendar.get(Calendar.MONTH)+1).toString().padStart(2, '0')
        val year = calendar.get(Calendar.YEAR).toString()

        return "$day-$month-$year"
    }
}