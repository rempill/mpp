using System.Net.Sockets;
using System.Text;
using System.Text.Json;
using log4net;
using Shared.domain;
using Shared.DTOs;
using Shared.networking;
using Shared.services;

namespace Server.networking;

// implements IFlightObserver to push updates back to this specific client
public class TravelAgencyClientWorker(
    ITravelAgencyService service,
    TcpClient connection
) : IFlightObserver
{
    private static readonly ILog Logger = LogManager.GetLogger(typeof(TravelAgencyClientWorker));
    private readonly object _lock = new(); // for thread-safe writing
    private readonly NetworkStream _stream = connection.GetStream();
    private volatile bool _connected;
    private Employee? _currentEmployee;

    public void FlightsUpdated(IEnumerable<Flight> updatedFlights)
    {
        try
        {
            // Pushing update notification to client
            SendResponse(new Response(ResponseType.UpdateNotification, updatedFlights, null));
        }
        catch (Exception ex)
        {
            Logger.Error("Failed to send update notification", ex);
        }
    }

    public void Run()
    {
        _connected = true;
        try
        {
            using var reader = new StreamReader(_stream, Encoding.UTF8);
            while (_connected)
            {
                // read one JSON line
                var requestLine = reader.ReadLine();
                if (requestLine == null) break;

                var request = JsonSerializer.Deserialize<Request>(requestLine);
                if (request == null) continue;

                var response = HandleRequest(request);
                SendResponse(response);
            }
        }
        catch (Exception ex)
        {
            Logger.Error("Worker loop error", ex);
        }
        finally
        {
            Close();
        }
    }

    private Response HandleRequest(Request request)
    {
        try
        {
            return request.Type switch
            {
                RequestType.Login => HandleLogin(DeserializeData<LoginDTO>(request.Data)! ),
                RequestType.Logout => HandleLogout(),
                RequestType.GetAllFlights => new Response(ResponseType.Flights, service.GetAllWithAvailableSeats(), null),
                RequestType.SearchFlights => HandleSearch(DeserializeData<FlightSearchDTO>(request.Data)! ),
                RequestType.BuyTicket => HandleBuyTicket(
                    DeserializeData<BuyTicketDTO>(request.Data)! ),
                RequestType.UpdateTourists => HandleUpdateTourists(
                    DeserializeData<UpdateTouristsDTO>(request.Data)! ),
                RequestType.GetTicketsForEmployee => HandleGetTicketsForEmployee(request.Data),
                _ => Response.Error("Unknown request type: " + request.Type)
            };
        }
        catch (Exception ex)
        {
            Logger.Error("Error handling request", ex);
            return Response.Error(ex.Message);
        }
    }

    private Response HandleLogin(LoginDTO dto)
    {
        var emp = service.Login(dto.Username, dto.Password, this);
        if (emp == null) return new Response(ResponseType.AuthFailed, null, "Invalid username or password");

        _currentEmployee = emp;
        return new Response(ResponseType.AuthSuccess, emp, null);
    }

    private Response HandleLogout()
    {
        if (_currentEmployee != null) service.Logout(_currentEmployee, this);
        _connected = false;
        return Response.Ok(null);
    }

    private Response HandleSearch(FlightSearchDTO dto)
    {
        return Response.Ok(service.SearchFlights(dto.Destination, dto.DepartureDate));
    }

    private static T? DeserializeData<T>(object? data)
    {
        if (data == null) return default;
        if (data is JsonElement element)
            return JsonSerializer.Deserialize<T>(element.GetRawText());

        return JsonSerializer.Deserialize<T>(JsonSerializer.Serialize(data));
    }

    private Response HandleBuyTicket(BuyTicketDTO dto)
    {
        service.PurchaseTicket(dto.Flight, dto.Tourists, dto.Seats, _currentEmployee!);
        return new Response(ResponseType.TicketBought);
    }

    private Response HandleUpdateTourists(UpdateTouristsDTO dto)
    {
        var updated = service.UpdateTourists(dto.Ticket, dto.NewTourists);
        return updated ? new Response(ResponseType.TouristsUpdated) : Response.Error("Update failed");
    }

    private Response HandleGetTicketsForEmployee(object? data)
    {
        var id = long.Parse(data?.ToString() ?? "0");
        return new Response(ResponseType.EmployeeTickets, service.GetTicketsForEmployee(id), null);
    }

    private void SendResponse(Response response)
    {
        // thread-safe writing to the stream
        lock (_lock)
        {
            var json = JsonSerializer.Serialize(response);
            var data = Encoding.UTF8.GetBytes(json + "\n");
            _stream.Write(data, 0, data.Length);
            _stream.Flush();
        }
    }

    private void Close()
    {
        _connected = false;
        _stream.Close();
        connection.Close();
    }
}