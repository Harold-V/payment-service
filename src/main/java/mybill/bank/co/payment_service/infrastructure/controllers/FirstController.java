package mybill.bank.co.payment_service.infrastructure.controllers;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 *
 * @author Unicauca
 */
@RestController
@RequestMapping("/hello")
public class FirstController {
    @GetMapping("/hello")
    public String hello(){
        return "Hello from Payment Service";
    }
}
