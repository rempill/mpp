using System.Windows;

namespace Client.ui;

public partial class TicketDialog : Window
{
    public TicketDialog(bool showSeats, string initialTourists = "", int initialSeats = 1)
    {
        InitializeComponent();
        if (!showSeats)
        {
            SeatsLabel.Visibility = Visibility.Collapsed;
            SeatsBox.Visibility = Visibility.Collapsed;
        }
        else
        {
            SeatsLabel.Visibility = Visibility.Visible;
            SeatsBox.Visibility = Visibility.Visible;
            SeatsBox.Text = initialSeats.ToString();
        }

        TouristsBox.Text = initialTourists;
    }

    public int Seats { get; private set; }
    public string[] Tourists { get; private set; } = Array.Empty<string>();

    private void OkButton_Click(object sender, RoutedEventArgs e)
    {
        if (SeatsLabel.Visibility == Visibility.Visible)
        {
            if (!int.TryParse(SeatsBox.Text, out var seats) || seats <= 0)
            {
                MessageBox.Show("Introduceți un număr valid de locuri.", "Eroare", MessageBoxButton.OK,
                    MessageBoxImage.Error);
                return;
            }

            Seats = seats;
        }

        Tourists = TouristsBox.Text.Split(new[] { ',' }, StringSplitOptions.RemoveEmptyEntries)
            .Select(t => t.Trim()).Where(t => !string.IsNullOrEmpty(t)).ToArray();
        if (Tourists.Length == 0)
        {
            MessageBox.Show("Introduceți cel puțin un turist.", "Eroare", MessageBoxButton.OK, MessageBoxImage.Error);
            return;
        }

        DialogResult = true;
        Close();
    }

    private void CancelButton_Click(object sender, RoutedEventArgs e)
    {
        DialogResult = false;
        Close();
    }
}