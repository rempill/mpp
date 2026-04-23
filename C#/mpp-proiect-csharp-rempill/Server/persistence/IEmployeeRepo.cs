using Shared.domain;

namespace Server.persistence;

public interface IEmployeeRepo : IRepo<Employee, long>
{
    Employee? FindByUsername(string username);
}