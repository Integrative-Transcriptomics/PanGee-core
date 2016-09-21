package main;

import gui.Mainwin;
import io.ExportPanGee;
import io.FrequencyMatrixOutput;
import io.ImportPanGee;
import io.PanGenomeOutput;
import io.xmfaExport.IXMFAExporter;
import io.xmfaExport.XMFACore;
import io.xmfaExport.XMFADispensable;

import java.io.File;
import java.io.PrintStream;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

import methods.MergeSuperGenomes;
import methods.refinement.BlastBasedRefinement;
import methods.refinement.BlastConnection;
import datastructure.Genome;
import datastructure.PanGenome;
import datastructure.SuperGene;
import supergenome.SuperGenome;
import supergenome.XmfaBlock;
import supergenome.XmfaParser;

public class Initializer {

	public static PrintStream out = null;
	public static String PanGeeInfo = "PanGee v0.1.1 beta  --  built 2016/01/26  --  http://it.inf.uni-tuebingen.de\n\n"; 


	public static void main(String[] args) throws Exception {

		if(args.length!= 0){

			Config.readConfigFile(args[0]);

			Initializer init = new Initializer();

			//out = System.out;
			if(out == null){

				out = System.out;

			}

			out.println(PanGeeInfo);

			init.run();

		} else {

			Mainwin.main(args);

		}

	}

	public static void runFromGUI(Map<String,String> config) throws Exception{


		Config.setConfig(config);
		Initializer init = new Initializer();
		init.setOutputStream(GUIHandler.out);
		init.run();


	}


	public void setOutputStream(PrintStream outstream){

		out = outstream;

	}

	public void run() throws Exception{


		createDirectory();

		long timeStart = System.currentTimeMillis();

		PanGenome panG = buildPanG(Config.getOutputDirectory());

		PanGenomeOutput pgo;





		if(annotationNeeded(panG)) {

			out.println("Start annotating Genomes");

			panG.annotateGenomes();

			out.println("Transfering the annotation is finished!");

		} else if(Config.overlappingSuperGenesAvailable()){

			panG = loadingSnapshot(Config.getOverlappingSnapShot(), panG);


		}else {

			panG.findOverlappingOrthologs();
			pgo = new PanGenomeOutput(Config.getOutputDirectory(),panG);
			pgo.writeAll();

			out.println("All output was written to " + Config.getOutputDirectory());
		}


		if(Config.saveFrequency()){

			//		if(true){
			XMFADispensable xmfaGenes = new XMFADispensable(panG);
			//			xmfaGenes.exportDispensableGenesMultiFasta(Config.getOutputDirectory());
			//			xmfaGenes.exportDispensableGenesMultiFastaWithoutCore(Config.getOutputDirectory());
			xmfaGenes.exportXMFAasMultiFasta(Config.getOutputDirectory());

			//			XMFACore xmfaCore = new XMFACore(panG);
			//			xmfaCore.exportGeneXMFA(Config.getOutputDirectory());
			//			xmfaCore.exportGenomeXMFA(Config.getOutputDirectory());
			//
			//			panG.writeFrequencyMatrices();
		}
		//		savingSnapshot(Config.getOutputDirectory(), panG);

		if (Config.performingRefinement()){

			refine(Config.getOutputDirectory(),  panG);

		}

		long timeStop = System.currentTimeMillis();

		int sec = (int) (timeStop - timeStart)/1000;

		int hrs = sec/3600;

		int min = (sec%3600)/60;

		sec = (sec%3600)%60;

		out.println("Time needed: " + hrs + "h" + min + "m" + sec + "s");

		out.println("Thank you for using PanGee!");

	}

