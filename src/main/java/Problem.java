/**
 * @(#)Problem.java
 *
 *
 * @ST
 * @version 1.00 2019/2/13
 */
import io.jenetics.Genotype;
import io.jenetics.EnumGene;
import io.jenetics.IntegerGene;
import io.jenetics.IntegerChromosome;

import io.jenetics.DoubleChromosome;//delet this
import io.jenetics.DoubleGene;//delet this

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

import java.util.Arrays;
import java.util.function.Function;

import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public class Problem {

	ArrayList<Order> orders;
	MainModel mm;
	int xdcIndex, clusterSize;
	boolean penaltizeMrtr = false, monotonicSuppliers = false, noCrossMr = false;
	String strRep;

	ArrayList<ArrayList<Order>> deletThis;
	double[] objs;
	ArrayList<Function<ArrayList<Order>, ArrayList<Action>>> clActions;
	ArrayList<Function<ArrayList<Order>, Double>> clActionsDouble;

	//delet this
	boolean isMainCluster = false;

    public Problem(MainModel mm, ArrayList<Order> orders) {
    	//this.mm = mm.clone();
    	this.mm = mm;
    	//this.orders = new ArrayList<Order>(orders);
    	this.orders = orders;
    	initStrRep();
    	noCrossMr = mm.noCrossMr;
    }

    public Problem(MainModel mm, ArrayList<Order> orders, boolean penaltizeMrtr) {
    	//this.mm = mm.clone();
    	this.mm = mm;
    	//this.orders = new ArrayList<Order>(orders);
    	this.orders = orders;
    	this.penaltizeMrtr = penaltizeMrtr;
    	initStrRep();
    	noCrossMr = mm.noCrossMr;
    }

    public Problem(MainModel mm, ArrayList<Order> orders, boolean penaltizeMrtr, boolean monotonicSuppliers) {
    	//this.mm = mm.clone();
    	this.mm = mm;
    	//this.orders = new ArrayList<Order>(orders);
    	this.orders = orders;
    	this.penaltizeMrtr = penaltizeMrtr;
    	this.monotonicSuppliers = monotonicSuppliers;
    	initStrRep();
    	noCrossMr = mm.noCrossMr;
    }

    public Problem(MainModel mm, ArrayList<Order> orders, int xdcIndex) {
    	//this.mm = mm.clone();
    	this.mm = mm;
    	//this.orders = new ArrayList<Order>(orders);
    	this.orders = orders;
    	this.xdcIndex = xdcIndex;
    	initStrRep();
    	noCrossMr = mm.noCrossMr;
    }

    public Problem(MainModel mm, ArrayList<Order> orders, int xdcIndex, boolean monotonicSuppliers) {
    	//this.mm = mm.clone();
    	this.mm = mm;
    	//this.orders = new ArrayList<Order>(orders);
    	this.orders = orders;
    	this.xdcIndex = xdcIndex;
    	this.monotonicSuppliers = monotonicSuppliers;
    	initStrRep();
    	noCrossMr = mm.noCrossMr;
    }

    public Problem(MainModel mm, ArrayList<ArrayList<Order>> a, double[] obj) {//delet this
    	deletThis = new ArrayList<ArrayList<Order>>(a);
    	this.mm = mm;
    	objs = new double[obj.length];
    	System.arraycopy(obj, 0, objs, 0, obj.length);
    	noCrossMr = mm.noCrossMr;
    }

    //delet this
    public void updateIsMainCluster(boolean ch) {
    	isMainCluster = ch;
    }

    public void updateNoCrossMr(boolean ch) {
    	noCrossMr = ch;
    }

    public void initStrRep() {
    	return;/*
    	if(orders.size() < 1) return;
    	strRep = orders.get(0).orderIndex + "";
    	for(int i = 0; i<orders.size(); i++) strRep += "," + orders.get(i).orderIndex;*/
    }

    public void initActionList() {
    	clActions = new ArrayList<Function<ArrayList<Order>, ArrayList<Action>>>();
    }

    public void initActionListDouble() {
    	clActionsDouble = new ArrayList<Function<ArrayList<Order>, Double>>();
    }

    public void addAction(Function<ArrayList<Order>, ArrayList<Action>> fn) {
    	clActions.add(fn);
    }

    public void addActionDouble(Function<ArrayList<Order>, Double> fn) {
    	clActionsDouble.add(fn);
    }

    public double evalHyperParamGlobal(final Genotype<DoubleGene> gt) {
    	double[] params = gt.getChromosome().as(DoubleChromosome.class).toArray();
    	MainModel mm2 = mm.clone();
    	//set params:
    	for(int i = 0; i < 5; i++) {
    		mm2.heuConfig.mut[i] = params[i*4];
    		mm2.heuConfig.co[i] = params[i*4+1];
    		mm2.heuConfig.pop[i] = (int)(params[i*4+2]*29)+1;
    		mm2.heuConfig.iter[i] = (int)(params[i*4+3]*29)+1;
    	}
    	//LG.writeToConsole("Evaluating: " + Arrays.toString(params));
    	double ret = tools.calcActionsCost(GeneticsSolve.solveCluster(mm2, orders));
    	String cont = ret + "," + Arrays.toString(params);
    	cont = cont.replaceAll("\\s", "");
    	cont = cont.replaceAll("[", "");
    	cont = cont.replaceAll("]", "");
    	util u = new util();
    	u.writeToFile("errors/hyperParamResult.txt", cont);
    	return ret;
    }

    public double evalHyperParam(final Genotype<DoubleGene> gt) {
    	//2*mean + variance(of output)
    	//iter and pop known
    	int sampleSize = 100;
    	long st = System.nanoTime();
    	double ret = 0, var = 0;
    	double[] params = gt.getChromosome().as(DoubleChromosome.class).toArray();
    	double[][] results = new double[objs.length][];
    	double[] vars = new double[objs.length], meanDev = new double[objs.length];
    	//0: co, 1: mut
    	for(int i = 0; i<objs.length; i++){
    		results[i] = new double[sampleSize];
    		Problem p = new Problem(mm, deletThis.get(i), 0);
    		p.setMonotonicSuppliers(true);
    		for(int j = 0; j<sampleSize; j++) {
    			results[i][j] = GeneticsSolve.solveMrXdc(
    				mm, deletThis.get(i), params[1], params[0], mm.heuConfig.pop[1], mm.heuConfig.iter[1], new String[1], p::evalXDC, 0, mm.heuConfig.msMax[1], mm.heuConfig.pLimit[1]);
    			meanDev[i] += (results[i][j] > objs[i] ? results[i][j] : objs[i]);
    		}
    		meanDev[i] /= sampleSize;
    		for(int j = 0; j<sampleSize; j++) {
    			vars[i] += Math.pow((results[i][j] - meanDev[i])/meanDev[i], 2);
    		}
    		vars[i] /= sampleSize;
    		var += vars[i];
    		meanDev[i] = (meanDev[i] - objs[i])/objs[i];
    		//ret += 2*meanDev[i] + vars[i];
    		ret += meanDev[i];
    	}
    	var /= objs.length;
    	ret /= objs.length;
    	LG.writeNotification(ret + "," + var + "," + params[1] + "," + params[0]);
    	return ret;
    }

    public void setMonotonicSuppliers(boolean monotonicSuppliers) {
    	this.monotonicSuppliers = monotonicSuppliers;
    }

    public void setPenaltizeMrtr(boolean penaltizeMrtr) {
    	this.penaltizeMrtr = penaltizeMrtr;
    }

    public void setClusterSize(int clusterSize) {
    	this.clusterSize = clusterSize - (penaltizeMrtr ? 1 : 0);
    }

    private class actionCall implements Callable<ArrayList<Action>> {
    	private Function<ArrayList<Order>, ArrayList<Action>> fn;
    	private ArrayList<Order> ords;

    	public actionCall(Function<ArrayList<Order>, ArrayList<Action>> fn, ArrayList<Order> ords) {
    		this.fn = fn;
    		this.ords = new ArrayList<Order>(ords);
    	}

    	public ArrayList<Action> call() {
    		return fn.apply(ords);
    	}
    }

    private class actionCallDouble implements Callable<Double> {
    	private Function<ArrayList<Order>, Double> fn;
    	private ArrayList<Order> ords;

    	public actionCallDouble(Function<ArrayList<Order>, Double> fn, ArrayList<Order> ords) {
    		this.fn = fn;
    		this.ords = new ArrayList<Order>(ords);
    	}

    	public Double call() {
    		return fn.apply(ords);
    	}
    }

    public ArrayList<Action> clusterActionsFor(ArrayList<Order> ords) {
    	return GeneticsSolve.solveCluster(mm, ords);
    }

    public ArrayList<Action> clusterActionsForGivenFunctions(final Genotype<IntegerGene> gt) {
    	// applies the given class method to solve each cluster
    	int[] seq = gt.getChromosome().as(IntegerChromosome.class).toArray();
    	ArrayList<ArrayList<Order>> cluster = new ArrayList<ArrayList<Order>>();
    	ArrayList<Action> ret = new ArrayList<Action>();
    	for(int i = 0; i<clusterSize; i++) cluster.add(new ArrayList<Order>());
		for(int i = 0; i<seq.length; i++) {
			cluster.get(seq[i]).add(orders.get(i));
		}
		//System.out.println(seq.length);

		//concurrently calculate
		ArrayList<Callable<ArrayList<Action>>> calls = new ArrayList<Callable<ArrayList<Action>>>();
		for(int i = 0; i<clusterSize; i++) {
			calls.add(new actionCall(clActions.get(i), cluster.get(i)));
		}
		//ExecutorService exec = Executors.newFixedThreadPool(clusterSize);
		ExecutorService exec = Executors.newSingleThreadExecutor();
		try {
			List<Future<ArrayList<Action>>> futs = exec.invokeAll(calls);
			for(int i = 0; i<futs.size(); i++) {
				ret.addAll(futs.get(i).get());
			}
			exec.shutdownNow();
		} catch(Exception e) {
			LG.writeToConsole("Error in concurrency... " + e.toString());
			e.printStackTrace();
		}
		if(isMainCluster) mm.updateBestBound(tools.calcActionsCost(ret));
		return ret;
    }

	public double clusterActionsForGivenFunctionsDouble(final Genotype<IntegerGene> gt) {
    	// applies the given class method to solve each cluster
    	int[] seq = gt.getChromosome().as(IntegerChromosome.class).toArray();
    	double ret = 0;
    	ArrayList<ArrayList<Order>> cluster = new ArrayList<ArrayList<Order>>();
    	for(int i = 0; i<clusterSize; i++) cluster.add(new ArrayList<Order>());
		for(int i = 0; i<seq.length; i++) {
			cluster.get(seq[i]).add(orders.get(i));
		}

		//concurrently calculate
		ArrayList<Callable<Double>> calls = new ArrayList<Callable<Double>>();
		for(int i = 0; i<clusterSize; i++) {
			calls.add(new actionCallDouble(clActionsDouble.get(i), cluster.get(i)));
		}
		//ExecutorService exec = Executors.newFixedThreadPool(clusterSize);
		ExecutorService exec = Executors.newSingleThreadExecutor();
		try {
			List<Future<Double>> futs = exec.invokeAll(calls);
			for(int i = 0; i<futs.size(); i++) {
				ret += futs.get(i).get();
			}
			exec.shutdownNow();
		} catch(Exception e) {
//			LG.writeToConsole("Error in concurrency... " + e.toString());
//			e.printStackTrace();
		}
		if(isMainCluster) mm.updateBestBound(ret);
		return ret;
    }

    public double buildActionsXDCMR(ArrayList<Order> orders) {
    	Problem p = new Problem(mm, orders, xdcIndex);
    	return GeneticsSolve.solveMrXdc(mm, orders, p::evalXDC, xdcIndex);//monotonic suppliers, might wanna change
    }

    public ArrayList<Action> buildActionsXDCMRreadable(ArrayList<Order> orders) {
    	Problem p = new Problem(mm, orders);
    	return GeneticsSolve.solveMrXdcReadable(mm, orders, p::evalXDC, xdcIndex);//monotonic suppliers, might wanna change
    }

    public double buildActionsDirectXDC(ArrayList<Order> orders) {
		//better performance
		double ret = 0;
		if(!monotonicSuppliers) {
//			ArrayList<Order> toDirect = new ArrayList<Order>(tools.groupBySupplierToSingleOrders(mm, orders, 0));
			ArrayList<Order> toDirect = new ArrayList<Order>(tools.groupToSingleOrders(mm, orders, 0));
			for(Order o : toDirect) ret += mm.collectionCost(o.chw, o.zipcode, xdcIndex);
		} else {
			for(int j = 0; j<orders.size(); j++) ret += mm.collectionCost(orders.get(j).chw, orders.get(j).zipcode, xdcIndex);
		}
		return ret;
	}

	public ArrayList<Action> buildActionsDirectXDCreadable(ArrayList<Order> orders) {
		ArrayList<Action> ret = new ArrayList<Action>();
		if(!monotonicSuppliers) {
//			ArrayList<Order> toDirect = new ArrayList<Order>(tools.groupBySupplierToSingleOrders(mm, orders, 0));
			ArrayList<Order> toDirect = new ArrayList<Order>(tools.groupToSingleOrders(mm, orders, 0));
			for(Order o : toDirect) ret.add(new Action(0, mm.collectionCost(o.chw, o.zipcode, xdcIndex), mm.decisionDay, o, xdcIndex));
		} else {
			for(int j = 0; j<orders.size(); j++) ret.add(new Action(0, mm.collectionCost(orders.get(j).chw, orders.get(j).zipcode, xdcIndex), mm.decisionDay, orders.get(j), xdcIndex));
		}
		return ret;
	}

    public ArrayList<Action> xdcActionsForGivenFunctions(ArrayList<Order> a) {
    	return GeneticsSolve.xdcClusterReadable(mm, a, xdcIndex);
    }

    public double xdcActionsForGivenFunctionsDouble(ArrayList<Order> a) {
    	return GeneticsSolve.xdcCluster(mm, a, xdcIndex);
    }

    public double buildActionsTRMR(ArrayList<Order> orders) {
    	Problem p = new Problem(mm, orders);
    	return GeneticsSolve.solveMrtr(mm, orders, p::evalMrtr);//monotonic suppliers, might wanna change
    }

    public ArrayList<Action> buildActionsTRMRreadable(ArrayList<Order> orders) {
    	Problem p = new Problem(mm, orders);
    	return GeneticsSolve.solveMrtrReadable(mm, orders, p::evalMrtr);//monotonic suppliers, might wanna change
    }

	public double buildActionsDirectTR(ArrayList<Order> orders) {
		//better performance
		double ret = 0;
		if(!monotonicSuppliers) {
//			ArrayList<Order> toDirect = new ArrayList<Order>(tools.groupBySupplierToSingleOrders(mm, orders, 0));
			ArrayList<Order> toDirect = new ArrayList<Order>(tools.groupToSingleOrders(mm, orders, 0));
			for(Order o : toDirect) ret += o.pltr;
		} else {
			for(int j = 0; j<orders.size(); j++) ret += orders.get(j).pltr;
		}
		return ret;
	}

	public ArrayList<Action> buildActionsDirectTRreadable(ArrayList<Order> orders) {
		ArrayList<Action> ret = new ArrayList<Action>();
		if(!monotonicSuppliers) {
//			ArrayList<Order> toDirect = new ArrayList<Order>(tools.groupBySupplierToSingleOrders(mm, orders, 0));
			ArrayList<Order> toDirect = new ArrayList<Order>(tools.groupToSingleOrders(mm, orders, 0));
			for(Order o : toDirect) ret.add(new Action(2, o.pltr, mm.decisionDay, o));
		} else {
			for(int j = 0; j<orders.size(); j++) ret.add(new Action(2, orders.get(j).pltr, mm.decisionDay, orders.get(j)));
		}
		return ret;
	}

    public ArrayList<Action> trActionsForGivenFunctions(ArrayList<Order> a) {
    	return GeneticsSolve.trClusterReadable(mm, a);
    }

    public double trActionsForGivenFunctionsDouble(ArrayList<Order> a) {
    	return GeneticsSolve.trCluster(mm, a);
    }

    public double evalXDC(final Genotype<EnumGene<Integer>> gt) {
		//convert into readable
		String str = gt.getChromosome().toSeq().toString();
		String[] seqStr = str.substring(1, str.length()-1).split(",");
		return (new Problem(mm, tools.sequence(orders, seqStr), xdcIndex)).buildActionsXDC();
	}

	public double evalXDC(int[] seq) {
		return (new Problem(mm, tools.sequence(orders, seq), xdcIndex)).buildActionsXDC();
	}

	public double evalMrtr(final Genotype<EnumGene<Integer>> gt) {
		String str = gt.getChromosome().toSeq().toString();
		String[] seqStr = str.substring(1, str.length()-1).split(",");
		return (new Problem(mm, tools.sequence(orders, seqStr))).buildActionsMrtr();
	}

	public double evalMrtr(int[] seq) {
		return (new Problem(mm, tools.sequence(orders, seq))).buildActionsMrtr();
	}

	public double buildActionsXDCTR() {

		double tv, tw, v = 0, w = 0, ret = 0; //tl, l = 0;
		tv = mm.crossdocks.get(xdcIndex).vTR;
		tw = mm.crossdocks.get(xdcIndex).wTR;

		for(int i = 0; i<orders.size(); i++) {
			v += orders.get(i).volume;
			w += orders.get(i).weight;
		}
		int trucks = (int)(Math.max(v/tv, w/tw) + 1);

		return mm.costs.ftl()*trucks;
	}

	public ArrayList<Action> buildActionsXDCTRreadable() {

		ArrayList<Action> ret = new ArrayList<Action>();

		double tv, tw, v = 0, w = 0; //tl, l = 0;
		tv = mm.crossdocks.get(xdcIndex).vTR;
		tw = mm.crossdocks.get(xdcIndex).wTR;

		for(int i = 0; i<orders.size(); i++) {
			v += orders.get(i).volume;
			w += orders.get(i).weight;
		}
		int trucks = (int)(Math.max(v/tv, w/tw) + 1);
		ret.add(new Action(4, mm.costs.ftl()*trucks, mm.decisionDay, orders));
		//ret.add(new Action(4, 0, mm.decisionDay, orders));
		return ret;
	}

	public double buildActionsMrtr() {
		//function to be used in background, no detail is neccessary
		double tv, tw, v, w, chw, ret = 0; //tl, l;
		int i = 0, stops = 0, mstops, max = orders.size();
		String countryForMr = orders.get(0).costCountry;
//		String costForMr = mm.costs.getCountry(orders.get(0));
		//Order curr;
		tv = mm.modelConfig.trMrV;
		tw = mm.modelConfig.trMrW;
		//tl = mm.modelConfig.trMrL;
		//ts = mm.modelConfig.trMrS;
		mstops = mm.modelConfig.mrStops;
		ArrayList<Order> tmp = new ArrayList<Order>();
		v = 0;
		w = 0;
		//l = 0;
		chw = 0;
		//curr = orders.get(i);
		while(v + orders.get(i).volume < tv && w + orders.get(i).weight < tw) { //&& l + curr.ldm < tl) {
			if(noCrossMr && orders.get(i).costCountry.compareTo(countryForMr) != 0) {
				ret += orders.get(i).pltr;
			} else {
				v += orders.get(i).volume;
				w += orders.get(i).weight;
				//l += curr.ldm;
				chw += orders.get(i).chw;
				tmp.add(orders.get(i));
				stops++;
			}
			if(++i >= max || stops >= mstops) break;
		}
		if(tmp.size() < 1) ret += 0;
		//else if(tools.hasSingleSupplier(tmp)) ret += mm.costs.ltl(chw);
		else ret += mm.trMrCost(tmp);

		if(i<max) {
			if(!monotonicSuppliers) {
				//ArrayList<Order> toDirect = new ArrayList<Order>(tools.groupBySupplierToSingleOrders(mm, orders, 0));
				ArrayList<Order> toDirect = new ArrayList<Order>(tools.groupToSingleOrders(mm, orders, i));
				for(Order o : toDirect) ret += o.pltr;
			} else {
				for(int j = i; j<max; j++) ret += orders.get(j).pltr;
			}
		}
		return ret;
	}

	public ArrayList<Action> buildActionsMrtrReadable() {
		ArrayList<Action> ret = new ArrayList<Action>();
		double tv, tw, v, w, chw; //tl, l;
		int i = 0, ts, stops = 0, mstops, max = orders.size();
		String countryForMr = orders.get(0).costCountry;
		//Order curr;
		tv = mm.modelConfig.trMrV;
		tw = mm.modelConfig.trMrW;
		//tl = mm.modelConfig.trMrL;
		//ts = mm.modelConfig.trMrS;
		mstops = mm.modelConfig.mrStops;
		ArrayList<Order> tmp = new ArrayList<Order>();
		v = 0;
		w = 0;
		//l = 0;
		chw = 0;
		//curr = orders.get(i);
		while(v + orders.get(i).volume < tv && w + orders.get(i).weight < tw) { //&& l + curr.ldm < tl) {
			if(noCrossMr && orders.get(i).costCountry.compareTo(countryForMr) != 0) {
				ret.add(new Action(2, orders.get(i).pltr, mm.decisionDay, orders.get(i)));
			} else {
				v += orders.get(i).volume;
				w += orders.get(i).weight;
				//l += curr.ldm;
				chw += orders.get(i).chw;
				tmp.add(orders.get(i));
				stops++;
			}
			if(++i >= max || stops >= mstops) break;
		}
		if(tmp.size() < 1) ret.size();
		//else if(tools.hasSingleSupplier(tmp)) ret.add(new Action(2, mm.costs.ltl(chw), mm.decisionDay, tmp));
		else ret.add(new Action(3, mm.trMrCost(tmp), mm.decisionDay, tmp));

		if(i<max) {
			if(!monotonicSuppliers) {
				//ArrayList<Order> toDirect = new ArrayList<Order>(tools.groupBySupplierToSingleOrders(mm, orders, 0));
				ArrayList<Order> toDirect = new ArrayList<Order>(tools.groupToSingleOrders(mm, orders, i));
				for(Order o : toDirect) ret.add(new Action(2, o.pltr, mm.decisionDay, o));
			} else {
				for(int j = i; j<max; j++) ret.add(new Action(2, orders.get(j).pltr, mm.decisionDay, orders.get(j)));
			}
		}
		return ret;
	}

	public double buildActionsXDC() {
		double tv, tw, v, w, chw, ret = 0; //tl, l;
		int i = 0, max = orders.size(), stops = 0, mstops; // ts, s = 0;
		String xdcCountry = mm.crossdocks.get(xdcIndex).country;
		//Order curr;
		tv = mm.crossdocks.get(xdcIndex).v;
		tw = mm.crossdocks.get(xdcIndex).w;
		//tl = mm.crossdocks.get(xdcIndex).l;
		//ts = mm.crossdocks.get(xdcIndex).s;
		mstops = mm.modelConfig.mrStops;

		ArrayList<Order> tmp = new ArrayList<Order>();
		v = 0;
		w = 0;
		//l = 0;
		chw = 0;
		//curr = orders.get(i);
		while(v + orders.get(i).volume < tv && w + orders.get(i).weight < tw) { //&& l + curr.ldm < tl) {
			if(noCrossMr && orders.get(i).costCountry.compareTo(xdcCountry) != 0) {
				ret += mm.collectionCost(orders.get(i).chw, orders.get(i).zipcode, xdcIndex);
			} else {
				v += orders.get(i).volume;
				w += orders.get(i).weight;
				//l += orders.get(i).ldm;
				chw += orders.get(i).chw;
				tmp.add(orders.get(i));
				stops++;
			}
			if(++i >= max || stops >= mstops) break;
		}
		if(tmp.size() < 1 && i < max) {
			Order td = orders.get(i++);
			ret += mm.collectionCost(td.chw, td.zipcode, xdcIndex);
		} else if (tmp.size() > 0){
			ret += mm.XDCMrCostBeginning(tmp, xdcIndex);
		}
		if(i<max) {
			if(!monotonicSuppliers) {
				//ArrayList<Order> toCollect = new ArrayList<Order>(tools.groupBySupplierToSingleOrders(mm, orders, i));
				ArrayList<Order> toCollect = new ArrayList<Order>(tools.groupToSingleOrders(mm, orders, i));
				for(Order o : toCollect) ret += mm.collectionCost(o.chw, o.zipcode, xdcIndex);
			} else {
				for(int j = i; j<max; j++) ret += mm.collectionCost(orders.get(j).chw, orders.get(j).zipcode, xdcIndex);
			}
		}
		return ret;
	}

	public ArrayList<Action> buildActionsXDCReadable() {
		ArrayList<Action> ret = new ArrayList<Action>();
		double tv, tw, v, w, chw; //tl, l;
		int i = 0, max = orders.size(), stops = 0, mstops; // ts, s = 0;
		String xdcCountry = mm.crossdocks.get(xdcIndex).country;
		//Order curr;
		tv = mm.crossdocks.get(xdcIndex).v;
		tw = mm.crossdocks.get(xdcIndex).w;
		//tl = mm.crossdocks.get(xdcIndex).l;
		//ts = mm.crossdocks.get(xdcIndex).s;
		mstops = mm.modelConfig.mrStops;

		ArrayList<Order> tmp = new ArrayList<Order>();
		v = 0;
		w = 0;
		//l = 0;
		chw = 0;
		//curr = orders.get(i);
		while(v + orders.get(i).volume < tv && w + orders.get(i).weight < tw) { //&& l + curr.ldm < tl) {
			if(noCrossMr && orders.get(i).costCountry.compareTo(xdcCountry) != 0) {
				ret.add(new Action(0, mm.collectionCost(orders.get(i).chw, orders.get(i).zipcode, xdcIndex), mm.decisionDay, orders.get(i), xdcIndex));
			} else {
				v += orders.get(i).volume;
				w += orders.get(i).weight;
				//l += orders.get(i).ldm;
				chw += orders.get(i).chw;
				tmp.add(orders.get(i));
				stops++;
			}
			if(++i >= max || stops >= mstops) break;
		}
		if(tmp.size() < 1 && i < max) {
			Order td = orders.get(i++);
			ret.add(new Action(0, mm.collectionCost(td.chw, td.zipcode, xdcIndex), mm.decisionDay, td, xdcIndex));
		} else if(tmp.size() > 0) {
			ret.add(new Action(1, mm.XDCMrCostBeginning(tmp, xdcIndex), mm.decisionDay, tmp, xdcIndex));
		}
		if(i<max) {
			if(!monotonicSuppliers) {
//				ArrayList<Order> toCollect = new ArrayList<>(tools.groupBySuppliers(mm, orders, i));
				ArrayList<Order> toCollect = new ArrayList<Order>(tools.groupToSingleOrders(mm, orders, i));
				for(Order o : toCollect) ret.add(new Action(0, mm.collectionCost(o.chw, o.zipcode, xdcIndex), mm.decisionDay, o, xdcIndex));
			} else {
				for(int j = i; j<max; j++) ret.add(new Action(0, mm.collectionCost(orders.get(j).chw, orders.get(j).zipcode, xdcIndex), mm.decisionDay, orders.get(j), xdcIndex));
			}
		}
		return ret;
	}
}