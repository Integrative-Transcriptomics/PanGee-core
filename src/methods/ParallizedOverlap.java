package methods;

import java.io.PrintStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import main.Initializer;
import main.Parameters;

import org.omg.Dynamic.Parameter;

import similarityCalculation.OverlappingGroup;
import supergenome.SuperGenome;
import supergenome.SuperIdDistributor;
import datastructure.Gene;
import datastructure.PanGenome;
import datastructure.SuperGene;
import datastructure.SuperGenomifiedGene;

public class ParallizedOverlap {


	public static PrintStream out = System.out;

	//main data structure
	private PanGenome panG;

	//all SuperGenomifiedGenes per genome
	private Map<String, List<SuperGenomifiedGene>> superAnnotationMap;
	//AdjacenceList for overlapping genes
	private Map<SuperGenomifiedGene, LinkedList<SuperGenomifiedGene>> overlappingMap = new HashMap<SuperGenomifiedGene, LinkedList<SuperGenomifiedGene>>();

	//SuperGenomeMap is the alignment
	private Map<String, String> superGenomeMap;

	//HashSet of genes that are to long because of the alignment
	private HashSet<SuperGenomifiedGene> bigGenes = new HashSet<SuperGenomifiedGene>();


	//Class Constructor
	public ParallizedOverlap(PanGenome panG) throws InterruptedException{
		out = Initializer.out;
		this.panG = panG;
		this.superAnnotationMap = createSuperAnnotationMap(true, true); 
		this.superGenomeMap  =  createSuperGenomeMap();
	}



	//main method to calculate SuperGenes based on their overlap in the alignment
	public void predictOverlappingOrthologiesPARALLEL() throws InterruptedException{

		LinkedList<List<SuperGenomifiedGene>> superGenomifiedGenes = new LinkedList<List<SuperGenomifiedGene>>();
		List<SuperGenomifiedGene> ssgs = new LinkedList<SuperGenomifiedGene>();

		for( List<SuperGenomifiedGene> g : superAnnotationMap.values()){

			superGenomifiedGenes.add(g);

			for(SuperGenomifiedGene sg : g){
				ssgs.add(sg);
			}

		}

		LinkedList<Tupel> tupel = new LinkedList<Tupel>();

		out.println("Calculate pairwise gene overlapp between genomes");

		for(int i = 0; i< superGenomifiedGenes.size(); i++){
			for(int j = i + 1; j< superGenomifiedGenes.size(); j++){
				tupel.add(new Tupel(i,j));
			}
		}


		//parallelized construction of the overlappingMap
		MyRunnableGeneOverlap sa = new MyRunnableGeneOverlap(tupel, superGenomifiedGenes);

		Thread[] threadPool = new Thread[Math.min(Parameters.threads, superGenomifiedGenes.size())];

		for (int j = 0; j < threadPool.length;j++){

			threadPool[j] = new Thread(sa);

			threadPool[j].start();


		}

		for (int j = 0; j < threadPool.length;j++){


			threadPool[j].join();

		}

		threadPool = null;



		//parallelized calculation of Overlapping Groups

		out.println("Calculating sets of overlapping genes");
		List<OverlappingGroup> ovgs = new LinkedList<OverlappingGroup>();
		List<SuperGene> orphans = new LinkedList<SuperGene>();



		MyRunnableCreateOverlappingGroups createOVG = new MyRunnableCreateOverlappingGroups(ssgs, ovgs, orphans);

		threadPool = new Thread[Parameters.threads];

		for (int j = 0; j < threadPool.length;j++){

			threadPool[j] = new Thread(createOVG);

			threadPool[j].start();


		}

		for (int j = 0; j < threadPool.length;j++){


			threadPool[j].join();

		}

		threadPool = null;

		ovgs = createOVG.ovg;


		//Create one OverlappingGroup for all BigGenes
		OverlappingGroup bigOVG = new OverlappingGroup(superGenomeMap, this.panG.getSuperG(), Parameters.overlapThreshold, Parameters.distanceThreshold);

		for(SuperGenomifiedGene ssg : bigGenes){

			bigOVG.addGene(ssg, ssg.getGenomeID());

		}

		ovgs.add(bigOVG);



		//Calculate all SuperGenes from the OverlappingGroups and add the previous found Orphans (also SuperGenes)
		out.println("Creating SuperGenes");
		calculateSuperGenes(ovgs);
		this.panG.getSuperGenes().addAll(createOVG.orphans);

		this.panG.handleMappabilityIssuedGenes();


		//		out.println("Sorting SuperGenes");

		for(SuperGene sg : this.panG.getSuperGenes()){
			sg.setAttributes();
			this.addOrthologsToOutput(sg);
		}

		//		MyRunnableGroupUpdater updater = new MyRunnableGroupUpdater(this.panG.getSuperGenes());
		//
		//
		//		threadPool = new Thread[Math.max(Parameters.threads, this.panG.getSuperGenes().size())];
		//
		//		for (int j = 0; j < threadPool.length;j++){
		//
		//			threadPool[j] = new Thread(updater);
		//
		//			threadPool[j].start();
		//
		//
		//		}
		//
		//		for (int j = 0; j < threadPool.length;j++){
		//
		//
		//			threadPool[j].join();
		//
		//		}
		//
		//		threadPool = null;

		//		updateAllSuperGenes((LinkedList<SuperGene>) this.panG.getSuperGenes());

		SuperIdDistributor distributor = new SuperIdDistributor(this.getAllOrthologs(true),
				panG.getGenomeMap(), panG.getAnnotationMap(), panG.getSuperG(), Parameters.prefix);

		distributor.setSuperGenes(this.getAllOrthologs(true));
		distributor.distributeIds();



		out.println("Done!");

	}


