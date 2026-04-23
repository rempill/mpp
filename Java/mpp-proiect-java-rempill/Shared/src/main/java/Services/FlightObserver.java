package Services;

import Domain.Flight;
import java.util.List;

public interface FlightObserver {
    void flightsUpdated(List<Flight> updatedFlights);
}
