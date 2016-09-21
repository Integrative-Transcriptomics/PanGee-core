package datastructure;

import io.FASTAParser;
import io.GFFio;
import io.GenBankParser;

import java.util.LinkedList;
import java.util.List;

public class Genome {

	private String genomeID;
	private String seq;
	private List<Gene> genes = new LinkedList<Gene>();
	private String fileID;
	private String alterID;
	
	
	public Genome(String genomeID, String seq, String gffFile) throws Exception{
		
		this.genomeID = genomeID;
		this.seq = FASTAParser.parseDNA(seq).values().iterator().next();
		
		if(gffFile.endsWith(".gff") || gffFile.endsWith(".gff3")){
			
			this.genes = GFFio.parseGFF(gffFile, genomeID);
		
		} else if (gffFile.endsWith(".gb")) {
			
			this.genes = GenBankParser.parseGenBankFile(gffFile, genomeID);
			
		}
		
		this.fileID = seq.split("/")[seq.split("/").length -1].split("\\.")[0];
		
	}
	
	public Genome(String genomeID, String seq, String gffFile, String alterID) throws Exception{
		
		this.genomeID = genomeID;
		this.seq = FASTAParser.parseDNA(seq).values().iterator().next();
		
		if(gffFile.endsWith(".gff")){
		
			this.genes = GFFio.parseGFF(gffFile, genomeID);
		
		} else if (gffFile.endsWith(".gb")) {
			
			this.genes = GenBankParser.parseGenBankFile(gffFile, genomeID);
			
		}
		
		this.fileID = seq.split("/")[seq.split("/").length -1].split("\\.")[0];
		this.alterID = alterID;
	}
	
	public Genome(String genomeID, String seq) throws Exception{
		
		this.genomeID = genomeID;
		this.seq = FASTAParser.parseDNA(seq).values().iterator().next();
//		this.genes = GFFio.parseGFF(gffFile, genomeID);
		this.fileID = seq.split("/")[seq.split("/").length -1].split("\\.")[0];
//		this.alterID = alterID;
	}
	
//	public Genome(String genomeID, String seq, String alterID) throws Exception{
//		
//		this.genomeID = genomeID;
//		this.seq = FASTAParser.parseDNA(seq).values().iterator().next();
//		this.genes = GFFio.parseGFF(gffFile, genomeID);
//		this.fileID = seq.split("/")[seq.split("/").length -1].split("\\.")[0];
//		this.alterID = alterID;
//	}
	
	/**
	 * Returns a gene based on its id. When no corresponding gene is in the annotation, null is returned.
	 * 
	 * @param geneID of Gene g
	 * @return Gene g or null if g is not contained
	 */
	public Gene getGene(String geneID){
		
		for(Gene g : genes){
			
			if(g.getId().equals(geneID)){
				
				return g;
				
			}
			
		}
		
		return null;
		
	}

	public List<Gene> getGenes(){
		return this.genes;
	}
	

	public String getGenomeID() {
		
		return this.genomeID;
	}
	
	public String getSequence(){
		
		return this.seq;
	}
	
	public String getFileID(){
		
		return this.fileID;
	}
	
	public String getAlterID(){
		
		return this.alterID;
	}
	
}
