package EDGAR;

import java.io.IOException;

import datastructure.PanGenome;
import io.PanGeeReader;

public class EDGARComparision {
	
	public static void compare(String file_pangee, String file_edgar) throws IOException{
		
		
		PanGenome panGee = PanGeeReader.read(file_pangee);
		PanGenome EDGAR = PanGeeReader.read(file_edgar);
		
		
		
		
		
	}
	

}
