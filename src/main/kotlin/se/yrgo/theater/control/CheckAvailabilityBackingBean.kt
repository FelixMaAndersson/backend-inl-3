package se.yrgo.theater.control

class CheckAvailabilityBackingBean() {
    val seatNums = 1..37
    val seatRows = 'A'..'Q'
    var selectedSeatNum: Int = 1
    var selectedSeatRow: Char = 'A'
    var result : String = ""
}