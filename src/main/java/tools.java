/**
 * @(#)tools.java
 *
 *
 * @ST
 * @version 1.00 2019/2/10
 */
 import com.lynden.gmapsfx.javascript.object.LatLong;
 import com.sun.org.apache.xpath.internal.operations.Or;
 import netscape.javascript.JSObject;

 import java.io.*;
 import java.net.Socket;
 import java.net.URI;
 import java.nio.ByteBuffer;
 import java.nio.file.Files;
 import java.time.ZoneId;
 import java.util.ArrayList;
 import java.util.Date;
 import java.util.Calendar;
 import java.util.HashSet;
 import java.util.Random;
 import java.util.concurrent.TimeUnit;
 import java.text.DateFormat;
 import java.text.SimpleDateFormat;
 import java.time.LocalDate;
 import java.net.InetAddress;

public class tools {

	static String SEP = "\n-----------------------\n";
	static DateFormat df = new SimpleDateFormat("dd/MM/yyyy");
	
	public static double calcLdmRef(double x, double y) {
		return Math.max(Math.max((x + y > 240 ? 0 : x + y), (int)(240/x) * x), (int)(240/y) * y);
	}

	public static ArrayList<Order> extractOrdersBySupplier(ArrayList<Order> a, int index) {
		return extractOrdersBySupplier(a, index, 0);
	}

	public static double checkDirectCostFTL(MainModel mm, ArrayList<Order> ords) {
		//check if sum of 3pl cost < ftl
		int minTruck = tools.getMinTruckCount(ords, mm.modelConfig.trMrW, mm.modelConfig.trMrV);
		double totCost = 0, maxCost = minTruck*mm.costs.ftl();
		for(int i = 0; i<ords.size(); i++) {
			totCost += ords.get(i).pltr;
			if(totCost > maxCost) return 0;
		}
		return totCost;
	}

	public static Date convDateEcrypt(String d) {
		DateFormat dff = new SimpleDateFormat("dd/MM/yyyy hh:mm:ss");
		try {
			return dff.parse(d);
		} catch(Exception e) {
			LG.writeToConsole("Error in string to date, " + e.toString());
		}
		return null;
	}

	public static long hrsBetween(Date a, Date b) {
		return (int)((b.getTime() - a.getTime()) / 3600000);
	}

	public static ArrayList<Order> extractOrdersByIndex(ArrayList<Integer> inds, ArrayList<Order> ords) {
		ArrayList<Order> ret = new ArrayList<Order>();
		for(int i = 0; i<inds.size(); i++) ret.add(ords.get(inds.get(i)).clone());
		return ret;
	}

	public static ArrayList<Order> extractOrdersByIndex(int[] inds, ArrayList<Order> ords) {
		ArrayList<Order> ret = new ArrayList<Order>();
		for(int i = 0; i<inds.length; i++) ret.add(ords.get(inds[i]).clone());
		return ret;
	}

	public static double getCollectionCosts(ArrayList<Action> a, int xdcId) {
		double ret = 0;
		for(int i = 0; i<a.size(); i++) {
			if(a.get(i).type < 1 && a.get(i).toXDC == xdcId){
				ret += a.get(i).cost;
			}
		}
		return ret;
	}

	public static int getMinTruckCount(ArrayList<Order> a, double tw, double tv) {
		double w = 0, v = 0;
		for(Order b : a) {
			w += b.weight;
			v += b.volume;
		}
		return (int)Math.max(w/tw, v/tv) +1;
	}
/* not used anymore
	public static void incrementXdcTrTruck(MainModel mm, int xdcInd, int thisMany) {
		updateXdcTrTruck(mm, xdcInd, mm.crossdocks.get(xdcInd).s + thisMany);
	}

	public static void updateXdcTrTruck(MainModel mm, int xdcInd, int thisMany) {
		mm.clusterSize += thisMany - mm.crossdocks.get(xdcInd).s;
		mm.crossdocks.get(xdcInd).s = thisMany;
	}*/

	public static ArrayList<Order> extractOrdersBySupplier(ArrayList<Order> a, int index, int from) {
		ArrayList<Order> ret = new ArrayList<Order>();
		for(int i = from; i<a.size(); i++) {
			if(a.get(i).supIndex == index) ret.add(a.get(i));////deleted clone
		}
		return ret;
	}

