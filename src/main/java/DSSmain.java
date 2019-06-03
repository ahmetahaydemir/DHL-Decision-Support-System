/**
 * @(#)DSSmain.java
 *
 * args: conf.dat
 *
 * @ST
 * @version 1.00 2019/2/13
 */
import com.sun.xml.internal.bind.v2.runtime.unmarshaller.XsiNilLoader;
import javafx.animation.Animation;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.controlsfx.control.spreadsheet.GridBase;
import org.controlsfx.control.spreadsheet.GridChange;
import org.controlsfx.control.spreadsheet.SpreadsheetCell;
import org.controlsfx.control.spreadsheet.SpreadsheetCellType;

import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.io.Reader;
import java.util.ArrayList;

import java.util.Collections;

import java.util.Random;

import java.net.InetAddress;
import java.util.Stack;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class DSSmain {

	static double[] mutVals = interpolateDouble(0, 0.25, 0.01);
	static double[] cos = interpolateDouble(0, 0.35, 0.05);
	static int[] pops = interpolateInt(5, 50, 5);
	static int[] itermaxes = interpolateInt(10, 250, 20);
	static int[] probSizes = interpolateInt(10, 35, 5);
	static int repeats = 5;
	static int sampleSize = 30;

	public static void main(String[] args) {
		try {
			mainV2(new String[]{"conf3.dat", "30/04/2019"});
			//mainV2(new String[]{"conf3.dat", "07/05/2019"});
			//mainV2(new String[]{"conf3.dat", "08/05/2019"});
			//mainV2(new String[]{"conf3.dat", "09/05/2019"});
			//mainV2(new String[]{"conf3.dat", "10/05/2019"});
		} catch(Exception e) {
			e.printStackTrace();
		}
	}

	public static void leadTimeAnalyze(String[] args) {
		/*args: 0: conf.dat directory
		 * 1: days into future
		 */
		util u = new util();
		int days = Integer.parseInt(args[1]);
    	MainModel mm = u.buildMainModel(u.readContents(args[0]));
    	tools.leadTimeAnalysis(mm, mm.orders, days);
    	//mm.expressOrders = new ArrayList<Order>(daysOrders.get(0));
    	//mm.normalOrders = new ArrayList<ArrayList<Order>>();
    	/*
    	for(int i = 1; i<daysOrders.size(); i++) {
    		//mm.normalOrders.add(daysOrders.get(i));
    	}*/
	}

    public static void mainV2(String[] args) throws Exception {


    	util u = new util();
        MainModel mm = u.buildMainModel(u.readContents(args[0]));

		SingletonAppManager.getInstance().denemeModel = mm;
		u.getTFSLast();
		ArrayList<Order> ords = new ArrayList<Order>(tools.groupBySuppliers(mm, mm.orders, tools.strDate(args[1])));
		ords = new ArrayList<Order>(tools.groupToSingleOrders(mm, ords, 0));

    	LG.writeToConsole(u.getTFSLast() + " seconds to filter orders");
    	double[] mutVals = interpolateDouble(0.01, 0.25, 0.00125);
    	//System.out.println(Runtime.getRuntime().availableProcessors() + "");
    	for(int i = 0; i<mutVals.length; i++) {
    		if(i == 0) break;
    		//mm.heuConfig.mut[0] = mutVals[0];
    		double aaa = u.getTFSLast();
    		//LG.writeNotification(mutVals[i] + ";" + reee + ";" + aaa);
    		//System.out.println(mutVals[i] + ";" + reee + ";" + aaa);
    	}
    	ArrayList<Action> soln = new ArrayList<Action>(GeneticsSolve.solveClusterImpr(mm, ords));

    	LG.writeToConsole(tools.calcActionsCost(soln) + " scored");
    	String[] oldReport;
    	String afterLines = "";
		try {
			oldReport = u.readContents(args[2]).split("\n");
			for(int i = 0; i<oldReport.length; i++) {
				if(tools.sameDay(tools.readDateFromReportLine(oldReport[i], ","), tools.strDate(args[1])) | tools.isHeader(oldReport[i], ",")) continue;
				afterLines += oldReport[i] + "\n";
			}
		} catch (NullPointerException e) {
			//do nothing, old report is empty.
		}
		u.writeToFile(args[2], tools.getExcelFormat(mm, soln, ",", ".") + afterLines,false);
//    	SingletonAppManager.getInstance().reportTextArea.setText(tools.toStringExcelFormat(mm, soln, ",", "."));
    	SingletonAppManager.PlayNotificationSound();
		try {
			Thread.sleep(1200);
			ShowHeuristicReport(args[2]);
		} catch (InterruptedException e) {
			e.printStackTrace();
		}
		System.out.println("After sleep cost: " + SingletonAppManager.getInstance().denemeModel.peekInfo()[0]);
    	SingletonAppManager.getInstance().executorService.shutdown();
//		SolveHeuristicStop();
    }

	public static void SolveHeuristicStop(){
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
		if (SingletonAppManager.getInstance().areaChartTickUpdateAnimation.getStatus() == Animation.Status.RUNNING){
			System.out.println("Timeline is stopped.");
			SingletonAppManager.getInstance().areaChartTickUpdateAnimation.stop();
//			SingletonAppManager.getInstance().areaChartAnalyze.setTitle("Runtime Performance Visualizer - Stopped");
		}
	}

     public static void ShowHeuristicReport(String fileReportName) throws IOException {
		SingletonAppManager.dataCSVIndex=10;
		FileReader fileReader = new FileReader(fileReportName);
		if (fileReader.read() == -1){
			System.out.println("Empty file.");
		}else{
			// Commons CSV Setup
			boolean isHeader = true;
			String fileName=fileReportName;
			Reader in = new FileReader(fileName);
			CSVParser records = CSVFormat.EXCEL.parse(in);
			ObservableList<ObservableList<SpreadsheetCell>> rows = FXCollections.observableArrayList();
			int rowCount=0;
			SpreadsheetCell currentCell;
			// CSV parse
			for (CSVRecord record:records) {
				final ObservableList<SpreadsheetCell> list = FXCollections.observableArrayList();
				for (Dashboard.ReportHeaders header: Dashboard.ReportHeaders.values()){
					currentCell= SpreadsheetCellType.STRING.createCell(rowCount, header.ordinal(), 1, 1,record.get(header.ordinal()));
//				isHeader = record.get(header.ordinal())=="SupplierCode" ? true : false;
					if (!record.get(header.ordinal()).equals("")){
						isHeader = "Supplier Code,Chargeable Weight,Shipment Type,Cumulative Distance if Milkrun (km),Collection Cost,FTL Cost,Date".contains(record.get(header.ordinal()));
					}
					if (isHeader){
						currentCell.getStyleClass().add("header");
					}else{
						if (rowCount==0) {
							currentCell.getStyleClass().add("header");
						}else if (rowCount%2==1) {
							currentCell.getStyleClass().add("secondary");
						}
					}

					list.add(currentCell);
				}
				isHeader = false;
				rows.add(list);
				rowCount++;
			}
			// Grid Setup
			GridBase grid = new GridBase(rowCount, Dashboard.ReportHeaders.values().length);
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
				try {
					SingletonAppManager.getInstance().SaveCSV(rows,fileName);
					System.out.println("Change happened in supplier and save is done");
				} catch (IOException e) {
					e.printStackTrace();
				}
			});
			grid.setRows(rows);
			// Spreadsheet Visualization
			SingletonAppManager.getInstance().appUtilCall.ClearSpreadsheetPicker(SingletonAppManager.getInstance().reportSpreadsheetView);
			SingletonAppManager.getInstance().reportSpreadsheetView.setGrid(grid);
			SingletonAppManager.getInstance().appUtilCall.AddSpreadsheetPickers(SingletonAppManager.getInstance().reportSpreadsheetView);
			//
			SingletonAppManager.getInstance().reportSpreadsheetView.getColumns().get(0).setPrefWidth(200);
			SingletonAppManager.getInstance().reportSpreadsheetView.getColumns().get(1).setPrefWidth(200);
			SingletonAppManager.getInstance().reportSpreadsheetView.getColumns().get(2).setPrefWidth(200);
			SingletonAppManager.getInstance().reportSpreadsheetView.getColumns().get(3).setPrefWidth(280);
			SingletonAppManager.getInstance().reportSpreadsheetView.getColumns().get(4).setPrefWidth(180);
			SingletonAppManager.getInstance().reportSpreadsheetView.getColumns().get(5).setPrefWidth(180);
			// Close methods
			in.close();
			records.close();
		}
	}

    public static void validate(MainModel mm, util u) {
    	double[] obj;
    	String[] dates;
    	//read dates and obj vals
    	String[] cont = u.readContents("etc/useless/datesAndValuesXdcMr.txt").split("\n");
    	obj = new double[cont.length];
    	dates = new String[cont.length];
    	ArrayList<ArrayList<Order>> all = new ArrayList<ArrayList<Order>>();
    	for(int i = 0; i<cont.length; i++) {
    		dates[i] = cont[i].split(",")[0];
    		obj[i] = Double.parseDouble(cont[i].split(",")[1]);
    		//read and normalize ordersets
    		all.add(new ArrayList<Order>(unitSpecs(tools.groupBySuppliers(mm, mm.orders, tools.strDate(dates[i])))));
    	}
    	//solve
    	GeneticsSolve.hyperParameterOptimizationXDC(mm, all, obj);
    }

    public static ArrayList<Order> unitSpecs(ArrayList<Order> a) {
    	ArrayList<Order> ret = new ArrayList<Order>();
    	for(Order o : a) {
    		Order toAdd = o.clone();
    		toAdd.weight = 1;
    		toAdd.volume = 1;
    		ret.add(toAdd.clone());
    	}
    	return ret;
    }

    public static double calcMeanDev(double[] opt, double[] found) {
    	double ret = 0;
    	for(int i = 0; i<opt.length; i++) ret += (found[i] - opt[i])/opt[i];
    	return ret/opt.length;
    }
