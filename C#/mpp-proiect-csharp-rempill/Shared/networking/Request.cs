namespace Shared.networking;

public enum RequestType
{
    Login,
    Logout,
    GetAllFlights,
    SearchFlights,
    BuyTicket,
    UpdateTourists,
    GetTicketsForEmployee
}

public class Request
{
    public Request()
    {
    }

    public Request(RequestType type, object? data)
    {
        Type = type;
        Data = data;
    }

    public RequestType Type { get; init; }
    public object? Data { get; init; }
}