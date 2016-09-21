package io;



import io.xmfaExport.XMFACore;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintStream;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

import supergenome.SuperGenome;
import main.Config;
import main.Initializer;
import datastructure.Gene;
import datastructure.Genome;
import datastructure.PanGenome;
import datastructure.SuperGene;
import datastructure.SuperGenomifiedGene;

public class PanGenomeOutput {

	private static PrintStream out;
	private String outputDirectory;
	private final String filenameMap = "PanGenomeMap.txt";
	private final String filenameReducedMap = "SmallPanGenomeMap.txt";
	private final String filenameStatistic = "PanGenomeStatistics.txt";
	private final String filenamePatternHeatMap = "PatternHeatMap.txt";
	private final String filenameSmallPatternHeatMap = "SmallPatternHeatMap.txt";
	private final String filenameAbsence_presence_matrix = "absence_presence_matrix.txt";
	private final String filenameGeneToPanId = "gene_with_PanId.txt";
	private final String subdirPanGenome = "PanGenome/";
	private final String subdirGFFs = "UpdatedGFFs/";
	private final String filenameConsensusFasta = "ConsensusGenome.fna";
	private PanGenome panGenome;



	public PanGenomeOutput(String outputDirectory, PanGenome panGenome) {

		out = Initializer.out;
		this.outputDirectory = outputDirectory;
		this.panGenome = panGenome;


	}

	public void writeAll() throws Exception{

		this.createDirectoryPanGenome();
		this.panGenome.sortGroups();



		this.writeBothPanGenomeMap();
//		this.writePanGenomeMap();


//		this.writeReducedPanGenomeMap();


		this.writePanGenomeStatistic();

		this.writeAbsencePresenceMatrix();


		this.writeSmallPatternHeatmap();
		//		this.writePatternHeatmap();

		this.writeGeneWithPanId();
		//this.writeConsensusGenome();


		//move this maybe to another section
		//XMFACore xmfac = new XMFACore(this.panGenome);
		//xmfac.exportGenomeXMFA(Config.getOutputDirectory());


		this.createDirectoryUpdatedGFFs();
		this.writeUpdatedAnnotations();

		this.writeConsensusGenome();
		
		out.println("done");

	}


	public void writeBothPanGenomeMap() throws IOException{
		BufferedWriter bw = new BufferedWriter(new FileWriter(outputDirectory + subdirPanGenome + filenameMap));

		String idString = "";
		
		BufferedWriter bw1 = new BufferedWriter(new FileWriter(outputDirectory + subdirPanGenome + filenameReducedMap));

		StringBuilder sb_id = new StringBuilder();


		


		for(int i =1; i<=this.panGenome.getGenomes().size(); i++){

			String genomeId = Config.getString("outputPrefix_"+this.panGenome.getGenomes().get(String.valueOf(i)).getGenomeID()).replace(".fna", "");

			idString	=	idString +	"id:"+ genomeId+"\t"+
					"start:"+genomeId+"\t"+
					"end:"+genomeId+"\t"+
					"length:"+genomeId+"\t"+
					"strand:"+genomeId+"\t"+
					"gene symbol:"+genomeId+"\t" +
					"gene description:"+genomeId+"\t";
			
			sb_id.append("id:");
			sb_id.append(genomeId);
			sb_id.append("\t");

		}

		//header
		//	bw.write("start"+"\t"+"stop"+"\t"+"strand"+"\t"+"PanId"+"\t"+"name"+"\t"+"group size"+"\t"+idString+"operon"+"\t"+"consensus description"+ "\t" + "consensus info" + "\n");


		StringBuilder sb = new StringBuilder();

		String tab = "\t";

		sb.append("start");
		sb.append(tab);
		sb.append("stop");
		sb.append(tab);
		sb.append("strand");
		sb.append(tab);
		sb.append("PanId");
		sb.append(tab);
		sb.append("name");
		sb.append(tab);
		sb.append("group size");
		sb.append(tab);
		sb.append(idString);
		//sb.append(tab);  KEINEN TAB HIER VERWENDEN!
		sb.append("operon");
		sb.append(tab);
		sb.append("consensus description");
		sb.append(tab);
		sb.append("consensus info");
		sb.append("\n");

		//		bw.write(sb.toString());

		
		StringBuilder sb1 = new StringBuilder();


		sb1.append("start");
		sb1.append(tab);
		sb1.append("stop");
		sb1.append(tab);
		sb1.append("strand");
		sb1.append(tab);
		sb1.append("PanId");
		sb1.append(tab);
		sb1.append("group size");
		sb1.append(tab);
		sb1.append(sb_id.toString());
		//sb.append(tab);  KEINEN TAB HIER VERWENDEN!
		sb1.append("operon");
		sb1.append(tab);
		sb1.append("consensus description");
		sb1.append(tab);
		sb1.append("consensus info");
		sb1.append("\n");
		
		
		
		for(SuperGene sg : this.panGenome.getSuperGenes()){

			//	bw.write(sg.toString(this.panGenome));//this.panGenome.getGenomes().size(),this.panGenome.getSuperG(), this.panG));
			sb.append(sg.toString(this.panGenome));
			sb1.append(sg.toReducedString(this.panGenome));
		}

		//		bw.write(this.panGenome.writeSuperGenes());

		bw.write(sb.toString());
		bw1.write(sb1.toString());

		
		bw.flush();
		bw.close();

		bw1.flush();
		bw1.close();
		
		out.println("\tPanGenome Map...");
		out.println("\tSmall PanGenome Map...");
	}
	

