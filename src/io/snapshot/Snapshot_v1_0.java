package io.snapshot;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.concurrent.TimeUnit;

import main.Parameters;
import datastructure.Gene;
import datastructure.PanGenome;
import datastructure.SuperGene;
import datastructure.SuperGenomifiedGene;

public class Snapshot_v1_0 extends Snapshot{
	
	protected PanGenome panG;
	
	public Snapshot_v1_0() {
	}

	public Snapshot_v1_0(PanGenome panGenome){
		this();
		setPanGenome(panGenome);
		
	}
	
	@Override
	protected String supportedVersion() {
		return "$$ PanGee-Snapshot v1.0 $$";
	}
	
	
	public void write(final OutputStream ostr) throws Exception {
	
		write_SuperGenes(new BufferedWriter(new OutputStreamWriter(ostr)));				
	}
	
	
	protected void write_SuperGenes(BufferedWriter bw) throws Exception{
		
		for(SuperGene sg : panG.getSuperGenes()){
			
			bw.write(sg.toStringForSnapshot());
			
			
		}
		
		bw.flush();
	}

	@Override
	public void setPanGenome(PanGenome panGenome) {
		this.panG = panGenome;
	}


	public PanGenome construct_PanGenome(BufferedReader br, PanGenome panG,  HashMap<String, String> panIdMap) throws Exception {

		String line = "";
		
		LinkedList<String> lines = new LinkedList<String>();
		
		while((line = br.readLine()) != null){
			
			lines.add(line);
			
		}
		
		
		MyRunnableReader sa = new MyRunnableReader(lines,panG,panIdMap);

		Thread[] threadPool = new Thread[Parameters.threads];

		for (int j = 0; j < threadPool.length;j++){

			threadPool[j] = new Thread(sa);

			threadPool[j].start();


		}

		for (int j = 0; j < threadPool.length;j++){


			threadPool[j].join();

		}

		threadPool = null;
		
		return panG;
		
	}

	private void parseLine(String line, PanGenome panG, HashMap<String,String> panIdMap){
		

		String[] tmp = line.split(";");
		
		if(tmp.length != 9){
			System.err.println("Something went wrong while importing data!");
			System.exit(1);
		}
		
		String genes = tmp[7];
		String genome_ids = tmp[8];
		
		String pan = tmp[0].split(":")[1];
		String consensusDescription = tmp[6].split(":")[1].replace("/", ";").replace("#",":");
		String name = "";//tmp[1].split(":")[1];
		
		//check if name is available
		if(tmp[1].split(":").length == 1){
			name ="";
		} else {
			name = tmp[1].split(":")[1];
		}
		
		String[] gene_names = genes.split("<")[1].replace(">","").split(",");
		
		String[] ids = genome_ids.split("<")[1].replace(">","").split(",");
		
		LinkedList<Gene> list_genes = new LinkedList<Gene>();
		
		for(int i = 0; i<gene_names.length; i++){
			
			Gene g = panG.getGenomes().get(ids[i]).getGene(gene_names[i]);
			g.setPanId(pan);
			g.setConsensusDescription(consensusDescription);
			g.setConsensusName(name);
			list_genes.add(g);
			synchronized (panIdMap) {
				panIdMap.put(g.getId(), pan);
			}
			
			
		}
			
		LinkedList<SuperGenomifiedGene> list_ssg = new LinkedList<SuperGenomifiedGene>();	
		LinkedList<String> list_ids = new LinkedList<String>();	
		
		for(int i = 0; i<list_genes.size(); i++){
			
			SuperGenomifiedGene ssg = panG.getSuperG().superGenomifyGeneToSuperGenomifiedGene(
					ids[i], list_genes.get(i), false);
			
			ssg.setPanId(pan);
			ssg.setConsensusDescription(consensusDescription);
			ssg.setConsensusName(name);
			list_ssg.add(ssg);
			list_ids.add(ids[i]);
			
		}
		
		
		
		
		String type = tmp[2].split(":")[1];
		int start = Integer.valueOf(tmp[3].split(":")[1]);
		int end = Integer.valueOf(tmp[4].split(":")[1]);
		char strand =  tmp[5].split(":")[1].charAt(0);
		

		
		SuperGene sg = new SuperGene("super", "super", pan, name, type, start, end, strand, consensusDescription, list_ssg, list_ids);
		sg.setPanId(pan);
		sg.setConsensusDescription(consensusDescription);
		sg.setConsensusName(name);
		synchronized (panG) {
			panG.getSuperGenes().add(sg);
		}
		
		
	}
	
	/**
	 * parallelization of reading the snapshot file
	 */
	private class MyRunnableReader implements Runnable {

		LinkedList<String> lines;
		PanGenome panG;
		HashMap<String, String> panIdMap;

		public MyRunnableReader(LinkedList<String> lines, PanGenome panG,  HashMap<String, String> panIdMap){
			this.lines = lines;
			this.panG = panG;
			this.panIdMap = panIdMap;
		}

		public void run(){
			
			while(lines.size()>0){
				
				String tmp;
				
				synchronized (lines) {

					//get first entry and remove it from the list
					if(lines.size()>0){
						tmp = lines.getFirst();
						lines.removeFirst();
					} else {
						break;
					}
				}
				
				if(tmp!=null){
				parseLine(tmp, panG, panIdMap);
				} else {
					break;
				}
			}
			
		}
	}
	
	
	@Override
	public PanGenome read(final InputStream in, PanGenome panG, HashMap<String, String> panIdMap) throws Exception {
		
		return construct_PanGenome(new BufferedReader(new InputStreamReader(in)), panG,panIdMap);
	
		

	}
}
