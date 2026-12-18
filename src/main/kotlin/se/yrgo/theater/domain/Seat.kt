package se.yrgo.theater.domain

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.math.BigDecimal

@Entity
@Table(name = "seats")
class Seat(
    @field:Id
    @field:GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,
    @field:Column(name = "seat_row")
    var seatRow: Char,
    var num: Int,
    var price: BigDecimal,
    var description: String) {


    override fun toString(): String = "Seat $seatRow-$num $$price ($description)"
}
