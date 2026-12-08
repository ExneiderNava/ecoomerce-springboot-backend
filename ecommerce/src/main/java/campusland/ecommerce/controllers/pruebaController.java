package campusland.ecommerce.controllers;

import campusland.ecommerce.services.pruebaService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class pruebaController {

    private final pruebaService pruebaService;

    public pruebaController(pruebaService pruebaService) {
        this.pruebaService = pruebaService;
    }

    @GetMapping("/welcome")
    public Map<String,String> welcome(){
        return pruebaService.traerBienvenida();
    }
}
