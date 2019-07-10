/**
 * @(#)Customer.java
 *
 * name, coordinates
 *
 * @ST
 * @version 1.00 2019/2/10
 */
import java.util.ArrayList;

public class Customer {

	int custIndex, uniqueId;
	ArrayList<Integer> orders;
	public String coordinates, name;

    public Customer(int custIndex, int uniqueId, ArrayList<Integer> a,
    				String coordinates, String name) {
    	this.custIndex = custIndex;
    	this.uniqueId = uniqueId;
    	orders = new ArrayList<Integer>(a);
    	this.coordinates = coordinates;
    	this.name = name;
    }
	
	public Customer(int custIndex) {
		this.custIndex = custIndex;
		orders = new ArrayList<Integer>();
	}
	
	public void addOrders(ArrayList<Integer> a) {
		orders.addAll(a);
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
	
	public void addOrder(Order a) {
		orders.add(a.orderIndex);
	}
    
    public Customer clone() {
    	return new Customer(custIndex, uniqueId, orders, coordinates, name);
    }
}