	/**
	 * private class for the representation of a Tupel of two integer
	 */
	private class Tupel{

		int a;
		int b;

		Tupel(int i, int j){

			a = i;
			b = j;

		}

	}

	/**
	 * parallelization of overlappingGroup processing step
	 */
	private class MyRunnableGeneOverlap implements Runnable {

		//Set of Tupel, i.e. every pair of Genomes = (n * (n-1))/2
		LinkedList<Tupel> input;

		//Set of all genes per genome
		LinkedList<List<SuperGenomifiedGene>> genes;
		int i;

		//only important for outputting the percentages of progress
		HashSet<Integer> outPutSet = new HashSet<Integer>();

		public MyRunnableGeneOverlap(LinkedList<Tupel> input, LinkedList<List<SuperGenomifiedGene>> genes){
			this.input = input;
			this.genes = genes;
			this.i = input.size();
		}

		public void run(){

			long time = System.currentTimeMillis();

			//for all Tupels or all pairs of Genomes
			while(input.size()>0){

				Tupel tmp;

				//lock tupel list
				synchronized (input) {

					//get first entry and remove it from the list
					if(input.size()>0){
						tmp = input.getFirst();
						input.removeFirst();
					} else {
						break;
					}


					//output the progress
					long duration = System.currentTimeMillis() - time;
					if(duration > 1 && (i / 20) > 0){
						if ((i - input.size()) % (i / 20) < 100) {
							if (!outPutSet.contains((i - input.size())
									/ (i / 20))) {
								out.println(((i - input.size())
										/ (i / 20) * 5)
										+ " % calculated.  Used time: " + TimeUnit.MILLISECONDS.toSeconds(duration)
										+ " seconds ("
										+ TimeUnit.MILLISECONDS.toMinutes(duration)
										+ " minutes).");
								outPutSet.add((i - input.size()) / (i / 20));
							}
						}
					}
				}

				//if their is still work to do
				if(tmp != null){

					//find the overlapping genes between the two genomes
					findOverlappingGenesBetweenGenomes(genes.get(tmp.a), genes.get(tmp.b));



				}
			}
		}
	}