	public void run2() throws Exception{


		createDirectory();

		long timeStart = System.currentTimeMillis();

		PanGenome panG = buildPanG(Config.getOutputDirectory());

		PanGenomeOutput pgo;



		//manual merging procedure for supergenomes
		//		if(true){
		//		
		//			
		//			
		//			
		//			
		//			String[] ids = new String[3];
		//
		//			for(int id = 1 ; id <= ids.length; id++){
		//
		//				ids[id-1] =String.valueOf(id);
		//
		//			}
		//
		//
		//			//read alignment
		//			SuperGenome superG_SG1;
		//			out.println("Reading alignment...");
		//			List<XmfaBlock> alignmentBlocks = XmfaParser.parseXmfa("/share/references/organism/prokaryotes/S_aureus_refSeq/alignments/alignment1_3strains.xmfa");
		//
		//
		//			//SuperGenome
		//			out.println("Building SuperGenome...");
		//			superG_SG1 = new SuperGenome(alignmentBlocks, ids);
		//			
		//			
		//			ids = new String[4];
		//
		//			for(int id = 1 ; id <= ids.length; id++){
		//
		//				ids[id-1] =String.valueOf(id);
		//
		//			}
		//
		//
		//			//read alignment
		//			SuperGenome superG_SG2;
		//			out.println("Reading alignment...");
		//			alignmentBlocks = XmfaParser.parseXmfa("/share/references/organism/prokaryotes/S_aureus_refSeq/alignments/alignment2_4strains.xmfa");
		//
		//
		//			//SuperGenome
		//			out.println("Building SuperGenome...");
		//			superG_SG2 = new SuperGenome(alignmentBlocks, ids);
		//
		//			
		//			
		//			
		//			//get IDs
		//			ids = new String[2];
		//
		//			for(int id = 1 ; id <= ids.length; id++){
		//
		//				ids[id-1] =String.valueOf(id);
		//
		//			}
		//
		//
		//			//read alignment
		//			SuperGenome superG_PSG;
		//			out.println("Reading alignment...");
		//			alignmentBlocks = XmfaParser.parseXmfa("/share/home/hennig/PanGee_Results/consensus_alignment.xmfa");
		//
		//
		//			//SuperGenome
		//			out.println("Building SuperGenome...");
		//			superG_PSG = new SuperGenome(alignmentBlocks, ids);
		//			
		//
		//
		//
		//			//SuperGenome superG = buildSuperG();
		//
		//			SuperGenome superG = MergeSuperGenomes.mergeSG(superG_SG1, superG_SG2, superG_PSG);
		//			
		//			
		//			List<Genome> genomes = new LinkedList<Genome>();
		//
		//
		//			genomes.add(buildGenome("1", "/share/references/organism/prokaryotes/S_aureus_refSeq/NC_002745.fna", "/share/references/organism/prokaryotes/S_aureus_refSeq/NC_002745.gff"));
		//			genomes.add(buildGenome("2", "/share/references/organism/prokaryotes/S_aureus_refSeq/NC_002758.fna", "/share/references/organism/prokaryotes/S_aureus_refSeq/NC_002758.gff"));
		//			genomes.add(buildGenome("3", "/share/references/organism/prokaryotes/S_aureus_refSeq/NC_002951.fna", "/share/references/organism/prokaryotes/S_aureus_refSeq/NC_002951.gff"));
		//			
		//			genomes.add(buildGenome("4", "/share/references/organism/prokaryotes/S_aureus_refSeq/NC_002952.fna", "/share/references/organism/prokaryotes/S_aureus_refSeq/NC_002952.gff"));
		//			genomes.add(buildGenome("5", "/share/references/organism/prokaryotes/S_aureus_refSeq/NC_002953.fna", "/share/references/organism/prokaryotes/S_aureus_refSeq/NC_002953.gff"));
		//			genomes.add(buildGenome("6", "/share/references/organism/prokaryotes/S_aureus_refSeq/NC_003923.fna", "/share/references/organism/prokaryotes/S_aureus_refSeq/NC_003923.gff"));
		//			genomes.add(buildGenome("7", "/share/references/organism/prokaryotes/S_aureus_refSeq/NC_007622.fna", "/share/references/organism/prokaryotes/S_aureus_refSeq/NC_007622.gff"));
		//
		//
		//
		//			panG = new PanGenome(superG, genomes, Config.getOutputDirectory());
		//			
		//			panG.findOverlappingOrthologs();
		//			pgo = new PanGenomeOutput(Config.getOutputDirectory(),panG);
		//			pgo.writeAll();
		//
		//			out.println("All output was written to " + Config.getOutputDirectory());
		//			
		//		}
		//		else 


		//		if(annotationNeeded(panG)) {
		//
		//			out.println("Start annotating Genomes");
		//
		//			panG.annotateGenomes();
		//
		//			out.println("Transfering the annotation is finished!");
		//
		//		} else if(Config.overlappingSuperGenesAvailable()){
		//
		//			panG = loadingSnapshot(Config.getOverlappingSnapShot(), panG);
		//
		//
		//		}else {
		//
		//			panG.findOverlappingOrthologs();
		//			pgo = new PanGenomeOutput(Config.getOutputDirectory(),panG);
		//			pgo.writeAll();
		//
		//			out.println("All output was written to " + Config.getOutputDirectory());
		//		}


		//		if(Config.saveFrequency()){

		if(true){
			XMFADispensable xmfaGenes = new XMFADispensable(panG);
			//			xmfaGenes.exportDispensableGenesMultiFasta(Config.getOutputDirectory());
			//			xmfaGenes.exportDispensableGenesMultiFastaWithoutCore(Config.getOutputDirectory());
			xmfaGenes.exportXMFAasMultiFasta(Config.getOutputDirectory());

			//			XMFACore xmfaCore = new XMFACore(panG);
			//			xmfaCore.exportGeneXMFA(Config.getOutputDirectory());
			//			xmfaCore.exportGenomeXMFA(Config.getOutputDirectory());
			//
			//			panG.writeFrequencyMatrices();
		}
		//		savingSnapshot(Config.getOutputDirectory(), panG);

		//		if (Config.performingRefinement()){
		//
		//			refine(Config.getOutputDirectory(),  panG);
		//
		//		}

		long timeStop = System.currentTimeMillis();

		int sec = (int) (timeStop - timeStart)/1000;

		int hrs = sec/3600;

		int min = (sec%3600)/60;

		sec = (sec%3600)%60;

		out.println("Time needed: " + hrs + "h" + min + "m" + sec + "s");

		out.println("Thank you for using PanGee!");

	}

