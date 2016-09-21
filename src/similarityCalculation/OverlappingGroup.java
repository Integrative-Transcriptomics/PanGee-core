package similarityCalculation;

import datastructure.Gene;
import datastructure.SuperGene;
import datastructure.SuperGenomifiedGene;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import main.Config;
import supergenome.SuperGenome;

/**
 * The overlapping group contains the overlapping genes and allows to calculate
 * the orthologous genes
 * 
 * @author Linus Backert, André Hennig
 * 
 */
public class OverlappingGroup {
	List<SuperGenomifiedGene> startList; // contains all overlapping genes
	private List<OrthologyGroup> guideTree; // main structure to create the
	// orthologous groups
	//private Map<String, String> genomeMap;
	private Map<String, String> superGenomeMap;
	private SuperGenome superG;
	Map<Gene, String> genomeIds;
	private double overlapThreshold;
	private double distanceThreshold;
	double[][] distanceMatrix;
	private int minPos = 0;
	private int maxPos = 0;
	private HashSet<Integer> usedDistances; // contains already considered
	// distances
	private String type;

	private boolean statistic = false;
	private String statisticFilePath;
	/**
	 * Constructor
	 * 
	 * @param genomeMap
	 * @param superGenomeMap
	 * @param superG
	 * @param overlapTreshold
	 * @param distanceTreshold
	 */
	public OverlappingGroup(//Map<String, String> genomeMap,
			Map<String, String> superGenomeMap, SuperGenome superG,
			double overlapTreshold, double distanceTreshold) {
		this.startList = new LinkedList<SuperGenomifiedGene>();
		this.guideTree = new LinkedList<OrthologyGroup>();
//		this.genomeMap = genomeMap;
		this.superGenomeMap = superGenomeMap;
		this.superG = superG;
		this.genomeIds = new HashMap<Gene, String>();
		this.overlapThreshold = overlapTreshold;
		this.distanceThreshold = distanceTreshold;
		this.usedDistances = new HashSet<Integer>();
	}

	
	/**
	 * Add a gene to the startlist
	 * 
	 * @param g
	 * @param genomeId
	 */
	public void addGene(SuperGenomifiedGene g, String genomeId) {
		if (this.minPos == 0) {
			this.minPos = Math.abs(g.getStart());
			this.maxPos = Math.abs(g.getEnd());
		} else {
			this.minPos = Math.min(this.minPos, g.getStart());
			this.maxPos = Math.max(this.maxPos, g.getEnd());
		}

		this.startList.add(g);
		this.genomeIds.put(g, genomeId);
	}

	// getter
	public int getMinPos() {
		return this.minPos;
	}

	public int getMaxPos() {
		return this.maxPos;
	}

	public List<SuperGenomifiedGene> getStartList() {
		return startList;
	}

	public void setType(String type) {
		this.type = type;
	}

	public String getType() {
		return this.type;
	}

	public void setDistanceMatrix(double[][] distanceMatrix){

		if(this.startList.isEmpty()){
			System.err.println("Setting the distance matrix of an overlapping group should only be done when the genes are already set!");
			System.exit(1);
		}


		this.distanceMatrix = distanceMatrix;

	}

	public void setStatisticFileLocation(String file){
		
		this.statistic = true;
		this.statisticFilePath = file;
		
	}
	
