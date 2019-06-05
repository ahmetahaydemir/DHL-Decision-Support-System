/**
 * @(#)GeneticsSolve.java
 *
 * size = 2+number of xdc's
 * @ST
 * @version 1.00 2019/2/10
 */
import io.jenetics.Phenotype;
import io.jenetics.Genotype;
import io.jenetics.IntegerGene;
import io.jenetics.EnumGene;
import io.jenetics.IntegerChromosome;
import io.jenetics.PermutationChromosome;
import io.jenetics.SwapMutator;
import io.jenetics.PartiallyMatchedCrossover;
import io.jenetics.Optimize;
import io.jenetics.RouletteWheelSelector;
import io.jenetics.EliteSelector;
import io.jenetics.Selector;
import io.jenetics.Mutator;
import io.jenetics.GaussianMutator;
import io.jenetics.MultiPointCrossover;
import io.jenetics.LineCrossover;
import io.jenetics.TournamentSelector;
import io.jenetics.LinearRankSelector;
import io.jenetics.util.Factory;
import io.jenetics.engine.EvolutionResult;
import io.jenetics.engine.Engine;
import io.jenetics.engine.EvolutionStatistics;
import io.jenetics.stat.DoubleMomentStatistics;
import static io.jenetics.engine.Limits.bySteadyFitness;
import static io.jenetics.engine.Limits.byExecutionTime;
import static io.jenetics.engine.Limits.byFitnessThreshold;
import static io.jenetics.engine.Limits.byFitnessConvergence;

import java.util.function.Function;
import java.util.ArrayList;
import java.util.List;
import java.util.Arrays;
import java.time.Duration;
import java.time.temporal.ChronoUnit;

import io.jenetics.DoubleGene;//delet this
import io.jenetics.DoubleChromosome;//delet this

