/**
 * @(#)MainModel.java
 *
 * distanceMatrix:
 * suppliers_uniqueId < crossdocks_uniqueId
 *
 * format:
 * 0: decisionDay (dd/MM/yyyy) *
 * 1: seperator *
 * 2: ordersDir *
 * 3: customersDir *
 * 4: suppliersDir *
 * 5: crossdocksDir *
 * 6: costsDir *
 * 7: historymodelDir *
 * 8: modelConfigurationDir *
 * 9: heuristicsConfigurationDir *
 * 10: distanceMatrixDir *
 * 11: 1 to make 3PLTR illegal, anything else for otherwise
 * 12: 1 to make Mr across countries illegal, anything else for otherwise
 * 13: 1 to enable elitism
 * 14: 0 for no change, 1 to enable truncated, 2 to enable tournament (for survivor)
 * 15: 0 for no change, 1 to enable truncated, 2 to enable tournament (for offspring)
 *
 * @ST
 * @version 1.00 2019/2/10
 */
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Date;

public class MainModel {

	ArrayList<Order> orders;
	ArrayList<Customer> customers;
	ArrayList<Supplier> suppliers;
	ArrayList<Crossdock> crossdocks;
	ArrayList<Action> actions;

	Cost costs;
	HistoryModel history;
	ModelConfiguration modelConfig;
	HeuristicsConfiguration heuConfig;

	double[][] distanceMatrix;
	Date decisionDay;
	int clusterSize, survivorType, offspringType;
	int[] xdcIndecies;
	HashSet<Integer> xdcDirectIds;
	boolean no3PLTR, noCrossMr, elitism;
	ArrayList<boolean[][]> feasibleOptions;

	int iterationCount = 0;
	double bestCost = Double.MAX_VALUE;

	public MainModel() {
		feasibleOptions = new ArrayList<>();
	}

	public MainModel(ArrayList<Order> orders, ArrayList<Customer> customers, ArrayList<Supplier> suppliers,
					 ArrayList<Crossdock> crossdocks, ArrayList<Action> actions, Cost costs,
					 HistoryModel history, ModelConfiguration modelConfig, HeuristicsConfiguration heuConfig,
					 double[][] distanceMatrix, Date decisionDay, int clusterSize, HashSet<Integer> xdcDirectIds,
					 int[] xdcIndecies, ArrayList<boolean[][]> feasibleOptions, boolean no3PLTR, boolean noCrossMr,
					 boolean elitism, int survivorType, int offspringType) {
		this.orders = new ArrayList<Order>(orders);
		this.customers = new ArrayList<Customer>(customers);
		this.suppliers = new ArrayList<Supplier>(suppliers);
		this.crossdocks = new ArrayList<Crossdock>(crossdocks);
		this.actions = new ArrayList<Action>(actions);
		this.costs = costs.clone();
		this.history = history.clone();
		this.modelConfig = modelConfig.clone();
		this.heuConfig = heuConfig.clone();
		this.decisionDay = new Date(decisionDay.getTime());
		this.distanceMatrix = new double[distanceMatrix.length][];
		for(int i = 0; i<distanceMatrix.length; i++) {
			this.distanceMatrix[i] = new double[distanceMatrix[i].length];
			System.arraycopy(distanceMatrix[i], 0, this.distanceMatrix[i], 0, distanceMatrix[i].length);
		}
		this.clusterSize = clusterSize;
		this.xdcDirectIds = new HashSet<Integer>(xdcDirectIds);
		this.xdcIndecies = new int[clusterSize-2];
		System.arraycopy(xdcIndecies, 0, this.xdcIndecies, 0, xdcIndecies.length);
		this.feasibleOptions = new ArrayList<boolean[][]>(feasibleOptions);
		this.no3PLTR = no3PLTR;
		this.noCrossMr = noCrossMr;
		this.elitism = elitism;
		this.survivorType = survivorType;
		this.offspringType = offspringType;
	}

	public MainModel clone() {
		return new MainModel(orders, customers, suppliers, crossdocks, actions, costs, history, modelConfig, heuConfig,
				distanceMatrix, decisionDay, clusterSize, xdcDirectIds, xdcIndecies, feasibleOptions,
				no3PLTR, noCrossMr, elitism, survivorType, offspringType);
	}

	public String getCostName(String supCode) {
		return suppliers.get(getSupIndex(supCode)).costName;
	}

