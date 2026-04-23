using Shared.domain;

namespace Server.persistence;

public interface ITicketRepo : IRepo<Ticket, long>
{
    bool UpdateTourists(long ticketId, List<string> tourists);
    List<Ticket> FindByEmployeeId(long employeeId);
}