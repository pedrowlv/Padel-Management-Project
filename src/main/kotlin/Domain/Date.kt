package Domain

import java.time.LocalDate

data class Date(val date: String){
    init {
        require(date.isNotEmpty()){"date must not be empty"}
        require(date.matches(Regex("""^\d{4}-\d{2}-\d{2}$"""))) { "Date must be in YYYY-MM-DD format" }

        val parsedDate = LocalDate.parse(date)
        require(!parsedDate.isBefore(LocalDate.now())) { "Date must not be in the past" }
    }
}