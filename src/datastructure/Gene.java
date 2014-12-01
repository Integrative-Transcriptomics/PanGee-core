package datastructure;

public class Gene {

	
	public String geneID;
	public String groupID;
	public String description;
	
	
	public Gene(String geneID, String groupID){
		
		this.geneID = geneID;
		this.groupID = groupID;
		
	}
	
	public Gene(String geneID, String groupID, String decription){
		
		this.geneID = geneID;
		this.groupID = groupID;
		this.description = decription;
		
	}
	
	
	/**
	 * 
	 * @param Gene g1
	 * @param Gene g2
	 * @return Returns true if and only if the two genes have the same geneID
	 */
	public static boolean  sameGenes(Gene g1, Gene g2) {
		
		return g1.geneID.equals(g2.geneID);
		
	}
	
}