/*
    public static void collectSample(MainModel mm, util u) {
    	String toWrite = "MutationRate,CrossoverRate,PopulationSize," +
    		"IterationLimit,ProblemSize,RepeatId,SampleId,Type,GenerationOfBest,Best,RunTime(s)\n";
    	String tmp = null;
		String[] outp = new String[1];
		ArrayList<Order> toRun;
		long start = System.nanoTime(), now;
		u.getTFSLast();
    	for(int i = 0; i<mutVals.length; i++) {
    		for(int j = 0; j<cos.length; j++) {
    			for(int k = 0; k<pops.length; k++) {
    				for(int l = 0; l<itermaxes.length; l++) {
    					for(int m = 0; m<probSizes.length; m++) {
    						for(int r = 0; r<repeats; r++) {
    							//pick sample
    							toRun = new ArrayList<Order>(randomSample(mm.orders, probSizes[m]));
    							for(int n = 0; n<sampleSize; n++) {
    								tmp = getVals(i,j,k,l,m,r,n);
    								toWrite += tmp;
    								//xdc
    								u.getTFSLast();
    								GeneticsSolve.solveXDC(mm, toRun, 0, mutVals[i], cos[j], pops[k],
    										itermaxes[l], outp, true);
    								toWrite += outp[0] + "," + u.getTFSLast() + "\n" + tmp;
    								u.getTFSLast();
    								GeneticsSolve.solveMrtr(mm, toRun, mutVals[i], cos[j], pops[k],
    										itermaxes[l], outp, true);
    								toWrite += outp[0] + "," + u.getTFSLast() + "\n";
    							}
    						}
    					}
    				}
    				u.writeToFile("output/stats.txt", toWrite, true);
    				toWrite = "";
    			}
    			now = System.nanoTime();
    			System.out.println(((double)(now-start)/1000000000)+" seconds elapsed, "+
    				((mutVals.length-i-1)*(cos.length-j-1)) + " remaining..");
    		}
    	}
    	u.writeToFile("output/stats.txt", toWrite);
    }*/

    public static String getVals(int i, int j, int k, int l, int m, int r, int n) {
    	return ""+mutVals[i]+","+cos[j]+","+pops[k]+","+itermaxes[l]+","+probSizes[m]+","+
    		r+","+n+",";
    }

    public static ArrayList<Order> randomSample(ArrayList<Order> a, int size) {
    	ArrayList<Integer> inds = new ArrayList<Integer>();
    	for(int i = 0; i<a.size(); i++) inds.add(i);
    	Collections.shuffle(inds);
    	ArrayList<Order> ret = new ArrayList<Order>();
    	for(int i = 0; i<size; i++) ret.add(a.get(inds.get(i)));
    	return ret;
    }

    public static int[] interpolateInt(int start, int last, int by) {
    	int[] ret = new int[(last-start)/by];
    	for(int i = 0; i<ret.length; i++) ret[i] = start + by*i;
    	return ret;
    }

    public static double[] interpolateDouble(double start, double last, double by) {
    	double[] ret = new double[(int)((last-start)/by)];
    	for(int i = 0; i<ret.length; i++) ret[i] = start + by*i;
    	return ret;
    }
}
