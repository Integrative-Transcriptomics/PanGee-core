package datastructure;


import io.ExportPanGee;
import io.FASTAWriter;
import io.FrequencyMatrixOutput;

import java.io.File;
import java.text.DecimalFormat;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

import main.Config;
import main.Initializer;
import main.Parameters;
import methods.FindNonAnnotatedGenes;
import methods.FindOverlappingOrthologs;
import methods.ParallizedOverlap;
import methods.refinement.BlastBasedRefinement;
import supergenome.SuperGenome;

public class PanGenome {

	
	String name = "PanGee";
	SuperGenome superG;
	HashMap<String, Genome> genomes = new HashMap<String, Genome>();
	List<SuperGene> superGenes = new LinkedList<SuperGene>();
	HashMap<String, SuperGene> superGeneMap;
	String outputDirectory = "";
	HashMap<String, Gene> mappabilityIssuedGenes = new HashMap<String, Gene>();
	
	public PanGenome(SuperGenome superG, List<Genome> genomes){
		
		this.superG = superG;
		this.genomes = createGenomes(genomes);
	
		
	}
	
	public PanGenome(SuperGenome superG, List<Genome> genomes, String outputDirectory){
		
		this.superG = superG;
		this.genomes = createGenomes(genomes);
		this.outputDirectory = outputDirectory;
		
		
	}
	
	public PanGenome(String name, SuperGenome superG, List<Genome> genomes, String outputDirectory){
		
		this.name = name;
		this.superG = superG;
		this.genomes = createGenomes(genomes);
		this.outputDirectory = outputDirectory;
		
		
	}
	
	public void findOverlappingOrthologs() throws Exception{
		
//		FindOverlappingOrthologs foo = new FindOverlappingOrthologs(this);
		
		ParallizedOverlap foo = new ParallizedOverlap(this);
		
		
		foo.predictOverlappingOrthologiesPARALLEL();
		
		savingSnapshot(Config.getOutputDirectory(), "overlap", this);
		
	}
	
	public void orphanBlastBasedRefinement () throws Exception{
		
		
		BlastBasedRefinement blastRefinement = new BlastBasedRefinement(this);
		blastRefinement.performRefinement();
		
		savingSnapshot(Config.getOutputDirectory(), "orphans_refined", this);
	}
	
	public void superGenesBlastBasedRefinementProtein() throws Exception{
		
		BlastBasedRefinement blastRefinement = new BlastBasedRefinement(this);
		blastRefinement.performRepresentativeRefinementProtein();
		
		
	}
	
	public void superGenesBlastBasedRefinementDNA() throws Exception{
		
		BlastBasedRefinement blastRefinement = new BlastBasedRefinement(this);
		blastRefinement.performRepresentativeRefinementDNA();
		
		
	}
	

	public void setRepresentative(){	
		for(SuperGene sg : this.getSuperGenes()){		
			for(SuperGenomifiedGene ssg : sg.getGenes()){		
				String seq = this.getGenomeMap().get(ssg.getGenomeID()).substring(ssg.getGeneStart()-1,ssg.getGeneEnd());
				if(ssg.getStrand() == '-'){
					seq = FASTAWriter.invertDNASeq(seq);
				}
				//TODO change gff parser!!
				if(seq.length() % 3 == 0){
					//gene can be transcribed
					//but save also DNA Sequence!!!
					sg.setRepresentativeDNASeq(seq);
					sg.setRepresentativeProteinSeq(Gene.translateToProteinSeq(seq));
					break;
				} else {
					sg.setRepresentativeDNASeq(seq);
				}
			}
		}
	}
	
	
	public static void savingSnapshot(String outputDirectory, String suffix, PanGenome panG) throws Exception{
		
		ExportPanGee export = new ExportPanGee(outputDirectory, suffix , panG);

		export.export();
		
	}
	
	public void writeFrequencyMatrices() throws Exception{
		
		FrequencyMatrixOutput fmq = new FrequencyMatrixOutput(Config.getOutputDirectory(), this);
		fmq.getAllFrequencyMatrices();
		
	}
	
	
	
