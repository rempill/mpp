using System.Collections.Concurrent;
using System.IO;
using System.Net.Sockets;
using System.Text.Json;
using log4net;
using Shared.domain;
using Shared.DTOs;
using Shared.networking;
using Shared.services;

namespace Client.networking;

public class TravelAgencyServicesProxy(string host, int port) : ITravelAgencyService
{
    private static readonly ILog Logger = LogManager.GetLogger(typeof(TravelAgencyServicesProxy));

    // blocking collection to hold responses from the server, so methods can read through them
    private readonly BlockingCollection<Response> _qresponses = new();
    private TcpClient? _connection;
    private volatile bool _finished;

    private IFlightObserver? _observer;
    private StreamReader? _reader;

    private NetworkStream? _stream;
    private StreamWriter? _writer;

    public Employee? Login(string username, string password, IFlightObserver observer)
    {
        InitConnection();
        _observer = observer;

        SendRequest(new Request(RequestType.Login, new LoginDTO(username, password)));
        var response = ReadResponse();

        if (response.Type == ResponseType.AuthSuccess)
        {
            var jsonElement = (JsonElement)response.Data!;
            return JsonSerializer.Deserialize<Employee>(jsonElement.GetRawText());
        }

        CloseConnection();
        return null;
    }

    public void Logout(Employee employee, IFlightObserver observer)
    {
        SendRequest(new Request(RequestType.Logout, employee));
        ReadResponse();
        CloseConnection();
    }

    public IEnumerable<Flight> GetAllWithAvailableSeats()
    {
        SendRequest(new Request(RequestType.GetAllFlights, null));
        var response = ReadResponse();

        var jsonElement = (JsonElement)response.Data!;
        return JsonSerializer.Deserialize<List<Flight>>(jsonElement.GetRawText()) ?? new List<Flight>();
    }

    public IEnumerable<Flight> SearchFlights(string destination, DateTime departureDate)
    {
        SendRequest(new Request(RequestType.SearchFlights, new FlightSearchDTO(destination, departureDate)));
        var response = ReadResponse();
        var jsonElement = (JsonElement)response.Data!;
        return JsonSerializer.Deserialize<List<Flight>>(jsonElement.GetRawText()) ?? new List<Flight>();
    }

    public bool PurchaseTicket(Flight flight, List<string> tourists, int numberOfSeats, Employee employee)
    {
        SendRequest(new Request(RequestType.BuyTicket, new BuyTicketDTO(flight, tourists, numberOfSeats)));
        var response = ReadResponse();

        return response.Type == ResponseType.TicketBought;
    }

    public bool UpdateTourists(Ticket ticket, List<string> newTourists)
    {
        SendRequest(new Request(RequestType.UpdateTourists, new UpdateTouristsDTO(ticket, newTourists)));
        var response = ReadResponse();

        return response.Type == ResponseType.TouristsUpdated;
    }

    public IEnumerable<Ticket> GetTicketsForEmployee(long employeeId)
    {
        SendRequest(new Request(RequestType.GetTicketsForEmployee, employeeId));
        var response = ReadResponse();
        var jsonElement = (JsonElement)response.Data!;
        return JsonSerializer.Deserialize<List<Ticket>>(jsonElement.GetRawText()) ?? new List<Ticket>();
    }

    private void InitConnection()
    {
        Logger.Info($"Initializing connection to server at {host}:{port}");
        _connection = new TcpClient(host, port);
        _stream = _connection.GetStream();
        _writer = new StreamWriter(_stream) { AutoFlush = true };
        _reader = new StreamReader(_stream);
        _finished = false;

        // start bg reader task
        Task.Run(StartReader);
        Logger.Info("Connection established");
    }

    private void StartReader()
    {
        while (!_finished)
            try
            {
                var line = _reader?.ReadLine();
                if (line == null)
                {
                    _finished = true;
                    _qresponses.Add(Response.Error("Connection closed by server."));
                    break;
                }

                var response = JsonSerializer.Deserialize<Response>(line);
                if (response == null) continue;

                if (response.Type == ResponseType.UpdateNotification)
                {
                    Logger.Info("Recieved update notification from server");
                    HandleUpdate(response);
                }
                else
                {
                    Logger.Debug($"Recieved response from server: {response.Type}");
                    _qresponses.Add(response);
                }
            }
            catch (Exception ex)
            {
                if (!_finished)
                {
                    Logger.Error($"Connection closed: {ex.Message}");
                    _qresponses.Add(Response.Error("Connection lost: " + ex.Message));
                }

                _finished = true;
            }
    }

    private void HandleUpdate(Response response)
    {
        if (_observer == null || response.Data == null) return;

        // deserialize jsonelement into list of flights
        var jsonElement = (JsonElement)response.Data;
        var flights = JsonSerializer.Deserialize<List<Flight>>(jsonElement.GetRawText());

        _observer.FlightsUpdated(flights ?? new List<Flight>());
    }

    private void CloseConnection()
    {
        _finished = true;
        Logger.Info("Closing connection to server.");
        _writer?.Close();
        _reader?.Close();
        _connection?.Close();
    }

    private void SendRequest(Request request)
    {
        Logger.Debug($"Sending request to server: {request.Type}");
        var json = JsonSerializer.Serialize(request);
        _writer?.WriteLine(json);
    }

    private Response ReadResponse()
    {
        var response = _qresponses.Take();
        if (response.Type == ResponseType.Error)
        {
            Logger.Warn($"Recieved error response: {response.Message}");
            throw new Exception(response.Message);
        }

        return response;
    }
}