	/**
	 * Method that finds all overlapping genes between two genomes
	 * The respective lists of genes have to be sorted!
	 * 
	 * @param g1, list of all genes of genome g1
	 * @param g2, list of all genes of genome g2
	 */
	private void findOverlappingGenesBetweenGenomes(List<SuperGenomifiedGene> g1, List<SuperGenomifiedGene> g2) {

		//variable represents the i-th gene in genome 2 to lock at first
		int tmp = 0;

		//overall genes of genome 1
		for(SuperGenomifiedGene ssg : g1){

			//overall genes of genome 2, begin with the i-th gene
			for(int i = tmp; i< g2.size(); i++){

				//if the genes overlap
				if(SuperGenomifiedGene.geneOverlap(ssg, g2.get(i))){

					//add to the OverlappingHashMap
					addToOverlappingMap(ssg, g2.get(i));

					//if they not overlap and the i-th gene is further downstream in the SG	
				} else if (ssg.getEnd() < g2.get(i).getStart()) {
					//stop
					break;

					//if the i-th gene is further upstream in the SG	
				} else {
					//start the next lockup at this gene
					tmp++;

				}

			}
		}

	}


	/**
	 * Method that add two SuperGenomified Genes to the overlappingMap
	 * Only meaningful if they really overlap...
	 * 
	 * @param ssg1
	 * @param ssg2
	 */
	private void addToOverlappingMap(SuperGenomifiedGene ssg1, SuperGenomifiedGene ssg2){


		if(!overlappingMap.containsKey(ssg1)){

			LinkedList<SuperGenomifiedGene> tmp_ssg = new LinkedList<SuperGenomifiedGene>();
			tmp_ssg.add(ssg2);

			synchronized(overlappingMap){
				overlappingMap.put(ssg1, tmp_ssg);
			}
		} else {

			synchronized(overlappingMap){
				LinkedList<SuperGenomifiedGene> tmp_ssg = overlappingMap.get(ssg1);

				tmp_ssg.add(ssg2);
			}
		}

		if(!overlappingMap.containsKey(ssg2)){

			LinkedList<SuperGenomifiedGene> tmp_ssg = new LinkedList<SuperGenomifiedGene>();
			tmp_ssg.add(ssg1);

			synchronized(overlappingMap){
				overlappingMap.put(ssg2, tmp_ssg);
			}
		} else {

			synchronized(overlappingMap){
				LinkedList<SuperGenomifiedGene> tmp_ssg = overlappingMap.get(ssg2);

				tmp_ssg.add(ssg1);
			}
		}

	}

	/**
	 * old Method for creating the OverlappingGroups
	 */
	/*	
	private List<OverlappingGroup> createOverlappingGroups(){

		List<OverlappingGroup> ovg = new LinkedList<OverlappingGroup>();
		HashSet<SuperGenomifiedGene> usedGenes = new HashSet<SuperGenomifiedGene>();


		for( List<SuperGenomifiedGene> g : superAnnotationMap.values()){
			for(SuperGenomifiedGene ssg : g){

				if(usedGenes.contains(ssg)){
					continue;
				}  

				if (tooLong(ssg)){

					bigGenes.add(ssg);

				} else {

					if(overlappingMap.containsKey(ssg)){

						OverlappingGroup og = gatherGenesForOverlap(ssg);

						ovg.add(og);

						for(SuperGenomifiedGene i : og.getStartList()){

							usedGenes.add(i);
						}

						//case that the gene is an orphan
					} else {

						LinkedList<SuperGenomifiedGene> t_ssg = new LinkedList<SuperGenomifiedGene>();
						t_ssg.add(ssg);
						LinkedList<String> id_ssg = new LinkedList<String>();
						id_ssg.add(ssg.getGenomeID());
						SuperGene sg = new SuperGene(ssg.getSource(), ssg.getOrigin(), ssg.getId(), ssg.getName(), ssg.getType(), ssg.getStart(), ssg.getEnd(), ssg.getStrand(), ssg.getDescription(), t_ssg, id_ssg);
						this.panG.getSuperGenes().add(sg);
					}
				}

			}
		}

		return ovg;

	}
	 */



	/**
	 * parallelization of overlappingGroup processing step
	 */
	private class MyRunnableCreateOverlappingGroups implements Runnable {

		//all genes of all the genomes
		LinkedList<SuperGenomifiedGene> ssgs = new LinkedList<SuperGenomifiedGene>();

		//resulting OverlappingGroups
		List<OverlappingGroup> ovg;

