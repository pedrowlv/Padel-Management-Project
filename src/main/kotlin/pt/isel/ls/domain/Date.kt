package pt.isel.ls.domain

data class Date(val date: String) {
    init {
        require(date.isNotEmpty()) { "date must not be empty" }
        require(date.matches(Regex("""^\d{4}-\d{2}-\d{2}$"""))) { "Date must be in YYYY-MM-DD format" }

        val (year, month, day) = date.split("-").map { it.toInt() }

        require(year in 1900..2100) { "Year must be 1900 between 2100" }
        require(month in 1..12) { "Month must be between 1 and 12" }

        val daysInMonth =
            when (month) {
                1, 3, 5, 7, 8, 10, 12 -> 31
                4, 6, 9, 11 -> 30
                2 -> if (isLeapYear(year)) 29 else 28
                else -> throw IllegalArgumentException("Invalid day for month $month")
            }

        require(day in 1..daysInMonth) { "Invalid day for month $month" }
    }

    private fun isLeapYear(year: Int): Boolean {
        return year % 4 == 0 && (year % 100 != 0 || year % 400 == 0)
    }
}
