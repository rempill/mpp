using Shared.domain;

namespace Server.persistence;

public interface IFlightRepo : IRepo<Flight, long>
{
    List<Flight> FindAllWithAvailableSeats();
    List<Flight> FindByDestinationAndDate(string destination, DateTime date);
    bool DecreaseAvailableSeats(long flightId, int amount);
}