		//Lookup table if a gene has already been processed
		HashSet<SuperGenomifiedGene> usedGenes = new HashSet<SuperGenomifiedGene>();

		//Genes that do not occur in the overlappingMap are orphans
		List<SuperGene> orphans;

		//Lookup table of genes that are already in an OverlappingGroup
		HashSet<SuperGenomifiedGene> inOVG = new HashSet<SuperGenomifiedGene>();


		public MyRunnableCreateOverlappingGroups(List<SuperGenomifiedGene> ssgs, List<OverlappingGroup> ovg, List<SuperGene> orphans){


			this.ovg = ovg;
			this.orphans = orphans;

			for(SuperGenomifiedGene s : ssgs){

				this.ssgs.add(s);

			}



		}

		//new version
		public void run(){

			//over all genes
			while(ssgs.size() > 0){

				SuperGenomifiedGene ssg;

				//lock the list and get a gene that was not already processed
				synchronized (ssgs) {


					//get first gene from the list
					if(ssgs.size() > 0){
						ssg = ssgs.getFirst();
						ssgs.removeFirst();
					} else {
						break;
					}

					synchronized (usedGenes) {


						//look if the gene was not already been processed
						while(usedGenes.contains(ssg) && ssgs.size() > 0){

							if(ssgs.size() > 0){
								ssg = ssgs.getFirst();
								ssgs.removeFirst();

							} else {
								break;
							}

						}


						if(!(ssgs.size()>0)){
							break;
						}

					}


				}

				//to long genes are treated separately 
				if (tooLong(ssg)){

					synchronized (bigGenes) {
						bigGenes.add(ssg);
					}

					continue;
				}  


				//add the current gene to the processed genes
				//and all the overlapping genes because they will end in the same OverlappingGroup
				synchronized (usedGenes) {

					usedGenes.add(ssg);

					//only if the current genes occurs in the OverlappingMap
					if(overlappingMap.containsKey(ssg)){

						for(SuperGenomifiedGene s : overlappingMap.get(ssg)){

							//check if the overlapping genes are no orphans
							if(overlappingMap.get(s) == null || overlappingMap.get(s).isEmpty()){
								out.println("Orphan in Adjacence List!");
								System.exit(1);
							}

							usedGenes.add(s);
						}
					} 
				}



				//case that the gene is an orphan
				if (!overlappingMap.containsKey(ssg)){

					LinkedList<SuperGenomifiedGene> t_ssg = new LinkedList<SuperGenomifiedGene>();
					t_ssg.add(ssg);
					LinkedList<String> id_ssg = new LinkedList<String>();
					id_ssg.add(ssg.getGenomeID());

					//create a SuperGene for that orphan
					SuperGene sg = new SuperGene(ssg.getSource(), ssg.getOrigin(), ssg.getId(), ssg.getName(), ssg.getType(), ssg.getStart(), ssg.getEnd(), ssg.getStrand(), ssg.getDescription(), t_ssg, id_ssg);

					synchronized (orphans) {
						orphans.add(sg);
					}


					//construct a OverlappingGroup and add it to the set	
				} else {


					OverlappingGroup og = gatherGenesForOverlap(ssg);


					synchronized (ovg) {

						//check if this OverlappingGroup is not already ready present in the set
						boolean toAdd = true;
						for(SuperGenomifiedGene g : og.getStartList()){

							synchronized (usedGenes) {
								usedGenes.add(g);
							}


							if(inOVG.contains(g)){
								toAdd = false;
								break;

							} 

							inOVG.add(g);

						}


						if(toAdd){
							ovg.add(og);
						}

					}


				}


			}

		}



