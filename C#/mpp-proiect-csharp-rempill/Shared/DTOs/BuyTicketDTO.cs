using Shared.domain;

namespace Shared.DTOs;

[Serializable]
public class BuyTicketDTO(Flight flight, List<string> tourists, int seats)
{
    public Flight Flight { get; init; } = flight;
    public List<string> Tourists { get; init; } = tourists;
    public int Seats { get; init; } = seats;
}