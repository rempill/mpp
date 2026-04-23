namespace Shared.utils;

public class ValidException : Exception
{
    public ValidException(string message) : base(message)
    {
    }

    public ValidException(string message, Exception inner) : base(message, inner)
    {
    }
}