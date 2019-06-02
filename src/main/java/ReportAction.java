import sun.applet.Main;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashSet;

public class ReportAction {

    ArrayList<Date> truckDates;
    ArrayList<String> truckNames;
    ArrayList<ArrayList<String>> trucksAndOrders, trucksAndCoords;
    ArrayList<Boolean> isMR, isTrMR;
    int cursor;
    Date lastModified;
    String s3plText, mrxdcText, s3pltrText, mrtrText, delimiter = ",";
    String s3plTextBox = "S3PL XDC Truck ", mrxdcTextBox = "MR XDC Truck ", s3pltrTextBox = "S3PL TR Truck ", mrtrTextBox = "MR TR Truck ";
    HashSet<String> supplierAndDate;

    public ReportAction() {
        truckDates = new ArrayList<>();
        truckNames = new ArrayList<>();
        trucksAndOrders = new ArrayList<>();
        trucksAndCoords = new ArrayList<>();
        isMR = new ArrayList<>();
        isTrMR = new ArrayList<>();
        cursor = -1;
        lastModified = new Date(100);
        Action a = new Action();
        s3plText = a.types[0];
        mrxdcText = a.types[1];
        s3pltrText = a.types[2];
        mrtrText = a.types[3];
        supplierAndDate = new HashSet<>();
    }

    public long getLastUpdated() {
        return lastModified.getTime();
    }

    public void lastUpdated(long time) {
        lastModified = new Date(time);
    }

    public void addTruck(Date date, String name, boolean isMR, boolean isTrMR) {
        truckDates.add(date);
        truckNames.add(name);
        trucksAndOrders.add(new ArrayList<>());
        trucksAndCoords.add(new ArrayList<>());
        this.isMR.add(isMR);
        this.isTrMR.add(isTrMR);
        cursor++;
    }

    public void addOrderToCurrentTruck(String name, String coords) {
        addOrderToTruck(cursor, name, coords);
    }

    public void addOrderToTruck(int i, String name, String coords) {
        //check if the order is already added:
        if(checkOrderAndTruck(i, name)) return;
        trucksAndOrders.get(i).add(name);
        trucksAndCoords.get(i).add(coords);
    }

    private boolean checkOrderAndTruck(int i, String name) {
        String toCheck = name;
        toCheck += tools.dcv(truckDates.get(i));
        return supplierAndDate.contains(toCheck);
    }

    public void cleanUp() {
        //remove the trucks with no orders from the list (caused by duplicate rows in report):
        for(int i = 0; i<truckDates.size(); i++) {
            if(trucksAndOrders.get(i).isEmpty()) removeTruck(i);
        }
        cleanUpDateAndIndecies();
    }

    private void cleanUpDateAndIndecies() {
        //read the unique dates:
        HashSet<String> dates = new HashSet<>();
        for(int i = 0; i<truckDates.size(); i++) dates.add(tools.dcv(truckDates.get(i)));
        ArrayList<String> uniqueDates = new ArrayList<>(dates);
        //clean up
        for(int i = 0; i<uniqueDates.size(); i++) cleanUpDate(tools.strDate(uniqueDates.get(i)));
    }

    private void cleanUpDate(Date strDate) {
        //keep the indecies of each type:
        int s3plXdc = 1, mrXdc = 1, s3plTr = 1, mrTr = 1;
        //for each order, check if date is same and update accordingly:
        for(int i = 0; i<truckDates.size(); i++) {
            if(tools.sameDay(truckDates.get(i), strDate)) {
                String shipmentType = getShipmentType(truckNames.get(i));
                //check for each type:
                if(shipmentType.compareTo(s3plTextBox) == 0) truckNames.set(i, s3plTextBox + s3plXdc++);
                else if(shipmentType.compareTo(mrxdcTextBox) == 0) truckNames.set(i, mrxdcTextBox + mrXdc++);
                else if(shipmentType.compareTo(s3pltrTextBox) == 0) truckNames.set(i, s3plTextBox + s3plTr++);
                else if(shipmentType.compareTo(mrtrTextBox) == 0) truckNames.set(i, mrtrTextBox + mrXdc++);
            }
        }
    }

    private String getShipmentType(String s) {
        return s.substring(0, s.lastIndexOf(" "));
    }

    private void removeTruck(int i) {
        trucksAndCoords.remove(i);
        trucksAndOrders.remove(i);
        truckDates.remove(i);
        truckNames.remove(i);
    }

    public String[] getOrdersOfTruck(Date date, String name) {
        //find its index:
        for(int i = 0; i<truckDates.size(); i++) if(tools.sameDay(date, truckDates.get(i)) & truckNames.get(i).compareTo(name) == 0) return getOrdersOfTruck(i);
        return null;
    }

    public String[] getCoordsOfTruck(Date date, String name) {
        for(int i = 0; i<truckDates.size(); i++) if(tools.sameDay(date, truckDates.get(i)) & truckNames.get(i).compareTo(name) == 0) return getCoordsOfTruck(i);
        return null;
    }

