using log4net.Config;
using Microsoft.Extensions.Configuration;
using Server.networking;
using Server.persistence;
using Server.service;


var exeDir = AppContext.BaseDirectory;
XmlConfigurator.Configure(new FileInfo(Path.Combine(exeDir, "log4net.config")));

// build config
IConfiguration config = new ConfigurationBuilder()
    .SetBasePath(exeDir)
    .AddJsonFile("serverconfig.json", false, true)
    .Build();

// read values
var host = config["Networking:Host"] ?? "127.0.0.1";
var port = int.Parse(config["Networking:Port"] ?? "55555");

Console.WriteLine($"[Server] Starting on {host}:{port}");

var rawConn =
    config["Database:ConnectionString"] ?? "";

if (rawConn.StartsWith("Data Source=") && !Path.IsPathRooted(rawConn.Replace("Data Source=", "")))
{
    var path = rawConn.Replace("Data Source=", "").Trim();
    rawConn= $"Data Source={Path.GetFullPath(Path.Combine(AppContext.BaseDirectory, path))};";
}

// build database props dictionary
var dbProps = new Dictionary<string, string>
{
    ["ConnectionString"]= rawConn
};

Console.WriteLine($"[Server] DB: {dbProps["ConnectionString"]}");

// setup
var service = new TravelAgencyService(
    new EmployeeRepo(dbProps),
    new FlightRepo(dbProps),
    new TicketRepo(dbProps)
);

// start server
var server = new TravelAgencyConcurrentServer(host, port, service);
server.Start();