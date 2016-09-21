package io.xmfaExport;

import java.io.BufferedWriter;
import java.io.FileWriter;

import datastructure.Genome;
import datastructure.PanGenome;
import datastructure.SuperGene;
import datastructure.SuperGenomifiedGene;

public class XMFADispensable implements IXMFAExporter{

	private PanGenome panG;
	private boolean[] coreRegionArray;

	private final String dispensableGenomeOutputFileName = "dispensableGenes";
	private final String dispensableWithoutCoreGenomeOutputFileName = "dispensableGenesWithoutCore";
	private final String multiFastaOutputFileName = "multifasta";

	public XMFADispensable(PanGenome panG){

		this.panG = panG;
		this.coreRegionArray = panG.getSuperG().getCoreRegionArray();
	}

	/**
	 * Export of all SuperGenes. The output file contains all aligned genes. If a strain in the SuperGene is absent the respectively alignment contains gaps for the strain.
	 * Also, SuperGenes larger than 5000bp are ignored 
	 * 	
	 */
	public void exportGeneXMFA(String outputDir) throws Exception{

		BufferedWriter bw = new BufferedWriter(new FileWriter(outputDir + dispensableGenomeOutputFileName + ".xmfa"));
		bw.write("#FormatVersion Mauve1\n");
		bw.write("#Created with PanGee\n");
		bw.write("#Number of Sequences:\t" + this.panG.getGenomes().size());
		int[] bases_in_genome = new int[this.panG.getGenomes().size()];
		//		for(int i  = 0 ; i<bases_in_genome.length; i++){
		//			
		//			bases_in_genome[i] = 1; 
		//		}




		for(SuperGene sg : this.panG.getSuperGenes()){

			int length = sg.getEnd() - sg.getStart() +1;

			if(length > 5000){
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




	public void exportGeneXMFAWithoutCore(String outputDir) throws Exception{


		BufferedWriter bw = new BufferedWriter(new FileWriter(outputDir + dispensableWithoutCoreGenomeOutputFileName + ".xmfa"));
		bw.write("#FormatVersion Mauve1\n");
		bw.write("#Created with PanGee");
		int[] bases_in_genome = new int[this.panG.getGenomes().size()];

		//		for(int i  = 0 ; i<bases_in_genome.length; i++){
		//			
		//			bases_in_genome[i] = 1; 
		//		}


		for(SuperGene sg : this.panG.getSuperGenes()){

			int length = sg.getEnd() - sg.getStart() +1;

			if(length > 5000 || sg.getGenes().size() == this.panG.getGenomeMap().size()){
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


			for(Genome genomes : this.panG.getGenomes().values()){

				if(!sg.getGenomeIDs().contains(genomes.getGenomeID())){

					j = 0;
					bw.write("\n> "+genomes.getGenomeID()+":"+ bases_in_genome[Integer.valueOf(genomes.getGenomeID()) -1] +"-"+ bases_in_genome[Integer.valueOf(genomes.getGenomeID()) -1] +" + " + genomes.getAlterID() + "\n");

					for(int i = sg.getStart(); i <= sg.getEnd(); i++){


						bw.write('-');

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
		}
		bw.flush();
		bw.close();



	}


	@Override
	public void exportGenomeXMFA(String outputDIR) throws Exception {
		// TODO Auto-generated method stub

	}


	public void exportDispensableGenesMultiFasta(String outputDir) throws Exception {

		BufferedWriter bw = new BufferedWriter(new FileWriter(outputDir + dispensableGenomeOutputFileName + ".fasta"));
		//		bw.write("#FormatVersion Mauve1\n");
		//		bw.write("#Created with PanGee\n");
		//		bw.write("#Number of Sequences:\t" + this.panG.getGenomes().size());

		int j = 0;

		//for all genomes
		for(int gid = 1; gid<= this.panG.getGenomes().size(); gid++){

			j = 0;
			String tmp_genomeID = String.valueOf(gid);

			if(gid>1){
				bw.write("\n");
			}

			bw.write("> " + tmp_genomeID + "|" +this.panG.getGenomes().get(tmp_genomeID).getAlterID() + "\n");

			//overall superGenes
			for(SuperGene sg : this.panG.getSuperGenes()){


				int length = sg.getEnd() - sg.getStart() +1;

				if(length > 5000){
					continue;
				}

				//case that the superGene contains a gene with the temporary genomeID
				if(sg.getGenomeIDs().contains(tmp_genomeID)){


					int[] fromSuper = this.panG.getSuperG().getAllFromSuperG().get(tmp_genomeID);

					Genome g = this.panG.getGenomes().get(tmp_genomeID);


					for(int i = sg.getStart(); i <= sg.getEnd(); i++){

						if(fromSuper[i] != 0){

							if(fromSuper[i] > 0){
								bw.write(g.getSequence().charAt(Math.abs(fromSuper[i]) -1));
							} else {
								char base = g.getSequence().charAt(Math.abs(fromSuper[i]) -1);
								bw.write(complementaryBase(base));
							}


						} else {

							bw.write('-');
						}

						j++;

						if(j%80==0){
							bw.write("\n");
						}

					}

					//case that the superGene DO NOT contain a gene with the temporary genomeID				
				} else {


					for(int i = sg.getStart(); i <= sg.getEnd(); i++){

						bw.write('-');

						j++;

						if(j%80==0){
							bw.write("\n");
						}

					}


				}


			}
		}	

		bw.flush();
		bw.close();
	}

	public void exportDispensableGenesMultiFastaWithoutCore(String outputDir) throws Exception {

		BufferedWriter bw = new BufferedWriter(new FileWriter(outputDir + dispensableWithoutCoreGenomeOutputFileName + ".fasta"));
		//		bw.write("#FormatVersion Mauve1\n");
		//		bw.write("#Created with PanGee\n");
		//		bw.write("#Number of Sequences:\t" + this.panG.getGenomes().size());

		int j = 0;

		//for all genomes
		for(int gid = 1; gid<= this.panG.getGenomes().size(); gid++){

			j = 0;
			String tmp_genomeID = String.valueOf(gid);

			if(gid>1){
				bw.write("\n");
			}

			bw.write("> " + tmp_genomeID + "|" +this.panG.getGenomes().get(tmp_genomeID).getAlterID() + "\n");

			//overall superGenes
			for(SuperGene sg : this.panG.getSuperGenes()){


				int length = sg.getEnd() - sg.getStart() +1;

				if(length > 5000 || sg.getGenes().size() == this.panG.getGenomes().size()){
					continue;
				}

				//case that the superGene contains a gene with the temporary genomeID
				if(sg.getGenomeIDs().contains(tmp_genomeID)){


					int[] fromSuper = this.panG.getSuperG().getAllFromSuperG().get(tmp_genomeID);

					Genome g = this.panG.getGenomes().get(tmp_genomeID);


					for(int i = sg.getStart(); i <= sg.getEnd(); i++){

						if(fromSuper[i] != 0){

							if(fromSuper[i] > 0){
								bw.write(g.getSequence().charAt(Math.abs(fromSuper[i]) -1));
							} else {
								char base = g.getSequence().charAt(Math.abs(fromSuper[i]) -1);
								bw.write(complementaryBase(base));
							}


						} else {

							bw.write('-');
						}

						j++;

						if(j%80==0){
							bw.write("\n");
						}

					}

					//case that the superGene DO NOT contain a gene with the temporary genomeID				
				} else {


					for(int i = sg.getStart(); i <= sg.getEnd(); i++){

						bw.write('-');

						j++;

						if(j%80==0){
							bw.write("\n");
						}

					}


				}


			}
		}	

		bw.flush();
		bw.close();
	}


	public void exportXMFAasMultiFasta(String outputDir) throws Exception {


		BufferedWriter bw = new BufferedWriter(new FileWriter(outputDir + multiFastaOutputFileName + ".fasta"));


		int j = 0;

		//for all genomes
		for(int gid = 1; gid<= this.panG.getGenomes().size(); gid++){

			j = 0;
			String tmp_genomeID = String.valueOf(gid);

			if(gid>1){
				bw.write("\n");
			}

			bw.write("> " + tmp_genomeID + "|" +this.panG.getGenomes().get(tmp_genomeID).getAlterID() + "\n");

			int[] fromSuper = this.panG.getSuperG().getAllFromSuperG().get(tmp_genomeID);

			Genome g = this.panG.getGenomes().get(tmp_genomeID);


			for(int i = 0; i < fromSuper.length; i++){

				if(fromSuper[i] != 0){

					if(fromSuper[i] > 0){
						bw.write(g.getSequence().charAt(Math.abs(fromSuper[i]) -1));
					} else {
						char base = g.getSequence().charAt(Math.abs(fromSuper[i]) -1);
						bw.write(complementaryBase(base));
					}


				} else {

					bw.write('-');
				}

				j++;

				if(j%80==0){
					bw.write("\n");
				}

			}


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
