package supergenome;

import datastructure.Gene;
import datastructure.SuperGenomifiedGene;

import java.text.DecimalFormat;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

import datastructure.SuperGene;

public class SuperIdDistributor {

	private List<SuperGene> superGenes;
	private String superIdPrefix;
	private Map<String, SuperGene> panIdMap;

	public SuperIdDistributor(List<SuperGene> superGenes, Map<String,String> genomeMap, Map<String,List<Gene>> annotationMap, SuperGenome superG, String superIdPrefix){
		this.superGenes = superGenes;
		this.superIdPrefix = superIdPrefix;
		this.panIdMap = new HashMap<String, SuperGene>();
		}

	
	public Map<String, SuperGene> getPanIdMap() {
		return panIdMap;
	}


	public List<SuperGene> getSuperGenes() {
		return superGenes;
	}


	public void setSuperGenes(List<SuperGene> superGenes) {
		this.superGenes = superGenes;
	}


	public void distributeIds(){
		int id =1000;
		DecimalFormat df;
		for(SuperGene o: superGenes){
			df = new DecimalFormat("000000000");
			o.setPanId(superIdPrefix+"PAN"+df.format(id));
			
			o.setSuperIdtoGenes(superIdPrefix+"PAN"+df.format(id));
			this.panIdMap.put(superIdPrefix+"PAN"+df.format(id),o);
			id= id+1000;
		}
	}
}
