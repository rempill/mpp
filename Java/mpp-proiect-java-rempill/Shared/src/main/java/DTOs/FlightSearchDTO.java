package DTOs;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class FlightSearchDTO implements Serializable {
    private final String destination;
    private final LocalDateTime departureDate;

    public FlightSearchDTO(String destination, LocalDateTime departureDate) {
        this.destination = destination;
        this.departureDate = departureDate;
    }

    public String getDestination() {
        return destination;
    }

    public LocalDateTime getDepartureDate() {
        return departureDate;
    }
}
