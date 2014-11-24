package io;

import io.snapshot.Snapshot;

import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.io.PrintStream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

import main.Initializer;
import datastructure.PanGenome;

public class ExportPanGee {
	
	private PrintStream out;
	private String outputDirectory;
	private final String archiveName = "snapshot.pangee";
	private String suffix;
	private PanGenome panG;
	
	
	
	public ExportPanGee(String outputDirectory, PanGenome panG){
		this.out = Initializer.out;
		this.outputDirectory = outputDirectory;
		this.panG = panG;
	}
	
	public ExportPanGee(String outputDirectory, String suffix, PanGenome panG){
		this.out = Initializer.out;
		this.suffix = suffix;
		this.outputDirectory = outputDirectory;
		this.panG = panG;
	}
	
	public void export() throws Exception{
		
		String filename;
		
		if(suffix != null){
		
			filename = outputDirectory + "snapshot_" + suffix + ".pangee";
			
		} else {
			
			 filename = outputDirectory + archiveName;
		
		}
		
		
		
		ZipOutputStream zout = new ZipOutputStream(new FileOutputStream(filename));
		
		zout.putNextEntry(new ZipEntry(panG.getName() + ".superGenes"));
		
		Snapshot snap = Snapshot.getNewestVersion(panG);
		
		snap.write(zout);
		
		zout.closeEntry();
		
		
		zout.finish();
		zout.close();
		out.println("Saving Snapshot to : " + outputDirectory);
	}
	
	

}
