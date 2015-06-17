package methods.refinement;

import io.FASTAWriter;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.PrintStream;
import java.lang.ProcessBuilder.Redirect;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;

import main.Config;
import main.Initializer;
import main.Parameters;
import datastructure.Gene;
import datastructure.PanGenome;
import datastructure.SuperGene;
import datastructure.SuperGenomifiedGene;

public class BlastConnection {

	public static PrintStream out = System.out;
	private PanGenome panG;
	private List<SuperGene> dispensableGenome;
	private List<SuperGene> orphans;
	private HashMap<SuperGenomifiedGene, LinkedList<BlastHit>> adjacenceBlastHitMap;
	private static final String refinementDir = "Refinement/";
	private static final String dbFileName = "dispensableGenome.fasta";
	private static final String dbName = "dispensableGenomeDB";
	private static final String queryFile = "query.fasta";
	private static final String outputFile = "output.blast.txt";
	private static final String outputFileSuffix = ".blast.txt";
	private static final String representativeDBFileName = "representative_dispensableGenome.fasta";
	private static final String representativeQueryFile = "representative_query.fasta";
	private static final String representativeQueryFileName = "representative_query_";
	//TODO
	private String blast_path = Config.getString("blast");//"/home/hennig/Programme/ncbi-blast-2.2.29+/bin/";
	private LinkedList<SuperGenomifiedGene> queryList;

	public BlastConnection(PanGenome panG, boolean representative, boolean protein) throws Exception {
		out = Initializer.out;
		this.panG = panG;
		createDir();
		if(representative){
			runRepresentative(protein);
		} else {
			run();
		}
	}



	public HashMap<SuperGenomifiedGene, LinkedList<BlastHit>> getAdjacenceBlastHitMap() {
		return adjacenceBlastHitMap;
	}

	private void getDispensableGenome(){

		this.dispensableGenome = new LinkedList<SuperGene>();

		int core_size = this.panG.getGenomes().size();

		for(SuperGene sg : this.panG.getSuperGenes()){

			if(sg.getGenes().size() != core_size){

				this.dispensableGenome.add(sg);

			}
		}

	}


	public LinkedList<SuperGenomifiedGene> getQueryList(){
		return this.queryList;
	}

	private void getOrphans(){

		this.orphans = new LinkedList<SuperGene>();

		for(SuperGene sg : this.panG.getSuperGenes()){

			if(sg.getGenes().size() == 1){

				this.orphans.add(sg);

			} 
		}

	}

	public void runRepresentative(boolean protein) throws Exception{
		this.createRepresentativeBLASTDBFile(protein);
		this.createRepresentativeGroupQueryFile(protein);

		if(this.makeRepresentativeBLASTDB(protein) && this.blastRepresentativeGenesParallelized(protein)){
			//			out.println("BLAST Search on dispensable Genome done!");
			createAdjacenceBlastHitMap(protein);
		} else {
			out.println("Refinement Failed!");
		}
	}


	public void run() throws Exception{
		this.createBLASTDBFile();
		this.createQueryFile();

		if(this.makeBLASTDB() && this.blastGenes()){
			//			out.println("BLAST Search on dispensable Genome done!");
			createAdjacenceBlastHitMap(false);
		} else {
			out.println("Refinement Failed!");
		}
	}

	/**
	 * Method that create the file which will be used to create the BLAST database
	 * @throws Exception
	 */
	private void createBLASTDBFile() throws Exception{

		String curr_dir = Config.getOutputDirectory() + refinementDir;

		BufferedWriter bw = new BufferedWriter(new FileWriter(curr_dir + dbFileName));

		for(SuperGene sg : panG.getSuperGenes()){

			for(SuperGenomifiedGene ssg : sg.getGenes()) {


				String header = ssg.getId() + ":" + ssg.getGenomeID() + ":" + ssg.getPanId();
				String seq = panG.getGenomeMap().get(ssg.getGenomeID()).substring(ssg.getGeneStart()-1,ssg.getGeneEnd());

				if(ssg.getStrand() == '-'){

					seq = FASTAWriter.invertDNASeq(seq);

				}

				FASTAWriter.write(bw, header, seq); 

			}
		}

		bw.flush();
		bw.close();

	}