	private static void refine(String outputDirectory, PanGenome panG) throws Exception{

		int temp_number_of_groups = 0;

		panG.setRepresentative();

		//out.println("Creating FASTA Files for BLAST");
		out.println("Performing refinement of SuperGenes");


		int init_size = panG.getSuperGenes().size();
		int iteration = 1;
		out.println("Initial number of SuperGene groups: " + init_size);

		while(temp_number_of_groups != panG.getSuperGenes().size()){

			out.println("Performing refinement iteration: " + iteration);
			temp_number_of_groups = panG.getSuperGenes().size();

			if(Config.getRefinementTypeProtein()){

				panG.superGenesBlastBasedRefinementProtein();

			} else {

				panG.superGenesBlastBasedRefinementDNA();

			}

			if(init_size == panG.getSuperGenes().size()){
				break;
			}
			out.println("Current number of SuperGene groups: " +  panG.getSuperGenes().size());
			iteration++;

		}

		temp_number_of_groups = 0;

		while(temp_number_of_groups != panG.getSuperGenes().size()){

			out.println("Performing refinement iteration: " + iteration);
			temp_number_of_groups = panG.getSuperGenes().size();
			panG.superGenesBlastBasedRefinementDNA();

			if(init_size == panG.getSuperGenes().size()){
				break;
			}
			out.println("Current number of SuperGene groups: " +  panG.getSuperGenes().size());
			iteration++;
		}

		out.println("Refinement of SuperGenes finished!");
		PanGenome.savingSnapshot(Config.getOutputDirectory(), "superGenes_refined", panG);
		PanGenomeOutput pgo = new PanGenomeOutput(outputDirectory+"Refinement/",panG);
		pgo.writeAll();

	}

	private static void writeCoreGenomeXMFA(String outputDirectory, PanGenome panG) throws Exception{

		IXMFAExporter export = new XMFACore(panG);

		export.exportGenomeXMFA(outputDirectory);

	}