	/**
	* Calculate the the orthologous group based on a distance matrix
	* 
	* @return
	* @throws Exception
	*/
	public List<SuperGene> generateOrthologGroups(){

		//System.out.println(this.startList.size());
		Collections.sort(this.startList);
		
		
		// Create for all genes their SuperGenome positions (essential for the
		// complex overlap), only needed when the matrix is not set
		if(this.distanceMatrix == null){
			for (SuperGenomifiedGene sg : this.startList) {
				sg.createPositions(this.superG, this.genomeIds.get(sg));
			}


			this.createDistanceMatrix();


			// remove for all genes their positions (Free memory!)
			for (SuperGenomifiedGene sg : this.startList) {
				sg.clearPositions();
				sg.setPositions(null);
			}
		}
		this.createGuideTree();
		int a = 0;

//		double[][] startDistanceMatrix = new double[1][1];
		
//		if(true){
//			
//		//	startDistanceMatrix = this.distanceMatrix.clone();
//			writeOverlappingGroupStatistic(this.distanceMatrix);
//				
//
//		}
		
		// as long as either nothing can be merged or the tree is only one node
		// left
		double smallestDistance = 0;
		while (smallestDistance != Double.MAX_VALUE
				&& this.usedDistances.size() != this.guideTree.size() - 1) {
			a = -1;
			int b = -1;
			smallestDistance = Double.MAX_VALUE;
			// find the smallestDistance in the matrix
			outer: for (int i = 0; i < this.distanceMatrix.length; i++) {

				for (int j = i; j < this.distanceMatrix.length; j++) {
					if (this.usedDistances.contains(i)) {
						break;
					}
					if (this.usedDistances.contains(j)) {
						continue;
					}
					if (this.distanceMatrix[i][j] < this.distanceThreshold
							&& this.distanceMatrix[i][j] < smallestDistance) {
						smallestDistance = this.distanceMatrix[i][j];
						a = i;
						b = j;
						if (smallestDistance == 0.0) {
							break outer;
						}
					}
				}
			}
			// should never happen
			if (a > b) {
				System.out.println(" a groesser b!!!");
			}
			// merge two nodes to one
			if (a != -1 && b > 0) {
				// sets a new node at the position of a
				this.guideTree.set(a, new OrthologyNode(this.guideTree.get(a),
						this.guideTree.get(b)));

				if(this.genomeIds.get(this.startList.get(a)).equalsIgnoreCase(this.genomeIds.get(this.startList.get(b)))){
					System.out.println("a " + a + "  " + this.startList.get(a).getId() + " b " + b + "  "+ this.startList.get(b).getId() + " distance: " + this.distanceMatrix[a][b]);
					System.out.println(this.genomeIds.get(this.startList.get(a)).equalsIgnoreCase(this.genomeIds.get(this.startList.get(b))));
				}
				this.updateDistanceMatrix(a, b);
				this.usedDistances.add(b);
			}

		}

		List<SuperGene> result = this.convertGuideTreeToOrthologs();



		
		return result;
	}

	/**
	 * Returns true if one of the genes in the startList overlaps at least the
	 * "overlapTreshold"* the smaller Gene. Overlap computing based on simple
	 * overlap
	 * 
	 * @param g
	 * @return
	 */
	public boolean enoughOverlapGenes(SuperGenomifiedGene g, double simpleOverlapThreshold) {
		// Check for each gene in the startList
		for (SuperGenomifiedGene gene : startList) {
			int temp = gene.getSimpleOverlap(g);
			// if the simple overlap threshold is set to 0 only one base has to
			// overlap
			if (simpleOverlapThreshold == 0.0) {
				if (temp > 0) {
					return true;
				}
			} else {
				// check if the simple overlap is enough
				if (g.getLength() * simpleOverlapThreshold < temp
						|| gene.getLength() * simpleOverlapThreshold < temp) {
					return true;
				}
			}
		}
		return false;
	}

	/**
	 * Computes the distance between two SuperGenomifiedGenes. Distance = mismatches /
	 * complex overlap
	 * 
	 * @param g1
	 * @param g2
	 * @return
	 */
	public double computedPairwiseDistance(SuperGenomifiedGene g1, SuperGenomifiedGene g2) {
		String g1Id = this.genomeIds.get(g1);
		String g2Id = this.genomeIds.get(g2);
		// if they are on the same genome, they can not be orthologous
		if (g1Id.equals(g2Id)) {
			return Double.MAX_VALUE;
		}
		int mismatches = 0;
		// calculate the complex overlap
		int overlap = g1.getNumOverlappingBases(g2);
		// The complex overlap must be enough for both genes
		if ((overlap >= g1.getLength() * this.overlapThreshold)
				&& (overlap >= g2.getLength() * this.overlapThreshold)) {

			Iterator<Integer> it1 = g1.getPositions().iterator();
			
			//supergenomified sequences of the genomes
//			String genome1 = this.superGenomeMap.get(g1Id);
//			String genome2 = this.superGenomeMap.get(g2Id);


			while (it1.hasNext()) {
				int pos = it1.next();
				if (g2.getPositions().contains(pos)) {
					// compare the bases
					

					
//					char cg1 = genome1.charAt(Math.abs(pos) - 1);
//					char cg2 = genome2.charAt(Math.abs(pos) - 1);
					
					
					char cg1 = this.superGenomeMap.get(g1Id).charAt(Math.abs(pos) - 1);
					char cg2 = this.superGenomeMap.get(g2Id).charAt(Math.abs(pos) - 1);
					
					if(cg1 != cg2){
						mismatches++;
					}

				}
			}

		} else {
			return Double.MAX_VALUE;
		}
		// Calculating distance
		return (double) mismatches / (double) overlap;
	}