	/**
	 * Method that create the file which will be used to create the BLAST database
	 * @throws Exception
	 */
	private void createRepresentativeBLASTDBFile(boolean protein) throws Exception{

		if(dispensableGenome == null){
			getDispensableGenome();
		}

		String curr_dir = Config.getOutputDirectory() + refinementDir;

		BufferedWriter bw = new BufferedWriter(new FileWriter(curr_dir + representativeDBFileName));

		for(SuperGene sg : dispensableGenome){// panG.getSuperGenes()){

			SuperGenomifiedGene ssg = sg.getGenes().get(0);

			String header = ssg.getId() + ":" + ssg.getGenomeID() + ":" + ssg.getPanId();
			//	String seq = panG.getGenomeMap().get(ssg.getGenomeID()).substring(ssg.getGeneStart()-1,ssg.getGeneEnd());
			//
			//				
			//				
			//				if(ssg.getStrand() == '-'){
			//
			//					seq = FASTAWriter.invertDNASeq(seq);
			//
			//				} 

			String seq = "";

			if (protein){

				seq = sg.getRepresentativeProteinSeq();

			} else {

				seq = sg.getRepresentativeDNASeq();

			}

			if(seq.equals("")){
				continue;
			}
			FASTAWriter.write(bw, header, seq); 


		}

		bw.flush();
		bw.close();

	}


	private void createRepresentativeGroupQueryFile(boolean protein) throws Exception{

		if(dispensableGenome == null){
			getDispensableGenome();
		}

		String curr_dir = Config.getOutputDirectory() + refinementDir;

		BufferedWriter bw = new BufferedWriter(new FileWriter(curr_dir + representativeQueryFileName + "0.fasta"));

		int equalSize = dispensableGenome.size() / Parameters.threads;
		int iteration = 1;
		int file = 1;

//		System.out.println("Write " + equalSize + " sequences into each query file");
		for(SuperGene sg : dispensableGenome){
			//TODO change to protein seq
			SuperGenomifiedGene ssg = sg.getGenes().get(0);

			String header =ssg.getId() + ":" + ssg.getGenomeID() + ":" + ssg.getPanId();


			String seq = "";

			if (protein){

				seq = sg.getRepresentativeProteinSeq();

			} else {

				seq = sg.getRepresentativeDNASeq();

			}

			if(seq.equals("")){
				continue;
			}

			if(iteration % equalSize == 0 && file < Parameters.threads){

				bw.flush();
				bw.close();
				
				bw = new BufferedWriter(new FileWriter(curr_dir + representativeQueryFileName + file +".fasta"));
				
				file++;
		
				
			}

			FASTAWriter.write(bw, header, seq); 

			iteration++;

		}

		bw.flush();
		bw.close();

	}

	//	//old copy
	//	
	//	private void createRepresentativeGroupQueryFile(boolean protein) throws Exception{
	//		
	//		if(dispensableGenome == null){
	//			getDispensableGenome();
	//		}
	//
	//		String curr_dir = Config.getOutputDirectory() + refinementDir;
	//		
	//		BufferedWriter bw = new BufferedWriter(new FileWriter(curr_dir + representativeQueryFile));
	//
	//		int i = 1;
	//		
	//		for(SuperGene sg : dispensableGenome){
	//			//TODO change to protein seq
	//			SuperGenomifiedGene ssg = sg.getGenes().get(0);
	//			
	//			String header =ssg.getId() + ":" + ssg.getGenomeID() + ":" + ssg.getPanId();
	//		//	String seq = panG.getGenomeMap().get(ssg.getGenomeID()).substring(ssg.getGeneStart()-1,ssg.getGeneEnd());
	////
	////			if(ssg.getStrand() == '-'){
	////
	////				seq = FASTAWriter.invertDNASeq(seq);
	////
	////			}
	//
	//			String seq = "";
	//
	//			if (protein){
	//			
	//				 seq = sg.getRepresentativeProteinSeq();
	//				
	//			} else {
	//				
	//				 seq = sg.getRepresentativeDNASeq();
	//				
	//			}
	//			
	//			if(seq.equals("")){
	//				continue;
	//			}
	//			
	//			FASTAWriter.write(bw, header, seq); 
	//			
	//			
	//			
	//		}
	//		
	//		bw.flush();
	//		bw.close();
	//		
	//	}



