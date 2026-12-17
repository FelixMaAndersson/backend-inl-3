package se.yrgo.theater.control

import org.springframework.stereotype.Controller
import org.springframework.web.bind.annotation.GetMapping

@Controller
class MainController {
    @GetMapping("/helloworld")
    fun helloWorld():String = "helloworld"
}