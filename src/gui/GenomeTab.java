package gui;

import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.util.LinkedList;
import java.util.List;

import javax.swing.AbstractAction;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;

import main.GUIHandler;

public class GenomeTab extends JPanel
{
	public static final String GenomeTab = null;

//	public static char[] repIDs = {'a','b','c','d','e','f','g','h','i','j','k','l','m','n','o','p','q','r','s','t','u','v','w','x','y','z'};
	
	Mainwin myMainwin;
	String id;
	
	List<ReplicateTab> repTabs;
	
	JTextField txtGenomename;
	JTextField txtAlgnId;
	JTextField txtGenomefasta;
	JTextField txtGenomeanno;
	JButton btnGenomefasta;
	JButton btnGenomeanno;
	JTabbedPane tabbedPane_1;
	JCheckBox prefGenome;
	String preferdGenome;
	
	
	
	public GenomeTab(Mainwin myMainwin, int numReps)
	{
		super();
		this.myMainwin = myMainwin;
		
//		repTabs = new LinkedList<ReplicateTab>();
//		for(int i=0; i<numReps; i++)
//			repTabs.add(new ReplicateTab(this,Character.toString(repIDs[i])));
//		
		init();
	}
	
	private void init()
	{
		this.setBorder(new EmptyBorder(5, 5, 5, 5));
		
		GridBagLayout gbl_panelGenomeTab = new GridBagLayout();
		gbl_panelGenomeTab.columnWidths = new int[]{0, 0, 0, 0, 0, 0, 0};
		gbl_panelGenomeTab.rowHeights = new int[]{0, 0, 10, 0, 0, 0};
		gbl_panelGenomeTab.columnWeights = new double[]{0.0, 0.0, 0.0, 0.0, 1.0, 0.0, Double.MIN_VALUE};
		gbl_panelGenomeTab.rowWeights = new double[]{0.0, 0.0, 0.0, 0.0, 0.0, Double.MIN_VALUE};
		this.setLayout(gbl_panelGenomeTab);
		
		JLabel lblName = new JLabel("Name");
		lblName.setToolTipText(ToolTips.genomeNameTip);
		GridBagConstraints gbc_lblName = new GridBagConstraints();
		gbc_lblName.insets = new Insets(0, 0, 5, 5);
		gbc_lblName.anchor = GridBagConstraints.EAST;
		gbc_lblName.gridx = 0;
		gbc_lblName.gridy = 0;
		this.add(lblName, gbc_lblName);
		
		txtGenomename = new JTextField();
		txtGenomename.setToolTipText(ToolTips.genomeNameTip);
		GridBagConstraints gbc_txtGenomename = new GridBagConstraints();
		gbc_txtGenomename.insets = new Insets(0, 0, 5, 5);
		gbc_txtGenomename.fill = GridBagConstraints.HORIZONTAL;
		gbc_txtGenomename.gridx = 1;
		gbc_txtGenomename.gridy = 0;
		this.add(txtGenomename, gbc_txtGenomename);
		txtGenomename.setColumns(10);
		
		txtGenomename.getDocument().addDocumentListener(new GenomeNameListener(this));
		
		
		JLabel lblGenomefasta = new JLabel("genome sequence");
		lblGenomefasta.setToolTipText(ToolTips.genomeFASTATip);
		GridBagConstraints gbc_lblGenomefasta = new GridBagConstraints();
		gbc_lblGenomefasta.insets = new Insets(0, 0, 5, 5);
		gbc_lblGenomefasta.anchor = GridBagConstraints.EAST;
		gbc_lblGenomefasta.gridx = 3;
		gbc_lblGenomefasta.gridy = 0;
		this.add(lblGenomefasta, gbc_lblGenomefasta);
		
		txtGenomefasta = new JTextField();
		txtGenomefasta.setToolTipText(ToolTips.genomeFASTATip);
		GridBagConstraints gbc_txtGenomefasta = new GridBagConstraints();
		gbc_txtGenomefasta.insets = new Insets(0, 0, 5, 5);
		gbc_txtGenomefasta.fill = GridBagConstraints.HORIZONTAL;
		gbc_txtGenomefasta.gridx = 4;
		gbc_txtGenomefasta.gridy = 0;
		this.add(txtGenomefasta, gbc_txtGenomefasta);
		txtGenomefasta.setColumns(10);
		
		btnGenomefasta = new JButton("...");
		btnGenomefasta.setAction(new ChooseFileAction(txtGenomefasta));
		btnGenomefasta.setToolTipText(ToolTips.genomeFASTATip);
		GridBagConstraints gbc_btnGenomefasta = new GridBagConstraints();
		gbc_btnGenomefasta.insets = new Insets(0, 0, 5, 0);
		gbc_btnGenomefasta.gridx = 5;
		gbc_btnGenomefasta.gridy = 0;
		this.add(btnGenomefasta, gbc_btnGenomefasta);
		
		JLabel lblAlgnId = new JLabel("Alignment ID");
		lblAlgnId.setToolTipText(ToolTips.genomeIDTip);
		GridBagConstraints gbc_lblAlgnId = new GridBagConstraints();
		gbc_lblAlgnId.insets = new Insets(0, 0, 5, 5);
		gbc_lblAlgnId.anchor = GridBagConstraints.EAST;
		gbc_lblAlgnId.gridx = 0;
		gbc_lblAlgnId.gridy = 1;
		this.add(lblAlgnId, gbc_lblAlgnId);
		
		txtAlgnId = new JTextField();
		txtAlgnId.setToolTipText(ToolTips.genomeIDTip);
		GridBagConstraints gbc_txtAlgnId = new GridBagConstraints();
		gbc_txtAlgnId.insets = new Insets(0, 0, 5, 5);
		gbc_txtAlgnId.fill = GridBagConstraints.HORIZONTAL;
		gbc_txtAlgnId.gridx = 1;
		gbc_txtAlgnId.gridy = 1;
		this.add(txtAlgnId, gbc_txtAlgnId);
		txtAlgnId.setColumns(10);
		
		JLabel lblGenomeanno = new JLabel("annotation");
		lblGenomeanno.setToolTipText(ToolTips.genomeAnnoTip);
		GridBagConstraints gbc_lblGenomeanno = new GridBagConstraints();
		gbc_lblGenomeanno.anchor = GridBagConstraints.EAST;
		gbc_lblGenomeanno.insets = new Insets(0, 0, 5, 5);
		gbc_lblGenomeanno.gridx = 3;
		gbc_lblGenomeanno.gridy = 1;
		this.add(lblGenomeanno, gbc_lblGenomeanno);
		
		txtGenomeanno = new JTextField();
		txtGenomeanno.setToolTipText(ToolTips.genomeAnnoTip);
		GridBagConstraints gbc_txtGenomeanno = new GridBagConstraints();
		gbc_txtGenomeanno.insets = new Insets(0, 0, 5, 5);
		gbc_txtGenomeanno.fill = GridBagConstraints.HORIZONTAL;
		gbc_txtGenomeanno.gridx = 4;
		gbc_txtGenomeanno.gridy = 1;
		this.add(txtGenomeanno, gbc_txtGenomeanno);
		txtGenomeanno.setColumns(10);
		
		btnGenomeanno = new JButton("...");
		btnGenomeanno.setAction(new ChooseFileAction(txtGenomeanno));
		btnGenomeanno.setToolTipText(ToolTips.genomeAnnoTip);
		GridBagConstraints gbc_btnGenomeanno = new GridBagConstraints();
		gbc_btnGenomeanno.insets = new Insets(0, 0, 5, 0);
		gbc_btnGenomeanno.gridx = 5;
		gbc_btnGenomeanno.gridy = 1;
		this.add(btnGenomeanno, gbc_btnGenomeanno);
		
//		JLabel lblPreferedGenome = new JLabel("Choose as prefered genome");
//		GridBagConstraints gbc_lblPreferedGenome = new GridBagConstraints();
//		gbc_lblPreferedGenome.anchor = GridBagConstraints.WEST;
//		gbc_lblPreferedGenome.gridwidth = 4;
//		gbc_lblPreferedGenome.insets = new Insets(0, 0, 5, 5);
//		gbc_lblPreferedGenome.gridx = 0;
//		gbc_lblPreferedGenome.gridy = 3;
//		add(lblPreferedGenome, gbc_lblPreferedGenome);
//		
//		prefGenome = new JCheckBox("Prefered Genome", false);
//		prefGenome.setAction(new PrefGenomesSetAction());
//		GridBagConstraints gbc_prefGenome = new GridBagConstraints();
//		gbc_prefGenome.gridwidth = 3;
//		gbc_prefGenome.fill = GridBagConstraints.BOTH;
//		gbc_prefGenome.gridx = 2;
//		gbc_prefGenome.gridy = 3;
//		this.add(prefGenome, gbc_prefGenome);
		
		

		
//		JLabel lblRnaseqGraphFiles = new JLabel("RNA-Seq Graph Files:");
//		GridBagConstraints gbc_lblRnaseqGraphFiles = new GridBagConstraints();
//		gbc_lblRnaseqGraphFiles.anchor = GridBagConstraints.WEST;
//		gbc_lblRnaseqGraphFiles.gridwidth = 4;
//		gbc_lblRnaseqGraphFiles.insets = new Insets(0, 0, 5, 5);
//		gbc_lblRnaseqGraphFiles.gridx = 0;
//		gbc_lblRnaseqGraphFiles.gridy = 3;
//		add(lblRnaseqGraphFiles, gbc_lblRnaseqGraphFiles);
//		
//		tabbedPane_1 = new JTabbedPane(JTabbedPane.TOP);
//		GridBagConstraints gbc_tabbedPane_1 = new GridBagConstraints();
//		gbc_tabbedPane_1.gridwidth = 6;
//		gbc_tabbedPane_1.fill = GridBagConstraints.BOTH;
//		gbc_tabbedPane_1.gridx = 0;
//		gbc_tabbedPane_1.gridy = 4;
//		this.add(tabbedPane_1, gbc_tabbedPane_1);
//		
//		for(ReplicateTab rep : repTabs)
//			tabbedPane_1.addTab("Replicate "+rep.id, null, rep, null);
		
		
	}
	