	public void writePanGenomeMap() throws IOException{


		BufferedWriter bw = new BufferedWriter(new FileWriter(outputDirectory + subdirPanGenome + filenameMap));

		String idString = "";


		for(int i =1; i<=this.panGenome.getGenomes().size(); i++){

			String genomeId = Config.getString("outputPrefix_"+this.panGenome.getGenomes().get(String.valueOf(i)).getGenomeID()).replace(".fna", "");

			idString	=	idString +	"id:"+ genomeId+"\t"+
					"start:"+genomeId+"\t"+
					"end:"+genomeId+"\t"+
					"length:"+genomeId+"\t"+
					"strand:"+genomeId+"\t"+
					"gene symbol:"+genomeId+"\t" +
					"gene description:"+genomeId+"\t";

		}

		//header
		//	bw.write("start"+"\t"+"stop"+"\t"+"strand"+"\t"+"PanId"+"\t"+"name"+"\t"+"group size"+"\t"+idString+"operon"+"\t"+"consensus description"+ "\t" + "consensus info" + "\n");


		StringBuilder sb = new StringBuilder();

		String tab = "\t";

		sb.append("start");
		sb.append(tab);
		sb.append("stop");
		sb.append(tab);
		sb.append("strand");
		sb.append(tab);
		sb.append("PanId");
		sb.append(tab);
		sb.append("name");
		sb.append(tab);
		sb.append("group size");
		sb.append(tab);
		sb.append(idString);
		//sb.append(tab);  KEINEN TAB HIER VERWENDEN!
		sb.append("operon");
		sb.append(tab);
		sb.append("consensus description");
		sb.append(tab);
		sb.append("consensus info");
		sb.append("\n");

		//		bw.write(sb.toString());

		for(SuperGene sg : this.panGenome.getSuperGenes()){

			//	bw.write(sg.toString(this.panGenome));//this.panGenome.getGenomes().size(),this.panGenome.getSuperG(), this.panG));
			sb.append(sg.toString(this.panGenome));
			
		}

		//		bw.write(this.panGenome.writeSuperGenes());

		bw.write(sb.toString());

		bw.flush();
		bw.close();

		out.println("\tPanGenome Map...");

	}

