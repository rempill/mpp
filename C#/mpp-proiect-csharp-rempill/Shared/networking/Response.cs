namespace Shared.networking;

public enum ResponseType
{
    Ok,
    Error,
    Flights,
    Tickets,
    AuthSuccess,
    AuthFailed,
    TicketBought,
    TicketUpdated,
    TouristsUpdated,
    EmployeeTickets,
    UpdateNotification,
    FlightUpdated
}

public class Response
{
    public Response()
    { }

    public Response(ResponseType responseType, object? data, string? message)
    {
        Type = responseType;
        Data = data;
        Message = message;
    }

    public Response(ResponseType type) : this(type, null, null)
    {
    }

    public ResponseType Type { get; init; }
    public object? Data { get; init; }
    public string? Message { get; init; }

    public static Response Ok(object? data)
    {
        return new Response(ResponseType.Ok, data, null);
    }

    public static Response Error(string message)
    {
        return new Response(ResponseType.Error, null, message);
    }
}