    public String[] getOrdersOfTruck(int i) {
        ArrayList<String> ret = new ArrayList<>();
        int j = 0, u = trucksAndOrders.get(i).size() - 1;
        if(isMR.get(i)) j++;
        while(j<u) {
            ret.add(trucksAndOrders.get(i).get(j++));
        }
        return ret.toArray(new String[ret.size()]);
    }

    public String[] getCoordsOfTruck(int i) {
        ArrayList<String> ret = new ArrayList<>();
        for(int j = 0; j<trucksAndCoords.get(i).size(); j++) ret.add(trucksAndCoords.get(i).get(j));
        return ret.toArray(new String[ret.size()]);
    }

    public int getTrucksCount(Date date) {
        int ret = 0;
        for(int i = 0; i<truckDates.size(); i++) if(tools.sameDay(date, truckDates.get(i))) ret++;
        return ret;
    }

    public int getIndexOfTruck(Date date, int j) {
        int k = 0;
        for(int i = 0; i<truckDates.size(); i++) {
            if(k == j) return i;
            if(tools.sameDay(date, truckDates.get(i))) k++;
        }
        System.out.println("Error while getting index of truck..");
        return -1;
    }

    public String getNameOfTruck(Date date, int i) {
        return truckNames.get(getIndexOfTruck(date, i));
    }

    public void handleS3pl(String[] content, MainModel mainModel, boolean isMR, boolean isTrMR, String name, String type, String destCoord, String destName) {
        int j = 1;
        for(int i = 0; i<content.length; i++) {
            if(tools.readTypeFromReportLine(content[i], delimiter).compareTo(type) != 0) continue;
            String supName = tools.readSupplierFromReportLine(content[i], delimiter), coords = mainModel.getSupplierCoords(supName);
            Date date = tools.readDateFromReportLine(content[i], delimiter);
            addTruck(date, name + j++, isMR, isTrMR);
            addOrderToCurrentTruck(supName, coords);
            addOrderToCurrentTruck(destName, destCoord);
        }
    }

    public void readS3plXDC(String[] content, MainModel mainModel) {
        //fix the xdc index hereeee
        handleS3pl(content, mainModel, false, false, s3plTextBox, s3plText, mainModel.getXdcCoords(), "XDC");
    }

    public void readS3plTr(String[] content, MainModel mainModel) {
        //fix the customer index hereeeee
        handleS3pl(content, mainModel, false, false, s3pltrTextBox, s3pltrText, mainModel.getCustomerCoords(), mainModel.getCustomerName());
    }

    public void handleMrRows(String[] content, MainModel mainModel, boolean isXDC) {
        int index = 1, i = 0;
        while(i<content.length) {
            if(tools.readTypeFromReportLine(content[i], delimiter).compareTo((isXDC ? mrxdcText : mrtrText)) == 0) {
                ArrayList<String> lines = new ArrayList<>();
                lines.add(content[i++]);
                //read until the line has collection cost (i.e. milkrun km cost)
                while(tools.readCollectionCostFromReportLine(content[i-1], delimiter) == -1) {
                    lines.add(content[i++]);
                }
                if(isXDC) handleMrXDCTruck(index++, lines, mainModel);
                else handleMrTrTruck(index++, lines, mainModel);
            } else i++;
        }
    }

    private void handleMrTrTruck(int index, ArrayList<String> lines, MainModel mainModel) {
        //lines come in the same order as they are in the report
        Date date = tools.readDateFromReportLine(lines.get(0), delimiter);
        addTruck(date, mrtrTextBox + index, false, true);
        //add the orders:
        for(int i = 0; i<lines.size(); i++) {
            String supName = tools.readSupplierFromReportLine(lines.get(i), delimiter), coords = mainModel.getSupplierCoords(supName);
            addOrderToCurrentTruck(supName, coords);
        }
        //final destination, fix this at some point:
        addOrderToCurrentTruck(mainModel.getCustomerName(), mainModel.getCustomerCoords());
    }

    public void readMrXDC(String[] content, MainModel mainModel) {
        handleMrRows(content, mainModel, true);
    }

    public void handleMrXDCTruck(int index, ArrayList<String> lines, MainModel mainModel) {
        //lines come in the same order as they are in the report
        Date date = tools.readDateFromReportLine(lines.get(0), delimiter);
        addTruck(date, mrxdcTextBox + index, true, false);
        //start at xdc:
        //fix this at some point:
        addOrderToCurrentTruck("XDC", mainModel.getXdcCoords());
        //then add the orders:
        for(int i = 0; i<lines.size(); i++) {
            String supName = tools.readSupplierFromReportLine(lines.get(i), delimiter), coords = mainModel.getSupplierCoords(supName);
            addOrderToCurrentTruck(supName, coords);
        }
        addOrderToCurrentTruck(mainModel.getCustomerName(), mainModel.getCustomerCoords());
    }

    public void readMrTR(String[] content, MainModel mainModel) {
        handleMrRows(content, mainModel, false);
    }
}