package methods;

import datastructure.PanGenome;
import datastructure.Gene;
import datastructure.SuperGene;
import datastructure.SuperGenomifiedGene;

import java.io.PrintStream;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import similarityCalculation.OverlappingGroup;
import supergenome.SuperGenome;
import supergenome.SuperIdDistributor;
import main.Initializer;
import main.Parameters;



public class FindOverlappingOrthologs {
	
	public static PrintStream out;
	
	
	private PanGenome panG;
	private List<SuperGene> found_orthosGenes = new LinkedList<SuperGene>();
	
	private Map<String, List<SuperGenomifiedGene>> superAnnotationMap;
//	private List<String[]> geneHeatMap = new LinkedList<String[]>();
//	private Map<List<Integer>, Integer> patternHeatMap = new HashMap<List<Integer>, Integer>();
	
	
	public FindOverlappingOrthologs(PanGenome panG){
		out = Initializer.out;
		this.panG = panG;
		this.superAnnotationMap = createSuperAnnotationMap(true, true); 
	
	}
	

	public void predictOverlappingOrthologies() throws Exception {


		
		out.println("Start calculation overlapping orthologs");
		HashSet<Gene> usedGenes = new HashSet<Gene>(); 
		List<SuperGene> nonOrphans = new LinkedList<SuperGene>();
		List<SuperGene> orphans= new LinkedList<SuperGene>();
		List<SuperGene> coreGenes= new LinkedList<SuperGene>();
		

		
		int numberOfGenomes = this.panG.getGenomes().size();
		           		
		SuperGenome superG = this.panG.getSuperG();
		Map<String, String> superGenomeMap = createSuperGenomeMap();
		
		OverlappingGroup tooBigGenes = new OverlappingGroup(superGenomeMap, superG, Parameters.overlapThreshold,
				Parameters.distanceThreshold);
		

		
		
		out.flush();

		long time = System.currentTimeMillis();
		// no other use than for output
		HashSet<Integer> outPutSet = new HashSet<Integer>();
		int totalGenes = 0;
		for (List<SuperGenomifiedGene> l : this.superAnnotationMap.values()) {
			totalGenes += l.size();
		}


		
		// Consider each pair of genes
		for (int i = 1; i <= numberOfGenomes; i++) { // for all genomes
			out.println("Calculating genome: " + i);

		//	System.out.println(this.superAnnotationMap.get(String.valueOf(i)).size());

			
			for (SuperGenomifiedGene gene : this.superAnnotationMap
					.get(String.valueOf(i))) { // for all genes in the genome

			//	System.out.println(nonOrphans.size() + orphans.size() + coreGenes.size());
				
				// Start output
				if (usedGenes.size() % (totalGenes / 20) < 100) {
					if (!outPutSet.contains(usedGenes.size()
							/ (totalGenes / 20))) {
						long duration = System.currentTimeMillis() - time;
						out.println((usedGenes.size()
								/ (totalGenes / 20) * 5)
								+ " % of all genes calculated. Used time: "
								+ TimeUnit.MILLISECONDS.toSeconds(duration)
								+ " seconds ("
								+ TimeUnit.MILLISECONDS.toMinutes(duration)
								+ " minutes).");
						outPutSet.add(usedGenes.size() / (totalGenes / 20));
					}
				}
				// End output

				// check if the gene is already checked
				if (usedGenes.contains(gene)) {

					continue;
				}

				// Overlapping genes
				OverlappingGroup overlappingGroup = new OverlappingGroup(
						superGenomeMap, superG,
						Parameters.overlapThreshold, Parameters.distanceThreshold);

				// if the length of the gene is too long remove it to avoid
				// computationproblems
				if ((Math.abs(gene.getStart()) - Math.abs(gene.getEnd())) > Parameters.maximumGeneSize
						|| (Math.abs(gene.getEnd()) - Math.abs(gene.getStart())) > Parameters.maximumGeneSize) {
					if (!tooBigGenes.getStartList().contains(gene)) {
						tooBigGenes.addGene(gene, String.valueOf(i));
						usedGenes.add(gene);
					}

				} else {
					// Add gene to the considered genes
					usedGenes.add(gene);
					String type = gene.getType();
					// Add gene to the overlapping group
					overlappingGroup.addGene(gene, String.valueOf(i));
					//overlappingGroup.setType(type);
					// Find all genes in the other genomes which overlap with
					// gene
					for (int j = i + 1; j <= numberOfGenomes; j++) { // for
						// all
						// other
						// genomes
						for (SuperGenomifiedGene compare : this.superAnnotationMap
								.get(String.valueOf(j))) { // for all genes in
							// this genomeMessageFrameBase settingInfo = new MessageFrameBase("Settings");
							// if the gene has been already considered skip it
							if (usedGenes.contains(compare)){
									//|| !compare.getType()
									//.equalsIgnoreCase(type)) {
										continue;
							}
							// stop comparing this genome
							// if this gene is already further downstream in the
							// SuperGenome than 'gene
							// (the superAnnotationMap is sorted using
							// SuperGenome coordinates)
							if (gene.getEnd() < compare.getStart()) {
								break;
							} else {
								// if the both genes are overlapping enough the
								// gene "compare" is a added to the the
								// overlapping group
								if (overlappingGroup.enoughOverlapGenes(
										compare, Parameters.simpleOverlapThreshold)) {
									// if the length of the gene is long remove
									// it to avoid computationproblems
									if ((Math.abs(compare.getStart()) - Math
											.abs(compare.getEnd())) > Parameters.maximumGeneSize
											|| (Math.abs(compare.getEnd()) - Math
													.abs(compare.getStart())) > Parameters.maximumGeneSize) {
										if (!tooBigGenes.getStartList()
												.contains(compare)) {
											tooBigGenes.addGene(compare,
													String.valueOf(j));
											usedGenes.add(compare);
										}
									} else {
										// add the genes, since all conditions
										// are fulfilled
										overlappingGroup.addGene(compare,
												String.valueOf(j));
										usedGenes.add(compare);
									}
								}
							}
						}
					}
				}

				// Check if genes which are in the overlapping group have
				// further overlapping genes
				int minTemp = overlappingGroup.getMinPos(); // used as stop
				// condition
				int maxTemp = overlappingGroup.getMaxPos(); // used as stop
				// condition
				List<SuperGenomifiedGene> newAdded = new LinkedList<SuperGenomifiedGene>(); // contains
				// all
				// new
				// found
				// genes
				newAdded.addAll(overlappingGroup.getStartList()); // first run
				// all genes
				// are 'new
				// added'
				// Try to find new genes as long:
				// - a gene has been added
				// - the space covered by the genes has not been extended (no
				// new genes can be found)
				while (!newAdded.isEmpty()
						|| (minTemp != overlappingGroup.getMinPos() || maxTemp != overlappingGroup
						.getMaxPos())) {

					// update the covered space
					minTemp = overlappingGroup.getMinPos();
					maxTemp = overlappingGroup.getMaxPos();
					// save the genes which have to be added to the overlapping
					// group
					List<SuperGenomifiedGene> toAdd = new LinkedList<SuperGenomifiedGene>();

					String type = overlappingGroup.getType();

					// iterate over all genomes and there genes
					for (int j = 1; j <= numberOfGenomes; j++) { // for
						// all
						// genomes
						for (SuperGenomifiedGene compare : this.superAnnotationMap
								.get(String.valueOf(j))) { // for all genes in
							// this genome
							// skip if gene has already been considered
							if (usedGenes.contains(compare)){
//									|| !compare.getType()
//									.equalsIgnoreCase(type)) {
								continue;
							}
							// stop comparing this genome
							// if this gene is already further downstream in the
							// SuperGenome than 'gene
							// (the superAnnotationMap is sorted using
							// SuperGenome coordinates)
							if (maxTemp < compare.getStart()) {
								break;
							} else {
								// if the both genes are overlapping enough the
								// gene "compare" is a possible candidate
								if (overlappingGroup.enoughOverlapGenes(
										compare, Parameters.simpleOverlapThreshold)) {
									// if the length of the gene is too long
									// remove it to avoid runtime problems
									if ((Math.abs(compare.getStart()) - Math
											.abs(compare.getEnd())) > Parameters.maximumGeneSize
											|| (Math.abs(compare.getEnd()) - Math
													.abs(compare.getStart())) > Parameters.maximumGeneSize) {
										if (!tooBigGenes.getStartList()
												.contains(compare)) {
											tooBigGenes.addGene(compare,
													String.valueOf(j));
											usedGenes.add(compare);
										}
									} else {
										// add the gene, since all conditions
										// are fulfilled
										overlappingGroup.addGene(compare,
												String.valueOf(j));
										toAdd.add(compare);
										usedGenes.add(compare);
									}
								}
							}
						}
					}
					// add all new found genes to new added
					newAdded.clear();
					newAdded.addAll(toAdd);
				}

				// if(!overlappingGroup.getStartList().isEmpty()){
				// evaluate the overlapping group
		//TODO		overlappingGroup.setStatisticFileLocation(candidatesStatisticPath);
				List<SuperGene> results = overlappingGroup
						.generateOrthologGroups();
				// for all orthologs
				for (SuperGene o : results) {
					// set/update the attributes
					o.setAttributes();
					// add the orthologs to objects for the output
//					if(!(Parameters.clustal_refinement || Parameters.ortholog_validation)){
//						this.addOrthologsToOutput(o);
//					}
					// if the there is more than one gene in the orthologous
					// group
					if (o.getGenes().size() > 1) {
						nonOrphans.add(o);

						if(o.getGenes().size() == numberOfGenomes){

							coreGenes.add(o);

						}
						// otherwise it is orphan
					} else {
						orphans.add(o);
					}
				}

				// }

			}
		}
		// evaluate too big genes
//TODO		tooBigGenes.setStatisticFileLocation(candidatesStatisticPath);
		List<SuperGene> results = tooBigGenes.generateOrthologGroups();
		// see above
		for (SuperGene o : results) {
			o.setAttributes();


//			if(!(Parameters.clustal_refinement || Parameters.ortholog_validation)){
//				this.addOrthologsToOutput(o);
//			}


			if (o.getGenes().size() > 1) {


				if(o.getGenes().size() == numberOfGenomes){

					coreGenes.add(o);

				}

				nonOrphans.add(o);
			} else {
				orphans.add(o);
			}
		}

//TODO		List<SuperGene> result = this.getAllOrthologs(true);

//		if(Parameters.ortholog_validation){
//
//		//TODO	result = this.validateOrthologs(result);
//
//
//		}
//
//		if(Parameters.clustal_refinement){
//
//
//
//
//			out.println("Starting refinement...");
//
//		//TODO	result = this.refinementBetweenCoregenes(result);
//
//			out.println("Refinement done!");
//
//		}

		//TODO 
		/*
		if((Parameters.clustal_refinement || Parameters.ortholog_validation)){

			nonOrphans.clear();
			orphans.clear();
			coreGenes.clear();

			for (SuperGene o : result) {
				o.setAttributes();
				this.addOrthologsToOutput(o);

				if (o.getGenes().size() > 1) {

					if(o.getGenes().size() == numberOfGenomes){

						coreGenes.add(o);

					}

					nonOrphans.add(o);

				} else {
					orphans.add(o);
				}
			}
		}
		*/





		// Generate the block ids
	//	this.generateBlockIds(distributor.getPanIdMap());


//		List<String> strains = new LinkedList<>();


		//for(String s : genomeMap.keySet()){

			//strains.add(s);

		//}



//		List<List<String>> synt = getSyntenyBlocks(strains , this.getAllOrthologs(true));
//
//		out.println("Number of Synteny Blocks: " + synt.size());
//
//
//		for(List<String> l : synt){
//
//			if(l.size() > 20){
//				out.println(l.size() + "\t" + l.get(0));
//			}
//		}

		this.found_orthosGenes.addAll(orphans);
		this.found_orthosGenes.addAll(nonOrphans);
		
//		this.createPatternHeatMap();
		// distribute the PAN Ids
		SuperIdDistributor distributor = new SuperIdDistributor(this.getAllOrthologs(true),
				panG.getGenomeMap(), panG.getAnnotationMap(), superG, Parameters.prefix);
		
		distributor.setSuperGenes(this.getAllOrthologs(true));
		distributor.distributeIds();
		
		this.panG.setSuperGenes(this.getAllOrthologs(true));

//		out.println("------------ CORE GENES ---------------");
//		out.println("------------ "+ coreGenes.size() + " ---------------");
//		out.println("---------------------------------------");


//TODO
		/*
		for(SuperGene o : this.getAllOrthologs(true)){

			for(SuperGenomifiedGene sg : o.getGenes()){

				if(this.clusterList != null && this.clusterList.containsKey(sg.getId())){

					sg.setTigr(this.clusterList.get(sg.getId()).get(0));
					//System.out.println(sg.getTigr());
				}

			}

		}

	*/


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
	
	/*
	 * Updates the names based on the genelist
	 * 
	 * @param o
	 *
	private void setNewNames(SuperGene o) {
		for (SuperGenomifiedGene sg : o.getGenes()) {
			if (locus2panName.containsKey(sg.getId())) {
				o.setName(locus2panName.get(sg.getId()));
				o.setConsensusName(locus2panName.get(sg.getId()));
				return;
			}
		}
	}
	*/
	
//	private void addToGeneHeatMap(SuperGene o) {
//		String[] temp = new String[panG.getGenomeMap().size() + 1];
//		for (int i = 0; i < temp.length; i++) {
//			if (i == 0) {
//				temp[i] = o.getId();
//			} else {
//				if (o.getGenomeIDs().contains(String.valueOf(i))) {
//					temp[i] = "1";
//				} else {
//					temp[i] = "0";
//				}
//			}
//		}
//		this.geneHeatMap.add(temp);
//	}
	
	/**
	 * Creates an annotationsmap with supergenome coordinates
	 * 
	 * @param update
	 * @param sort
	 * @return
	 */
	private Map<String, List<SuperGenomifiedGene>> createSuperAnnotationMap(boolean update, boolean sort) {
		
		
		int numberOfGenomes = this.panG.getGenomes().size();
		
		Map<String, List<SuperGenomifiedGene>> res = new HashMap<String, List<SuperGenomifiedGene>>();
		if (!update) {
			for (int h = 1; h <= numberOfGenomes; h++) {
				String id = String.valueOf(h);
				res.put(id, this.panG.getSuperG().superGenomifyGenesToSuperGenomifiedGenes(id,
						this.panG.getAnnotationMap().get(id), false));
			}
		} else {
			for (int h = 1; h <= numberOfGenomes; h++) {
				// TODO RNA vs. gene grouping verhinder
				String id = String.valueOf(h);
				List<SuperGenomifiedGene> geneList = new LinkedList<SuperGenomifiedGene>();
								
				for (Gene g : this.panG.getAnnotationMap().get(id)) {
					
					SuperGenomifiedGene temp = this.panG.getSuperG().superGenomifyGeneToSuperGenomifiedGene(
							id, g, false);
					if (temp == null) {
								//		out.println("Could not map: " + g.getId());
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
	 * Creates for each genome id the sequence with SuperGenome coordinates
	 */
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
	
//	private void createPatternHeatMap() {
//		for (String[] s : this.geneHeatMap) {
//			if (!s.equals(this.geneHeatMap.get(0))) {
//				List<Integer> temp = new LinkedList<Integer>();
//				int sum = 0;
//				for (int i = 1; i < s.length; i++) {
//					temp.add(Integer.valueOf(s[i]));
//					sum += Integer.valueOf(s[i]);
//				}
//				temp.add(0, sum);
//				if (this.patternHeatMap.containsKey(temp)) {
//					this.patternHeatMap.put(temp,
//							this.patternHeatMap.get(temp) + 1);
//				} else {
//					this.patternHeatMap.put(temp, 1);
//				}
//			}
//		}
//	}
	
	
	/**
	 * Returns all orthologous groups. If sorted == true the orthologous groups
	 * are sorted based on SuperGenome coordinates
	 */
	private List<SuperGene> getAllOrthologs(boolean sorted) {

		if (sorted) {
			Collections.sort(this.found_orthosGenes);
		}
		return this.found_orthosGenes;
	}
	
	
}
