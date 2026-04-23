using Shared.domain;

namespace Shared.services;

public interface ITravelAgencyService
{
    // auth
    Employee? Login(string username, string password, IFlightObserver observer);
    void Logout(Employee employee, IFlightObserver observer);

    // business logic
    IEnumerable<Flight> GetAllWithAvailableSeats();
    IEnumerable<Flight> SearchFlights(string destination, DateTime departureDate);
    bool PurchaseTicket(Flight flight, List<string> tourists, int numberOfSeats, Employee employee);
    bool UpdateTourists(Ticket ticket, List<string> newTourists);
    IEnumerable<Ticket> GetTicketsForEmployee(long employeeId);
}