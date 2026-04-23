package Repo;

import Domain.Ticket;

import java.util.List;

public interface TicketRepository extends Repository<Ticket, Long> {
    boolean updateTourists(Long ticketId, List<String> tourists);
    List<Ticket> findByEmployeeId(Long employeeId);
}
