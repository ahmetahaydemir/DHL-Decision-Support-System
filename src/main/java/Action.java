/**
 * @(#)Action.java
 * types:
 * 0: Orders sent to XDC directly
 * 1: Orders sent to XDC by MR
 * 2: Orders sent to TR directly
 * 3: Orders sent to TR by MR
 * 4: Orders sent to TR from XDC
 * 5: etc, for custom messages about plans
 *
 * Sequence is important in MR types!
 *
 * @ST
 * @version 1.00 2019/2/10
 */
import java.util.ArrayList;
import java.util.Date;

public class Action {

	int type, toXDC = -1;
	double cost;
	Date aDate;
	ArrayList<Order> orders;
	String header = "Supplier Code,Chargeable Weight,Shipment Type,Cumulative Distance if Milkrun (km),Collection Cost,FTL Cost,Date", str;
	String[] types = new String[]{"S-3PL to XDC to TR", "MR from XDC to TR", "S-3PL to TR", "MR to TR", "S-CD to Customer"};

	public Action() {}

	public Action(int type, double cost, Date aDate, ArrayList<Order> a) {
    	this.type = type;
    	this.cost = cost;
    	this.aDate = new Date(aDate.getTime());
    	orders = new ArrayList<Order>(a);
    }

    public Action(int type, String str) {
    	this.type = type;
    	this.str = str;
    	cost = 0;
    }

    public Action(int type, double cost, Date aDate, Order a, int toXDC) {
    	this.type = type;
    	this.cost = cost;
    	this.aDate = new Date(aDate.getTime());
    	orders = new ArrayList<Order>();
    	orders.add(a);
    	this.toXDC = toXDC;
    }

    public Action(int type, double cost, Date aDate, Order a) {
    	this.type = type;
    	this.cost = cost;
    	this.aDate = new Date(aDate.getTime());
    	orders = new ArrayList<Order>();
    	orders.add(a);
    }

    public Action(int type, double cost, Date aDate, ArrayList<Order> a, int toXDC) {
    	this.type = type;
    	this.cost = cost;
    	this.aDate = new Date(aDate.getTime());
    	orders = new ArrayList<Order>(a);
    	this.toXDC = toXDC;
    }

    public Action(int type, double cost, Date aDate, String str) {
    	this.type = type;
    	this.cost = cost;
    	this.aDate = new Date(aDate.getTime());
    	this.str = str;
    }

    public Action(int type, double cost) {
    	this.type = type;
    	this.cost = cost;
    }

    public Action(int type, double cost, int toXDC) {
    	this.type = type;
    	this.cost = cost;
    	this.toXDC = toXDC;
    }

    public Action(int type, double cost, String str) {
    	this.type = type;
    	this.cost = cost;
    }

    public double getCost(boolean isReal) {
    	if(isReal && type == 5) return 0.0;
    	return cost;
    }

    public double getCost() {
    	return cost;
    }
    
    public String toStringExcelFormat(MainModel mm, String sep, String decimal) {
    	try {
    		return toStringExcelFormatV2(mm, sep, decimal);
    	} catch(Exception e) {
    		System.out.println("Error while converting to excel format, here is the normal format:\n");
    		System.out.println(toString(mm));
    	}
    	return toString(mm);
    }
    
    public String toStringExcelFormatV2(MainModel mm, String sep, String decimal) {
    	String ret = "";
    	//calculate distances:
    	String distanceString = "";
    	if(type == 1) {
    		distanceString += tools.calcRouteDistance(mm, orders, mm.crossdocks.get(toXDC).uniqueId) + "\n";
    	} else if(type == 3) {
    		distanceString += tools.calcRouteDistance(mm, orders) + "\n";
    	}
    	for(int i = 0; i<orders.size(); i++) {
    		String chw = orders.get(i).chw + "", costStr = cost + "";
    		costStr = costStr.replaceAll("\\.", decimal);
    		ret += orders.get(i).supName + sep;
    		ret += chw.replaceAll("\\.", decimal) + sep;
    		ret += types[type] + sep;
    		if(type == 1 || (type == 3 && i+1<orders.size())){
    			String part = distanceString.split("\\)")[i+1];
         		ret += part.substring(part.indexOf("(")+1) + sep;
    		}
    		else if(type == 3) ret += "Customer" + sep;
    		else ret += sep;
    		if((type == 4 && i+1 != orders.size()) || ((type == 1 || type == 3) && i+1 != orders.size())) ret += sep;
    		else ret += costStr.replaceAll("\\.", decimal) + sep;
    		ret += tools.dcv(orders.get(i).plannedDate) + "\n";
    	}
    	return ret;
    }
    
