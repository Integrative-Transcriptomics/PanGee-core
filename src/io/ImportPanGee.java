package io;

import io.snapshot.Snapshot;

import java.io.FileInputStream;
import java.io.PrintStream;
import java.util.HashMap;
import java.util.zip.ZipInputStream;

import main.Initializer;
import datastructure.PanGenome;

public class ImportPanGee {

	private PrintStream out = System.out;
	private String snapshotFileLocation;
	private PanGenome panG;
	private HashMap<String, String> panIdMap =  new HashMap<String, String>(); 
	
	public ImportPanGee(String snapshotFileLocation, PanGenome panG){
		this.out = Initializer.out;
		this.snapshotFileLocation = snapshotFileLocation;
		this.panG = panG;
	}

	
	public void importPanGee() throws Exception{
		
		
		String filename = snapshotFileLocation; //+ archiveName;
		
		ZipInputStream zin = new ZipInputStream(new FileInputStream(filename));
		
		zin.getNextEntry();//new ZipEntry(panG.getName() + ".superGenes"));
		
		Snapshot snap = Snapshot.getNewestVersion(panG);
		
		this.panG = snap.read(zin, panG, panIdMap);
		
		zin.closeEntry();
		
		zin.close();
		
		out.println("Snapshot was successfully loaded!");
	}


	public PanGenome getPanGee() {
		return this.panG;
	}
}
