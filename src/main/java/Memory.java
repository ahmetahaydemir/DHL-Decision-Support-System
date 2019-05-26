/**
 * @(#)Memory.java
 * 0: main cluster
 * 1: tr cluster
 * 2: xdc cluster
 * 3: tr milkrun
 * 4: xdc milkrun
 *
 * @ST
 * @version 1.00 2019/2/10
 */
import java.util.HashSet;
import java.util.ArrayList;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
//import java.util.concurrent.Runnable;

public class Memory {

	ArrayList<HashSet<String>> wh;
	ArrayList<ArrayList<String>> probs;
	ArrayList<ArrayList<Double>> scores;
	ExecutorService exec = Executors.newSingleThreadExecutor();
	boolean active = false;

    public Memory() {
    	wh = new ArrayList<HashSet<String>>();
    	probs = new ArrayList<ArrayList<String>>();
    	scores = new ArrayList<ArrayList<Double>>();
    }

    public class addSolnAct implements Runnable {

    	private String pr;
    	private double sc;
    	private int ind;

    	public addSolnAct(String pr, double sc, int ind) {
    		this.pr = pr;
    		this.sc = sc;
    		this.ind = ind;
    	}

    	public void run() {
    		Memory.this.probs.get(ind).add(pr);
    		Memory.this.scores.get(ind).add(sc);
    		Memory.this.wh.get(ind).add(pr);
    	}
    }

    public void addType() {
    	wh.add(new HashSet<String>(100000, 0.75f));
    	probs.add(new ArrayList<String>(100000));
    	scores.add(new ArrayList<Double>(100000));
    }

    public void addSoln(String prob, double score, int index) {
    	if(!active) return;
    	if(index < 0) return;
    	exec.execute(new addSolnAct(prob, score, index));
    	/*
    	probs.get(index).add(prob);
    	scores.get(index).add(score);
    	wh.get(index).add(prob);*/
    }

    public double getScore(String prob, int index) {
    	if(!active) return -1;
    	if(index < 0) return -1;
    	if(wh.get(index).contains(prob)) {
    		double ret;
    		try {
    			ret = scores.get(index).get(probs.get(index).indexOf(prob));
    		} catch(Exception e) {
    			System.out.println("Error in Memory");
    			return -1;
    		}
    		return ret;
    	} else {
    		return -1;
    	}
    }
}