	public void annotateGenomes() throws Exception{
		
		LinkedList<String> annotatedGenomeIds = new LinkedList<String>();
		
		for(Genome g : this.genomes.values()){
			
			if(!g.getGenes().isEmpty()){
				
				annotatedGenomeIds.add(g.getGenomeID());
			}
			
		}
		
		FindNonAnnotatedGenes fnag = new FindNonAnnotatedGenes(this, annotatedGenomeIds);
		fnag.findAndAnnotated();
		
		//FindOverlappingOrthologs fop = new FindOverlappingOrthologs(this);
		ParallizedOverlap fop = new ParallizedOverlap(this);
		fop.predictOverlappingOrthologiesPARALLEL();
		
		deleteOrphansOfNonAnnotated(this, annotatedGenomeIds);
		
	}
	
	private void deleteOrphansOfNonAnnotated(PanGenome panGenome,
			LinkedList<String> annotatedGenomeIds) {
		
		LinkedList<SuperGene> sgs = new LinkedList<SuperGene>();

		for(SuperGene sg : this.superGenes){
			
			if(sg.getGenes().size() == 1 && !annotatedGenomeIds.contains(sg.getGenes().get(0).getGenomeID())){
				
				SuperGenomifiedGene orph = sg.getGenes().get(0);
				Gene g = this.genomes.get(orph.getGenomeID()).getGene(orph.getId());
				this.genomes.get(orph.getGenomeID()).getGenes().remove(g);
				
			//System.out.println("Remove Gene: " + g.getId());
				
			sgs.add(sg);
			
			}
			
		}
		
		for(SuperGene s : sgs){
			
			this.superGenes.remove(s);
		}
		
	}

	public String getName(){
		
		return this.name;
		
	}
	
	private HashMap<String, Genome> createGenomes(List<Genome> genomeList) {
		
		HashMap<String, Genome> result = new HashMap<String, Genome>();
		
		for(Genome g : genomeList){
			
			result.put(g.getGenomeID(), g);
			
		}
		
		return result;
		
	}
	
	
	public void setOutputDirectory(String outputDirectory){
		
		this.outputDirectory = outputDirectory;
		
	}

	
	public List<SuperGene> getSuperGenes(){
		
		return this.superGenes;
		
	}
	
	
	public void setSuperGenes(List<SuperGene> superGenes){
		
		this.superGenes = superGenes;
		
	}
	
	public SuperGenome getSuperG(){
		
		return this.superG;
		
	}
	
	public HashMap<String, Genome> getGenomes(){
		
		return this.genomes;
		
	}
	
	
	public HashMap<String, List<Gene>> getAnnotationMap(){
		HashMap<String, List<Gene>> annotationMap = new HashMap<String, List<Gene>>();
		
		for(Genome g : this.genomes.values()){
			
			annotationMap.put(g.getGenomeID(), g.getGenes());
			
		}
		
		return annotationMap;
			
	}
	
	public HashMap<String, String> getGenomeMap(){
		
		HashMap<String, String> genomeMap = new HashMap<String, String>();
		
		for(Genome g : this.genomes.values()){
			
			genomeMap.put(g.getGenomeID(), g.getSequence());
			
		}
		
		return genomeMap;
	}
	

	
	public String writeSuperGenes(){
		
		String outputGroups = "";
		
		for(SuperGene sg : this.superGenes){
			
			outputGroups = outputGroups + sg.toString(this); //(this.genomes.size(),this.superG);
			
			
		}
		
		return outputGroups;
		
	}
	
	private void createSuperGeneMap(){
		
		if(this.superGenes.isEmpty()){
			
			Initializer.out.println("No SuperGenes available for creating SuperGeneMap!");
			
		}
		
		
		for(SuperGene sg : this.superGenes){
			
			String panID = ((LinkedList<SuperGenomifiedGene>) sg.getGenes()).getFirst().getPanId();
			
			this.superGeneMap.put(panID, sg);
			
		}
		
	}
	
	public HashMap<String, SuperGene> getSuperGeneMap(){
		
		if(this.superGeneMap == null){
			this.superGeneMap = new HashMap<String, SuperGene>();
			this.createSuperGeneMap();
			
		}
		
		return this.superGeneMap;
		
	}
	