	private static void savingSnapshot(String outputDirectory, PanGenome panG) throws Exception{

		ExportPanGee export = new ExportPanGee(Config.getOutputDirectory(), panG);

		export.export();

		out.println("Saving Snapshot to : " + outputDirectory);
	}


	private static PanGenome loadingSnapshot(String outputDirectory, PanGenome panG) throws Exception{

		LinkedList<SuperGene> ls = new LinkedList<SuperGene>();
		panG.setSuperGenes(ls);

		out.println("Reading Snapshot from: " + Config.getOverlappingSnapShot());

		ImportPanGee importer = new ImportPanGee(Config.getOverlappingSnapShot(), panG);

		importer.importPanGee();	

		panG = importer.getPanGee();

		Collections.sort(panG.getSuperGenes());

		return panG;

	}


	private boolean annotationNeeded(PanGenome panG) {

		for(Genome g : panG.getGenomes().values()){

			if(g.getGenes().isEmpty()){

				return true;

			}

		}

		return false;
	}


	public SuperGenome buildSuperG() throws Exception{

		//get IDs
		String[] ids = new String[Config.getGenomeSequenceFiles().size()];

		for(int id = 1 ; id <= ids.length; id++){

			ids[id-1] =String.valueOf(id);

		}


		//read alignment
		SuperGenome superG;
		out.println("Reading alignment...");
		List<XmfaBlock> alignmentBlocks = XmfaParser.parseXmfa(Config.getString("alignment"));


		//SuperGenome
		out.println("Building SuperGenome...");
		superG = new SuperGenome(alignmentBlocks, ids);


		return superG;
	}

	public PanGenome buildPanG(String outputDirectory) throws Exception{

		//get IDs
		String[] ids = new String[Config.getGenomeSequenceFiles().size()];

		PanGenome panG;

		SuperGenome superG = buildSuperG();

		List<Genome> genomes = new LinkedList<Genome>();

		for(int id = 1 ; id <= ids.length; id++){

			genomes.add(buildGenome(String.valueOf(id), Config.getGenomeSequenceFiles().get(id), Config.getAnnotationFiles().get(id)));

		}

		panG = new PanGenome(superG, genomes, outputDirectory);

		return panG;
	}


	public PanGenome buildPanG() throws Exception{

		//get IDs
		String[] ids = new String[Config.getGenomeSequenceFiles().size()];

		PanGenome panG;

		SuperGenome superG = buildSuperG();

		List<Genome> genomes = new LinkedList<Genome>();

		for(int id = 1 ; id <= ids.length; id++){

			genomes.add(buildGenome(String.valueOf(id), Config.getGenomeSequenceFiles().get(id), Config.getAnnotationFiles().get(id)));

		}

		panG = new PanGenome(superG, genomes);

		return panG;
	}





	public Genome buildGenome(String id, String fasta, String gff) throws Exception{

		if(Config.entryExists("alter_name_genome_" + id)){

			return new Genome(id, fasta, gff, Config.getString("alter_name_genome_" + id));

		}

		if(gff != null){
			return new Genome(id, fasta, gff);
		} else {
			return new Genome(id, fasta);
		}
	}

	public static void createDirectory(){//, OutputStream outstream){

		//		out = new PrintStream(outstream);

		String strDirect = Config.getOutputDirectory();



		// Create orthologs directory
		File direct = new File(Config.getOutputDirectory());
		boolean success = direct.mkdirs();
		if (success) {
			out.println("Directory: " + strDirect + " created");
		}



	}

