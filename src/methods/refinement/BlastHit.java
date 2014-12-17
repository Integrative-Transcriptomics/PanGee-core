package methods.refinement;

import datastructure.SuperGenomifiedGene;

public class BlastHit implements Comparable<BlastHit>{

	private SuperGenomifiedGene hit;
	private double identity;
	private int alignment_length;
	private int mismatch;
	private int gap_opens;
	private double evalue;
	private double bit_score;
	private int q_start;
	private int q_end;
	private int s_start;
	private int s_end;
	//private SuperGenomifiedGene subject;
	
	
	public BlastHit(SuperGenomifiedGene hit, String[] blast_line, boolean protein){
		
		this.hit = hit;
		this.identity = Double.valueOf(blast_line[2]);
		this.alignment_length = Integer.valueOf(blast_line[3]);
		
		if(protein){
			this.alignment_length = alignment_length *3;
		}
		
		this.mismatch = Integer.valueOf(blast_line[4]);
		this.gap_opens = Integer.valueOf(blast_line[5]);
		this.evalue =  Double.valueOf(blast_line[10]);
		this.bit_score = Double.valueOf(blast_line[11].trim());
		this.q_start = Integer.valueOf(blast_line[6]);
		this.q_end = Integer.valueOf(blast_line[7]);
		this.s_start = Integer.valueOf(blast_line[8]);
		this.s_end = Integer.valueOf(blast_line[9]);
		
	}
	

	public BlastHit(SuperGenomifiedGene reverse, BlastHit hit){
		
		this.hit = reverse;
		
		this.identity = hit.getIdentity();
		this.alignment_length = hit.getAlignment_lenght();
		this.mismatch = hit.getMismatch();
		this.gap_opens = hit.getGap_opens();
		this.evalue =  hit.getEvalue();
		this.bit_score = hit.getBit_score();
		this.q_start = hit.getS_start();
		this.q_end = hit.getS_end();
		this.s_start = hit.getQ_start();
		this.s_end = hit.getQ_end();
		
		
	}
	

	public SuperGenomifiedGene getHit() {
		return hit;
	}
	public double getIdentity() {
		return identity;
	}
	public int getAlignment_lenght() {
		return alignment_length;
	}
	public int getMismatch() {
		return mismatch;
	}
	public int getGap_opens() {
		return gap_opens;
	}
	public double getEvalue() {
		return evalue;
	}
	public double getBit_score() {
		return bit_score;
	}
	public int getQ_start() {
		return q_start;
	}
	public int getQ_end() {
		return q_end;
	}
	public int getS_start() {
		return s_start;
	}
	public int getS_end() {
		return s_end;
	}


	@Override
	public int compareTo(BlastHit o) {
		// TODO Auto-generated method stub
		
		if(this.getBit_score() > o.getBit_score()){
			return 1;
		} 
		
		if(this.getBit_score() < o.getBit_score()){
			return -1;
		}
		
		return 0;
	}
	
	@Override
	public String toString() {
		// TODO Auto-generated method stub
		return this.hit.toString();
	}
	
	
}