	public String getCostCountry(String supCostName) {
		return costs.getCountry(costs.getNameInd(supCostName));
	}

	//delet this
	public void updateBestBound(double newCost) {
		bestCost = Math.min(newCost, bestCost);
	}

	public void updateIter() {
		iterationCount++;
	}

	public double[] peekInfo() {
		return new double[]{bestCost, (double) iterationCount};
	}

	public int getZipcode(String supCode) {
		for(int i = 0; i<suppliers.size(); i++) {
			if(suppliers.get(i).code.compareTo(supCode) == 0) return suppliers.get(i).zipcode;
		}
		LG.writeToConsole("Could not find supplier with code " + supCode);
		return -1;
	}

	public int getCustIndex(String custName) {
		for(int i = 0; i<customers.size(); i++) {
			if(customers.get(i).name.compareTo(custName) == 0) return i;
		}
		return -1;
	}

	public int minimumDaysThroughCrossdock3PL(Order a, int xdcId) {
		int daysToGoXDC = crossdocks.get(xdcId).getLeadTime3PL(a);
		int ret = daysToGoXDC;
		//days to go from xdc to tr
		ret += crossdocks.get(xdcId).getLeadTimeToCustomer(a.customerIndex);
		return ret;
	}

	public int minimumDaysThroughCrossdockMR(Order a, int xdcId) {
		/* Assumption: milkrun is shorter because collection isn't priortized
		 */
		return crossdocks.get(xdcId).getLeadTimeToCustomer(a.customerIndex) + 1;
	}

	public void setNoCrossMr(boolean noCrossMr) {
		this.noCrossMr = noCrossMr;
	}

	public void setSurvivorType(int survivorType) {
		this.survivorType = survivorType;
	}

	public void setOffspringType(int offspringType) {
		this.offspringType = offspringType;
	}

	public void setElitism(boolean elitism) {
		this.elitism = elitism;
	}

	public void setNo3PLTR(boolean no3PLTR) {
		this.no3PLTR = no3PLTR;
	}

	public void setClusterSize() {
		clusterSize = 2;
		xdcDirectIds = new HashSet<Integer>();
		for(int i = 0; i<crossdocks.size(); i++){
			clusterSize += crossdocks.get(i).s + 1;
			xdcDirectIds.add(clusterSize-3);
		}
		xdcIndecies = new int[clusterSize-2];
		int k = 0;
		for(int i = 0; i<crossdocks.size(); i++) {
			xdcIndecies[k++] = i;
			for(int j = 0; j<crossdocks.get(i).s; j++) xdcIndecies[k++] = i;
		}
	}

	public boolean isDirectXDC(int ind) {
		return xdcDirectIds.contains(ind);
	}

	public int getXdcId(int ind) {
		return xdcIndecies[ind];
	}

	public void setOrders(ArrayList<Order> orders) {
		this.orders = new ArrayList<Order>(orders);
	}

	public void setCustomers(ArrayList<Customer> customers) {
		this.customers = new ArrayList<Customer>(customers);
	}

	public void setSuppliers(ArrayList<Supplier> suppliers) {
		this.suppliers = new ArrayList<Supplier>(suppliers);
	}

	public void setCrossdocks(ArrayList<Crossdock> crossdocks) {
		this.crossdocks = new ArrayList<Crossdock>(crossdocks);
	}

	public void setActions(ArrayList<Action> actions) {
		this.actions = new ArrayList<Action>(actions);
	}

	public void setCosts(Cost costs) {
		this.costs = costs.clone();
	}

	public void setHistory(HistoryModel history) {
		this.history = history.clone();
	}

	public void setModelConfig(ModelConfiguration modelConfig) {
		this.modelConfig = modelConfig.clone();
	}

	public void setHeuristicsConfiguration(HeuristicsConfiguration heuConfig) {
		this.heuConfig = heuConfig.clone();
	}

	public void setDistanceMatrix(double[][] distanceMatrix) {
		this.distanceMatrix = new double[distanceMatrix.length][];
		for(int i = 0; i<distanceMatrix.length; i++) {
			this.distanceMatrix[i] = new double[distanceMatrix[i].length];
			System.arraycopy(distanceMatrix[i], 0, this.distanceMatrix[i], 0, distanceMatrix[i].length);
		}
	}

	public void setDecisionDay(Date decisionDay) {
		this.decisionDay = new Date(decisionDay.getTime());
	}

