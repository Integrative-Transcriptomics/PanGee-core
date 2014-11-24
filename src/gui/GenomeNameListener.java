package gui;

import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.text.BadLocationException;

import main.GUIHandler;

public class GenomeNameListener implements DocumentListener {
	
	GenomeTab myTab;
	
	public GenomeNameListener(GenomeTab myTab)
	{
		this.myTab = myTab;
	}

	public void changedUpdate(DocumentEvent e)
	{
		// text was changed
		try {
			GUIHandler.theMainwin.tabbedPane.setTitleAt(GUIHandler.theMainwin.tabbedPane.indexOfComponent(myTab), e.getDocument().getText(0, e.getDocument().getLength()));
		} catch (BadLocationException e1) {
			// TODO Auto-generated catch block
			e1.printStackTrace();
		}
	}
	public void removeUpdate(DocumentEvent e) 
	{
	// text was deleted
		try {
			GUIHandler.theMainwin.tabbedPane.setTitleAt(GUIHandler.theMainwin.tabbedPane.indexOfComponent(myTab), e.getDocument().getText(0, e.getDocument().getLength()));
		} catch (BadLocationException e1) {
			// TODO Auto-generated catch block
			e1.printStackTrace();
		}

	}
	public void insertUpdate(DocumentEvent e) 
	{
	// text was inserted
		try {
			GUIHandler.theMainwin.tabbedPane.setTitleAt(GUIHandler.theMainwin.tabbedPane.indexOfComponent(myTab), e.getDocument().getText(0, e.getDocument().getLength()));
		} catch (BadLocationException e1) {
			// TODO Auto-generated catch block
			e1.printStackTrace();
		}

	}

}
