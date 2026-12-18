package se.yrgo.theater.service

import org.springframework.stereotype.Service
import se.yrgo.theater.domain.Seat
import java.math.BigDecimal


@Service
class TheaterService {

    private val hiddenSeats = mutableListOf<Seat>()

    constructor() {

        fun getPrice(row: Char, num: Int) : BigDecimal {
            return when {
                row >='N' -> BigDecimal(14.50)
                num !in 4..<34 -> BigDecimal(16.50)
                row == 'A' -> BigDecimal(21)
                else -> BigDecimal(18)
            }

        }

        fun getDescription(seatRow: Char, num: Int) : String {
            return when {
                seatRow == 'O' -> "Back Row"
                seatRow == 'N' -> "Cheaper Seat"
                num !in 4..<34 -> "Restricted View"
                seatRow <='B' -> "Best View"
                else -> "Standard Seat"
            }
        }

        for (seatRow in 'A'..'O') {
            for (num in 1..36) {
                hiddenSeats.add(Seat(seatRow = seatRow, num = num, price = getPrice(seatRow,num), description = getDescription(seatRow,num) ))
            }
        }
    }

    fun find(row: Char, num: Int): Seat? {
        return hiddenSeats.find { seat ->
            seat.seatRow == row && seat.num == num

        }
    }

	val seats
    get() = hiddenSeats.toList()

}
