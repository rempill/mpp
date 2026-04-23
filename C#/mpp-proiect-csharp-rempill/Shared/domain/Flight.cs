namespace Shared.domain;

public class Flight : Entity<long>
{
    public Flight(long id, string destination, DateTime departureTime, string airportName, int availableSeats) :
        base(id)
    {
        Destination = destination;
        DepartureTime = departureTime;
        AirportName = airportName;
        AvailableSeats = availableSeats;
    }

    public string Destination { get; set; }

    public DateTime DepartureTime { get; set; }

    public string AirportName { get; set; }

    public int AvailableSeats { get; set; }
}