	public static ArrayList<Order> extractOrdersByCustomer(ArrayList<Order> a, int index) {
		ArrayList<Order> ret = new ArrayList<Order>();
		for(int i = 0; i<a.size(); i++) {
			if(a.get(i).customerIndex == index) ret.add(a.get(i));////deleted clone
		}
		return ret;
	}

	public static ArrayList<Integer> extractOrderIndecies(ArrayList<Order> a) {
		ArrayList<Integer> ret = new ArrayList<Integer>();
		for(int i = 0; i<a.size(); i++) ret.add(a.get(i).orderIndex);
		return ret;
	}

	public static ArrayList<Integer> extractOrderSupplierIndecies(ArrayList<Order> a) {
		ArrayList<Integer> ret = new ArrayList<Integer>();
		HashSet<Integer> hset = new HashSet<Integer>();
		for(int i = 0; i<a.size(); i++) {
			int tmp = a.get(i).supIndex;
			if(!hset.contains(tmp)) {
				hset.add(tmp);
				ret.add(tmp);
			}
		}
		return ret;
	}

	public static ArrayList<Integer> supplierIndeciesToUnique(ArrayList<Integer> a, ArrayList<Supplier> b) {
		ArrayList<Integer> ret = new ArrayList<Integer>();
		for(int i = 0; i<a.size(); i++) {
			ret.add(b.get(a.get(i)).uniqueId);
		}
		return ret;
	}

	public static ArrayList<Integer> extractOrderSupplierUniqueIndecies(ArrayList<Order> a, ArrayList<Supplier> b) {
		return supplierIndeciesToUnique(extractOrderSupplierIndecies(a), b);
	}

	public static Date strDate(String a) {
		try {
			return df.parse(a);
		} catch (Exception e) {
//			LG.writeToConsole("Error while converting " + a + " to dateformat");
//			LG.writeError(e.toString());
		}
		return new Date(100);
	}

	public static String dcv(Date a) {
		return df.format(a);
	}

	public static Date daysLater(Date a, int days) {
		Calendar c = Calendar.getInstance();
		c.setTime(a);
		c.add(Calendar.DATE, days);
		return c.getTime();
	}

	public static String calcRouteDistance(double[][] distMatrix, ArrayList<Integer> seq, ArrayList<String> labels) {
		double acc = 0;
		String ret = labels.get(seq.get(0)) + "(0) -> ";
		for(int i = 1; i<seq.size(); i++) {
			acc += distMatrix[seq.get(i-1)][seq.get(i)];
			ret += labels.get(seq.get(i)) + "(" + acc + ") -> ";
		}
		ret = ret.substring(0, ret.length()-4);
		return ret;
	}

	public static ArrayList<Supplier> supIndConv(ArrayList<Supplier> a, ArrayList<Integer> b) {
		ArrayList<Supplier> ret = new ArrayList<Supplier>();
		for(int i = 0; i<b.size(); i++) {
			ret.add(a.get(b.get(i)));
		}
		return ret;
	}

	public static ArrayList<String> extractLabels(ArrayList<Supplier> a) {
		ArrayList<String> ret = new ArrayList<String>();
		for(int i = 0; i<a.size(); i++) ret.add(a.get(i).toStringShort());
		return ret;
	}

	public static boolean hasSingleSupplier(ArrayList<Order> a) {
		int ind = a.get(0).supIndex;
		for(int i = 1; i<a.size(); i++) {
			if(a.get(i).supIndex != ind) return false;
		}
		return true;
	}

	public static boolean isMonotonicSuppliers(ArrayList<Order> a) {
		HashSet<Integer> supps = new HashSet<Integer>(a.size()+1, 1);
		for(int i = 0; i<a.size(); i++) {
			if(!supps.contains(a.get(i).supIndex)) supps.add(a.get(i).supIndex);
			else return false;
		}
		return true;
	}

	public static double getChwMerged(ArrayList<Order> a) {
		int ret = 0;
		for(int i = 0; i<a.size(); i++) ret += a.get(i).chw;
		return ret;
	}

	public static String calcRouteDistance(MainModel mm, ArrayList<Order> a) {
		return calcRouteDistance(mm.distanceMatrix, extractOrderSupplierUniqueIndecies(a, mm.suppliers),
								 extractLabels(mm.suppliers));
	}