		//old
		//		public void run(){
		//
		//			//over all genes
		//			while(ssgs.size() > 0){
		//
		//				SuperGenomifiedGene ssg;
		//
		//				//lock the list and get a gene that was not already processed
		//				synchronized (ssgs) {
		//
		//
		//					//get first gene from the list
		//					if(ssgs.size() > 0){
		//						ssg = ssgs.getFirst();
		//						ssgs.removeFirst();
		//					} else {
		//						break;
		//					}
		//
		//
		//					//look if the gene was not already been processed
		//					while(usedGenes.contains(ssg) && ssgs.size() > 0){
		//
		//						if(ssgs.size() > 0){
		//							ssg = ssgs.getFirst();
		//							ssgs.removeFirst();
		//
		//						} else {
		//							break;
		//						}
		//
		//					}
		//
		//
		//					if(!(ssgs.size()>0)){
		//						break;
		//					}
		//
		//					//to long genes are treated separately 
		//					if (tooLong(ssg)){
		//
		//						synchronized (bigGenes) {
		//							bigGenes.add(ssg);
		//						}
		//
		//						continue;
		//					}  
		//
		//
		//					//add the current gene to the processed genes
		//					//and all the overlapping genes because they will end in the same OverlappingGroup
		//					synchronized (usedGenes) {
		//
		//						usedGenes.add(ssg);
		//
		//						//only if the current genes occurs in the OverlappingMap
		//						if(overlappingMap.containsKey(ssg)){
		//
		//							for(SuperGenomifiedGene s : overlappingMap.get(ssg)){
		//
		//								//check if the overlapping genes are no orphans
		//								if(overlappingMap.get(s) == null || overlappingMap.get(s).isEmpty()){
		//									out.println("Orphan in Adjacence List!");
		//									System.exit(1);
		//								}
		//
		//								usedGenes.add(s);
		//							}
		//						} 
		//					}
		//
		//
		//				}
		//
		//
		//
		//
		//				//case that the gene is an orphan
		//				if (!overlappingMap.containsKey(ssg)){
		//
		//					LinkedList<SuperGenomifiedGene> t_ssg = new LinkedList<SuperGenomifiedGene>();
		//					t_ssg.add(ssg);
		//					LinkedList<String> id_ssg = new LinkedList<String>();
		//					id_ssg.add(ssg.getGenomeID());
		//
		//					//create a SuperGene for that orphan
		//					SuperGene sg = new SuperGene(ssg.getSource(), ssg.getOrigin(), ssg.getId(), ssg.getName(), ssg.getType(), ssg.getStart(), ssg.getEnd(), ssg.getStrand(), ssg.getDescription(), t_ssg, id_ssg);
		//
		//					synchronized (orphans) {
		//						orphans.add(sg);
		//					}
		//
		//
		//					//construct a OverlappingGroup and add it to the set	
		//				} else {
		//
		//
		//					OverlappingGroup og = gatherGenesForOverlap(ssg);
		//
		//
		//					synchronized (ovg) {
		//
		//						//check if this OverlappingGroup is not already ready present in the set
		//						boolean toAdd = true;
		//						for(SuperGenomifiedGene g : og.getStartList()){
		//
		//							usedGenes.add(g);
		//
		//							if(inOVG.contains(g)){
		//								toAdd = false;
		//								break;
		//
		//							} 
		//
		//							inOVG.add(g);
		//
		//						}
		//
		//
		//						if(toAdd){
		//							ovg.add(og);
		//						}
		//
		//					}
		//
		//
		//				}
		//
		//
		//			}
		//
		//		}
	}


	/**
	 * Method that checks if a gene is too long 
	 * @param sgg
	 * @return
	 */
	private boolean tooLong(SuperGenomifiedGene sgg){

		return (Math.abs(sgg.getStart()) - Math.abs(sgg.getEnd())) > Parameters.maximumGeneSize
				|| (Math.abs(sgg.getEnd()) - Math.abs(sgg.getStart())) > Parameters.maximumGeneSize;

	}

