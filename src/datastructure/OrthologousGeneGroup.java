package datastructure;

import java.util.LinkedList;

public class OrthologousGeneGroup {

	public String groupID;
	public LinkedList<Gene> orthologs = new LinkedList<Gene>();
	
	
	public OrthologousGeneGroup(String groupID, LinkedList<Gene> orthologs){
		
		this.groupID = groupID;
		this.orthologs = orthologs;
		
	}
	
	
	public static boolean containSameGenes(OrthologousGeneGroup o1, OrthologousGeneGroup o2){
		
		if(o1.orthologs.size() != o2.orthologs.size()){
			return false;
		}
		
		boolean result = true;
		
		for(Gene g : o1.orthologs){
			
			result =  result && o2.containsGene(g);
			
			if(!result){
				return false;
			}
			
		}
		
		return result;
	}
	
	
	public LinkedList<Gene> getDiffGenes(OrthologousGeneGroup o1){
		
		LinkedList<Gene> result = new LinkedList<Gene>();
		
		for(Gene g : o1.orthologs){
			
			if(!this.containsGene(g)){
				result.add(g);
			}
			
		}
		
		return result;
	}
	
	
	public boolean containsGene(Gene gene){
		
		for(Gene g : this.orthologs){
			
			if(Gene.sameGenes(g, gene)){
				return true;
			}
			
		}
		
		return false;
	}
	
}
