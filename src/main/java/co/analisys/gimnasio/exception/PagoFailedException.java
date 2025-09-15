package co.analisys.gimnasio.exception;

public class PagoFailedException extends Exception {
    
    public PagoFailedException(String message) {
        super(message);
    }
    
    public PagoFailedException(String message, Throwable cause) {
        super(message, cause);
    }
}