package co.analisys.gimnasio.service;

import co.analisys.gimnasio.config.RabbitMQConfig;
import co.analisys.gimnasio.dto.PagoMessage;
import co.analisys.gimnasio.exception.PagoFailedException;
import org.springframework.amqp.AmqpRejectAndDontRequeueException;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

@Service
public class PagoService {
    
    private static final BigDecimal PRECIO_MEMBRESIA = new BigDecimal("99.99");
    
    private final Map<Long, LocalDate> pagosVigentes = new HashMap<>();
    
    public PagoService() {
        cargarDatosPrueba();
    }
    
    private void cargarDatosPrueba() {

        pagosVigentes.put(1L, LocalDate.now().plusMonths(1));
        pagosVigentes.put(2L, LocalDate.now().plusDays(15));  
        pagosVigentes.put(3L, LocalDate.now().minusDays(5));  
        pagosVigentes.put(4L, LocalDate.now().plusWeeks(2));  
        pagosVigentes.put(5L, LocalDate.now().plusMonths(3)); 
    }
    
    public boolean esPagoVigente(Long userId) {
        LocalDate fechaVencimiento = pagosVigentes.get(userId);
        if (fechaVencimiento == null) {
            return false; 
        }
        return fechaVencimiento.isAfter(LocalDate.now());
    }
    
    @RabbitListener(queues = RabbitMQConfig.PAGOS_QUEUE)
    public void procesarPagoMembresia(PagoMessage pago) {
        try {
            System.out.println("=== PROCESANDO PAGO DE MEMBRESIA ===");
            System.out.println("  - Miembro ID: " + pago.getMiembroId());
            System.out.println("  - Nombre: " + pago.getNombreMiembro());
            System.out.println("  - Email: " + pago.getEmailMiembro());
            System.out.println("  - Monto: $" + PRECIO_MEMBRESIA);
            System.out.println("  - Tipo: " + pago.getTipoMembresia());
            System.out.println("  - Simular fallo: " + pago.getSimularFalloPago());
            
            boolean pagoExitoso = procesarPagoConFlag(pago.getSimularFalloPago());
            
            if (!pagoExitoso) {
                throw new PagoFailedException("Pago rechazado segun configuracion");
            }
            
            System.out.println("PAGO EXITOSO - Membresia " + pago.getTipoMembresia() + " activada");
            
        } catch (PagoFailedException e) {
            System.err.println("PAGO FALLIDO para miembro " + pago.getMiembroId() + ": " + e.getMessage());
            System.err.println("Enviando a Dead Letter Queue para revision manual");
            throw new AmqpRejectAndDontRequeueException("Pago fallido", e);
        } catch (Exception e) {
            System.err.println("ERROR CRITICO procesando pago para miembro: " + pago.getMiembroId());
            throw new AmqpRejectAndDontRequeueException("Error critico", e);
        }
    }
    
    private boolean procesarPagoConFlag(Boolean simularFallo) {
        if (simularFallo != null && simularFallo) {
            System.err.println("SIMULANDO FALLO DE PAGO (segun request)");
            return false;
        } else {
            System.out.println("SIMULANDO PAGO EXITOSO");
            return true;
        }
    }
}