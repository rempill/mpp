using System.Windows;
using Shared.services;

namespace Client.ui;

public partial class LoginWindow : Window
{
    private readonly ITravelAgencyService _service;

    public LoginWindow(ITravelAgencyService service)
    {
        InitializeComponent();
        _service = service;
    }

    private void HandleLogin_Click(object sender, RoutedEventArgs e)
    {
        var username = UsernameField.Text;
        var password = PasswordField.Password;

        // clear prev error
        ErrorLabel.Content = "";

        try
        {
            var mainWindow = new MainWindow(_service, null!);

            var employee = _service.Login(username, password, mainWindow);

            if (employee != null)
            {
                mainWindow.SetEmployee(employee);
                mainWindow.Show();
                Close();
            }
            else
            {
                ErrorLabel.Content = "Invalid username or password";
            }
        }
        catch (Exception ex)
        {
            // handle networking issues like user alr logge in
            ErrorLabel.Content = $"Login error: {ex.Message}";
        }
    }
}