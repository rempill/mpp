package ui;

import Services.ITravelAgencyService; // Shared interface
import Proxy.TravelAgencyServicesObjectProxy; // Proxy for client-server communication
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import Domain.Employee;
import Proxy.AuthenticationException;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.Optional;
import java.util.Properties;
import java.io.InputStream;
import java.io.IOException;

public class LoginController {
    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private Label errorLabel;

    private ITravelAgencyService service;
    private static final Logger logger = LogManager.getLogger(LoginController.class);

    public void initialize() {
        String host = "localhost";
        int port = 55555;
        try (InputStream input = getClass().getResourceAsStream("/client.config")) {
            if (input != null) {
                Properties props = new Properties();
                props.load(input);
                host = props.getProperty("server.host", host);
                port = Integer.parseInt(props.getProperty("server.port", String.valueOf(port)));
            }
        } catch (IOException | NumberFormatException ignored) {
        }
        this.service = new TravelAgencyServicesObjectProxy(host, port);
    }

    public void setService(ITravelAgencyService service) {
        this.service = service;
    }

    @FXML
    private void handleLogin(ActionEvent event) {
        String username = usernameField.getText();
        String password = passwordField.getText();
        try {
            logger.info("Login attempt for user: {}", username);
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/ui/MainView.fxml"));
            Parent root = loader.load();
            ui.MainController mainController = loader.getController();
            Employee employee = service.login(username, password, mainController);
            if (employee!= null) {
                errorLabel.setText("");
                mainController.setService(service, employee);
                Stage stage = (Stage) usernameField.getScene().getWindow();
                stage.setTitle("Travel Agency - Main");
                stage.setScene(new Scene(root));
                logger.info("Login successful for user: {}", username);
            } else {
                errorLabel.setText("Invalid username or password");
                logger.warn("Login failed for user: {} (null employee)", username);
            }
        } catch (AuthenticationException ae) {
            errorLabel.setText(ae.getMessage());
            logger.warn("Login failed for user: {}: {}", username, ae.getMessage());
        } catch (Exception e) {
            errorLabel.setText("Failed to open main window");
            logger.error("Failed to open main window for user {}: {}", username, e.getMessage(), e);
        }
    }
}
