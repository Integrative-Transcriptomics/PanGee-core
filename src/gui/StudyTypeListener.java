//package gui;
//
//import java.awt.event.ActionEvent;
//import java.awt.event.ActionListener;
//
//import main.GUIHandler;
//
//public class StudyTypeListener implements ActionListener {
//	
//	private static StudyTypeListener instance = new StudyTypeListener();
//
//	@Override
//	public void actionPerformed(ActionEvent arg0)//WARNING: arg0 can be null!
//	{
//		if(GUIHandler.theMainwin.comboBoxStudy.getSelectedIndex()==0)
//		{
//			GUIHandler.theMainwin.lblNumberOfGenomes.setText("Number of Genomes");
//			GUIHandler.theMainwin.lblCompareshift.setText("<html>allowed<br>cross-genome shift</html>");
//			
//			GUIHandler.theMainwin.txtXmfaFile.setEnabled(true);
//			GUIHandler.theMainwin.btnXmfaFile.setEnabled(true);
//			
//			GenomeTab gt;
//			for(int i=0; i<GUIHandler.theMainwin.tabbedPane.getComponentCount(); i++)
//			{
//				gt = (GenomeTab) GUIHandler.theMainwin.tabbedPane.getComponentAt(i);
//				
//				if(gt.txtGenomename.getText().trim().length()==0)
//					GUIHandler.theMainwin.tabbedPane.setTitleAt(i, "Genome "+(i+1));
//				
//				gt.txtAlgnId.setEditable(true);
//				
//				if(i>0)
//				{
//					gt.txtGenomefasta.setEnabled(true);
//					gt.btnGenomefasta.setEnabled(true);
//					gt.txtGenomeanno.setEnabled(true);
//					gt.btnGenomeanno.setEnabled(true);
//				}
//			}
//		}
//		else
//		{
//			GUIHandler.theMainwin.lblNumberOfGenomes.setText("Number of Conditions");
//			GUIHandler.theMainwin.lblCompareshift.setText("<html>allowed<br>cross-condition shift</html>");
//			
//			GUIHandler.theMainwin.txtXmfaFile.setEnabled(false);
//			GUIHandler.theMainwin.btnXmfaFile.setEnabled(false);
//
//			GenomeTab gt;
//			for(int i=0; i<GUIHandler.theMainwin.tabbedPane.getComponentCount(); i++)
//			{
//				gt = (GenomeTab) GUIHandler.theMainwin.tabbedPane.getComponentAt(i);
//				
//				if(gt.txtGenomename.getText().trim().length()==0)
//					GUIHandler.theMainwin.tabbedPane.setTitleAt(i, "Condition "+(i+1));
//				
//				gt.txtAlgnId.setText(Integer.toString(i+1));
//				gt.txtAlgnId.setEditable(false);
//				
//				if(i>0)
//				{
//					gt.txtGenomefasta.setEnabled(false);
//					gt.btnGenomefasta.setEnabled(false);
//					gt.txtGenomeanno.setEnabled(false);
//					gt.btnGenomeanno.setEnabled(false);
//				}
//			}
//		}
//		
//		
//	}
//	
//	public static void performAction()
//	{
//		instance.actionPerformed(null);
//	}
//
//}
