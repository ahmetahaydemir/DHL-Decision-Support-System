import com.jfoenix.controls.JFXButton;
import com.jfoenix.controls.JFXComboBox;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.text.Text;
import javafx.stage.Stage;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;

import java.io.FileReader;
import java.io.IOException;
import java.io.Reader;
import java.net.URL;
import java.util.HashMap;
import java.util.ResourceBundle;
// Login page logic (controller) class
public class LoginPage implements Initializable {
    private static String[] loginPageStrings = new String[7];
    //region GUI String Set
    @FXML
    private Text stringUsername,stringPassword;
    @FXML
    private JFXButton stringGuest,stringLogin;
    //endregion
    private static HashMap<String, String> credSet;
    @FXML
    private TextField usernameField;
    @FXML
    private PasswordField passwordField;
    @FXML
    private Label errorMessageField;
    @FXML
    private JFXComboBox<Label> loginLanguageBox;
    private int loginFailTime = 0;
    private String loginErrorText1="Consider asking help from the person in charge. (";
    private String loginErrorText2="Please check your caps lock. (";
    private String loginErrorText3="Failed authentication. Please check for typos. (";
    // Implementing initialize override beforehand form staging
    @Override
    public void initialize(URL location, ResourceBundle resources) {
        System.out.println("Login Page initialized for the function event.");

        credSet = new HashMap<>();
        try {
            GiveAuthentication(credSet);
        } catch (IOException e) {
            e.printStackTrace();
        }
        Platform.runLater(()->usernameField.requestFocus());
        //
        loginLanguageBox.getItems().add(new Label("English"));
        loginLanguageBox.getItems().add(new Label("Türkçe"));
        loginLanguageBox.getItems().add(new Label("Deutsch"));
        loginLanguageBox.getItems().add(new Label("Italiano"));
        loginLanguageBox.getItems().add(new Label("中文"));
        loginLanguageBox.getSelectionModel().select(0);
    }
    // Login button press event on the backend
    @FXML
    private void handleLoginAction(ActionEvent event) throws IOException {
        System.out.println("Login is clicked");
        if (CheckCredentials()) {
            System.out.println("Login success");
            SingletonAppManager.getInstance().isAppAGuest=false;
            Parent homePageParent = FXMLLoader.load(getClass().getResource("Dashboard.fxml"));
            Scene homePageScene = new Scene(homePageParent);
            Stage appStage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            appStage.hide();
            appStage.setScene(homePageScene);
            appStage.setResizable(true);
            appStage.setTitle(" Dashboard - VEON");
            //remove meeeee delet this
            appStage.setWidth(1600);
            //
            appStage.show();
            //
            appStage.setOnCloseRequest(exitEvent -> {
                System.out.println("*** Executor being shutdown with close request ***");
                SingletonAppManager.getInstance().executorService.shutdown();
                System.exit(1);
            });
        } else {
            System.out.println("Login failed");
            loginFailTime++;
            if (loginFailTime > 3) {
                errorMessageField.setText(loginErrorText1 + loginFailTime + ")");
            } else if (loginFailTime > 2) {
                errorMessageField.setText(loginErrorText2 + loginFailTime + ")");
            } else {
                errorMessageField.setText(loginErrorText3 + loginFailTime + ")");
            }
        }
    }

    // Guest login press button for the CPU support for concurrent heuristic runs
    @FXML
    public void handleGuestLoginAction(ActionEvent event) throws IOException{
        System.out.println("Guest login success");
        SingletonAppManager.getInstance().isAppAGuest=true;
        Parent homePageParent = FXMLLoader.load(getClass().getResource("Dashboard.fxml"));
        Scene homePageScene = new Scene(homePageParent);
        Stage appStage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        appStage.hide();
        appStage.setScene(homePageScene);
        appStage.setResizable(true);
        appStage.setTitle(" Guest Dashboard - Decision Support System");
        appStage.show();
        Platform.setImplicitExit(false);
        SingletonAppManager.getInstance().CreateTrayIconAndEvents(appStage);
    }

    // Credential Check sequence on login button event
    private boolean CheckCredentials() {
        String username = usernameField.getText();
        String password = passwordField.getText();
        if (credSet.containsKey(username)) {
            return credSet.get(username).equals(password);
        } else {
            return false;
        }
    }
    private static URL loginDataURl = LoginPage.class.getResource("loginpage.csv");
    // Giving out permission - PROTOTYPE - NotSafe, will be transformed into a encrypted file format later
    private void GiveAuthentication(HashMap<String, String> credSet) throws IOException {
//        String fileName = loginDataURl.toExternalForm();
//        System.out.println("Login data path : "+fileName);
//        Reader in = new FileReader(System.getProperty("user.dir")+"loginpage.csv"); //fileName.substring(6)
//        CSVParser records = CSVFormat.EXCEL.parse(in);
//        for (CSVRecord record:records) {
//            credSet.put(record.get(0), record.get(1));
//        }
        credSet.put("ahmetahaydemir", "ahmetahaydemir");
        credSet.put("serkanturhan", "serseriyim");
        credSet.put("d", "d");
        credSet.put("cembekler", "admin");
        credSet.put("ardanamli", "serseri");
    }

    @FXML
    void ChangeLanguageFilter() throws IOException {
        switch (loginLanguageBox.getSelectionModel().getSelectedIndex()) {
            case 0: SingletonAppManager.languageIndex =0;   FilterLoginPageLanguage(0);
                System.out.println("Language change english.");
                break;
            case 1: SingletonAppManager.languageIndex =1;   FilterLoginPageLanguage(1);
                System.out.println("Language change turkish.");
                break;
            case 2: SingletonAppManager.languageIndex =2;   FilterLoginPageLanguage(2);
                System.out.println("Language change deutsch.");
                break;
            case 3: SingletonAppManager.languageIndex =3;   FilterLoginPageLanguage(3);
                System.out.println("Language change italian.");
                break;
            case 4: SingletonAppManager.languageIndex =4;   FilterLoginPageLanguage(4);
                System.out.println("Language change chinese.");
                break;
            default: SingletonAppManager.languageIndex =0; FilterLoginPageLanguage(0);
                System.out.println("Default Language Index Called. Check the source.");
        }
        UpdateLanguageLoginPage();
    }
    //
    private void FilterLoginPageLanguage(int languageIndex) throws IOException {
        // Commons CSV Setup
        String fileName= "DataCSV/LanguageLoginPage.csv";
        Reader in = new FileReader(fileName);
        CSVParser records = CSVFormat.EXCEL.parse(in);
        int rowCount=0;
        // CSV parse
        for (CSVRecord record:records) {
            loginPageStrings[rowCount]=record.get(languageIndex);
            rowCount++;
        }
        // Close methods
        in.close();
        records.close();
    }
    private void UpdateLanguageLoginPage(){
        stringUsername.setText(loginPageStrings[0]);
        stringPassword.setText(loginPageStrings[1]);
        stringGuest.setText(loginPageStrings[2]);
        stringLogin.setText(loginPageStrings[3]);
        loginErrorText1=(loginPageStrings[4]);
        loginErrorText2=(loginPageStrings[5]);
        loginErrorText3=(loginPageStrings[6]);
    }
}
