package Domain

import java.time.LocalDateTime

data class Rental(val rid: Int, val date: Date, val duration: Int, val user: User, val court: Court){
    init {
        require(rid > 0) { "Rental ID (rid) must be greater than zero" }
        require(duration in 1..24) { "Rental duration must be between 1 and 24 hours" }

        val rentalDateTime = LocalDateTime.parse("${date.date}T00:00:00")
        require(!rentalDateTime.isBefore(LocalDateTime.now())) { "Rental must not be in the past " }
    }
}
