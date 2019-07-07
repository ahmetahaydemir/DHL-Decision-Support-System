/**
 * @(#)Supplier.java
 *
 * format:
 * name, code, zipcode, coordinates, costName, 3pltrleadTimeToCustomer1, 2, 3...
 * @ST
 * @version 1.00 2019/2/8
 */
import java.util.ArrayList;

public class Supplier {

	int supIndex, zipcode, uniqueId;
	int[] pltrToCustomers = new int[]{1,2,3};/////////////////////
	public String name, coordinates, code, costName, stringZipcode;
	ArrayList<Order> orders;

    public Supplier(int uniqueId) {
    	this.uniqueId = uniqueId;
    }

    public Supplier(int supIndex, int zipcode, int uniqueId,
    				String name, String coordinates, String code,
    				String costName, ArrayList<Order> orders, int[] pltrToCustomers, String stringZipcode) {
		this.supIndex = supIndex;
		this.zipcode = zipcode;
		this.uniqueId = uniqueId;
		this.name = name;
		this.coordinates = coordinates;
		this.code = code;
		this.costName = costName;
		this.orders = new ArrayList<Order>(orders);
		this.pltrToCustomers = new int[pltrToCustomers.length];
		System.arraycopy(pltrToCustomers, 0, this.pltrToCustomers, 0, pltrToCustomers.length);
		this.stringZipcode = stringZipcode;
	}

	public Supplier clone() {
		return new Supplier(supIndex, zipcode, uniqueId, name,
							coordinates, code, costName, orders,
							pltrToCustomers, stringZipcode);
	}
	
	public int leadTimeToCustomer(int ind) {
		return pltrToCustomers[ind];
	}
	
	public void setPltrToCustomers(int[] pltrToCustomers) {
		this.pltrToCustomers = new int[pltrToCustomers.length];
		System.arraycopy(pltrToCustomers, 0, this.pltrToCustomers, 0, pltrToCustomers.length);
	}
	
	public void setCostName(String costName) {
		this.costName = costName;
	}

    public String toStringShort() {
    	return "S:"+supIndex+",U:"+uniqueId;
    }

    public void setup(ArrayList<Order> o) {
    	orders = new ArrayList<Order>(o);
    }

    public void setup() {
    	orders = new ArrayList<Order>();
    }

    public void setSupIndex(int supIndex) {
    	this.supIndex = supIndex;
    }

    public void setStringZipcode(String stringZipcode) {
    	this.stringZipcode = stringZipcode;
    }

    public void setUniqueId(int uniqueId) {
    	this.uniqueId = uniqueId;
    }

    public void setName(String name) {
    	this.name = name;
    }

    public void setCoordinates(String coordinates) {
    	this.coordinates = coordinates;
    }

    public void setCode(String code) {
    	this.code = code;
    }

	public void updateZipcode(int zipcode) {
		this.zipcode = zipcode;
	}
}