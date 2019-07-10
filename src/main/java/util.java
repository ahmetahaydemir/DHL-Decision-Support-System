/**
 * @(#)util.java
 * compile order:
 *
 * @ST
 * @version 1.00 2019/2/13
 */
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.File;
import java.io.PrintWriter;
import java.io.FileOutputStream;
import java.lang.reflect.Array;
import java.util.ArrayList;
import java.util.Scanner;
import java.net.URL;
import java.net.URLConnection;

import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.List;

public class util {

	long start, last;

    public util() {
    	start = System.nanoTime();
    	last = start;
    }

    public MainModel buildMainModel(String dir) {
    	return buildMainModel(dir, false);
	}

    public MainModel buildMainModel(String dir, boolean notInitial) {
    	MainModel ret = new MainModel();
    	int uniqueId = 0;
    	//directories
    	String[] dirs = readContents(dir).split("\n");
    	//no3PLTR
    	ret.setNo3PLTR(dirs[11].compareTo("1") == 0);
    	//no cross countries
		ret.setNoCrossMr(dirs[12].compareTo("1") == 0);
    	//decisionDay
    	ret.setDecisionDay(tools.strDate(dirs[0]));
    	//seperator
    	String sep = dirs[1];
    	//suppliers
    	ret.setSuppliers(readSuppliers(dirs[4], sep, uniqueId));
    	uniqueId += ret.suppliers.size();
    	//crossdocks
    	ret.setCrossdocks(readCrossdocks(dirs[5], sep, uniqueId, ret.suppliers));
    	uniqueId += ret.crossdocks.size();
    	//customers
    	ret.setCustomers(readCustomers(dirs[3], sep, uniqueId));
    	uniqueId += ret.customers.size();
    	//costs
    	ret.setCosts(readCosts(dirs[6], sep));
    	ret.costs.setNo3PLTR(ret.no3PLTR);
    	//modelConfig
    	ret.setModelConfig(readModelConfiguration(dirs[8], sep));
    	//orders
    	ret.setOrders(readOrders(dirs[2], sep, ret));
    	//history
    	ret.setHistory(readHistory(dirs[7], sep));
    	//heuristicsConfig
    	ret.setHeuristicsConfiguration(readHeuristicsConfiguration(dirs[9], sep));
    	//distanceMatrix
		if(notInitial) tools.checkDistanceMatrix("DataCSV\\"+dirs[10], "DataCSV\\"+dirs[4], "DataCSV\\"+dirs[5], "DataCSV\\"+dirs[3]);//dirs of : dmatrix, suppliers, xdc's, customers
    	ret.setDistanceMatrix(readDistanceMatrix(dirs[10], sep, ret));
		//elitism
		ret.setElitism(dirs[13].compareTo("1") == 0);
		//survivor type:
		ret.setSurvivorType(Integer.parseInt(dirs[14]));
		//offspring type:
		ret.setOffspringType(Integer.parseInt(dirs[15]));
		//actions
    	ret.setActions(new ArrayList<Action>());
    	//clusterSize
    	ret.setClusterSize();
    	return ret;
    }

    public double getTFSLast() {
    	long a = last;
    	return (double)((last = System.nanoTime()) - a)/1000000000;
    }

    public double getTFS() {
    	return (double)((last=System.nanoTime())-start)/1000000000;
    }

    public HistoryModel readHistory(String dir, String del) {
    	//INCOMPLETE
    	HistoryModel ret = new HistoryModel(new ArrayList<Action>());
    	return ret;
    }

    public double[][] readDistanceMatrix(String dir, String del, MainModel mm) {
    	String cont;
    	if((cont = readContents(dir)) == null) {
			System.out.println("fetching distance matrix");
    		ArrayList<String> coords = new ArrayList<String>();
    		coords.addAll(tools.extractCoords(mm.suppliers, "coordinates"));
    		coords.addAll(tools.extractCoords(mm.crossdocks, "coordinates"));
    		coords.addAll(tools.extractCoords(mm.customers, "coordinates"));
    		fetchDistanceMatrix(coords, dir,  del);
    	}
    	cont = readContents(dir);
    	return readDoubleArr(dir, del);
    }

