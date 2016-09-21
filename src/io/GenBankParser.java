package io;

import java.io.BufferedReader;
import java.io.FileReader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.sun.org.apache.bcel.internal.generic.LCONST;

import datastructure.Gene;

public class GenBankParser {


	public static List<Gene> parseGenBankFile(String filename, String genomeID) throws Exception{

		//List that contains all annotations in the genbank file
		List<Gene> res = new LinkedList<Gene>();


		//HashMap that contains all entries of the genbank file
		//Each entry is associated with its unique location on the genome
		//After all entries are read, they are converted into "genes"
		Map<Location,GenBankEntry> location2GenbankEntry = new HashMap<Location, GenBankEntry>();

		String source = "";

		BufferedReader br = new BufferedReader(new FileReader(filename));

		String line = br.readLine(); //current line

		Location locus = null; 
		GenBankEntry gbk = null;

		boolean first = true;

		//skip lines till the entries appear
		while(!line.startsWith("FEATURES")){
			line = br.readLine();
		}


		for(line=br.readLine();line!=null;line=br.readLine())
		{

			line=line.trim();
			if(line.length()==0)
				continue;
			if(line.startsWith("ORIGIN")) //sequence of organims is not needed
				break;


			Location curr_locus; 
			String type; //gene, trna, whatever 
			String name; //gene entrie
			String locusTag; //locus_tag
			String description; //product
			String protein_id; //protein_id
			String ec_number; // EC_number
			String note; //e.g. note="metallo-beta-lactamase"
			List<String> db_xref;
			boolean pseudo = false; // /pseudo
			String bound_moiety; // /bound_moiety="lysine"l



			//new entry or entry with CDS
			if(line.startsWith("gene") ||
					line.startsWith("CDS") ||
					line.startsWith("tRNA") ||
					line.startsWith("misc_binding") ||
					line.startsWith("misc_RNA") ||
					line.startsWith("misc_feature")){


				//extract current location
				curr_locus = getLocation(line);
				type = line.replaceAll(" +", " ").split(" ")[0];

				//if this is the first entry, set the current locus to this
				if(first){
					locus = curr_locus;
					gbk = new GenBankEntry(curr_locus);

					location2GenbankEntry.put(curr_locus, gbk);
					first = false;
				}



				if(!curr_locus.equals(locus)){


					gbk = new GenBankEntry(curr_locus);

					//check if type is not CDS
					if(type.equalsIgnoreCase("CDS") || location2GenbankEntry.containsKey(curr_locus)){
						System.out.println("Second entry to one location isn't a CDS or location already in HashMap!");
					}

					location2GenbankEntry.put(curr_locus, gbk);

					locus = curr_locus;


					if(line.startsWith("gene")){
						gbk.addType("gene");
					} else if(line.startsWith("tRNA")){
						gbk.addType("tRNA");
					} else if (line.startsWith("misc_binding")){
						gbk.addType("misc_binding");
					} else if (line.startsWith("misc_RNA")){
						gbk.addType("misc_RNA");
					} else if (line.startsWith("misc_feature")){
						gbk.addType("misc_feature");
					}

				}

				//TODO: make sure the feature is not a codon_start or transl_table
			} else if (line.startsWith("/strain")){

				source = line.split("=")[1];

				//skip if there is nothing to add
			} else if (locus == null || gbk == null){
				continue;


				//add pseudo tag to gbk
			}else if (line.startsWith("/pseudo")){
				gbk.setPseudo();

				//add other features
			} else if (line.startsWith("/") && !(line.startsWith("/codon") || line.startsWith("/transl_table") ||line.startsWith("/pseudo") || line.startsWith("/anticodon"))){

				//read next line, if the feature is not complete and has a line break
				if(!line.endsWith("\"")){

					String whole_line = line;

					while(!(line = br.readLine()).trim().endsWith("\"")){
						whole_line = whole_line + " " + line.trim();

					}
					whole_line = whole_line + " " + line.trim();
					//System.out.println(whole_line);

					line = whole_line;
				}

				//TODO: add feature to gbk
				line =line.replaceAll("\"", "");
				String[] feature = line.split("=");

				if(feature.length > 2){
					System.out.println("A Feature entry contains a \"=\" in its description");
					System.out.println("Please correct this by hand");
					System.out.println(line);
					System.exit(1);
				}


				if(line.startsWith("/locus_tag")){

					gbk.addLocusTag(feature[1]);

				} else if(line.startsWith("/product") || line.startsWith("/note")){

					gbk.addDescription(feature[1]);

				} else if (line.startsWith("/protein_id")){

					gbk.addProteinId(feature[1]);

				} else if (line.startsWith("/gene")){

					gbk.addGeneName(feature[1]);

				}



			} else {


			}

		}


		for(Location l : location2GenbankEntry.keySet()){
			GenBankEntry gb = location2GenbankEntry.get(l);
			//System.out.println(gb.toString());

			int tmp_i = filename.split("/").length-1;
			
			Gene g = gb.toGene(source,filename.split("/")[tmp_i], genomeID);

			res.add(g);

		}

//		System.out.println(location2GenbankEntry.size());


		return res;

	}

