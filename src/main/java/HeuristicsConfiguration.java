/**
 * @(#)HeuristicsConfiguration.java
 * might define pop and iter as a function
 * of the problem size, here.
 *
 * 0: cluster
 * 1: mrxdc
 * 2: mrtr
 * 3: trCluster
 * 4: xdcCluster
 *
 * format: (following the above order, i.e. cluster crossoverrate, xdc crossoverrate etc.)
 * crossOverRates
 * mutationRates
 * popSizes
 * iterMaxes
 * processors to be used, 0 for all processors
 * millisecond limits
 *
 * @ST
 * @version 1.00 2019/2/12
 */


public class HeuristicsConfiguration {

	double[] co, mut;
	int[] pop, iter, msMax, pLimit;
	String dir;

    public HeuristicsConfiguration(double[] co, double[] mut, int[] pop, int[] iter, int[] pLimit, int[] msMax, String dir) {
    	this.co = new double[co.length];
    	this.mut = new double[mut.length];
    	this.pLimit = new int[pLimit.length];
    	this.pop = new int[pop.length];
    	this.iter = new int[iter.length];
    	this.msMax = new int[msMax.length];
    	System.arraycopy(co, 0, this.co, 0, co.length);
    	System.arraycopy(mut, 0, this.mut, 0, mut.length);
    	System.arraycopy(pLimit, 0, this.pLimit, 0, pLimit.length);
    	System.arraycopy(pop, 0, this.pop, 0, pop.length);
    	System.arraycopy(iter, 0, this.iter, 0, iter.length);
    	System.arraycopy(msMax, 0, this.msMax, 0, msMax.length);
    	this.dir = dir;
    }

    public HeuristicsConfiguration clone() {
    	return new HeuristicsConfiguration(co, mut, pop, iter, pLimit, msMax, dir);
    }
    
    public void writeToFile() {
    	new util().writeToFile(dir, toStringFile());
    }

    public void updateDir(String dir) {
    	this.dir = dir;
	}
    
    public String toStringFile() {
    	String ret = "";
    	ret += toStringArray(co);
    	ret += "\n" + toStringArray(mut);
    	ret += "\n" + toStringArray(pop);
    	ret += "\n" + toStringArray(iter);
    	ret += "\n" + toStringArray(pLimit);
    	ret += "\n" + toStringArray(msMax);
    	return ret;
    }
    
    public String toStringArray(int[] arr) {
    	String ret = "" + arr[0];
    	for(int i = 1; i<arr.length; i++) ret += "," + arr[i];
    	return ret;
    }
    
    public String toStringArray(double[] arr) {
    	String ret = "" + arr[0];
    	for(int i = 1; i<arr.length; i++) ret += "," + arr[i];
    	return ret;
    }
}