    public void writeToFile(String dir, String[] content) {
    	if(content.length < 1) {
    		writeToFile(dir, "");
    		return;
		}
    	String toWrite = content[0];
    	for(int i = 1; i<content.length; i++) toWrite += "\n" + content[i];
    	writeToFile(dir, toWrite);
	}

    public void writeToFile(String dir, String cont) {
    	writeToFile(dir, cont, false);
    }

    public void writeToFile(String dir, String cont, boolean append) {
		dir = (dir.contains("DataCSV") ? dir : System.getProperty("user.dir") + "/DataCSV/" + dir);
    	try(PrintWriter pw = new PrintWriter(new FileOutputStream(new File(dir), append))) {
    		pw.print(cont);
    	} catch(Exception e) {
    		LG.writeError("[WRITE TO FILE] could not write to file " + dir);
    		LG.writeToConsole("[WRITE TO FILE] could not write to file " + e.toString());
    	}
    }

    public class distanceFetcher implements Callable<String> {

    	final ArrayList<String> coords;
    	final String selfCoord, del;
    	final boolean brType;

    	distanceFetcher(ArrayList<String> coords, String selfCoord, boolean brType, String del) {
    		this.coords = new ArrayList<String>(coords);
    		this.selfCoord = selfCoord;
    		this.brType = brType;
    		this.del = del;
    	}

    	public String call() {
    		String ret = "";
    		for(int j = 0; j<coords.size(); j++) {
    			ret += fetchDistanceBetween(selfCoord, coords.get(j), brType) + del;
    		}
    		LG.writeToConsole("Fetched distances from " + selfCoord);
    		return ret.substring(0, ret.length()-del.length()) + "\n";
    	}
    }

    public void fetchDistanceMatrix(ArrayList<String> coords, String writeDir, String del) {
    	fetchDistanceMatrix(coords, writeDir, del, 30);
    }

    public void fetchDistanceMatrix(ArrayList<String> coords, String writeDir, String del, int thCount) {
    	String toWrite = "";
    	boolean brType = determineBrType();
    	ArrayList<Callable<String>> queue = new ArrayList<Callable<String>>();
    	ExecutorService exec = Executors.newFixedThreadPool(thCount);
    	for(int i = 0; i<coords.size(); i++) {
    		queue.add(new distanceFetcher(coords, coords.get(i), brType, del));
    	}

    	try {
    		List<Future<String>> futures = exec.invokeAll(queue);
    		for(int i = 0; i<futures.size(); i++) {
	    		toWrite += futures.get(i).get();
	    	}
	    	exec.shutdownNow();
    	} catch (Exception e) {
    		LG.writeToConsole("Error while fetching distance matrix, " + e.toString());
    		fetchDistanceMatrix(coords, writeDir, del, (int)((double)thCount/1.2));
    		return;
    	}

    	toWrite = toWrite.substring(0, toWrite.length()-1);
    	writeToFile(writeDir, toWrite);
    }

    public boolean determineBrType() {
    	String to = "39.8746147,32.7454022", fr = "39.9599524,32.741102";
    	String cont = readHtml("https://www.google.com/maps/dir/" + fr + "/" + to + "/am=t/data=!3m1!4b1!4m2!4m1!3e0");
    	int search = cont.indexOf(" km\\");
    	search = (search < 0 ? cont.indexOf(" mil\\") : search);
    	cont = cont.substring(0, search);
		cont = cont.substring(cont.lastIndexOf("\"")+1);
		return cont.charAt(2) == ',';
    }

    public String readHtml(String url) {
    	String ret = null;
		URLConnection connection = null;
		try {
			connection =  new URL(url).openConnection();
		  	Scanner scanner = new Scanner(connection.getInputStream());
		  	scanner.useDelimiter("\\Z");
		  	ret = scanner.next();
		  	scanner.close();
		}catch (Exception e) {
		    LG.writeError("[READ HTML] could not read " + url);
		    LG.writeError(e.toString());
		}
		return ret;
    }