	private class PrefGenomesSetAction extends AbstractAction {
		public PrefGenomesSetAction() {
			putValue(NAME, "");
			putValue(SHORT_DESCRIPTION, "Some short description");
		}

		@Override
		public void actionPerformed(ActionEvent e) {
			
			int tab_index = GUIHandler.theMainwin.tabbedPane.getSelectedIndex();
			
			GenomeTab tmp_tab = (GenomeTab) GUIHandler.theMainwin.tabbedPane.getComponentAt(tab_index);
			GUIHandler.theMainwin.preferredGenome = tmp_tab.txtGenomefasta.getText();
			
			for(int i = 0; i < GUIHandler.theMainwin.tabbedPane.getComponentCount(); i++){
				
				if(i != tab_index){
				GenomeTab tab = (GenomeTab)	GUIHandler.theMainwin.tabbedPane.getComponentAt(i);
				tab.prefGenome.setSelected(false);
				} else {
					
					
				}
			}
			
			
			
		}
	}

	
//	public void setNewNumberOfReps(int numberOfReps)
//	{
//		//something to do?
//		if(numberOfReps==this.repTabs.size())
//			return;
//		
//		//remove tabs if necessary
//		while(this.repTabs.size()>numberOfReps)
//			this.repTabs.remove(this.repTabs.size()-1);
//		
//		//remove tabs if necessary
//		while(this.tabbedPane_1.getComponentCount()>numberOfReps)
//			this.tabbedPane_1.remove(this.tabbedPane_1.getComponentCount()-1);
//		
//		//add tabs if necessary
//		ReplicateTab rt;
//		if(numberOfReps>this.tabbedPane_1.getComponentCount())
//		{
//			for(int i=this.tabbedPane_1.getComponentCount(); i<numberOfReps; i++)
//			{
//				rt = new ReplicateTab(this,Character.toString(repIDs[i]));
//				
//				this.repTabs.add(rt);
//				tabbedPane_1.addTab("Replicate "+rt.id, null, rt, null);
//			}
//		}
//	}
}
