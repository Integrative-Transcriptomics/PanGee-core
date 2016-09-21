package methods.refinement;

import java.io.PrintStream;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;

import main.Config;
import main.Initializer;
import main.Parameters;
import datastructure.PanGenome;
import datastructure.SuperGene;
import datastructure.SuperGenomifiedGene;

public class BlastBasedRefinement {

	private PrintStream out;
	private PanGenome panG;
	private HashMap<SuperGenomifiedGene, LinkedList<BlastHit>> adjacenceBlastHitMap;
	private LinkedList<SuperGenomifiedGene> query_list;
	private HashSet<SuperGenomifiedGene> refinedGenes = new HashSet<SuperGenomifiedGene>();
	private LinkedList<SuperGene> removeList = new LinkedList<SuperGene>();

	private int localRefinementWindow;

	public BlastBasedRefinement(PanGenome panG){
		this.out = Initializer.out;
		this.panG = panG;

		this.localRefinementWindow = Config.getRefinementWindowSize();

	}

	public void performRepresentativeRefinementProtein() throws Exception{


		BlastConnection blastSearch = new BlastConnection(panG,true,true);
		this.adjacenceBlastHitMap = blastSearch.getAdjacenceBlastHitMap();
		this.query_list = blastSearch.getQueryList();

		refineBestBiDirectionalGroups();

		for(SuperGene sg : this.removeList){

			this.panG.getSuperGenes().remove(sg);

		}


	}

	public void performRepresentativeRefinementDNA() throws Exception{


		BlastConnection blastSearch = new BlastConnection(panG,true,false);
		this.adjacenceBlastHitMap = blastSearch.getAdjacenceBlastHitMap();
		this.query_list = blastSearch.getQueryList();

		refineBestBiDirectionalGroups();

		for(SuperGene sg : this.removeList){

			this.panG.getSuperGenes().remove(sg);

		}


	}


	public void performRefinement() throws Exception{

		out.println("Creating FASTA Files for BLAST");
		BlastConnection blastSearch = new BlastConnection(panG, false,false);
		this.adjacenceBlastHitMap = blastSearch.getAdjacenceBlastHitMap();

		out.println("Refinement of orphan genes");
		for(SuperGenomifiedGene q : adjacenceBlastHitMap.keySet()){

			if(!refinedGenes.contains(q)){

				refinedGenes.add(q);
				refineOrphans(q, adjacenceBlastHitMap.get(q));

			}

		}

		for(SuperGene sg : this.removeList){

			this.panG.getSuperGenes().remove(sg);

		}
		out.println("Refinement of orphan genes finished!");
	}