    public double fetchDistanceBetween(String from, String to, boolean brType) {
		if(from.compareTo(to) == 0) return 0;
    	String content = readHtml("https://www.google.com/maps/dir/" + from + "/" + to + "/am=t/data=!3m1!4b1!4m2!4m1!3e0");
		int search;
		double multip = 1;
		if((search = content.indexOf(" km\\")) < 0) {
			multip = 0.001;
			if((search = content.indexOf(" m\\")) < 0) {
				multip = 1.60934;
				if((search = content.indexOf(" mil\\")) < 0) {
					LG.writeError("[DISTANCE MATRIX] Error while fetching coordinates " + from + "->" + to);
					LG.writeToConsole("[ERROR] Distance matrix could not fetch a distance for route, see error file.");
					return 99999;
				}
			}
		}
		content = content.substring(0, search);
		content = content.substring(content.lastIndexOf("\"")+1);

		if(brType) return Double.parseDouble(content.replace(".","").replace(",",".")) * multip;
		else return Double.parseDouble(content.replace(",","")) * multip;
    }

    public HeuristicsConfiguration readHeuristicsConfiguration(String dir, String del) {
    	String[] f = readContents(dir).split("\n");
    	double[] co = toDoubleArr(f[0], del);
    	double[] mut = toDoubleArr(f[1], del);
    	int[] pop = toIntArr(f[2], del);
    	int[] iter = toIntArr(f[3], del);
    	int[] pLimit = toIntArr(f[4], del);
    	int[] msMax = toIntArr(f[5], del);
    	return new HeuristicsConfiguration(co, mut, pop, iter, pLimit, msMax, dir);
    }

    public Cost readCosts(String dir, String del) {
    	String[] f = readContents(dir).split("\n");
    	Cost ret = new Cost();
    	for(int i = 1; i<f.length; i++) {
    		String[] c = f[i].split(del);
    		ret.addRates(c[0], c[1], Double.parseDouble(c[2]), Double.parseDouble(c[3]), Double.parseDouble(c[4]),
    						Double.parseDouble(c[5]), Double.parseDouble(c[6]), Double.parseDouble(c[7]));
    		for(int j = 8; j<c.length; j += 3) ret.addCost(Double.parseDouble(c[j]), Double.parseDouble(c[j+1]), Double.parseDouble(c[j+2]));
    	}
    	return ret;
    }

    public void updateCustomers(ArrayList<Order> orders, ArrayList<Customer> customers) {
    	for(int i = 0; i<customers.size(); i++) {
    		customers.get(i).addOrders(tools.extractOrderIndecies(
    						tools.extractOrdersByCustomer(orders, customers.get(i).custIndex)));
    	}
    }

    public ArrayList<Customer> readCustomers(String dir, String del, int uniqueIdStart) {
    	String[] cont = readContents(dir).split("\n");
    	//add orders after initializing orders, not here
    	ArrayList<Customer> ret = new ArrayList<Customer>(cont.length);
    	for(int i = 1; i<cont.length; i++) {
    		String[] f = cont[i].split(del);
    		Customer curr = new Customer(i);
    		curr.setUniqueId(uniqueIdStart + i - 1);
    		curr.setName(f[0]);
    		curr.setCoordinates(f[1] + "," + f[2]);
    		ret.add(curr.clone());
    	}
    	return ret;
    }

    public void updateSupplierOrders(MainModel mm) {
    	for(int i = 0; i<mm.suppliers.size(); i++) {
    		mm.suppliers.get(i).setup(tools.extractOrdersBySupplier(mm.orders, mm.suppliers.get(i).supIndex));
    	}
    }

    public ArrayList<Supplier> readSuppliers(String dir, String del, int uniqueStart) {
    	String[] cont = readContents(dir).split("\n");
    	ArrayList<Supplier> ret = new ArrayList<Supplier>(cont.length);
    	for(int i = 1; i<cont.length; i++) {
    		String[] f = cont[i].split(del);
    		Supplier curr = new Supplier(uniqueStart+i-1);
    		curr.setName(f[0]);
    		curr.setCode(f[1]);
    		curr.setStringZipcode(f[2]);
    		curr.setCoordinates(f[3] + "," + f[4]);
    		curr.setup();
    		curr.setSupIndex(i-1);
    		curr.setCostName(f[5]);
    		ret.add(curr.clone());
    	}
    	return ret;
    }

