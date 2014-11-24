package io.xmfaExport;

import java.io.BufferedWriter;
import java.io.FileWriter;

import datastructure.Genome;
import datastructure.PanGenome;
import datastructure.SuperGene;
import datastructure.SuperGenomifiedGene;

public class XMFACore implements IXMFAExporter{


	private PanGenome panG;
	private boolean[] coreRegionArray;
	
	private final String coreGenomeOutputFileName = "CoreGenome.xmfa";
	private final String coreGenesOutputFileName = "CoreGenes.xmfa";

	public XMFACore(PanGenome panG){

		this.panG = panG;
		this.coreRegionArray = panG.getSuperG().getCoreRegionArray();
	}


	public void exportGeneXMFA(String outputDir) throws Exception{
		BufferedWriter bw = new BufferedWriter(new FileWriter(outputDir + coreGenesOutputFileName));
		bw.write("#FormatVersion Mauve1\n");
		bw.write("#Created with PanGee\n");
		bw.write("#Number of Sequences:\t" + this.panG.getGenomes().size());
		int[] bases_in_genome = new int[this.panG.getGenomes().size()];



		for(SuperGene sg : this.panG.getSuperGenes()){

			int length = sg.getEnd() - sg.getStart() +1;

			if(length > 5000 || sg.getGenes().size() != this.panG.getGenomes().size()){
				continue;
			}

			int j = 0;

			for(SuperGenomifiedGene ssg : sg.getGenes()){

				int start = bases_in_genome[Integer.valueOf(ssg.getGenomeID()) -1];

				bw.write("\n> "+ssg.getGenomeID()+":"+ (start + 1) +"-"+ (start +length) +" + " + panG.getGenomes().get(ssg.getGenomeID()).getAlterID() + "\n");



				int[] fromSuper = this.panG.getSuperG().getAllFromSuperG().get(ssg.getGenomeID());

				Genome g = this.panG.getGenomes().get(ssg.getGenomeID());

				j = 0;

			
				for(int i = sg.getStart(); i <= sg.getEnd(); i++){

					if(fromSuper[i] != 0){


						if(fromSuper[i] > 0){
							bw.write(g.getSequence().charAt(Math.abs(fromSuper[i]) -1));
						} else {
							char base = g.getSequence().charAt(Math.abs(fromSuper[i]) -1);
							bw.write(complementaryBase(base));
						}
						
						bases_in_genome[Integer.valueOf(ssg.getGenomeID()) -1] += 1;



					} else {

						bw.write('-');
					}

					j++;
			
					if(j%80==0){
						bw.write("\n");
					}

				}
			}

			if(j%80 !=0){
				bw.write("\n=");
			} else {
				bw.write("=");
			}
			
		}
		
		bw.flush();
		bw.close();
	}

	public void exportGenomeXMFA(String outputDir) throws Exception{

		BufferedWriter bw = new BufferedWriter(new FileWriter(outputDir + coreGenomeOutputFileName));
		bw.write("#FormatVersion Mauve1\n");
		
		for(int i = 1; i<=this.panG.getGenomes().size(); i++){
			
			bw.write("#Sequence" + i + "File\t" + this.panG.getGenomes().get(String.valueOf(i)).getAlterID() + ".fna\n"  );
			bw.write("#Sequence"+ i +"Format\tFastA\n");
			
		}
		
		int pos = 0;

		for(int i = 0; i<coreRegionArray.length; i++){

			if(coreRegionArray[i]){

				pos++;

			}

		}

		int j = 0;

		for(Genome g : this.panG.getGenomes().values()){
			
			bw.write("\n> "+g.getGenomeID()+":1-"+pos+" + " + g.getAlterID() + ".fna" +"\n");
			int[] fromSuper = this.panG.getSuperG().getAllFromSuperG().get(g.getGenomeID());

			j= 0;

			for(int i = 0; i< this.coreRegionArray.length; i++){

				if(this.coreRegionArray[i]){

					if(fromSuper[i] > 0){
						bw.write(g.getSequence().charAt(Math.abs(fromSuper[i]) -1));
					} else {
						char base = g.getSequence().charAt(Math.abs(fromSuper[i]) -1);
						bw.write(complementaryBase(base));
					}
					j++;

					if(j%80==0){
						bw.write("\n");
					}
				}

			}
		}

		if(j%80 !=0){
			bw.write("\n=");
		} else {
			bw.write("=");
		}

		bw.flush();
		bw.close();
		
	}

	private static char complementaryBase(char c){
		
		if (c == 'A') return 'T'; 
		if (c == 'T') return 'A';
		if (c == 'G') return 'C';
		if (c == 'C') return 'G';
		else return 'N';
			
	}
	
}
