import com.jfoenix.controls.JFXListView;
import com.jfoenix.controls.JFXSlider;
import com.jfoenix.controls.JFXTextArea;
import com.jfoenix.controls.JFXTextField;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.concurrent.*;
import javafx.geometry.Pos;
import javafx.geometry.Rectangle2D;
import javafx.scene.Group;
import javafx.scene.Scene;
import javafx.scene.chart.AreaChart;
import javafx.scene.chart.XYChart;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.scene.paint.Color;
import javafx.stage.Modality;
import javafx.stage.Screen;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.util.Duration;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVPrinter;
import org.apache.commons.csv.CSVRecord;
import org.controlsfx.control.Notifications;
import org.controlsfx.control.spreadsheet.*;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.event.ActionListener;
import java.awt.image.BufferedImage;
import java.io.*;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.logging.Level;
import java.util.logging.Logger;

// Singleton manager class for managing risky methods
class SingletonAppManager implements Serializable {
    //region Thread Safety Serializable Singleton Structure
    // Singleton Structure volatile in main memory
    private static volatile SingletonAppManager ourInstance;
    // Private constructor to avoid client applications to use constructor
    private SingletonAppManager() {
        // Prevent from the reflection of API
        if (ourInstance!=null) {
            throw new RuntimeException("Use getInstance() method to get the single instance.");
        }
    }
    // Get Instance method with synchronized thread safety double check lock
    static SingletonAppManager getInstance() {
        if (ourInstance==null) {
            synchronized (SingletonAppManager.class){
                if (ourInstance==null) {
                    ourInstance = new SingletonAppManager();
                    System.out.println("No singleton manager existed so one just created.");
                }
            }
        }
        return ourInstance;
    }
    // Make singleton serialize and deserialize operation to store and retrieve in file in system
    protected SingletonAppManager readResolve(){
        return getInstance();
    }
    //endregion
    // Thread controller and manager - determine thread count
    ExecutorService executorService= Executors.newSingleThreadExecutor();
    ArrayList<ExecutorService> appThreadList = new ArrayList<>();
    // Utility Functions and UtilCall class that application uses
    UtilityFunctions appUtilCall;
    // Report
    SpreadsheetView reportSpreadsheetView;
    // JavaFX application stage
    static Stage primaryAppStage;
    // Chart Variables
    Timeline areaChartTickUpdateAnimation;
    AreaChart<Number,Number> areaChartAnalyze;
    int chartDataIndex;
    XYChart.Series<Number, Number> chartSeries;
    ObservableList<XYChart.Data<Number, Number>> chartSeriesData;
    XYChart.Series<Number, Number> chartSeriesBench;
    ObservableList<XYChart.Data<Number, Number>> chartSeriesBenchData;
    // TESTING .........
    Task<Void> simulateChartTask = new Task<Void>() {
        @Override
        protected Void call() {
            int iterations=0;
            System.out.println("On thread: "+Thread.currentThread().getName());
            for (iterations = 0; iterations < 100; iterations++) {
                if (isCancelled()) {
                    System.out.println("Task is cancelled / " + getState());
                    break;
                } else {
                    chartSeriesData.add(new XYChart.Data<>(iterations,5+Math.random()*3));
                    chartSeriesBenchData.add(new XYChart.Data<>(iterations,2+Math.random()*3));
                    //
                    updateProgress(iterations,100);
                    System.out.println("Iteration: "+iterations);
                    //Block the thread for a short time, but be sure to check the InterruptedException for cancellation
                    try {
                        Thread.sleep(1000);
                    } catch (InterruptedException interrupted) {
                        if (isCancelled()) {
                            updateMessage("Cancelled in sleep");
                            break;
                        }
                    }
                }
            }
            return null;
        }
    };
    MainModel denemeModel;
    Networker networker;
    NetworkerClient networkerClient;
    // Language Related
    static int languageIndex=0;
    //endregion
    //region Media Related
    private static URL improvementNotificationURL = SingletonAppManager.class.getResource("improvement.mp3");
    private static URL buttonSoundURL = SingletonAppManager.class.getResource("click.mp3");
    private static URL finishURL = SingletonAppManager.class.getResource("finishNew.mp3");
    private static URL toggleURL = SingletonAppManager.class.getResource("ToggleClick.mp3");
    private static URL truckURL = SingletonAppManager.class.getResource("TruckClick.mp3");
    private static URL loginURL = SingletonAppManager.class.getResource("loginClick.mp3");
    private static URL sectionURL = SingletonAppManager.class.getResource("SectionClick.mp3");
    private static Media improvementNotificationSound = new Media(improvementNotificationURL.toExternalForm());
    private static Media buttonClickSound = new Media(buttonSoundURL.toExternalForm());
    private static Media finishSound = new Media(finishURL.toExternalForm());
    private static Media toggleSound = new Media(toggleURL.toExternalForm());
    private static Media truckSound = new Media(truckURL.toExternalForm());
    private static Media loginSound = new Media(loginURL.toExternalForm());
    private static Media sectionSound = new Media(loginURL.toExternalForm());
    static MediaPlayer notificationMediaPlayer = new MediaPlayer(finishSound);
    static MediaPlayer improvementNotificationMediaPlayer = new MediaPlayer(improvementNotificationSound);
    static MediaPlayer homeMediaPlayer = new MediaPlayer(buttonClickSound);
    static MediaPlayer dataMediaPlayer = new MediaPlayer(buttonClickSound);
    static MediaPlayer solveMediaPlayer = new MediaPlayer(buttonClickSound);
    static MediaPlayer analyzeMediaPlayer = new MediaPlayer(buttonClickSound);
    static MediaPlayer reportMediaPlayer = new MediaPlayer(buttonClickSound);
    static MediaPlayer settingsMediaPlayer = new MediaPlayer(buttonClickSound);
    static MediaPlayer toggleMediaPlayer = new MediaPlayer(toggleSound);
    static MediaPlayer truckMediaPlayer = new MediaPlayer(truckSound);
    static MediaPlayer loginMediaPlayer = new MediaPlayer(loginSound);
    static MediaPlayer sectionMediaPlayer = new MediaPlayer(sectionSound);
    static void PlayNotificationSound(){
        notificationMediaPlayer.play();
    }
    static void PlayImprovementNotificationSound(){
        improvementNotificationMediaPlayer.play();
    }
    static void PlayButtonClickSound(int index){
        switch (index){
            case 0: homeMediaPlayer.play(); break;
            case 1: dataMediaPlayer.play(); break;
            case 2: solveMediaPlayer.play(); break;
            case 3: analyzeMediaPlayer.play(); break;
            case 4: reportMediaPlayer.play(); break;
            case 5: settingsMediaPlayer.play(); break;
            case 6: toggleMediaPlayer.play(); break;
            case 7: truckMediaPlayer.play(); break;
            case 8: loginMediaPlayer.play(); break;
            case 9: sectionMediaPlayer.play(); break;
            default:
                System.out.println("Sound came default."); break;
        }
    }
    //endregion
    //region SYSTEM TRAY ICON
    private TrayIcon trayIcon;
    boolean isAppAGuest=false;
    private Notifications notification;
    //
    void CreateTrayIconAndEvents(final Stage stage) {
        if (SystemTray.isSupported()) {
            // get the SystemTray instance
            SystemTray tray = SystemTray.getSystemTray();
            // load an image
            BufferedImage image = null;
            Image notifImage=null;
            try {
                image = ImageIO.read(getClass().getResource("tr-amblem.png"));
            } catch (IOException e) {
                e.printStackTrace();
            }

            stage.setOnCloseRequest(t -> CustomHideSystemTrayWindow(stage));
            // create a action listener to listen for default action executed on the tray icon
            final ActionListener closeListener = e -> System.exit(0);
            ActionListener showListener = e -> Platform.runLater(stage::show);

            // create a popup menu
            PopupMenu popup = new PopupMenu();
            MenuItem showItem = new MenuItem("Show");
            showItem.addActionListener(showListener);
            popup.add(showItem);
            MenuItem closeItem = new MenuItem("Close Application");
            closeItem.addActionListener(closeListener);
            popup.add(closeItem);
            /// ... add other items if necessary

            // construct a TrayIcon
            assert image != null;
            int trayIconWidth = new TrayIcon(image).getSize().width;
            trayIcon = new TrayIcon(image.getScaledInstance(trayIconWidth, -1, Image.SCALE_SMOOTH),
                    "DSS App",popup);
            // set the TrayIcon properties
            trayIcon.addActionListener(showListener);
            // ...
            // add the tray image
            try {
                tray.add(trayIcon);
            } catch (AWTException e) {
                e.printStackTrace();
            }
            // ...
            notification = Notifications.create()
                    .darkStyle()
                    .title("                           Decision-Support-Application Status")
                    .text("        Application is minimized to a system tray.\n If you want to close it completely, do it from its tray icon.")
                    .graphic(null)
                    .hideAfter(Duration.seconds(6))
                    .onAction(event -> {
                        System.out.println("On click event for the notification.");
                        stage.show();
                    })
                    .position(Pos.BOTTOM_RIGHT);
        }
    }
    // Custom CustomHideSystemTrayWindow method for the window with system tray available
    private void CustomHideSystemTrayWindow(final Stage stage) {
        // Start this process in new thread - Short process
        Platform.runLater(() -> {
            // If the system tray is supported on the current platform
            if (SystemTray.isSupported()) {
                // Notify the user that the window is minimized instead of closed.
                DisplayWindowIsMinimizedToTrayMessage(trayIcon);
                // Dummy Stage
                DummyStageForNotification();
                // Hide the window in system tray
                stage.hide();
            } else {
                // Exit the application - Actually closing
                System.exit(0);
            }
        });
    }
    // Warning the user with a notification
    private void DisplayWindowIsMinimizedToTrayMessage(TrayIcon trayIcon) {
        // Display the message to the user
        trayIcon.displayMessage("Decision-Support-Application Status",
                "Application is minimized to a system tray. If you want to close it completely, do it from its tray icon.",
                TrayIcon.MessageType.INFO);
        PlayNotificationSound();
    }
    private boolean dummyStageCreated=false;
    private void DummyStageForNotification() {
        if (!dummyStageCreated) {
            Stage dummyPopup = new Stage();
            dummyPopup.initModality(Modality.NONE);
            // set as utility so no iconification occurs
            dummyPopup.initStyle(StageStyle.UTILITY);
            // set opacity so the window cannot be seen
            dummyPopup.setOpacity(0d);
            // not necessary, but this will move the dummy stage off the screen
            final Screen screen = Screen.getPrimary();
            final Rectangle2D bounds = screen.getVisualBounds();
            dummyPopup.setX(bounds.getMaxX());
            dummyPopup.setY(bounds.getMaxY());
            // create/add a transparent scene
            final Group root = new Group();
            dummyPopup.setScene(new Scene(root, 1d, 1d, Color.color(0,0,0,0)));
            // show the dummy stage
            dummyPopup.show();
            dummyStageCreated=true;
            System.out.println("Dummy stage created for the notifications.");
        }
        notification.showInformation();
    }
    //endregion
    //region Read/Write CSV
    static int dataCSVIndex=-1;
    void SaveCSV(ObservableList<ObservableList<SpreadsheetCell>> rows, String fileName) throws IOException {
        try (
                BufferedWriter writer = Files.newBufferedWriter(Paths.get(fileName));
                CSVPrinter csvPrinter = new CSVPrinter(writer, CSVFormat.EXCEL)
        ){
            for (ObservableList<SpreadsheetCell> row : rows) {
                for (int i = 0; i < rows.get(0).size(); i++) {
                    csvPrinter.print(row.get(i).getText());
                }
                csvPrinter.printRecord();
            }
            csvPrinter.flush();
        }
    }
    void ClearCSV(String fileName) throws IOException {
        FileWriter fileWriter = new FileWriter(fileName,false);
        fileWriter.write("");
        fileWriter.close();
    }
    void LoadHeuristicPreset(int presetIndex, JFXSlider crossover,JFXSlider mutation,JFXSlider population,JFXSlider iterationLimit,JFXSlider runtimeLimit) throws IOException {
        // Commons CSV Setup
        String fileName="DataCSV/HeuristicConfigPresets.csv";
        Reader in = new FileReader(fileName);
        CSVParser records = CSVFormat.EXCEL.parse(in);
        int rowCount=0;
        boolean headerPass=true;
        // CSV parse
        for (CSVRecord record:records) {
            if (headerPass) {
                headerPass = false;
            } else if (rowCount == presetIndex) {
                crossover.setValue(Double.parseDouble(record.get(0)));
                mutation.setValue(Double.parseDouble(record.get(1)));
                population.setValue(Double.parseDouble(record.get(2)));
                iterationLimit.setValue(Double.parseDouble(record.get(3)));
                runtimeLimit.setValue(Double.parseDouble(record.get(4)));
                System.out.println(runtimeLimit.getValue());
                break;
            } else {
                rowCount++;
            }
        }
        // Close methods
        in.close();
        records.close();
    }
    //endregion
    //region Spreadsheet View
    public static void spreadsheetAddRow(SpreadsheetView table) {
        if(!table.isEditable()) return;

        Grid oldGrid = table.getGrid();
        int newRowPos = oldGrid.getRowCount();
        ObservableList<ObservableList<SpreadsheetCell>> rows = oldGrid.getRows();

        final ObservableList<SpreadsheetCell> list = FXCollections.observableArrayList();
        SpreadsheetCell newInstance;
        // Loop to create the new row, generating cells with the same cell types as in the first row:
        // Iterates over row 0's cells to create each cell on the new row with the same type,
        // and in the same position.
        for (int column = 0; column < oldGrid.getColumnCount(); ++column) {
            SpreadsheetCellType cellType = rows.get(0).get(column).getCellType();
            Class<? extends SpreadsheetCellType> cls = cellType.getClass();

            // Attempts to get a custom SpreadsheetCellType creation method, if the current cell has one.
            Method method = null;
            for (Method m : cls.getMethods()) {
                if (m.toString().contains("createCell")) {
                    method = m;
                    break;
                }
            }

            if (method != null) {
                try {
                    // Creates the new cell with it's type custom method.
                    newInstance = (SpreadsheetCell) method.invoke(cellType, newRowPos, column, 1, 1, null);
                } catch (IllegalAccessException | IllegalArgumentException | InvocationTargetException ex) {
                    Logger.getLogger(SpreadsheetView.class.getName()).log(Level.SEVERE, null, ex);
                    // Assumes it's a string cell if the custom method resulted in a failure
                    newInstance = SpreadsheetCellType.STRING.createCell(newRowPos, column, 1, 1, null);
                }
            } else {
                // Assumes it's a string cell if there is no createCell method on the cell's SpreadsheetCellType
                newInstance = SpreadsheetCellType.STRING.createCell(newRowPos, column, 1, 1, null);
            }
            // Adds the new cell to the new row.
            list.add(newInstance);

        }
        // Adds the new row to the rows set
        rows.add(list);
        // Updates the Grid rows
        oldGrid.setRows(rows);
        // Updates the Spread SheetView grid
        table.setGrid(oldGrid);
    }
    public static void spreadsheetRemoveRow(SpreadsheetView table, int selectedRow, int selectedCol) {
        if (table == null || selectedRow < 0 || !table.isEditable()) {
            return;
        }

        Grid oldGrid = table.getGrid();
        ObservableList<ObservableList<SpreadsheetCell>> rowsOld = oldGrid.getRows();
        ObservableList<ObservableList<SpreadsheetCell>> rows = FXCollections.observableArrayList();
        int newRows = 0;

        if (selectedRow >= rowsOld.size() || selectedRow < 0) {
            return;
            // Can not remove the only row a table has. Cleans it.
        } else if (oldGrid.getRowCount() == 1) {
            for (int column = 0; column < oldGrid.getColumnCount(); ++column) {
                oldGrid.setCellValue(0, column, null);
            }
            return;
        }

        SpreadsheetCell newElem;
        // Loops throw each row not to be removed, adding them to a array that contains the old row set,
        // but without the removed row.
        for (int i = 0; i < rowsOld.size(); i++) {
            if (i == selectedRow) {
                continue;
            }

            // Copies a row, cell by cell, it's type and value
            final ObservableList<SpreadsheetCell> list = FXCollections.observableArrayList();
            for (int column = 0; column < oldGrid.getColumnCount(); ++column) {

                SpreadsheetCellType cellType = rowsOld.get(i).get(column).getCellType();
                Class<? extends SpreadsheetCellType> cls = cellType.getClass();
                int rowSpan = rowsOld.get(i).get(column).getRowSpan();
                int columnSpan = rowsOld.get(i).get(column).getColumnSpan();

                // Attempts to get a custom SpreadsheetCellType creation method, if the current cell has one.
                Method method = null;
                for (Method m : cls.getMethods()) {
                    if (m.toString().contains("createCell")) {
                        method = m;
                        break;
                    }
                }

                //get the current cell value
                Object item = rowsOld.get(i).get(column).getItem();
                if (method != null) {
                    try {
                        // Creates the new cell with it's type custom method.
                        newElem = (SpreadsheetCell) method.invoke(cellType, newRows, column, rowSpan, columnSpan, null);
                    } catch (IllegalAccessException | IllegalArgumentException | InvocationTargetException ex) {
                        Logger.getLogger(SpreadsheetView.class.getName()).log(Level.SEVERE, null, ex);
                        // Assumes it's a string cell if the custom method resulted in a failure
                        newElem = SpreadsheetCellType.STRING.createCell(newRows, column, rowSpan, columnSpan, null);
                    }
                } else {
                    // Assumes it's a string cell if there is no createCell method on the cell's SpreadsheetCellType
                    newElem = SpreadsheetCellType.STRING.createCell(newRows, column, rowSpan, columnSpan, null);
                }

                if (newElem != null) {
                    //Update the new cell with the original value
                    newElem.setItem(item);
                    list.add(newElem);
                }
            }

            // Adds a valid row to the set of remaining rows.
            rows.add(list);
            newRows++;
        }

        // Updates the grid.
        oldGrid.setRows(rows);
        oldGrid.getColumnHeaders().addAll(oldGrid.getColumnHeaders());
        table.setGrid(oldGrid);

        // Fixes the selection
        if (selectedCol >= 0 && selectedCol < table.getColumns().size()) {
            table.getSelectionModel().clearSelection();
            table.getSelectionModel().select(selectedRow > 0 ? selectedRow - 1 : selectedRow, table.getColumns().get(selectedCol));
        }
    }
    //endregion
    //region CreateExcel
    private void CreateExcel(){

    }
    //endregion
    public static void ClearListBox(JFXListView listView){
        listView.getItems().clear();
    }

    public void initializeNetwork() {
        if(!isAppAGuest){
            networker = new Networker(System.getProperty("user.dir") + "\\DataCSV");
            networker.startServerThread();
        }
        else {
            networkerClient = new NetworkerClient(System.getProperty("user.dir") + "\\DataCSV");
            networkerClient.startWorking();
        }
    }
}