    public ArrayList<Order> readOrders(String dir, String del, MainModel mm) {
    	String[] cont = readContents(dir).split("\n");
    	ArrayList<Order> ret = new ArrayList<Order>(cont.length);
    	for(int i = 1; i<cont.length; i++) {
    		int j = 0;
    		String[] f = cont[i].split(del);
    		Order curr = new Order(i);
    		curr.setOrderCode(f[j++]);
    		curr.setSupCode(f[j++]);
    		curr.setCustomerName(f[j++]);
    		curr.setZipcode(mm.getZipcode(curr.supCode));
    		curr.setPlannedDate(tools.strDate(f[j++]));
    		curr.setDeliveryDate(tools.strDate(f[j++]));
    		curr.setDims(Double.parseDouble(f[j++]),
    			Double.parseDouble(f[j++]), Double.parseDouble(f[j++]));
    		curr.setStackability(Integer.parseInt(f[j++]));
    		curr.setPallets(Integer.parseInt(f[j++]));
    		curr.setWeight(Double.parseDouble(f[j++]));
    		curr.setLdmRef(tools.calcLdmRef(curr.width,curr.length));
    		curr.setExpress(f[j++].compareTo("express") == 0);
    		curr.setCostName(mm.getCostName(curr.supCode));
    		curr.setCostCountry(mm.getCostCountry(curr.costName));
    		curr.setup();
    		curr.setChw(mm.modelConfig.chw(curr.weight, curr.volume, curr.ldm));
    		curr.setPltr(mm.costs.ltl(curr.chw));
    		curr.setPltrExp(mm.costs.ltlExp(curr.chw));
    		curr.setSupIndex(mm.getSupIndex(curr.supCode));
    		curr.setUniqueSupIndex(mm.getUniqueSupIndex(curr.supIndex));
    		curr.setSupName(mm.suppliers.get(curr.supIndex).name);
    		curr.setCustomerIndex(mm.getCustomerIndex(curr.customerName));
    		curr.setUniqueCustIndex(mm.getUniqueCustIndex(curr.customerIndex));
    		curr.setCostIndex(mm.costs.getNameInd(mm.suppliers.get(curr.supIndex).costName));
    		ret.add(curr.clone());
    	}
    	return ret;
    }

    public ModelConfiguration readModelConfiguration(String dir, String del) {
    	String[] f = readContents(dir).split("\n");
    	return new ModelConfiguration(Double.parseDouble(f[0].split(del)[1]),
    				Double.parseDouble(f[1].split(del)[1]), Double.parseDouble(f[2].split(del)[1]),
    				Integer.parseInt(f[3].split(del)[1]), Double.parseDouble(f[4].split(del)[1]),
    				Double.parseDouble(f[5].split(del)[1]), Integer.parseInt(f[6].split(del)[1]),
    				Integer.parseInt(f[7].split(del)[1]));
    }

    public RateCard readRateCard(String dir, String del, int ind, ArrayList<Supplier> supps) {
    	String[] f = readContents(dir).split("\n");
    	RateCard ret = new RateCard(ind);
    	//zipcodes:
    	String[] zc = f[0].split(del), lt = f[f.length-1].split(del);
    	ArrayList<String> zipcodes = new ArrayList<>();
    	int[] intZipcodes = new int[zc.length-1], leadTimes = new int[zc.length-1];
    	double[] ranges = new double[f.length-2];
    	double[][] costs = new double[ranges.length][];
    	for(int i = 0; i<intZipcodes.length; i++) {
    		zipcodes.add(zc[i+1]);
    		leadTimes[i] = Integer.parseInt(lt[i+1]);
    		intZipcodes[i] = i;
    	}
    	for(int i = 0; i<ranges.length; i++) {
    		costs[i] = new double[intZipcodes.length];
    		String[] tmp = f[i+1].split(del);
    		ranges[i] = Double.parseDouble(tmp[0]);
    		for(int j = 0; j<tmp.length-1; j++) {
    			costs[i][j] = Double.parseDouble(tmp[j+1]);
    		}
    	}
    	//make zipcodes start from 0, and write into supps' zipcodes..
		for(int i = 0; i<supps.size(); i++) {
			supps.get(i).updateZipcode(zipcodes.indexOf(supps.get(i).stringZipcode));
		}
    	ret.setZipcodes(intZipcodes);
    	ret.setLeadTimes(leadTimes);
    	ret.setRanges(ranges);
    	ret.setCosts(costs);
    	return ret;
    }