    public String toStringExcelFormatV3(MainModel mm, String sep, String decimal, ArrayList<Action> otherActions) {
    	//returns the dhl's format
    	String ret = "";
    	//calculate distances:
    	String distanceString = "";
    	if(type == 1) {
    		distanceString += tools.calcRouteDistance(mm, orders, mm.crossdocks.get(toXDC).uniqueId) + "\n";
    	} else if(type == 3) {
    		distanceString += tools.calcRouteDistance(mm, orders) + "\n";
    	} else if(type == 4) {
    		return "";
    	}
    	String[] types = new String[]{"S-3PL to XDC to TR", "MR from XDC to TR", "S-3PL to TR", "MR to TR"};
    	for(int i = 0; i<orders.size(); i++) {
    		String chw = orders.get(i).chw + "", costStr = cost + "";
    		costStr = costStr.replaceAll("\\.", decimal);
    		ret += orders.get(i).supName + sep;
    		ret += chw.replaceAll("\\.", decimal) + sep;
    		ret += types[type] + sep;
    		if(type == 1 || (type == 3 && i+1<orders.size())) {
    			String part = distanceString.split("\\)")[i+1];
         		ret += part.substring(part.indexOf("(")+1) + sep;
    		}
    		else if(type == 3) ret += "Customer" + sep;
    		else ret += sep;
    		if((type == 4 && i+1 != orders.size()) || ((type == 1 || type == 3) && i+1 != orders.size())) ret += sep;
    		else ret += "XX" + sep;
    		//else ret += costStr.replaceAll("\\.", decimal) + sep;
    		//if(type < 2) ret += tools.calcHiddenCost(mm, otherActions, toXDC, orders.get(i).chw).replaceAll("\\.", decimal) + sep;
			if(type < 2) ret += "XX" + sep;
    		else ret += sep;
    		ret += tools.dcv(orders.get(i).plannedDate) + "\n";
    	}
    	return ret;
    }
    
    public String getHeader(String sep) {
    	return header.replaceAll(",", sep);
    }
    
    public String toString(MainModel mm) {
    	//xdc mr starts at the xdc
    	if(str != null) return str;
    	if(type == 5) return str;
    	String ret = tools.SEP + "ACTION, Orders:\n";
    	double w = 0, v = 0, l = 0, chw = 0;
    	String[] types = new String[]{"DIRECTLY TO XDC", "MR FROM XDC", "DIRECTLY TO TR", "MR TO TR", "TR FROM XDC"};
    	for(int i = 0; i<orders.size(); i++) {
    		ret += orders.get(i).toString() + "\n";
    		w += orders.get(i).weight;
    		v += orders.get(i).volume;
    		l += orders.get(i).ldm;
    		chw += orders.get(i).chw;
    	}
    	ret += "TYPE: " + types[type] + "\nCOST: " + cost + "\nDATE: " + tools.dcv(aDate) + "\n";
    	ret += "W:"+w+"\tV:"+v+"\tL:"+l+"\tCHW:"+chw+"\n";
    	//print if mr route:
    	if(type == 1) {
    		ret += tools.calcRouteDistance(mm, orders, mm.crossdocks.get(toXDC).uniqueId) + "\n";
    	} else if(type == 3) {
    		ret += tools.calcRouteDistance(mm, orders) + "\n";
    	}
    	return ret;
    }

    public String toStringOld(MainModel mm) {
    	//xdc mr ends in the xdc
    	if(str != null) return str;
    	if(type == 5) return str;
    	String ret = tools.SEP + "ACTION, Orders:\n";
    	double w = 0, v = 0, l = 0, chw = 0;
    	String[] types = new String[]{"DIRECTLY TO XDC", "MR TO XDC", "DIRECTLY TO TR", "MR TO TR", "TR FROM XDC"};
    	for(int i = 0; i<orders.size(); i++) {
    		ret += orders.get(i).toString() + "\n";
    		w += orders.get(i).weight;
    		v += orders.get(i).volume;
    		l += orders.get(i).ldm;
    		chw += orders.get(i).chw;
    	}
    	ret += "TYPE: " + types[type] + "\nCOST: " + cost + "\nDATE: " + tools.dcv(aDate) + "\n";
    	ret += "W:"+w+"\tV:"+v+"\tL:"+l+"\tCHW:"+chw+"\n";
    	//print if mr route:
    	if(type == 1) {
    		ret += tools.calcRouteDistance(mm, orders, mm.crossdocks.get(toXDC).uniqueId) + "\n";
    	} else if(type == 3) {
    		ret += tools.calcRouteDistance(mm, orders) + "\n";
    	}
    	return ret;
    }
}