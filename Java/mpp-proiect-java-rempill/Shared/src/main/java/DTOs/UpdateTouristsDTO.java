package DTOs;

import Domain.Ticket;
import java.io.Serializable;
import java.util.List;

public class UpdateTouristsDTO implements Serializable {
    private final Ticket ticket;
    private final List<String> newTourists;

    public UpdateTouristsDTO(Ticket ticket, List<String> newTourists) {
        this.ticket = ticket;
        this.newTourists = newTourists;
    }

    public Ticket getTicket() {
        return ticket;
    }

    public List<String> getNewTourists() {
        return newTourists;
    }
}
