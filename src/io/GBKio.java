package io;

import java.io.BufferedReader;
import java.io.FileReader;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Set;

import datastructure.Gene;

public class GBKio {
	
	public static List<Gene> parseGFF(String filename, String genomeID) throws Exception{
		List<Gene> res = new LinkedList<Gene>();
		
		Map<String,String> locusTag2DescMap = new HashMap<String, String>();
		Map<String,String> parentId2DescMap = new HashMap<String, String>();
		Map<String,String> position2DescMap = new HashMap<String, String>();


		BufferedReader r = new BufferedReader(new FileReader(filename));

		String[] tmp_name = filename.split("/");
	//	String origin = tmp_name[tmp_name.length];
		
		String l = r.readLine();
		String line;
		String id;
		String name;
		String type = "";
		int start;
		int end;
		char strand;
		String desc;
		String source;
		String idAsParent;
		
		l= l.trim();

		boolean parseStart = l.startsWith("gene")||l.startsWith("CDS")||l.startsWith("tRNA")||l.startsWith("rRNA");
		
		
		while(!parseStart){
			
			l=r.readLine();
			l = l.trim();
			parseStart = l.startsWith("gene")||l.startsWith("CDS")||l.startsWith("tRNA")||l.startsWith("rRNA");
			
		}
		
		for(line=l;line.startsWith("ORIGIN");line=r.readLine())
		{
			line=line.trim();

			boolean endStatement = line.startsWith("/locus_tag");
			
			if(line.startsWith("gene")){
				
				type = "gene";
				
			}
			
			if(line.startsWith("tRNA")){
				
				type = "tRNA";
				
			}
			
			if(line.startsWith("rRNA")){
				
				type = "tRNA";
				
			}
			
			
			
			if(line.contains("complement")){
				
				strand = '-';
			
			} else {
			
				strand = '+';
				
			}
			
			String[] temp_l = line.replace(type, "").trim().split("..");
			
			if(strand == '-'){
				
				start = Integer.valueOf(temp_l[0].split("(")[1]);
				end = Integer.valueOf(temp_l[1].replace(")", ""));
				
			} else {
				
				start = Integer.valueOf(temp_l[0]);
				end = Integer.valueOf(temp_l[1]);
				
			}
			
			while(!endStatement){
				
				
			}
			
			
			
			
		}
		
		
		
		return res;
		
	}

}
