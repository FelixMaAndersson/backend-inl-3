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
data class Seat(
    @field:Id
    @field:GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long? = null,
    @field:Column(name = "seat_row")
    val row: Char,
    val num: Int,
    val price: BigDecimal,
    val description: String) {



    override fun toString(): String = "Seat $row-$num $$price ($description)"
}
