/**
 * @(#)RateCard.java
 *
 *	cost[chw][zipcode]
 *	further modification for ratecards that don't involve all zipcodes
 *	zipcodes must start from 0
 *
 * format:
 * .. | zipcode | ...
 * chwUpperLimit | cost | ...
 * ...
 * .. | leadTime
 * @ST
 * @version 1.00 2019/2/8
 */

 import java.util.Arrays;

public class RateCard {

	int index;
	int[] zipcodes, leadTimes;
	double[] ranges;
	double[][] costs;

    public RateCard(int index) {
    	this.index = index;
    }

    public RateCard(int index, int[] zipcodes, int[] leadTimes,
    				double[] ranges, double[][] costs) {
		this.index = index;
		this.zipcodes = new int[zipcodes.length];
		this.leadTimes = new int[leadTimes.length];
		this.ranges = new double[ranges.length];
		this.costs = new double[costs.length][];
		System.arraycopy(zipcodes, 0, this.zipcodes, 0, zipcodes.length);
		System.arraycopy(leadTimes, 0, this.leadTimes, 0, leadTimes.length);
		System.arraycopy(ranges, 0, this.ranges, 0, ranges.length);
		for(int i = 0; i<costs.length; i++) {
			this.costs[i] = new double[costs[i].length];
			System.arraycopy(costs[i], 0, this.costs[i], 0, costs[i].length);
		}
	}

	public RateCard clone() {
		return new RateCard(index, zipcodes, leadTimes, ranges, costs);
	}
	
	public int getLeadTime(int zipcode) {
		return leadTimes[zipcode];
	}

    public double getCost(double chw, int zipcode) {
    	int pos = Arrays.binarySearch(ranges, chw);
    	pos = (pos < 0 ? -1*pos -2 : pos);
    	return costs[pos][zipcode];
    	/*
    	int i;
    	for(i = 1; i < ranges.length; i++) {
    		if(chw <= ranges[i]) return costs[i-1][zipcode];
    	}
    	//LG.writeWarning("[CONF] RateCard " + index + " does not contain cost for chw: " + chw + ", zipcode: " + zipcode);
    	return costs[i-1][zipcode];
    	*/
    }

    public void setZipcodes(int[] a) {
    	zipcodes = new int[a.length];
    	System.arraycopy(a, 0, zipcodes, 0, a.length);
    }

    public void setLeadTimes(int[] a) {
    	leadTimes = new int[a.length];
    	System.arraycopy(a, 0, leadTimes, 0, a.length);
    }

    public void setRanges(double[] a) {
    	ranges = new double[a.length];
    	System.arraycopy(a, 0, ranges, 0, a.length);
    }

    public void setCosts(double[][] a) {
    	costs = new double[a.length][];
    	for(int i = 0; i < a.length; i++) {
    		costs[i] = new double[a[i].length];
    		System.arraycopy(a[i], 0, costs[i], 0, a[i].length);
    	}
    }
}