	/**
	 * Collect all genes that overlap, starting with one gene
	 * @param ssg
	 * @return OverlappingGroup
	 */
	private OverlappingGroup gatherGenesForOverlap(SuperGenomifiedGene ssg) {

		//initialize a group
		OverlappingGroup ovg =  new OverlappingGroup(this.superGenomeMap, this.panG.getSuperG(), Parameters.overlapThreshold, Parameters.distanceThreshold);

		//all genes that will be added to the group
		LinkedList<SuperGenomifiedGene> startList = new LinkedList<SuperGenomifiedGene>();

		//genes that are currently gathered
		HashSet<SuperGenomifiedGene> tmp_set = new HashSet<SuperGenomifiedGene>();
		//genes that have been checked
		HashSet<SuperGenomifiedGene> checked_set = new HashSet<SuperGenomifiedGene>();

		int size = startList.size();

		startList.add(ssg);
		tmp_set.add(ssg);


		for(SuperGenomifiedGene s : overlappingMap.get(ssg)){

			if(tooLong(s)){

				synchronized (bigGenes) {
					bigGenes.add(s);
				}


			} else {
				startList.add(s);
				tmp_set.add(s);
			}
		}

		checked_set.add(ssg);

		//repeat the search until set of genes does not change
		while(size != startList.size()){

			size = startList.size();

			LinkedList<SuperGenomifiedGene> newGenes = new LinkedList<SuperGenomifiedGene>();

			for(SuperGenomifiedGene s : startList){

				if(checked_set.contains(s)){
					continue;
				}

				for(SuperGenomifiedGene s_tmp : overlappingMap.get(s)){

					if(tooLong(s_tmp)){

						synchronized (bigGenes) {
							bigGenes.add(s_tmp);
						}

					} else {

						newGenes.add(s_tmp);
					}
				}

				checked_set.add(s);

			}

			for(SuperGenomifiedGene s_new : newGenes){

				if(tmp_set.contains(s_new)){
					continue;
				} else {

					tmp_set.add(s_new);
					startList.add(s_new);
				}

			}

		}


		for(SuperGenomifiedGene s : startList){

			ovg.addGene(s,s.getGenomeID());

		}

		return ovg;

	}


	/**
	 * parallelization of processing the OverlappingGroups
	 * 
	 * @param ovgs
	 * @throws InterruptedException
	 */
	private void calculateSuperGenes(List<OverlappingGroup> ovgs) throws InterruptedException{

		MyRunnableOverlappingGroup sa = new MyRunnableOverlappingGroup(this.panG.getSuperGenes(), ovgs);

		Thread[] threadPool = new Thread[Math.min(Parameters.threads, ovgs.size())];

		for (int j = 0; j < threadPool.length;j++){

			threadPool[j] = new Thread(sa);

			threadPool[j].start();


		}

		for (int j = 0; j < threadPool.length;j++){


			threadPool[j].join();

		}

		threadPool = null;



	}


	/**
	 * parallelization of overlappingGroup processing step
	 */
	private class MyRunnableOverlappingGroup implements Runnable {

		List<SuperGene> superGenes;
		List<OverlappingGroup> ovg;
		int size;
		HashSet<Integer> outPutSet = new HashSet<Integer>();

		public MyRunnableOverlappingGroup(List<SuperGene> superGenes, List<OverlappingGroup> ovg){

			this.superGenes = superGenes;
			this.ovg = ovg;
			this.size = ovg.size();
		}

		public void run(){

			long time = System.currentTimeMillis();

			if(ovg == null){
				out.println("OVERLAPPING GROUPS NOT CREATED!");
				System.exit(1);
			}

			//			synchronized (ovg) {

			while(ovg.size()>0){

				OverlappingGroup tmp_ovg;
				List<SuperGene> tmp_sg = new LinkedList<SuperGene>();


				synchronized (ovg) {

					if(ovg.size()>0){
						tmp_ovg = ovg.get(0);
						ovg.remove(0);
					} else {
						break;
					}

					long duration = System.currentTimeMillis() - time;

					if ((size - ovg.size()) % (size / 20) < 100 && duration > 0) {
						if (!outPutSet.contains((size - ovg.size())
								/ (size / 20))) {


							out.println(((size - ovg.size())
									/ (size / 20) * 5)
									+ " % of all genes calculated. Used time: "
									+ TimeUnit.MILLISECONDS.toSeconds(duration)
									+ " seconds ("
									+ TimeUnit.MILLISECONDS.toMinutes(duration)
									+ " minutes).");
							outPutSet.add((size - ovg.size()) / (size / 20));
						}
					}


				}

				if(tmp_ovg != null){

					tmp_sg = tmp_ovg.generateOrthologGroups();

				}


				synchronized (superGenes) {

					superGenes.addAll(tmp_sg);

				}
			}
			//			}//
		}
	}






