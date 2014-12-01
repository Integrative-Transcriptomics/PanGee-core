package datastructure;

import java.util.HashMap;
import java.util.LinkedList;

public class PanGenome {

	public String program;
	public HashMap<String, OrthologousGeneGroup> GroupIDtoGroup;
	public HashMap<OrthologousGeneGroup, String> GroupToGrouID;
	public LinkedList<OrthologousGeneGroup> orthos;

	
	public PanGenome(String program){
		
		this.program = program;
		
	}
	
	public void addData(HashMap<String, OrthologousGeneGroup> GroupIDtoGroup, HashMap<OrthologousGeneGroup, String> GroupToGrouID, LinkedList<OrthologousGeneGroup> orthos){
		
		this.GroupIDtoGroup = GroupIDtoGroup;
		this.GroupToGrouID = GroupToGrouID;
		this.orthos = orthos;
		
	}
}
