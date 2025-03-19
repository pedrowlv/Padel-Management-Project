package Domain

data class Rental(val rid: Int, val date: Date, val duration: Int, val user: User, val court: Court)
