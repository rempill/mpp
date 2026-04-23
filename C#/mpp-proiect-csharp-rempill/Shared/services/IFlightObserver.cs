using Shared.domain;

namespace Shared.services;

public interface IFlightObserver
{
    // Called when flight data changes to notify all logged in clients
    void FlightsUpdated(IEnumerable<Flight> updatedFlights);
}