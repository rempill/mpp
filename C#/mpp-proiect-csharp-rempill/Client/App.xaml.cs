using System.IO;
using System.Windows;
using Client.networking;
using Client.ui;
using log4net.Config;
using Microsoft.Extensions.Configuration;
using Shared.services;

namespace Client;

public partial class App : Application
{
    private ITravelAgencyService _serviceProxy;

    protected override void OnStartup(StartupEventArgs e)
    {
        base.OnStartup(e);

        var exeDir = AppContext.BaseDirectory;

        // init logging
        XmlConfigurator.Configure(new FileInfo(Path.Combine(exeDir, "log4net.config")));

        // load config
        var config = new ConfigurationBuilder()
            .SetBasePath(exeDir)
            .AddJsonFile("clientconfig.json", false)
            .Build();

        var host = config["Networking:Host"] ?? "127.0.0.1";
        var port = int.Parse(config["Networking:Port"] ?? "55555");

        // init networking proxy
        _serviceProxy = new TravelAgencyServicesProxy(host, port);

        // launch login window
        var loginWin = new LoginWindow(_serviceProxy);
        loginWin.Show();
    }
}