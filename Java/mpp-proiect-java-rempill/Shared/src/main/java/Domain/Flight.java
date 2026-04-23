package Domain;

import java.io.Serializable;
import java.time.LocalDateTime;

public class Flight extends Entity<Long> implements Serializable {
    private String destination;
    private LocalDateTime departureTime;
    private String airportName;
    private Integer availableSeats;

    public Flight(Long id, String destination, LocalDateTime departureTime, String airportName, Integer availableSeats) {
        super(id);
        this.destination = destination;
        this.departureTime = departureTime;
        this.airportName = airportName;
        this.availableSeats = availableSeats;
    }

        public Flight() {
            super(null);
        }

    public String getDestination() {
        return destination;
    }

    public void setDestination(String destination) {
        this.destination = destination;
    }

    public LocalDateTime getDepartureTime() {
        return departureTime;
    }

    public void setDepartureTime(LocalDateTime departureTime) {
        this.departureTime = departureTime;
    }

    public String getAirportName() {
        return airportName;
    }

    public void setAirportName(String airportName) {
        this.airportName = airportName;
    }

    public Integer getAvailableSeats() {
        return availableSeats;
    }

    public void setAvailableSeats(Integer availableSeats) {
        this.availableSeats = availableSeats;
    }

    @Override
    public String toString() {
        return "Flight{" +
                "id=" + getId() +
                ", destination='" + destination + '\'' +
                ", departureTime=" + departureTime +
                ", airportName='" + airportName + '\'' +
                ", availableSeats=" + availableSeats +
                '}';
    }
}
