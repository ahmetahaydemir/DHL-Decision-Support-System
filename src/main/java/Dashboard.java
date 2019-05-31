// Required Libraries
import com.jfoenix.controls.*;
import com.lynden.gmapsfx.GoogleMapView;
import com.lynden.gmapsfx.MapComponentInitializedListener;
import com.lynden.gmapsfx.javascript.object.*;
import com.lynden.gmapsfx.service.directions.*;
import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.Cursor;
import javafx.scene.chart.*;
import javafx.scene.control.*;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Text;
import javafx.scene.text.TextAlignment;
import javafx.stage.DirectoryChooser;
import javafx.stage.FileChooser;
import javafx.util.Duration;
import org.apache.commons.compress.compressors.zstandard.ZstdCompressorOutputStream;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.controlsfx.control.SegmentedButton;
import org.controlsfx.control.spreadsheet.*;

import javax.swing.text.DateFormatter;
import java.io.*;
import java.lang.reflect.Array;
import java.net.*;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class Dashboard implements Initializable, MapComponentInitializedListener, DirectionsServiceCallback {
    private UtilityFunctions utilCall;
    // --------------FXML FX:ID Caching------------
    //region Main Segment Containers
    @FXML
    Pane currentPane;
    @FXML
    GridPane settingsPane;
    @FXML
    GridPane solvePane;
    @FXML
    HBox currentHBOX;
    @FXML
    VBox currentVBOX;
    @FXML
    GridPane VBOXGridPane;
    //endregion
    //region HBOX Buttons FXML Declarations
    @FXML
    private JFXButton homePageButton;
    @FXML
    private JFXButton dataButton;
    @FXML
    private JFXButton solveButton;
    @FXML
    private JFXButton analyzeButton;
    @FXML
    private JFXButton reportButton;
    @FXML
    private JFXButton settingsButton;
    //endregion
    //region Home Page FXML Declarations
    @FXML
    private JFXListView<Label> homePageTruckList,homePageOrderList;
    @FXML
    private Text homePageTruckText,homePageOrderText;
    @FXML
    private GoogleMapView homeWorldMap;
    @FXML
    JFXComboBox<Label> homeDateComboBox;
    //endregion
    //region Data Page FXML Declarations
    @FXML
    private JFXButton readSuppliersButton,readCustomersButton,readOrdersButton, readLeadTimesButton,
            readCostsButton,readCrossDocksButton,readModelConfigButton,dataLeadtimeAnalysisButton;
    @FXML
    private JFXCheckBox overwriteCheckBox;
    @FXML
    private SpreadsheetView dataSpreadsheet;
    //endregion1v
    //region Solve Page FXML Declarations
    @FXML
    private TextField solveRunName;
    @FXML
    private TextArea solveRunDescription;
    @FXML
    JFXListView<Label> solvePresetList;
    @FXML
    ToggleButton solveToggleTruncated,solveToggleTournament,solveToggleSurvivor,solveToggleOffspring, solveToggle2Stops,solveToggle3Stops,solveToggle4Stops;
    @FXML
    JFXToggleButton solveToggleElitism, solveToggle3PL, solveToggleStoppage;
    @FXML
    JFXDatePicker solveDatePicker;
    @FXML
    private Text solvePresetText,solveGeneticAlgoSelectionText,solveCrossoverText,solveMutationText,solvePopulationText,solveIterationText,solveRuntimeText;
    @FXML
    private JFXButton solveHyperParameterButton,solveRunButton,solveStopButton;
    @FXML
    private JFXSlider solvePresetSliderCrossover,solvePresetSliderMutation,solvePresetSliderPopulation, solvePresetSliderIterationLimit,solvePresetSliderRuntimeLimit,
            solvePresetSliderCrossoverMR,solvePresetSliderMutationMR,solvePresetSliderPopulationMR, solvePresetSliderIterationLimitMR,solvePresetSliderRuntimeLimitMR,
            solvePresetSliderCrossoverSC,solvePresetSliderMutationSC,solvePresetSliderPopulationSC, solvePresetSliderIterationLimitSC,solvePresetSliderRuntimeLimitSC;
    //endregion // Dont forget to add the requirements to theGUI
    //region Analyze Page FXML Declarations
    @FXML
    AreaChart<Number,Number> areaChartAnalyze;
    @FXML
    NumberAxis xAxisAreaChart,yAxisAreaChart;
    //endregion
    //region Report Page FXML Declarations
    @FXML
    private SpreadsheetView reportResultSpreadsheet;
    @FXML
    private JFXButton reportClearButton,reportExportButton;
    //endregion
    //region Settings FXML Declarations
    @FXML
    private Text settingsDateTimeText,settingsCurrentDateText,settingsCurrentTimeText,settingsOptionsText,
        settingsVisualsText,settingsColorThemeText, settingsGMapsIDText,settingsConfigText;
    @FXML
    private JFXButton settingsReturnColorButton,settingsFindPathButton,settingsSavePreferencesButton;
    @FXML
    private JFXComboBox<Label> dashboardLanguageBox;
    @FXML
    private JFXColorPicker colorPickerButton;
    @FXML
    private JFXDatePicker settingsDatePicker;
    @FXML
    private JFXTimePicker settingsTimePicker;
    @FXML
    private JFXTextField settingsGMapsTextField;
    @FXML
    private JFXToggleButton toggleChartNodes,toggleAxisAnimations;
    @FXML
    private JFXListView<Label> settingsConnectedUsers;
    //endregion
    // -------Utility Variables-------
    //region Language Related
    private static String[] dashBoardPageStrings = new String[60];
    @FXML
    void ChangeLanguageFilter() throws IOException {
        switch (dashboardLanguageBox.getSelectionModel().getSelectedIndex()) {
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
        UpdateLanguageDashboard();
    }
    private void FilterLoginPageLanguage(int languageIndex) throws IOException {
        // Commons CSV Setup
        String fileName= "DataCSV/LanguageDashboardPage.csv";
        Reader in = new FileReader(fileName);
        CSVParser records = CSVFormat.EXCEL.parse(in);
        int rowCount=0;
        // CSV parse
        for (CSVRecord record:records) {
            dashBoardPageStrings[rowCount]=record.get(languageIndex);
            rowCount++;
        }
        // Close methods
        in.close();
        records.close();
    }
    private void UpdateLanguageDashboard(){
        int i = 0;
        homePageButton.setText(dashBoardPageStrings[i++]);
        dataButton.setText(dashBoardPageStrings[i++]);
        solveButton.setText(dashBoardPageStrings[i++]);
        analyzeButton.setText(dashBoardPageStrings[i++]);
        reportButton.setText(dashBoardPageStrings[i++]);
        settingsButton.setText(dashBoardPageStrings[i++]);
        //
        homeDateComboBox.setPromptText(dashBoardPageStrings[i++]);
//        homeDateComboBox.getItems().get(0).setText(dashBoardPageStrings[i++]);
//        homeDateComboBox.getItems().get(1).setText(dashBoardPageStrings[i++]);
//        homeDateComboBox.getItems().get(2).setText(dashBoardPageStrings[i++]);
//        homeDateComboBox.getItems().get(3).setText(dashBoardPageStrings[i++]);
//        homeDateComboBox.getItems().get(4).setText(dashBoardPageStrings[i++]);
//        homeDateComboBox.getItems().get(5).setText(dashBoardPageStrings[i++]);
//        homeDateComboBox.getItems().get(6).setText(dashBoardPageStrings[i++]);
        i += 7;
        homePageTruckText.setText(dashBoardPageStrings[i++]);
        homePageOrderText.setText(dashBoardPageStrings[i++]);
        //
        readSuppliersButton.setText(dashBoardPageStrings[i++]);
        readCustomersButton.setText(dashBoardPageStrings[i++]);
        readOrdersButton.setText(dashBoardPageStrings[i++]);
        readLeadTimesButton.setText(dashBoardPageStrings[i++]);
        readCostsButton.setText(dashBoardPageStrings[i++]);
        readCrossDocksButton.setText(dashBoardPageStrings[i++]);
        readModelConfigButton.setText(dashBoardPageStrings[i++]);
        dataLeadtimeAnalysisButton.setText(dashBoardPageStrings[i++]);
        overwriteCheckBox.setText(dashBoardPageStrings[i++]);
        //
        solvePresetText.setText(dashBoardPageStrings[i++]);
        solvePresetList.getItems().get(0).setText(dashBoardPageStrings[i++]);
        solvePresetList.getItems().get(1).setText(dashBoardPageStrings[i++]);
        solvePresetList.getItems().get(2).setText(dashBoardPageStrings[i++]);
        solvePresetList.getItems().get(3).setText(dashBoardPageStrings[i++]);
        solvePresetList.getItems().get(4).setText(dashBoardPageStrings[i++]);
        solveHyperParameterButton.setText(dashBoardPageStrings[i++]);
        solveRunButton.setText(dashBoardPageStrings[i++]);
        solveStopButton.setText(dashBoardPageStrings[i++]);
        solveRunName.setPromptText(dashBoardPageStrings[i++]);
        solveRunDescription.setPromptText(dashBoardPageStrings[i++]);
        solveGeneticAlgoSelectionText.setText(dashBoardPageStrings[i++]);
        solveToggleTruncated.setText(dashBoardPageStrings[i++]);
        solveToggleElitism.setText(dashBoardPageStrings[i++]);
        solveToggleTournament.setText(dashBoardPageStrings[i++]);
        solveCrossoverText.setText(dashBoardPageStrings[i++]);
        solvePopulationText.setText(dashBoardPageStrings[i++]);
        solvePopulationText.setText(dashBoardPageStrings[i++]);
        solveIterationText.setText(dashBoardPageStrings[i++]);
        solveRuntimeText.setText(dashBoardPageStrings[i++]);
        //
        reportClearButton.setText(dashBoardPageStrings[i++]);
        reportExportButton.setText(dashBoardPageStrings[i++]);
        //
        settingsDateTimeText.setText(dashBoardPageStrings[i++]);
        settingsCurrentDateText.setText(dashBoardPageStrings[i++]);
        settingsCurrentTimeText.setText(dashBoardPageStrings[i++]);
        settingsOptionsText.setText(dashBoardPageStrings[i++]);
        toggleChartNodes.setText(dashBoardPageStrings[i++]);
        toggleAxisAnimations.setText(dashBoardPageStrings[i++]);
        settingsVisualsText.setText(dashBoardPageStrings[i++]);
        settingsColorThemeText.setText(dashBoardPageStrings[i++]);
        settingsReturnColorButton.setText(dashBoardPageStrings[i++]);
        settingsConfigText.setText(dashBoardPageStrings[i++]);
        settingsGMapsIDText.setText(dashBoardPageStrings[i++]);
        settingsSavePreferencesButton.setText(dashBoardPageStrings[i++]);
    }
    //endregion
    //region Solve elements
    private DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    //endregion
    //region For Home Page
    protected DirectionsService directionsService;
    protected DirectionsPane directionsPane;
    protected DirectionsRenderer directionsRenderer;
    protected DirectionsRequest directionsRequest;
    private GoogleMap googleMap;
    private Map<String,LatLong> latLongHashMap = new HashMap<String, LatLong>();
    //
    @Override
    public void mapInitialized() {
        MapOptions mapOptions = new MapOptions();
        mapOptions.center(new LatLong(47.48, 12.55))
                .zoomControl(true)
                .zoom(5)
                .streetViewControl(false)
                .rotateControl(false)
                .scaleControl(false)
                .panControl(false)
                .overviewMapControl(false)
                .mapType(MapTypeIdEnum.ROADMAP);
        googleMap = homeWorldMap.createMap(mapOptions);
        // Adding Markers and LatLong
        latLongHashMap = utilCall.SetupLatLongLocationsMap(latLongHashMap);
        Iterator<Map.Entry<String, LatLong>> it = latLongHashMap.entrySet().iterator();
        // Iterate over it
        while (it.hasNext()) {
            Map.Entry<String, LatLong> pair = it.next();
//            System.out.println(pair.getKey() + " = " + pair.getValue());
            //
            MarkerOptions markerOptions = new MarkerOptions();
            markerOptions.title(pair.getKey());
            markerOptions.position(pair.getValue());
            //
            Marker mapMarker = new Marker(markerOptions);

            googleMap.addMarker(mapMarker);
        }
        //
        directionsService = new DirectionsService();
        directionsPane = homeWorldMap.getDirec();
        directionsRenderer = new DirectionsRenderer(true,googleMap,directionsPane);
        //
//        DirectionsWaypoint[] directionsWaypoints = new DirectionsWaypoint[1];
//        directionsWaypoints[0] = new DirectionsWaypoint("45.47,9.5");
//        DirectionsRequest directionsRequest = new DirectionsRequest(
//                "40.38095,18.11858 ",
//                "39.9565776, 32.7433907",
//                TravelModes.DRIVING, directionsWaypoints);
//        directionsService.getRoute(directionsRequest,this,directionsRenderer);
    }
    //
    @Override
    public void directionsReceived(DirectionsResult directionsResult, DirectionStatus directionStatus) {
        System.out.println("Directions received");
        if(directionStatus.equals(DirectionStatus.OK)){
            homeWorldMap.getMap().showDirectionsPane();
            System.out.println("OK");
            System.out.println("SIZE ROUTES: " + directionsResult.getRoutes().size() + "\n" + "ORIGIN: " + directionsResult.getRoutes().get(0).getLegs().get(0).getStartLocation());
            System.out.println("LEGS SIZE: " + directionsResult.getRoutes().get(0).getLegs().size());
            System.out.println("WAYPOINTS " + directionsResult.getGeocodedWaypoints().size());
            try{
                System.out.println("Distancia total = " + directionsResult.getRoutes().get(0).getLegs().get(0).getDistance().getText());
            } catch(Exception ex){
                System.out.println("ERRO: " + ex.getMessage());
            }
            System.out.println("LEG(0)");
            System.out.println(directionsResult.getRoutes().get(0).getLegs().get(0).getSteps().size());
        }
    }
    //endregion
    //region For CSV directories
    String dataCSV = System.getProperty("user.dir") + System.getProperty("file.separator") + "DataCSV/";
    String costs, crossdocks, customers, leadtimes, modelconfiguration, ordersF, rates, suppliers, heuConfig, reportDir = dataCSV + "Report.csv";
    public void initFileDirs(String confDir) {
        //util to read stuff
        util u = new util();
        String mainModelDir = u.readContents(confDir);
        String lines = u.readContents(mainModelDir);
        String[] line = lines.split("\n");
        String delimiter = line[1];
        ordersF = dataCSV + line[2];
        customers = dataCSV + line[3];
        suppliers = dataCSV + line[4];
        crossdocks = dataCSV + line[5];
        costs = dataCSV + line[6];
        modelconfiguration = dataCSV + line[8];
        heuConfig = dataCSV + line[9];
        //to read other stuff, you need to read crossdock
        String xdcContent = u.readContents(crossdocks);
        //interface is not designed for multiple crossdocks, nor is the dhl's system, so we're safe
        String[] xdcLine = xdcContent.split("\n")[1].split(delimiter);
        rates = dataCSV + xdcLine[3];
        leadtimes = dataCSV + xdcLine[4];
    }
    //endregion
    //region For Data Tree Table
    public enum SupplierHeaders{
        SupplierName,SupplierCode,ZipCode,Longitude,Latitude
    }
    public enum CustomerHeaders{
        CustomerName,Longitude,Latitude
    }
    public enum OrderHeaders{
        OrderCode,SupplierCode,CustomerName,ZipCode,DeliveryDate,Width,Length,Height,Stackability,Pallets,Weights,LDMRef
    }
    public enum LeadTimesHeaders{
        LeadtimeToTr
    }
    public enum CrossDocksHeaders{
        XDCName,Longitude,Latitude,RateDir,LeadTimesDir,XDCMrWeightCap,XDCMrVolumeCap,XDCMrLdmCap,XDCMrChwCap,TrWeightCap,TrVolumeCap,TrLdmCap,TrChwCap
    }
    public enum CostsHeaders{
        LTLRate,LTLExpRate,LTLMin,FTLMin,FTLExp,FTLCost,MrTrKmLimit,MrTrKmRate,MrTrRateApplyPoint,XDC1KmLimit,XDC1KmRate,XDC1RateApplyPoint
    }
    public enum ModelConfigHeaders{
        TrTruckWeightCap,TrTruckVolumeCap,TrTruckLdmCap, TrTruckCountCap, VolumeToChw, LDMToChw
    }
    public enum ReportHeaders{
        Supplier_Code,Chargeable_Weight,Shipment_Type,Cumulative_Distance_If_Milkrun_KM,Collection_Cost,FTL_Cost,Pickup_Date
    }
    //endregion
    //region For Analyze Chart
    private Timeline analyzeChartTickUpdate;
    private int chartDataIndex=0;
    private XYChart.Series<Number, Number> chartSeries = new XYChart.Series<>();
    private ObservableList<XYChart.Data<Number, Number>> chartSeriesDataSet = FXCollections.observableArrayList();
    private XYChart.Data<Number,Number> currentChartData;
    private XYChart.Series<Number, Number> chartSeriesBench = new XYChart.Series<>();
    private ObservableList<XYChart.Data<Number, Number>> chartSeriesBenchDataSet = FXCollections.observableArrayList();
    private XYChart.Data<Number,Number> currentChartBenchData;
    private boolean firstChartNodePass=true;
    //endregion
    //region For Settings Elements
    private String CreateConnectedUser(String userName,String contact,String ipAdress,int availableProcessors,long freeMemory){
        StringBuilder stringBuilder = new StringBuilder();
        int nameSpace = 25, currentSpace;
        stringBuilder.append(userName);
        currentSpace = nameSpace - userName.length();
        for (int j = 0; j < currentSpace; j++){
            stringBuilder.append(" ");
        }
        stringBuilder.append("/");
        for (int j = 0; j < currentSpace; j++){
            stringBuilder.append(" ");
        }
        stringBuilder.append(contact);
        currentSpace = nameSpace - contact.length();
        for (int j = 0; j < currentSpace; j++){
            stringBuilder.append(" ");
        }
        stringBuilder.append("/");
        for (int j = 0; j < currentSpace; j++){
            stringBuilder.append(" ");
        }
        stringBuilder.append(ipAdress);
        currentSpace = nameSpace - ipAdress.length();
        for (int j = 0; j < currentSpace; j++){
            stringBuilder.append(" ");
        }
        stringBuilder.append("/");
        for (int j = 0; j < currentSpace; j++){
            stringBuilder.append(" ");
        }
        stringBuilder.append(availableProcessors);
        currentSpace = nameSpace - String.valueOf(availableProcessors).length();
        for (int j = 0; j < currentSpace; j++){
            stringBuilder.append(" ");
        }
        stringBuilder.append("/");
        for (int j = 0; j < currentSpace; j++){
            stringBuilder.append(" ");
        }
        stringBuilder.append(freeMemory);
        return stringBuilder.toString();
    }
    //endregion
    // INIT - First frame of the window
    String confDir = "conf.dat";

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        initFileDirs(confDir);
        System.out.println("Home page initialized for the function event.");
        utilCall=new UtilityFunctions();
        SingletonAppManager.getInstance().appUtilCall = utilCall;
        // Media Player related caching
        SingletonAppManager.notificationMediaPlayer.setOnEndOfMedia(() -> SingletonAppManager.notificationMediaPlayer.stop());
        SingletonAppManager.improvementNotificationMediaPlayer.setOnEndOfMedia(() -> SingletonAppManager.improvementNotificationMediaPlayer.stop());
        SingletonAppManager.homeMediaPlayer.setOnEndOfMedia(() -> SingletonAppManager.homeMediaPlayer.stop());
        SingletonAppManager.dataMediaPlayer.setOnEndOfMedia(() -> SingletonAppManager.dataMediaPlayer.stop());
        SingletonAppManager.solveMediaPlayer.setOnEndOfMedia(() -> SingletonAppManager.solveMediaPlayer.stop());
        SingletonAppManager.analyzeMediaPlayer.setOnEndOfMedia(() -> SingletonAppManager.analyzeMediaPlayer.stop());
        SingletonAppManager.reportMediaPlayer.setOnEndOfMedia(() -> SingletonAppManager.reportMediaPlayer.stop());
        SingletonAppManager.settingsMediaPlayer.setOnEndOfMedia(() -> SingletonAppManager.settingsMediaPlayer.stop());
        // Initializing...
        //region HBOX Button Cache
        utilCall.home =homePageButton;
        utilCall.data =dataButton;
        utilCall.solve =solveButton;
        utilCall.analyze =analyzeButton;
        utilCall.report =reportButton;
        utilCall.settings =settingsButton;
        //endregion
        //region VBOX Pane Cache
        VBOXGridPane.prefHeightProperty().bind(currentVBOX.heightProperty());
        utilCall.currentVBOX = currentVBOX;
        //endregion
        //region 1-) Home Pane Elements Cache
        homeWorldMap.prefHeightProperty().bind(currentPane.heightProperty());
        homeWorldMap.prefWidthProperty().bind(currentPane.widthProperty());
        //
        utilCall.worldMapView=homeWorldMap;
        utilCall.homePageTruckText=homePageTruckText;
        utilCall.homePageOrderText=homePageOrderText;
        utilCall.labelJFXComboBox=homeDateComboBox;
        utilCall.homePageTruckList=homePageTruckList;
        utilCall.homePageOrderList=homePageOrderList;
        //
        //read the available report and add the dates accordingly:
        updateHomeDateComboBox();
        //set the update event as the truck update event:
        homeDateComboBox.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent event) {
                System.out.println(Dashboard.this.readHomeDateComboBoxValue());
                Dashboard.this.updateHomePageTrucksList(",");
            }
        });
