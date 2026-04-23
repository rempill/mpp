namespace Shared.domain;

public class Ticket : Entity<long>
{
    public Ticket(long id, Flight flight, Employee employee, List<string> passengers) : base(id)
    {
        Flight = flight;
        Employee = employee;
        Passengers = passengers;
    }

    public Flight Flight { get; set; }

    public Employee Employee { get; set; }

    public List<string> Passengers { get; set; }
}