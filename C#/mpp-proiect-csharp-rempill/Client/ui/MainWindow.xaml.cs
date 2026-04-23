using System.Collections.ObjectModel;
using System.Windows;
using Shared.domain;
using Shared.services;

namespace Client.ui;

public partial class MainWindow : Window, IFlightObserver
{
    private readonly ITravelAgencyService _service;
    private Employee _loggedEmployee;

    public MainWindow(ITravelAgencyService service, Employee loggedEmployee)
    {
        InitializeComponent();
        _service = service;
        _loggedEmployee = loggedEmployee;

        DataContext = this;

        SearchDestinationField.TextChanged += (s, e) => SearchFlights();
        SearchDatePicker.SelectedDateChanged += (s, e) => SearchFlights();
    }

    public ObservableCollection<Flight> Flights { get; set; } = new();
    public ObservableCollection<TicketViewModel> Tickets { get; set; } = new();

    public void FlightsUpdated(IEnumerable<Flight> updatedFlights)
    {
        // update comes from bg thread, we must use Dispatcher to update UI
        Dispatcher.Invoke(() =>
        {
            Flights.Clear();
            foreach (var f in updatedFlights)
                Flights.Add(f);
        });
    }

    public void SetEmployee(Employee loggedEmployee)
    {
        _loggedEmployee = loggedEmployee;
        LoadFlights();
        LoadTickets();
    }

    private void LoadFlights()
    {
        try
        {
            var flights = _service.GetAllWithAvailableSeats();
            Flights.Clear();
            foreach (var f in flights)
                Flights.Add(f);
        }
        catch (Exception ex)
        {
            MessageBox.Show($"Error loading flights: {ex.Message}");
        }
    }

    private void LoadTickets()
    {
        try
        {
            Tickets.Clear();
            foreach (var t in _service.GetTicketsForEmployee(_loggedEmployee.Id))
                Tickets.Add(new TicketViewModel(t));
        }
        catch (Exception ex)
        {
            MessageBox.Show($"Error loading tickets: {ex.Message}");
        }
    }

    private void SearchFlights()
    {
        var dest = SearchDestinationField.Text;
        var date = SearchDatePicker.SelectedDate;
        try
        {
            if (!string.IsNullOrEmpty(dest) && date.HasValue)
            {
                var found = _service.SearchFlights(dest, date.Value);
                Flights.Clear();
                foreach (var f in found) Flights.Add(f);
            }
            else
            {
                LoadFlights();
            }
        }
        catch (Exception ex)
        {
            MessageBox.Show($"Error searching flights: {ex.Message}");
        }
    }

    private void HandleLogout_Click(object sender, RoutedEventArgs e)
    {
        try
        {
            _service.Logout(_loggedEmployee, this);

            var loginWindow = new LoginWindow(_service);
            loginWindow.Show();
            Close();
        }
        catch (Exception ex)
        {
            MessageBox.Show($"Logout error: {ex.Message}");
        }
    }

    private void HandleBuyTicket_Click(object sender, RoutedEventArgs e)
    {
        if (FlightsTable.SelectedItem is not Flight selected) return;

        var dialog = new TicketDialog(true);
        if (dialog.ShowDialog() == true)
        {
            var seats = dialog.Seats;
            var tourists = dialog.Tourists;
            try
            {
                _service.PurchaseTicket(selected, tourists.ToList(), seats, _loggedEmployee);
            }
            catch (Exception ex)
            {
                MessageBox.Show(ex.Message, "Eroare", MessageBoxButton.OK, MessageBoxImage.Error);
            }
        }
    }

    private void HandleModifyTicket_Click(object sender, RoutedEventArgs e)
    {
        if (TicketsTable.SelectedItem is not TicketViewModel selected) return;

        var dialog = new TicketDialog(false, selected.PassengersString);
        if (dialog.ShowDialog() == true)
        {
            var tourists = dialog.Tourists;
            try
            {
                var ok = _service.UpdateTourists(selected.Ticket, tourists.ToList());
                if (ok) LoadTickets();
            }
            catch (Exception ex)
            {
                MessageBox.Show(ex.Message, "Eroare", MessageBoxButton.OK, MessageBoxImage.Error);
            }
        }
    }
}

public class TicketViewModel
{
    public TicketViewModel(Ticket ticket)
    {
        Ticket = ticket;
    }

    public Ticket Ticket { get; }
    public Flight Flight => Ticket.Flight;
    public string PassengersString => string.Join(", ", Ticket.Passengers);
    public int Seats => Ticket.Passengers?.Count ?? 0;
    public string EmployeeName => Ticket.Employee?.Username ?? "";
}