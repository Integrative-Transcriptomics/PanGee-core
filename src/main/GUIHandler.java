package main;

import java.io.PrintStream;

import gui.Mainwin;

public class GUIHandler {

	
	public static Mainwin theMainwin;
	public static PrintStream out = null;
	public static String programInfo = "PanGee v0.1.1 beta  --  built 2016/01/26  --  http://it.inf.uni-tuebingen.de\n\n";  

	
	public static int i(boolean b)
	{
		if(b)
			return(1);
		return(0);
	}
	
	public static void clearCache()
	{
		//System.err.println("Cache clear!");
	}
	
	public static void run() throws Exception
	{
		
		Initializer.runFromGUI(theMainwin.getConfigValues());
		//System.err.println("Cache clear!");
	}
	
	
}
