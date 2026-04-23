import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class Main extends Application {
    @Override
    public void start(Stage primaryStage) throws Exception {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/ui/LoginView.fxml"));
        Parent root = loader.load();
        primaryStage.setTitle("Travel Agency Login");
        primaryStage.setScene(new Scene(root));
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}

// observatii: cv la observer cu security risk ca cica oricine poate baga observable chiar daca nu ii e destinat sau cv
// obs: trimitere update notif prin thread ( updateObservers sau cum era )
