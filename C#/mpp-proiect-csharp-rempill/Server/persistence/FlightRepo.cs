using log4net;
using Microsoft.Data.Sqlite;
using Server.utils;
using Shared.domain;

namespace Server.persistence;

public class FlightRepo : IFlightRepo
{
    private static readonly ILog Log = LogManager.GetLogger("FlightRepo");
    private readonly IDictionary<string, string> _props;

    public FlightRepo(IDictionary<string, string> props)
    {
        Log.Info("Creating FlightRepo");
        _props = props;
    }

    public List<Flight> FindAllWithAvailableSeats()
    {
        Log.Info("Entering FindAllWithAvailableSeats");

        try
        {
            var flights = new List<Flight>();
            using (var con = DBUtils.GetConnection(_props))
            using (var comm = con.CreateCommand())
            {
                comm.CommandText =
                    "SELECT id, destination, departure_time, airport_name, available_seats FROM flights WHERE available_seats > 0";

                using (var dataR = comm.ExecuteReader())
                {
                    while (dataR.Read())
                    {
                        var id = dataR.GetInt64(0);
                        var destination = dataR.GetString(1);
                        var departureTime = DateTime.Parse(dataR.GetString(2));
                        var airportName = dataR.GetString(3);
                        var availableSeats = dataR.GetInt32(4);
                        flights.Add(new Flight(id, destination, departureTime, airportName, availableSeats)
                            { Id = id });
                    }
                }
            }

            Log.InfoFormat("Exiting FindAllWithAvailableSeats with count={0}", flights.Count);
            return flights;
        }
        catch (SqliteException ex)
        {
            Log.Error("SQLite error in FindAllWithAvailableSeats", ex);
            throw;
        }
        catch (Exception ex)
        {
            Log.Error("Unexpected error in FindAllWithAvailableSeats", ex);
            throw;
        }
    }

    public List<Flight> FindByDestinationAndDate(string destination, DateTime date)
    {
        Log.InfoFormat("Entering FindByDestinationAndDate destination={0} date={1}", destination, date);

        try
        {
            var flights = new List<Flight>();
            using (var con = DBUtils.GetConnection(_props))
            using (var comm = con.CreateCommand())
            {
                comm.CommandText =
                    "SELECT id, destination, departure_time, airport_name, available_seats FROM flights WHERE destination=@destination AND date(departure_time)=date(@date)";

                var destParam = comm.CreateParameter();
                destParam.ParameterName = "@destination";
                destParam.Value = destination;
                comm.Parameters.Add(destParam);

                var dateParam = comm.CreateParameter();
                dateParam.ParameterName = "@date";
                dateParam.Value = date.ToString("o");
                comm.Parameters.Add(dateParam);

                using (var dataR = comm.ExecuteReader())
                {
                    while (dataR.Read())
                    {
                        var id = dataR.GetInt64(0);
                        var dbDestination = dataR.GetString(1);
                        var departureTime = DateTime.Parse(dataR.GetString(2));
                        var airportName = dataR.GetString(3);
                        var availableSeats = dataR.GetInt32(4);
                        flights.Add(new Flight(id, dbDestination, departureTime, airportName, availableSeats)
                            { Id = id });
                    }
                }
            }

            Log.InfoFormat("Exiting FindByDestinationAndDate with count={0}", flights.Count);
            return flights;
        }
        catch (SqliteException ex)
        {
            Log.Error("SQLite error in FindByDestinationAndDate", ex);
            throw;
        }
        catch (Exception ex)
        {
            Log.Error("Unexpected error in FindByDestinationAndDate", ex);
            throw;
        }
    }

    public bool DecreaseAvailableSeats(long flightId, int amount)
    {
        Log.InfoFormat("Entering DecreaseAvailableSeats flightId={0} amount={1}", flightId, amount);

        try
        {
            using (var con = DBUtils.GetConnection(_props))
            using (var comm = con.CreateCommand())
            {
                comm.CommandText =
                    "UPDATE flights SET available_seats = available_seats - @amount WHERE id=@id AND available_seats >= @amount";

                var amountParam = comm.CreateParameter();
                amountParam.ParameterName = "@amount";
                amountParam.Value = amount;
                comm.Parameters.Add(amountParam);

                var idParam = comm.CreateParameter();
                idParam.ParameterName = "@id";
                idParam.Value = flightId;
                comm.Parameters.Add(idParam);

                var rows = comm.ExecuteNonQuery();
                var updated = rows > 0;
                Log.InfoFormat("Exiting DecreaseAvailableSeats with value {0}", updated);
                return updated;
            }
        }
        catch (SqliteException ex)
        {
            Log.Error("SQLite error in DecreaseAvailableSeats", ex);
            throw;
        }
        catch (Exception ex)
        {
            Log.Error("Unexpected error in DecreaseAvailableSeats", ex);
            throw;
        }
    }

    public List<Flight> FindAll()
    {
        throw new NotImplementedException("FindAll is not implemented for FlightRepo.");
    }

    public Flight FindById(long id)
    {
        throw new NotImplementedException("FindById is not implemented for FlightRepo.");
    }

    public bool Save(Flight item)
    {
        throw new NotImplementedException("Save is not implemented for FlightRepo.");
    }

    public Flight Delete(long id)
    {
        throw new NotImplementedException("Delete is not implemented for FlightRepo.");
    }

    public bool Update(Flight item)
    {
        throw new NotImplementedException("Update is not implemented for FlightRepo.");
    }
}