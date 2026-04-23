using Shared.domain;

namespace Shared.DTOs;

public class UpdateTouristsDTO(Ticket ticket, List<string> newTourists)
{
    public Ticket Ticket { get; init; } = ticket;
    public List<string> NewTourists { get; init; } = newTourists;
}