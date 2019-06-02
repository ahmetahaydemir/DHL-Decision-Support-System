import com.jfoenix.controls.*;
import com.lynden.gmapsfx.GoogleMapView;
import com.lynden.gmapsfx.javascript.object.LatLong;
import javafx.scene.chart.AreaChart;
import javafx.scene.chart.NumberAxis;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Text;
import org.controlsfx.control.WorldMapView;
import org.controlsfx.control.spreadsheet.*;

import java.time.LocalTime;
import java.util.Iterator;
import java.util.Map;

class UtilityFunctions {
    // Main Pane Containers
    VBox currentVBOX;
    // Top Elements
    JFXButton home,data,solve,analyze,report,settings;
    // Home Page
    GoogleMapView worldMapView;
    Text homePageTruckText,homePageOrderText;
    JFXComboBox<Label> labelJFXComboBox;
    JFXListView<Label> homePageTruckList,homePageOrderList;
    // Data Page
    JFXButton readSuppliersButton,readCustomersButton,readOrdersButton,readLeadTimesButton,
            readCostsButton,readCrossDocksButton,readModelConfigButton,dataLeadtimeAnalysisButton;
    SpreadsheetView spreadsheetView;
    JFXCheckBox overwriteExcelButton;
    // Solve Page
    GridPane solvePane;
    JFXListView<Label> solvePresetList;
    Text solvePresetText;
    JFXButton solveHyperParameterButton,solveRunButton,solveStopButton;
    // Analyze Page
    AreaChart areaChartAnalyze;
    // Report Page
    SpreadsheetView reportResultSpreadsheet;
    JFXButton reportClearButton,reportExportButton;
    // Settings Page
    GridPane settingsPane;
    JFXTimePicker jfxTimePicker;
    JFXDatePicker jfxDatePicker;
    JFXColorPicker jfxColorPicker;
    JFXComboBox<Label> dashboardLanguageBox;
    //-----------------------------------------------------------------
    // Last present page index cache
    private int lastFocusOn=0;
    //region THEME FUNCTIONS
    // RGB to Hex
    String toRGBCode(Color color)
    {
        return String.format( "#%02X%02X%02X",
                (int)( color.getRed() * 255 ),
                (int)( color.getGreen() * 255 ),
                (int)( color.getBlue() * 255 ) );
    }
    // Clamp double to [0,1]
    double ensureRange01(double value) {
        return Math.min(Math.max(value, (double) 0), (double) 1);
    }
    //endregion
    //region FOCUS FUNCTIONS
    void paneSwitchFocus(int focusOn){
        // Button opacity indication for the user
        home.setOpacity(0.45);
        data.setOpacity(0.45);
        solve.setOpacity(0.45);
        analyze.setOpacity(0.45);
        report.setOpacity(0.45);
        settings.setOpacity(0.45);
        home.setTextFill(Color.BLACK);
        data.setTextFill(Color.BLACK);
        solve.setTextFill(Color.BLACK);
        analyze.setTextFill(Color.BLACK);
        report.setTextFill(Color.BLACK);
        settings.setTextFill(Color.BLACK);
        if (lastFocusOn!=0) {
            switch (lastFocusOn){
                case 1: DeFocusHomePage(); break;
                case 2: DeFocusDataPage(); break;
                case 3: DeFocusSolvePage(); break;
                case 4: DeFocusAnalyzePage(); break;
                case 5: DeFocusReportPage(); break;
                case 6: DeFocusSettingsPage(); break;
                default:
                    System.out.println("Wrong focus on index on pane switch focus function: "+lastFocusOn);
            }
        }
        switch (focusOn){
            case 1: home.setOpacity(1); home.setTextFill(Color.WHITE); FocusHomePage(); lastFocusOn=focusOn; break;
            case 2: data.setOpacity(1); data.setTextFill(Color.WHITE); FocusDataPage(); lastFocusOn=focusOn; break;
            case 3: solve.setOpacity(1); solve.setTextFill(Color.WHITE); FocusSolvePage(); lastFocusOn=focusOn;  break;
            case 4: analyze.setOpacity(1); analyze.setTextFill(Color.WHITE); FocusAnalyzePage(); lastFocusOn=focusOn; break;
            case 5: report.setOpacity(1); report.setTextFill(Color.WHITE); FocusReportPage(); lastFocusOn=focusOn; break;
            case 6: settings.setOpacity(1); settings.setTextFill(Color.WHITE); FocusSettingsPage(); lastFocusOn=focusOn; break;
            default:
                System.out.println("Wrong focus on index on pane switch focus function: "+focusOn);
        }
        // If it is a guest entrance then prevent the entrance to the specific tabs
        if (SingletonAppManager.getInstance().isAppAGuest) {
            solve.setOpacity(0.15);
            solve.setDisable(true);
            data.setOpacity(0.15);
            data.setDisable(true);
        }
    }
    // De-focus Page Functions
        //region De Focus
        private void DeFocusHomePage(){
            homePageOrderList.setDisable(true);
            homePageOrderList.setOpacity(0);
            homePageTruckList.setDisable(true);
            homePageTruckList.setOpacity(0);
            worldMapView.setDisable(true);
            worldMapView.setOpacity(0);
            homePageOrderText.setDisable(true);
            homePageOrderText.setOpacity(0);
            homePageTruckText.setDisable(true);
            homePageTruckText.setOpacity(0);
            labelJFXComboBox.setDisable(true);
            labelJFXComboBox.setOpacity(0);
        }
        private void DeFocusDataPage(){
            readSuppliersButton.setDisable(true);
            readSuppliersButton.setOpacity(0);
            readCustomersButton.setDisable(true);
            readCustomersButton.setOpacity(0);
            readOrdersButton.setDisable(true);
            readOrdersButton.setOpacity(0);
            readLeadTimesButton.setDisable(true);
            readLeadTimesButton.setOpacity(0);
            readCostsButton.setDisable(true);
            readCostsButton.setOpacity(0);
            readCrossDocksButton.setDisable(true);
            readCrossDocksButton.setOpacity(0);
            readModelConfigButton.setDisable(true);
            readModelConfigButton.setOpacity(0);
            dataLeadtimeAnalysisButton.setDisable(true);
            dataLeadtimeAnalysisButton.setOpacity(0);
            spreadsheetView.setDisable(true);
            spreadsheetView.setOpacity(0);
            overwriteExcelButton.setDisable(true);
            overwriteExcelButton.setOpacity(0);
        }
        private void DeFocusSolvePage(){
            solvePane.setDisable(true);
            solvePane.setOpacity(0);
            solvePresetText.setDisable(true);
            solvePresetText.setOpacity(0);
            solvePresetList.setDisable(true);
            solvePresetList.setOpacity(0);
            solveHyperParameterButton.setDisable(true);
            solveHyperParameterButton.setOpacity(0);
            solveRunButton.setDisable(true);
            solveRunButton.setOpacity(0);
            solveStopButton.setDisable(true);
            solveStopButton.setOpacity(0);
        }
        private void DeFocusAnalyzePage(){
            areaChartAnalyze.setDisable(true);
            areaChartAnalyze.setOpacity(0);
            currentVBOX.setPrefWidth(200);
        }
        private void DeFocusReportPage(){
            reportResultSpreadsheet.setOpacity(0);
            reportResultSpreadsheet.setDisable(true);
            //
            reportClearButton.setOpacity(0);
            reportClearButton.setDisable(true);
            //
            reportExportButton.setOpacity(0);
            reportExportButton.setDisable(true);
        }
        private void DeFocusSettingsPage(){
            settingsPane.setDisable(true);
            settingsPane.setOpacity(0);
            dashboardLanguageBox.setDisable(true);
            dashboardLanguageBox.setOpacity(0);
        }
        //endregion
    // Focus Page Functions
        //region Focus
        private void FocusHomePage(){
            homePageOrderList.setDisable(false);
            homePageOrderList.setOpacity(1);
            homePageTruckList.setDisable(false);
            homePageTruckList.setOpacity(1);
            worldMapView.setDisable(false);
            worldMapView.setOpacity(1);
            homePageOrderText.setDisable(false);
            homePageOrderText.setOpacity(1);
            homePageTruckText.setDisable(false);
            homePageTruckText.setOpacity(1);
            labelJFXComboBox.setDisable(false);
            labelJFXComboBox.setOpacity(1);
        }
        private void FocusDataPage(){
            readSuppliersButton.setDisable(false);
            readSuppliersButton.setOpacity(1);
            readCustomersButton.setDisable(false);
            readCustomersButton.setOpacity(1);
            readOrdersButton.setDisable(false);
            readOrdersButton.setOpacity(1);
            readLeadTimesButton.setDisable(false);
            readLeadTimesButton.setOpacity(1);
            readCostsButton.setDisable(false);
            readCostsButton.setOpacity(1);
            readCrossDocksButton.setDisable(false);
            readCrossDocksButton.setOpacity(1);
            readModelConfigButton.setDisable(false);
            readModelConfigButton.setOpacity(1);
            dataLeadtimeAnalysisButton.setDisable(false);
            dataLeadtimeAnalysisButton.setOpacity(1);
            spreadsheetView.setDisable(false);
            spreadsheetView.setOpacity(1);
            overwriteExcelButton.setDisable(false);
            overwriteExcelButton.setOpacity(1);
        }
        private void FocusSolvePage(){
            solvePane.setDisable(false);
            solvePane.setOpacity(1);
            solvePresetText.setDisable(false);
            solvePresetText.setOpacity(1);
            solvePresetList.setDisable(false);
            solvePresetList.setOpacity(1);
            solveHyperParameterButton.setDisable(false);
            solveHyperParameterButton.setOpacity(1);
            solveRunButton.setDisable(false);
            solveRunButton.setOpacity(1);
            solveStopButton.setDisable(false);
            solveStopButton.setOpacity(1);
        }
        private void FocusAnalyzePage(){
            areaChartAnalyze.setDisable(false);
            areaChartAnalyze.setOpacity(1);
            currentVBOX.setPrefWidth(0);
        }
        private void FocusReportPage(){
            reportResultSpreadsheet.setOpacity(1);
            reportResultSpreadsheet.setDisable(false);
            //
            reportClearButton.setOpacity(1);
            reportClearButton.setDisable(false);
            //
            reportExportButton.setOpacity(1);
            reportExportButton.setDisable(false);
        }
        private void FocusSettingsPage(){
            settingsPane.setDisable(false);
            settingsPane.setOpacity(1);
            dashboardLanguageBox.setDisable(false);
            dashboardLanguageBox.setOpacity(1);
        }
        //endregion
    //endregion
    //region TIME & DATE
    void SetCurrentDateAndTime(){
        java.time.LocalDate localDate = java.time.LocalDate.of(org.joda.time.LocalDate.now().getYear(),
                org.joda.time.LocalDate.now().getMonthOfYear(),
                org.joda.time.LocalDate.now().getDayOfMonth());
        LocalTime localTime = LocalTime.of(org.joda.time.LocalTime.now().getHourOfDay(),
                org.joda.time.LocalTime.now().getMinuteOfHour(),
                org.joda.time.LocalTime.now().getSecondOfMinute());
        jfxDatePicker.setValue(localDate);
        jfxTimePicker.setValue(localTime);
    }
    //endregion
    //region WorldMapView Related
    void SetWorldMapLocationView(WorldMapView worldMapView){
        Image markerCustomerImage = new Image("mapMarkerUser.png");
        Image markerImage = new Image("mapMarkerRegion.png");
        Image markerCrossDockImage = new Image("mapMarkerWarehouse.png");
        worldMapView.setLocationViewFactory(locations->{
            if (locations.getName().equals("Cross-Dock")) {
                ImageView crossDockMarkerView = new ImageView(markerCrossDockImage);
                crossDockMarkerView.setFitWidth(5);
                crossDockMarkerView.setPreserveRatio(true);
                crossDockMarkerView.setSmooth(true);
                crossDockMarkerView.setCache(true);
                crossDockMarkerView.setTranslateX(-2);
                crossDockMarkerView.setTranslateY(-2);
                crossDockMarkerView.setOnMouseClicked(eventClick -> {
                    Alert alert = new Alert(Alert.AlertType.INFORMATION);
                    alert.setTitle("World Map Info");
                    alert.setHeaderText("DHL Cross-Dock: Italy");
                    alert.setContentText("This is the cross dock for the suppliers that are located in Italy.");
                    alert.show();
                });
                return crossDockMarkerView;
            } else if (locations.getName().equals("TT-Storage")) {
                ImageView customerMarkerView = new ImageView(markerCustomerImage);
                customerMarkerView.setFitWidth(5);
                customerMarkerView.setPreserveRatio(true);
                customerMarkerView.setSmooth(true);
                customerMarkerView.setCache(true);
                customerMarkerView.setTranslateX(-2);
                customerMarkerView.setTranslateY(-2);
                customerMarkerView.setOnMouseClicked(eventClick -> {
                    Alert alert = new Alert(Alert.AlertType.INFORMATION);
                    alert.setTitle("World Map Info");
                    alert.setHeaderText("TT Destination: Turkey");
                    alert.setContentText("Final destination for the trucks. This storage is where the supplier parts are carried.");
                    alert.show();
                });
                return customerMarkerView;
            } else {
                ImageView markerView = new ImageView(markerImage);
                markerView.setFitWidth(2.5);
                markerView.setPreserveRatio(true);
                markerView.setSmooth(true);
                markerView.setCache(true);
                markerView.setTranslateY(-0.1);
                markerView.setTranslateX(-1.8);
                markerView.setCache(true);
                markerView.getStyleClass().add("worldmapMarker");
                Tooltip tooltip = new Tooltip();
                markerView.setOnMouseEntered(mouseEvent -> tooltip.setText(locations.getName()));
                Tooltip.install(markerView, tooltip);
                return markerView;
            }
        });
    }
    void SetWorldMapCountryView(WorldMapView worldMapView){
        Tooltip tooltip = new Tooltip();
        worldMapView.setCountryViewFactory(countries->{
            WorldMapView.CountryView view = new WorldMapView.CountryView(countries);
            view.getStyleClass().add("country" + ((countries.ordinal() % 8) + 1));
            view.setOnMouseEntered(mouseEvent -> tooltip.setText(countries.getLocale().getDisplayName()));
            Tooltip.install(view, tooltip);
            return view;
        });
    }
    //endregion
    //region Data Spreadsheet
    void AddSpreadsheetPickers(SpreadsheetView spreadsheetView){
        Picker colPicker = new Picker("picker-label-col") {
            @Override
            public void onClick() {
                System.out.println("Freeze");
            }
        };
        colPicker.getStyleClass().add("col");
        //
        for (int i = 0; i < spreadsheetView.getGrid().getColumnCount(); i++) {
            spreadsheetView.getColumnPickers().put(i,colPicker);
        }
    }
    void ClearSpreadsheetPicker(SpreadsheetView spreadsheetView){
        //
        Iterator it = spreadsheetView.getColumnPickers().entrySet().iterator();
        while (it.hasNext())
        {
            Map.Entry item = (Map.Entry) it.next();
            it.remove();
        }
    }
    //endregion
    //region Analyze Graph Utilities
    private double yAxisUpper, yAxisLower, yAxisAverage = 0, yAxisSum = 0, yAxisMax = 0, yAxisMin = Double.MAX_VALUE;
    void RegulateGraphLimits(NumberAxis yAxis, double currentValue, int currentIndex){
        yAxisSum += currentValue;   // Cumulative sum
        yAxisAverage = yAxisSum / currentIndex; // Overall average of the graph nodes
        if (yAxisMax<currentValue) {    // Keep track of the max value
            yAxisMax = currentValue;
        }
        if (yAxisMin > currentValue){
            yAxisMin = currentValue;
        }
        yAxisUpper = yAxisAverage * 1.2;
        yAxisLower = yAxisAverage * 0.8;
        // Encapsulate the maximum value on the y axis
        if (yAxisUpper < yAxisMax) {
            yAxisUpper = yAxisMax * 1.2;
        }
        if (yAxisLower > yAxisMin){
            yAxisLower = yAxisMin * 0.8;
        }
        // Round the bounds to proper values
        yAxis.setLowerBound(yAxisLower - yAxisLower % 500);
        yAxis.setUpperBound(yAxisUpper - yAxisUpper % 500);
        yAxis.setTickUnit(500);
    }
    public void ResetGraphParams(){
        yAxisUpper=0;
        yAxisLower=0;
        yAxisAverage = 0;
        yAxisSum = 0;
        yAxisMax = 0;
        yAxisMin = Double.MAX_VALUE;
    }
    //endregion
    //region Path Factory

    //endregion
}
