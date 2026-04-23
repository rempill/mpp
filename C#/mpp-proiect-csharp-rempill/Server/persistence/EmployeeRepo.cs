using log4net;
using Microsoft.Data.Sqlite;
using Server.utils;
using Shared.domain;

namespace Server.persistence;

public class EmployeeRepo : IEmployeeRepo
{
    private static readonly ILog Log = LogManager.GetLogger("EmployeeRepo");
    private readonly IDictionary<string, string> _props;

    public EmployeeRepo(IDictionary<string, string> props)
    {
        Log.Info("Creating EmployeeRepo");
        _props = props;
    }

    public Employee? FindByUsername(string username)
    {
        Log.InfoFormat("Entering FindByUsername with username={0}", username);

        try
        {
            using (var con = DBUtils.GetConnection(_props))
            using (var comm = con.CreateCommand())
            {
                comm.CommandText = "SELECT id, name, password, agency FROM employees WHERE name=@name";
                var paramName = comm.CreateParameter();
                paramName.ParameterName = "@name";
                paramName.Value = username;
                comm.Parameters.Add(paramName);

                using (var dataR = comm.ExecuteReader())
                {
                    if (dataR.Read())
                    {
                        var id = dataR.GetInt64(0);
                        var name = dataR.GetString(1);
                        var password = dataR.GetString(2);
                        var agency = dataR.GetString(3);
                        var employee = new Employee(id, name, password, agency) { Id = id };
                        Log.InfoFormat("Exiting FindByUsername with value {0}", employee);
                        return employee;
                    }
                }
            }

            Log.InfoFormat("Exiting FindByUsername with value {0}", null);
            return null;
        }
        catch (SqliteException ex)
        {
            Log.Error("SQLite error in FindByUsername", ex);
            throw;
        }
        catch (Exception ex)
        {
            Log.Error("Unexpected error in FindByUsername", ex);
            throw;
        }
    }

    public List<Employee> FindAll()
    {
        throw new NotImplementedException("FindAll is not implemented for EmployeeRepo.");
    }

    public Employee FindById(long id)
    {
        throw new NotImplementedException("FindById is not implemented for EmployeeRepo.");
    }

    public bool Save(Employee item)
    {
        throw new NotImplementedException("Save is not implemented for EmployeeRepo.");
    }

    public Employee Delete(long id)
    {
        throw new NotImplementedException("Delete is not implemented for EmployeeRepo.");
    }

    public bool Update(Employee item)
    {
        throw new NotImplementedException("Update is not implemented for EmployeeRepo.");
    }
}