	public void writeReducedPanGenomeMap() throws IOException{


		BufferedWriter bw = new BufferedWriter(new FileWriter(outputDirectory + subdirPanGenome + filenameReducedMap));

		StringBuilder sb_id = new StringBuilder();

		//		String idString = "";


		for(int i =1; i<=this.panGenome.getGenomes().size(); i++){

			String genomeId = Config.getString("outputPrefix_"+this.panGenome.getGenomes().get(String.valueOf(i)).getGenomeID()).replace(".fna", "");

			//			idString	=	idString +	"id:"+ genomeId+"\t";
			sb_id.append("id:");
			sb_id.append(genomeId);
			sb_id.append("\t");
		}

		//header
		//	bw.write("start"+"\t"+"stop"+"\t"+"strand"+"\t"+"PanId"+"\t"+"name"+"\t"+"group size"+"\t"+idString+"operon"+"\t"+"consensus description"+ "\t" + "consensus info" + "\n");


		StringBuilder sb = new StringBuilder();

		String tab = "\t";

		sb.append("start");
		sb.append(tab);
		sb.append("stop");
		sb.append(tab);
		sb.append("strand");
		sb.append(tab);
		sb.append("PanId");
		sb.append(tab);
		sb.append("group size");
		sb.append(tab);
		sb.append(sb_id.toString());
		//sb.append(tab);  KEINEN TAB HIER VERWENDEN!
		sb.append("operon");
		sb.append(tab);
		sb.append("consensus description");
		sb.append(tab);
		sb.append("consensus info");
		sb.append("\n");

		//		bw.write(sb.toString());

		for(SuperGene sg : this.panGenome.getSuperGenes()){

			//			bw.write(sg.toReducedString(this.panGenome));//this.panGenome.getGenomes().size(),this.panGenome.getSuperG(), this.panG));
			sb.append(sg.toReducedString(this.panGenome));
		}

		//		bw.write(this.panGenome.writeSuperGenes());
		bw.write(sb.toString());
		bw.flush();
		bw.close();

		out.println("\tSmall PanGenome Map...");

	}

	/**
	 * Writes basic statistics like:
	 * -number of genomes
	 * -number of panIds
	 * -smallest number of genes
	 * -biggest number of genes
	 * -average number of genes
	 * -smallest number of orphans
	 * -biggest number of orphans
	 * -average number of orphans
	 * -size of the coregenome
	 * -number of blocks
	 * @param filename
	 * @param annotationMap
	 * @param patternHeatMap
	 * @param allOrthologs
	 * @param geneblocks
	 * @throws IOException
	 */
	public void writePanGenomeStatistic() throws IOException{

		BufferedWriter bw = new BufferedWriter(new FileWriter(outputDirectory + subdirPanGenome + filenameStatistic));

		bw.write("Overview\n");
		bw.write("================\n\n");


		bw.write("Number of genomes:"+"\t"+this.panGenome.getGenomes().size()+"\n");
		bw.write("Number of PandIds:"+ "\t" +this.panGenome.getSuperGenes().size()+"\n");
		double averageNumberOfGenes = 0;
		int minNumberofGenes = Integer.MAX_VALUE;
		int maxNumberofGenes = Integer.MIN_VALUE;
		for(Genome g: this.panGenome.getGenomes().values()){
			int size = g.getGenes().size();
			averageNumberOfGenes+=size;
			if(size<minNumberofGenes){
				minNumberofGenes = size;
			}
			if(size> maxNumberofGenes){
				maxNumberofGenes = size;
			}
		}
		averageNumberOfGenes= averageNumberOfGenes/this.panGenome.getGenomes().size();
		bw.write("Smallest number of genes:"+"\t"+minNumberofGenes+"\n");
		bw.write("Biggest number of genes:"+"\t"+maxNumberofGenes+"\n");
		bw.write("The average number of genes:"+"\t"+averageNumberOfGenes+"\n");

		int minOrphans = Integer.MAX_VALUE;
		int maxOrphans = Integer.MIN_VALUE;
		double averageOrphans = 0 ;

		int[] orphanCount = new int[this.panGenome.getGenomes().size()];
		int coreGenes = 0;
		for(SuperGene sg : this.panGenome.getSuperGenes()){

			if(sg.size() == 1){

				averageOrphans+=1;
				orphanCount[Integer.valueOf(sg.getGenes().get(0).getGenomeID()) -1] += 1; 

			} else if ( sg.size() == this.panGenome.getGenomes().size()){

				coreGenes += 1;
			}
		}

		averageOrphans=averageOrphans/this.panGenome.getGenomes().size();

		for(int i = 0; i < orphanCount.length; i++){

			if(maxOrphans < orphanCount[i]){

				maxOrphans = orphanCount[i];

			}

			if(minOrphans > orphanCount[i]){

				minOrphans = orphanCount[i];

			}

		}


		bw.write("Smallest number of orphans:"+"\t"+minOrphans+"\n");
		bw.write("Biggest number of orphans:"+"\t"+maxOrphans+"\n");
		bw.write("Average number of orphans:"+"\t"+averageOrphans+"\n");

		// The pattern with all genomes equals the coregenome
		bw.write("Size of the coregenome:"+"\t"+coreGenes+ "\n\n");


		bw.write("Genome statistic\n");
		bw.write("================\n\n");

		bw.write("Genome" + "\tGenes" + "\tSize" + "\tOrphans\n");

		for(int i = 1; i <= this.panGenome.getGenomes().size(); i++){
			Genome g = this.panGenome.getGenomes().get(String.valueOf(i));
			bw.write(g.getFileID() + "\t" + g.getGenes().size() + "\t" + g.getSequence().length() + "\t" + orphanCount[i -1] + "\n");
		}
		bw.flush();
		bw.close();

		out.println("\tPanGenome Statistics...");

	}

