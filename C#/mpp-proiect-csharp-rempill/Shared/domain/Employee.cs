namespace Shared.domain;

public class Employee : Entity<long>
{
    public Employee(long id, string username, string password, string agency) : base(id)
    {
        Username = username;
        Password = password;
        Agency = agency;
    }

    public string Username { get; set; }

    public string Password { get; set; }

    public string Agency { get; set; }
}