package co.analisys.gimnasio.controller;

import co.analisys.gimnasio.service.PagoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/gimnasio")
public class PagoController {
    
    @Autowired
    private PagoService pagoService;

    @GetMapping("/pagos/{userId}/vigente")
    public boolean verificarPagoVigente(@PathVariable Long userId) {
        return pagoService.esPagoVigente(userId);
    }
}