    public ArrayList<Crossdock> readCrossdocks(String dir, String del, int uniqueStart, ArrayList<Supplier> supps) {
    	ArrayList<Crossdock> ret = new ArrayList<Crossdock>();
    	String[] f = readContents(dir).split("\n");
    	for(int i = 1; i<f.length; i++) {
    		Crossdock curr = new Crossdock(i - 1);
    		String[] c = f[i].split(del);
    		curr.setName(c[0]);
    		curr.setCountry(c[1]);
    		curr.setCoordinates(c[2] + "," + c[3]);
    		curr.setRates(readRateCard(c[4], del, i, supps));
    		curr.setLeadTimes(readColumnToIntArray(c[5], del, 1, true));
    		curr.setUniqueId(uniqueStart + i - 1);
    		curr.setLimits(Double.parseDouble(c[6]),
    			Double.parseDouble(c[7]), Double.parseDouble(c[8]),
    			Double.parseDouble(c[9]), 0);
    		curr.setLimitsTR(Double.parseDouble(c[10]),
    			Double.parseDouble(c[11]), Double.parseDouble(c[12]),
    			Double.parseDouble(c[13]));
    		ret.add(curr.clone());
    	}
    	return ret;
    }

    public int[] readColumnToIntArray(String dir, String del, int colIndex, boolean header) {
    	return columnToIntArray(readContents(dir), del, colIndex, header);
    }

    public int[] columnToIntArray(String str, String del, int colIndex, boolean header) {
    	String[] cont = str.split("\n");
    	int ii = (header ? 1 : 0);
    	int[] ret = new int[cont.length - ii];
    	for(int i = 0; i<ret.length; i++) ret[i] = Integer.parseInt(cont[i+ii].split(del)[colIndex]);
    	return ret;
    }

    public int[] readIntArray(String dir) {
    	return readIntArray(dir, false);
    }

    public int[] readIntArray(String dir, boolean header) {
    	String[] cont = readContents(dir).split("\n");
    	int ii = (header ? 1 : 0);
    	int[] ret = new int[cont.length - ii];
    	for(int i = 0; i<ret.length; i++) ret[i] = Integer.parseInt(cont[i + ii]);
    	return ret;
    }

    public double[][] readDoubleArr(String dir, String del) {
    	return toDoubleArr2D(readContents(dir), del);
    }

    public double[] toDoubleArr(String str, String del) {
    	String[] spl = str.split(del);
    	double[] ret = new double[spl.length];
    	for(int i = 0; i<spl.length; i++) ret[i] = Double.parseDouble(spl[i]);
    	return ret;
    }

    public double[][] toDoubleArr2D(String str, String del) {
    	String[] rows = str.split("\n");
    	double[][] ret = new double[rows.length][];
    	for(int i = 0; i<rows.length; i++) {
    		String[] cols = rows[i].split(del);
    		ret[i] = new double[cols.length];
    		for(int j = 0; j<cols.length; j++) {
    			ret[i][j] = Double.parseDouble(cols[j]);
    		}
    	}
    	return ret;
    }

    public int[] toIntArr(String str, String del) {
    	String[] spl = str.split(del);
    	int[] ret = new int[spl.length];
    	for(int i = 0; i<spl.length; i++) ret[i] = Integer.parseInt(spl[i]);
    	return ret;
    }

    public String readContents(String dir) {
    	String ret = "";
    	dir = (dir.contains("DataCSV") ? dir : System.getProperty("user.dir") + "/DataCSV/" + dir);
    	try(BufferedReader in = new BufferedReader(new FileReader(dir))) {
    		String line;
    		while((line = in.readLine()) != null) ret += line + "\n";
    		ret = ret.substring(0, ret.length()-1);
    	} catch(Exception e) {
//    		LG.writeError("util.readContent, " + dir + "\t" + e.toString());
//			e.printStackTrace();
    		return null;
    	}
    	return ret;
    }
}