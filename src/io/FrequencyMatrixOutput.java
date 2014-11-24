package io;


import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintStream;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;

import main.Initializer;
import datastructure.Genome;
import datastructure.PanGenome;
import datastructure.SuperGene;


public class FrequencyMatrixOutput {

	public static PrintStream out = System.out;
	
	private PanGenome panG;
	private double[][] frequencyMatrix;
	private int[] presentBases;
	private List<Integer> snpPositions;
	private HashSet<Integer> snpPositionSet;
	private HashSet<Integer> coreGeneSnpPositions;
	private String outputDir;
	
	private static final String wholeFrequencyMatrix = "wholePanGenomeFrequencyMatrix.txt";
	private static final String coreGenomeFrequencyMatrix = "coreGenomeFrequencyMatrix.txt";
	private static final String coreGenesFrequencyMatrix = "coreGenesFrequencyMatrix.txt";
	private static final String snpFile = "snp_file.txt";
	private static final String coreSnpFile = "coregene_snp.txt";
	
	
	/*
	 * Okay here is the deal. The profileMatrix is of dimension int[sizeOfSuperG][5]
	 * And the ordering of the int[5] array is the following:
	 * 
	 * int[0] stands for the number of the occurrence of base A = Adenin
	 * int[1] stands for the number of the occurrence of base T = Thymin
	 * int[2] stands for the number of the occurrence of base G = Guanin
	 * int[3] stands for the number of the occurrence of base C = Cytosin
	 * int[4] stands for the number of any other symbol N = aNy other symbol
	 * 
	 * Gaps are not included in the Frequency
	 * 
	 */


	/**
	 * Constructor for the FrequencyMatrix class. This class supports basic functionalities to write
	 * 
	 * @param panG
	 */
	public FrequencyMatrixOutput(String outputDir, PanGenome panG){

		this.out = Initializer.out;
		
		this.panG = panG;
		this.frequencyMatrix = new double[panG.getSuperG().getAlignmentLength()+1][5];
		this.presentBases = new int[panG.getSuperG().getAlignmentLength()+1];
		this.snpPositions = new LinkedList<Integer>();
		this.coreGeneSnpPositions = new HashSet<Integer>();
		this.snpPositionSet = new HashSet<Integer>();
		
		this.outputDir = outputDir + "FrequencyMatrices/";
		
		File direct = new File(this.outputDir);
		boolean success = direct.mkdirs();
		if (success) {
			out.println("Directory: " + "FrequencyMatrices/" + " created");
		}
		
		
	}


	public void getAllFrequencyMatrices() throws Exception{

		calculateFrequencyMatrix();
		printFrequencyMatrix();
		printCoreGenomeFrequencyMatrix();
		printCoreGenesFrequencyMatrix();
		printSNPTable();
		
	}
	
	public void calculateFrequencyMatrix(){

		for(int i = 1; i < this.panG.getSuperG().getAlignmentLength(); i++){

			int[] tmp = new int[5];

			for(int j=1; j <= this.panG.getGenomes().size(); j++){

				Genome g = this.panG.getGenomes().get(String.valueOf(j));
				//			for(Genome g : this.panG.getGenomes().values()){

				int pos = this.panG.getSuperG().getAllFromSuperG().get(g.getGenomeID())[i];

				if(pos != 0){

					char c;

					//plus strand
					if(pos > 0){

						c = g.getSequence().charAt(pos -1);

						//minus strand	
					} else {

						c = complementaryBase(g.getSequence().charAt(Math.abs(pos) -1));

					}

					this.presentBases[i] += 1;
					//remember the deal we made?
					if (c == 'A') {
						tmp[0]++;
					} else if (c == 'T') {
						tmp[1]++;
					} else if (c == 'G') {
						tmp[2]++;
					} else if (c == 'C') {
						tmp[3]++;
					} else {
						tmp[4]++;
					}


				}

				addToFrequencyMatrix(tmp,i);
			}

		}



	}


	private void addToFrequencyMatrix(int[] tmp_counts, int i) {

		double[] frequency = this.frequencyMatrix[i];

		double max = 0;

		for(int j = 0;  j< tmp_counts.length; j++){
			frequency[j] = (double) tmp_counts[j]/ (double) this.presentBases[i];

			if(frequency[j] > max){

				max = frequency[j];

			}

		}

		if (this.presentBases[i] == this.panG.getGenomes().size() && max != 1.0 && tmp_counts[4] == 0){
 
			snpPositions.add(i);
			snpPositionSet.add(i);
		}

	}


