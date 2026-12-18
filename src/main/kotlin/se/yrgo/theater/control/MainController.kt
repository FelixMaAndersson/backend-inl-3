package se.yrgo.theater.control

import se.yrgo.theater.service.TheaterService
import org.springframework.stereotype.Controller
import org.springframework.ui.Model
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.ModelAttribute
import org.springframework.web.bind.annotation.PostMapping
import se.yrgo.theater.data.SeatRepository
import se.yrgo.theater.service.BookingService

@Controller
class MainController(
    private val theaterService: TheaterService,
    private val bookingService: BookingService,
    private val seatRepository: SeatRepository
) {

    @GetMapping("/")
    fun homePage(model: Model) : String {
        model.addAttribute("bean", CheckAvailabilityBackingBean())
        return "seatBooking"
    }

    @GetMapping("bootstrap")
    fun createInitialData(model: Model) : String {
        val seats = theaterService.seats
        seatRepository.saveAll(seats)
        return homePage(model)
    }

    @PostMapping("/checkAvailability")
    fun checkAvailability(@ModelAttribute("bean") bean: CheckAvailabilityBackingBean, model: Model): String {
        val selectedSeat = theaterService.find(
            bean.selectedSeatRow,
            bean.selectedSeatNum
        )
        bean.result = if (selectedSeat == null) {
            "Seat not found"
        } else {
            val available = bookingService.isSeatFree(selectedSeat)
            "Seat $selectedSeat is ${
                if (available) "available" else "booked"
            }"
        }
        model.addAttribute("bean", bean)
        return "seatBooking"
    }
}