	public static String calcRouteDistance(MainModel mm, ArrayList<Order> a, int xdcInd) {
		ArrayList<Integer> seq = new ArrayList<Integer>();
		seq.add(xdcInd);
		seq.addAll(extractOrderSupplierUniqueIndecies(a, mm.suppliers));
		ArrayList<String> labels = new ArrayList<String>();
		labels.add(mm.crossdocks.get(findUniqueXDC(mm, xdcInd)).toString());
		labels.addAll(extractLabels(mm.suppliers));
		return calcRouteDistance(mm.distanceMatrix, seq, labels);
	}

	public static int findUniqueXDC(MainModel mm, int uniqueId) {
		for(int i = 0; i<mm.crossdocks.size(); i++) {
			if(mm.crossdocks.get(i).uniqueId == uniqueId) return i;
		}
		return -1;
	}

	public static ArrayList<Order> groupToSingleOrders(MainModel mm, ArrayList<Order> a, int ind) {
		ArrayList<Order> ret = new ArrayList<Order>();
		int startInd = mm.orders.size();
		HashSet<Integer> supps = new HashSet<Integer>();
		ArrayList<Integer> supPos = new ArrayList<Integer>();
		Order c;
		for(int i = ind; i<a.size(); i++) {
			if(!supps.contains((c = a.get(i)).supIndex)) {
				supps.add(c.supIndex);
				supPos.add(c.supIndex);
				ret.add(c.clone());
				ret.get(ret.size()-1).orderIndex = startInd++;
			} else {
				ret.get(supPos.indexOf(c.supIndex)).mergeWith(c);
			}
		}
		for(int i = 0; i<ret.size(); i++){
			double chw = ret.get(i).chw;
			ret.get(i).finishMerge(mm.costs.ltl(chw), mm.costs.ltlExp(chw));
		}
		return ret;
	}



	public static ArrayList<Order> sequence(ArrayList<Order> a, String[] seq) {
		ArrayList<Order> ret = new ArrayList<Order>(a.size());
		for(int i = 0; i<seq.length; i++) ret.add(a.get(Integer.parseInt(seq[i])));
		return ret;
	}

	public static ArrayList<Order> sequence(ArrayList<Order> a, int[] seq) {
		ArrayList<Order> ret = new ArrayList<Order>(a.size());
		for(int i = 0; i<seq.length; i++) ret.add(a.get(seq[i]));
		return ret;
	}

	public static double calcActionsCost(ArrayList<Action> a) {
		double ret = 0;
		for(Action act : a) ret += act.cost;
		return ret;
	}

	public static double calcActionsCost(ArrayList<Action> a, boolean tCost) {
		double ret = 0;
		for(Action act : a) ret += act.getCost(tCost);
		return ret;
	}

	public static ArrayList<Order> extractOrdersByDate(ArrayList<Order> a, Date d) {
		ArrayList<Order> ret = new ArrayList<Order>();
		for(int i = 0; i<a.size(); i++){
			if(sameDay(a.get(i).deliveryDate, d)) ret.add(a.get(i));
		}
		return ret;
	}

	public static boolean hasMrtrAction(ArrayList<Action> a) {
		for(int i = 0; i<a.size(); i++) if(a.get(i).type == 3) return true;
		return false;
	}

	public static boolean sameDay(Date a, Date b) {
		Calendar cal1 = Calendar.getInstance();
		Calendar cal2 = Calendar.getInstance();
		cal1.setTime(a);
		cal2.setTime(b);
		return (cal1.get(Calendar.DAY_OF_YEAR) == cal2.get(Calendar.DAY_OF_YEAR) &&
				cal1.get(Calendar.YEAR) == cal2.get(Calendar.YEAR));
	}

	public static ArrayList<String> extractCoords(ArrayList<?> list, String fname) {
		ArrayList<String> ret = new ArrayList<String>();
		try {
			for(int i = 0; i<list.size(); i++) ret.add((String)list.get(i).getClass().getField(fname).get(list.get(i)));
		} catch (Exception e) {
			LG.writeToConsole(e.toString());
		}
		return ret;
	}

	public static ArrayList<Order> groupBySuppliers(MainModel mm, ArrayList<Order> a, Date d) {
		ArrayList<Order> ret = new ArrayList<Order>();
		ArrayList<Integer> inds = new ArrayList<Integer>();
		HashSet<Integer> supsDone = new HashSet<Integer>();
		for(int i = 0; i<a.size(); i++) {
			if(!sameDay(d, a.get(i).plannedDate)) continue;
			else if(!supsDone.contains(a.get(i).supIndex)) {
				supsDone.add(a.get(i).supIndex);
				inds.add(a.get(i).supIndex);
				ret.add(a.get(i));
			} else {
				ret.get(inds.indexOf(a.get(i).supIndex)).mergeWith(a.get(i));
			}
		}
		for(Order o : ret) o.finishMerge(mm.costs.ltl(o.chw), mm.costs.ltlExp(o.chw));
		return ret;
	}

