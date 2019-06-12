package io;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Set;

import datastructure.Gene;




public class GFFio 
{
	/*
	public static List<Gene> parseGFFOld(String filename) throws Exception
	{
		List<Gene> res = new LinkedList<Gene>();

		try {

			Map<String,String> locusTag2DescMap = new HashMap<String, String>();

			BufferedReader r = new BufferedReader(new FileReader(filename));

			String line;

			String id;
			String type;
			int start;
			int end;
			char strand;
			String desc;
			String source;

			Map<String,String> attributes = new HashMap<String,String>();
			String[] cells;
			String[] attcells;

			for(line=r.readLine();line!=null;line=r.readLine())
			{
				line=line.trim();
				if(line.length()==0)
					continue;
				if(line.charAt(0)=='#')
					continue;

				cells = line.split("[\\t]");

				//if(!(cells[2].equalsIgnoreCase("CDS") || cells[2].equalsIgnoreCase("exon")))
				//continue;

				//source = 0
				source = cells[0];

				//type = 2
				type = cells[2];


				// start = 3
				start = Integer.parseInt(cells[3]);

				// end = 4
				end = Integer.parseInt(cells[4]);

				// strand = 6
				strand = cells[6].charAt(0);

				attributes.clear();

				if(cells.length>=9)
					for(String s : cells[8].split(";"))
					{
						attcells = s.split("=");
						if(attcells.length==2)
							attributes.put(attcells[0].trim(), attcells[1].trim());
						else if(attcells.length==1)
							attributes.put(attcells[0].trim(), "");					
					}

				if(attributes.containsKey("locus_tag"))
					id=attributes.get("locus_tag");
				else if(attributes.containsKey("ID"))
					id=attributes.get("ID");
				else
					id="locus"+start+"-"+end;

				if(attributes.containsKey("product"))
					desc=attributes.get("product");
				else
					desc="";

				if(attributes.containsKey("locus_tag"))
				{
					if(attributes.containsKey("product"))
						locusTag2DescMap.put(attributes.get("locus_tag"), attributes.get("product"));

					if(attributes.containsKey("pseudo"))
						locusTag2DescMap.put(attributes.get("locus_tag"), "pseudo");
				}

				if(type.equalsIgnoreCase("gene"))
					res.add(new Gene(source,source,id,"",type,start,end,strand,genomeID,desc));
			}
			r.close();

			//set descriptions
			for(Gene g:res)
				if(locusTag2DescMap.containsKey(g.getId()))
					g.setDescription(locusTag2DescMap.get(g.getId()));

		}catch(Throwable e)
		{
			throw new Exception("A problem occured while parsing the GFF annotation:\n"+filename+"\n"+e.toString(),e);
		}

		return res;
	}
*/
	
	
	public static List<Gene> parseGFF(String filename, String genomeID) throws Exception
	{
		List<Gene> res = new LinkedList<Gene>();

		try {

			Map<String,String> locusTag2DescMap = new HashMap<String, String>();
			Map<String,String> parentId2DescMap = new HashMap<String, String>();
			Map<String,String> position2DescMap = new HashMap<String, String>();
			Set<String> locusTag2ExonSet = new HashSet<String>();
			Set<String> parentId2ExonSet = new HashSet<String>();
			Set<String> position2ExonSet = new HashSet<String>();

			BufferedReader r = new BufferedReader(new FileReader(filename));

			String[] tmp_name = filename.split("/");
		//	String origin = tmp_name[tmp_name.length];
			
			String line;

			String id;
			String name;
			String type;
			int start;
			int end;
			char strand;
			String desc;
			String source;
			String idAsParent;

			
			

			Map<String,String> attributes = new HashMap<String,String>();
			String[] cells;
			String[] attcells;

			for(line=r.readLine();line!=null;line=r.readLine())
			{
				line=line.trim();
				if(line.length()==0)
					continue;
				if(line.charAt(0)=='#')
					continue;

				cells = line.split("[\\t]");

				//if(!(cells[2].equalsIgnoreCase("CDS") || cells[2].equalsIgnoreCase("exon")))
				//continue;

				//source = 0
				source = cells[0];

				//type = 2
				type = cells[2];


				//extract tRNA
//				if(type.equalsIgnoreCase("trna")||type.equalsIgnoreCase("rRNA")){
//					rna = true;
//				}

				// start = 3
				start = Integer.parseInt(cells[3]);

				// end = 4
				end = Integer.parseInt(cells[4]);

				// strand = 6
				strand = cells[6].charAt(0);

				attributes.clear();

				if(cells.length>=9)
					for(String s : cells[8].split(";"))
					{
						attcells = s.split("=");
						if(attcells.length==2)
							attributes.put(attcells[0].trim(), attcells[1].trim());
						else if(attcells.length==1)
							attributes.put(attcells[0].trim(), "");					
					}

				if(attributes.containsKey("locus_tag"))
					id=attributes.get("locus_tag");
				else if(attributes.containsKey("geneID"))
					id=attributes.get("geneID");
				else if(attributes.containsKey("ID"))
					id=attributes.get("ID");
				else
					id="locus"+start+"-"+end;

				if(attributes.containsKey("ID"))
					idAsParent = attributes.get("ID");
				else
					idAsParent = null;

				if(attributes.containsKey("product"))
					desc=attributes.get("product");
				else
					desc="";

				if(attributes.containsKey("Name")){
					name = attributes.get("Name");
				}else{
					name = "";
				}


				//locus tag to desc mapping
				if(attributes.containsKey("locus_tag"))
				{
					if(attributes.containsKey("product"))
						locusTag2DescMap.put(attributes.get("locus_tag"), attributes.get("product"));

					if(attributes.containsKey("pseudo"))
						locusTag2DescMap.put(attributes.get("locus_tag"), "pseudo");
					if(type.equalsIgnoreCase("exon")){
						locusTag2ExonSet.add(attributes.get("locus_tag"));
					}
				}

				//parent id to desc mapping
				if(attributes.containsKey("Parent"))
				{
					if(attributes.containsKey("product"))
						parentId2DescMap.put(attributes.get("Parent"), attributes.get("product"));

					if(attributes.containsKey("pseudo"))
						parentId2DescMap.put(attributes.get("Parent"), "pseudo");

					if(type.equalsIgnoreCase("exon")){
						parentId2ExonSet.add(attributes.get("Parent"));
					}
				}

				//position to desc map
				if(attributes.containsKey("product"))
					position2DescMap.put(start+"_"+end+"_"+strand, attributes.get("product"));

				if(attributes.containsKey("pseudo"))
					position2DescMap.put(start+"_"+end+"_"+strand, "pseudo");

				if(type.equalsIgnoreCase("exon")){
					position2ExonSet.add(start+"_"+end+"_"+strand);
				}


				//create gene
				if(type.equalsIgnoreCase("gene") || type.equalsIgnoreCase("mRNA") || type.equalsIgnoreCase("tRNA") || type.equalsIgnoreCase("transcript")){
					// set type to RNA to avoid lost of information

					res.add(new Gene(source,source,id,name,type,start,end,strand,genomeID,desc,idAsParent));

				}
			}
			r.close();

			//set descriptions
			for(Gene g:res){
				if(locusTag2ExonSet.contains(g.getId())){
					g.setType("exon");
				}else if(parentId2ExonSet.contains(g.getIdAsParent())){
					g.setType("exon");
				}else if(position2ExonSet.contains(g.getStart()+"_"+g.getEnd()+"_"+g.getStrand())){
					g.setType("exon");
				}

				if(locusTag2DescMap.containsKey(g.getId()))
					g.setDescription(locusTag2DescMap.get(g.getId()));
				else if(parentId2DescMap.containsKey(g.getIdAsParent()))
					g.setDescription(parentId2DescMap.get(g.getIdAsParent()));
				else if(position2DescMap.containsKey(g.getStart()+"_"+g.getEnd()+"_"+g.getStrand()))
					g.setDescription(position2DescMap.get(g.getStart()+"_"+g.getEnd()+"_"+g.getStrand()));

			}
		}catch(Throwable e)
		{
			throw new Exception("A problem occured while parsing the GFF annotation:\n"+filename+"\n"+e.toString(),e);
		}
		if(res.size()==0){
			System.out.println(filename+" does not contain any genes!");
		}
		return res;
	}


	
	public static List<Gene> parseNewGFF(String filename, String genomeID) throws Exception
	{
		List<Gene> res = new LinkedList<Gene>();

		 class Tupel {

				int start;
				int end;
				
				public Tupel(int start, int end){
					
					this.start = start;
					this.end = end;
					
				}
				
				@Override public int hashCode() {
			        int hash = 17;
			        hash = hash * 31 + start * 23;
			        hash = hash * 31 + end * 13;
			        return hash;
			    }

			    @Override public boolean equals(Object other) {
			        if (!(other instanceof Tupel)) {
			            return false;
			        }
			        
			        Tupel p = (Tupel) other;
			        return ((this.start == p.start) && (this.end == p.end));
			    }
				
			}
		
		
		HashMap<Tupel, LinkedList<String>> entries = new HashMap<Tupel, LinkedList<String>>();
		
		try {


			BufferedReader r = new BufferedReader(new FileReader(filename));

			String[] tmp_name = filename.split("/");
		//	String origin = tmp_name[tmp_name.length];
			
			String line;

			int start;
			int end;
			

			
			String[] cells;

			for(line=r.readLine();line!=null;line=r.readLine())
			{
				line=line.trim();
				if(line.length()==0)
					continue;
				if(line.charAt(0)=='#')
					continue;

				cells = line.split("[\\t]");

				// start = 3
				start = Integer.parseInt(cells[3]);

				// end = 4
				end = Integer.parseInt(cells[4]);
				
				Tupel pos = new Tupel(start, end);
				
				if(!entries.containsKey(pos)){
					
					LinkedList<String> entries_lines = new LinkedList<String>();
					entries_lines.add(line);
					entries.put(pos, entries_lines);
					
				} else {
					
					LinkedList<String> entries_lines = entries.get(pos);
					entries_lines.add(line);
				}

			}
			
		for(Tupel tup : entries.keySet()){
			
			int tmp_start = tup.start;
			int tmp_end = tup.end;
			
			
			
//			res.add(new Gene(source,source,id,name,type,start,end,strand,genomeID,desc,idAsParent));

			
		}
			
			
		}catch(Throwable e)
		{
			throw new Exception("A problem occured while parsing the GFF annotation:\n"+filename+"\n"+e.toString(),e);
		}
		if(res.size()==0){
			System.out.println(filename+" does not contain any genes!");
		}
		return res;
	}
	
	
	/**
	 * Writes the List of genes or orthologs into filename
	 * @param genes
	 * @param filename
	 * @throws IOException
	 */
	public static <T extends Gene> void writeGFF(List<T> genes, String filename) throws IOException
	{
		BufferedWriter bw = new BufferedWriter(new FileWriter(filename));

		StringBuilder sb = new StringBuilder();
		sb.append("##gff-version 3\n");
//		bw.write("##gff-version 3\n");

		for(T g: genes){
			sb.append(g.toGFFString());
			sb.append("\n");
		}
//			bw.write(g.toGFFString()+"\n");
		bw.write(sb.toString());
		bw.flush();
		bw.close();
	}

}