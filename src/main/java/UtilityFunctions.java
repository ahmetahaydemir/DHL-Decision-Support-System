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
//    void SetSupplierLocations(WorldMapView worldMapView){
//        worldMapView.getLocations().add(new WorldMapView.Location("TT-Storage",39.9565776,32.7433907));
//        worldMapView.getLocations().add(new WorldMapView.Location("TT-Storage",40.807473,30.3631119));
//        worldMapView.getLocations().add(new WorldMapView.Location("Cross-Dock",45.47,9.5));
//        worldMapView.getLocations().addAll(
//                new WorldMapView.Location("ZC-400377: ALCAR INDUSTRIE S.R.L.",40.38095,18.11858),
//                new WorldMapView.Location("ZC-400294: ANSA TECH SRL A S.U.",44.647128,10.9252269),
//                new WorldMapView.Location("ZC-400083: ARIES S.r.l.",43.33358,12.32435),
//                new WorldMapView.Location("ZC-400089: ATHENA SPA",45.5454787,11.5354214),
//                new WorldMapView.Location("ZC-400647: ATTI SPA",44.62545,11.41826),
//                new WorldMapView.Location("ZC-400116: BBC",44.76764,10.90981),
//                new WorldMapView.Location("ZC-400659: BKT EUROPE SRL",45.46528,9.20588),
//                new WorldMapView.Location("ZC-400649: BORELLI TRANSMISSION COMPONENTS SRL",44.17805,10.98689),
//                new WorldMapView.Location("ZC-400118: BRIDGEPORT S.R.L.",45.6982642,9.6772698),
//                new WorldMapView.Location("ZC-400140: BRIGONI SPA",44.975201,7.72157),
//                new WorldMapView.Location("ZC-400078: C.M.S. SpA",40.9128397,14.7871004),
//                new WorldMapView.Location("ZC-400088: C.O.B.O. SpA",45.1564168,10.7913751),
//                new WorldMapView.Location("ZC-400057: CABI OFFICINA MECCANICA S.R.L.",45.070312,7.6868565),
//                new WorldMapView.Location("ZC-400700: CAM S.R.L.",44.9752,7.72157),
//                new WorldMapView.Location("ZC-400316: CARPENFER SPA",44.6989932,10.6296859),
//                new WorldMapView.Location("ZC-400325: CBM S.p.A.",44.647128,10.9252269),
//                new WorldMapView.Location("ZC-400687: CEC SRL",44.51218,11.12475),
//                new WorldMapView.Location("ZC-400579: CELLINO S.R.L.",44.96536,7.64701),
//                new WorldMapView.Location("ZC-400428: CNH INDUSTRIAL ITALIA SpA (wmf)",44.9007728,8.2064208),
//                new WorldMapView.Location("ZC-DP90000030: CNH Italia S.p.A",44.647128,10.9252269),
//                new WorldMapView.Location("ZC-DP90000012: CNH Italia S.p.A. - Jesi Plant",43.6158299,13.518915),
//                new WorldMapView.Location("ZC-DP90000029: CNHI FPT (FPT INDUSTRIAL)",45.09503,7.73033),
//                new WorldMapView.Location("ZC-400383: CORNAGLIA SPA DIVISIONE COR-TUBI",44.9007728,8.2064208),
//                new WorldMapView.Location("ZC-400338: CORNAGLIA-OFFICINE METALLURGICHE G.",45.070312,7.6868565),
//                new WorldMapView.Location("ZC-400092: CORONA",45.070312,7.6868565),
//                new WorldMapView.Location("ZC-400274: DAYCO EUROPE SRL",45.070312,7.6868565),
//                new WorldMapView.Location("ZC-400033: DEMM SRL",44.494887,11.3426163),
//                new WorldMapView.Location("ZC-400314: DENSO MARSTON LTD",44.94905,7.84847),
//                new WorldMapView.Location("ZC-400022: DIDIMO ZANETTI SPA",44.494887,11.3426163),
//                new WorldMapView.Location("ZC-400323: Dipizeta SRL",44.647128,10.9252269),
//                new WorldMapView.Location("ZC-400422: Donaldson Italy srl",45.1564168,10.7913751),
//                new WorldMapView.Location("ZC-400423: ELRINGKLINGER ITALIA SRL",45.14849,7.75419),
//                new WorldMapView.Location("ZC-400076: ERRECINQUE S.R.L.",45.15,7.72),
//                new WorldMapView.Location("ZC-400062: EXIDE TECHNOLOGIES SRL",45.6982642,9.6772698),
//                new WorldMapView.Location("ZC-400032: F.M.D.I. S.R.L",45.4064349,11.8767611),
//                new WorldMapView.Location("ZC-400331: FASTER SPA",45.1404206,10.0325503),
//                new WorldMapView.Location("ZC-400039: FEDERAL MOGUL ITALY S.R.L.",45.070312,7.6868565),
//                new WorldMapView.Location("ZC-400027: FLT & METALS S.R.L.",45.7992814,9.092748),
//                new WorldMapView.Location("ZC-400043: FOR S.p.A.",44.8381237,11.619787),
//                new WorldMapView.Location("ZC-400654: FONDERIA CORRA SPA",45.67311,11.51065),
//                new WorldMapView.Location("ZC-400054: FREUDENBERG SEAL?ING TECHNOLOGIES",45.070312,7.6868565),
//                new WorldMapView.Location("ZC-400085: GGB ITALY SRL",45.070312,7.6868565),
//                new WorldMapView.Location("ZC-400019: GKN DRIVELINE BRUNECK AG",46.4982953,11.3547582),
//                new WorldMapView.Location("ZC-400074: GRANDINETTI S.R.L.",45.070312,7.6868565),
//                new WorldMapView.Location("ZC-400079: GRAZIOLI ANGELO & F.lli   S.r.l.",45.6982642,9.6772698),
//                new WorldMapView.Location("ZC-400589: GSI",45.704633,9.740463),
//                new WorldMapView.Location("ZC-400090: I.S.B.  s.r.l.",44.647128,10.9252269),
//                new WorldMapView.Location("ZC-400324: KLEVERS ITALIANA S.R.L.",40.8517746,14.2681244),
//                new WorldMapView.Location("ZC-400535: LODI SPA",44.870299,10.840557),
//                new WorldMapView.Location("ZC-400709: LPR SRL",45.05765,9.6064),
//                new WorldMapView.Location("ZC-400021: MAGNETI MARELLI - EXHAUST SYSTEMS",45.070312,7.6868565),
//                new WorldMapView.Location("ZC-400070: MARTINPLAST S.P.A.",44.8251,8.00384),
//                new WorldMapView.Location("ZC-400550: MARVAL s.r.l.",45.38,7.71),
//                new WorldMapView.Location("ZC-400276: MECCANICA ARCHETTI S.R.L.",45.5415526,10.2118019),
//                new WorldMapView.Location("ZC-400040: METALCASTELLO",44.494887,11.3426163),
//                new WorldMapView.Location("ZC-400061: MITA OLEODINAMICA SPA",45.4383842,10.9916215),
//                new WorldMapView.Location("ZC-400068: MONDIAL",45.4654219,9.1859243),
//                new WorldMapView.Location("ZC-400266: MTA SpA",45.1404206,10.0325503),
//                new WorldMapView.Location("ZC-400218: NTET S.P.A",37.562836,14.980284),
//                new WorldMapView.Location("ZC-400127: NUOVA SIMPLAST DI LORENZIN",44.3844766,7.5426711),
//                new WorldMapView.Location("ZC-400094: O.M.G. S.r.l. OFFICINE MECCANICHE",45.070312,7.6868565),
//                new WorldMapView.Location("ZC-400008: OERLIKON GRAZIANO SPA",45.0607417,7.5287543),
//                new WorldMapView.Location("ZC-400330: OFFICINE VICA S.p.A.",45.070312,7.6868565),
//                new WorldMapView.Location("ZC-400098: OFFICINE VITTORIO VILLA S.P.A.",45.6982642,9.6772698),
//                new WorldMapView.Location("ZC-400015: OGNIBENE SPA",44.6989932,10.6296859),
//                new WorldMapView.Location("ZC-400309: OLMER SRL",45.59,10.06),
//                new WorldMapView.Location("ZC-400335: OMG DI MESSIERI ODOARDO AND C.S.P.A",44.647128,10.9252269),
//                new WorldMapView.Location("ZC-400329: OMR S.p.A.",45.5415526,10.2118019),
//                new WorldMapView.Location("ZC-400282: OTS GROUP SCRL",44.647128,10.9252269),
//                new WorldMapView.Location("ZC-400313: OVERMEK S.R.L.",43.1107168,12.3908279),
//                new WorldMapView.Location("ZC-400023: PERARDI E GRESINO",45.070312,7.6868565),
//                new WorldMapView.Location("ZC-400069: PIROVANO F.LLI SPA",46.1822636,9.8569819),
//                new WorldMapView.Location("ZC-400229: RIGHI VILIAM",44.74123,11.03097),
//                new WorldMapView.Location("ZC-400053: ROSATI SRL",45.070312,7.6868565),
//                new WorldMapView.Location("ZC-400115: S.A.R.A. ING. SANDRO BENUSSI S.R.L.",45.5415526,10.2118019),
//                new WorldMapView.Location("ZC-400231: SAFIM SPA",44.657523,10.885039),
//                new WorldMapView.Location("ZC-400036: SAG TUBI SpA",44.82939,10.71),
//                new WorldMapView.Location("ZC-400279: SALAMI",44.64812,10.83684),
//                new WorldMapView.Location("ZC-400306: SERIGRAFIA 76",44.6989932,10.6296859),
//                new WorldMapView.Location("ZC-400333: SEWS - CABIND SPA",45.070312,7.6868565),
//                new WorldMapView.Location("ZC-400051: SK WELLMAN",45.5415526,10.2118019),
//                new WorldMapView.Location("ZC-400012: SKF INDUSTRIAL DIVISION",45.070312,7.6868565),
//                new WorldMapView.Location("ZC-400097: SPM S.P.A",45.8205989,8.8250576),
//                new WorldMapView.Location("ZC-400041: TECNORD S.R.L",44.647128,10.9252269),
//                new WorldMapView.Location("ZC-400334: TITAN BRAKES SRL",45.05714,9.58587),
//                new WorldMapView.Location("ZC-400028: TRENTON SPA",44.647128,10.9252269),
//                new WorldMapView.Location("ZC-400589: TWICE PS S.p.A.",45.704633,9.740463),
//                new WorldMapView.Location("ZC-400415: UFI FILTERS SPA",45.393116,10.901023),
//                new WorldMapView.Location("ZC-400123: V.G.V. S.r.l.",45.5415526,10.2118019),
//                new WorldMapView.Location("ZC-400336: VIRGIS FILTER S.P.A",45.53462,11.87203),
//                new WorldMapView.Location("ZC-400014: WALVOIL S.P.A",44.6989932,10.6296859));
//    }
    Map<String,LatLong> SetupLatLongLocationsMap(Map<String,LatLong> mapLocationCache){
        mapLocationCache.put("CrossDock",new LatLong(45.47,9.5));
        mapLocationCache.put("StorageSakarya",new LatLong(40.715724,29.850042));
        mapLocationCache.put("ZC400377",new LatLong(40.38095,18.11858));
        mapLocationCache.put("ZC400294",new LatLong(44.647128,10.9252269));
        mapLocationCache.put("ZC400083",new LatLong(43.33358,12.32435));
        mapLocationCache.put("ZC400078",new LatLong(40.9128397,14.7871004));
        mapLocationCache.put("ZC400325",new LatLong(44.647128,10.9252269));
        mapLocationCache.put("ZC400062",new LatLong(45.6982642,9.6772698));
        mapLocationCache.put("ZC400008",new LatLong(45.0607417,7.5287543));
        mapLocationCache.put("ZC400309",new LatLong(45.59,10.06));
        mapLocationCache.put("ZC400335",new LatLong(44.647128,10.9252269));
        mapLocationCache.put("ZC400329",new LatLong(45.5415526,10.2118019));
        mapLocationCache.put("ZC400053",new LatLong(45.070312,7.6868565));
        mapLocationCache.put("ZC400115",new LatLong(45.5415526,10.2118019));
        mapLocationCache.put("ZC400306",new LatLong(44.6989932,10.6296859));
        mapLocationCache.put("ZC400097",new LatLong(45.8205989,8.8250576));
        mapLocationCache.put("ZC400334",new LatLong(45.05714,9.58587));
        mapLocationCache.put("ZC400028",new LatLong(44.647128,10.9252269));
        mapLocationCache.put("ZC400336",new LatLong(45.53462,11.87203));
        mapLocationCache.put("ZC400014",new LatLong(44.6989932,10.6296859));
        // FORD
        mapLocationCache.put("CrossDockGermany",new LatLong(50.806663,6.148045));
        mapLocationCache.put("ZCR151A",new LatLong(48.3906042,10.0060398));
        mapLocationCache.put("ZCC97GA",new LatLong(48.0748189,8.7347582));
        mapLocationCache.put("ZCCFN0A",new LatLong(48.589172,2.246237));
        mapLocationCache.put("ZCE622D",new LatLong(48.0793589,7.358512));
        mapLocationCache.put("ZCMEQ3A",new LatLong(52.5200066,13.404954));
        mapLocationCache.put("ZCMQPSA",new LatLong(52.5200066,13.404954));
        mapLocationCache.put("ZCAXQ1D",new LatLong(50.96613,5.5021));
        mapLocationCache.put("ZCG944A",new LatLong(47.7193839,9.3925019));
        mapLocationCache.put("ZCD978A",new LatLong(53.5510846,9.9936818));
        mapLocationCache.put("ZCD19CA",new LatLong(51.7293769,10.2580311));
        mapLocationCache.put("ZCC8Z7A",new LatLong(48.2831877,8.1732377));
        mapLocationCache.put("ZCJ86FA",new LatLong(51.4344079,6.7623293));
        mapLocationCache.put("ZCFZG8A",new LatLong(47.7670971,8.8722387));
        mapLocationCache.put("ZCA426R",new LatLong(51.0258761,4.4775362));
        mapLocationCache.put("ZCD19CB",new LatLong(51.0314351,9.4127239));
        mapLocationCache.put("ZCEDGBA",new LatLong(48.0594021,8.4640869));
        mapLocationCache.put("ZCGWN3A",new LatLong(49.18,9.155));
        mapLocationCache.put("ZCD1W3A",new LatLong(52.3116551,6.9268283));
        mapLocationCache.put("ZCFWS5C",new LatLong(51.5015871,-0.4276658));
        mapLocationCache.put("ZCD12YA",new LatLong(50.1472058,8.8249691));
        mapLocationCache.put("ZCEUCHA",new LatLong(52.4750743,-1.829833));
        mapLocationCache.put("ZCD31NA",new LatLong(52.3758916,9.7320104));
        return mapLocationCache;
    }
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