	public void writeAbsencePresenceMatrix() throws IOException{

		BufferedWriter bw = new BufferedWriter(new FileWriter(outputDirectory + subdirPanGenome + filenameAbsence_presence_matrix));

		//		bw.write("PanId\t");

		StringBuilder sb = new StringBuilder();

		sb.append("PanId\t");

		for(int i = 1; i <= this.panGenome.getGenomes().size(); i++){
			Genome g = this.panGenome.getGenomes().get(String.valueOf(i));

			if(i != this.panGenome.getGenomes().size()){
				//				bw.write(g.getFileID() + "\t");
				sb.append(g.getFileID() + "\t");
			} else {
				//				bw.write(g.getFileID() + "\n");
				sb.append(g.getFileID() + "\n");
			}
		}

		LinkedList<String> ordering = new LinkedList<String>();

		for(int i = 1; i <= this.panGenome.getGenomes().size(); i++){
			ordering.addLast(String.valueOf(i));
		}

		for(SuperGene sg : this.panGenome.getSuperGenes()){

			//			bw.write(sg.getPanId() + "\t");
			sb.append(sg.getPanId() + "\t");

			for(int i = 0 ; i< ordering.size(); i++){

				String s = ordering.get(i);

				if(sg.getGenomeIDs().contains(s) && i == ordering.size()-1){

					//					bw.write("1\n");
					sb.append("1\n");

				} else if (sg.getGenomeIDs().contains(s) && i != ordering.size() -1){

					//					bw.write("1\t");
					sb.append("1\t");

				}else if (!sg.getGenomeIDs().contains(s) && i == ordering.size() -1){

					//					bw.write("0\n");
					sb.append("0\n");
				} else {//(!sg.getGenomeIDs().contains(s) && i != ordering.size() -1){

					//					bw.write("0\t");
					sb.append("0\t");
				}


			}



		}

		bw.write(sb.toString());
		bw.flush();
		bw.close();

		out.println("\tAbsence Presence Matrix...");
	}

	public void writeGeneWithPanId() throws IOException{

		BufferedWriter bw = new BufferedWriter(new FileWriter(outputDirectory + subdirPanGenome + filenameGeneToPanId));

		StringBuilder sb = new StringBuilder();
		sb.append("Gene\t" + "PanId\n");
		//		bw.write("Gene\t" + "PanId\n");

		//		for(int i = 1; i <= this.panGenome.getGenomes().size(); i++){

		for(SuperGene sg : this.panGenome.getSuperGenes()){

			for(Gene gene : sg.getGenes()){

				//				Gene gene = sg.getGene(String.valueOf(i));


				sb.append(gene.getId());
				sb.append("\t");
				sb.append(sg.getPanId());
				sb.append("\n");
				//					bw.write(gene.getId() + "\t" + sg.getPanId() + "\n");

			}


		}
		bw.write(sb.toString());
		bw.flush();
		bw.close();

		out.println("\tGene with PanId...");

	}

