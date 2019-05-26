/**
 * @(#)ModelConfiguration.java
 * mrtr constraints
 * format:
 * W
 * V
 * L
 * S
 * volume const (333)
 * ldm const (1750)
 * mrStops
 * 100 km leadtime (in terms of days) for a truck (rounded up)
 *
 * @ST
 * @version 1.00 2019/2/10
 */


public class ModelConfiguration {

	double trMrW, trMrV, trMrL, vc, lc, leadTime;
	int trMrS, mrStops, mrTrLeadTime;
	
    public ModelConfiguration(double trMrW, double trMrV,
    						  double trMrL, int trMrS, double vc,
    						  double lc, int mrStops, double leadTime) {
		this.trMrW = trMrW;
		this.trMrV = trMrV;
		this.trMrL = trMrL;
		this.trMrS = trMrS;
		this.vc = vc;
		this.lc = lc;
		this.mrStops = mrStops;
		this.leadTime = leadTime;
    }
    
    public int getLeadTime(double km) {
    	return (int)(km/leadTime) +1;
    }

    public ModelConfiguration clone() {
    	return new ModelConfiguration(trMrW, trMrV, trMrL, trMrS, vc, lc, mrStops, leadTime);
    }
    
    public double chw(double weight, double volume, double ldm) {
    	return Math.max(weight, Math.max(volume*vc, ldm*lc));
    }

}