	public void printFrequencyMatrix() throws IOException {
		
		BufferedWriter bw = new BufferedWriter(new FileWriter(outputDir + wholeFrequencyMatrix));
		//wholeFrequencyMatrix

		bw.write("pos\tA\tT\tG\tC\tN\n");


		for(int i = 1; i < this.frequencyMatrix.length; i++){

			bw.write(i + "\t");
			for(int j = 0; j < this.frequencyMatrix[i].length; j++){

				if(j != this.frequencyMatrix[i].length -1){

					bw.write(this.frequencyMatrix[i][j] + "\t");

				} else {

					bw.write(this.frequencyMatrix[i][j] + "\n");

				}
			}

		}
		
		bw.flush();
		bw.close();

	}

	public void printCoreGenomeFrequencyMatrix()throws IOException{

		BufferedWriter bw = new BufferedWriter(new FileWriter(outputDir + coreGenomeFrequencyMatrix));

		bw.write("pos\tA\tT\tG\tC\tN\n");

		for(int i = 0; i < this.frequencyMatrix.length; i++){

			if(this.presentBases[i] != this.panG.getGenomes().size()){
				continue;
			}

			bw.write(i + "\t");
			for(int j = 0; j < this.frequencyMatrix[i].length; j++){

				if(j != this.frequencyMatrix[i].length -1){

					bw.write(this.frequencyMatrix[i][j] + "\t");

				} else {

					bw.write(this.frequencyMatrix[i][j] + "\n");

				}
			}
		}
		
		bw.flush();
		bw.close();
		
	}


	public void printCoreGenesFrequencyMatrix()throws IOException{

		BufferedWriter bw = new BufferedWriter(new FileWriter(outputDir + coreGenesFrequencyMatrix));

		
		for(SuperGene sg : this.panG.getSuperGenes()){

			int length = sg.getEnd() - sg.getStart() +1;

			if(length > 5000 || sg.getGenes().size() != this.panG.getGenomes().size()){
				continue;
			}

			bw.write(sg.getId() + "\n");

			bw.write("pos\tA\tT\tG\tC\tN\n");
			for(int i = sg.getStart(); i <= sg.getEnd(); i++){

				if(snpPositionSet.contains(i)){
					coreGeneSnpPositions.add(i);
				}
				
				bw.write(i + "\t");
				
				for(int j = 0; j < this.frequencyMatrix[i].length; j++){

					if(j != this.frequencyMatrix[i].length -1){

						bw.write(this.frequencyMatrix[i][j] + "\t");

					} else {

						bw.write(this.frequencyMatrix[i][j] + "\n");

					}
				}
			}

			bw.write("=\n");
		}
		
		bw.flush();
		bw.close();
		
	}


	public void printSNPTable()throws IOException{
		
		BufferedWriter bw = new BufferedWriter(new FileWriter(outputDir + snpFile));
		BufferedWriter bw2 = new BufferedWriter(new FileWriter(outputDir + coreSnpFile));
		
		bw.write("pos\t");
		bw2.write("pos\t");
		for(int j=1; j <= this.panG.getGenomes().size(); j++){
			
			if(j !=  this.panG.getGenomes().size()){
				bw.write(this.panG.getGenomes().get(String.valueOf(j)).getGenomeID() + "\t");
				bw2.write(this.panG.getGenomes().get(String.valueOf(j)).getGenomeID() + "\t");
			} else {
				bw.write(this.panG.getGenomes().get(String.valueOf(j)).getGenomeID() + "\n");
				bw2.write(this.panG.getGenomes().get(String.valueOf(j)).getGenomeID() + "\n");
			}
		}
		
		for(Integer i : snpPositions){
	
			bw.write(i + "\t");
			if(coreGeneSnpPositions.contains(i)) bw2.write(i + "\t");
			for(int j=1; j <= this.panG.getGenomes().size(); j++){

				Genome g = this.panG.getGenomes().get(String.valueOf(j));
			
				
				int pos = this.panG.getSuperG().getAllFromSuperG().get(g.getGenomeID())[i];

					char c;

					//plus strand
					if(pos > 0){

						c = g.getSequence().charAt(pos -1);

					//minus strand	
					} else {

						c = complementaryBase(g.getSequence().charAt(Math.abs(pos) -1));

					}

					if(j != this.panG.getGenomes().size()){
						bw.write(c + "\t");
						if(coreGeneSnpPositions.contains(i)) bw2.write(c + "\t");
					} else {
						bw.write(c + "\n");
						if(coreGeneSnpPositions.contains(i)) bw2.write(c + "\n");
					}
						
						
			}
		}
		
		bw.flush();
		bw.close();
		
		bw2.flush();
		bw2.close();
		
	}
	
	private static char complementaryBase(char c){

		if (c == 'A') return 'T'; 
		if (c == 'T') return 'A';
		if (c == 'G') return 'C';
		if (c == 'C') return 'G';
		else return 'N';

	}

}
