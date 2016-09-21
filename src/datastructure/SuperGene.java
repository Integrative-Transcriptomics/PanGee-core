package datastructure;


import datastructure.Gene;
import datastructure.SuperGene;

import java.util.Collections;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

import main.Parameters;
import supergenome.SuperGenome;


public class SuperGene extends Gene{

	private List<SuperGenomifiedGene> genes;
	private List<String> genomeIds;
	
	private String representativeProteinSeq = "";
	private String representativeDNASeq = "";
	
//	private List<SuperGenomifiedGene> refined_genes;
//	private List<String> refined_genomeIds;
	
	public SuperGene(String source, String origin, String id, String name, String type, int start, int end, char strand, String description, List<SuperGenomifiedGene> genes) {
		super(source, origin, id, name, type, start, end, strand, "super", description);
		this.genes =genes;
	}

	public SuperGene(String source, String origin, String id, String name, String type, int start, int end, char strand, String description, List<SuperGenomifiedGene> genes, List<String> genomeIds) {
		super(source, origin, id, name, type, start, end, strand, "super", description);
		this.genes =genes;
		this.genomeIds = genomeIds;
	}


	public SuperGene(String source, String origin, String id, String name, String superId, String type, int start, int end, char strand, String description, List<SuperGenomifiedGene> genes) {
		super(source, origin, id, name, superId, type, start, end, strand,"super", description);
		this.genes = genes;
		//		for(Gene g : genes){
		//
		//			genomeIds.add(g.genomeID);
		//
		//		}
	}

	public List<SuperGenomifiedGene> getGenes(){
		return this.genes;
	}
	//	public SuperGene(String source, String origin, String id, String name, String type, int start, int end, char strand, String description, String consensusDescription, String note, List<Gene> genes) {
	//		super(source, origin, id, name, type, start, end, strand, description, consensusDescription, note);
	//		this.genes = genes;
	//
	//	}

	public void setSuperIdtoGenes(String superId){
		for(Gene g: genes){
			g.setPanId(superId);
		}
	}

	public List<String> getGenomeIDs(){

		return this.genomeIds;

	}

	


//	public void addRefinedGene(SuperGenomifiedGene sg){
//		
//		if(this.refined_genes == null){
//			
//			this.refined_genes = new LinkedList<SuperGenomifiedGene>();
//			this.refined_genomeIds = new LinkedList<String>();
//		}
//
//		this.refined_genes.add(sg);
//		this.refined_genomeIds.add(sg.getGenomeID());
//	}
	
	public String getRepresentativeProteinSeq() {
		return representativeProteinSeq;
	}

	public void setRepresentativeProteinSeq(String representativeProteinSeq) {
		this.representativeProteinSeq = representativeProteinSeq;
	}

	public String getRepresentativeDNASeq() {
		return representativeDNASeq;
	}

	public void setRepresentativeDNASeq(String representativeDNASeq) {
		this.representativeDNASeq = representativeDNASeq;
	}

	public void setAttributes(){
		boolean first= true;
		for(SuperGenomifiedGene gene: genes){
			if(first){
				this.setStart(gene.getStart());
				this.setEnd(gene.getEnd());
				this.setID(gene.getId());
				this.setStrand(gene.getStrand());
				this.setDescription(" ");
				this.setType(gene.getType());
				this.setSource(gene.getSource());
				this.setOrigin(gene.getOrigin());
				first =false;
			}else{
				if(this.getStart()> gene.getStart()){
					this.setStart(gene.getStart());
				}
				if(this.getEnd()> gene.getEnd()){
					this.setEnd(gene.getEnd());
				}
				this.setID( this.getId()+";"+ gene.getId());
				this.setStrand(gene.getStrand());

				this.setOrigin(this.getOrigin()+";"+gene.getOrigin());

			}
		}
	}


	public void createConsensusDescription(String preferredGenome, Map<String,List<Gene>> annotationMap ){

		
		Collections.sort(this.genes);

		String temp1= "";
		String temp= "";
		// first try to consider the preferred genome
		if(!preferredGenome.equals("")){
			for(SuperGenomifiedGene g: this.getGenes()){
				if(!g.getDescription().equals("hypothetical protein")){
					if(g.getGenomeID().equals(preferredGenome)){
						temp1 = g.getDescription();
						//break;
					} else if(temp.equals("")){
						temp = g.getDescription();
					} else if ((!g.getDescription().equals(temp) && !temp.contains(g.getDescription())) && (!g.getDescription().equals(temp1) && !temp1.contains(g.getDescription()))){
						temp= temp+";"+g.getDescription();
					}
				}
			}
		}


		if(temp.equals("")){

			temp = temp1;

		} else if (!temp1.equals("") && !temp.contains(temp1)) {

			temp = temp1 + ";" + temp;

		}

		// if the preferred genome was not set. If one or more genes have a another description than "hypothetical protein" use it.
		if(temp.equals("")){ 
			for(SuperGenomifiedGene g: this.getGenes()){
				if(!g.getDescription().equals("hypothetical protein")){
					if(temp.equals("")){
						temp = g.getDescription();
					}else if(!g.getDescription().equals(temp) && !temp.contains(g.getDescription())){
						temp= temp+";"+g.getDescription();
					}
				}
			}
		}

		if(temp.equals("")){ 
			temp = "hypothetical protein";
		}

		
		
		this.setConsensusDescription(temp);
	}

