package Utils;

public class TicketNotFoundException extends Exception {
    public TicketNotFoundException(String mensaje) {
        super(mensaje);
    }
}