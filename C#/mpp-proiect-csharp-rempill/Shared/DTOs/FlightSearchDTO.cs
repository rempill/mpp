namespace Shared.DTOs;

public class FlightSearchDTO(string destination, DateTime departureDate)
{
    public string Destination { get; init; } = destination;
    public DateTime DepartureDate { get; init; } = departureDate;
}