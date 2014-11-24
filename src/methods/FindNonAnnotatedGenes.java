package methods;

import java.io.PrintStream;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

import datastructure.Gene;
import datastructure.Genome;
import datastructure.PanGenome;
import datastructure.SuperGenomifiedGene;

public class FindNonAnnotatedGenes {


	public static PrintStream out = System.out;


	private PanGenome panG;

	private Map<String, List<SuperGenomifiedGene>> superAnnotationMap;
	private List<String> annotatedGenomeIds = new LinkedList<String>();


	public FindNonAnnotatedGenes(PanGenome panG, List<String> annotatedGenomeIds){

		this.panG = panG;
		this.annotatedGenomeIds = annotatedGenomeIds;

	}

	
	public void findAndAnnotated(){
		
		this.createSuperAnnotationMap();
		this.transferAnnotation(this.annotatedGenomeIds.get(0));
		
	//	this.superAnnotationMap = this.panG.createSuperAnnotationMap(true, true);
		
	}
	
	private void createSuperAnnotationMap(){

		this.superAnnotationMap = new HashMap<String, List<SuperGenomifiedGene>>();
		
		for(String s : this.annotatedGenomeIds){

			this.superAnnotationMap.put(s, this.panG.createSingleSuperAnnotationMap(s,true, true));


		}


	}

	private void transferAnnotation(String genomeID){


		for(Genome g : this.panG.getGenomes().values()){

			if(this.annotatedGenomeIds.contains(g.getGenomeID()))
				continue;
			
			int[] fromSuper = this.panG.getSuperG().getFromSuperGenome().get(g.getGenomeID());


			
			for(SuperGenomifiedGene sgg : this.superAnnotationMap.get(genomeID)){

				int pos_start = sgg.getStart();
				int pos_end = sgg.getEnd();
				char strand = sgg.getStrand();

				int temp_start = Math.abs(fromSuper[pos_start]);
				int temp_end = Math.abs(fromSuper[pos_end]);

				if(strand == '+'){

					while(temp_start == 0 && temp_start < temp_end){
						pos_start = pos_start + 1;
						temp_start = Math.abs(fromSuper[pos_start]);
					}

					while(temp_end == 0 && temp_start < temp_end){
						pos_end = pos_end -1;
						temp_end = Math.abs(fromSuper[pos_end]);
					}



				} else 	{

					while(temp_start == 0 && temp_start > temp_end){
						pos_start = pos_start - 1;
						temp_start = Math.abs(fromSuper[pos_start]);
					}

					while(temp_end == 0 && temp_start > temp_end){
						pos_end = pos_end +1;
						temp_end = Math.abs(fromSuper[pos_end]);
					}
				}

				
				if(temp_start == 0 || temp_end == 0){
					continue;
				}
				
				
				String gene_id = g.getFileID() + "_gene_"+ (g.getGenes().size()+1);
				
				if(temp_start < 0 || temp_end < 0 ){
					
					System.out.println(sgg.getId());
					
				}
				
				Gene gene = new Gene(g.getFileID(), g.getFileID(), gene_id, gene_id, sgg.getType(), temp_start, temp_end, strand, g.getGenomeID(), sgg.getDescription());

				g.getGenes().add(gene);				

				}

			}


		}

	}