	private void createQueryFile() throws Exception{

		if(orphans == null){
			getOrphans();
		}

		String curr_dir = Config.getOutputDirectory() + refinementDir;

		BufferedWriter bw = new BufferedWriter(new FileWriter(curr_dir + queryFile));

		for(SuperGene sg : orphans){

			//TODO Maybe only one representative of each group

			for(SuperGenomifiedGene ssg : sg.getGenes()) {


				String header =ssg.getId() + ":" + ssg.getGenomeID() + ":" + ssg.getPanId();
				String seq = panG.getGenomeMap().get(ssg.getGenomeID()).substring(ssg.getGeneStart()-1,ssg.getGeneEnd());

				if(ssg.getStrand() == '-'){

					seq = FASTAWriter.invertDNASeq(seq);

				}

				FASTAWriter.write(bw, header, seq); 

			}
		}

		bw.flush();
		bw.close();

	}



	public static void createDir(){

		String strDirect = Config.getOutputDirectory();

		// Create refinement directory
		File direct = new File(Config.getOutputDirectory() + refinementDir);
		boolean success = direct.mkdirs();
		if (success) {
			out.println("Directory: " + strDirect + " created");
		}



	}


	private boolean makeRepresentativeBLASTDB(boolean protein) throws Exception{

		//TODO change to protein seq

		String program = "./makeblastdb";
		String dbtype = "nucl";
		String parse = "-parse_seqids";

		String curr_dir = Config.getOutputDirectory() + refinementDir;
		ProcessBuilder builder;

		if(protein){
			builder = new ProcessBuilder(program, "-in", curr_dir + representativeDBFileName, "-out", curr_dir + dbName, "-dbtype", "prot", parse);
		} else {
			builder = new ProcessBuilder(program, "-in", curr_dir + representativeDBFileName, "-out", curr_dir + dbName, "-dbtype", dbtype, parse);	
		}


		//makeblastdb -in dbFileName -out dispensableBLASTDB -dbtype 'nucl' -parse_seqids

		//TODO Add Config entry

		builder.directory(new File(blast_path));


		File log = new File(curr_dir + "makeblastdb_log");
		builder.redirectErrorStream(true);
		builder.redirectOutput(Redirect.appendTo(log));



		Process process = builder.start();


		assert builder.redirectInput() == Redirect.PIPE;
		assert builder.redirectOutput().file() == log;
		assert process.getInputStream().read() == -1;

		if (process.waitFor() == 0) {

			return true;

		}else{

			out.println("Command makeblastdb failed!");
		}



		return false;

	}

	private boolean makeBLASTDB() throws Exception{

		String program = "./makeblastdb";
		String dbtype = "nucl";
		String parse = "-parse_seqids";

		String curr_dir = Config.getOutputDirectory() + refinementDir;

		ProcessBuilder builder = new ProcessBuilder(program, "-in", curr_dir + dbFileName, "-out", curr_dir + dbName, "-dbtype", dbtype, parse);
		//makeblastdb -in dbFileName -out dispensableBLASTDB -dbtype 'nucl' -parse_seqids

		//TODO Add Config entry

		builder.directory(new File(blast_path));


		File log = new File(curr_dir + "makeblastdb_log");
		builder.redirectErrorStream(true);
		builder.redirectOutput(Redirect.appendTo(log));



		Process process = builder.start();


		assert builder.redirectInput() == Redirect.PIPE;
		assert builder.redirectOutput().file() == log;
		assert process.getInputStream().read() == -1;

		if (process.waitFor() == 0) {

			return true;

		}else{

			out.println("Command makeblastdb failed!");
		}



		return false;

	}


