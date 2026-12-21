package io;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.HashMap;
import java.util.LinkedList;

import datastructure.Gene;
import datastructure.OrthologousGeneGroup;
import datastructure.PanGenome;

public class PanGeeReader {

	
public static PanGenome read(String filename) throws IOException{
		
		PanGenome pan = new PanGenome("PanGee");
		HashMap<String, OrthologousGeneGroup> GroupIDtoGroup = new HashMap<String, OrthologousGeneGroup>();
		HashMap<OrthologousGeneGroup, String> GroupToGrouID = new HashMap<OrthologousGeneGroup, String>();
		LinkedList<OrthologousGeneGroup> orthos = new LinkedList<OrthologousGeneGroup>();
		HashMap<String, Gene> GeneIDtoGene = new HashMap<String, Gene>(); 
		
		BufferedReader br = new BufferedReader(new FileReader(new File(filename)));
		
		
		String line = "";
		
		String[] header = br.readLine().trim().split("\t");
	
		LinkedList<Integer> gene_index = new LinkedList<Integer>();
		
		for(int i = 0; i<header.length; i++){
			
			if(header[i].startsWith("id:")){
				
				gene_index.add(i);
			}
			
		}
		
		while((line = br.readLine()) != null){
			
			String[] split_line = line.trim().split("\t");
			
			if(split_line.length != header.length-1){
				
				System.out.println("Error while parsing the PanGee output!!!");
				System.out.println(header.length);
				System.out.println(line);
				System.out.println(split_line.length);
				System.out.println(split_line);
				System.exit(1);
			}
			
			LinkedList<Gene> tmp_genes = new LinkedList<Gene>();
			
			String groupID = split_line[3];
			
			for(Integer i : gene_index){
				
				if(!split_line[i].replace("[", "").replace("]", "").equals("")){
				Gene tmp_g = new Gene(split_line[i].replace("[", "").replace("]", "") , groupID);
				tmp_genes.add(tmp_g);
				GeneIDtoGene.put(split_line[i].replace("[", "").replace("]", ""),tmp_g);
				}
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
