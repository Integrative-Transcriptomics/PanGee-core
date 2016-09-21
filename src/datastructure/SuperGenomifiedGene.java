package datastructure;

import datastructure.Gene;

import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import methods.refinement.BlastHit;
import supergenome.SuperGenome;

public class SuperGenomifiedGene extends Gene{

	/*
	String id;
	String name;
	String panId;
	String blockId;
	int start;
	int end;
	char strand;
	String description;
	String type;
	String source;
	String origin; //which strain
	String idAsParent;
	String note;

	
	String tigr;

	Gene nextGene;
	Gene previousGene;

	*/
	
	


	private HashSet<Integer> positions = new HashSet<Integer>(); // used to calculate the complex overlap (set later)
	private int length = 0; // length of the gene
	private int geneStart; // start in genome coordinates
	private int geneEnd; // end in genome coordinates
	private char geneStrand; // strand in the genome
	SuperGenomifiedGene nextGene; // the next gene downstream
	SuperGenomifiedGene previousGene; // the previous gene upstream

	private HashSet<BlastHit> duplicates;

	
	
	private boolean refined = false;
	
	/**
	 * Constructor without nextGene and previousGene
	 * @param source
	 * @param origin
	 * @param id
	 * @param name
	 * @param type
	 * @param start
	 * @param end
	 * @param strand
	 * @param description
	 * @param geneStart
	 * @param geneEnd
	 * @param geneStrand
	 */
	public SuperGenomifiedGene(String source, String origin, String id, String name,
			String type, int start, int end, char strand, String genomeID,
			String description, int geneStart, int geneEnd, char geneStrand) {
		super(source, origin, id, name, type, start, end, strand, genomeID,description);
		positions = new HashSet<Integer>();
		this.geneStart = geneStart;
		this.geneEnd = geneEnd;
		this.geneStrand = geneStrand;
	}

	/**
	 * Constructor with nextGene and previousGene
	 * @param source
	 * @param origin
	 * @param id
	 * @param name
	 * @param type
	 * @param start
	 * @param end
	 * @param strand
	 * @param description
	 * @param previousGene
	 * @param nextGene
	 * @param geneStart
	 * @param geneEnd
	 * @param geneStrand
	 */
	public SuperGenomifiedGene(String source, String origin, String id, String name,
			String type, int start, int end, char strand,String genomeID,
			String description, Gene previousGene, Gene nextGene,  int geneStart, int geneEnd, char geneStrand ) {
		super(source, origin, id, name, type, start, end, strand, genomeID,description, previousGene, nextGene);
		positions = new HashSet<Integer>();
		this.geneStart = geneStart;
		this.geneEnd = geneEnd;
		this.geneStrand = geneStrand;
	}

	//getter
	public SuperGenomifiedGene getNextGene() {
		return nextGene;
	}
	public void setNextGene(SuperGenomifiedGene nextGene) {
		this.nextGene = nextGene;
	}
	public SuperGenomifiedGene getPreviousGene() {
		return previousGene;
	}
	public void setPreviousGene(SuperGenomifiedGene previousGene) {
		this.previousGene = previousGene;
	}

	public HashSet<Integer> getPositions() {
		return positions;
	}
	
	/**
	 * The SuperGenomifiedGene returns the actual length of the gene. 
	 * Not the distance between start and end in supergenome coordinates
	 */
	public int getLength(){
		if(this.positions == null ){
			
			return Math.abs(this.getGeneStart() - this.getGeneEnd()) +1;
			//return this.length;
		}
		if (this.positions.size() != 0){
			return positions.size();
		}
		return Math.abs(this.getGeneStart() - this.getGeneEnd()) +1;
	}

	/**
	 * Returns the number of overlapping bases.
	 * Checks each position using the LinkedHashSet positions.
	 * @param gene
	 * @return
	 */
	public int getNumOverlappingBases(SuperGenomifiedGene gene)
	{	
		Iterator<Integer> it;
		int overlap =0;
		if(this.positions.size()>gene.getPositions().size()){
			it = gene.getPositions().iterator();
			while(it.hasNext()){
				if(this.positions.contains(it.next())){
					overlap++;
				}
			}
		}else{
			it = this.positions.iterator();
			while(it.hasNext()){
				if(gene.getPositions().contains(it.next())){
					overlap++;
				}
			}
		}

		return overlap;	
	}

