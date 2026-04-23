package ui;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import Services.ITravelAgencyService;
import Domain.Flight;
import Domain.Employee;
import Domain.Ticket;
import Services.FlightObserver;
import java.time.LocalDate;
import java.util.List;
import javafx.scene.layout.GridPane;
import javafx.stage.Stage;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;

public class MainController implements FlightObserver {
    @FXML private TableView<Flight> flightsTable;
    @FXML private TableColumn<Flight, String> destinationColumn;
    @FXML private TableColumn<Flight, String> departureColumn;
    @FXML private TableColumn<Flight, String> airportColumn;
    @FXML private TableColumn<Flight, Integer> seatsColumn;
    @FXML private TextField searchDestinationField;
    @FXML private DatePicker searchDatePicker;
    @FXML private TableView<Ticket> ticketsTable;
    @FXML private TableColumn<Ticket, Long> ticketIdColumn;
    @FXML private TableColumn<Ticket, String> ticketFlightColumn;
    @FXML private TableColumn<Ticket, String> ticketTouristsColumn;
    @FXML private TableColumn<Ticket, String> ticketEmployeeColumn;

    private ITravelAgencyService service;
    private Employee loggedEmployee;
    private final ObservableList<Flight> flights = FXCollections.observableArrayList();
    private final ObservableList<Ticket> tickets = FXCollections.observableArrayList();

    public void setService(ITravelAgencyService service, Employee employee) {
        this.service = service;
        this.loggedEmployee = employee;
        loadFlights();
        loadTickets();
    }

    @Override
    public void flightsUpdated(List<Flight> updatedFlights) {
        javafx.application.Platform.runLater(() -> flights.setAll(updatedFlights));
    }

    @FXML
    public void initialize() {
        destinationColumn.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(cellData.getValue().getDestination()));
        departureColumn.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(cellData.getValue().getDepartureTime().toString()));
        airportColumn.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(cellData.getValue().getAirportName()));
        seatsColumn.setCellValueFactory(cellData -> new javafx.beans.property.SimpleObjectProperty<>(cellData.getValue().getAvailableSeats()));
        flightsTable.setItems(flights);
        // Ticket table setup
        ticketIdColumn.setCellValueFactory(cellData -> new javafx.beans.property.SimpleObjectProperty<>(cellData.getValue().getId()));
        ticketFlightColumn.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(cellData.getValue().getFlight().getDestination()));
        ticketTouristsColumn.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(String.join(", ", cellData.getValue().getPassengers())));
        ticketEmployeeColumn.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(cellData.getValue().getEmployee().getUsername()));
        ticketsTable.setItems(tickets);
        // Auto-search on change
        searchDestinationField.textProperty().addListener((obs, oldVal, newVal) -> searchFlights());
        searchDatePicker.valueProperty().addListener((obs, oldVal, newVal) -> searchFlights());
    }

    private void loadFlights() {
        try {
            List<Flight> allFlights = service.getAllWithAvailableSeats();
            flights.setAll(allFlights != null ? allFlights : java.util.List.of());
        } catch (Exception e) {
            showError(e.getMessage());
        }
    }

    private void loadTickets() {
        try {
            List<Ticket> ticketList = service.getTicketsForEmployee(loggedEmployee.getId());
            tickets.setAll(ticketList != null ? ticketList : java.util.List.of());
        } catch (Exception e) {
            showError(e.getMessage());
        }
    }

    @FXML
    private void handleRefresh() {
        loadFlights();
        loadTickets();
    }

    private void searchFlights() {
        String dest = searchDestinationField.getText();
        LocalDate date = searchDatePicker.getValue();
        try {
            if (dest != null && !dest.isEmpty() && date != null) {
                List<Flight> found = service.searchFlights(dest, date.atStartOfDay());
                flights.setAll(found);
            } else {
                loadFlights();
            }
        } catch (Exception e) {
            showError(e.getMessage());
        }
    }

    @FXML
    private void handleLogout() {
        try {
            Stage mainStage = (Stage) flightsTable.getScene().getWindow();
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/ui/LoginView.fxml"));
            Parent root = loader.load();
            LoginController loginController = loader.getController();
            loginController.setService(service);
            mainStage.setTitle("Travel Agency Login");
            mainStage.setScene(new Scene(root));
        } catch (Exception e) {
            showError(e.getMessage());
        }
    }

    @FXML
    private void handleBuyTicket() {
        Flight selected = flightsTable.getSelectionModel().getSelectedItem();
        if (selected == null) return;
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Cumpără bilet");
        dialog.setHeaderText("Introduceți numărul de locuri și numele turiștilor (virgulă între nume)");
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        TextField seatsField = new TextField();
        seatsField.setPromptText("Număr locuri");
        TextField passengerField = new TextField();
        passengerField.setPromptText("Nume1, Nume2, ...");
        grid.add(new Label("Număr locuri:"), 0, 0);
        grid.add(seatsField, 1, 0);
        grid.add(new Label("Nume turiști:"), 0, 1);
        grid.add(passengerField, 1, 1);
        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        dialog.setResultConverter(dialogButton -> dialogButton);
        dialog.showAndWait().ifPresent(result -> {
            if (result == ButtonType.OK) {
                String passengersText = passengerField.getText();
                String seatsText = seatsField.getText();
                if (seatsText == null || seatsText.isEmpty()) return;
                String[] tourists = (passengersText == null || passengersText.isEmpty()) ? new String[0] : passengersText.split(",");
                int seats;
                try {
                    seats = Integer.parseInt(seatsText.trim());
                    List<String> touristList = new java.util.ArrayList<>();
                    for (String t : tourists) if (!t.trim().isEmpty()) touristList.add(t.trim());
                    try {
                        boolean ok = service.purchaseTicket(selected, touristList, seats, loggedEmployee);
                        if (ok) { loadFlights(); loadTickets(); }
                    } catch (Exception e) {
                        showError(e.getMessage());
                    }
                } catch (NumberFormatException ignored) {}
            }
        });
    }

    @FXML
    private void handleModifyTicket() {
        Ticket selected = ticketsTable.getSelectionModel().getSelectedItem();
        if (selected == null) return;
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Modifică bilet");
        dialog.setHeaderText("Introduceți noii turiști (virgulă între nume)");
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        TextField passengerField = new TextField();
        passengerField.setPromptText("Nume1, Nume2, ...");
        grid.add(new Label("Nume turiști:"), 0, 0);
        grid.add(passengerField, 1, 0);
        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        dialog.setResultConverter(dialogButton -> dialogButton);
        dialog.showAndWait().ifPresent(result -> {
            if (result == ButtonType.OK) {
                String passengersText = passengerField.getText();
                if (passengersText == null || passengersText.isEmpty()) return;
                String[] tourists = passengersText.split(",");
                List<String> touristList = new java.util.ArrayList<>();
                for (String t : tourists) if (!t.trim().isEmpty()) touristList.add(t.trim());
                try {
                    boolean ok = service.updateTourists(selected, touristList);
                    if (ok) loadTickets();
                } catch (Exception e) {
                    showError(e.getMessage());
                }
            }
        });
    }

    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Eroare");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