	public void createConsensusName(String preferredGenome, Map<String,List<Gene>> annotationMap ){

		Collections.sort(this.genes);
		String temp= "";
		// first try to consider the preferred genome
		if(!preferredGenome.equals("")){
			for(SuperGenomifiedGene g: this.getGenes()){
				if(g.getGenomeID().equals(preferredGenome)){
					//if(!g.getName().equals(g.getId())){
					temp = g.getName();
					//	}
					break;
				}
			}
		}

		// if the preferred genome was not set. If one or more genes have a another name than his locustag use it.
		if(temp.equals("")){ 
			for(SuperGenomifiedGene g: this.getGenes()){
				if(!g.getName().equals(g.getId())){
					if(temp.equals("")){
						temp = g.getName();
						break;
					}else if(!g.getName().equals(temp)&& !temp.contains(g.getName())){
						temp= temp+";"+g.getName();
					}
				}
			}
		}

		// if still no consensusname is set use the locustags for it
		if(temp.equals("")){ 
			for(SuperGenomifiedGene g: this.getGenes()){
				if(temp.equals("")){
					temp = g.getName();
					//}else if(!g.getName().equals(temp)&& !temp.contains(g.getName())){
					//	temp= temp+";"+g.getName();
				}
			}
		}
		this.setConsensusName(temp);
	}

	private void setGenomeIDs(){

		for(Gene g : this.genes){

			this.genomeIds.add(g.getGenomeID());
		}

	}


	public String toString(PanGenome panG){//int numberOfGenomes, SuperGenome superG){

//		Collections.sort(this.genes);
		
		StringBuilder sb = new StringBuilder();
		
		int numberOfGenomes = panG.getGenomes().size();
		
//		String output = "";

		String ids[] = new String[numberOfGenomes];
		String start[] = new String[numberOfGenomes];
		String end[] = new String[numberOfGenomes];
		String length[] = new String[numberOfGenomes];
		String strand[] = new String[numberOfGenomes];
		String symbol[] = new String[numberOfGenomes];
		String description[] = new String[numberOfGenomes];
		boolean refined[] = new boolean[numberOfGenomes];

		for(SuperGenomifiedGene sgg : this.genes){

			int pos = Integer.valueOf(sgg.getGenomeID())-1;

			ids[pos] = sgg.getId()+"\t";
			Gene gene = panG.getGenomes().get(sgg.getGenomeID()).getGene(sgg.getId());//superG.genomifySuperGenomifiedGene(sgg.getGenomeID(), sgg);
			start[pos] = gene.getStart()+"\t";
			end[pos] = gene.getEnd()+"\t";			
			length[pos] = gene.getLength()+"\t";
			strand[pos] = gene.getStrand()+"\t";
			symbol[pos] = gene.getName() + "\t";
			description[pos] = gene.getDescription();
			refined[pos] = sgg.getRefined();

		}

		// create a String out of ids[]
//		String idString ="";

		StringBuilder sb_id = new StringBuilder();
		
		for(int i =0; i<ids.length; i++){
			if(ids[i] == null || ids[i].length()==0){
				//idString=idString+"\t"+"\t"+"\t"+"\t"+"\t"+"\t"+"\t";
				sb_id.append("\t\t\t\t\t\t\t");
			
			} else {
				if(refined[i]){
//				idString = idString + "[" + ids[i]+ start[i]+ end[i]+ length[i]+ strand[i]+ symbol[i] + description[i] + "]" + "\t";
				sb_id.append("[");	
				sb_id.append(ids[i]);
				sb_id.append(start[i]);
				sb_id.append(end[i]);
				sb_id.append(length[i]);
				sb_id.append(strand[i]);
				sb_id.append(symbol[i]);
				sb_id.append(description[i]);
				sb_id.append("]\t");
				
			
				} else {
//				idString = idString + ids[i]+ start[i]+ end[i]+ length[i]+ strand[i]+symbol[i] + description[i] + "\t";
				
					sb_id.append(ids[i]);
					sb_id.append(start[i]);
					sb_id.append(end[i]);
					sb_id.append(length[i]);
					sb_id.append(strand[i]);
					sb_id.append(symbol[i]);
					sb_id.append(description[i]);
					sb_id.append("\t");	
					
				}
			}
		}

		//TODO StringBuilder

//		output = 	this.getStart()+"\t"+
//				this.getEnd()+"\t"+
//				this.getStrand()+"\t"+
//				this.getPanId()+"\t"+
//				//					this.getBlockId()+"\t"+
//				this.getConsensusName()+"\t"+
//				this.genes.size()+"\t"+
//				idString+"-"+"\t"+
//				this.getConsensusDescription()+"\n";

		
		sb.append(this.getStart());
		sb.append("\t");
		sb.append(this.getEnd());
		sb.append("\t");
		sb.append(this.getStrand());
		sb.append("\t");
		sb.append(this.getPanId());
		sb.append("\t");
		sb.append(this.getConsensusName());
		sb.append("\t");
		sb.append(this.genes.size());
		sb.append("\t");
		sb.append(sb_id.toString());
		sb.append("-");
		sb.append("\t");
		sb.append(this.getConsensusDescription());
		sb.append("\n");

		return sb.toString();//output;
	}

