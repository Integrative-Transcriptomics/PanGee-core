package gui;

import java.awt.event.ActionEvent;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PipedInputStream;
import java.io.PipedOutputStream;
import java.io.PrintStream;

import javax.swing.AbstractAction;
import javax.swing.JOptionPane;

import main.Config;
import main.GUIHandler;

public class RunFromGuiAction extends AbstractAction {

	public RunFromGuiAction()
	{
		putValue(NAME, "Run");
	}
	
	@Override
	public void actionPerformed(ActionEvent arg0)
	{
		boolean somethingWrong = GUIHandler.theMainwin.checkConfig();
		
		if(somethingWrong)
			return;
		
		PipedOutputStream out = new PipedOutputStream();
		try {
			GUIHandler.theMainwin.consoleReader = new InputStreamReader(new PipedInputStream(out));
		} catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		GUIHandler.theMainwin.consoleStream = new PrintStream(out);
		
		GUIHandler.out = GUIHandler.theMainwin.consoleStream;

		Config.setConfig(GUIHandler.theMainwin.getConfigValues());
		
		try
		{
			Mainwin.mainProcess = new Thread(new Runnable() {
				
				@Override
				public void run() {
					
					try {
						GUIHandler.run();
						GUIHandler.out.close();
						Mainwin.mainProcess=null;
					} catch (Throwable e) {
						GUIHandler.out.close();
						Mainwin.mainProcess=null;
						
						if(e instanceof ThreadDeath)
						{
							throw (ThreadDeath) e;
						}
						
						e.printStackTrace();
					
						//catch some standard errors
						if(e instanceof OutOfMemoryError)
							JOptionPane.showMessageDialog(null, "The main process run out of memory!\n"+Runtime.getRuntime().maxMemory()/1000000+" MByte were available. This was insufficient.\nIf your system has more RAM, you can increase the Java heap space.\nError details:\n"+e.toString(), "ERROR", JOptionPane.ERROR_MESSAGE);
						else
							JOptionPane.showMessageDialog(null, "An error occured:\n"+e.toString(), "ERROR", JOptionPane.ERROR_MESSAGE);
					}
				}
			});
			Mainwin.mainProcess.start();
			
			new Thread(new Runnable() {
				
				@Override
				public void run()
				{
					try {
						for(int c=GUIHandler.theMainwin.consoleReader.read(); c!=-1; c=GUIHandler.theMainwin.consoleReader.read())
						{
							GUIHandler.theMainwin.textAreaConsole.append(Character.toString((char)c));
						}
						GUIHandler.theMainwin.consoleReader.close();
					} catch (IOException e) {
						e.printStackTrace();
						//JOptionPane.showMessageDialog(null, "An error occured:\n"+e.toString(), "ERROR", JOptionPane.ERROR_MESSAGE);
						String s = "Connection between main process and user interface lost!\nMain process might have terminated unexpectedly.\nDetails:\n"+e.toString();
						JOptionPane.showMessageDialog(null, s, "ERROR", JOptionPane.ERROR_MESSAGE);
					}
				}
			}).start();
			
		} catch (Throwable e)
		{
			e.printStackTrace();
			JOptionPane.showMessageDialog(null, "An error occured:\n"+e.toString(), "ERROR", JOptionPane.ERROR_MESSAGE);
		}

	}

}