	/**
	 * 
	 * Filters out the BlastHits that are unsuited for a refinement with the query
	 * 
	 */
	private void filterBlastHits(){

		/**
		 * 
		 * old code is replaced with parallized version
		 * 
		 */
		
		
//		//for every query gene
//		for(SuperGenomifiedGene query : this.adjacenceBlastHitMap.keySet()){
//
//			SuperGene sg_query = this.panG.getSuperGeneMap().get(query.getPanId());
//
//			//important for the refinement window
//			int pos_query = this.panG.getSuperGenes().indexOf(sg_query);
//
//
//			LinkedList<BlastHit> hitList = this.adjacenceBlastHitMap.get(query);
//			LinkedList<BlastHit> unsuitedHits = new LinkedList<BlastHit>();
//
//			//for all hits 
//			for(BlastHit hit : hitList){
//
//				SuperGene sg_hit = this.panG.getSuperGeneMap().get(hit.getHit().getPanId());
//				int pos_hit = this.panG.getSuperGenes().indexOf(sg_hit);
//
//
//				if(hit.getHit().getPanId().equals(query.getPanId())){
//					//hit is already in the group
//					unsuitedHits.add(hit);
//					continue;
//
//				}
//
//				if(Math.abs(pos_query - pos_hit) > this.localRefinementWindow && Math.abs(pos_query - pos_hit) > this.panG.getSuperGenes().size() - this.localRefinementWindow){
//					//both groups are not within the refinement window
//					unsuitedHits.add(hit);
//					continue;
//				}
//
//
//				if(hit.getIdentity()/100 < Parameters.distanceThreshold ||  hit.getAlignment_lenght() < query.getLength()*Parameters.overlapThreshold){
//					//identity of both genes is below the user-defined threshold
//					//and if the alignment found by blast is below the user-defined threshold
//					unsuitedHits.add(hit);
//					continue;
//				}
//
//				if(SuperGene.containGeneFromSameGenome(sg_query, sg_hit)){
//					//SuperGenes of query and hit share a gene from the same strain
//					unsuitedHits.add(hit);
//					continue;
//				}
//
//				if(!SuperGene.appropriateLengthRatioForMerge(sg_query, sg_hit)){
//					unsuitedHits.add(hit);
//					continue;
//				}
//
//			}
//
//
//			//remove all unsuited hits
//			for(BlastHit hit : unsuitedHits){
//				hitList.remove(hit);
//			}
//
//			//sort the BlastHit descending based on the best bitScore
//			Collections.sort(hitList);
//			Collections.reverse(hitList);
//
//		}
		
		LinkedList<SuperGenomifiedGene> queryL = new LinkedList<SuperGenomifiedGene>();
	
		
		for(SuperGenomifiedGene ssg : this.query_list){
			queryL.add(ssg);
		}
		
		MyRunnablefilterBlastHits parallelFilter = new MyRunnablefilterBlastHits(this.adjacenceBlastHitMap, queryL, this.panG.getSuperGenes(), this.panG.getSuperGeneMap(), this.localRefinementWindow);

		
		Thread[] threadPool = new Thread[Math.min(Parameters.threads, this.query_list.size())];
		
		for (int j = 0; j < threadPool.length;j++){

			threadPool[j] = new Thread(parallelFilter);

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


	/**
	 * parallelization of filtering of suitable candidates for merging
	 */
	private class MyRunnablefilterBlastHits implements Runnable {


		private HashMap<SuperGenomifiedGene, LinkedList<BlastHit>> adjacenceBlastHitMap;
		private LinkedList<SuperGenomifiedGene> query_list;
		private List<SuperGene> pan_genes;
		private HashMap<String, SuperGene> superGeneMap;
		
		
		private int windowSize;



		public MyRunnablefilterBlastHits(HashMap<SuperGenomifiedGene, LinkedList<BlastHit>> adjacenceBlastHitMap, LinkedList<SuperGenomifiedGene> query_list, List<SuperGene> pan_genes, HashMap<String, SuperGene> superGeneMap,int windowSize){

			this.adjacenceBlastHitMap = adjacenceBlastHitMap;
			this.query_list = query_list;
			this.pan_genes = pan_genes;
			this.superGeneMap = superGeneMap;
			this.windowSize = windowSize;


		}

		public void run(){


			//do this for all query genes
			while(query_list.size() > 0){

				SuperGenomifiedGene query;

				synchronized (query_list) {
					//get first gene from the list
					if(query_list.size() > 0){
						query = query_list.getFirst();
						query_list.removeFirst();
					} else {
						break;
					}
				}

				
				SuperGene sg_query = this.superGeneMap.get(query.getPanId());


				//important for the refinement window
				int pos_query = this.pan_genes.indexOf(sg_query);


				LinkedList<BlastHit> hitList = this.adjacenceBlastHitMap.get(query);
				LinkedList<BlastHit> unsuitedHits = new LinkedList<BlastHit>();

				//for all hits 
				for(BlastHit hit : hitList){

					SuperGene sg_hit = this.superGeneMap.get(hit.getHit().getPanId());
					int pos_hit = this.pan_genes.indexOf(sg_hit);


					if(hit.getHit().getPanId().equals(query.getPanId())){
						//hit is already in the group
						unsuitedHits.add(hit);
						continue;

					}

					if(Math.abs(pos_query - pos_hit) > this.windowSize && Math.abs(pos_query - pos_hit) > this.pan_genes.size() - this.windowSize){
						//both groups are not within the refinement window
						unsuitedHits.add(hit);
						continue;
					}


					if(hit.getIdentity()/100 < Parameters.distanceThreshold ||  hit.getAlignment_lenght() < query.getLength()*Parameters.overlapThreshold){
						//identity of both genes is below the user-defined threshold
						//and if the alignment found by blast is below the user-defined threshold
						unsuitedHits.add(hit);
						continue;
					}

					if(SuperGene.containGeneFromSameGenome(sg_query, sg_hit)){
						//SuperGenes of query and hit share a gene from the same strain
						unsuitedHits.add(hit);
						continue;
					}

					if(!SuperGene.appropriateLengthRatioForMerge(sg_query, sg_hit)){
						unsuitedHits.add(hit);
						continue;
					}

				}


				//remove all unsuited hits
				for(BlastHit hit : unsuitedHits){
					hitList.remove(hit);
				}

				//sort the BlastHit descending based on the best bitScore
				Collections.sort(hitList);
				Collections.reverse(hitList);

			}

		}
	}


	private void refineBestBiDirectionalGroups(){

		filterBlastHits();

		HashSet<SuperGene> refinedGroups = new HashSet<SuperGene>();

		Collections.sort(this.query_list);

//		for(SuperGenomifiedGene query : this.adjacenceBlastHitMap.keySet()){
		
		for(SuperGenomifiedGene query : this.query_list){
//	
//			if(!this.adjacenceBlastHitMap.containsKey(query)){
//				System.out.println("What is going on with: " + query.getId());
//			}
			
			SuperGene sg_query = this.panG.getSuperGeneMap().get(query.getPanId());



			LinkedList<BlastHit> hits = this.adjacenceBlastHitMap.get(query);

			if(refinedGroups.contains(sg_query)){
				continue;
			}



			if(hits.size() != 0 && isBestBidirectionalHit(query, hits.getFirst())){

				SuperGene sg_hit = this.panG.getSuperGeneMap().get(hits.getFirst().getHit().getPanId());


				if(refinedGroups.contains(sg_query) || refinedGroups.contains(sg_hit) || sg_query == null || sg_hit == null){
					continue;
				}

				SuperGene.mergeGroups(sg_query, sg_hit);
				refinedGroups.add(sg_query);
				refinedGroups.add(sg_hit);
				this.removeList.add(sg_hit);

			}



		}



	}

	private boolean isBestBidirectionalHit(SuperGenomifiedGene ssg, BlastHit hit){

		
		if(this.adjacenceBlastHitMap.get(hit.getHit()) == null){
			System.out.println(hit.getHit().toString());
			return false;
		}
		
		
		if(this.adjacenceBlastHitMap.get(hit.getHit()).size() == 0){
			return false;
		}

		SuperGenomifiedGene reverseHit = this.adjacenceBlastHitMap.get(hit.getHit()).getFirst().getHit();

		return ssg.getId().equals(reverseHit.getId());

	}

	private SuperGenomifiedGene getBestBidirectionalHit(SuperGenomifiedGene ssg, BlastHit hit){

		if(this.adjacenceBlastHitMap.get(hit.getHit()).size() == 0){
			return null;
		}

		SuperGenomifiedGene reverseHit = this.adjacenceBlastHitMap.get(hit.getHit()).getFirst().getHit();

		if (ssg.getId().equals(reverseHit.getId())){


			return reverseHit;


		}

		return null;

	}

	private void refineGroups(SuperGenomifiedGene query, LinkedList<BlastHit> hits){

		//TODO make sure that the only the representative ge��es are being used
		String q_genomeID = query.getGenomeID();
		String q_panID = query.getPanId();

		SuperGene sg_query = this.panG.getSuperGeneMap().get(query.getPanId());

		LinkedList<BlastHit> candidates = new LinkedList<BlastHit>();

		for(BlastHit h : hits){

			if(h.getHit().getPanId().equals(q_panID)){
				//hit is already in the group
				continue;

			}


			if(h.getHit().getGenomeID().equals(q_genomeID) && h.getHit().getId().equals(query.getId())){

				//refinedGenes.add(h.getHit());
				query.addDuplicate(h);
				continue;
			} 

			SuperGene sg_hit = this.panG.getSuperGeneMap().get(h.getHit().getPanId());

			if(!(SuperGene.containGeneFromSameGenome(sg_query, sg_hit))){

				candidates.add(h);

			}
		}


		for(BlastHit s : candidates){


			//DO THE MAGIC HERE
			SuperGenomifiedGene hit = s.getHit();

			SuperGene hitSG = this.panG.getSuperGeneMap().get(hit.getPanId());

			boolean refineGroups = true;

			if(s.getIdentity() < Parameters.distanceThreshold || SuperGene.containGeneFromSameGenome(sg_query, hitSG)){

				continue;

			}

			for(SuperGenomifiedGene h_ssg : hitSG.getGenes()){

				for(SuperGenomifiedGene q_ssg : sg_query.getGenes()){

					double l1 = (double) q_ssg.getLength() / (double) h_ssg.getLength();
					double l2 = (double) h_ssg.getLength() / (double) q_ssg.getLength();

					double lengthRatio = Math.min(l1,l2);

					refineGroups = refineGroups && lengthRatio >= Parameters.overlapThreshold;

					if(!refineGroups){
						break;
					}
				}
			}

			if(refineGroups){

				SuperGene.mergeGroups(sg_query, hitSG);
				this.removeList.add(hitSG);

			}

		}
	}


	private void refineOrphans(SuperGenomifiedGene query,  LinkedList<BlastHit> hits){


		String q_genomeID = query.getGenomeID();
		String q_panID = query.getPanId();

		SuperGene sg_query = this.panG.getSuperGeneMap().get(query.getPanId());

		LinkedList<BlastHit> candidates = new LinkedList<BlastHit>();

		for(BlastHit h : hits){


			if(h.getHit().getPanId().equals(q_panID)){
				//hit is already in the group
				continue;

			}


			if(h.getHit().getGenomeID().equals(q_genomeID) && h.getHit().getId().equals(query.getId())){

				//refinedGenes.add(h.getHit());
				query.addDuplicate(h);

			} else {

				//	if(!sg_query.getGenomeIDs().contains(h.getHit().getGenomeID()) && !refinedGenes.contains(h.getHit())){

				//	refinedGenes.add(h.getHit());

				candidates.add(h);

			}


		}

		//TODO better way to deal with that

		for(BlastHit s : candidates){

			SuperGenomifiedGene hit = s.getHit();

			SuperGene hitSG = this.panG.getSuperGeneMap().get(hit.getPanId());

			if(!hitSG.getGenomeIDs().contains(query.getGenomeID()) && !query.getRefined()){


				boolean refineable = true;

				for(SuperGenomifiedGene ssg_hit : hitSG.getGenes()){

					double l1 = (double) query.getLength() / (double) ssg_hit.getLength();
					double l2 = (double) ssg_hit.getLength() / (double) query.getLength();
					//				double l1 = (double) query.getGeneLength() / (double) hit.getGeneLength();
					//				double l2 = (double) hit.getGeneLength() / (double) query.getGeneLength();

					double lengthRatio = Math.min(l1,l2);

					refineable = refineable && lengthRatio >= Parameters.overlapThreshold;

				}

				if(refineable && s.getIdentity() >= Parameters.distanceThreshold){

					//				if(lengthRatio >= Parameters.overlapThreshold && s.getIdentity() >= Parameters.distanceThreshold){
					query.setRefined(true);
					hitSG.getGenes().add(query);
					hitSG.getGenomeIDs().add(query.getGenomeID());
					query.setPanId(hitSG.getPanId());
					this.removeList.add(sg_query);

				}

			}


		}



		/*			
			if(!sg_query.getGenomeIDs().contains(s.getHit().getGenomeID()) && !s.getHit().getRefined()){


				SuperGene tmp_g = this.panG.getSuperGeneMap().get(s.getHit().getPanId());





				//only refine orphans
				if(tmp_g.getGenes().size() == 1){

					s.getHit().setRefined(true);

					tmp_g.getGenes().remove(s.getHit());
					tmp_g.getGenomeIDs().remove(s.getHit().getGenomeID());



					this.removeList.add(tmp_g); //this.panG.getSuperGenes().remove(tmp_g);

					sg_query.addRefinedGene(s.getHit());
					sg_query.getGenes().add(s.getHit());
					sg_query.getGenomeIDs().add(s.getHit().getGenomeID());

				}



			}
		 */


	}


}
