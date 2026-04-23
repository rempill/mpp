using System.Data;
using Microsoft.Data.Sqlite;

namespace Server.utils;

public static class DBUtils
{
    private static IDbConnection? _instance;

    public static IDbConnection GetConnection(IDictionary<string, string> props)
    {
        if (_instance == null || _instance.State == ConnectionState.Closed)
        {
            _instance = GetNewConnection(props);
            _instance.Open();
        }

        return _instance;
    }

    private static IDbConnection GetNewConnection(IDictionary<string, string> props)
    {
        var connectionString = props["ConnectionString"];
        return new SqliteConnection(connectionString);
    }
}