//import java.util.Arrays;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public class GeneticsSolve {

	private static class actionCallable implements Callable<ArrayList<Action>> {
		private ArrayList<Order> ords;
		private Function<ArrayList<Order>, ArrayList<Action>> fn;
		public actionCallable(ArrayList<Order> ords, Function<ArrayList<Order>, ArrayList<Action>> fn) {
			this.ords = ords;
			this.fn = fn;
		}

		public ArrayList<Action> call() {
			return fn.apply(ords);
		}
	}

	public static ArrayList<Action> solveClusterImpr(MainModel mm, ArrayList<Order> ords) {
		ArrayList<Action> ret = new ArrayList<Action>();
		if(ords.size() < 1) {
			return ret;
		}
		ArrayList<Callable<ArrayList<Action>>> calls = new ArrayList<Callable<ArrayList<Action>>>();
		//all direct tr:
		Problem p1 = new Problem(mm, ords);
		if(!mm.no3PLTR) calls.add(new actionCallable(ords, p1::buildActionsDirectTRreadable));
		//all through tr cluster:
		calls.add(new actionCallable(ords, p1::trActionsForGivenFunctions));
		//all through xdc's
		ArrayList<Problem> plist = new ArrayList<Problem>();
		for(int i = 0; i<mm.crossdocks.size(); i++) {
			plist.add(new Problem(mm, ords, i));
			calls.add(new actionCallable(ords, plist.get(i)::xdcActionsForGivenFunctions));
		}
		//normal solution
		calls.add(new actionCallable(ords, p1::clusterActionsFor));
		try {
			ExecutorService exec = Executors.newFixedThreadPool(calls.size());
			SingletonAppManager.getInstance().appThreadList.add(exec);
			List<Future<ArrayList<Action>>> futs = exec.invokeAll(calls);
			ret = new ArrayList<Action>(futs.get(0).get());
			double best = tools.calcActionsCost(ret);
			System.out.println("Futs size : " +futs.size());
			for(int i = 1; i<futs.size(); i++) {
				ArrayList<Action> curr = futs.get(i).get();
				if(tools.calcActionsCost(curr) < best) {
					best = tools.calcActionsCost(curr);
					ret = new ArrayList<Action>(curr);
				}
				// SON FRAME COST UPDATE
				mm.updateBestBound(best);
			}
			exec.shutdownNow();
			SingletonAppManager.getInstance().appThreadList.remove(exec);
		} catch(Exception e) {
			LG.writeToConsole("Error in solveClusterImpr; " + e.toString());
			e.printStackTrace();
		}
		return ret;
	}

	public static ArrayList<Action> solveCluster(MainModel mm, ArrayList<Order> ords, double mut, double co, int pop, int msMax, int pLimit) {
		int xdcCount = mm.crossdocks.size();
		pLimit = (pLimit == 0 ? Runtime.getRuntime().availableProcessors() : pLimit);
		//increase the processor counts by the number of available clients, to avoid bottlenecking::
		pLimit += SingletonAppManager.getInstance().networker.getClientCount();
		Problem p = new Problem(mm, ords);
		ArrayList<Problem> plist = new ArrayList<Problem>();
		p.setClusterSize(1+xdcCount);
		p.initActionListDouble();
		p.setMonotonicSuppliers(true);
		p.updateIsMainCluster(true);
		p.addActionDouble(p::trActionsForGivenFunctionsDouble);
		for(int i = 0; i<xdcCount; i++) {
			plist.add(new Problem(mm, ords, i));
			p.addActionDouble(plist.get(i)::xdcActionsForGivenFunctionsDouble);
		}

		pLimit = (pLimit == 0 ? Runtime.getRuntime().availableProcessors() : pLimit);
		final ExecutorService exec = Executors.newFixedThreadPool(pLimit);
		SingletonAppManager.getInstance().appThreadList.add(exec);

		Factory<Genotype<IntegerGene>> gt =
				Genotype.of(IntegerChromosome.of(0, xdcCount, ords.size()));

		Engine<IntegerGene, Double> engine = Engine
				.builder(p::clusterActionsForGivenFunctionsDouble, gt)
				.alterers(
						new MultiPointCrossover<>(co),
						new Mutator<>(mut)
				)
				.offspringSelector(new LinearRankSelector<>())
				.offspringFraction(0.6)
				.optimize(Optimize.MINIMUM)
				.populationSize(pop)
				.executor(exec)
				.build();

		EvolutionStatistics<Double, DoubleMomentStatistics> stats =
				EvolutionStatistics.ofNumber();

		Phenotype<IntegerGene, Double> result = engine.stream()
				.limit(byExecutionTime(Duration.of(msMax, ChronoUnit.MILLIS)))
				.peek(stats)
				.peek(e -> mm.updateIter())
				.collect(EvolutionResult.toBestPhenotype());

		exec.shutdownNow();
		SingletonAppManager.getInstance().appThreadList.remove(exec);
		//LG.writeToConsole("Done Optimizing, " + result.getRawFitness());
		//LG.writeToConsole(result.getGenotype().toString());

		//System.out.println(stats);

		//reproduce result
		double best = result.getRawFitness(), bestBound;
		p.initActionList();
		p.addAction(p::trActionsForGivenFunctions);
		for(int i = 0; i<xdcCount; i++) {
			Problem tmp = new Problem(mm, ords, i);
			p.addAction(tmp::xdcActionsForGivenFunctions);
		}
		ArrayList<Action> ret = p.clusterActionsForGivenFunctions(result.getGenotype());
		ArrayList<Action> r2 = new ArrayList<Action>(ret);
		bestBound = tools.calcActionsCost(ret);
		int k = 0;
		while(tools.calcActionsCost(r2) > best + 1 && k++ < 50) {
			r2 = p.clusterActionsForGivenFunctions(result.getGenotype());
			System.out.println("Found " + tools.calcActionsCost(r2) + ", best " + best);
			if(tools.calcActionsCost(r2) < bestBound) {
				bestBound = tools.calcActionsCost(r2);
				ret = new ArrayList<Action>(r2);
			}
			// SON FRAME COST UPDATE
			mm.updateBestBound(best);
		}
		if(tools.calcActionsCost(ret) > best) ret.add(new Action(5, "Best: " + best + ", but were not able to find it"));
		ret.add(new Action(5, "STATS: " + stats.toString()));
		ret.add(new Action(5, "Took " + k + " many tries to reproduce"));
		return ret;
	}

	public static ArrayList<Action> solveCluster(MainModel mm, ArrayList<Order> ords) {
		return solveCluster(mm, ords, mm.heuConfig.mut[0], mm.heuConfig.co[0], mm.heuConfig.pop[0], mm.heuConfig.msMax[0], mm.heuConfig.pLimit[0]);
	}

	public static double xdcCluster(MainModel mm, ArrayList<Order> ords, int xdcIndex, double mut, double co, int pop, int iter, int pLimit) {
		//first, check if we have idle clients in the network:
		if(!SingletonAppManager.getInstance().isAppAGuest) {
			//do not make them single line because the second one will throw error when mixed:
			if(SingletonAppManager.getInstance().networker.hasIdleClient()) {
				//return the solution generated by the client:
				return SingletonAppManager.getInstance().networker.solveWork(ords, xdcIndex+1);
			}
		}
		int minTruck = tools.getMinTruckCount(ords, mm.crossdocks.get(xdcIndex).wTR, mm.crossdocks.get(xdcIndex).vTR);
		Factory<Genotype<IntegerGene>> gt =
				Genotype.of(IntegerChromosome.of(0, minTruck, ords.size()));

		Problem p = new Problem(mm, ords, xdcIndex);
		p.setClusterSize(minTruck+1);
		p.initActionListDouble();
		p.setMonotonicSuppliers(true);
		p.addActionDouble(p::buildActionsDirectXDC);
		for(int i = 0; i<minTruck; i++) p.addActionDouble(p::buildActionsXDCMR);

		pLimit = (pLimit == 0 ? Runtime.getRuntime().availableProcessors() : pLimit);
		final ExecutorService exec = Executors.newFixedThreadPool(pLimit);
		SingletonAppManager.getInstance().appThreadList.add(exec);

		Engine<IntegerGene, Double> engine = Engine
				.builder(p::clusterActionsForGivenFunctionsDouble, gt)
				.alterers(
						new MultiPointCrossover<>(co),
						new Mutator<>(mut)
				)
				.offspringSelector(new LinearRankSelector<>())
				.offspringFraction(0.6)
				.optimize(Optimize.MINIMUM)
				.populationSize(pop)
				.executor(exec)
				.build();

		Phenotype<IntegerGene, Double> result = engine.stream()
				.limit(bySteadyFitness(iter))
				.collect(EvolutionResult.toBestPhenotype());

		exec.shutdownNow();
		SingletonAppManager.getInstance().appThreadList.remove(exec);

		return result.getRawFitness() + p.buildActionsXDCTR();
	}

	public static double xdcCluster(MainModel mm, ArrayList<Order> ords, int xdcIndex) {
		if(ords.size() < 1) return 0;
		return xdcCluster(mm, ords, xdcIndex, mm.heuConfig.mut[4], mm.heuConfig.co[4], mm.heuConfig.pop[4], mm.heuConfig.iter[4], mm.heuConfig.pLimit[4]);
	}

	public static double xdcCluster(MainModel mm, ArrayList<Order> ords, int xdcIndex, int pLimit) {
		//used for distributed computing.
		if(ords.size() < 1) return 0;
		return xdcCluster(mm, ords, xdcIndex, mm.heuConfig.mut[4], mm.heuConfig.co[4], mm.heuConfig.pop[4], mm.heuConfig.iter[4], pLimit);
	}

	public static ArrayList<Action> xdcClusterReadable(MainModel mm, ArrayList<Order> ords, int xdcIndex, double mut, double co, int pop, int iter, int pLimit) {
		int minTruck = tools.getMinTruckCount(ords, mm.crossdocks.get(xdcIndex).wTR, mm.crossdocks.get(xdcIndex).vTR);
		Factory<Genotype<IntegerGene>> gt =
				Genotype.of(IntegerChromosome.of(0, minTruck, ords.size()));

		Problem p = new Problem(mm, ords, xdcIndex);
		p.setClusterSize(minTruck+1);
		p.initActionListDouble();
		p.setMonotonicSuppliers(true);//might wanna look at this later
		p.addActionDouble(p::buildActionsDirectXDC);
		for(int i = 0; i<minTruck; i++) p.addActionDouble(p::buildActionsXDCMR);

		pLimit = (pLimit == 0 ? Runtime.getRuntime().availableProcessors() : pLimit);
		final ExecutorService exec = Executors.newFixedThreadPool(pLimit);
		SingletonAppManager.getInstance().appThreadList.add(exec);

		Engine<IntegerGene, Double> engine = Engine
				.builder(p::clusterActionsForGivenFunctionsDouble, gt)
				.alterers(
						new MultiPointCrossover<>(co),
						new Mutator<>(mut)
				)
				.offspringSelector(new LinearRankSelector<>())
				.offspringFraction(0.6)
				.optimize(Optimize.MINIMUM)
				.populationSize(pop)
				.executor(exec)
				.build();

		Phenotype<IntegerGene, Double> result = engine.stream()
				.limit(bySteadyFitness(iter))
				.collect(EvolutionResult.toBestPhenotype());

		exec.shutdownNow();
		SingletonAppManager.getInstance().appThreadList.remove(exec);

		//reproduce result
		double best = result.getRawFitness(), bestBound;
		p.initActionList();
		p.addAction(p::buildActionsDirectXDCreadable);
		for(int i = 0; i<minTruck; i++) p.addAction(p::buildActionsXDCMRreadable);
		ArrayList<Action> ret = p.clusterActionsForGivenFunctions(result.getGenotype());
		ArrayList<Action> r2 = new ArrayList<Action>(ret);
		bestBound = tools.calcActionsCost(ret);
		int k = 0;
		while(tools.calcActionsCost(r2) > best + 1 && k++ < 50) {
			r2 = p.clusterActionsForGivenFunctions(result.getGenotype());
			if(tools.calcActionsCost(r2) < bestBound) {
				bestBound = tools.calcActionsCost(r2);
				ret = new ArrayList<Action>(r2);
			}
		}
		ret.addAll(p.buildActionsXDCTRreadable());
		return ret;
	}

	public static ArrayList<Action> xdcClusterReadable(MainModel mm, ArrayList<Order> ords, int xdcIndex) {
		if(ords.size() < 1) return new ArrayList<Action>();
		return xdcClusterReadable(mm, ords, xdcIndex, mm.heuConfig.mut[4], mm.heuConfig.co[4], mm.heuConfig.pop[4], mm.heuConfig.iter[4], mm.heuConfig.pLimit[4]);
	}

	public static double trCluster(MainModel mm, ArrayList<Order> ords, double mut, double co, int pop, int iter, int msMax, int pLimit) {
		if(!SingletonAppManager.getInstance().isAppAGuest) {
			//do not make them single line because the second one will throw error when mixed:
			if(SingletonAppManager.getInstance().networker.hasIdleClient()) {
				return SingletonAppManager.getInstance().networker.solveWork(ords, 0);
			}
		}
		int minTruck = tools.getMinTruckCount(ords, mm.modelConfig.trMrW, mm.modelConfig.trMrV);
		minTruck = (int)Math.max(ords.size()/mm.modelConfig.mrStops + 1, minTruck);
		Factory<Genotype<IntegerGene>> gt =
				Genotype.of(IntegerChromosome.of(0, minTruck, ords.size()));

		Problem p = new Problem(mm, ords);
		p.setClusterSize(minTruck+1);
		p.initActionListDouble();
		p.setMonotonicSuppliers(true);//might wanna look at this later
		p.addActionDouble(p::buildActionsDirectTR);
		for(int i = 0; i<minTruck; i++) p.addActionDouble(p::buildActionsTRMR);

		pLimit = (pLimit == 0 ? Runtime.getRuntime().availableProcessors() : pLimit);
		final ExecutorService exec = Executors.newFixedThreadPool(pLimit);
		SingletonAppManager.getInstance().appThreadList.add(exec);

		Engine<IntegerGene, Double> engine = Engine
				.builder(p::clusterActionsForGivenFunctionsDouble, gt)
				.alterers(
						new MultiPointCrossover<>(co),
						new Mutator<>(mut)
				)
				.offspringSelector(new LinearRankSelector<>())
				.offspringFraction(0.6)
				.optimize(Optimize.MINIMUM)
				.populationSize(pop)
				.executor(exec)
				.build();

		Phenotype<IntegerGene, Double> result = engine.stream()
				.limit(bySteadyFitness(iter))
				//.limit(byExecutionTime(Duration.of(msMax, ChronoUnit.MILLIS)))
				.collect(EvolutionResult.toBestPhenotype());

		exec.shutdownNow();
		SingletonAppManager.getInstance().appThreadList.remove(exec);

		return result.getRawFitness();
	}

	public static double trCluster(MainModel mm, ArrayList<Order> ords, int pLimit) {
		//to be used in distributed computing:
		if(ords.size() < 1) return 0;
		return trCluster(mm, ords, mm.heuConfig.mut[3], mm.heuConfig.co[3], mm.heuConfig.pop[3], mm.heuConfig.iter[3], mm.heuConfig.msMax[3], pLimit);
	}

	public static double trCluster(MainModel mm, ArrayList<Order> ords) {
		if(ords.size() < 1) return 0;
		return trCluster(mm, ords, mm.heuConfig.mut[3], mm.heuConfig.co[3], mm.heuConfig.pop[3], mm.heuConfig.iter[3], mm.heuConfig.msMax[3], mm.heuConfig.pLimit[3]);
	}

	public static ArrayList<Action> trClusterReadable(MainModel mm, ArrayList<Order> ords, double mut, double co, int pop, int iter, int pLimit) {
		int minTruck = tools.getMinTruckCount(ords, mm.modelConfig.trMrW, mm.modelConfig.trMrV);
		minTruck = (int)Math.max(ords.size()/mm.modelConfig.mrStops + 1, minTruck);
		Factory<Genotype<IntegerGene>> gt =
				Genotype.of(IntegerChromosome.of(0, minTruck, ords.size()));

		Problem p = new Problem(mm, ords);
		p.setClusterSize(minTruck+1);
		p.initActionListDouble();
		p.setMonotonicSuppliers(true);//might wanna look at this later
		p.addActionDouble(p::buildActionsDirectTR);
		for(int i = 0; i<minTruck; i++) p.addActionDouble(p::buildActionsTRMR);

		final ExecutorService exec = Executors.newFixedThreadPool(pLimit);
		SingletonAppManager.getInstance().appThreadList.add(exec);

		Engine<IntegerGene, Double> engine = Engine
				.builder(p::clusterActionsForGivenFunctionsDouble, gt)
				.alterers(
						new MultiPointCrossover<>(co),
						new Mutator<>(mut)
				)
				.offspringSelector(new LinearRankSelector<>())
				.offspringFraction(0.6)
				.optimize(Optimize.MINIMUM)
				.populationSize(pop)
				.executor(exec)
				.build();

		Phenotype<IntegerGene, Double> result = engine.stream()
				.limit(bySteadyFitness(iter))
				.collect(EvolutionResult.toBestPhenotype());

		exec.shutdownNow();
		SingletonAppManager.getInstance().appThreadList.remove(exec);

		//reproduce result
		double best = result.getRawFitness(), bestBound;
		p.initActionList();
		p.addAction(p::buildActionsDirectTRreadable);
		for(int i = 0; i<minTruck; i++) p.addAction(p::buildActionsTRMRreadable);
		ArrayList<Action> ret = p.clusterActionsForGivenFunctions(result.getGenotype());
		ArrayList<Action> r2 = new ArrayList<Action>(ret);
		bestBound = tools.calcActionsCost(ret);
		int k = 0;
		while(tools.calcActionsCost(r2) > best + 1 && k++ < 50) {
			r2 = p.clusterActionsForGivenFunctions(result.getGenotype());
			if(tools.calcActionsCost(r2) < bestBound) {
				bestBound = tools.calcActionsCost(r2);
				ret = new ArrayList<Action>(r2);
			}
		}
		return ret;
	}

	public static ArrayList<Action> trClusterReadable(MainModel mm, ArrayList<Order> ords) {
		if(ords.size() < 1) return new ArrayList<Action>();
		return trClusterReadable(mm, ords, mm.heuConfig.mut[3], mm.heuConfig.co[3], mm.heuConfig.pop[3], mm.heuConfig.iter[3], mm.heuConfig.pLimit[3]);
	}

	public static void hyperParamOptGlobal(MainModel mm, ArrayList<Order> ords) {
		Problem p = new Problem(mm, ords);
		int popSize = 25;

		Factory<Genotype<DoubleGene>> gt =
				Genotype.of(DoubleChromosome.of(0, 1, 20));

		final ExecutorService exec = Executors.newFixedThreadPool(1);
		SingletonAppManager.getInstance().appThreadList.add(exec);

		Engine<DoubleGene, Double> engine = Engine
				.builder(p::evalHyperParamGlobal, gt)
				.alterers(
						//new UniformCrossover<>(mm.heuConfig.co[0]),
						//new MultiPointCrossover<>(mm.heuConfig.co[0]),
						new LineCrossover<>(0.4),
						new GaussianMutator<>(0.15),
						new Mutator<>(0.15)
						//new MeanAlterer<>(0.05)
						//new SwapMutator<>(mm.heuConfig.mut[0])
						//new GaussianMutator<>(mm.heuConfig.mut[0]),
						//new MeanAlterer<>(0)
				)
				.offspringFraction(0.6)
				.optimize(Optimize.MINIMUM)
				.populationSize(popSize)
				.executor(exec)
				.build();

		EvolutionStatistics<Double, DoubleMomentStatistics> stats =
				EvolutionStatistics.ofNumber();

		Phenotype<DoubleGene, Double> result = engine.stream()
				//.limit(bySteadyFitness(15000))
				.limit(byExecutionTime(Duration.of(2880, ChronoUnit.MINUTES)))
				.peek(stats)
				.collect(EvolutionResult.toBestPhenotype());

		System.out.println(stats);
		System.out.println(result.getRawFitness());
		double[] res = result.getGenotype().getChromosome().as(DoubleChromosome.class).toArray();
		System.out.println(Arrays.toString(res));
		exec.shutdownNow();
		SingletonAppManager.getInstance().appThreadList.remove(exec);
	}

	public static void hyperParameterOptimizationXDC(MainModel mm, ArrayList<ArrayList<Order>> days, double[] objs) {

		Problem p = new Problem(mm, days, objs);
		int popSize = 50;
		int clusterThreads = Runtime.getRuntime().availableProcessors();

		Factory<Genotype<DoubleGene>> gt =
				Genotype.of(DoubleChromosome.of(0, 1, 2));

		final ExecutorService exec = Executors.newFixedThreadPool(clusterThreads);
		SingletonAppManager.getInstance().appThreadList.add(exec);

		Engine<DoubleGene, Double> engine = Engine
				.builder(p::evalHyperParam, gt)
				.alterers(
						//new UniformCrossover<>(mm.heuConfig.co[0]),
						//new MultiPointCrossover<>(mm.heuConfig.co[0]),
						new LineCrossover<>(0.4),
						new GaussianMutator<>(0.2)
						//new MeanAlterer<>(0.05)
						//new SwapMutator<>(mm.heuConfig.mut[0])
						//new GaussianMutator<>(mm.heuConfig.mut[0]),
						//new MeanAlterer<>(0)
				)
				.offspringFraction(0.6)
				.optimize(Optimize.MINIMUM)
				.populationSize(popSize)
				.executor(exec)
				.build();

		//EvolutionStatistics<Double, DoubleMomentStatistics> stats =
		//EvolutionStatistics.ofNumber();

		Phenotype<DoubleGene, Double> result = engine.stream()
				//.limit(bySteadyFitness(15000))
				.limit(byExecutionTime(Duration.of(450, ChronoUnit.MINUTES)))
				//.limit(2)
				.collect(EvolutionResult.toBestPhenotype());

		System.out.println(result.getRawFitness());
		double[] res = result.getGenotype().getChromosome().as(DoubleChromosome.class).toArray();
		System.out.println("Mutation: " + res[1] + ", Crossover: " + res[0]);
		exec.shutdownNow();
		SingletonAppManager.getInstance().appThreadList.remove(exec);
		System.exit(1);
	}

	//this is universal optimizer for a method

	public static double solveMrtr(MainModel mm, ArrayList<Order> a, double mut, double co, int pop, int iter, String[] outp, Function<Genotype<EnumGene<Integer>>, Double> fn, int msMax, int pLimit) {

		Factory<Genotype<EnumGene<Integer>>> gtf =
				Genotype.of(PermutationChromosome.ofInteger(0,a.size()));

		Selector<EnumGene<Integer>, Double> rw = new TournamentSelector<>(3);

		final ExecutorService exec = Executors.newFixedThreadPool(pLimit);
		SingletonAppManager.getInstance().appThreadList.add(exec);

		Engine<EnumGene<Integer>, Double> engine = Engine
				.builder(fn, gtf)
				.offspringSelector(new RouletteWheelSelector<>())
				.survivorsSelector(new EliteSelector<>(2, rw))
				.optimize(Optimize.MINIMUM)
				.populationSize(pop)
				.alterers(new SwapMutator<>(mut), new PartiallyMatchedCrossover<>(co))
				.executor(exec)
				.build();

		Phenotype<EnumGene<Integer>, Double> result = engine.stream()
				//.limit(iter)
				.limit(bySteadyFitness(iter))
				.limit(byFitnessThreshold(10.0))
				//.limit(byExecutionTime(Duration.of(msMax, ChronoUnit.MILLIS)))
				.collect(EvolutionResult.toBestPhenotype());

		exec.shutdownNow();
		SingletonAppManager.getInstance().appThreadList.remove(exec);

		return result.getRawFitness();
	}

	public static double solveMrtr(MainModel mm, ArrayList<Order> a, Function<Genotype<EnumGene<Integer>>, Double> fn) {
		//if(a.size() < 8) return solveMrtrBruteForceDouble(mm, a);
		if(a.size() < 1) return 0;
		if(tools.hasSingleSupplier(a)) return mm.costs.ltl(tools.getChwMerged(a));
		return solveMrtr(mm, a, mm.heuConfig.mut[2], mm.heuConfig.co[2], mm.heuConfig.pop[2], mm.heuConfig.iter[2], new String[1], fn, mm.heuConfig.msMax[2], mm.heuConfig.pLimit[2]);
	}

	public static double solveMrXdc(MainModel mm, ArrayList<Order> a, Function<Genotype<EnumGene<Integer>>, Double> fn, int xdcIndex) {
		//if(a.size() < 8) return solveMrXdcBruteForceDouble(mm, a, fn);
		if(a.size() < 1) return 0;
		if(tools.hasSingleSupplier(a)) return mm.collectionCost(tools.getChwMerged(a), a.get(0).zipcode, xdcIndex);
		return solveMrtr(mm, a, mm.heuConfig.mut[1], mm.heuConfig.co[1], mm.heuConfig.pop[1], mm.heuConfig.iter[1], new String[1], fn, mm.heuConfig.msMax[1], mm.heuConfig.pLimit[1]);
	}

	public static double solveMrXdc(MainModel mm, ArrayList<Order> a, double mut, double co, int pop, int iter, String[] outp, Function<Genotype<EnumGene<Integer>>, Double> fn, int xdcIndex, int msMax, int pLimit) {
		//if(a.size() < 8) return solveMrXdcBruteForceDouble(mm, a, fn);
		if(a.size() < 1) return 0;
		if(tools.hasSingleSupplier(a)) return mm.collectionCost(tools.getChwMerged(a), a.get(0).zipcode, xdcIndex);
		return solveMrtr(mm, a, mut, co, pop, iter, new String[1], fn, msMax, pLimit);
	}

	public static ArrayList<Action> solveMrtrReadable(MainModel mm, ArrayList<Order> a, double mut, double co, int pop, int iter, String[] outp, Function<Genotype<EnumGene<Integer>>, Double> fn, int pLimit) {

		Factory<Genotype<EnumGene<Integer>>> gtf =
				Genotype.of(PermutationChromosome.ofInteger(0,a.size()));

		Selector<EnumGene<Integer>, Double> rw = new TournamentSelector<>(3);

		final ExecutorService exec = Executors.newFixedThreadPool(pLimit);
		SingletonAppManager.getInstance().appThreadList.add(exec);

		Engine<EnumGene<Integer>, Double> engine = Engine
				.builder(fn, gtf)
				.offspringSelector(new RouletteWheelSelector<>())
				.survivorsSelector(new EliteSelector<>(2, rw))
				.optimize(Optimize.MINIMUM)
				.populationSize(pop)
				.alterers(new SwapMutator<>(mut), new PartiallyMatchedCrossover<>(co))
				.executor(exec)
				.build();

		Phenotype<EnumGene<Integer>, Double> result = engine.stream()
				//.limit(iter)
				.limit(bySteadyFitness(iter))
				.limit(byFitnessThreshold(10.0))
				//.limit(byExecutionTime(iter))
				.collect(EvolutionResult.toBestPhenotype());

		exec.shutdownNow();
		SingletonAppManager.getInstance().appThreadList.remove(exec);

		outp[0] = "TR," + result.getGeneration() + "," + result.getRawFitness();
		String str = result.getGenotype().getChromosome().toSeq().toString();
		String[] seqStr = str.substring(1, str.length()-1).split(",");
		return (new Problem(mm, tools.sequence(a, seqStr))).buildActionsMrtrReadable();
	}

	public static ArrayList<Action> solveMrtrReadable(MainModel mm, ArrayList<Order> a, Function<Genotype<EnumGene<Integer>>, Double> fn) {
		//if(a.size() < 8) return solveMrtrBruteForce(mm, a);
		if(a.size() < 1) return new ArrayList<Action>();
		if(tools.hasSingleSupplier(a)) {
			ArrayList<Action> ret = new ArrayList<Action>();
			ret.add(new Action(2, mm.costs.ltl(tools.getChwMerged(a)), mm.decisionDay, a));
			return ret;
		}
		return solveMrtrReadable(mm, a, mm.heuConfig.mut[2], mm.heuConfig.co[2], mm.heuConfig.pop[2], mm.heuConfig.iter[2], new String[1], fn, mm.heuConfig.pLimit[2]);
	}

	public static ArrayList<Action> solveMrXdcReadable(MainModel mm, ArrayList<Order> a, double mut, double co, int pop, int iter, String[] outp, Function<Genotype<EnumGene<Integer>>, Double> fn, int xdcIndex, int pLimit) {

		Factory<Genotype<EnumGene<Integer>>> gtf =
				Genotype.of(PermutationChromosome.ofInteger(0,a.size()));

		Selector<EnumGene<Integer>, Double> rw = new TournamentSelector<>(3);

		final ExecutorService exec = Executors.newFixedThreadPool(pLimit);
		SingletonAppManager.getInstance().appThreadList.add(exec);

		Engine<EnumGene<Integer>, Double> engine = Engine
				.builder(fn, gtf)
				.offspringSelector(new RouletteWheelSelector<>())
				.survivorsSelector(new EliteSelector<>(2, rw))
				.optimize(Optimize.MINIMUM)
				.populationSize(pop)
				.alterers(new SwapMutator<>(mut), new PartiallyMatchedCrossover<>(co))
				.executor(exec)
				.build();

		Phenotype<EnumGene<Integer>, Double> result = engine.stream()
				.limit(bySteadyFitness(iter))
				.limit(byFitnessThreshold(10.0))
				.collect(EvolutionResult.toBestPhenotype());

		exec.shutdownNow();
		SingletonAppManager.getInstance().appThreadList.remove(exec);

		outp[0] = "TR," + result.getGeneration() + "," + result.getRawFitness();
		String str = result.getGenotype().getChromosome().toSeq().toString();
		String[] seqStr = str.substring(1, str.length()-1).split(",");
		return (new Problem(mm, tools.sequence(a, seqStr), xdcIndex)).buildActionsXDCReadable();
	}

	public static ArrayList<Action> solveMrXdcReadable(MainModel mm, ArrayList<Order> a, Function<Genotype<EnumGene<Integer>>, Double> fn, int xdcIndex) {
		//if(a.size() < 8) return solveMrXdcBruteForce(mm, a, xdcIndex);
		if(a.size() < 1) return new ArrayList<Action>();
		if(tools.hasSingleSupplier(a)) {
			ArrayList<Action> ret = new ArrayList<Action>();
			ret.add(new Action(2, mm.costs.ltl(tools.getChwMerged(a)), mm.decisionDay, a));
			return ret;
		}
		return solveMrXdcReadable(mm, a, mm.heuConfig.mut[2], mm.heuConfig.co[2], mm.heuConfig.pop[2], mm.heuConfig.iter[2], new String[1], fn, xdcIndex, mm.heuConfig.pLimit[2]);
	}
}