	public static void leadTimeAnalysis(MainModel mm, ArrayList<Order> ords, int numberOfDays) {
		//ords might be redundant, because of MainModel's existence
		//updates the feasibleOptions list in MainModel
		mm.feasibleOptions = new ArrayList<boolean[][]>();
		//do the procedure for the given number of days in the future
		//calculate the number of days left to be delivered, for each order:
		int[] daysLeft = daysLeftArray(ords, mm.decisionDay);
		//boolean array to indicate which routes can be used in each order:
		int optionCount = 2 + mm.crossdocks.size()*2;
		//assign values for 3PLTR and MRTR:
		boolean[][][] toAdd = new boolean[optionCount][][];
		toAdd[0] = new boolean[numberOfDays][];
		toAdd[1] = new boolean[numberOfDays][];
		for(int i = 0; i<numberOfDays; i++) {
			toAdd[0][i] = new boolean[ords.size()];
			toAdd[1][i] = new boolean[ords.size()];
			for(int j = 0; j<ords.size(); j++) {
				toAdd[0][i][j] = daysLeft[j] >= mm.suppliers.get(ords.get(j).supIndex).leadTimeToCustomer(ords.get(j).customerIndex) + i;
				//ASSUMING milkrun = 3pl
				toAdd[1][i][j] = toAdd[0][i][j];
				for(int k = 2; k<optionCount; k += 2) {
					toAdd[k][i][j] = daysLeft[j] >= mm.minimumDaysThroughCrossdock3PL(ords.get(j), (k/2) - 1) + i;
					toAdd[k+1][i][j] = daysLeft[j] >= mm.minimumDaysThroughCrossdockMR(ords.get(j), (k/2) - 1) + i;
				}
			}
		}
		//updateFeasibleOptions array
		for(int i = 0; i<optionCount; i++) {
			mm.feasibleOptions.add(toAdd[i]);
		}
		divideIntoDays(mm, ords);
	}

	public static void divideIntoDays(MainModel mm, ArrayList<Order> ords) {
		//last one are the orders to be delivered by express
		int dayCount = mm.feasibleOptions.get(0).length;
		//move to the earliest day possible:
		HashSet<Integer> addedVals = new HashSet<Integer>();
		for(int i = 0; i<ords.size(); i++) {
			for(int j = 0; j<dayCount; j++) {
				if(isFeasible(mm.feasibleOptions, j, i)) {
					addedVals.add(i);
					ords.get(i).setPlannedDate(addDays(mm.decisionDay, j));
					ords.get(i).setExpress(false);
					break;
				}
			}
		}
		//put the remaining ones into express array:
		for(int i = 0; i<ords.size(); i++) {
			if(!addedVals.contains(i)) ords.get(i).setExpress(true);
		}
	}

	public static Date toDate(LocalDate a) {
		return java.sql.Date.valueOf(a);
	}

	public static LocalDate toLocalDate(Date a) {
		return a.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
	}

	public static Date addDays(Date a, int days) {
		return toDate(toLocalDate(a).plusDays(days));
	}

	public static boolean isFeasible(ArrayList<boolean[][]> feasArr, int day, int ordIndex) {
		for(int i = 0; i<feasArr.size(); i++) {
			if(feasArr.get(i)[day][ordIndex]) return true;
		}
		return false;
	}

	public static int[] daysLeftArray(ArrayList<Order> ords, Date decDay) {
		int[] ret = new int[ords.size()];
		for(int i = 0; i<ret.length; i++) {
			ret[i] = daysBetween(decDay, ords.get(i).deliveryDate);
		}
		return ret;
	}

	public static int daysBetween(Date d1, Date d2) {
		//d2 > d1
	    long diff = d2.getTime() - d1.getTime();
	    return (int)TimeUnit.DAYS.convert(diff, TimeUnit.MILLISECONDS);
	}
	
	public static String toStringExcelFormat(MainModel mm, ArrayList<Action> orders, String sep, String decimal) {
		String ret = orders.get(0).getHeader(sep) + "\n";
		for(int i = 0; i<orders.size(); i++) {
			ret += orders.get(i).toStringExcelFormat(mm, sep, decimal);
		}
		return ret;
	}
	
