package DTOs;

import Domain.Flight;

import java.io.Serializable;
import java.util.List;

public class BuyTicketDTO implements Serializable {
    private final Flight flight;
    private final List<String> passengers;
    private final int seats;

    public BuyTicketDTO(Flight flight, List<String> passengers, int seats) {
        this.flight = flight;
        this.passengers = passengers;
        this.seats = seats;
    }

    public Flight getFlight() {
        return flight;
    }

    public List<String> getPassengers() {
        return passengers;
    }

    public int getSeats() {
        return seats;
    }
}