	/**
	 * Creates an annotationsmap with supergenome coordinates
	 * 
	 * @param update
	 * @param sort
	 * @return
	 */
//	public Map<String, List<SuperGenomifiedGene>> createSuperAnnotationMap(boolean update, boolean sort) {
//		ParallizedOverlap po = new ParallizedOverlap(panG);
		
		/*
		int numberOfGenomes = this.genomes.size();
		
		Map<String, List<SuperGenomifiedGene>> res = new HashMap<String, List<SuperGenomifiedGene>>();
		if (!update) {
			for (int h = 1; h <= numberOfGenomes; h++) {
				String id = String.valueOf(h);
				res.put(id, this.superG.superGenomifyGenesToSuperGenomifiedGenes(id,
						this.getAnnotationMap().get(id), false));
			}
		} else {
			for (int h = 1; h <= numberOfGenomes; h++) {
				// TODO RNA vs. gene grouping verhinder
				String id = String.valueOf(h);
				List<SuperGenomifiedGene> geneList = new LinkedList<SuperGenomifiedGene>();
								
				for (Gene g : this.getAnnotationMap().get(id)) {
					
					SuperGenomifiedGene temp = this.superG.superGenomifyGeneToSuperGenomifiedGene(
							id, g, false);
					if (temp == null) {
								//		out.println("Could not map: " + g.getId());
					}
					if (temp != null) {
						if (g.getConsensusDescription() != "") {
							temp.setConsensusDescription(g
									.getConsensusDescription());
						}
						if (g.getConsensusName() != "") {
							temp.setConsensusName(g.getConsensusName());
						}
						geneList.add(temp);
					}
				}
				res.put(id, geneList);
			}
		}

		linkNeighboursGene(res);

		if (sort) {
			for (int h = 1; h < res.size() + 1; h++) {
				if (res.containsKey(String.valueOf(h))) {
					if (!res.get(String.valueOf(h)).isEmpty()) {
						if (res.get(String.valueOf(h)).contains(null)) {
							System.out.println(h);
						}
						Collections.sort(res.get(String.valueOf(h)));
					}
				}
			}
		}

		System.out.println("Created the SuperAnnotationMap");
		return res;
		*/
//	}
	
	/**
	 * Creates an annotationsmap with supergenome coordinates
	 * 
	 * @param update
	 * @param sort
	 * @return
	 * @throws InterruptedException 
	 */
	public Map<String, List<SuperGenomifiedGene>> createSuperAnnotationMap(boolean update, boolean sort) throws InterruptedException {


		int numberOfGenomes = this.getGenomes().size();

		Map<String, List<SuperGenomifiedGene>> res = new HashMap<String, List<SuperGenomifiedGene>>();


		if (!update) {

			MyRunnableSuperAnnotation sa = new MyRunnableSuperAnnotation(res, this);

			Thread[] threadPool = new Thread[Math.min(Parameters.threads, numberOfGenomes)];

			for (int j = 0; j < threadPool.length;j++){

				threadPool[j] = new Thread(sa);

				threadPool[j].start();


			}

			for (int j = 0; j < threadPool.length;j++){


				threadPool[j].join();

			}

			threadPool = null;

//			for (int h = 1; h <= numberOfGenomes; h++) {
//				String id = String.valueOf(h);
//				res.put(id, this.panG.getSuperG().superGenomifyGenesToSuperGenomifiedGenes(id,
//						this.panG.getAnnotationMap().get(id), false));
//			}



		} else {
			
			for (int h = 1; h <= numberOfGenomes; h++) {
				// TODO RNA vs. gene grouping verhinder
				String id = String.valueOf(h);
				List<SuperGenomifiedGene> geneList = new LinkedList<SuperGenomifiedGene>();

				for (Gene g : this.getAnnotationMap().get(id)) {

					SuperGenomifiedGene temp = this.getSuperG().superGenomifyGeneToSuperGenomifiedGene(
							id, g, false);
					
					if (temp == null) {
						//		out.println("Could not map: " + g.getId());
					}
					if (temp != null) {
						if (g.getConsensusDescription() != "") {
							temp.setConsensusDescription(g
									.getConsensusDescription());
						}
						if (g.getConsensusName() != "") {
							temp.setConsensusName(g.getConsensusName());
						}
						geneList.add(temp);
					}
				}
				res.put(id, geneList);
			}
			
			
		}

		linkNeighboursGene(res);

		if (sort) {
			for (int h = 1; h < res.size() + 1; h++) {
				if (res.containsKey(String.valueOf(h))) {
					if (!res.get(String.valueOf(h)).isEmpty()) {
						if (res.get(String.valueOf(h)).contains(null)) {
							System.out.println(h);
						}
						Collections.sort(res.get(String.valueOf(h)));
					}
				}
			}
		}

		System.out.println("Created the SuperAnnotationMap");
		return res;
	}



