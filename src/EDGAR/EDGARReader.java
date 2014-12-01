package EDGAR;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.HashMap;
import java.util.LinkedList;

import datastructure.*;


public class EDGARReader {

	public static PanGenome read(String filename) throws IOException{
		
		PanGenome pan = new PanGenome("EDGAR");
		HashMap<String, OrthologousGeneGroup> GroupIDtoGroup = new HashMap<String, OrthologousGeneGroup>();
		HashMap<OrthologousGeneGroup, String> GroupToGrouID = new HashMap<OrthologousGeneGroup, String>();
		LinkedList<OrthologousGeneGroup> orthos = new LinkedList<OrthologousGeneGroup>();
		HashMap<String, Gene> GeneIDtoGene = new HashMap<String, Gene>(); 
		
		BufferedReader br = new BufferedReader(new FileReader(new File(filename)));
		
		
		String line = "";
		
		while((line = br.readLine()) != null){
			
			String[] split_line = line.trim().split("\t");
			
			if(split_line.length%2!=0){
				
				System.out.println("Error while parsing the EDGAR output!!!");
			}
			
			LinkedList<Gene> tmp_genes = new LinkedList<Gene>();
			
			String groupID = "EDGAR_" + orthos.size();
			
			for(int i = 0; i<split_line.length; i=i+2){
				
				Gene tmp_g = new Gene(split_line[i], groupID);
				tmp_genes.add(tmp_g);
				GeneIDtoGene.put(split_line[i],tmp_g);
			}
			
			OrthologousGeneGroup tmp_group = new OrthologousGeneGroup(groupID, tmp_genes);
			GroupIDtoGroup.put(groupID, tmp_group);
			GroupToGrouID.put(tmp_group, groupID);
			orthos.add(tmp_group);
		}
		
		
		br.close();
		
		pan.addData(GroupIDtoGroup, GroupToGrouID, orthos, GeneIDtoGene);
		
		return pan;
	}
	
}