	public static ArrayList<Order> extractExpressOrders(ArrayList<Order> ords, boolean isExpress) {
		ArrayList<Order> ret = new ArrayList<Order>();
		for(int i = 0; i<ords.size(); i++) if(ords.get(i).isExpress == isExpress) ret.add(ret.get(i));
		return ret;
	}
	
	public static boolean byteArrayEqual(byte[] a, byte[] b) {
		if(a.length != b.length) return false;
		for(int i = 0; i<a.length; i++) if(a[i] != b[i]) return false;
		return true;
	}
    
    public static String getLocalIP() {
    	try {
	        InetAddress inetAddress = InetAddress.getLocalHost();
	        return inetAddress.getHostAddress();
    	} catch(Exception e) {
    		e.printStackTrace();
    		return null;
    	}
    }
    
    public static ArrayList<File> getAllFiles(final File folder) {
    	ArrayList<File> ret = new ArrayList<File>();
    	for (final File fileEntry : folder.listFiles()) {
	        if (fileEntry.isDirectory()) {
	        	ret.addAll(getAllFiles(fileEntry));
	        } else {
	        	ret.add(fileEntry);
	        }
	    }
	    return ret;
    }
    
    public static ArrayList<Action> getAllActionsExcept(ArrayList<Action> acts, int actionIndex) {
    	ArrayList<Action> ret = new ArrayList<Action>();
    	for(int i = 0; i<acts.size(); i++) if(i != actionIndex) ret.add(acts.get(i));
    	return ret;
    }
    
    public static String getExcelFormat(MainModel mm, ArrayList<Action> acts, String sep, String delimiter) {
    	String ret = acts.get(0).getHeader(sep) + "\n";
    	for(int i = 0; i<acts.size(); i++) {
    		ret += acts.get(i).toStringExcelFormatV3(mm, sep, delimiter, tools.getAllActionsExcept(acts, i));
    	}
    	return ret;
    }
    
    public static String calcHiddenCost(MainModel mm, ArrayList<Action> acts, int xdcIndex, double chw) {
    	String ret = "";
    	double totChwInXdc = chw, truckCost = findFtlCost(acts);
    	for(int i = 0; i<acts.size(); i++) {
    		if(acts.get(i).type == 4) continue;
    		if(acts.get(i).toXDC == xdcIndex) {
    			for(int j = 0; j<acts.get(i).orders.size(); j++) {
    				totChwInXdc += acts.get(i).orders.get(j).chw;
    			}
    		}
    	}
    	return (truckCost/totChwInXdc)*chw + "";
    }
    
    public static double findFtlCost(ArrayList<Action> acts) {
    	for(int i = 0; i<acts.size(); i++) if(acts.get(i).type == 4) return acts.get(i).cost;
    	return 0;
    }
    
    public static void openExcelFile(String path) {
    	try {
    		Runtime.getRuntime().exec(new String[] {"cmd", "/K", "start excel " + path});
    	} catch(Exception e) {
    		e.printStackTrace();
    	}
    }

	public static long getLastModifiedDate(URI file) {
		File f = new File(file);
		System.out.println(f.getAbsolutePath());
		return f.lastModified();
	}

	public static byte[] readFileIntoByteArray(URI file) {
		File f = new File(file);
		try {
			return Files.readAllBytes(f.toPath());
		} catch (IOException e) {
			e.printStackTrace();
			return new byte[0];
		}
	}

	public static String readFileIntoString(String fileDir) {
		return new String(readFileIntoByteArray(stringToURI(fileDir)));
	}

