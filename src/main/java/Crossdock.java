/**
 * @(#)Crossdock.java
 *
 * format:
 * name, country, coordinates, ratesDir, leadTimesDir, (xdc,tr)(w,v,l,chw,s) utilities
 * @ST
 * @version 1.00 2019/2/8
 */


public class Crossdock {

	int xdcIndex, uniqueId, s;
	public String name, coordinates, country;
	RateCard rates;
	int[] leadTimes;
	double w, v, l, chw, wTR, vTR, lTR, chwTR;

    public Crossdock(int xdcIndex) {
    	this.xdcIndex = xdcIndex;
    }

    public Crossdock(int xdcIndex, int uniqueId, String name, String coordinates,
    				 RateCard rates, int[] leadTimes, double w,
    				 double v, double l, double chw, int s,
    				 double wTR, double vTR, double lTR, double chwTR, String country) {
		this.xdcIndex = xdcIndex;
		this.uniqueId = uniqueId;
		this.name = name;
		this.coordinates = coordinates;
		this.rates = rates.clone();
		this.leadTimes = new int[leadTimes.length];
		System.arraycopy(leadTimes, 0, this.leadTimes, 0, leadTimes.length);
		this.w = w;
		this.v = v;
		this.l = l;
		this.chw = chw;
		this.s = s;
		this.wTR = wTR;
		this.vTR = vTR;
		this.lTR = lTR;
		this.chwTR = chwTR;
		this.country = country;
	}

	public Crossdock clone() {
		return new Crossdock(xdcIndex, uniqueId, name, coordinates,
							 rates, leadTimes, w, v, l, chw, s, wTR,
							 vTR, lTR, chwTR, country);
	}
	
	public int getLeadTimeToCustomer(int custIndex) {
		return leadTimes[custIndex];
	}
	
	public int getLeadTime3PL(int zipcode) {
		//return rates.getLeadTime[zipcode];//////////////////////////////////
		return 4;
	}
	
	public int getLeadTime3PL(Order a) {
		return getLeadTime3PL(a.zipcode);
	}

	public void setLimitsTR(double wTR, double vTR, double lTR, double chwTR) {
		this.wTR = wTR;
		this.vTR = vTR;
		this.lTR = lTR;
		this.chwTR = chwTR;
	}

	public void setLimits(double w, double v, double l, double chw, int s) {
		this.w = w;
		this.v = v;
		this.l = l;
		this.chw = chw;
		this.s = s;
	}

    public String toString() {
    	return "XDC " + xdcIndex;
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

    public void setRates(RateCard a) {
    	rates = a.clone();
    }

    public void setLeadTimes(int[] lts) {
    	leadTimes = new int[lts.length];
    	System.arraycopy(lts, 0, leadTimes, 0, lts.length);
    }

	public void setCountry(String country) {
		this.country = country;
	}
}