	/**
	 * Returns the number of overlapping bases.
	 * @param gene
	 * @return
	 */
	public int getSimpleOverlap(SuperGenomifiedGene gene)
	{
		int[] ov = getOverlapStartEnd(gene);
		if(ov == null) 
			return 0;
		return ov[1]-ov[0]+1;
	}
	public int getGeneStart() {
		return geneStart;
	}
	public int getGeneEnd() {
		return geneEnd;
	}
	public char getGeneStrand() {
		return geneStrand;
	}




	// setter
	public void setGeneStart(int geneStart) {
		this.geneStart = geneStart;
	}
	public void setGeneEnd(int geneEnd) {
		this.geneEnd = geneEnd;
	}
	public void setGeneStrand(char geneStrand) {
		this.geneStrand = geneStrand;
	}
	public void setLength(int length){
		this.length = length;
	}
	public void setPositions(HashSet<Integer> positions) {
		this.positions = positions;
	}
	public void clearPositions(){
		this.positions.clear();
	}

	

	
	public void addPosition(int pos){
		positions.add(pos);
	}

	/**
	 * Creates a set of SuperGenome positions.
	 * Iterates over all genome positions and translate them into the SuperGenome
	 * @param superG
	 * @param genomeId
	 */
	public void createPositions(SuperGenome superG, String genomeId){
		
//		this.positions = new HashSet<Integer>((int)(this.length*1.3));
		this.positions = new HashSet<Integer>();
		for(int i = this.geneStart; i<= this.geneEnd; i++){
			//TODO check if negative position influences the output
//			if(this.geneStrand == '+'){
				this.addPosition(superG.getPosInSuperGenome( genomeId, i));
//			}else{
//				this.addPosition(-superG.getPosInSuperGenome( genomeId, i));
//			}
		}
	}


	public boolean getRefined(){
		
		return this.refined;
		
	}

	
	public void setRefined(boolean i){
		
		this.refined = i;
		
	}

	public void setConsensusDescription(String consensusDescription) {
		// TODO Auto-generated method stub
		
	}

	public String toStringForSnapshot() {

		String s = "";
		
		s += super.toStringForSnapshot();
		
		s += "sggStart:" + geneStart + "|";
		s += "sggEnd:" + geneEnd + "|";
		s += "sggStrand:" + geneStrand;
	
		return s;
		
	}

	public static SuperGenomifiedGene fromSnapshot(String s_g) {
		// TODO Auto-generated method stub
		return null;
	}
	
	public static boolean geneOverlap(SuperGenomifiedGene g1, SuperGenomifiedGene g2){
		
		int start_g1 = g1.getStart();
		int end_g1 = g1.getEnd();
		int start_g2 = g2.getStart();
		int end_g2 = g2.getEnd();
		
		int min_pos_g1 = Math.min(start_g1, end_g1);
		int max_pos_g1 = Math.max(start_g1, end_g1);
		
		int min_pos_g2 = Math.min(start_g2, end_g2);
		int max_pos_g2 = Math.max(start_g2, end_g2);
		
		
		return !(max_pos_g1 < min_pos_g2 || max_pos_g2 < min_pos_g1);
		
	}

	public HashSet<BlastHit> getDuplicates(){
		return this.duplicates;
	}
	
	public void addDuplicate(BlastHit hit){
		
		if(this.duplicates == null){
			
			this.duplicates = new HashSet<BlastHit>();
			this.duplicates.add(hit);
			
//			BlastHit reverse = new BlastHit(this, hit);
//			addDuplicate(reverse);
			
		} else if (!this.duplicates.contains(hit)){
			
			this.duplicates.add(hit);
//			BlastHit reverse = new BlastHit(this, hit);
//			addDuplicate(reverse);
		}
		
		
		
	}
	
}