	public void writeSmallPatternHeatmap() throws IOException{
		BufferedWriter bw2 = new BufferedWriter(new FileWriter(outputDirectory + subdirPanGenome + filenameSmallPatternHeatMap));

		StringBuilder sb = new StringBuilder();
		sb.append("GroupSize\tOccurences\n");
		//		bw2.write("GroupSize\tOccurences\n");

		int[] counts = new int[this.panGenome.getGenomes().size()];

		for(SuperGene sg : this.panGenome.getSuperGenes()){

			counts[sg.size() -1 ] += 1; 

		}

		for(int i = 0; i < counts.length; i++){
			sb.append(i+1);
			sb.append("\t");
			sb.append(counts[i]);
			sb.append("\n");
			//			bw2.write((i+1) + "\t" +counts[i] +"\n");

		}

		bw2.write(sb.toString());
		bw2.flush();
		bw2.close();

		out.println("\tSmallPattern Heatmap...");
	}

	public void writePatternHeatmap() throws IOException{

		BufferedWriter bw = new BufferedWriter(new FileWriter(outputDirectory + subdirPanGenome + filenamePatternHeatMap));
		BufferedWriter bw2 = new BufferedWriter(new FileWriter(outputDirectory + subdirPanGenome + filenameSmallPatternHeatMap));

		StringBuilder sb = new StringBuilder();
		StringBuilder sb2 = new StringBuilder();

		int[] occurrences = new int[(int) Math.pow(2, this.panGenome.getGenomes().size()) + 1];

		LinkedList<String> ordering = new LinkedList<String>();

		sb.append("GroupSize\t");
		sb2.append("GroupSize\t");
		//		bw.write("GroupSize\t");
		//		bw2.write("GroupSize\t");


		for(int i = 1; i <= this.panGenome.getGenomes().size(); i++){
			Genome g = this.panGenome.getGenomes().get(String.valueOf(i));
			sb.append(g.getFileID());
			sb.append("\t");
			//			bw.write(g.getFileID() + "\t");
		}

		sb.append("Occurences\n");
		sb2.append("Occurences\n");
		//		bw.write("Occurences"+"\n");
		//		bw2.write("Occurences"+"\n");

		for(int i = 1; i <= this.panGenome.getGenomes().size(); i++){
			ordering.addLast(String.valueOf(i));
		}

		for(SuperGene sg : this.panGenome.getSuperGenes()){

			int[] factors = sg.getPattern(ordering);

			int index_in_occ = 0;

			for(int j = 0; j < ordering.size(); j++){

				if(factors[j] != 0){
					index_in_occ += (int) Math.pow(2, j);
				}
			}

			occurrences[index_in_occ] += 1; 
		}

		int maxLength = Integer.toBinaryString((int) Math.pow(2, this.panGenome.getGenomes().size())).length();



		for(int i = 1; i <= this.panGenome.getGenomes().size(); i++){

			int smallPattern = 0;

			for(int j = (int) Math.pow(2, this.panGenome.getGenomes().size())-1 ; j >= 1; j--){

				char[] temp = Integer.toBinaryString(j).toCharArray();
				temp = invert(temp);

				char[] binary = new char[maxLength];


				if(temp.length < maxLength){


					for(int k = 0; k< temp.length; k++){

						binary[k] = temp[k];

					}

					for(int k = temp.length; k < maxLength ; k++){

						binary[k] = '0';

					}


				} else {

					binary = temp;

				}

				if(numberOfCounts(binary) == i){

					sb.append(i);
					sb.append("\t");
					//					bw.write(i + "\t");

					for(int m = 0; m <  binary.length - 1 ; m++){
						sb.append(binary[m]);
						sb.append("\t");
						//						bw.write(binary[m] + "\t");

					}
					sb.append(occurrences[j]);
					sb.append("\n");
					//					bw.write(occurrences[j] + "\n");
					smallPattern += occurrences[j];
				}
			}

			sb2.append(i);
			sb2.append("\t");
			sb2.append(smallPattern);
			sb2.append("\n");
			//			bw2.write(i + "\t" + smallPattern + "\n");

		}
		bw.write(sb.toString());
		bw2.write(sb2.toString());
		bw.flush();
		bw.close();
		bw2.flush();
		bw2.close();

		out.println("\tPattern Heatmap...");
		out.println("\tSmallPattern Heatmap...");
	}

	public int numberOfCounts(char[] ca){

		int result = 0;

		for(char c : ca){

			if(c == '1'){
				result += 1;
			}

		}

		return result;

	}

	public char[] invert(char[] ca){

		char[] result = new char[ca.length];

		for(int i =0 ; i<ca.length ; i++){

			result[ca.length -i -1] = ca[i];

		}


		return result;

	}