	public String toReducedString(PanGenome panG){//int numberOfGenomes, SuperGenome superG){

//		Collections.sort(this.genes);
		
		int numberOfGenomes = panG.getGenomes().size();
		
//		String output = "";
		
		StringBuilder sb = new StringBuilder();

		String ids[] = new String[numberOfGenomes];
		boolean refined[] = new boolean[numberOfGenomes];

		for(SuperGenomifiedGene sgg : this.genes){

			int pos = Integer.valueOf(sgg.getGenomeID())-1;

			ids[pos] = sgg.getId()+"\t";
			Gene gene = panG.getGenomes().get(sgg.getGenomeID()).getGene(sgg.getId());//superG.genomifySuperGenomifiedGene(sgg.getGenomeID(), sgg);
			refined[pos] = sgg.getRefined();

		}

		// create a String out of ids[]
//		String idString ="";
		StringBuilder sb_id = new StringBuilder();

		for(int i =0; i<ids.length; i++){
			if(ids[i] == null || ids[i].length()==0){
				sb_id.append("\t");
//				idString=idString+"\t";
			} else {
				if(refined[i]){
					sb_id.append("[");
					sb_id.append(ids[i]);
					sb_id.append("]");
//				idString = idString + "[" + ids[i] + "]";
				} else {
					sb_id.append(ids[i]);
//				idString = idString + ids[i] ;
				}
			}
		}

		//TODO StringBuilder

//		output = 	this.getStart()+"\t"+
//				this.getEnd()+"\t"+
//				this.getStrand()+"\t"+
//				this.getPanId()+"\t"+
//				//					this.getBlockId()+"\t"+
//				this.genes.size()+"\t"+
//				idString+"-"+"\t"+
//				this.getConsensusDescription()+"\n";
		
		sb.append(this.getStart());
		sb.append("\t");
		sb.append(this.getEnd());
		sb.append("\t");
		sb.append(this.getStrand());
		sb.append("\t");
		sb.append(this.getPanId());
		sb.append("\t");
		sb.append(this.genes.size());
		sb.append("\t");
		sb.append(sb_id.toString());
		sb.append("-");
		sb.append("\t");
		sb.append(this.getConsensusDescription());
		sb.append("\n");
		
		return sb.toString();
	}
	
	
	public int size(){

		return this.genes.size();
	}


	public int[] getPattern(LinkedList<String> ordering){

		int[] result = new int[ordering.size()];

//		Collections.sort(this.genomeIds);


		for(int i = 0; i < result.length; i++){

			if(this.genomeIds.contains(String.valueOf(i +1))){
				result[i] = 1;
			} else {
				result[i] = 0;
			}

		}


		return result;



	}

	/**
	 * Returns a gene with that genome_id. If such a gene does not exists the method returns null.
	 * @param genomeID
	 * @return
	 */
	public SuperGenomifiedGene getGene(String genomeID){

		for(SuperGenomifiedGene sgg : this.genes){

			if(sgg.getGenomeID().equals(genomeID)){

				return sgg;
			}

		}

		return null;
	}

