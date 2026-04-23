namespace Shared.utils;

public class RepoException : Exception
{
    public RepoException(string message) : base(message)
    {
    }

    public RepoException(string message, Exception inner) : base(message, inner)
    {
    }
}