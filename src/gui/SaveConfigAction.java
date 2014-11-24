package gui;

import java.awt.event.ActionEvent;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

import javax.swing.AbstractAction;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;

import main.GUIHandler;

public class SaveConfigAction extends AbstractAction {


	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	public SaveConfigAction()
	{
		putValue(NAME, "Save");
	}
	
	@Override
	public void actionPerformed(ActionEvent arg0)
	{
		JFileChooser fc = new JFileChooser(Mainwin.lastFilePath);
		fc.setFileSelectionMode(JFileChooser.FILES_ONLY);
		
		File saveFile;

		if(fc.showSaveDialog(null) == JFileChooser.APPROVE_OPTION)
		{
			saveFile = fc.getSelectedFile();
			Mainwin.lastFilePath = fc.getSelectedFile().getParent();
			
			//overwrite
			if(saveFile.exists())
			{
				if(JOptionPane.showConfirmDialog(null, "Overwrite existing file?", "File already exists.", JOptionPane.YES_NO_OPTION) == JOptionPane.NO_OPTION)
					return;
			}
		}
		else
		{
			//JOptionPane.showMessageDialog(null,"The destination you selected is invalid!");
			return;
		}
		
		boolean somethingWrong = GUIHandler.theMainwin.checkConfig();
		
		if(somethingWrong)
			return;
		
		Map<String,String> values = GUIHandler.theMainwin.getConfigValues();
		
		List<String> keys = new LinkedList<String>(values.keySet());
		Collections.sort(keys);
		
		try
		{
			BufferedWriter bw = new BufferedWriter(new FileWriter(saveFile));
			
			
			for(String s : keys)
			{
				bw.write(s+" = "+values.get(s));
				bw.newLine();
			}
		
			bw.close();
		} catch(Exception e)
		{
			JOptionPane.showMessageDialog(null, "An error occured while saving the configuration:\n"+e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
		}
		
	}

}
