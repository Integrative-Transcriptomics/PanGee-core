package gui;

import java.awt.event.ActionEvent;
import java.io.File;

import javax.swing.AbstractAction;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;

import main.GUIHandler;

public class LoadConfigAction extends AbstractAction {


	public LoadConfigAction()
	{
		putValue(NAME, "Load");
	}
	
	@Override
	public void actionPerformed(ActionEvent arg0)
	{
		JFileChooser fc = new JFileChooser(Mainwin.lastFilePath);
		fc.setFileSelectionMode(JFileChooser.FILES_ONLY);
		
		File saveFile;

		if(fc.showOpenDialog(null) == JFileChooser.APPROVE_OPTION)
		{
			saveFile = fc.getSelectedFile();
			Mainwin.lastFilePath = fc.getSelectedFile().getParent();
		}
		else
		{
			return;
		}
		
		try
		{
			GUIHandler.theMainwin.loadConfigValues(saveFile);
		}
		catch(Throwable e)
		{
			e.printStackTrace();
			JOptionPane.showMessageDialog(null, "An error occured:\n"+e.toString(), "ERROR", JOptionPane.ERROR_MESSAGE);
		}
		
		
	}

}
