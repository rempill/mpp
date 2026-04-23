using log4net;
using Microsoft.Data.Sqlite;
using Server.utils;
using Shared.domain;

namespace Server.persistence;

public class TicketRepo : ITicketRepo
{
    private static readonly ILog Log = LogManager.GetLogger("TicketRepo");
    private readonly IDictionary<string, string> _props;

    public TicketRepo(IDictionary<string, string> props)
    {
        Log.Info("Creating TicketRepo");
        _props = props;
    }

    public List<Ticket> FindByEmployeeId(long employeeId)
    {
        var tickets = new List<Ticket>();
        try
        {
            using (var con = DBUtils.GetConnection(_props))
            using (var comm = con.CreateCommand())
            {
                comm.CommandText =
                    @"SELECT t.id, t.passengers, f.id, f.destination, f.departure_time, f.airport_name, e.id, e.name, e.password, e.agency
                                   FROM tickets t 
                                   JOIN flights f ON t.flight_id = f.id 
                                   JOIN employees e ON t.employee_id = e.id
                                   WHERE t.employee_id = @employeeId";

                var employeeIdParam = comm.CreateParameter();
                employeeIdParam.ParameterName = "@employeeId";
                employeeIdParam.Value = employeeId;
                comm.Parameters.Add(employeeIdParam);

                using (var dataR = comm.ExecuteReader())
                {
                    while (dataR.Read())
                    {
                        var ticketId = dataR.GetInt64(0);
                        var tourists = dataR.GetString(1).Split(',').ToList();
                        var flightId = dataR.GetInt64(2);
                        var destination = dataR.GetString(3);
                        var departureTime = DateTime.Parse(dataR.GetString(4));
                        var airportName = dataR.GetString(5);
                        var flight = new Flight(flightId, destination, departureTime, airportName, 0) { Id = flightId };
                        var empId = dataR.GetInt64(6);
                        var empName = dataR.GetString(7);
                        var empPassword = dataR.GetString(8);
                        var empAgency = dataR.GetString(9);
                        var employee = new Employee(empId, empName, empPassword, empAgency) { Id = empId };
                        tickets.Add(new Ticket(ticketId, flight, employee, tourists) { Id = ticketId });
                    }
                }
            }
        }
        catch (SqliteException ex)
        {
            Log.Error("SQLite error in FindByEmployeeId", ex);
            throw;
        }
        catch (Exception ex)
        {
            Log.Error("Unexpected error in FindByEmployeeId", ex);
            throw;
        }

        return tickets;
    }

    public bool Save(Ticket ticket)
    {
        Log.InfoFormat("Entering Save with ticketId={0}", ticket.Id);

        try
        {
            using (var con = DBUtils.GetConnection(_props))
            using (var comm = con.CreateCommand())
            {
                comm.CommandText =
                    "INSERT INTO tickets (flight_id, employee_id, passengers) VALUES (@flightId, @employeeId, @passengers)";

                var flightParam = comm.CreateParameter();
                flightParam.ParameterName = "@flightId";
                flightParam.Value = ticket.Flight.Id;
                comm.Parameters.Add(flightParam);

                var employeeParam = comm.CreateParameter();
                employeeParam.ParameterName = "@employeeId";
                employeeParam.Value = ticket.Employee.Id;
                comm.Parameters.Add(employeeParam);

                var passengersParam = comm.CreateParameter();
                passengersParam.ParameterName = "@passengers";
                passengersParam.Value = string.Join(",", ticket.Passengers);
                comm.Parameters.Add(passengersParam);

                comm.ExecuteNonQuery();
            }

            Log.InfoFormat("Exiting Save with value {0}", ticket);
            return true;
        }
        catch (SqliteException ex)
        {
            Log.Error("SQLite error in Save", ex);
            throw;
        }
        catch (Exception ex)
        {
            Log.Error("Unexpected error in Save", ex);
            throw;
        }
    }

    public bool UpdateTourists(long ticketId, List<string> tourists)
    {
        Log.InfoFormat("Entering UpdateTourists with ticketId={0}", ticketId);

        try
        {
            using (var con = DBUtils.GetConnection(_props))
            using (var comm = con.CreateCommand())
            {
                comm.CommandText = "UPDATE tickets SET passengers=@passengers WHERE id=@id";

                var passengersParam = comm.CreateParameter();
                passengersParam.ParameterName = "@passengers";
                passengersParam.Value = string.Join(",", tourists);
                comm.Parameters.Add(passengersParam);

                var idParam = comm.CreateParameter();
                idParam.ParameterName = "@id";
                idParam.Value = ticketId;
                comm.Parameters.Add(idParam);

                var rows = comm.ExecuteNonQuery();
                var updated = rows > 0;
                Log.InfoFormat("Exiting UpdateTourists with value {0}", updated);
                return updated;
            }
        }
        catch (SqliteException ex)
        {
            Log.Error("SQLite error in UpdateTourists", ex);
            throw;
        }
        catch (Exception ex)
        {
            Log.Error("Unexpected error in UpdateTourists", ex);
            throw;
        }
    }

    public List<Ticket> FindAll()
    {
        throw new NotImplementedException("FindAll is not implemented for TicketRepo.");
    }

    public Ticket FindById(long id)
    {
        throw new NotImplementedException("FindById is not implemented for TicketRepo.");
    }

    public Ticket Delete(long id)
    {
        throw new NotImplementedException("Delete is not implemented for TicketRepo.");
    }

    public bool Update(Ticket item)
    {
        throw new NotImplementedException("Update is not implemented for TicketRepo.");
    }
}