	/**
	 * parallelization of the superannotation step
	 */
	private class MyRunnableSuperAnnotation implements Runnable {

		Map<String, List<SuperGenomifiedGene>> result;
		PanGenome panG;
		int ids;
		int tmp_id = 1;

		public MyRunnableSuperAnnotation(Map<String, List<SuperGenomifiedGene>> res, PanGenome panG){

			this.result = res;
			this.ids = panG.getGenomes().size();
			this.panG = panG;

		}

		public void run(){

			while(tmp_id <= ids){
				
				
				String id = String.valueOf(tmp_id);

				tmp_id = tmp_id +1;
				
				List<SuperGenomifiedGene> tmp_ssg = this.panG.getSuperG().superGenomifyGenesToSuperGenomifiedGenes(id,
						this.panG.getAnnotationMap().get(id), false);
				

				synchronized (result) {
				
					result.put(id, tmp_ssg);
					
				}
			}
		}
	}
	
	
	
	/**
	 * Creates an annotationsmap with supergenome coordinates
	 * 
	 * @param update
	 * @param sort
	 * @return
	 */
	public List<SuperGenomifiedGene> createSingleSuperAnnotationMap(String genomeID, boolean update, boolean sort) {

		List<SuperGenomifiedGene> res = new LinkedList<SuperGenomifiedGene>();
		
		if (!update) {
			
				
				res.addAll(this.superG.superGenomifyGenesToSuperGenomifiedGenes(genomeID,
						this.getAnnotationMap().get(genomeID), false));
			
		} else {

				
				List<SuperGenomifiedGene> geneList = new LinkedList<SuperGenomifiedGene>();
								
				for (Gene g : this.getAnnotationMap().get(genomeID)) {
					
					SuperGenomifiedGene temp = this.superG.superGenomifyGeneToSuperGenomifiedGene(
							genomeID, g, false);
					if (temp == null) {
								//		out.println("Could not map: " + g.getId());
					}
					if (temp != null) {
						if (g.getConsensusDescription() != "") {
							temp.setConsensusDescription(g
									.getConsensusDescription());
						}
						if (g.getConsensusName() != "") {
							temp.setConsensusName(g.getConsensusName());
						}
						geneList.add(temp);
					}
				}
				res.addAll(geneList);
			}


		linkNeighboursGeneOnGenome(res);

		if (sort) {
			Collections.sort(res);
		}

//		System.out.println("Created the SuperAnnotationMap");
		return res;
	}
	
	
	
	private void linkNeighboursGeneOnGenome(List<SuperGenomifiedGene> annotationMap) {



			List<SuperGenomifiedGene> list = annotationMap;
			for (int i = 0; i < list.size(); i++) {
				SuperGenomifiedGene current = list.get(i);

				if (current.getGeneStrand() == '+') {
					if (i != list.size() - 1) {
						current.setNextGene(list.get(i + 1));
					}
					if (i != 0) {
						current.setPreviousGene(list.get(i - 1));
					}
				} else {
					if (i != 0) {
						current.setNextGene(list.get(i - 1));
					}
					if (i != list.size() - 1) {
						current.setPreviousGene(list.get(i + 1));
					}
				}
			}
		

	}
	