	private boolean blastRepresentativeGenes(boolean protein) throws Exception{

		//TODO Re-factor and parallelize


		//TODO change to blastp
		String program = "./blastn";

		String curr_dir = Config.getOutputDirectory() + refinementDir;

		ProcessBuilder builder;

		if(protein){
			builder = new ProcessBuilder("./blastp", "-query", curr_dir + representativeQueryFile, "-out", curr_dir + outputFile, "-db", curr_dir + dbName, "-outfmt", "6");
		} else {
			builder = new ProcessBuilder(program, "-query", curr_dir + representativeQueryFile, "-out", curr_dir + outputFile, "-db", curr_dir + dbName, "-outfmt", "6");
		}


		//blastn -query queryFile -out output.blast.txt -db dispensableBLASTDB -outfmt 6


		//TODO Add Config entry

		builder.directory(new File(blast_path));



		File log = new File(curr_dir + "blastn_log");
		builder.redirectErrorStream(true);
		builder.redirectOutput(Redirect.appendTo(log));


		Process process = builder.start();


		assert builder.redirectInput() == Redirect.PIPE;
		assert builder.redirectOutput().file() == log;
		assert process.getInputStream().read() == -1;

		if (process.waitFor() == 0) {

			return true;

		}else{
			out.println("Blasting against the databank failed!");
		}



		return false;

	}


	private boolean blastRepresentativeGenesParallelized(boolean protein) throws Exception{




		MyRunnableBlast parallelBlast = new MyRunnableBlast(protein);

		Thread[] threadPool = new Thread[Math.min(Parameters.threads, this.dispensableGenome.size())];

		for (int j = 0; j < threadPool.length;j++){

			threadPool[j] = new Thread(parallelBlast);

			threadPool[j].start();


		}

		for (int j = 0; j < threadPool.length;j++){


			try {
				threadPool[j].join();
			} catch (InterruptedException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}

		}

		threadPool = null;

		String curr_dir = Config.getOutputDirectory() + refinementDir;


		File outp = new File(curr_dir + outputFile);

		
		
		
		if (outp.exists() || outp.createNewFile()){

		} else {

			out.println(outputFile + " could not be created!");
		}



		OutputStream outfilewriter = new FileOutputStream(outp);
		
		byte[] buf = new byte[1 << 20]; //loads 1 MB of the file
		for(int i = 0; i < Parameters.threads; i++){
			InputStream in = new FileInputStream(curr_dir + "output_" + i + outputFileSuffix);
			int b = 0;
			while ( (b = in.read(buf)) >= 0) {
				outfilewriter.write(buf, 0, b);
				outfilewriter.flush();
			}
		}
		
		outfilewriter.close();



		return true;

	}

	private class MyRunnableBlast implements Runnable {

		int threads;
		boolean protein;
		LinkedList<Integer> files;

		public MyRunnableBlast(boolean protein){

			this.threads = Parameters.threads;
			this.protein = protein;

			this.files = new LinkedList<Integer>();

			for(int i = 0; i < threads; i++){

				files.add(i);

			}


		}

