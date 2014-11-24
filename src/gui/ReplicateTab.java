package gui;

import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;

public class ReplicateTab extends JPanel
{
	GenomeTab myGenomeTab;
	String id;
	
	JTextField txtFiveprimeplus;
	JTextField txtNormalplus;
	JTextField txtFiveprimeminus;
	JTextField txtNormalminus;
	
	public ReplicateTab(GenomeTab myGenomeTab, String id)
	{
		super();
		this.id = id;
		this.myGenomeTab = myGenomeTab;
		init();
	}
	

	private void init()
	{
		this.setBorder(new EmptyBorder(5, 5, 5, 5));
		
		GridBagLayout gbl_panelRepTab = new GridBagLayout();
		gbl_panelRepTab.columnWidths = new int[]{0, 0, 0, 0, 0, 0, 0, 0};
		gbl_panelRepTab.rowHeights = new int[]{0, 0, 0};
		gbl_panelRepTab.columnWeights = new double[]{0.0, 1.0, 0.0, 0.0, 0.0, 1.0, 0.0, Double.MIN_VALUE};
		gbl_panelRepTab.rowWeights = new double[]{0.0, 0.0, Double.MIN_VALUE};
		this.setLayout(gbl_panelRepTab);
		
		JLabel lblFiveprimeplus = new JLabel("enriched plus");
		lblFiveprimeplus.setToolTipText(ToolTips.graphEnrichedPlusTip);
		GridBagConstraints gbc_lblFiveprimeplus = new GridBagConstraints();
		gbc_lblFiveprimeplus.insets = new Insets(0, 0, 5, 5);
		gbc_lblFiveprimeplus.anchor = GridBagConstraints.EAST;
		gbc_lblFiveprimeplus.gridx = 0;
		gbc_lblFiveprimeplus.gridy = 0;
		this.add(lblFiveprimeplus, gbc_lblFiveprimeplus);
		
		txtFiveprimeplus = new JTextField();
		txtFiveprimeplus.setToolTipText(ToolTips.graphEnrichedPlusTip);
		txtFiveprimeplus.getDocument().addDocumentListener(new ClearCacheListener());
		GridBagConstraints gbc_txtFiveprimeplus = new GridBagConstraints();
		gbc_txtFiveprimeplus.insets = new Insets(0, 0, 5, 5);
		gbc_txtFiveprimeplus.fill = GridBagConstraints.HORIZONTAL;
		gbc_txtFiveprimeplus.gridx = 1;
		gbc_txtFiveprimeplus.gridy = 0;
		this.add(txtFiveprimeplus, gbc_txtFiveprimeplus);
		txtFiveprimeplus.setColumns(10);
		
		JButton btnFiveprimeplus = new JButton("...");
		btnFiveprimeplus.setAction(new ChooseFileAction(txtFiveprimeplus));
		btnFiveprimeplus.setToolTipText(ToolTips.graphEnrichedPlusTip);
		GridBagConstraints gbc_btnFiveprimeplus = new GridBagConstraints();
		gbc_btnFiveprimeplus.insets = new Insets(0, 0, 5, 5);
		gbc_btnFiveprimeplus.gridx = 2;
		gbc_btnFiveprimeplus.gridy = 0;
		this.add(btnFiveprimeplus, gbc_btnFiveprimeplus);
		
		JLabel lblNormalplus = new JLabel("normal plus");
		lblNormalplus.setToolTipText(ToolTips.graphNormalPlusTip);
		GridBagConstraints gbc_lblNormalplus = new GridBagConstraints();
		gbc_lblNormalplus.insets = new Insets(0, 0, 5, 5);
		gbc_lblNormalplus.anchor = GridBagConstraints.EAST;
		gbc_lblNormalplus.gridx = 4;
		gbc_lblNormalplus.gridy = 0;
		this.add(lblNormalplus, gbc_lblNormalplus);
		
		txtNormalplus = new JTextField();
		txtNormalplus.setToolTipText(ToolTips.graphNormalPlusTip);
		txtNormalplus.getDocument().addDocumentListener(new ClearCacheListener());
		GridBagConstraints gbc_txtNormalplus = new GridBagConstraints();
		gbc_txtNormalplus.insets = new Insets(0, 0, 5, 5);
		gbc_txtNormalplus.fill = GridBagConstraints.HORIZONTAL;
		gbc_txtNormalplus.gridx = 5;
		gbc_txtNormalplus.gridy = 0;
		this.add(txtNormalplus, gbc_txtNormalplus);
		txtNormalplus.setColumns(10);
		
		JButton btnNormalplus = new JButton("...");
		btnNormalplus.setAction(new ChooseFileAction(txtNormalplus));
		btnNormalplus.setToolTipText(ToolTips.graphNormalPlusTip);
		GridBagConstraints gbc_btnNormalplus = new GridBagConstraints();
		gbc_btnNormalplus.insets = new Insets(0, 0, 5, 0);
		gbc_btnNormalplus.gridx = 6;
		gbc_btnNormalplus.gridy = 0;
		this.add(btnNormalplus, gbc_btnNormalplus);
		
		JLabel lblFiveprimeminus = new JLabel("enriched minus");
		lblFiveprimeminus.setToolTipText(ToolTips.graphEnrichedMinusTip);
		GridBagConstraints gbc_lblFiveprimeminus = new GridBagConstraints();
		gbc_lblFiveprimeminus.anchor = GridBagConstraints.EAST;
		gbc_lblFiveprimeminus.insets = new Insets(0, 0, 0, 5);
		gbc_lblFiveprimeminus.gridx = 0;
		gbc_lblFiveprimeminus.gridy = 1;
		this.add(lblFiveprimeminus, gbc_lblFiveprimeminus);
		
		txtFiveprimeminus = new JTextField();
		txtFiveprimeminus.setToolTipText(ToolTips.graphEnrichedMinusTip);
		txtFiveprimeminus.getDocument().addDocumentListener(new ClearCacheListener());
		GridBagConstraints gbc_txtFiveprimeminus = new GridBagConstraints();
		gbc_txtFiveprimeminus.insets = new Insets(0, 0, 0, 5);
		gbc_txtFiveprimeminus.fill = GridBagConstraints.HORIZONTAL;
		gbc_txtFiveprimeminus.gridx = 1;
		gbc_txtFiveprimeminus.gridy = 1;
		this.add(txtFiveprimeminus, gbc_txtFiveprimeminus);
		txtFiveprimeminus.setColumns(10);
		
		JButton btnFiveprimeminus = new JButton("...");
		btnFiveprimeminus.setAction(new ChooseFileAction(txtFiveprimeminus));
		btnFiveprimeminus.setToolTipText(ToolTips.graphEnrichedMinusTip);
		GridBagConstraints gbc_btnFiveprimeminus = new GridBagConstraints();
		gbc_btnFiveprimeminus.insets = new Insets(0, 0, 0, 5);
		gbc_btnFiveprimeminus.gridx = 2;
		gbc_btnFiveprimeminus.gridy = 1;
		this.add(btnFiveprimeminus, gbc_btnFiveprimeminus);
		
		JLabel lblNormalminus = new JLabel("normal minus");
		lblNormalminus.setToolTipText(ToolTips.graphNormalMinusTip);
		GridBagConstraints gbc_lblNormalminus = new GridBagConstraints();
		gbc_lblNormalminus.anchor = GridBagConstraints.EAST;
		gbc_lblNormalminus.insets = new Insets(0, 0, 0, 5);
		gbc_lblNormalminus.gridx = 4;
		gbc_lblNormalminus.gridy = 1;
		this.add(lblNormalminus, gbc_lblNormalminus);
		
		txtNormalminus = new JTextField();
		txtNormalminus.setToolTipText(ToolTips.graphNormalMinusTip);
		txtNormalminus.getDocument().addDocumentListener(new ClearCacheListener());
		GridBagConstraints gbc_txtNormalminus = new GridBagConstraints();
		gbc_txtNormalminus.insets = new Insets(0, 0, 0, 5);
		gbc_txtNormalminus.fill = GridBagConstraints.HORIZONTAL;
		gbc_txtNormalminus.gridx = 5;
		gbc_txtNormalminus.gridy = 1;
		this.add(txtNormalminus, gbc_txtNormalminus);
		txtNormalminus.setColumns(10);
		
		JButton btnNormalminus = new JButton("...");
		btnNormalminus.setAction(new ChooseFileAction(txtNormalminus));
		btnNormalminus.setToolTipText(ToolTips.graphNormalMinusTip);
		GridBagConstraints gbc_btnNormalminus = new GridBagConstraints();
		gbc_btnNormalminus.gridx = 6;
		gbc_btnNormalminus.gridy = 1;
		this.add(btnNormalminus, gbc_btnNormalminus);
	}
}