//        homeDateComboBox.getItems().add(new Label("Monday"));
//        homeDateComboBox.getItems().add(new Label("Tuesday"));
//        homeDateComboBox.getItems().add(new Label("Wednesday"));
//        homeDateComboBox.getItems().add(new Label("Thursday"));
//        homeDateComboBox.getItems().add(new Label("Friday"));
//        homeDateComboBox.getItems().add(new Label("Saturday"));
//        homeDateComboBox.getItems().add(new Label("Sunday"));
        //
        /*
        for (int i = 0; i < 6; i++) {
            Label lbl = new Label("Kamyon "+(i+1));
            homePageTruckList.getItems().add(lbl);
        }*/

        /*
        for (int i = 0; i < 1; i++) {
            Label lbl = new Label("Order "+i);
            homePageOrderList.getItems().add(lbl);
        }*/
        //endregion
        //homepagetrucklist trigger event::
        homePageOrderList.getItems().clear();
        homePageTruckList.setOnMouseClicked(new EventHandler<MouseEvent>() {
            @Override
            public void handle(MouseEvent event) {
                //call the super function, easier to do it there...
                Dashboard.this.homePageTruckListAction();
            }
        });
        //region 2-) Data Pane Elements Cache
        utilCall.readSuppliersButton=readSuppliersButton;
        utilCall.readOrdersButton=readOrdersButton;
        utilCall.readCustomersButton=readCustomersButton;
        utilCall.readLeadTimesButton= readLeadTimesButton;
        utilCall.readCostsButton=readCostsButton;
        utilCall.readCrossDocksButton=readCrossDocksButton;
        utilCall.readModelConfigButton=readModelConfigButton;
        utilCall.dataLeadtimeAnalysisButton = dataLeadtimeAnalysisButton;
        utilCall.spreadsheetView = dataSpreadsheet;
        utilCall.overwriteExcelButton=overwriteCheckBox;
        //
        dataSpreadsheet.prefHeightProperty().bind(currentPane.heightProperty());
        dataSpreadsheet.prefWidthProperty().bind(currentPane.widthProperty());
        //
        dataSpreadsheet.setRowHeaderWidth(60);
        dataSpreadsheet.getColumns().get(0).setPrefWidth(250);
        dataSpreadsheet.getColumns().get(1).setPrefWidth(200);
        dataSpreadsheet.getColumns().get(2).setPrefWidth(200);
        dataSpreadsheet.getColumns().get(3).setPrefWidth(200);
        dataSpreadsheet.getColumns().get(4).setPrefWidth(200);
        dataSpreadsheet.getColumns().get(5).setPrefWidth(200);
        dataSpreadsheet.getColumns().get(6).setPrefWidth(200);
        dataSpreadsheet.getColumns().get(7).setPrefWidth(200);
        dataSpreadsheet.getColumns().get(8).setPrefWidth(200);
        dataSpreadsheet.getColumns().get(9).setPrefWidth(200);
        //endregion
        //region 3-) Solve Pane Elements Cache
        solvePane.prefHeightProperty().bind(currentPane.heightProperty());
        solvePane.prefWidthProperty().bind(currentPane.widthProperty());
        //
        utilCall.solvePresetText=solvePresetText;
        utilCall.solvePresetList=solvePresetList;
        utilCall.solveHyperParameterButton =solveHyperParameterButton;
        utilCall.solveRunButton=solveRunButton;
        utilCall.solveStopButton=solveStopButton;
        utilCall.solvePane=solvePane;
        //
        SegmentedButton segmentedSolveButtons1 = new SegmentedButton(solveToggleTournament,solveToggleTruncated);
        segmentedSolveButtons1.getStyleClass().add(SegmentedButton.STYLE_CLASS_DARK);
        ToggleGroup group1 = new ToggleGroup();
        solveToggleTournament.setToggleGroup(group1);
        solveToggleTruncated.setToggleGroup(group1);
        segmentedSolveButtons1.setToggleGroup(group1);
        //
        SegmentedButton segmentedSolveButtons2 = new SegmentedButton(solveToggleSurvivor,solveToggleOffspring);
        segmentedSolveButtons2.getStyleClass().add(SegmentedButton.STYLE_CLASS_DARK);
        ToggleGroup group2 = new ToggleGroup();
        solveToggleSurvivor.setToggleGroup(group2);
        solveToggleOffspring.setToggleGroup(group2);
        segmentedSolveButtons2.setToggleGroup(group2);
        //
        SegmentedButton segmentedSolveButtons3 = new SegmentedButton(solveToggle2Stops,solveToggle3Stops,solveToggle4Stops);
        segmentedSolveButtons3.getStyleClass().add(SegmentedButton.STYLE_CLASS_DARK);
        ToggleGroup group3 = new ToggleGroup();
        solveToggle2Stops.setToggleGroup(group3);
        solveToggle3Stops.setToggleGroup(group3);
        solveToggle4Stops.setToggleGroup(group3);
        segmentedSolveButtons3.setToggleGroup(group3);
        //
        solvePresetList.getItems().add(new Label("Rapid"));
        solvePresetList.getItems().add(new Label("Conventional"));
        solvePresetList.getItems().add(new Label("Balanced"));
        solvePresetList.getItems().add(new Label("Comprehensive"));
        solvePresetList.getItems().add(new Label("Expensive"));
        //endregion
        //region 4-) Analyze Pane Elements Cache
        utilCall.areaChartAnalyze = areaChartAnalyze;
        //
        //DELET MEEEE
        //xAxisAreaChart.setLabel("Time (Seconds)");
        xAxisAreaChart.setLabel("Süre (Saniye)");
        xAxisAreaChart.setTickUnit(1);
        xAxisAreaChart.setMinorTickVisible(true);
        //DELET MEEE
        //yAxisAreaChart.setLabel("Tactical Routing Plan Cost ( € )");
        yAxisAreaChart.setLabel("Rotalama Planı Maliyeti ( € )");
        xAxisAreaChart.setAnimated(true);
        xAxisAreaChart.setAutoRanging(true);
        yAxisAreaChart.setAnimated(true);
        yAxisAreaChart.setAutoRanging(false);
        yAxisAreaChart.setMinorTickVisible(false);
        //
        chartSeries.setName("Test Data Look-up");
        chartSeriesBench.setName("Test Bench Data Look-up");
        chartSeries.setData(chartSeriesDataSet);
        chartSeriesBench.setData(chartSeriesBenchDataSet);
        areaChartAnalyze.getData().add(chartSeries);
        areaChartAnalyze.getData().add(chartSeriesBench);
        areaChartAnalyze.setCursor(Cursor.CROSSHAIR);
        //
        SingletonAppManager.getInstance().areaChartAnalyze=areaChartAnalyze;
        SingletonAppManager.getInstance().chartDataIndex=chartDataIndex;
        SingletonAppManager.getInstance().chartSeries=chartSeries;
        SingletonAppManager.getInstance().chartSeriesBench=chartSeriesBench;
        SingletonAppManager.getInstance().chartSeriesData= chartSeriesDataSet;
        SingletonAppManager.getInstance().chartSeriesBenchData= chartSeriesBenchDataSet;
        //region 1 Second update frames for the analyze chart tab
        analyzeChartTickUpdate = new Timeline(new KeyFrame(Duration.seconds(1), event -> {
            if (SingletonAppManager.getInstance().denemeModel.peekInfo()[0] < 200000) {
                // Get the current updated data
                currentChartData = new XYChart.Data<>(chartDataIndex, SingletonAppManager.getInstance().denemeModel.peekInfo()[0]);
                //delet MEEE
                SingletonAppManager.getInstance().denemeModel.sceneIndex++;
                if (firstChartNodePass) {
                    // First value doesn't require a node
                    firstChartNodePass = false;
                } else {
                    // For the other nodes on the graph create a info node on hover
                    if (toggleChartNodes.isSelected()) {
                        // Only create nodes when there is a increase from the prior value
                        if (chartSeries.getData().get(chartDataIndex - 1).getYValue().doubleValue() > currentChartData.getYValue().doubleValue()) {
                            currentChartData.setNode(new HoveredThresholdNode(
                                    chartSeries.getData().get(chartDataIndex - 1).getYValue().doubleValue(),
                                    currentChartData.getYValue().doubleValue(),
                                    chartDataIndex
                            ));
                            SingletonAppManager.PlayImprovementNotificationSound();
                        }
                    }
                }
                // Add the data to the reflected bind series of the graph
                chartSeriesDataSet.add(currentChartData);
                chartDataIndex++;
                utilCall.RegulateGraphLimits(yAxisAreaChart,currentChartData.getYValue().doubleValue(), chartDataIndex);
            } else {
                System.out.println("Peeked info cost is too high.");
            }
        }));
        SingletonAppManager.getInstance().areaChartTickUpdateAnimation = analyzeChartTickUpdate;
        //endregion
        areaChartAnalyze.prefHeightProperty().bind(currentPane.heightProperty());
        areaChartAnalyze.prefWidthProperty().bind(currentPane.widthProperty());
        //endregion
        //region 5-) Report Pane Elements Cache
        utilCall.reportResultSpreadsheet = reportResultSpreadsheet;
        SingletonAppManager.getInstance().reportSpreadsheetView =  reportResultSpreadsheet;
        reportResultSpreadsheet.prefHeightProperty().bind(currentPane.heightProperty());
        reportResultSpreadsheet.prefWidthProperty().bind(currentPane.widthProperty());
        //
        utilCall.reportExportButton = reportExportButton;
        utilCall.reportClearButton = reportClearButton;
        //endregion
        //region 6-) Settings Pane Elements Cache
        utilCall.settingsPane = settingsPane;
        utilCall.jfxColorPicker = colorPickerButton;
        utilCall.jfxDatePicker = settingsDatePicker;
        utilCall.jfxTimePicker = settingsTimePicker;
        utilCall.dashboardLanguageBox=dashboardLanguageBox;
        utilCall.SetCurrentDateAndTime();
        settingsPane.prefHeightProperty().bind(currentPane.heightProperty());
        settingsPane.prefWidthProperty().bind(currentPane.widthProperty());
        // DHL Key: AIzaSyAgxw8GZeD1F2qUJvuHUWfWzHGzi91eO4c /// MY key (Kullanırken dikkat) : AIzaSyA6dU30CdX36B0XEI6drpIIK2pzkBqjwN0
        settingsGMapsTextField.setText("AIzaSyA6dU30CdX36B0XEI6drpIIK2pzkBqjwN0");
        //
        //self ip, why the hardcoded one tho
        String ip="135.45.155.159";
        try(final DatagramSocket socket = new DatagramSocket()){
            socket.connect(InetAddress.getByName("8.8.8.8"), 10002);
            ip = socket.getLocalAddress().getHostAddress();
        } catch (UnknownHostException | SocketException e) {
            e.printStackTrace();
        }
        settingsConnectedUsers.getItems().add(new Label(("Connected Username       /       Contact        /       IP Adress       /       Avaliable Processor Count       /       Available Free Memory")));
        settingsConnectedUsers.getItems().add(new Label(CreateConnectedUser("This Computer","-",ip,Runtime.getRuntime().availableProcessors(),Runtime.getRuntime().freeMemory())));
        //
        dashboardLanguageBox.getItems().add(new Label("English"));
        dashboardLanguageBox.getItems().add(new Label("Türkçe"));
        dashboardLanguageBox.getItems().add(new Label("Deutsch"));
        dashboardLanguageBox.getItems().add(new Label("Italiano"));
        dashboardLanguageBox.getItems().add(new Label("中文"));
        dashboardLanguageBox.getSelectionModel().select(SingletonAppManager.languageIndex);
        try {
            FilterLoginPageLanguage(SingletonAppManager.languageIndex);
            UpdateLanguageDashboard();
        } catch (IOException e) {
            e.printStackTrace();
        }
        //endregion
        // First Pane Switch
        utilCall.paneSwitchFocus(1);
        homeWorldMap.setKey(settingsGMapsTextField.getText());
        homeWorldMap.addMapInializedListener(this);
        try {
            DSSmain.ShowHeuristicReport(reportDir);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void homePageTruckListAction() {
        //HARDCODED, CHANGEEEEEEE
        //if truck list is empty, do nothing
        if(homePageTruckList.getItems().isEmpty()) return;
        //else, first read the chosen date:
        String chosenDate = readHomeDateComboBoxValue();
        //then read the index of chosen truck:
        int truckIndex = getChosenTruckIndex();
        //read the report, AGAIN
        String[] repCont = (new util()).readContents(reportDir).split("\n");
        //to count:
        int j = 0;
        for(int i = 0; i<repCont.length; i++) {
            //filter:
            if(!checkIfHeaderReport(repCont[i]) | repCont[i].split(",")[6].compareTo(chosenDate) != 0) continue;
            //count until the current truck id: (will draw here as well...)
            if(truckIndex == j) {
                String[] lines = repCont[i].split(",");
                //build a main model for coordinates:
                MainModel mm = buildMainModel();
                //coordinate array:
                ArrayList<String> coordinatesToDraw = new ArrayList<>(), ordersToAdd = new ArrayList<>();
                ordersToAdd.add(lines[0]);
                //two cases, outbound MR (xdc->sups) or 3PL (sups->cust/xdc)
                if(lines[2].compareTo("S-3PL to XDC to TR") == 0) {
                    //case of S3PL to xdc, supplier -> xdc:
                    //IMPROVE THIS METHOOODDDDD CHANGEEEEE
                    coordinatesToDraw.add(getCoords(mm, lines[0]));
                    coordinatesToDraw.add(getCoordsXDC(mm));
                } else if(lines[2].compareTo("MR from XDC to TR") == 0 & lines[4].compareTo("") != 0) {
                    String[] aboveOrders = getOrdersAbove(repCont, i);
                    //add each one, starting from xdc:
                    coordinatesToDraw.add(getCoordsXDC(mm));
                    coordinatesToDraw.add(getCoords(mm, lines[0]));
                    for(int k = 0; k<aboveOrders.length; k++) {
                        coordinatesToDraw.add(getCoords(mm, aboveOrders[k]));
                        ordersToAdd.add(aboveOrders[k]);
                    }
                } else if(lines[2].compareTo("S-3PL to TR") == 0) {
                    coordinatesToDraw.add(getCoords(mm, lines[0]));
                    coordinatesToDraw.add(getCoordsCust(mm));
                } else if(lines[2].compareTo("MR to TR") == 0) {
                    //same as aboveee
                    String[] aboveOrders = getOrdersAbove(repCont, i);
                    //add each one, starting from supplier, ending at customer:
                    coordinatesToDraw.add(getCoords(mm, lines[0]));
                    for(int k = 0; k<aboveOrders.length; k++) {
                        coordinatesToDraw.add(getCoords(mm, aboveOrders[k]));
                        ordersToAdd.add(aboveOrders[k]);
                    }
                    coordinatesToDraw.add(getCoordsCust(mm));
                }
                System.out.println(lines[2]);
                //update orders part:
                setHomePageOrderListTo(ordersToAdd);
                //update maps:
                updateMapsRoute(coordinatesToDraw);
            } else {
                j++;
            }
        }
    }

    private MainModel buildMainModel() {
        return new util().buildMainModel(new util().readContents(confDir));
    }

    private void updateMapsRoute(ArrayList<String> coordinatesToDraw) {
        changeMap(coordinatesToDraw.toArray(new String[coordinatesToDraw.size()]));
    }

    private void setHomePageOrderListTo(ArrayList<String> ordersToAdd) {
        homePageOrderList.getItems().clear();
        //add each one:
        for(int i = 0; i<ordersToAdd.size(); i++) homePageOrderList.getItems().add(new Label(ordersToAdd.get(i)));
    }

    private String getCoordsCust(MainModel mm) {
        //CHANGE THIS TOOO
        return mm.customers.get(0).coordinates;
    }

    private String getCoords(MainModel mm, String supIndex) {
        return mm.suppliers.get(mm.getSupIndex(supIndex)).coordinates;
    }

    private String getCoordsXDC(MainModel mm) {
        //maybe better to fix it:
        return mm.crossdocks.get(0).coordinates;
    }

    private String[] getOrdersAbove(String[] repCont, int i) {
        ArrayList<String> orders = new ArrayList<>();
        //count the lines above with no cost column..
        for(int j = i; j > -1; j--) {
            if(repCont[j].split(",")[3].compareTo("") == 0) {
                orders.add(repCont[j].split(",")[0]);
            }
            else break;
        }
        return orders.toArray(new String[orders.size()]);
    }

    private int getChosenTruckIndex() {
        return homePageTruckList.getSelectionModel().getSelectedIndex();
    }

    private String readHomeDateComboBoxValue() {
        return homeDateComboBox.getValue().getText();
    }

    private void updateHomePageTrucksList(String delimiter) {
        //update the number of trucks for the chosen date in combobox here.
        //probably gonna need a separate class to avoid repeatedly reading report and mainmodel..
        String chosenDate = readHomeDateComboBoxValue();
        //read report and add according to supplier-date prime key:
        util u = new util();
        String[] repContent = u.readContents(reportDir).split("\n");
        HashSet<String> trucks = new HashSet<>();

        for(int i = 0; i<repContent.length; i++) {
            String[] line = repContent[i].split(delimiter);
            if(!checkIfHeaderReport(repContent[i]) | chosenDate.compareTo(line[6]) != 0 | line[4].compareTo("") == 0) continue;
            trucks.add(line[0] + line[6]);
            System.out.println("asd");
        }

        //open as many trucks as neccessary:
        homePageTruckList.getItems().clear();
        ArrayList<String> trucksArr = new ArrayList<>(trucks);

        for(int i = 0; i<trucksArr.size(); i++) {
            //LANGUAGE HEREEE
            homePageTruckList.getItems().add(new Label("Kamyon " + (i+1)));
            System.out.println(trucksArr.get(i));
        }
    }

    private boolean checkIfHeaderReport(String line) {
        return tools.strDate(line.split(",")[6]).after(new Date(200));
    }

    private void updateHomeDateComboBox() {
        //read the report to get dates:
        HashSet<String> dates = new HashSet<>();
        String[] lines = tools.readFileIntoString(reportDir).split("\n");
        for(int i = 0; i<lines.length; i++) {
            if(!checkIfHeaderReport(lines[i])) continue;
            String[] col = lines[i].split(",");
            dates.add(col[col.length-1].trim());
        }
        ArrayList<String> uniqueDates = new ArrayList<>(dates);
        for(int i = 0; i<uniqueDates.size(); i++) {
            homeDateComboBox.getItems().add(new Label(uniqueDates.get(i)));
        }
    }

    //region ----------------------------------------Upper Button Triggers-----------------------------------------------
    // Home page button procedure
    @FXML
    public void HomePageButtonAction(ActionEvent event){
//        homeDateComboBox.setOnMouseClicked(event12 -> {
//            SingletonAppManager.ClearListBox(homePageTruckList);
//            for (int i = 0; i < 6; i++) {
//                Label lbl = new Label("Kamyon "+(i+1));
//                homePageTruckList.getItems().add(lbl);
//            }
//        });
        System.out.println("Home pressed");
        utilCall.paneSwitchFocus(1);
        //
        SingletonAppManager.PlayButtonClickSound(0);
//        String[] firstCoords = new String[]{"48.3906042,10.0060398","50.806663,6.148045"};
//        changeMap(firstCoords);
//        homePageTruckList.setOnMouseClicked(event1 -> {
//            int sceneId = Dashboard.this.sceneId;
//            System.out.println("Scene: " + sceneId);
//            if(sceneId == 0) {
//                Dashboard.this.homePageOrderList.getItems().clear();
//                Dashboard.this.homePageOrderList.getItems().add(new Label("R151A"));
//                Dashboard.this.changeMap(new String[]{"48.3906042,10.0060398", "50.806663,6.148045"});
//            } else if(sceneId == 1) {
//                //one order
//                Dashboard.this.homePageOrderList.getItems().clear();
//                Dashboard.this.homePageOrderList.getItems().add(new Label("E622D"));
//                Dashboard.this.changeMap(new String[]{"53.5510846,9.9936818", "50.806663,6.148045"});
//            } else if(sceneId == 2) {
//                //the truck that goes through xdc
//                Dashboard.this.homePageOrderList.getItems().clear();
//                Dashboard.this.homePageOrderList.getItems().add(new Label("AXQ1D"));
//                Dashboard.this.homePageOrderList.getItems().add(new Label("MEQ3A"));
//                Dashboard.this.homePageOrderList.getItems().add(new Label("MQPSA"));
//                Dashboard.this.homePageOrderList.getItems().add(new Label("C97GA"));
//                Dashboard.this.homePageOrderList.getItems().add(new Label("CFN0A"));
//                Dashboard.this.homePageOrderList.getItems().add(new Label("G944A"));
//                Dashboard.this.changeMap(new String[]{"50.806663,6.148045", "50.9661300,5.5021000",  "52.5200066,13.4049540",
//                                                        "48.0748189,8.7347582", "48.5891720,2.2462370", "47.7193839,9.3925019",
//                                                        "40.715724,29.850042"});
//            }
//        });
//        sceneId = 0;
    }

    //deleeetttt
    public void incrementSceneId() {
        sceneId++;
    }

    //delet me
    int sceneId;

    //delet this as well
    public void changeMap(String[] coords) {
        incrementSceneId();
        //
        if(coords.length > 2) {
            DirectionsWaypoint[] directionsWaypoints = new DirectionsWaypoint[coords.length-2];
            for(int i = 0; i<coords.length-2; i++) directionsWaypoints[i] = new DirectionsWaypoint(coords[i+1]);
            DirectionsRequest directionsRequest = new DirectionsRequest(
                    coords[0],
                    coords[coords.length-1],
                    TravelModes.DRIVING, directionsWaypoints);
            directionsService.getRoute(directionsRequest,this,directionsRenderer);
        } else {
            DirectionsRequest directionsRequest = new DirectionsRequest(
                    coords[0],
                    coords[1],
                    TravelModes.DRIVING);
            directionsService.getRoute(directionsRequest,this,directionsRenderer);
        }
    }

    // Excel reading procedure for the application on ExcelRead button event
    @FXML
    private void DataPageButtonAction(ActionEvent event) {
        System.out.println("Data pressed");
        utilCall.paneSwitchFocus(2);
        //
        SingletonAppManager.PlayButtonClickSound(1);
        //delet me
        try {
            DataReadSuppliersCSV();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    // Solve button procedure pressed
    @FXML
    private void SolvePageButtonAction(ActionEvent event){
        System.out.println("Solve pressed");
        utilCall.paneSwitchFocus(3);
        //
        SingletonAppManager.PlayButtonClickSound(2);
    }
    // Analyze button procedure
    @FXML
    public void AnalyzePageButtonAction(ActionEvent event){
        System.out.println("Analyze pressed");
        utilCall.paneSwitchFocus(4);
        //
        SingletonAppManager.PlayButtonClickSound(3);
    }
    // Report button procedure
    @FXML
    public void ReportPageButtonAction(ActionEvent event){
        System.out.println("Report pressed");
        utilCall.paneSwitchFocus(5);
        //
        SingletonAppManager.PlayButtonClickSound(4);
    }
    // Settings button procedure
    @FXML
    public void SettingsPageButtonAction(ActionEvent event){
        System.out.println("Settings pressed");
        utilCall.paneSwitchFocus(6);
        //
        SingletonAppManager.PlayButtonClickSound(5);
    }
    //endregion
    //region ----------------------------------------LeftDock Button Triggers-------------------------------------------
    //region Data Page
    // Suppliers CSV Read Trigger - Left Side Button Event
    @FXML
    private void DataReadSuppliersCSV() throws IOException {
        if (SingletonAppManager.dataCSVIndex!=0) {
            SingletonAppManager.dataCSVIndex=0;
            // Commons CSV Setup
            String fileName= suppliers;
            Reader in = new FileReader(fileName);
            CSVParser records = CSVFormat.EXCEL.parse(in);
            ObservableList<ObservableList<SpreadsheetCell>> rows = FXCollections.observableArrayList();
            int rowCount=0;
            SpreadsheetCell currentCell;
            // CSV parse
            for (CSVRecord record:records) {
                final ObservableList<SpreadsheetCell> list = FXCollections.observableArrayList();
                for (SupplierHeaders header:SupplierHeaders.values()){
                    currentCell=SpreadsheetCellType.STRING.createCell(rowCount, header.ordinal(), 1, 1,record.get(header.ordinal()));
                    if (rowCount==0) {
                        currentCell.getStyleClass().add("header");
                    }else if (rowCount%2==1) {
                        currentCell.getStyleClass().add("secondary");
                    }
                    list.add(currentCell);
                }
                rows.add(list);
                rowCount++;
            }
            // Grid Setup
            GridBase grid = new GridBase(rowCount, SupplierHeaders.values().length);
            Stack<GridChange> undoStack = new Stack<>();
            grid.addEventHandler(GridChange.GRID_CHANGE_EVENT, changeEvent -> {
                // Collect the changes
                undoStack.push(changeEvent);
                if (undoStack.size()>8) {
                    undoStack.remove(undoStack.size()-1);
                    undoStack.remove(undoStack.size()-2);
                    undoStack.remove(undoStack.size()-3);
                    undoStack.remove(undoStack.size()-4);
                    System.out.println("UndoStack is replenished for its size");
                }
                // Overwrite to CSV file or not
                if (overwriteCheckBox.isSelected()) {
                    try {
                        SingletonAppManager.getInstance().SaveCSV(rows,fileName);
                        System.out.println("Change happened in supplier and save is done");
                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                }
            });
            grid.setRows(rows);
            // Spreadsheet Visualization
            utilCall.ClearSpreadsheetPicker(dataSpreadsheet);
            dataSpreadsheet.setGrid(grid);
            dataSpreadsheet.getFixedRows().add(0);
            utilCall.AddSpreadsheetPickers(dataSpreadsheet);
            //
            dataSpreadsheet.getColumns().get(0).setPrefWidth(250);
            dataSpreadsheet.getColumns().get(1).setPrefWidth(200);
            dataSpreadsheet.getColumns().get(2).setPrefWidth(200);
            dataSpreadsheet.getColumns().get(3).setPrefWidth(200);
            dataSpreadsheet.getColumns().get(4).setPrefWidth(200);
            // Close methods
            in.close();
            records.close();
        }
    }
    // Customers CSV Read Trigger - Left Side Button Event
    @FXML
    private void DataReadCustomersCSV() throws IOException {
        if (SingletonAppManager.dataCSVIndex!=1) {
            SingletonAppManager.dataCSVIndex=1;
            // Commons CSV Setup
            String fileName = customers;
            Reader in = new FileReader(fileName);
            CSVParser records = CSVFormat.EXCEL.parse(in);
            ObservableList<ObservableList<SpreadsheetCell>> rows = FXCollections.observableArrayList();
            int rowCount=0;
            SpreadsheetCell currentCell;
            // CSV parse
            for (CSVRecord record:records) {
                final ObservableList<SpreadsheetCell> list = FXCollections.observableArrayList();
                for (CustomerHeaders header:CustomerHeaders.values()){
                    currentCell=SpreadsheetCellType.STRING.createCell(rowCount, header.ordinal(), 1, 1,record.get(header.ordinal()));
                    if (rowCount==0) {
                        currentCell.getStyleClass().add("header");
                    }else if (rowCount%2==1) {
                        currentCell.getStyleClass().add("secondary");
                    }
                    list.add(currentCell);
                }
                rows.add(list);
                rowCount++;
            }
            // Grid Setup
            GridBase grid = new GridBase(rowCount, CustomerHeaders.values().length);
            Stack<GridChange> undoStack = new Stack<>();
            grid.addEventHandler(GridChange.GRID_CHANGE_EVENT, changeEvent -> {
                // Collect the changes
                undoStack.push(changeEvent);
                if (undoStack.size()>8) {
                    undoStack.remove(undoStack.size()-1);
                    undoStack.remove(undoStack.size()-2);
                    undoStack.remove(undoStack.size()-3);
                    undoStack.remove(undoStack.size()-4);
                    System.out.println("UndoStack is replenished for its size");
                }
                // Overwrite to CSV file or not
                if (overwriteCheckBox.isSelected()) {
                    try {
                        SingletonAppManager.getInstance().SaveCSV(rows,fileName);
                        System.out.println("Change happened in supplier and save is done");
                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                }
            });
            grid.setRows(rows);
            // Spreadsheet Visualization
            utilCall.ClearSpreadsheetPicker(dataSpreadsheet);
            dataSpreadsheet.setGrid(grid);
            dataSpreadsheet.getFixedRows().add(0);
            utilCall.AddSpreadsheetPickers(dataSpreadsheet);
            //
            dataSpreadsheet.getColumns().get(0).setPrefWidth(250);
            dataSpreadsheet.getColumns().get(1).setPrefWidth(250);
            dataSpreadsheet.getColumns().get(2).setPrefWidth(250);
            // Close methods
            in.close();
            records.close();
        }
    }
    // Orders CSV Read Trigger - Left Side Button Event
    @FXML
    private void DataReadOrdersCSV() throws IOException {
        if (SingletonAppManager.dataCSVIndex!=2) {
            SingletonAppManager.dataCSVIndex=2;
            // Commons CSV Setup
            String fileName = ordersF;
            Reader in = new FileReader(fileName);
            CSVParser records = CSVFormat.EXCEL.parse(in);
            ObservableList<ObservableList<SpreadsheetCell>> rows = FXCollections.observableArrayList();
            int rowCount=0;
            SpreadsheetCell currentCell;
            // CSV parse
            for (CSVRecord record:records) {
                final ObservableList<SpreadsheetCell> list = FXCollections.observableArrayList();
                for (OrderHeaders header:OrderHeaders.values()){
                    currentCell=SpreadsheetCellType.STRING.createCell(rowCount, header.ordinal(), 1, 1,record.get(header.ordinal()));
                    if (rowCount==0) {
                        currentCell.getStyleClass().add("header");
                    }else if (rowCount%2==1) {
                        currentCell.getStyleClass().add("secondary");
                    }
                    list.add(currentCell);
                }
                rows.add(list);
                rowCount++;
            }
            // Grid Setup
            GridBase grid = new GridBase(rowCount, OrderHeaders.values().length);
            Stack<GridChange> undoStack = new Stack<>();
            grid.addEventHandler(GridChange.GRID_CHANGE_EVENT, changeEvent -> {
                // Collect the changes
                undoStack.push(changeEvent);
                if (undoStack.size()>8) {
                    undoStack.remove(undoStack.size()-1);
                    undoStack.remove(undoStack.size()-2);
                    undoStack.remove(undoStack.size()-3);
                    undoStack.remove(undoStack.size()-4);
                    System.out.println("UndoStack is replenished for its size");
                }
                // Overwrite to CSV file or not
                if (overwriteCheckBox.isSelected()) {
                    try {
                        SingletonAppManager.getInstance().SaveCSV(rows,fileName);
                        System.out.println("Change happened in supplier and save is done");
                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                }
            });
            grid.setRows(rows);
            // Spreadsheet Visualization
            utilCall.ClearSpreadsheetPicker(dataSpreadsheet);
            dataSpreadsheet.setGrid(grid);
            dataSpreadsheet.getFixedRows().add(0);
            utilCall.AddSpreadsheetPickers(dataSpreadsheet);
            //
            dataSpreadsheet.getColumns().get(0).setPrefWidth(220);
            dataSpreadsheet.getColumns().get(1).setPrefWidth(200);
            dataSpreadsheet.getColumns().get(2).setPrefWidth(190);
            dataSpreadsheet.getColumns().get(3).setPrefWidth(180);
            dataSpreadsheet.getColumns().get(4).setPrefWidth(180);
            dataSpreadsheet.getColumns().get(5).setPrefWidth(170);
            dataSpreadsheet.getColumns().get(6).setPrefWidth(170);
            dataSpreadsheet.getColumns().get(7).setPrefWidth(160);
            dataSpreadsheet.getColumns().get(8).setPrefWidth(160);
            dataSpreadsheet.getColumns().get(9).setPrefWidth(150);
            // Close methods
            in.close();
            records.close();
        }
    }
    // LeadTimes CSV Read Trigger - Left Side Button Event
    @FXML
    private void DataReadLeadTimesCSV() throws IOException {
        if (SingletonAppManager.dataCSVIndex!=3) {
            SingletonAppManager.dataCSVIndex=3;
            // Commons CSV Setup
            String fileName = leadtimes;
            Reader in = new FileReader(fileName);
            CSVParser records = CSVFormat.EXCEL.parse(in);
            ObservableList<ObservableList<SpreadsheetCell>> rows = FXCollections.observableArrayList();
            int rowCount=0;
            SpreadsheetCell currentCell;
            // CSV parse
            for (CSVRecord record:records) {
                final ObservableList<SpreadsheetCell> list = FXCollections.observableArrayList();
                for (LeadTimesHeaders header:LeadTimesHeaders.values()){
                    currentCell=SpreadsheetCellType.STRING.createCell(rowCount, header.ordinal(), 1, 1,record.get(header.ordinal()));
                    if (rowCount==0) {
                        currentCell.getStyleClass().add("header");
                    }else if (rowCount%2==1) {
                        currentCell.getStyleClass().add("secondary");
                    }
                    list.add(currentCell);
                }
                rows.add(list);
                rowCount++;
            }
            // Grid Setup
            GridBase grid = new GridBase(rowCount, LeadTimesHeaders.values().length);
            Stack<GridChange> undoStack = new Stack<>();
            grid.addEventHandler(GridChange.GRID_CHANGE_EVENT, changeEvent -> {
                // Collect the changes
                undoStack.push(changeEvent);
                if (undoStack.size()>8) {
                    undoStack.remove(undoStack.size()-1);
                    undoStack.remove(undoStack.size()-2);
                    undoStack.remove(undoStack.size()-3);
                    undoStack.remove(undoStack.size()-4);
                    System.out.println("UndoStack is replenished for its size");
                }
                // Overwrite to CSV file or not
                if (overwriteCheckBox.isSelected()) {
                    try {
                        SingletonAppManager.getInstance().SaveCSV(rows,fileName);
                        System.out.println("Change happened in supplier and save is done");
                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                }
            });
            grid.setRows(rows);
            // Spreadsheet Visualization
            utilCall.ClearSpreadsheetPicker(dataSpreadsheet);
            dataSpreadsheet.setGrid(grid);
            dataSpreadsheet.getFixedRows().add(0);
            utilCall.AddSpreadsheetPickers(dataSpreadsheet);
            //
            dataSpreadsheet.getColumns().get(0).setPrefWidth(220);
            // Close methods
            in.close();
            records.close();
        }
    }
    // Costs CSV Read Trigger - Left Side Button Event
    @FXML
    private void DataReadCostsCSV() throws IOException {
        if (SingletonAppManager.dataCSVIndex != 4) {
            SingletonAppManager.dataCSVIndex=4;
            // Commons CSV Setup
            String fileName = costs;
            Reader in = new FileReader(fileName);
            CSVParser records = CSVFormat.EXCEL.parse(in);
            ObservableList<ObservableList<SpreadsheetCell>> rows = FXCollections.observableArrayList();
            int rowCount=0;
            SpreadsheetCell currentCell;
            // CSV parse
            for (CSVRecord record:records) {
                final ObservableList<SpreadsheetCell> list = FXCollections.observableArrayList();
                for (CostsHeaders header:CostsHeaders.values()){
                    currentCell=SpreadsheetCellType.STRING.createCell(rowCount, header.ordinal(), 1, 1,record.get(header.ordinal()));
                    if (rowCount==0) {
                        currentCell.getStyleClass().add("header");
                    }else if (rowCount%2==1) {
                        currentCell.getStyleClass().add("secondary");
                    }
                    list.add(currentCell);
                }
                rows.add(list);
                rowCount++;
            }
            // Grid Setup
            GridBase grid = new GridBase(rowCount, CostsHeaders.values().length);
            Stack<GridChange> undoStack = new Stack<>();
            grid.addEventHandler(GridChange.GRID_CHANGE_EVENT, changeEvent -> {
                // Collect the changes
                undoStack.push(changeEvent);
                if (undoStack.size()>8) {
                    undoStack.remove(undoStack.size()-1);
                    undoStack.remove(undoStack.size()-2);
                    undoStack.remove(undoStack.size()-3);
                    undoStack.remove(undoStack.size()-4);
                    System.out.println("UndoStack is replenished for its size");
                }
                // Overwrite to CSV file or not
                if (overwriteCheckBox.isSelected()) {
                    try {
                        SingletonAppManager.getInstance().SaveCSV(rows,fileName);
                        System.out.println("Change happened in supplier and save is done");
                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                }
            });
            grid.setRows(rows);
            // Spreadsheet Visualization
            utilCall.ClearSpreadsheetPicker(dataSpreadsheet);
            dataSpreadsheet.setGrid(grid);
            dataSpreadsheet.getFixedRows().add(0);
            utilCall.AddSpreadsheetPickers(dataSpreadsheet);
            //
            dataSpreadsheet.getColumns().get(0).setPrefWidth(220);
            dataSpreadsheet.getColumns().get(1).setPrefWidth(200);
            dataSpreadsheet.getColumns().get(2).setPrefWidth(190);
            dataSpreadsheet.getColumns().get(3).setPrefWidth(180);
            dataSpreadsheet.getColumns().get(4).setPrefWidth(180);
            dataSpreadsheet.getColumns().get(5).setPrefWidth(170);
            dataSpreadsheet.getColumns().get(6).setPrefWidth(170);
            dataSpreadsheet.getColumns().get(7).setPrefWidth(160);
            // Close methods
            in.close();
            records.close();
        }
    }
    // CrossDocks CSV Read Trigger - Left Side Button Event
    @FXML
    private void DataReadCrossDocksCSV() throws IOException {
        if (SingletonAppManager.dataCSVIndex!=5) {
            SingletonAppManager.dataCSVIndex=5;
            // Commons CSV Setup
            String fileName = crossdocks;
            Reader in = new FileReader(fileName);
            CSVParser records = CSVFormat.EXCEL.parse(in);
            ObservableList<ObservableList<SpreadsheetCell>> rows = FXCollections.observableArrayList();
            int rowCount=0;
            SpreadsheetCell currentCell;
            // CSV parse
            for (CSVRecord record:records) {
                final ObservableList<SpreadsheetCell> list = FXCollections.observableArrayList();
                for (CrossDocksHeaders header:CrossDocksHeaders.values()){
                    currentCell=SpreadsheetCellType.STRING.createCell(rowCount, header.ordinal(), 1, 1,record.get(header.ordinal()));
                    if (rowCount==0) {
                        currentCell.getStyleClass().add("header");
                    }else if (rowCount%2==1) {
                        currentCell.getStyleClass().add("secondary");
                    }
                    list.add(currentCell);
                }
                rows.add(list);
                rowCount++;
            }
            // Grid Setup
            GridBase grid = new GridBase(rowCount, CrossDocksHeaders.values().length);
            Stack<GridChange> undoStack = new Stack<>();
            grid.addEventHandler(GridChange.GRID_CHANGE_EVENT, changeEvent -> {
                // Collect the changes
                undoStack.push(changeEvent);
                if (undoStack.size()>8) {
                    undoStack.remove(undoStack.size()-1);
                    undoStack.remove(undoStack.size()-2);
                    undoStack.remove(undoStack.size()-3);
                    undoStack.remove(undoStack.size()-4);
                    System.out.println("UndoStack is replenished for its size");
                }
                // Overwrite to CSV file or not
                if (overwriteCheckBox.isSelected()) {
                    try {
                        SingletonAppManager.getInstance().SaveCSV(rows,fileName);
                        System.out.println("Change happened in supplier and save is done");
                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                }
            });
            grid.setRows(rows);
            // Spreadsheet Visualization
            utilCall.ClearSpreadsheetPicker(dataSpreadsheet);
            dataSpreadsheet.setGrid(grid);
            dataSpreadsheet.getFixedRows().add(0);
            utilCall.AddSpreadsheetPickers(dataSpreadsheet);
            //
            dataSpreadsheet.getColumns().get(0).setPrefWidth(100);
            dataSpreadsheet.getColumns().get(1).setPrefWidth(100);
            dataSpreadsheet.getColumns().get(2).setPrefWidth(120);
            dataSpreadsheet.getColumns().get(3).setPrefWidth(130);
            dataSpreadsheet.getColumns().get(4).setPrefWidth(140);
            dataSpreadsheet.getColumns().get(5).setPrefWidth(140);
            dataSpreadsheet.getColumns().get(6).setPrefWidth(140);
            dataSpreadsheet.getColumns().get(7).setPrefWidth(130);
            dataSpreadsheet.getColumns().get(8).setPrefWidth(120);
            dataSpreadsheet.getColumns().get(9).setPrefWidth(120);
            // Close methods
            in.close();
            records.close();
        }
    }
    // CrossDocks CSV Read Trigger - Left Side Button Event
    @FXML
    private void DataReadModelConfigCSV() throws IOException {
        // Commons CSV Setup
        String fileName = modelconfiguration;
        Reader in = new FileReader(fileName);
        CSVParser records = CSVFormat.EXCEL.parse(in);
        ObservableList<ObservableList<SpreadsheetCell>> rows = FXCollections.observableArrayList();
        int rowCount=0;
        SpreadsheetCell currentCell;
        // CSV parse
        for (CSVRecord record:records) {
            final ObservableList<SpreadsheetCell> list = FXCollections.observableArrayList();
            for (int i = 0; i < 2; i++) {
                currentCell=SpreadsheetCellType.STRING.createCell(rowCount, i, 1, 1,record.get(i));
                if (rowCount%2==1) {
                    if (i == 1) {
                        currentCell.getStyleClass().add("newAdded");
                    } else {
                        currentCell.getStyleClass().add("secondaryBold");
                    }
                } else{
                    if (i == 1) {
                        currentCell.getStyleClass().add("newAddedSecondary");
                    } else {
                        currentCell.getStyleClass().add("primaryBold");
                    }
                }
                list.add(currentCell);
            }
            rows.add(list);
            rowCount++;
        }
        // Grid Setup
        GridBase grid = new GridBase(rowCount, 2);
        Stack<GridChange> undoStack = new Stack<>();
        grid.addEventHandler(GridChange.GRID_CHANGE_EVENT, changeEvent -> {
            // Collect the changes
            undoStack.push(changeEvent);
            if (undoStack.size()>8) {
                undoStack.remove(undoStack.size()-1);
                undoStack.remove(undoStack.size()-2);
                undoStack.remove(undoStack.size()-3);
                undoStack.remove(undoStack.size()-4);
                System.out.println("UndoStack is replenished for its size");
            }
            // Overwrite to CSV file or not
            if (overwriteCheckBox.isSelected()) {
                try {
                    SingletonAppManager.getInstance().SaveCSV(rows,fileName);
                    System.out.println("Change happened in supplier and save is done");
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        });
        grid.setRows(rows);
        // Spreadsheet Visualization
        dataSpreadsheet.setGrid(grid);
        utilCall.ClearSpreadsheetPicker(dataSpreadsheet);
        //
        dataSpreadsheet.getColumns().get(0).setPrefWidth(250);
        dataSpreadsheet.getColumns().get(1).setPrefWidth(250);
        // Close methods
        in.close();
        records.close();
    }
    @FXML
    private void DataLeadtimeAnalysis(){
        System.out.println("Leadtime Analysis button is called. Currently empty.");
    }
    // Read excel stuff
    @FXML
    private void ReadExcel(ActionEvent event) {
        System.out.println("Excel read button is pressed for the GUI for the async read process with the POM");
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("View Pictures");
        fileChooser.setInitialDirectory(
                new File(System.getProperty("user.home"))
        );
        fileChooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("Excel Workbook", "*.xlsx"),
                new FileChooser.ExtensionFilter("Excel Macro Workbook", "*.xlsm"),
                new FileChooser.ExtensionFilter("Excel 97-2003 Workbook", "*.xls")
        );
        File excelFile=fileChooser.showOpenDialog(null);
        if (excelFile!=null) {
            System.out.println("Excel file selected.");
            // Begin excel reading process with the Apache POM
        } else {
            System.out.println("Correct file does not found.");
            // Selected file is corrupted. Display an error message.
        }
    }
    //endregion
    //region Solve Page
    @FXML
    private void TriggerHeuristicPresetLoad(){
        try {
            SingletonAppManager.getInstance().LoadHeuristicPreset(solvePresetList.getSelectionModel().getSelectedIndex(),
                    solvePresetSliderCrossover,
                    solvePresetSliderMutation,
                    solvePresetSliderPopulation,
                    solvePresetSliderIterationLimit,
                    solvePresetSliderRuntimeLimit);
            System.out.println("Triggered preset is "+solvePresetList.getSelectionModel().getSelectedIndex());
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    @FXML
    private void HyperParameterOptimization(){
        System.out.println("Hyper parameter optimization is called. Currently empty.");

    }
    @FXML
    private void SolveHeuristicRun(){
        System.out.println("Heuristic run button is pressed. Solve Heuristic Run method called.");
        if (analyzeChartTickUpdate.getStatus() == Animation.Status.STOPPED){
            analyzeChartTickUpdate.setCycleCount(Timeline.INDEFINITE);
            analyzeChartTickUpdate.play();
            //areaChartAnalyze.setTitle("Runtime Performance Visualizer - Playing");
            //DELET ME
            areaChartAnalyze.setTitle("Bulunan En İyi Plan Maliyeti Tablosu");
            System.out.println("Trigger is completed.");
            utilCall.paneSwitchFocus(4);
        }
        chartSeriesDataSet.clear();
        chartDataIndex = 0;
        utilCall.ResetGraphParams();
        firstChartNodePass = true;
        SingletonAppManager.getInstance().chartDataIndex = chartDataIndex;
        int execSize = SingletonAppManager.getInstance().appThreadList.size();
        if (SingletonAppManager.getInstance().appThreadList.size() > 0 ){
            for (ExecutorService exec: SingletonAppManager.getInstance().appThreadList) {
                try {
                    exec.shutdownNow();
                }catch (Exception e){

                }
            }
            for (ExecutorService exec: SingletonAppManager.getInstance().appThreadList) {
                try {
                    exec.awaitTermination(1, TimeUnit.SECONDS);
                }catch (Exception e){

                }
            }
        }
//        try {
//            Thread.sleep(execSize*10);
//        }catch (Exception e){
//
//        }
        SingletonAppManager.getInstance().executorService.submit(new Runnable() {
            @Override
            public void run() {
                try { //"16/07/2018" "12/04/2019"
                    System.out.println(solveDatePicker.getValue().format(dateFormatter)); // Burdaki value pass ediliyo, normalde çalışıo :)
                    DSSmain.mainV2(new String[]{confDir,solveDatePicker.getValue().format(dateFormatter),reportDir});
//                    DSSmain.ShowHeuristicReport("DataCSV/TestCSV.csv");
                    DSSmain.SolveHeuristicStop();
                    utilCall.paneSwitchFocus(5);
                } catch(Exception e) {
                    e.printStackTrace();
                }
            }
        });
    }
    @FXML
    private void SolveHeuristicStop(){
        System.out.println("Heuristic stop button is pressed. Solve Heuristic Stop method called");
        int execSize = SingletonAppManager.getInstance().appThreadList.size();
        if (SingletonAppManager.getInstance().appThreadList !=null){
            for (ExecutorService exec: SingletonAppManager.getInstance().appThreadList) {
                try {
                    exec.shutdownNow();
                }catch (Exception e){

                }
            }
            for (ExecutorService exec: SingletonAppManager.getInstance().appThreadList) {
                try {
                    exec.awaitTermination(1, TimeUnit.SECONDS);
                }catch (Exception e){

                }
            }
        }
        try {
            Thread.sleep(execSize*10);
        }catch (Exception e){

        }
        SingletonAppManager.getInstance().executorService = Executors.newSingleThreadExecutor();
        if (analyzeChartTickUpdate.getStatus() == Animation.Status.RUNNING){
            System.out.println("Timeline is stopped.");
            analyzeChartTickUpdate.stop();
            //DELET MEEE
            //areaChartAnalyze.setTitle("Runtime Performance Visualizer - Stopped");
            areaChartAnalyze.setTitle("Bulunan En İyi Plan Maliyeti Tablosu");
        }
    }
    //endregion
    //region For Report Page
    @FXML
    private void ExportReportCacheToExcel() throws IOException {
        System.out.println("Export to excel method is called. Currently empty.");
        Workbook workbook = new XSSFWorkbook();
        CreationHelper createHelper = workbook.getCreationHelper();
        // Create a Sheet
        Sheet sheet = workbook.createSheet("Routing Plan");
        // Create a Font for styling header cells
        Font headerFont = workbook.createFont();
        headerFont.setBold(true);
        headerFont.setFontHeightInPoints((short) 14);
        headerFont.setColor(IndexedColors.RED.getIndex());
        // Create a CellStyle with the font
        CellStyle headerCellStyle = workbook.createCellStyle();
        headerCellStyle.setFont(headerFont);
        // Create Other rows and cells with report data
        int rowNum = 0;
        ObservableList <ObservableList <SpreadsheetCell>> gridRows =reportResultSpreadsheet.getGrid().getRows();
        for(int i = 0; i < gridRows.size(); i++) {
            Row row = sheet.createRow(rowNum++);
            for (int j =0; j<ReportHeaders.values().length; j++){
                if (!gridRows.get(i).get(j).getText().equals("")){
                    if ("Supplier Code,Chargeable Weight,Shipment Type,Cumulative Distance if Milkrun (km),Collection Cost,FTL Cost,Date".contains(gridRows.get(i).get(j).getText())){
                        Cell cell = row.createCell(j);
                        cell.setCellValue(ReportHeaders.values()[j].name());
                        cell.setCellStyle(headerCellStyle);
                    }else{
                        row.createCell(j)
                                .setCellValue(gridRows.get(i).get(j).getText());
                    }
                }
            }
//            Cell dateOfBirthCell = row.createCell(2);
//            dateOfBirthCell.setCellValue(employee.getDateOfBirth());
//            dateOfBirthCell.setCellStyle(dateCellStyle);
        }
        // Resize all columns to fit the content size
        for(int i = 0; i < ReportHeaders.values().length; i++) {
            sheet.autoSizeColumn(i);
        }
        // Write the output to a file
        File excelFile = new File( System.getProperty("user.dir")+"/"+"generatedReportFile.xlsx");
        FileOutputStream fileOut = new FileOutputStream( excelFile.getAbsoluteFile().getName());
        workbook.write(fileOut);
        fileOut.close();
        // Closing the workbook
        workbook.close();
        System.out.println("Workbook Completed : "+excelFile.getAbsoluteFile().getAbsolutePath());
        tools.openExcelFile(excelFile.getAbsoluteFile().getAbsolutePath());
    }
    @FXML
    private void ClearReportCache(){
        System.out.println("Spreadsheet row count : " +reportResultSpreadsheet.getGrid().getRows().size());
        reportResultSpreadsheet.getGrid().getRows().clear();
        try {
            SingletonAppManager.getInstance().ClearCSV(reportDir);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    //endregion
    //endregion
    //region ----------------------------------------MiddlePane Button Triggers---------------------------------------------
    // Change color theme JFX trigger
    @FXML
    private void ChangeColorTheme(ActionEvent event){
        Color selectedColor = colorPickerButton.getValue();
        Color lighterColor = new Color(utilCall.ensureRange01(selectedColor.getRed()*1.4),
                utilCall.ensureRange01(selectedColor.getGreen()*1.4),
                utilCall.ensureRange01(selectedColor.getBlue()*1.4),
                1);
        Color lighterSecondaryColor = new Color(utilCall.ensureRange01(selectedColor.getRed()*1.15),
                utilCall.ensureRange01(selectedColor.getGreen()*1.15),
                utilCall.ensureRange01(selectedColor.getBlue()*1.15),
                1);
        currentPane.setStyle("-fx-border-width: 0.3; -fx-border-color: #000000; -fx-background-color: "+utilCall.toRGBCode(lighterColor));
        currentHBOX.setStyle("-fx-background-color: "+utilCall.toRGBCode(selectedColor));
        currentVBOX.setStyle("-fx-border-width: 0.4; -fx-border-color: #000000; -fx-background-color: "+utilCall.toRGBCode(selectedColor));
        settingsConnectedUsers.setStyle("-fx-background-color: "+utilCall.toRGBCode(lighterSecondaryColor));
        solvePresetList.setStyle("-fx-background-color: "+utilCall.toRGBCode(lighterSecondaryColor));
        homePageTruckList.setStyle("-fx-background-color: "+utilCall.toRGBCode(lighterSecondaryColor));
        homePageOrderList.setStyle("-fx-background-color: "+utilCall.toRGBCode(lighterSecondaryColor));
    }
    // Return to the default color scheme in case user doesn't have any taste in life
    @FXML
    private void ReturnToDefaultColorTheme(){
        currentPane.setStyle("-fx-border-width: 0.3; -fx-border-color: #000000; -fx-background-color: #ffd95b;");
        currentHBOX.setStyle("-fx-background-color: #ffa726;");
        currentVBOX.setStyle("-fx-border-width: 0.4; -fx-border-color: #000000; -fx-background-color: #ffb300;");
        settingsConnectedUsers.setStyle("-fx-background-color: #efda7f;");
        solvePresetList.setStyle("-fx-background-color: #efda7f;");
        homePageOrderList.setStyle("-fx-background-color: #efda7f;");
        homePageTruckList.setStyle("-fx-background-color: #efda7f;");
    }
    // Directory chooser for the settings
    @FXML
    private void FindPathFileChooser(ActionEvent event){
        DirectoryChooser directoryChooser = new DirectoryChooser();
        directoryChooser.setTitle("Please select the path that has XML wrapper and launcher files");
        directoryChooser.setInitialDirectory(new File(System.getProperty("user.dir")));
        File selectedFile=directoryChooser.showDialog(null);
        if (selectedFile!=null) {
            settingsGMapsTextField.setText(selectedFile.getAbsolutePath());
        } else {
            settingsGMapsTextField.setText("Not A Valid Path. Select the correct folder.");
        }
    }
    // Preference saver for the user on JSON -------------- NOT COMPLETED
    @FXML
    private void SavePreferenceOnJson(ActionEvent event){
        System.out.println("Preferences are saved. Check JSON.");
    }
    // Toggle button function for axis animation
    @FXML
    private void ToggleAxisAnimations(){
        if (toggleAxisAnimations.isSelected()) {
            xAxisAreaChart.setAnimated(true);
            yAxisAreaChart.setAnimated(true);
        } else {
            xAxisAreaChart.setAnimated(false);
            yAxisAreaChart.setAnimated(false);
        }
    }
    // Set on hover data stack pane class
    class HoveredThresholdNode extends StackPane {
        // Constructor for the hover node
        HoveredThresholdNode(double priorValue, double value, int index) {
            setPrefSize(12, 12);

            final Label label = createDataThresholdLabel(priorValue, value, index);

            setOnMouseEntered(mouseEvent -> {
                getChildren().setAll(label);
                setCursor(Cursor.DEFAULT);
                toFront();
            });
            setOnMouseExited(mouseEvent -> {
                getChildren().clear();
                setCursor(Cursor.CROSSHAIR);
            });
        }
        // Function for creating Node Labels
        private Label createDataThresholdLabel(double priorValue, double value, int index) {
            final Label label = new Label(String.format("  Fitness Score: %.2f  \n  Generation: %d  ",value,index));
            label.setTextAlignment(TextAlignment.CENTER);
            // Prior value color change depending on the increase or decrease of the last node
            if (priorValue == 0) {
                label.setTextFill(Color.DARKGRAY);
            } else if (value < priorValue) {
                label.setTextFill(Color.LIGHTGREEN);
                label.setStyle("-fx-font-size: 20; -fx-font-weight: bold; -fx-border-width: 2; -fx-border-color: #04ff00; -fx-background-color: #ffffff;");
            } else {
                label.setTextFill(Color.DARKGRAY);
                label.setStyle("-fx-font-size: 20; -fx-font-weight: bold; -fx-border-width: 2; -fx-border-color: gray; -fx-background-color: #ffffff;");
            }
            // Label Min size for resize capabilities
            label.setMinSize(Label.USE_PREF_SIZE, Label.USE_PREF_SIZE);
            return label;
        }
    }
    //endregion
}