	//	//from n to n+1
	//	public static SuperGenome combineSuperGenomes(String align1,int genomes,String align2, String ref, String newG) throws Exception{
	//
	//		//	out = System.out;
	//
	//		String[] ids1 = new String[genomes];
	//
	//		for(int i = 1; i <= ids1.length; i++){
	//
	//			ids1[i-1] = String.valueOf(i);
	//
	//		}
	//
	//		//read alignment
	//		SuperGenome superG1;
	//
	//		out.println("Reading 1. alignment...");
	//
	//		//	out.println("Reading alignment...");
	//		out.println(align1);
	//		List<XmfaBlock> alignmentBlocks1 = XmfaParser.parseXmfa(align1);
	//
	//
	//
	//		//SuperGenome
	//		//	out.println("Building SuperGenome...");
	//		superG1 = new SuperGenome(alignmentBlocks1, ids1);
	//
	//
	//		String[] ids2 = new String[2];
	//		for(int i = 1; i <= ids2.length; i++){
	//
	//			ids2[i-1] = String.valueOf(i);
	//
	//		}
	//		//read alignment
	//		SuperGenome superG2;
	//
	//		out.println("\nReading 2. alignment...");
	//		out.println(align2);
	//		//	out.println("Reading alignment...");
	//		List<XmfaBlock> alignmentBlocks2 = XmfaParser.parseXmfa(align2);
	//
	//		//SuperGenome
	//		//	out.println("Building SuperGenome...");
	//		superG2 = new SuperGenome(alignmentBlocks2, ids2);
	//
	//		int[] refToSG1 = superG1.getArrayToSuperGenome(ref);
	//
	//
	//		HashMap<String, String> hm = new HashMap<>();
	//
	//		hm.put(ref,"1");
	//		hm.put(newG, "2");
	//
	//		int[] newGenomeToSG1 = new int[superG2.getArrayToSuperGenome(hm.get(newG)).length];
	//		int[] SG1ToNewGenome = new int[superG1.getAlignmentLength()+1];
	//		//refToSG1.length == refToSG2.length
	//
	//
	//		List<Integer> tmp = new LinkedList<>();
	//
	//
	//
	//		for(int i = 1; i <= superG2.getAlignmentLength(); i++){
	//
	//
	//			if(superG2.getPosInGenome(hm.get(ref), i) == 0){
	//
	//				tmp.add(superG2.getPosInGenome(hm.get(newG), i));
	//
	//			} else {
	//
	//
	//				int posInRef = superG2.getPosInGenome(hm.get(ref), i);
	//				int posInNewG = superG2.getPosInGenome(hm.get(newG), i);
	//
	//				int posInSG1 = refToSG1[Math.abs(posInRef)];
	//
	//
	//				newGenomeToSG1[posInNewG] = posInSG1;
	//				SG1ToNewGenome[Math.abs(posInSG1)] = posInNewG;
	//
	//
	//
	//			}
	//		}
	//
	//		superG1.addGenome(newG, SG1ToNewGenome, newGenomeToSG1);
	//
	//		//			return superG1;
	//
	//		Map<String,int[]> fromS = new HashMap<>();
	//		Map<String,int[]> toS = new HashMap<>();
	//
	//		if(!tmp.isEmpty()){
	//
	//			for(String s : superG1.getAllFromSuperG().keySet()){
	//
	//				int[] tmp_fromSG = superG1.getAllFromSuperG().get(s);
	//
	//				int[] tmp_new_fromSG = new int[superG1.getAlignmentLength() + tmp.size()];
	//
	//				for(int i = 0; i < tmp_new_fromSG.length ; i++){
	//
	//					if(i< superG1.getAlignmentLength()){
	//						tmp_new_fromSG[i] = tmp_fromSG[i];
	//					} else {
	//
	//						if(s.equalsIgnoreCase(newG)){
	//							tmp_new_fromSG[i] = tmp.get(i-superG1.getAlignmentLength());
	//							superG1.getAlltoSuperG().get(s)[tmp.get(i-superG1.getAlignmentLength())] = i;
	//						} else {
	//							tmp_new_fromSG[i] = 0;
	//						}
	//					}
	//
	//
	//				}
	//
	//				fromS.put(s, tmp_new_fromSG);
	//				toS.put(s, superG1.getArrayToSuperGenome(s));
	//
	//			}
	//		}
	//
	//		superG1.setAll(fromS, toS);
	//
	//		return superG1;
	//
	//	}

}