	/**
	 * Updates the distance matrix. if a and b are merged the new distance to c
	 * is max(d(a,c),d(b,c))
	 * 
	 * @param a
	 * @param b
	 */
	private void updateDistanceMatrix(int a, int b) {
		// should never happen
		if (a == b) {
			System.out.println("update a == b");
		}

		// update all positions in the matrix
		for (int i = 0; i < this.distanceMatrix.length; i++) {
			for (int j = 0; j < this.distanceMatrix.length; j++) {
				// if i is already used it will not considered anymore therefore
				// no update is needed
				if (this.usedDistances.contains(i)) {
					break;
				}
				// if j is already used it will not considered anymore therefore
				// no update is needed
				if (this.usedDistances.contains(j)) {
					continue;
				}
				if (i == a) {
					this.distanceMatrix[i][j] = Math.max(
							this.distanceMatrix[a][j],
							this.distanceMatrix[b][j]);
					this.distanceMatrix[j][i] = this.distanceMatrix[i][j];
				}
				if (j == a) {
					this.distanceMatrix[i][j] = Math.max(
							this.distanceMatrix[i][a],
							this.distanceMatrix[i][b]);
					this.distanceMatrix[j][i] = this.distanceMatrix[i][j];
				}
			}
		}
	}

	/**
	 * Creates the distance matrix by computing all pairwise distances
	 */
	private void createDistanceMatrix() {
		double[][] result = new double[this.startList.size()][this.startList
		                                                      .size()];

		// iterate over all gene pairs
		for (int i = 0; i < result.length; i++) {
			for (int j = i; j < result.length; j++) {
				
				result[i][j] = this.computedPairwiseDistance(
						this.startList.get(i), this.startList.get(j));
				result[j][i] = result[i][j];
			}
		}
		this.distanceMatrix = result;
	}

	/**
	 * Create a guidtree, which contains for each SuperGenomifiedGene in der startlist a
	 * OrthologyLeaf
	 */
	private void createGuideTree() {
		for (SuperGenomifiedGene sp : this.startList) {
			this.guideTree.add(new OrthologyLeaf(sp));
		}
	}

	/**
	 * Extract all orthologous groups out of the guidetree
	 * 
	 * @return
	 */
	private List<SuperGene> convertGuideTreeToOrthologs() {
		List<SuperGene> result = new LinkedList<SuperGene>();

		// iterate over the guide tree
		for (int i = 0; i < this.guideTree.size(); i++) {
			// check only the merged groups
			if (!this.usedDistances.contains(i) || this.startList.size() == 1) {
				List<SuperGenomifiedGene> temp = this
						.getGenesFromOrthologyGroup(this.guideTree.get(i));
				//Map<SuperGenomifiedGene, String> tempGenomeIds = new HashMap<SuperGenomifiedGene, String>();
				List<String> tempGenomeIds = new LinkedList<String>();
				for (SuperGenomifiedGene sg : temp) {
					tempGenomeIds.add(sg.getGenomeID());
				}


				
				result.add(new SuperGene(temp.get(0).getSource(), temp.get(0)
						.getOrigin(), temp.get(0).getId(), temp.get(0)
						.getName(), temp.get(0).getType(), temp.get(0)
						.getStart(), temp.get(0).getEnd(), temp.get(0)
						.getStrand(), temp.get(0).getDescription(), temp, tempGenomeIds));

			}
		}

		return result;
	}

