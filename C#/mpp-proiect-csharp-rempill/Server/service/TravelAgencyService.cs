using System.Collections.Concurrent;
using log4net;
using Server.persistence;
using Shared.domain;
using Shared.services;
using Shared.utils;

namespace Server.service;

public class TravelAgencyService(
    IEmployeeRepo employeeRepo,
    IFlightRepo flightRepo,
    ITicketRepo ticketRepo) : ITravelAgencyService
{
    private static readonly ILog Logger = LogManager.GetLogger(typeof(TravelAgencyService));

    // thread-safe registry of active observers ( username -> observer )
    private readonly ConcurrentDictionary<string, IFlightObserver> _observers = new();

    public Employee? Login(string username, string password, IFlightObserver observer)
    {
        Logger.Info($"Login attempt for {username}");
        if (_observers.ContainsKey(username))
        {
            Logger.Warn($"Login failed for user: {username} ( already logged in )");
            throw new ValidException("User already logged in.");
        }

        var employee = employeeRepo.FindByUsername(username);
        if (employee != null && employee.Password == password)
        {
            Logger.Info($"Login successful for {username}");
            _observers[username] = observer;
            return employee;
        }

        Logger.Warn($"Login failed for {username} ( invalid credentials )");
        return null;
    }

    public void Logout(Employee employee, IFlightObserver observer)
    {
        Logger.Info($"Logout for {observer}");
        _observers.TryRemove(employee.Username, out _);
    }

    public IEnumerable<Flight> GetAllWithAvailableSeats()
    {
        Logger.Info("Fetching all flights with available seats");
        return flightRepo.FindAllWithAvailableSeats();
    }

    public IEnumerable<Flight> SearchFlights(string destination, DateTime departureDate)
    {
        Logger.Info($"Searching flights for destination: {destination}, departureDate: {departureDate}");
        return flightRepo.FindByDestinationAndDate(destination, departureDate);
    }

    public bool PurchaseTicket(Flight flight, List<string> tourists, int numberOfSeats, Employee employee)
    {
        Logger.Info($"Purchase ticket attempt for flight {flight.Id} by {employee.Username}");

        if (numberOfSeats <= 0)
            throw new ValidException("Number of seats must be positive.");

        if (tourists == null || tourists.Count != numberOfSeats)
            throw new ValidException("Tourist count must match the number of seats.");

        var seatDecreased = flightRepo.DecreaseAvailableSeats(flight.Id, numberOfSeats);
        if (!seatDecreased)
            throw new RepoException("Failed to decrease available seats.");

        Ticket ticket = new(0, flight, employee, tourists);
        if (!ticketRepo.Save(ticket))
            throw new RepoException("Failed to save ticket.");

        Logger.Info($"Ticket purchased successfully for flight {flight.Id}");

        // trigger async notif for all observers
        NotifyObservers();
        return true;
    }

    public bool UpdateTourists(Ticket ticket, List<string> newTourists)
    {
        Logger.Info($"Updating tourists for ticket {ticket.Id}");

        if (newTourists == null || newTourists.Count == 0 || newTourists.All(string.IsNullOrWhiteSpace))
        {
            Logger.Warn("Update failed: Empty or null tourist list");
            throw new ValidException("At least one tourist name is required.");
        }

        var seatCount = ticket.Passengers.Count;
        if (newTourists.Count != seatCount)
        {
            Logger.Warn($"Update failed: Count mismatch ( Expected {seatCount} seats, got {newTourists.Count} )");
            throw new ValidException($"Exactly {seatCount} tourist names must be provided.");
        }

        var updated = ticketRepo.UpdateTourists(ticket.Id, newTourists);
        if (updated) Logger.Info($"Ticket {ticket.Id} updated successfully");
        
        NotifyObservers();
        return updated;
    }

    public IEnumerable<Ticket> GetTicketsForEmployee(long employeeId)
    {
        Logger.Info($"Fetching tickets for employee ID: {employeeId}");
        return ticketRepo.FindByEmployeeId(employeeId);
    }

    private void NotifyObservers()
    {
        var updatedFlights = GetAllWithAvailableSeats().ToList();
        foreach (var observer in _observers.Values)
            Task.Run(() =>
                {
                    try
                    {
                        observer.FlightsUpdated(updatedFlights);
                    }
                    catch (Exception ex)
                    {
                        Logger.Error("Error notifying observer", ex);
                    }
                }
            );
    }
}