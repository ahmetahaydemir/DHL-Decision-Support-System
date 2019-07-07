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
import org.apache.commons.math3.analysis.function.Sin;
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
    private JFXTextField solveStoppageTextField;
    @FXML
    JFXListView<Label> solvePresetList;
    @FXML
    ToggleButton solveToggleTruncated,solveToggleTournament,solveToggleSurvivor,solveToggleOffspring;
    @FXML
    JFXToggleButton solveToggleElitism, solveToggle3PL, solveToggleStoppage, solveToggleMRAcross;
    @FXML
    JFXDatePicker solveDatePicker;
    @FXML
    private Text solvePresetText,solveGeneticAlgoSelectionText,solveCrossoverText,solveMutationText,solvePopulationText,solveIterationText,solveRuntimeText;
    @FXML
    private JFXButton solveHyperParameterButton,solveRunButton,solveStopButton, solveStoppageSetButton;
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
    private JFXButton settingsReturnColorButton,settingsRefreshGMapsID,settingsSavePreferencesButton;
    @FXML
    private JFXComboBox<Label> dashboardLanguageBox;
    @FXML
    private JFXColorPicker colorPickerButton;
    @FXML
    private JFXDatePicker settingsDatePicker;
    @FXML
    private JFXTimePicker settingsTimePicker;
    @FXML
    private JFXTextField settingsGMapsTextField,settingsProcessorLimitField;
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

    public void changeMap(String[] coords) {
        if(coords.length > 2) {
            DirectionsWaypoint[] directionsWaypoints = new DirectionsWaypoint[coords.length-2];
            for(int i = 0; i<coords.length-2; i++) directionsWaypoints[i] = new DirectionsWaypoint(coords[i+1]);
            DirectionsRequest directionsRequest = new DirectionsRequest(
                    coords[0],
                    coords[coords.length-1],
                    TravelModes.DRIVING, directionsWaypoints);
            directionsService.getRoute(directionsRequest,this,directionsRenderer);
        } else {
            System.out.println("Drawing: " + coords[0] + ", " + coords[1]);
            DirectionsRequest directionsRequest = new DirectionsRequest(
                    coords[0],
                    coords[1],
                    TravelModes.DRIVING);
            directionsService.getRoute(directionsRequest,this,directionsRenderer);
        }
    }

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
        // Adding Markers:
        latLongHashMap = createLatLongLocationsMap(latLongHashMap);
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
    }

    private Map<String, LatLong> createLatLongLocationsMap(Map<String, LatLong> latLongHashMap) {
        //mainmodel:
        MainModel mm = buildMainModel();
        //customers:
        for(int i = 0; i<mm.customers.size(); i++) latLongHashMap.put(mm.customers.get(i).name, tools.toLatLong(mm.customers.get(i).coordinates, ","));
        //crossdocks:
        for(int i = 0; i<mm.crossdocks.size(); i++) latLongHashMap.put(mm.crossdocks.get(i).name, tools.toLatLong(mm.crossdocks.get(i).coordinates, ","));
        //suppliers:
        for(int i = 0; i<mm.suppliers.size(); i++) latLongHashMap.put(mm.suppliers.get(i).name, tools.toLatLong(mm.suppliers.get(i).coordinates, ","));
        return latLongHashMap;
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

    public void ElitismToggleAction(ActionEvent actionEvent) {
        //update the mainModel heuristic and play sound:
        playToggleSound();
        //update the line:
        tools.updateMainModelConfLine(confDir, 13, solveToggleElitism.isSelected() ? "1" : "0");
    }

    public void S3PLToggleAction(ActionEvent actionEvent) {
        //overwrite mainmodel.txt and play sound:
        playToggleSound();
        //change the S3PL row accordingly::
        tools.updateMainModelConfLine(confDir, 11, solveToggle3PL.isSelected() ? "0" : "1");
    }

    private void playToggleSound() {
        SingletonAppManager.getInstance().PlayButtonClickSound(6);
    }

    public void StopsToggleAction(ActionEvent actionEvent) {
        //play the sound and make updates accordingly:
        playToggleSound();
        //this might change
        boolean isEnabled = solveToggleStoppage.isSelected();
        solveStoppageTextField.setDisable(!isEnabled);
        solveStoppageSetButton.setDisable(!isEnabled);
        //if enabled::
        if(isEnabled) {
            //write the text field value into the mainmodel::
            tools.updateModelConfLine(confDir, 6, solveStoppageTextField.getText());
        } else {
            tools.updateModelConfLine(confDir, 6, "10000");
        }
    }

    public void TruncatedButtonAction(ActionEvent actionEvent) {
        //idk how to handle this, why on hell did we add this in the first place
        playButtonSound();
        //get the current selection (survivor or offspring)
        int index = getCurrentSelection();
        //if it's none, do nothing
        if(index < 0) return;
        else if(index == 1) {
            //survivor
            tools.updateMainModelConfLine(confDir, 14, getCurrentSelector());
        } else if(index == 2) {
            //offspring
            tools.updateMainModelConfLine(confDir, 15, getCurrentSelector());
        }
    }

    private String getCurrentSelector() {
        //0 if none, 1 if truncated, 2 if tournament
        if(solveToggleTruncated.isSelected()) return "1";
        else if(solveToggleTournament.isSelected()) return "2";
        return "-1";
    }

    private int getCurrentSelection() {
        //return 1 if survivor is selected, 2 if offspring, -1 if none:
        if(solveToggleSurvivor.isSelected()) return 1;
        else if(solveToggleOffspring.isSelected()) return 2;
        return -1;
    }

    public void TournamentButtonAction(ActionEvent actionEvent) {
        //lazyy, call the truncated:
        TruncatedButtonAction(new ActionEvent());
    }

    private void playButtonSound() {
        SingletonAppManager.getInstance().PlayButtonClickSound(7);
    }

    public void SurvivorButtonAction(ActionEvent actionEvent) {
        playButtonSound();
        //only read and update the selectors accordingly::
        String currentSelector = tools.readMainModelConfLine(confDir, 14);
        //update:
        updateCurrentSelector(Integer.parseInt(currentSelector));
    }

    private void updateCurrentSelector(int index) {
        solveToggleTruncated.setSelected(false);
        solveToggleTournament.setSelected(false);
        if(index == 1) {
            //select only truncated:
            solveToggleTruncated.setSelected(true);
        } else if(index == 2) {
            //select only tournament:
            solveToggleTournament.setSelected(true);
        }
    }

    private void initSolveTab() {
        //select none of the toggle-d selectors:
        solveToggleTournament.setSelected(false);
        solveToggleTruncated.setSelected(false);
        solveToggleOffspring.setSelected(false);
        solveToggleSurvivor.setSelected(false);
        //update the S3PL, Elitism and stops accordingly::
        boolean s3PLAllowed = tools.readMainModelConfLine(confDir, 11).compareTo("1") != 0;
        boolean hasElitism = tools.readMainModelConfLine(confDir, 13).compareTo("1") == 0;
        boolean hasStops = tools.readModelConfLine(confDir, 6).compareTo("10000") != 0;
        boolean isMrIllegal = tools.readMainModelConfLine(confDir, 12).compareTo("1") == 0;
        //MR stops here::::::::
        //update:
        solveToggle3PL.setSelected(s3PLAllowed);
        solveToggleElitism.setSelected(hasElitism);
        solveToggleStoppage.setSelected(hasStops);
        if(hasStops){
            solveStoppageTextField.setText(tools.readModelConfLine(confDir, 6));
        }else{
            solveStoppageTextField.setDisable(hasStops);
            solveStoppageSetButton.setDisable(hasStops);
        }
        //mr across countries:
        solveToggleMRAcross.setSelected(!isMrIllegal);
    }

    public void OffspringButtonAction(ActionEvent actionEvent) {
        playButtonSound();
        //only read and update the selectors accordingly::
        String currentSelector = tools.readMainModelConfLine(confDir, 15);
        //update:
        updateCurrentSelector(Integer.parseInt(currentSelector));
    }

    //endregion
    //region For Data Tree Table
    public enum SupplierHeaders{
        SupplierName,SupplierCode,ZipCode,Longitude,Latitude,CostName
    }
    public enum CustomerHeaders{
        CustomerName,Longitude,Latitude
    }
    public enum OrderHeaders{
        OrderCode,SupplierCode,CustomerName,ZipCode,DeliveryDate,Width,Length,Height,Stackability,Pallets,Weights,LDMRef
    }
    public enum LeadTimesHeaders{
        CustomerName,LeadTimeToCustomer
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
    private String CreateConnectedUser(String connected_device_name,String contact,String ip_address,int avaliable_processor_count,long available_free_memory){
        return CreateConnectedUser(connected_device_name, contact, ip_address, avaliable_processor_count + "", available_free_memory + "", 3);
    }

    private String CreateConnectedUser(String connected_device_name, String contact, String ip_address, String avaliable_processor_count, String available_free_memory, int tabRepeats) {
        String tabs = tools.repeatStr("\t", tabRepeats) + "/" + tools.repeatStr("\t", tabRepeats);
        return connected_device_name + tabs + contact + tabs + ip_address + tabs + avaliable_processor_count + tabs + available_free_memory;
    }

    private String CreateConnectedUserHeader() {
        return CreateConnectedUser("Connected Device Name", "Contact", "IP Address", "Avaliable Processor Count", "Available Free Memory", 2);
    }

    //endregion
    // INIT - First frame of the window
    String confDir = "conf.dat";
    final String HEU_PRESET_TMP_DIR = "HeuristicsTemporaryPreset.csv", UPDATED_MAIN_MODEL_DIR = "mainModelTemporary.txt",
            UPDATED_CONF_DIR = "temporary_conf.dat", ORIGINAL_CONF_DIR = confDir;
    ReportAction reportAction;
    util u;
    // <?import com.lynden.gmapsfx.*?>
    @Override
    public void initialize(URL location, ResourceBundle resources) {
        u = new util();
        initFileDirs(confDir);
        SingletonAppManager.getInstance().denemeModel = buildMainModel();
        reportAction = new ReportAction();
        updateReportAction();
        System.out.println("Home page initialized for the function event.");
        //initialize network
        initializeNetwork();
        //initialize solve tab:
        initSolveTab();
        //update the number of processors used in settings tab:
        updateProcessorsUsedSettings();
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
        SingletonAppManager.toggleMediaPlayer.setOnEndOfMedia(() -> SingletonAppManager.toggleMediaPlayer.stop());
        SingletonAppManager.truckMediaPlayer.setOnEndOfMedia(() -> SingletonAppManager.truckMediaPlayer.stop());
        SingletonAppManager.loginMediaPlayer.setOnEndOfMedia(() -> SingletonAppManager.loginMediaPlayer.stop());
        SingletonAppManager.sectionMediaPlayer.setOnEndOfMedia(() -> SingletonAppManager.sectionMediaPlayer.stop());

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
                Dashboard.this.updateHomePageTrucksList();
            }
        });
        //endregion
        //homepagetrucklist trigger event::
        homePageOrderList.getItems().clear();
        homePageTruckList.setOnMouseClicked(event -> {
            //call the super function, easier to do it there...
            Dashboard.this.homePageTruckListAction();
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
        settingsGMapsTextField.setText("AIzaSyAgxw8GZeD1F2qUJvuHUWfWzHGzi91eO4c");
        //
        updateConnectedUsers();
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

    private void updateProcessorsUsedSettings() {
        //build hs and read plimit:
        int pLimit = buildHs().pLimit[0];
        //update the text field:
        settingsProcessorLimitField.setText(pLimit + "");
    }

    private void updateConnectedUsers() {
        try(final DatagramSocket socket = new DatagramSocket()){
            socket.connect(InetAddress.getByName("8.8.8.8"), 10002);
            String selfIp = socket.getLocalAddress().getHostAddress();
            settingsConnectedUsers.getItems().add(new Label(CreateConnectedUserHeader()));
            settingsConnectedUsers.getItems().add(new Label(CreateConnectedUser("This Computer","-", selfIp, Runtime.getRuntime().availableProcessors(), Runtime.getRuntime().freeMemory())));
        } catch (UnknownHostException | SocketException e) {
            settingsConnectedUsers.getItems().add(new Label("\t\t\t\t\t\tNot Connected To Network"));
        }
    }

    public void initializeNetwork() {
        if(!SingletonAppManager.getInstance().isAppAGuest){
            SingletonAppManager.getInstance().networker = new Networker(System.getProperty("user.dir") + System.getProperty("file.separator") + "DataCSV");
            SingletonAppManager.getInstance().networker.startServerThread();
        }
        else {
            SingletonAppManager.getInstance().networkerClient = new NetworkerClient(System.getProperty("user.dir") + System.getProperty("file.separator") + "DataCSV", confDir);
            SingletonAppManager.getInstance().networkerClient.startWorking();
        }
    }

    private void updateReportAction() {
        long lmd = tools.getLastModifiedDate(new File(reportDir).toURI());
        //rebuild mainModel for updates:
        MainModel mm = buildMainModel();
        if(lmd > reportAction.getLastUpdated()) {
            //update the trucks if report is modified...
            //read the report:
            String[] content;
            try {
                content = readReportContent();
            } catch (Exception e) {
                //the report content is null, exit
                System.out.println("Report is empty");
                return;
            }
            //reinitialize reportAction object
            reportAction = new ReportAction();
            reportAction.lastUpdated(lmd);
            //add the trucks:
            //first the S3PL to XDCs:
            reportAction.readS3plXDC(content, mm);
            //then the mr's to xdc:
            reportAction.readMrXDC(content, mm);
            //S3PL to TR's:
            reportAction.readS3plTr(content, mm);
            //mrtr's:
            reportAction.readMrTR(content, mm);
            //clean up:
            reportAction.cleanUp();
        }
        //update the datecombobox:
        updateHomeDateComboBox();
        //update trucks:
        updateHomePageTrucksList();
    }

    private void homePageTruckListAction() {
        //if truck list is empty, do nothing
        if(homePageTruckList.getItems().isEmpty()) return;
        //else, first read the chosen date:
        Date date = readHomeDateComboBoxValueAsDate();
        //then read the name of the chosen truck:
        try {
            String truckName = getChosenTruckName();
            //take care of the names of orders in that day and truck::
            setHomePageOrderListTo(reportAction.getOrdersOfTruck(date, truckName));
            //draw the route::
            changeMap(reportAction.getCoordsOfTruck(date, truckName));
        } catch (ArrayIndexOutOfBoundsException e) {
            //sometimes this is triggered before chosing index, do nothing
        }
        //play sound:
        SingletonAppManager.PlayButtonClickSound(7);

    }

    private void setHomePageOrderListTo(String[] ordersOfTruck) {
        homePageOrderList.getItems().clear();
        //add each one:
        for(int i = 0; i<ordersOfTruck.length; i++) homePageOrderList.getItems().add(new Label(ordersOfTruck[i]));

    }

    private String getChosenTruckName() throws ArrayIndexOutOfBoundsException {
        return homePageTruckList.getItems().get(getChosenTruckIndex()).getText();
    }

    private MainModel buildMainModel() {
        return u.buildMainModel(u.readContents(confDir));
    }

    private int getChosenTruckIndex() {
        return homePageTruckList.getSelectionModel().getSelectedIndex();
    }

    private String readHomeDateComboBoxValue() {
        return homeDateComboBox.getValue().getText();
    }

    private String[] readReportContent() {
        return u.readContents(reportDir).split("\n");
    }

    private void updateHomePageTrucksList() {
        homePageTruckList.getItems().clear();
        homePageTruckList.getSelectionModel().clearSelection();
        homePageOrderList.getItems().clear();
        homePageOrderList.getSelectionModel().clearSelection();
        Date date;
        try {
            date = readHomeDateComboBoxValueAsDate();
        } catch (NullPointerException e) {
            //date isn't picked, return..
            return;
        }
        for(int i = 0; i<reportAction.getTrucksCount(date); i++) homePageTruckList.getItems().add(new Label(reportAction.getNameOfTruck(date, i)));
    }

    private Date readHomeDateComboBoxValueAsDate() {
        return tools.strDate(readHomeDateComboBoxValue());
    }

    private boolean checkIfHeaderReport(String line) {
        return tools.strDate(line.split(",")[6]).after(new Date(200));
    }

    private void updateHomeDateComboBox() {
        //clear:
        homeDateComboBox.getSelectionModel().clearSelection();
        homeDateComboBox.getItems().clear();
        //read the report to get dates:
        HashSet<String> dates = new HashSet<>();
        String[] lines;
        try {
            lines = readReportContent();
        } catch (Exception e) {
            //report content null, do nothing
            return;
        }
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

    private void saveCurrentHeuristicParameters() {
        //CALL THIS FROM A SAVE ACTION OR STUFF
        //if this method is never called, run the algorithm with the optimized parameters
        //to do so, create a separate confdir that will include the algorithm parameters on the interface
        //write the current preset into the file:
        //build it:
        HeuristicsConfiguration hs = buildHs();
        //update its directory:
        hs.updateDir(HEU_PRESET_TMP_DIR);
        //update its parameters:
        writeIntoHeuristics(hs);
        //write the modified hs:
        hs.writeToFile();
        //read the mainModeldir:
        String mainModelDir = u.readContents(confDir);
        //read the mainmodel.txt:
        String[] mainModelContents = u.readContents(mainModelDir).split("\n");
        //update the heuristicConf row:
        mainModelContents[9] = HEU_PRESET_TMP_DIR;
        //write it to the updatedMainModel.txt:
        u.writeToFile(UPDATED_MAIN_MODEL_DIR, mainModelContents);
        //write the updated confDir and update the confDir::
        u.writeToFile(UPDATED_CONF_DIR, UPDATED_MAIN_MODEL_DIR);
        confDir = UPDATED_CONF_DIR;
    }

    private void revertConfDirChanges() {
        confDir = ORIGINAL_CONF_DIR;
        //remove the unnecessary files:
        tools.removeFileFromDataCSV(UPDATED_MAIN_MODEL_DIR);
        tools.removeFileFromDataCSV(UPDATED_CONF_DIR);
    }

    private void writeIntoHeuristics(HeuristicsConfiguration hs) {
        //write the parameters currently on the solve tab into the hs tab:
        hs.co[0] = solvePresetSliderCrossover.getValue();
        hs.mut[0] = solvePresetSliderMutation.getValue();
        hs.pop[0] = (int)solvePresetSliderPopulation.getValue();
        hs.iter[0] = (int)solvePresetSliderIterationLimit.getValue();
        hs.msMax[0] = (int)solvePresetSliderRuntimeLimit.getValue()*10000;
        hs.co[3] = solvePresetSliderCrossoverSC.getValue();
        hs.mut[3] = solvePresetSliderMutationSC.getValue();
        hs.pop[3] = (int)solvePresetSliderPopulationSC.getValue();
        hs.iter[3] = (int)solvePresetSliderIterationLimitSC.getValue();
        hs.msMax[3] = (int)solvePresetSliderRuntimeLimitSC.getValue()*10000;
        hs.co[4] = hs.co[3];
        hs.mut[4] = hs.mut[3];
        hs.pop[4] = hs.pop[3];
        hs.iter[4] = hs.iter[3];
        hs.msMax[4] = hs.msMax[3];
        hs.co[1] = solvePresetSliderCrossoverMR.getValue();
        hs.mut[1] = solvePresetSliderMutationMR.getValue();
        hs.pop[1] = (int)solvePresetSliderPopulationMR.getValue();
        hs.iter[1] = (int)solvePresetSliderIterationLimitMR.getValue();
        hs.msMax[1] = (int)solvePresetSliderRuntimeLimitMR.getValue()*10000;
        hs.co[2] = hs.co[1];
        hs.mut[2] = hs.mut[1];
        hs.pop[2] = hs.pop[1];
        hs.iter[2] = hs.iter[1];
        hs.msMax[2] = hs.msMax[1];
        //<hide the pain harold>
    }

    private int readCurrentProcessorsUsed() {
        //read config, return the plimit:
        return buildHs().pLimit[0];
    }

    private void updateProcessorsToBeUsed(int limit) {
        //read heuConfig from file, change pLimit, rewrite it:
        HeuristicsConfiguration hs = buildHs();
        hs.pLimit[0] = limit;
        hs.writeToFile();
    }

    private HeuristicsConfiguration buildHs() {
        return buildMainModel().heuConfig.clone();
    }

    //region ----------------------------------------Upper Button Triggers-----------------------------------------------
    // Home page button procedure
    @FXML
    public void HomePageButtonAction(ActionEvent event){
        System.out.println("Home pressed");
        utilCall.paneSwitchFocus(1);
        SingletonAppManager.PlayButtonClickSound(0);
        updateReportAction();
    }

    // Excel reading procedure for the application on ExcelRead button event
    @FXML
    private void DataPageButtonAction(ActionEvent event) {
        System.out.println("Data pressed");
        utilCall.paneSwitchFocus(2);
        //
        SingletonAppManager.PlayButtonClickSound(1);
        try {
            DataReadSuppliersCSV(false);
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
        DataReadSuppliersCSV(true);
    }

    private void DataReadSuppliersCSV(boolean playSound) throws IOException {
        if(playSound) playDataFileButtonSound();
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
            dataSpreadsheet.getColumns().get(5).setPrefWidth(150);
            // Close methods
            in.close();
            records.close();
        }
    }

    private void playDataFileButtonSound() {
        SingletonAppManager.getInstance().PlayButtonClickSound(8);
    }

    // Customers CSV Read Trigger - Left Side Button Event
    @FXML
    private void DataReadCustomersCSV() throws IOException {
        playDataFileButtonSound();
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
        playDataFileButtonSound();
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
        playDataFileButtonSound();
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
            dataSpreadsheet.getColumns().get(1).setPrefWidth(220);
            // Close methods
            in.close();
            records.close();
        }
    }
    // Costs CSV Read Trigger - Left Side Button Event
    @FXML
    private void DataReadCostsCSV() throws IOException {
        playDataFileButtonSound();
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
        playDataFileButtonSound();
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
        playDataFileButtonSound();
        if(SingletonAppManager.dataCSVIndex!=6){
            SingletonAppManager.dataCSVIndex = 6;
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
    }
    @FXML
    private void DataLeadtimeAnalysis(){
        playDataFileButtonSound();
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
        playSubButtonSound();
        try {
            SingletonAppManager.getInstance().LoadHeuristicPreset(solvePresetList.getSelectionModel().getSelectedIndex(),
                    solvePresetSliderCrossover,
                    solvePresetSliderMutation,
                    solvePresetSliderPopulation,
                    solvePresetSliderIterationLimit,
                    solvePresetSliderRuntimeLimit);
            SingletonAppManager.getInstance().LoadHeuristicPreset(solvePresetList.getSelectionModel().getSelectedIndex(),
                    solvePresetSliderCrossoverMR,
                    solvePresetSliderMutationMR,
                    solvePresetSliderPopulationMR,
                    solvePresetSliderIterationLimitMR,
                    solvePresetSliderRuntimeLimitMR);
            SingletonAppManager.getInstance().LoadHeuristicPreset(solvePresetList.getSelectionModel().getSelectedIndex(),
                    solvePresetSliderCrossoverSC,
                    solvePresetSliderMutationSC,
                    solvePresetSliderPopulationSC,
                    solvePresetSliderIterationLimitSC,
                    solvePresetSliderRuntimeLimitSC);
            System.out.println("Triggered preset is "+solvePresetList.getSelectionModel().getSelectedIndex());
        } catch (IOException e) {
            e.printStackTrace();
        }
        saveCurrentHeuristicParameters();
    }

    private void playSubButtonSound() {
        SingletonAppManager.getInstance().PlayButtonClickSound(7);
    }

    @FXML
    private void HyperParameterOptimization(){
        System.out.println("Hyper parameter optimization is called. Currently empty.");

    }
    @FXML
    private void SolveHeuristicRun(){
        System.out.println("Heuristic run button is pressed. Solve Heuristic Run method called.");
        SingletonAppManager.getInstance().PlayButtonClickSound(9);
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
        SingletonAppManager.getInstance().executorService.submit(new Runnable() {
            @Override
            public void run() {
                try { //"16/07/2018" "12/04/2019"
                    System.out.println(solveDatePicker.getValue().format(dateFormatter)); // Burdaki value pass ediliyo, normalde çalışıo :)
                    DSSmain.mainV2(new String[]{confDir,solveDatePicker.getValue().format(dateFormatter),reportDir});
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
        //Kinda fucked up here with tries and catches, but was worth it, no more exception messages fam
        System.out.println("Heuristic stop button is pressed. Solve Heuristic Stop method called");
        int execSize = SingletonAppManager.getInstance().appThreadList.size();
        if (SingletonAppManager.getInstance().appThreadList !=null){
            try {
                for (ExecutorService exec: SingletonAppManager.getInstance().appThreadList) {
                    try {
                        exec.shutdownNow();
                    }catch (Exception e){
                        //why are we still here
                    }
                }
            } catch (Exception e){
                //just to suffer
            }
            try {
                for (ExecutorService exec: SingletonAppManager.getInstance().appThreadList) {
                    try {
                        exec.awaitTermination(1, TimeUnit.SECONDS);
                    }catch (Exception e){
                        //Every night, I can feel my leg... and my arm... even my fingers
                    }
                }
            } catch (Exception e){
                //The body I've lost... the comrades I've lost...
            }
        }
        try {
            Thread.sleep(execSize*10);
        }catch (Exception e){
            //won't stop hurting...It's like they're all still there. You feel it, too, don't you?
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
        String header = new Action().getHeader(",");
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
                    if (header.contains(gridRows.get(i).get(j).getText())){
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
    // Solve allowing MR across countries toggle action
    @FXML
    private void SolveMRToggle(ActionEvent event){
        boolean isIllegal = !solveToggleMRAcross.isSelected();
        tools.updateMainModelConfLine(confDir, 12, isIllegal ? "1" : "0");
    }
    // Refresh the current GMapsKey and current world map
    @FXML
    private void RefreshGMapsKey(ActionEvent event){
        homeWorldMap.setKey(settingsGMapsTextField.getText());
        mapInitialized();
        System.out.println("Current gmaps key : " + settingsGMapsTextField.getText());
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
    //
    @FXML
    private void SolveStoppageButtonAction(ActionEvent event){
        System.out.println("Stoppage set");
        try{
            tools.updateModelConfLine(confDir, 6, Integer.parseInt(solveStoppageTextField.getText())+"");
        }catch (Exception e){
            System.out.println("Input is invalid.");
        }
    }
    // Processor Limit Set in Settings
    @FXML
    private void ProcessorLimitSet(ActionEvent event){
        System.out.println("Processor Limit set call.");
        //todo: numeric input check & validate and whether the input limit is available in the current device that will run
        int pLimit;
        try {
            pLimit = Integer.parseInt(settingsProcessorLimitField.getText());
        } catch(NumberFormatException e) {
            settingsProcessorLimitField.setText("Not valid.");
            return;
        } catch(NullPointerException e) {
            settingsProcessorLimitField.setText("Null");
            return;
        }
        // Only got here if we didn't return false -  todo: assign the max processor limit on model
        //update
        updateProcessorsToBeUsed(pLimit);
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