	private void addOrthologsToOutput(SuperGene o) {
		this.updateDescriptions(o);
		//	this.setNewNames(o);
		//		this.addToGeneHeatMap(o);
	}

	/**
	 * Updates the descriptions in c. the algorithm needs a 1 to 1 relationship
	 * between key and value in c.genomeId. If this is a ortholog this is
	 * ensured. TODO At the moment it only can use one preferred genome.
	 * 
	 * @param c
	 */
	private void updateDescriptions(SuperGene o) {

		o.createConsensusDescription(Parameters.preferredGenome, this.panG.getAnnotationMap());
		o.createConsensusName(Parameters.preferredGenome, this.panG.getAnnotationMap());

	}




	/**
	 * Creates an annotationsmap with supergenome coordinates
	 * 
	 * @param update
	 * @param sort
	 * @return
	 * @throws InterruptedException 
	 */
	private Map<String, List<SuperGenomifiedGene>> createSuperAnnotationMap(boolean update, boolean sort) throws InterruptedException {


		int numberOfGenomes = this.panG.getGenomes().size();

		Map<String, List<SuperGenomifiedGene>> res = new HashMap<String, List<SuperGenomifiedGene>>();

		if(!update) {

			MyRunnableSuperAnnotation sa = new MyRunnableSuperAnnotation(res, this.panG);

			Thread[] threadPool = new Thread[Math.min(Parameters.threads, numberOfGenomes)];

			for (int j = 0; j < threadPool.length;j++){

				threadPool[j] = new Thread(sa);

				threadPool[j].start();


			}

			for (int j = 0; j < threadPool.length;j++){


				threadPool[j].join();

			}

			threadPool = null;

			//			for (int h = 1; h <= numberOfGenomes; h++) {
			//				String id = String.valueOf(h);
			//				res.put(id, this.panG.getSuperG().superGenomifyGenesToSuperGenomifiedGenes(id,
			//						this.panG.getAnnotationMap().get(id), false));
			//			}



		} else {

			for (int h = 1; h <= numberOfGenomes; h++) {
				// TODO RNA vs. gene grouping verhinder
				String id = String.valueOf(h);
				List<SuperGenomifiedGene> geneList = new LinkedList<SuperGenomifiedGene>();

				for (Gene g : this.panG.getAnnotationMap().get(id)) {


					SuperGenomifiedGene temp = this.panG.getSuperG().superGenomifyGeneToSuperGenomifiedGene(
							id, g, false);

					if (temp == null) {
						//	out.println("Could not map: " + g.getId());
						continue;
					}


					if(temp.getLength() > Parameters.maximumGeneSize){
						bigGenes.add(temp);
					}



					if (temp != null) {
						if (g.getConsensusDescription() != "") {
							temp.setConsensusDescription(g
									.getConsensusDescription());
						}
						if (g.getConsensusName() != "") {
							temp.setConsensusName(g.getConsensusName());
						}
						geneList.add(temp);
					}
				}
				res.put(id, geneList);
			}


		}

		linkNeighboursGene(res);

		if (sort) {
			for (int h = 1; h < res.size() + 1; h++) {
				if (res.containsKey(String.valueOf(h))) {
					if (!res.get(String.valueOf(h)).isEmpty()) {
						if (res.get(String.valueOf(h)).contains(null)) {
							out.println(h);
						}
						Collections.sort(res.get(String.valueOf(h)));
					}
				}
			}
		}

		out.println("Created the SuperAnnotationMap");
		return res;
	}

	private void linkNeighboursGene(Map<String, List<SuperGenomifiedGene>> annotationMap) {

		for (int h = 1; h <= this.panG.getAnnotationMap().size() ; h++) {

			List<SuperGenomifiedGene> list = annotationMap.get(String.valueOf(h));
			for (int i = 0; i < list.size(); i++) {
				SuperGenomifiedGene current = list.get(i);

				if (current.getGeneStrand() == '+') {
					if (i != list.size() - 1) {
						current.setNextGene(list.get(i + 1));
					}
					if (i != 0) {
						current.setPreviousGene(list.get(i - 1));
					}
				} else {
					if (i != 0) {
						current.setNextGene(list.get(i - 1));
					}
					if (i != list.size() - 1) {
						current.setPreviousGene(list.get(i + 1));
					}
				}
			}
		}

	}