	/**
	 * Methods creates the correct location instance out of the line from the entry
	 * @param line
	 * 
	 * 
	 * @return
	 */
	private static Location getLocation(String line) {

		String coords_string = line.replaceAll(" +", " ").replaceAll("<", "").replaceAll(">", "").split(" ")[1];

		Location res;
		String[] coords_array;
		if(!coords_string.startsWith("complement")){

			coords_array = coords_string.split("\\.\\.");

		} else {

			coords_array = coords_string.replaceAll("complement\\(", "").replaceAll("\\)", "").split("\\.\\.");


		}

		res = new Location(Integer.valueOf(coords_array[0]), Integer.valueOf(coords_array[1]));


		return res;

	}


	public static class Location{

		int start;
		int stop;
		boolean forward;

		public Location(int start, int stop){
			this.start = start;
			this.stop = stop;

			this.forward = this.start > this.stop;

		}

		public int getStart(){
			return this.start;
		}

		public int getStop(){
			return this.stop;
		}

		public boolean isForward(){
			return this.forward;
		}

		public char getStrand(){
			if(forward){
				return '+';
			} else {
				return '-';
			}
		}

		@Override public int hashCode() {
			int hash = 17;
			hash = hash * 31 + start * 23;
			hash = hash * 31 + stop * 13;

			if(!this.forward){
				hash = hash*-1;
			}
			return hash;
		}

		@Override public boolean equals(Object other) {
			if (!(other instanceof Location)) {
				return false;
			}

			Location p = (Location) other;
			return ((this.start == p.start) && (this.stop == p.stop) && ((this.forward && p.forward) || (!this.forward && !p.forward)));
		}
	}

	private static class  GenBankEntry{

		private Location locus; 
		private String type; //gene, trna, whatever 
		private String gene_name;//
		private String name; //gene entrie
		private String locusTag; //locus_tag
		private String description; //product
		private String protein_id; //protein_id
		private String ec_number; // EC_number
		private String note; //e.g. note="metallo-beta-lactamase"
		private List<String> db_xref;
		private boolean pseudo = false; // /pseudo
		private String bound_moiety; // /bound_moiety="lysine"

		public GenBankEntry(Location locus){
			this.locus = locus;
			this.db_xref = new ArrayList<String>(10);
		}

		public void addType(String type){
			this.type = type;
		}

		public void addGeneName(String gene_name){
			this.gene_name = gene_name;
		}

		public void addName(String name){
			this.name = name;
		}

		public void addLocusTag(String locusTag){
			this.locusTag = locusTag;
		}

		public void addDescription(String description){
			this.description = description;
		}

		public void addProteinId(String protein_id){
			this.protein_id = protein_id;
		}

		public void addECnumber(String ec_number){
			this.ec_number = ec_number;
		}

		public void addNote(String note){
			this.note = note;
		}

		public void addDBxref(String db_xref){
			this.db_xref.add(db_xref);
		}

		public void setPseudo(){
			this.pseudo = true;
		}

		public void addBoundMoiety(String bound_moiety){
			this.bound_moiety = bound_moiety;
		}

		public String getName(){
			return this.name;
		}

		@Override
		public String toString(){
			return  this.gene_name + "  " +  this.type + " " + this.locusTag + " " + this.locus.getStart() + " " + this.locus.getStop();
		}

		public Gene toGene(String source,String origin, String genomeID){

			
			Gene g = new Gene(source,origin,this.getLocusTag(),this.getGeneName(),this.getType(), this.locus.getStart(),this.locus.getStop(),this.locus.getStrand(),genomeID,this.getDescription());
			
		
			return g;
		}

		private String getType() {
			if(this.type != null){
				return this.type;
			} else {
				return "";
			}
		}

		private String getLocusTag() {
			
			if(this.locusTag != null){
				return this.locusTag;
			} else {// if (this.type.equalsIgnoreCase("misc_feature")) {
				return this.type;
			}// else {
//				return "";
//			}
		}

		private String getDescription() {
			
			if(this.description != null){
				return this.description;
			} else {
				return "";
			}
		}

		private String getGeneName() {
			
			if(this.gene_name != null){
				return this.gene_name;
			} else {
				return "";
			}
		}

	}

	//for testing purpose
	public static void main(String[] args) {

		GenBankParser gbp = new GenBankParser();

		try {
			gbp.parseGenBankFile(args[0],"test");
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}


	}

}
