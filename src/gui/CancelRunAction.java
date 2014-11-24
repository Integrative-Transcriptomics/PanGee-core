package gui;

import java.awt.event.ActionEvent;

import javax.swing.AbstractAction;
import javax.swing.JOptionPane;

import main.GUIHandler;


public class CancelRunAction extends AbstractAction {


	public CancelRunAction()
	{
		putValue(NAME, "Cancel");
	}
	
	@Override
	public void actionPerformed(ActionEvent arg0)
	{
		try
		{
			if(Mainwin.mainProcess!=null && Mainwin.mainProcess.isAlive())
			{
				Mainwin.mainProcess.stop();
				Mainwin.mainProcess=null;
				GUIHandler.clearCache();
				
				GUIHandler.theMainwin.textAreaConsole.append("\nProcess cancelled!\nWarning: Result files might be incomplete!\n");
			}
		}
		 catch(Exception e)
		{
			e.printStackTrace();
			JOptionPane.showMessageDialog(null, "An error occured while canceling the procedure:\n"+e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
		}
		
	}

}