	public int getSupIndex(String a) {
		for(int i = 0; i<suppliers.size(); i++) {
			if(suppliers.get(i).code.compareTo(a) == 0) return i;
		}
		return -1;
	}

	public int getUniqueSupIndex(int supIndex) {
		return suppliers.get(supIndex).uniqueId;
	}

	public int getCustomerIndex(String a) {
		for(int i = 0; i<customers.size(); i++) {
			if(customers.get(i).name.compareTo(a) == 0) return i;
		}
		return -1;
	}

	public double collectionCost(double chw, int zipcode, int toxdc) {
		return crossdocks.get(toxdc).rates.getCost(chw, zipcode);
	}

	public double XDCMrCostEnding(ArrayList<Order> a, int xdcIndex) {
		//xdc is the ending point
		return costs.distCost(route(a)[0] + distanceMatrix[suppliers.get(a.get(a.size()-1).supIndex).uniqueId][crossdocks.get(xdcIndex).uniqueId], xdcIndex+1);
	}

	public double XDCMrCostBeginning(ArrayList<Order> a, int xdcIndex) {
		//xdc is the starting point
		return costs.distCost(route(a)[0] + distanceMatrix[crossdocks.get(xdcIndex).uniqueId][suppliers.get(a.get(0).supIndex).uniqueId], xdcIndex+1);
	}

	public double trMrCost(ArrayList<Order> a) {
		//the node array:
		ArrayList<Integer> nodes = new ArrayList<>();
		//initialize the nodes:
		tools.addUniqueSequence(a, nodes);
		//add the customer's index (THIS MAKES IT NO LONGER SUITABLE FOR MULTIPLE CUSTOMERS, i suppose)
		nodes.add(a.get(0).uniqueCustIndex);
		double[] costArr = route(a, nodes);
		return costs.distCost(costArr[0]) + costArr[1];
	}

	public double[] route(ArrayList<Order> a) {
		//normal route, going from a to directly end point:
		double[] ret = new double[2];
		ret[0] = 0;
		ret[1] = costs.ftl(a.get(0).costIndex);
		for(int i = 1; i<a.size(); i++) {
			ret[0] += distanceMatrix[suppliers.get(a.get(i-1).supIndex).uniqueId][suppliers.get(a.get(i).supIndex).uniqueId];
			ret[1] = Math.max(ret[1], costs.ftl(a.get(i).costIndex));
		}
		return ret;
	}

	public double[] route(ArrayList<Order> a, ArrayList<Integer> b) {
		//the sequence in which the nodes are visited is b
		//ret[0] = deviated distance
		//ret[1] truck cost
		double[] ret = new double[2];
		ret[0] = 0;
		ret[1] = costs.ftl(a.get(0).costIndex);
		for(int i = 1; i<a.size(); i++) {
			ret[1] = Math.max(ret[1], costs.ftl(a.get(i).costIndex));
		}
		for(int i = 0; i<b.size()-1; i++) {
			//accumulated distance
			ret[0] += distanceMatrix[b.get(i)][b.get(i+1)];
		}
		//deviated distance = acc distance, ret[0] - the distance to go from 0 to end:
		ret[0] = ret[0] - distanceMatrix[b.get(0)][b.get(b.size()-1)];
		return ret;
	}

	public String getCustomerCoords(int i) {
		return customers.get(i).coordinates;
	}

	public String getCustomerCoords() {
		return getCustomerCoords(0);
	}

	public String getSupplierCoords(String supName) {
		return suppliers.get(getSupIndex(supName)).coordinates;
	}

	public String getXdcCoords(int i) {
		return crossdocks.get(i).coordinates;
	}

	public String getXdcCoords() {
		return getXdcCoords(0);
	}

	public String getCustomerName() {
		return getCustomerName(0);
	}

	public String getCustomerName(int i) {
		return customers.get(i).name;
	}

	public Order getByOrderIndex(int index) {
		//just to be safe.
		if(orders.get(index).orderIndex != index) {
			for(int i = 0; i<orders.size(); i++) if(orders.get(i).orderIndex == index) return orders.get(i);
		} else {
			return orders.get(index);
		}
		System.out.println("Could not find the order with index " + index);
		return null;
	}

	public int getUniqueCustIndex(int customerIndex) {
		return customers.get(customerIndex).uniqueId;
	}
}