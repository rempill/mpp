using System.Net;
using System.Net.Sockets;
using log4net;
using Shared.services;

namespace Server.networking;

public class TravelAgencyConcurrentServer(string host, int port, ITravelAgencyService service)
{
    private static readonly ILog Logger = LogManager.GetLogger(typeof(TravelAgencyConcurrentServer));
    private volatile bool _running;
    private TcpListener? _server;

    public void Start()
    {
        // handle host from config
        var address = host.ToLower() == "any" ? IPAddress.Any : IPAddress.Parse(host);

        _server = new TcpListener(address, port);
        _server.Start();
        _running = true;
        Logger.Info($"Server started on {address}:{port}...");

        while (_running)
            try
            {
                var client = _server.AcceptTcpClient();
                Logger.Info("Client connected: " + client.Client.RemoteEndPoint);

                var worker = new TravelAgencyClientWorker(service, client);
                Task.Run(() => worker.Run());
            }
            catch (SocketException) when (!_running)
            {
                Logger.Info("Server listener has stopped");
            }
    }

    public void Stop()
    {
        _running = false;
        _server?.Stop();
    }
}