	/**
	 * parallelization of the superannotation step
	 */
	private class MyRunnableSuperAnnotation implements Runnable {

		Map<String, List<SuperGenomifiedGene>> result;
		PanGenome panG;
		int ids;
		int tmp_id = 1;

		public MyRunnableSuperAnnotation(Map<String, List<SuperGenomifiedGene>> res, PanGenome panG){

			this.result = res;
			this.ids = panG.getGenomes().size();
			this.panG = panG;

		}

		public void run(){

			while(tmp_id <= ids){

				String id;
				List<SuperGenomifiedGene> tmp_ssg;
				List<Gene> tmp_genes;


				synchronized (this.panG.getAnnotationMap()) {

					id = String.valueOf(tmp_id);
					tmp_genes = this.panG.getAnnotationMap().get(id);
					tmp_id = tmp_id +1;

				}


				tmp_ssg = this.panG.getSuperG().superGenomifyGenesToSuperGenomifiedGenes(id,tmp_genes, false);

				synchronized (result) {

					result.put(id, tmp_ssg);

				}
			}
		}
	}


	//TODO parallize
	private Map<String, String> createSuperGenomeMap() {

		int numberOfGenomes = this.panG.getGenomes().size();

		Map<String, String> result = new HashMap<String, String>();
		for (int h = 1; h <= numberOfGenomes; h++) {
			String id = String.valueOf(h);
			result.put(id,
					panG.getSuperG().superGenomifyFASTA(id, panG.getGenomes().get(id).getSequence()));
		}

		return result;
	}



	/**
	 * Returns all orthologous groups. If sorted == true the orthologous groups
	 * are sorted based on SuperGenome coordinates
	 */
	private List<SuperGene> getAllOrthologs(boolean sorted) {

		if (sorted) {
			Collections.sort(this.panG.getSuperGenes());
		}
		return this.panG.getSuperGenes();
	}


	/**
	 * parallelization of processing the OverlappingGroups
	 * 
	 * @param ovgs
	 * @throws InterruptedException
	 */
	private void updateAllSuperGenes(LinkedList<SuperGene> sg) throws InterruptedException{

		MyRunnableUpdateSuperGenes sa = new MyRunnableUpdateSuperGenes(sg);

		Thread[] threadPool = new Thread[Math.min(Parameters.threads, sg.size())];

		for (int j = 0; j < threadPool.length;j++){

			threadPool[j] = new Thread(sa);

			threadPool[j].start();


		}

		for (int j = 0; j < threadPool.length;j++){


			threadPool[j].join();

		}

		threadPool = null;



	}

	/**
	 * parallelization of the superannotation step
	 */
	private class MyRunnableUpdateSuperGenes implements Runnable {

		LinkedList<SuperGene> sg;


		public MyRunnableUpdateSuperGenes(LinkedList<SuperGene> sg){

			this.sg = sg;

		}

		public void run(){

			while(sg.size() > 0){

				SuperGene tmp;


				synchronized (sg) {


					if(sg.size() > 0){
						tmp = sg.getFirst();
						sg.removeFirst();
					} else {
						break;
					}

				}

				if(tmp != null){

					tmp.setAttributes();
					updateDescriptions(tmp);

				}

			}

		}
	}

	private class MyRunnableGroupUpdater implements Runnable {


		List<SuperGene> sgs;

		public MyRunnableGroupUpdater(List<SuperGene> sgs){

			this.sgs = new ArrayList<SuperGene>(sgs.size());

			this.sgs.addAll(sgs);

		}

		public void run(){

			while(sgs.size() > 0){

				SuperGene sg;

				synchronized (sgs) {

					if(sgs.size()> 0){

						sg = sgs.get(0);
						sgs.remove(0);
					}else {
						break;
					}

				}

				if(sg != null){
					sg.setAttributes();
					addOrthologsToOutput(sg);
				}
			}

		}
	}


}
