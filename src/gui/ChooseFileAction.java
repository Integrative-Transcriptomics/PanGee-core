package gui;

import java.awt.event.ActionEvent;

import javax.swing.AbstractAction;
import javax.swing.JFileChooser;
import javax.swing.JTextField;

public class ChooseFileAction extends AbstractAction {

	private JTextField myField;
	private int fileSelMode = JFileChooser.FILES_ONLY;
	
	public ChooseFileAction(JTextField myField)
	{
		putValue(NAME, "...");
		this.myField = myField;
	}
	
	public ChooseFileAction(JTextField myField, int fileSelMode)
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
	}

}
