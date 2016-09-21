package gui;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;

import main.GUIHandler;

public class ParameterPresets
{
	public static ParameterPresets instance = new ParameterPresets();
	
	public static Preset custom = instance.new Preset("custom",0.0, 0.0, 0.0, 0.0, 0.0, 0.0);
	
//	public static Preset verySpecific	= instance.new Preset( "very specific",	1.0, 0.5, 2.0, 0.5, 3.0, 1.0);
//	public static Preset specific		= instance.new Preset( "more specific",	0.5, 0.2, 2.0, 0.5, 2.0, 1.2);
//	
	public static Preset standard		= instance.new Preset( "default",		0.3, 0.2, 2.0, 0.5, 2.0, 1.5);
//	
//	public static Preset sensitive		= instance.new Preset( "more sensitive",0.2, 0.15, 1.5, 0.5, 1.5, 2.0);
//	public static Preset verySensitive	= instance.new Preset( "very sensitive",0.1, 0.09, 1.0, 0.0, 1.0, 3.0);
	
	public static Preset[] presets = {custom,standard}; //,verySpecific,specific,standard,sensitive,verySensitive};
	
	private static boolean workInProgress = false;	

	public class Preset
	{
		public String name;
		
		public double stepHeight;
		public double stepHeightRed;
		public double stepFactor;
		public double stepFactorRed;
		public double enrichmentFactor;
		public double procFactor;
		
		public Preset(String name, double stepHeight, double stepHeightRed, double stepFactor, double stepFactorRed, double enrichmentFactor, double procFactor)
		{
			super();
			this.name = name;
			this.stepHeight = stepHeight;
			this.stepHeightRed = stepHeightRed;
			this.stepFactor = stepFactor;
			this.stepFactorRed = stepFactorRed;
			this.enrichmentFactor = enrichmentFactor;
			this.procFactor = procFactor;
		}
		
		public boolean doValuesMatch()
		{
//			if((Double)GUIHandler.theMainwin.frmtdtxtfldCliffheight.getValue()		!= stepHeight)		return false;
//			if((Double)GUIHandler.theMainwin.frmtdtxtfldCliffheightdisc.getValue()	!= stepHeightRed)	return false;
//			if((Double)GUIHandler.theMainwin.frmtdtxtfldClifffactor.getValue()		!= stepFactor)		return false;
//			if((Double)GUIHandler.theMainwin.frmtdtxtfldClifffactordisc.getValue()	!= stepFactorRed)	return false;
//			if((Double)GUIHandler.theMainwin.frmtdtxtfldFiveprimefactor.getValue()	!= enrichmentFactor)return false;
//			if((Double)GUIHandler.theMainwin.frmtdtxtfldProcfactor.getValue()			!= procFactor)		return false;
			
			return true;
		}
		
		public String toString()
		{
			return name;
		}
	}
	
	public class PresetListener implements ActionListener
	{

		@Override
		public void actionPerformed(ActionEvent arg0)
		{
			workInProgress=true;

			Preset selP = (Preset) GUIHandler.theMainwin.comboBoxPresets.getSelectedItem();
			
			if(selP==ParameterPresets.custom)
			{
				workInProgress = false;
				return;
			}
			
//			GUIHandler.theMainwin.frmtdtxtfldCliffheight.setValue(selP.stepHeight);
//			GUIHandler.theMainwin.frmtdtxtfldCliffheightdisc.setValue(selP.stepHeightRed);
//			GUIHandler.theMainwin.frmtdtxtfldClifffactor.setValue(selP.stepFactor);
//			GUIHandler.theMainwin.frmtdtxtfldClifffactordisc.setValue(selP.stepFactorRed);
//			GUIHandler.theMainwin.frmtdtxtfldFiveprimefactor.setValue(selP.enrichmentFactor);
//			GUIHandler.theMainwin.frmtdtxtfldProcfactor.setValue(selP.procFactor);
			
			workInProgress = false;
		}
		
	}
	
	public class SetToCustomListener implements ChangeListener
	{

		@Override
		public void stateChanged(ChangeEvent arg0)
		{
			if(workInProgress)
			{
				return;
			}
			
			GUIHandler.theMainwin.comboBoxPresets.setSelectedItem(ParameterPresets.custom);
			
			for(Preset ps : ParameterPresets.presets)
			{
				if(ps.doValuesMatch())
					GUIHandler.theMainwin.comboBoxPresets.setSelectedItem(ps);
			}
		}
		
	}
}
