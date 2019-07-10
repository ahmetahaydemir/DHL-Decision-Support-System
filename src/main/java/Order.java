/**
 * @(#)Order.java
 *
 * deliveryDate = dd/MM/yyyy
 *
 * format:
 * orderCode, supCode, customerName, plannedDate, deliveryDate,
 * width, length, height, stackability, pallets,
 * weight, isExpress (express/other)
 * @ST
 * @version 1.00 2019/2/8
 */
import java.util.Date;

public class Order {

    int supIndex, zipcode, pallets, stackability, orderIndex, customerIndex, costIndex, uniqueSupIndex, uniqueCustIndex;
	double width, length, height, weight, volume, ldm, pltr, pltrExp, chw, ldmRef;
	Date deliveryDate, plannedDate;
	String supName, customerName, orderCode, supCode, costName, costCountry;
	boolean isExpress;

    public Order(int orderIndex) {
    	this.orderIndex = orderIndex;
    }

    public Order(int supIndex, int zipcode, int orderIndex, int customerIndex, int costIndex, int uniqueSupIndex,
    			 int uniqueCustIndex, double weight, double volume, double ldm, double pltr, double pltrExp,
    			 double chw, Date plannedDate, Date deliveryDate, String supName, String customerName,
    			 String orderCode, String supCode, String costName, String costCountry, boolean isExpress) {
		//constructor for orderset
		this.supIndex = supIndex;
		this.zipcode = zipcode;
		this.orderIndex = orderIndex;
		this.customerIndex = customerIndex;
		this.costIndex = costIndex;
		this.uniqueSupIndex = uniqueSupIndex;
		this.uniqueCustIndex = uniqueCustIndex;
		this.weight = weight;
		this.volume = volume;
		this.ldm = ldm;
		this.pltr = pltr;
		this.pltrExp = pltrExp;
		this.chw = chw;
		this.deliveryDate = new Date(deliveryDate.getTime());
		this.plannedDate = new Date(plannedDate.getTime());
		this.supName = supName;
		this.customerName = customerName;
		this.orderCode = orderCode;
		this.supCode = supCode;
		this.costName = costName;
		this.isExpress = isExpress;
		this.costCountry = costCountry;
	}

	public Order clone() {
		return new Order(supIndex, zipcode, orderIndex, customerIndex, costIndex, uniqueSupIndex,
						uniqueCustIndex, weight, volume, ldm, pltr, pltrExp, chw, plannedDate,
						 deliveryDate, supName, customerName, orderCode, supCode,
						 costName, costCountry, isExpress);
	}

	public void setCostCountry(String costCountry) {
		this.costCountry = costCountry;
	}

	public void setCostName(String costName) {
		this.costName = costName;
	}

	public void setExpress(boolean isExpress) {
		this.isExpress = isExpress;
	}

	public void mergeWith(Order a) {
		weight += a.weight;
		volume += a.volume;
		ldm += a.ldm;
		chw += a.chw;
		if(a.plannedDate.compareTo(plannedDate) < 0) plannedDate = new Date(a.plannedDate.getTime());
		orderCode = orderCode.substring(0, orderCode.length()-1) + "|" + a.orderCode + "]";
	}

	public void finishMerge(double pltr, double pltrExp) {
		this.pltr = pltr;
		this.pltrExp = pltrExp;
	}

	public String toString() {
		return "[Order] ID: " + orderIndex + ", SupIND: " + supIndex +
				", W: " + weight + ", V: " + volume + ", L: " + ldm +
				", CHW: " + chw + ", OIND: " + orderCode + ", Ddate: " + 
				tools.dcv(deliveryDate) + " Country: " + costName;
	}

	public String toStringFile(String del) {
		String ret = "";
		ret += orderCode;
		ret += del + supCode;
		ret += del + customerName;
		ret += del + tools.dcv(plannedDate);
		ret += del + tools.dcv(deliveryDate);
		ret += del + width + del + length + del + height;
		ret += del + stackability;
		ret += del + pallets;
		ret += del + weight;
		ret += del + ldmRef;
		return ret;
	}

    public void setup() {
    	volume = (double)(width * length * height * pallets) / 1000000;
    	ldm = (double)(width * length * pallets) / (stackability * ldmRef * 10000);
    }

    public void setSupCode(String supCode) {
    	this.supCode = supCode;
    }

    public void setSupIndex(int supIndex) {
    	this.supIndex = supIndex;
    }

    public void setZipcode(int zipcode) {
    	this.zipcode = zipcode;
    }

    public void setPallets(int pallets) {
    	this.pallets = pallets;
    }

    public void setStackability(int stackability) {
    	this.stackability = stackability;
    }

    public void setDims(double width, double length, double height) {
    	this.width = width;
    	this.length = length;
    	this.height = height;
    }

    public void setOrderIndex(int orderIndex) {
    	this.orderIndex = orderIndex;
    }

    public void setCustomerIndex(int customerIndex) {
    	this.customerIndex = customerIndex;
    }

    public void setCostIndex(int costIndex) {
    	this.costIndex = costIndex;
    }

    public void setWeight(double weight) {
    	this.weight = weight;
    }

    public void setPltr(double pltr) {
    	this.pltr = pltr;
    }

    public void setPltrExp(double pltrExp) {
    	this.pltrExp = pltrExp;
    }

    public void setChw(double chw) {
    	this.chw = chw;
    }

    public void setLdmRef(double ldmRef) {
    	this.ldmRef = ldmRef;
    }

    public void setDeliveryDate(Date deliveryDate) {
    	this.deliveryDate = new Date(deliveryDate.getTime());
    }

    public void setPlannedDate(Date plannedDate) {
    	this.plannedDate = new Date(plannedDate.getTime());
    }

    public void setSupName(String supName) {
    	this.supName = supName;
    }

    public void setCustomerName(String customerName) {
    	this.customerName = customerName;
    }

    public void setOrderCode(String orderCode) {
    	this.orderCode = "[" + orderCode + "]";
    }

	public void setUniqueSupIndex(int uniqueSupIndex) {
		this.uniqueSupIndex = uniqueSupIndex;
	}

	public void setUniqueCustIndex(int uniqueCustIndex) {
    	this.uniqueCustIndex = uniqueCustIndex;
	}
}