/**
 * @(#)Cost.java
 *
 * ltlRate, ltlExpRate, ltlMin, ltlExpMin, ftl, ftlExp, mrtrCostType, xdc1MrCostType, xdc2MrCostType...
 * cost type: kmlimit, kmrate, rateApplyPoint
 *
 * @ST
 * @version 1.00 2019/2/10
 */
import java.util.ArrayList;

public class Cost {

	ArrayList<Double> ltlRates, ltlExpRates, ltlMins, ltlExpMins, ftls, ftlExps;
	ArrayList<distCostI> dcost;
	ArrayList<String> names, countries;
	boolean no3PLTR = false;

	public Cost() {
		names = new ArrayList<String>();
		ltlRates = new ArrayList<Double>();
		ltlExpRates = new ArrayList<Double>();
		ltlMins = new ArrayList<Double>();
		ltlExpMins = new ArrayList<Double>();
		ftls = new ArrayList<Double>();
		ftlExps = new ArrayList<Double>();
		dcost = new ArrayList<distCostI>();
		countries = new ArrayList<>();
	}

    public Cost(ArrayList<String> names, ArrayList<Double> ltlRates, ArrayList<Double> ltlExpRates,
    			ArrayList<Double> ltlMins, ArrayList<Double> ltlExpMins, ArrayList<Double> ftls,
    			ArrayList<Double> ftlExps, ArrayList<distCostI> dcost, ArrayList<String> countries) {
    	this.names = new ArrayList<String>(names);
    	this.ltlRates = new ArrayList<Double>(ltlRates);
    	this.ltlExpRates = new ArrayList<Double>(ltlExpRates);
    	this.ltlMins = new ArrayList<Double>(ltlMins);
    	this.ltlExpMins = new ArrayList<Double>(ltlExpMins);
    	this.ftls = new ArrayList<Double>(ftls);
    	this.ftlExps = new ArrayList<Double>(ftlExps);
    	this.dcost = new ArrayList<distCostI>(dcost);
    	this.countries = new ArrayList<>(countries);
    }
    
    public void setNo3PLTR(boolean no3PLTR) {
    	this.no3PLTR = no3PLTR;
    }

    public Cost clone() {
    	Cost ret = new Cost(names, ltlRates, ltlExpRates, ltlMins, ltlExpMins, ftls, ftlExps, dcost, countries);
    	return ret;
    }

    public void addName(String name) {
    	names.add(name);
    }

    public void addLtlRate(double ltlRate) {
    	ltlRates.add(ltlRate);
    }

    public void addLtlExpRate(double ltlExpRate) {
    	ltlExpRates.add(ltlExpRate);
    }

    public void addLtlMin(double ltlMin) {
    	ltlMins.add(ltlMin);
    }

    public void addLtlExpMin(double ltlExpMin) {
    	ltlExpMins.add(ltlExpMin);
    }

    public void addFtl(double ftl) {
    	ftls.add(ftl);
    }

    public void addFtlExp(double ftlExp) {
    	ftlExps.add(ftlExp);
    }

    public void addRates(String name, String country, double ltlRate, double ltlExpRate, double ltlMin,
    					 double ltlExpMin, double ftl, double ftlExp) {
    	addName(name);
    	addLtlRate(ltlRate);
    	addLtlExpRate(ltlExpRate);
    	addLtlMin(ltlMin);
    	addLtlExpMin(ltlExpMin);
    	addFtl(ftl);
    	addFtlExp(ftlExp);
    	addCountry(country);
    }

	private void addCountry(String country) {
		countries.add(country);
	}

	public int getNameInd(String costName) {
    	return names.indexOf(costName);
    }

    public double ltl(Order ord) {
    	return ltl(ord.chw, ord.costIndex) * (no3PLTR ? 1000000 : 1);
    }

    public double ltlExp(Order ord) {
    	return ltlExp(ord.chw, ord.costIndex) * (no3PLTR ? 1000000 : 1);
    }

    public double ftl(Order ord) {
    	return ftl(ord.costIndex);
    }

    public double ltl(double chw) {
    	return ltl(chw, 0);
    }

    public double ltlExp(double chw) {
    	return ltlExp(chw, 0);
    }

    public double ltl(double chw, int ind) {
    	if(no3PLTR) return 1000000;
    	return Math.min(Math.max(ltlRates.get(ind)*chw, ltlMins.get(ind)), ftls.get(ind));
    }

    public double ltlExp(double chw, int ind) {
    	if(no3PLTR) return 1000000;
    	return Math.min(Math.max(ltlExpRates.get(ind)*chw, ltlExpMins.get(ind)), ftlExps.get(ind));
    }

    public double ftl(int ind) {
    	return ftls.get(ind);
    }
    
    public double ftl() {
    	return ftls.get(0);
    }

    public double distCost(double dist) {
    	return distCost(dist, 0);
    }

    public double distCost(double dist, int index) {
    	return dcost.get(index).getCost(dist);
    }

    public void addCost(double kmLimit, double kmRate, double rateApplyPoint) {
    	distCostI tmp = (dist) -> (dist > kmLimit ? (dist - rateApplyPoint) : 0)*kmRate;
    	dcost.add(tmp);
    }

	public String getCountry(Order order) {
		return "";
	}

	public String getCountry(int index) {
		return countries.get(index);
	}

    interface distCostI {
    	double getCost(double dist);
    }
}