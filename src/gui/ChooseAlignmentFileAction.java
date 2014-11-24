package gui;

import java.awt.event.ActionEvent;

import javax.swing.AbstractAction;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.JTextField;

import main.GUIHandler;

public class ChooseAlignmentFileAction extends AbstractAction {

	private JTextField myField;
	private int fileSelMode = JFileChooser.FILES_ONLY;
	
	public ChooseAlignmentFileAction(JTextField myField)
	{
		putValue(NAME, "...");
		this.myField = myField;
	}
	
	public ChooseAlignmentFileAction(JTextField myField, int fileSelMode)
	{
		this(myField);
		this.fileSelMode = fileSelMode;
	}
	
	
	@Override
	public void actionPerformed(ActionEvent arg0)
	{
		JFileChooser fc = new JFileChooser(Mainwin.lastFilePath);

		fc.setFileSelectionMode(fileSelMode);

		if(fc.showOpenDialog(null) == JFileChooser.APPROVE_OPTION)
		{
			myField.setText(fc.getSelectedFile().getAbsolutePath());
			Mainwin.lastFilePath = fc.getSelectedFile().getParent();
		}
		else
			return;
		
		int option = JOptionPane.showConfirmDialog(null, "If the alignment has been generated with Mauve, genome names and alignment IDs can be read from the file.\nDo you want to do this?");
		if(option == JOptionPane.YES_OPTION)
			GUIHandler.theMainwin.setNamesAndIDsFromXMFA();
	}

}