	public static void writeToFileArray(URI file, byte[] toWrite) {
		File f = new File(file);
		try (FileOutputStream fout = new FileOutputStream(f)){
			fout.write(toWrite);
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	public static Date readDateFromReportLine(String line, String delimiter) {
		return strDate(line.split(delimiter)[6]);
	}

	public static String readSupplierFromReportLine(String line, String delimiter) {
		return line.split(delimiter)[0];
	}

	public static String readTypeFromReportLine(String line, String delimiter) {
		return line.split(delimiter)[2];
	}

	public static double readCollectionCostFromReportLine(String line, String delimiter) {
		try {
			return Double.parseDouble(line.split(delimiter)[4]);
		} catch (NumberFormatException e) {
			return -1;
		}
	}

	public static LatLong toLatLong(String coordinates, String delimiter) {
		return new LatLong(Double.parseDouble(coordinates.split(delimiter)[0]), Double.parseDouble(coordinates.split(delimiter)[1]));
	}

	public static String repeatStr(String str, int times) {
		return new String(new char[times]).replace("\0", str);
	}

	public static boolean isHeader(String s, String delimiter) {
		return new Action().getHeader(delimiter).compareTo(s) == 0;
	}

	public static void fileCopy(String fromFile, String toFile) {
		//read contents of file:
		String contents = new util().readContents(fromFile);
		//write into the file
		new util().writeToFile(toFile, contents);
	}

	public static void removeFileFromDataCSV(String dir) {
		dir = (dir.contains("DataCSV") ? dir : System.getProperty("user.dir") + "/DataCSV/" + dir);
		removeFile(dir);
	}

	public static void removeFile(String fileToRemove) {
		try {
			File f = new File(fileToRemove);
			f.delete();
		} catch (Exception e) {
			//file was not there
			System.out.println("Tried to remove " + fileToRemove + " but it wasn't there.");
		}
	}

	public static String readLine(Socket s, Crypt crypt) {
		return crypt.decryptToString(readLine(s));
	}

	public static String readLine(Socket s) {
		try {
			return (new BufferedReader(new InputStreamReader(s.getInputStream()))).readLine();
		} catch(Exception e) {
			e.printStackTrace();
		}
		return null;
	}

	public static void println(Socket s, String cont) {
		try {
			(new PrintWriter(s.getOutputStream())).println(cont);
		} catch(Exception e) {
			e.printStackTrace();
		}
	}

	public static void println(Socket s, String cont, Crypt cry) {
		println(s, cry.encryptToString(cont));
	}

	public static String readLines(Socket s, String lnd) {
		//reads until line end is seen:
		String ret  = "", line;
		while((line = tools.readLine(s)).compareTo(lnd) != 0) ret += line + "\n";
		return ret;
	}

	public static void createNecessaryDirectories(String path) {
		//get each dir (this might be problematic):
		String[] dirs = path.split(System.getProperty("file.separator"));
		System.out.println("There are " + dirs.length + " many folders between the file and current dir");
		if(dirs.length < 2) return; //file is in root, no need to create folders..
		String currentDir = dirs[0];
		for(int i = 0; i<dirs.length -1; i++) {
			//from the start, check if folder exists
			if(!new File(currentDir).exists()) new File(currentDir).mkdir();
			currentDir += System.getProperty("file.separator") + dirs[i+1];
		}
	}

	public static void sendByteArray(byte[] cont, String ip, int portId) {
		try {
			//create socket:
			Socket s = new Socket(ip, portId);
			//io:
			OutputStream out = s.getOutputStream();
			//hopefully there's no buffer size in outputstream, write it:
			out.write(cont);
			out.close();
			s.close();
		} catch(Exception e) {
			e.printStackTrace();
		}
	}

	public static byte[] fileToPayloadEncrypted(File f, Crypt cry, int lengthBytes) {
		try {
			//read the file into array:
			byte[] fileArray = Files.readAllBytes(f.toPath());
			//encrypt it:
			byte[] encryptedArray = cry.encrypt(fileArray);
			//add the lengthHeader:
			byte[] ret = addLengthHeader(encryptedArray, lengthBytes);
			//return:
			return ret;
		} catch(Exception e) {
			e.printStackTrace();
		}
		return null;
	}

	public static byte[] addLengthHeader(byte[] arr, int lengthBytes) {
		byte[] ret = new byte[arr.length + lengthBytes];
		//find out the length in bytes:
		byte[] lengthHeader = toByteArray(arr.length, lengthBytes);
		//copy it into the ret:
		System.arraycopy(lengthHeader, 0, ret, 0, lengthBytes);
		//copy the arr into the ret:
		System.arraycopy(arr, 0, ret, lengthBytes, arr.length);
		return ret;
	}

	public static byte[] toByteArray(long number, int lengthBytes) {
		return ByteBuffer.allocate(lengthBytes).putLong(number).array();
	}

	public static byte[] readIncomingBytesDecrypt(Socket s, Crypt crypt, int lengthBytes) {
		byte[] encrypted = readIncomingBytes(s, lengthBytes);
		return crypt.decrypt(encrypted);
	}

	public static byte[] readIncomingBytes(Socket s, int lengthBytes) {
		try{
			//initializations:
			byte[] lengthHeader = new byte[lengthBytes];
			InputStream in = s.getInputStream();
			//read lengthBytes:
			readArray(in, lengthHeader);
			//figure out the payload bytes length:
			int payloadBytes = toInt(lengthHeader);
			//this will be returned:
			byte[] ret = new byte[payloadBytes];
			readArray(in, ret);
			return ret;
		} catch (IOException e) {
			System.out.println("Could not get Stream of socket: " + s.getInetAddress().getHostAddress());
		}
		return null;
	}

	public static void readArray(InputStream in, byte[] into) {
		readArray(in, into, 0, into.length);
	}

	public static void readArray(InputStream in, byte[] into, int start, int length) {
		try {
			for(int i = 0; i<length; i++) {
				in.read(into, i + start, 1);
			}
		} catch (IOException e) {
			System.out.println("Error while reading from input stream");
		}
	}

	public static int toInt(byte[] arr) {
		int val = 0;
		for (int i = 0; i < arr.length; i++) {
			val=val<<8;
			val=val|(arr[i] & 0xFF);
		}
		return val;
	}

	public static boolean handleIncomingFile(Socket s, Crypt crypt, int lengthBytes, String[] input) {
		try {
			//parse it
			String path = input[1];
			//create the necessary directories:
			createNecessaryDirectories(path);
			//read & decrypt the incoming payload:
			byte[] toWrite = readIncomingBytesDecrypt(s, crypt, lengthBytes);
			//simply write the file!
			writeToFileArray(stringToURI(path), toWrite);
			//ACK it
			return true;
		} catch (Exception e) {
			//NAK it
			return false;
		}

	}

	public static URI stringToURI(String str) {
		return new File(str).toURI();
	}

	public static ArrayList<Order> pickByOrderIndex(MainModel mainModel, int[] indecies) {
		ArrayList<Order> ret = new ArrayList<>();
		for(int i = 0; i<indecies.length; i++) ret.add(mainModel.getByOrderIndex(indecies[i]));
		return ret;
	}

	public static void updateMainModelConfLine(String confDir, int line, String update) {
		util u = new util();
		String mainModelDir = u.readContents(confDir);
		String[] mainModelContents = u.readContents(mainModelDir).split("\n");
		//update:
		mainModelContents[line] = update;
		//overwrite:
		u.writeToFile(mainModelDir, mainModelContents);
	}

	public static void updateModelConfLine(String confDir, int line, String update) {
		util u = new util();
		String mainModelDir = u.readContents(confDir);
		String[] mainModelContents = u.readContents(mainModelDir).split("\n");
		String modelConfDir = mainModelContents[8];
		String[] modelConfContents = u.readContents(modelConfDir).split("\n");
		modelConfContents[line] = modelConfContents[line].split(",")[0] + "," + update;
		u.writeToFile(modelConfDir, modelConfContents);
	}

	public static String readMainModelConfLine(String confDir, int line) {
		return new util().readContents(new util().readContents(confDir)).split("\n")[line];
	}

	public static String readModelConfLine(String confDir, int line) {
		return new util().readContents(new util().readContents(new util().readContents(confDir)).split("\n")[8]).split("\n")[line].split(",")[1];
	}

	public static void addUniqueSequence(ArrayList<Order> a, ArrayList<Integer> nodes) {
		for(int i = 0; i<a.size(); i++) nodes.add(a.get(i).uniqueSupIndex);
	}

	public static void checkDistanceMatrix(String dmatrix, String supsDir, String xdcDir, String customerDir) {
		//if lastmodified date of any above is sooner than dmatrix, remove dmatrix.
		long dmatrixDate = getLastModifiedDate(dmatrix);
		if(dmatrixDate <= getLastModifiedDate(supsDir) || dmatrixDate <= getLastModifiedDate(xdcDir) || dmatrixDate <= getLastModifiedDate(customerDir)) {
			System.out.println("removed " + dmatrix);
			System.out.println("times: ");
			System.out.println(getLastModifiedDate(supsDir));
			System.out.println(getLastModifiedDate(xdcDir));
			System.out.println(getLastModifiedDate(customerDir));
			System.out.println(getLastModifiedDate(dmatrix));
			removeFile(dmatrix);
		}
	}

	private static long getLastModifiedDate(String dmatrix) {
		return getLastModifiedDate(new File(dmatrix).toURI());
	}
}