	/**
	 * Returns the genes in the ortholgygroup by recursively iterating over it
	 * 
	 * @param og
	 * @return
	 */
	private List<SuperGenomifiedGene> getGenesFromOrthologyGroup(OrthologyGroup og) {
		List<SuperGenomifiedGene> result = new LinkedList<SuperGenomifiedGene>();
		if (og instanceof OrthologyLeaf) {
			result.add(((OrthologyLeaf) og).getGene());
		} else if (og instanceof OrthologyNode) {
			result.addAll(getGenesFromOrthologyGroup(((OrthologyNode) og)
					.getO1()));
			result.addAll(getGenesFromOrthologyGroup(((OrthologyNode) og)
					.getO2()));
		}
		return result;
	}
	
	private void writeOverlappingGroupStatistic(double[][] distMat, List<SuperGene> orthos){
		
		try {
			
			String curr_dir = Config.getOutputDirectory();
			BufferedWriter bw = new BufferedWriter(new FileWriter(curr_dir + "Overlapping_groups.txt", true));
			
			
			bw.write(">OverlappingGroup: \t");
			
			for(SuperGenomifiedGene sg : this.startList){
				
				bw.write(sg.getId() + "\t");
				
			}
			
			bw.write("\n\n");
			
			for (int i = 0; i < distMat.length; i++) {
				for (int j = 0; j < distMat.length; j++) {
					
					if(j == 0){
						
						bw.write(this.startList.get(i).getId() + "\t");
						
					} 
					
					
					if(j == distMat[i].length-1){
						bw.write(distMat[i][j] + "\n");
					} else {
						bw.write(distMat[i][j] + "\t");
					}
					
				}
			}
			
			bw.write("\nResulting Orthologs:\n");
			
			for(SuperGene o : orthos){
				
				for(SuperGenomifiedGene sg : o.getGenes()){
					
					bw.write(sg.getId() + "\t");
					
				}
				bw.write("\n");
			}
			
			bw.write("\n");
			
			bw.flush();
			bw.close();
			
		} catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		
	}
	
	private void writeOverlappingGroupStatistic(double[][] distMat){
		
		try {
			
			String curr_dir = Config.getOutputDirectory();
			BufferedWriter bw = new BufferedWriter(new FileWriter(curr_dir + "Overlapping_groups.txt", true));
			
			
			bw.write(">OverlappingGroup: \t");
			
			for(SuperGenomifiedGene sg : this.startList){
				
				bw.write(sg.getId() + "\t");
				
			}
			
			bw.write("\n\n");
			
			for (int i = 0; i < distMat.length; i++) {
				for (int j = 0; j < distMat.length; j++) {
					
					if(j == 0){
						
						bw.write(this.startList.get(i).getId() + "\t");
						
					} 
					
					
					if(j == distMat[i].length-1){
						bw.write(distMat[i][j] + "\n");
					} else {
						bw.write(distMat[i][j] + "\t");
					}
					
				}
			}
			
			
			bw.write("\n");
			
			bw.flush();
			bw.close();
			
		} catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		
	}
	
	
	interface OrthologyGroup {
	}

	class OrthologyNode implements OrthologyGroup{
		
		private OrthologyGroup o1;
		private OrthologyGroup o2;
		
		OrthologyNode(OrthologyGroup o1, OrthologyGroup o2){
			this.o1 = o1;
			this.o2 = o2;
		}

		
		public OrthologyGroup getO1() {
			return o1;
		}


		public void setO1(OrthologyGroup o1) {
			this.o1 = o1;
		}


		public OrthologyGroup getO2() {
			return o2;
		}


		public void setO2(OrthologyGroup o2) {
			this.o2 = o2;
		}
		
		
		
		
	}

	class OrthologyLeaf implements OrthologyGroup{
		private SuperGenomifiedGene gene;
		
		OrthologyLeaf(SuperGenomifiedGene gene){
			this.setGene(gene);
		}

		public SuperGenomifiedGene getGene() {
			return gene;
		}

		public void setGene(SuperGenomifiedGene gene) {
			this.gene = gene;
		}
		

	}

}