	/**
	 * Writes the updated annotationmap and superannotationmap TODO(updated not implemented yet).
	 * Creates a folder "updatedGFFs in the outputdirectionary.
	 * @throws IOException
	 * @throws InterruptedException 
	 */
	public void writeUpdatedAnnotations() throws IOException, InterruptedException{

		String filename = outputDirectory + subdirGFFs;

		for(List<Gene> genes: this.panGenome.getAnnotationMap().values()){
			if(genes.size()!=0){
				GFFio.writeGFF(genes, filename + genes.get(0).getOrigin()+".updated.gff");
			}
		}

		Map<String, List<SuperGenomifiedGene>> superAnnotationMap = this.panGenome.createSuperAnnotationMap(true, true);

		for(List<SuperGenomifiedGene> genes: superAnnotationMap.values()){
			if(genes.size()!=0){
				GFFio.writeGFF(genes, filename +genes.get(0).getOrigin()+".super.updated.gff");
			}
		}
	}


	public void createDirectoryPanGenome() throws IOException{

		// Create orthologs directory
		File direct = new File(outputDirectory + subdirPanGenome);
		boolean success = direct.mkdirs();
		if (success) {
			out.println("Directory: " + subdirPanGenome + " created");

		}
	}

	public void createDirectoryUpdatedGFFs() throws IOException{


		// Create gff annotation directory
		File direct = new File(outputDirectory + subdirGFFs);
		boolean success = direct.mkdirs();
		if (success) {
			out.println("Directory: " + subdirGFFs + " created");

		}
	}

	public void writeConsensusGenome() throws Exception{

	Map<String, int[]> allFromSuper = panGenome.getSuperG().getAllFromSuperG();

		int lengthSuperG = allFromSuper.values().iterator().next().length;
		char[] consensusSequence = new char[lengthSuperG];


		for(int i = 1; i<lengthSuperG; i++){

			int[] freq = new int[5]; //A = int[0], T = int[1], C = int[2], G = int[3], undefined = int[4]

			for(String genomeID : this.panGenome.getGenomes().keySet()){


				int pos = allFromSuper.get(genomeID)[i];

				if(pos != 0){

					char c = this.panGenome.getGenomes().get(genomeID).getSequence().charAt(Math.abs(pos)-1);
					if(pos > 0) {

						if (c == 'A'){
							freq[0] = freq[0] + 1;
						} else if (c == 'T'){
							freq[1] = freq[1] + 1;
						} else if (c == 'C'){
							freq[2] = freq[2] + 1;
						} else if (c == 'G'){
							freq[3] = freq[3] + 1;
						} else {
							freq[4] = freq[4] + 1;
						}

					} else {

						if (c == 'A'){
							freq[1] = freq[1] + 1;
						} else if (c == 'T'){
							freq[0] = freq[0] + 1;
						} else if (c == 'C'){
							freq[3] = freq[3] + 1;
						} else if (c == 'G'){
							freq[2] = freq[2] + 1;
						} else {
							freq[4] = freq[4] + 1;
						}
					}
				}

			}


			int max_index = -1;
			int max = -1;

			for(int j = 0; j < freq.length; j++){

				if(freq[j] > max){
					max = freq[j];
					max_index = j;
				}


			}

			if (max_index == 0){
				consensusSequence[i] = 'A';
			} else if (max_index == 1){
				consensusSequence[i] = 'T';
			} else if (max_index == 2){
				consensusSequence[i] = 'C';
			} else if (max_index == 3){
				consensusSequence[i] = 'G';
			} else {
				consensusSequence[i] = 'N';
			}

		}

		BufferedWriter bw = new BufferedWriter(new FileWriter(outputDirectory + subdirPanGenome + filenameConsensusFasta));

		int charsInLine;

		bw.write(">consensusGenome");
		bw.newLine();

		charsInLine=0;
		for(int i=1; i<consensusSequence.length;i++)
		{
			bw.write( consensusSequence[i]);
			charsInLine++;

			if(charsInLine==70)
			{
				bw.newLine();
				charsInLine=0;
			}
		}
		if(charsInLine!=0)
		{
			bw.newLine();
		}

		bw.flush();
		bw.close();

		out.println("\tConsensus Genome...");

	}

}
