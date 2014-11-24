package gui;

import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

import main.GUIHandler;

public class ClearCacheListener implements DocumentListener, ChangeListener {

	@Override
	public void changedUpdate(DocumentEvent arg0) {
		GUIHandler.clearCache();
	}

	@Override
	public void insertUpdate(DocumentEvent arg0) {
		GUIHandler.clearCache();
	}

	@Override
	public void removeUpdate(DocumentEvent arg0) {
		GUIHandler.clearCache();
	}

	@Override
	public void stateChanged(ChangeEvent arg0) {
		
		GUIHandler.clearCache();
	}

}