		public void run(){


			int i;

			while(files.size() > 0 ){

				synchronized (files) {
					//get first gene from the list
					if(files.size() > 0){
						i = files.getFirst();
						files.removeFirst();
					} else {
						break;
					}
				}


				String program = "./blastn";

				String curr_dir = Config.getOutputDirectory() + refinementDir;

				ProcessBuilder builder;

				if(protein){
					builder = new ProcessBuilder("./blastp", "-query", curr_dir + representativeQueryFileName + i +".fasta", "-out", curr_dir + "output_" + i + outputFileSuffix, "-db", curr_dir + dbName, "-outfmt", "6");
				} else {
					builder = new ProcessBuilder(program, "-query", curr_dir + representativeQueryFileName + i +".fasta", "-out", curr_dir + "output_" + i + outputFileSuffix, "-db", curr_dir + dbName, "-outfmt", "6");
				}


				//blastn -query queryFile -out output.blast.txt -db dispensableBLASTDB -outfmt 6


				//TODO Add Config entry

				builder.directory(new File(blast_path));



				File log = new File(curr_dir + "blastn_log_" + i + ".txt");
				builder.redirectErrorStream(true);
				builder.redirectOutput(Redirect.appendTo(log));


				Process process;
				try {
					process = builder.start();



					assert builder.redirectInput() == Redirect.PIPE;
					assert builder.redirectOutput().file() == log;
					assert process.getInputStream().read() == -1;

					if (process.waitFor() == 0) {



					}else{
						out.println("Blasting against the databank failed!");
					}


				} catch (IOException | InterruptedException e) {
					// TODO Auto-generated catch block
					e.printStackTrace();
				}

			}
		}


	}









	private boolean blastGenes() throws Exception{

		String program = "./blastn";

		String curr_dir = Config.getOutputDirectory() + refinementDir;

		ProcessBuilder builder = new ProcessBuilder(program, "-query", curr_dir + queryFile, "-out", curr_dir + outputFile, "-db", curr_dir + dbName, "-outfmt", "6");
		//blastn -query queryFile -out output.blast.txt -db dispensableBLASTDB -outfmt 6


		//TODO Add Config entry

		builder.directory(new File(blast_path));



		File log = new File(curr_dir + "blastn_log");
		builder.redirectErrorStream(true);
		builder.redirectOutput(Redirect.appendTo(log));


		Process process = builder.start();


		assert builder.redirectInput() == Redirect.PIPE;
		assert builder.redirectOutput().file() == log;
		assert process.getInputStream().read() == -1;

		if (process.waitFor() == 0) {

			return true;

		}else{
			out.println("Blasting against the databank failed!");
		}



		return false;

	}



	private void createAdjacenceBlastHitMap(boolean protein) throws Exception{

		this.adjacenceBlastHitMap =  new HashMap<SuperGenomifiedGene, LinkedList<BlastHit>>();
		this.queryList = new LinkedList<SuperGenomifiedGene>();

		BufferedReader br = new BufferedReader(new FileReader(Config.getOutputDirectory() + refinementDir + outputFile));

		String line = "";

		while((line = br.readLine()) != null){

			String[] tmp_line = line.split("\t");

			SuperGenomifiedGene query = getGene(tmp_line[0]);

			SuperGenomifiedGene hit = getGene(tmp_line[1]);

			if(this.adjacenceBlastHitMap.containsKey(query)){

				this.adjacenceBlastHitMap.get(query).add(new BlastHit(hit, tmp_line, protein));

			} else {

				LinkedList<BlastHit> hit_list = new LinkedList<BlastHit>();
				hit_list.add(new BlastHit(hit, tmp_line, protein));

				this.adjacenceBlastHitMap.put(query, hit_list);
				this.queryList.add(query);
			}


		}


		br.close();

	}

	private SuperGenomifiedGene getGene(String gene){

		String[] tmp_attr = gene.split(":");

		String gene_id = tmp_attr[0];
		String genome_id = tmp_attr[1];
		String panId = tmp_attr[2];

		SuperGenomifiedGene res =  this.panG.getSuperGeneMap().get(panId).getGene(genome_id);

		if(res.getId().equals(gene_id)){
			return res;
		} else {

			out.println("Wrong GeneID!");
			return null;
		}

	}

}
