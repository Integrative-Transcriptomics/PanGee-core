package EDGAR;

import java.io.IOException;
import java.util.HashSet;
import java.util.LinkedList;

import datastructure.OrthologousGeneGroup;
import datastructure.PanGenome;
import datastructure.Gene;
import io.PanGeeReader;

public class EDGARComparision {
	
	public static final String outputDir = "ComparisionEDGAR/";
	public static final String sharedGroupsfile = "sharedGroups.txt";
	public static final String diffGroupsfile = "DifferentGroups.txt";
	public static final String uniqueGenesPanGeefile = "uniqueGenesPanGee.txt";
	public static final String uniqueGenesEDGARfile = "uniqueGenesEDGAR.txt";
	public static final String uniqueGroupsPanGeefile = "uniqueGroupsPanGee.txt";
	public static final String uniqueGroupsEDGARfile = "uniqueGroupsEDGAR.txt";
	
	public static void compare(String file_pangee, String file_edgar, int strains) throws IOException{
		
		PanGenome panGee = PanGeeReader.read(file_pangee);
		PanGenome EDGAR = EDGARReader.read(file_edgar);
		
		int sharedGroups = 0;
		int coreEDGAR = 0;
		int sharedCore = 0;
		int orphanEDGAR = 0;
		//####### Statistics ########
		
		System.out.println("PanGee Pangenome size :\t" +panGee.orthos.size());
		System.out.println("EDGAR Pangenome size :\t" +EDGAR.orthos.size());
		
		//###########################
		
		for(OrthologousGeneGroup o_edgar : EDGAR.orthos){
			
			
			if(o_edgar.orthologs.size() == strains){
				coreEDGAR++;
			} else if (o_edgar.orthologs.size() == 1){
				orphanEDGAR++;
			}
			
			//get a gene from PanGee
			OrthologousGeneGroup o_pangee = null;
			int j = 0;
			
			while(o_pangee == null && j<o_edgar.orthologs.size()){
				//Get first gene from the edgar group and search for the corresponding gene in pangee
				if( panGee.GeneIDtoGene.containsKey(o_edgar.orthologs.get(j).geneID)){
				
					Gene g_pangee = panGee.GeneIDtoGene.get(o_edgar.orthologs.get(j).geneID);
					o_pangee = panGee.GroupIDtoGroup.get(g_pangee.groupID);
			
				}
			
			j++;
			}
			
			if(o_pangee == null){
				//somthing terrible happened here
				System.out.println(o_edgar.orthologs.getFirst().geneID);
				continue;
			}
			
		
			
			//check if groups contain the same genes
			if(OrthologousGeneGroup.containSameGenes(o_edgar, o_pangee)){
				
				//groups contain same genes
				
				sharedGroups++;
				
				if(o_edgar.orthologs.size() == strains){
					sharedCore++;
					/*
					for(Gene g : o_edgar.orthologs){
						System.out.print(g.geneID + "\t");
					}
					System.out.println();
					for(Gene g : o_pangee.orthologs){
						System.out.print(g.geneID + "\t");
					}
					*/
					
				}
				
				
			} else {
				// case that the groups are not equal
				
				//check if the genes in pangee occure in EDGAR
				LinkedList<Gene> genes_form_pangee = o_edgar.getDiffGenes(o_pangee);
				LinkedList<Gene> genes_form_edgar = o_pangee.getDiffGenes(o_edgar);
				
				for(Gene g : genes_form_pangee){
					if(!EDGAR.GeneIDtoGene.containsKey(g.geneID)){
						//gene does not exist in EDGAR but in PanGee
						//TODO: add to output
					}
				}

				
				for(Gene g : genes_form_edgar){
					if(!panGee.GeneIDtoGene.containsKey(g.geneID)){
						//gene does not exist in PanGee but in EDGAR
						//TODO: add to output
					}
				}
				
				
				EDGARComparision.detailedDiffGroupStatistic(o_edgar, o_pangee);
				
			}
			
			
		}
		

		
		System.out.println("core genes EDGAR :\t" + coreEDGAR);
		System.out.println("orphan genes EDGAR :\t" + orphanEDGAR);
		System.out.println("shared groups :\t\t" + sharedGroups);
		System.out.println("shared core genes :\t" + sharedCore);
		
	}

	private static void detailedDiffGroupStatistic(
			OrthologousGeneGroup o_edgar, OrthologousGeneGroup o_pangee) {
		// TODO Auto-generated method stub
		
	}
	

	public static void main(String[] args) throws IOException {
		
		String pangee_overlap = "/afs/informatik.uni-tuebingen.de/ps/share/users/hennig/results/S_aureus_49_strains/PanGenome/PanGenomeMap.txt";
		String pangee_refined = "/afs/informatik.uni-tuebingen.de/ps/share/users/hennig/results/S_aureus_49_strains/Refinement/PanGenome/PanGenomeMap.txt";
		String edgar = "/afs/informatik.uni-tuebingen.de/ps/share/users/hennig/EDGAR_Reference/edgar_49_aureus_pangenome.txt";
		
		EDGARComparision.compare(pangee_overlap, edgar, 49);
		System.out.println("##############################################");
		EDGARComparision.compare(pangee_refined, edgar, 49);
		
		
		
	}
	
}