	public static SuperGene fromSnapshot(String s){

		String[] s_temp = s.split(";");

		if(s_temp.length != 10){

			System.err.println("Something went wrong while importing data!");
			System.exit(1);
		}


		String pan = s_temp[0].split(":")[1];
		String name = s_temp[1].split(":")[1];
		String id = s_temp[2].split(":")[1];
		String type = s_temp[3].split(":")[1];
		int start = Integer.valueOf(s_temp[4].split(":")[1]);
		int end = Integer.valueOf(s_temp[5].split(":")[1]);
		char strand =  s_temp[6].split(":")[1].charAt(0);
		String consensusDescription = s_temp[7].split(":")[1];
		String genes_temp = s_temp[8].split(":")[1];
		String genomeIds_temp = s_temp[9].split(":")[1];

		List<SuperGenomifiedGene> sgg = new LinkedList<SuperGenomifiedGene>();

		String[] genes = genes_temp.split(",");

		for(String s_g : genes){

			sgg.add(SuperGenomifiedGene.fromSnapshot(s_g));

		}


		String[] ids = genomeIds_temp.split(",");

		List<String> genomeIds = new LinkedList<String>();

		for(String s_id : ids){
			genomeIds.add(s_id);
		}


		return new SuperGene("super", "super", id, name, type, start, end, strand, consensusDescription, sgg,  genomeIds);



	}

	public String toStringForSnapshot(){

		String s = "";

		//		s = s+ "source:" +source +";";
		s = s+ "panid:" + panId +";";
		s = s+ "name:" + consensusName +";";
		s = s+ "type:" +type +";";
		s = s+ "start:" +start +";";
		s = s+ "end:" +end +";";
		s = s+ "strand:" +strand +";";
		s = s+ "consensusDescription:" +consensusDescription.replace(";", "/").replace(":","#") +";";

		s = s+ "genes:<";

		for(int i = 0 ; i < this.genes.size(); i++){

			if(i != this.genes.size() -1){
				s = s+ this.genes.get(i).getId() + ",";
			} else {
				s = s+ this.genes.get(i).getId();
			}	
		}

		s = s+ ">;";

		s = s+ "genomeIds:<";

		for(int i = 0 ; i < this.genomeIds.size(); i++){

			if(i != this.genomeIds.size() -1){
				s = s+ this.genomeIds.get(i) + ",";
			} else {
				s = s+ this.genomeIds.get(i);

			}	
		}


		s = s+ ">\n" ;



		return s;


	}
	
	/**
	 * Checks if both SuperGenes contain a gene from the same genome
	 * 
	 * @param sg1
	 * @param sg2
	 * @return Returns true if both SuperGenes do not share a gene from the same genome/strain. Otherwise false.
	 */
	public static boolean containGeneFromSameGenome(SuperGene sg1, SuperGene sg2){
		
		if(sg1 == null || sg2 == null){
			
			if(sg1 == null && sg2!= null){
				System.out.println(sg2.getPanId());
			}
			
			if(sg1 != null && sg2 == null){
				System.out.println(sg1.getPanId());
			}
			
		}
		
		for(String s : sg1.getGenomeIDs()){
			
			if(sg2.getGenomeIDs().contains(s)){
				return true;
			}
			
		}
		return false;	
	}

	
	public static boolean appropriateLengthRatioForMerge(SuperGene sg1, SuperGene sg2){
		
		boolean appropriateLength = true;
		
		for(SuperGenomifiedGene q_ssg : sg1.getGenes()){

			for(SuperGenomifiedGene h_ssg : sg2.getGenes()){

				double l1 = (double) q_ssg.getLength() / (double) h_ssg.getLength();
				double l2 = (double) h_ssg.getLength() / (double) q_ssg.getLength();

				double lengthRatio = Math.min(l1,l2);
				
				appropriateLength = appropriateLength && lengthRatio >= Parameters.overlapThreshold;

				if(!appropriateLength){
					return false;
				}
			}
		}
		
		return appropriateLength;
		
	}
	
	
	
	/**
	 * Merges both groups. The new resulting SuperGene has the PanId of sg1
	 * 
	 */
	public static void mergeGroups(SuperGene sg1, SuperGene sg2) {
		
		if(containGeneFromSameGenome(sg1, sg2)){
			
			System.err.print("SuperGenes are not mergeable!\t"+sg1.getPanId() + "\t" + sg2.getPanId()+ "\n");
			System.err.print(sg1.getPanId() + ":\t");
			
			for(SuperGenomifiedGene ssg: sg1.getGenes()){
				
				System.err.print(ssg.getId() + "\t");
				
			}
			System.err.print("\n" + sg2.getPanId() + ":\t");
			for(SuperGenomifiedGene ssg: sg2.getGenes()){
				
				System.err.print(ssg.getId() + "\t");
				
			}
			System.err.print("\n");
			
			
			return;			
		}
		
		sg1.getGenes().addAll(sg2.getGenes());
		sg1.getGenomeIDs().addAll(sg2.getGenomeIDs());
		
		for(SuperGenomifiedGene ssg : sg1.getGenes()){
			
			ssg.setRefined(true);
			
		}
		
		sg1.createConsensusDescription(Parameters.preferredGenome, null);
		sg1.createConsensusName(Parameters.preferredGenome, null);
		
		sg2 = null;
		
		
	}

	public void sort() {
		
		Collections.sort(this.genes);
		
	}
	
	
	
}