	private void linkNeighboursGene(Map<String, List<SuperGenomifiedGene>> annotationMap) {

		for (int h = 1; h <= this.getAnnotationMap().size() ; h++) {

			List<SuperGenomifiedGene> list = annotationMap.get(String.valueOf(h));
			for (int i = 0; i < list.size(); i++) {
				SuperGenomifiedGene current = list.get(i);

				if (current.getGeneStrand() == '+') {
					if (i != list.size() - 1) {
						current.setNextGene(list.get(i + 1));
					}
					if (i != 0) {
						current.setPreviousGene(list.get(i - 1));
					}
				} else {
					if (i != 0) {
						current.setNextGene(list.get(i - 1));
					}
					if (i != list.size() - 1) {
						current.setPreviousGene(list.get(i + 1));
					}
				}
			}
		}

	}
	
	
	//only for the case n-> n+1 and ordered SuperGenes
	private void assignOldPanIds(HashMap<String, String> panIds){
		
		String lastPanId = "";
		
		for(SuperGene sg : this.superGenes){
			
			
			if(panIds.containsKey(sg.getGenes().get(0).getId())){
				
				
				String acc_id = sg.getGenes().get(0).getPanId();
				String old_id = panIds.get(sg.getGenes().get(0).getId());
				
				if(!acc_id.equals(old_id)){
					
					for(SuperGenomifiedGene ssg : sg.getGenes()){
						
						ssg.setPanId(old_id);
						
					}
					
					sg.setPanId(old_id);
					
				}
				
				lastPanId = old_id;
				
			} else {
				
				if(lastPanId.equals("")){
					
					DecimalFormat df = new DecimalFormat("000000000");
					sg.setPanId(Parameters.prefix+"PAN"+df.format(1));
					sg.getGenes().get(0).setPanId(Parameters.prefix+"PAN"+df.format(1));
					
					lastPanId = Parameters.prefix+"PAN"+df.format(1);
					
				} else {
					
					
					String string_id =  lastPanId.replace(Parameters.prefix, "").replace("PAN", "");
					DecimalFormat df = new DecimalFormat("000000000");
					sg.setPanId(df.format(Parameters.prefix+"PAN"+df.format(df.format(Integer.valueOf(string_id) + 1))));
					sg.getGenes().get(0).setPanId(Parameters.prefix+"PAN"+df.format(df.format(Integer.valueOf(string_id) + 1)));
					
				
					
				}
				
				
				
			}
			
			
		}
		
		
	}

	public void handleMappabilityIssuedGenes() {
		// TODO Auto-generated method stub
		
		for(Genome g : this.genomes.values()){
			
			for(Gene gene : g.getGenes()){
				
				if(gene.getMappabilityIssue()){
					
					
					int start = Math.abs(this.superG.getToSuperGenome().get(gene.getGenomeID())[gene.getStart()]);
					int end = Math.abs(this.superG.getToSuperGenome().get(gene.getGenomeID())[gene.getEnd()]);
					
					
					LinkedList<SuperGenomifiedGene> genes = new LinkedList<SuperGenomifiedGene>();
					LinkedList<String> geneIDs = new LinkedList<String>();
					
					SuperGenomifiedGene ssg = new SuperGenomifiedGene(gene.getSource(), gene.getOrigin(), gene.getId(), gene.getName(), gene.getType(), start, end, gene.getStrand(), gene.getGenomeID(), gene.getDescription(), gene.getStart(), gene.getEnd(), gene.getStrand());
					
					genes.add(ssg);
					geneIDs.add(gene.getGenomeID());
 					
					
					//System.out.println("############################################\t" + gene.getId() + "\t" + gene.getDescription());
					
					SuperGene s = new SuperGene("super", "super", gene.getId(), gene.getName(), gene.getType(), start , end, gene.getStrand(), gene.getDescription(), genes, geneIDs);

					this.superGenes.add(s);
					
				}
				
				
				
			}
			
			
			
		}
		
	}

	public void sortGroups() {
		// TODO Auto-generated method stub
		MyRunnableSortingMachine sorter = new MyRunnableSortingMachine();
		
		Thread[] threadPool = new Thread[Math.min(Parameters.threads, this.superGenes.size())];
		
		for (int j = 0; j < threadPool.length;j++){

			threadPool[j] = new Thread(sorter);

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
		
	}
	
	private class MyRunnableSortingMachine implements Runnable {


		
		public MyRunnableSortingMachine() {

		}

		@Override
		public void run() {
			// TODO Auto-generated method stub
			synchronized (superGenes) {
			
				for(SuperGene sg : superGenes){
					
					sg.sort();
					
				}
				
			}
		}
		
		
		
	}
	
}
