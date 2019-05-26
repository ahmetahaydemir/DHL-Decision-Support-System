// Required Libraries
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.scene.layout.AnchorPane;
import javafx.stage.Stage;

// Regular JFX application start method to call initialized panels
public class AppMain extends Application {
    // Start frame of the application
    @Override
    public void start(Stage primaryStage) throws Exception{
        Image fileIcon = new Image("tr-amblem.png");
        // Load up the login page fxml and controller to start application GUI
        Parent root = FXMLLoader.load(getClass().getResource("LoginPage.fxml"));
        primaryStage.setTitle(" Login Page - VEON");
        primaryStage.getIcons().add(fileIcon);
        primaryStage.setScene(new Scene(root));
        primaryStage.setResizable(false);
        primaryStage.show();
        SingletonAppManager.primaryAppStage = primaryStage;
    }
    // Main trigger for the application
    public static void main(String[] args) {
        launch(args);
    }
}

//spagetti kod aq benim gibi classlı yazsana
