package gui;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.EventQueue;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FilenameFilter;
import java.io.PrintStream;
import java.io.Reader;
import java.net.URL;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import javax.swing.AbstractAction;
import javax.swing.DefaultComboBoxModel;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTabbedPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.ToolTipManager;
import javax.swing.UIManager;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import javax.swing.plaf.metal.MetalIconFactory.FolderIcon16;
import javax.swing.text.DefaultCaret;

import main.Config;
import main.GUIHandler;

import javax.swing.JSeparator;

import java.awt.Color;

public class Mainwin {

	public static String lastFilePath = "";
	public static Thread mainProcess=null;

	//Input
	JFrame frmPanGeeAutomated;
	JTextField txtProjectName;
	JTextField txtDataPath;
	JTextField txtXmfaFile;
	JSpinner cores;
	JSpinner spinnerGenomes;

	//Parameter
	JTextField panIdPrefix;
	JTextField txtFastaPath;
	JTextField txtGFFPath;
	JSpinner frmtdtxtfldOverLap;
	JSpinner frmtdtxtfldDistanceThres;

	private JButton btnSetMaxCores;

	JTabbedPane tabbedPane;
	Reader consoleReader;
	PrintStream consoleStream;

	JTextArea textAreaConsole;

	JButton btnSetNoGenomes;

	String preferredGenome;
	JTextField frmtdtxtstrMaximumGeneSize;

	JLabel lblNumberOfGenomes;
	JButton btnXmfaFile;

	JLabel lblNumberOfCores;
	

	JCheckBox chchbxPerformeRefinement;
	JTextField txtBlastPath;
	JButton btnBlastFolder;
	
	JLabel lblRefinementWindow;
	JSpinner refinementWindow;
	
	private JButton btnCancel;
	private JLabel lblPresets;
	JComboBox comboBoxPresets;
	private JSeparator separator;
	private JSeparator separator_1;


	/**
	 * Launch the application.
	 */
	public static void main(String[] args) throws Exception {

		ToolTipManager.sharedInstance().setDismissDelay(20000); 

		try
		{
			UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
		}
		catch(Exception e)
		{
			System.err.println("Look and feel problem: "+e);
		}

		EventQueue.invokeLater(new Runnable()
		{
			public void run()
			{
				try
				{
					Mainwin window = new Mainwin();
					window.frmPanGeeAutomated.setVisible(true);
					window.frmPanGeeAutomated.setExtendedState(JFrame.MAXIMIZED_BOTH);
					GUIHandler.theMainwin = window;
					//set default number of genomes and replicates
					window.btnSetNoGenomes.doClick();

					GUIHandler.theMainwin.textAreaConsole.append(GUIHandler.programInfo);

				} catch (Exception e)
				{
					e.printStackTrace();
				}
			}
		});
	}

	/**
	 * Create the application.
	 */
	public Mainwin() {

		initialize();
	}

	/**
	 * Initialize the contents of the frame.
	 */
	private void initialize() {
		frmPanGeeAutomated = new JFrame();
		frmPanGeeAutomated.setTitle("PanGee - Alignment based Pangenome calculation");
		frmPanGeeAutomated.setBounds(100, 100, 862, 687);
		frmPanGeeAutomated.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		frmPanGeeAutomated.getContentPane().setLayout(new BorderLayout(0, 0));
		frmPanGeeAutomated.setMinimumSize(new Dimension(850, 700));
		
		JScrollPane scrollPane = new JScrollPane();
		frmPanGeeAutomated.getContentPane().add(scrollPane, BorderLayout.CENTER);


		JPanel panel = new JPanel();
		panel.setBorder(new EmptyBorder(5, 5, 5, 5));
		scrollPane.setViewportView(panel);
		GridBagLayout gbl_panel = new GridBagLayout();
		gbl_panel.columnWidths = new int[]{0, 0, 0, 0, 0, 0};
		gbl_panel.rowHeights = new int[]{0,0, 0, 0, 0, 0, 0, 0, 0,0,0};
		gbl_panel.columnWeights = new double[]{0.0, 0.0, 0.0, 0.0, 1.0, 0.0, Double.MIN_VALUE};
		gbl_panel.rowWeights = new double[]{0.0,0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 1.0, Double.MIN_VALUE};
		panel.setLayout(gbl_panel);



		URL resource = Mainwin.class.getResource("gui_logo_pangee.png");
		ImageIcon img = new ImageIcon(resource);
		JLabel logo = new JLabel(img);
		GridBagConstraints gbc_logo = new GridBagConstraints();
		gbc_logo.insets = new Insets(0, 0, 5, 5);
		gbc_logo.gridwidth = 2;
		gbc_logo.anchor = GridBagConstraints.EAST;
		gbc_logo.gridx = 0;
		gbc_logo.gridy = 0;
		panel.add(logo, gbc_logo);


		JLabel lblProjectName = new JLabel("Project Name");
		lblProjectName.setToolTipText(ToolTips.projectNameTip);
		GridBagConstraints gbc_lblProjectName = new GridBagConstraints();
		gbc_lblProjectName.insets = new Insets(0, 0, 5, 5);
		gbc_lblProjectName.anchor = GridBagConstraints.EAST;
		gbc_lblProjectName.gridx = 0;
		gbc_lblProjectName.gridy = 1;
		panel.add(lblProjectName, gbc_lblProjectName);

		txtProjectName = new JTextField();
		txtProjectName.setToolTipText(ToolTips.projectNameTip);
		//txtProjectName.setText("Project Name");
		GridBagConstraints gbc_txtProjectName = new GridBagConstraints();
		gbc_txtProjectName.gridwidth = 6;
		gbc_txtProjectName.fill = GridBagConstraints.HORIZONTAL;
		gbc_txtProjectName.insets = new Insets(0, 0, 5, 5);
		gbc_txtProjectName.gridx = 1;
		gbc_txtProjectName.gridy = 1;
		panel.add(txtProjectName, gbc_txtProjectName);
		txtProjectName.setColumns(10);

		

		//Input field

		JPanel panel_files = new JPanel();
//		panel_files.setBorder(new TitledBorder(null, "Input", TitledBorder.LEADING, TitledBorder.TOP, null, null));
		GridBagConstraints gbc_panel_files = new GridBagConstraints();
		gbc_panel_files.insets = new Insets(0, 0, 5, 0);
		gbc_panel_files.gridwidth = 7;
		gbc_panel_files.fill = GridBagConstraints.BOTH;
		gbc_panel_files.gridx = 0;
		gbc_panel_files.gridy = 3;
//		panel.add(panel_files, gbc_panel_files);
		GridBagLayout gbl_panel_files = new GridBagLayout();
		gbl_panel_files.columnWidths = new int[]{0, 0, 0, 0, 0,0};
		gbl_panel_files.rowHeights = new int[]{0, 0,0};
		gbl_panel_files.columnWeights = new double[]{0.0, 0.0, 0.0, 0.0, 0.0, Double.MIN_VALUE};
		gbl_panel_files.rowWeights = new double[]{0.0, 0.0, Double.MIN_VALUE};
		panel_files.setLayout(gbl_panel_files);


		JLabel lblAlignmentFile = new JLabel("Alignment File");
		lblAlignmentFile.setToolTipText(ToolTips.alignmentfileTip);
		GridBagConstraints gbc_lblAlignmentFile = new GridBagConstraints();
		gbc_lblAlignmentFile.anchor = GridBagConstraints.EAST;
		gbc_lblAlignmentFile.insets = new Insets(0, 0, 5, 5);
		gbc_lblAlignmentFile.gridx = 0;
		gbc_lblAlignmentFile.gridy = 0;
		panel_files.add(lblAlignmentFile, gbc_lblAlignmentFile);

		txtXmfaFile = new JTextField();
		txtXmfaFile.setToolTipText(ToolTips.alignmentfileTip);
		GridBagConstraints gbc_txtXmfaFile = new GridBagConstraints();
		gbc_txtXmfaFile.gridwidth = 6;
		gbc_txtXmfaFile.insets = new Insets(0, 0, 5, 5);
		gbc_txtXmfaFile.fill = GridBagConstraints.HORIZONTAL;
		gbc_txtXmfaFile.gridx = 1;
		gbc_txtXmfaFile.gridy = 0;
		panel_files.add(txtXmfaFile, gbc_txtXmfaFile);
		txtXmfaFile.setColumns(10);

		btnXmfaFile = new JButton("...");
		GridBagConstraints gbc_btnXmfaFile = new GridBagConstraints();
		gbc_btnXmfaFile.insets = new Insets(0, 0, 5, 0);
		gbc_btnXmfaFile.gridx = 7;
		gbc_btnXmfaFile.gridy = 0;
		panel_files.add(btnXmfaFile, gbc_btnXmfaFile);
		btnXmfaFile.setAction(new ChooseAlignmentFileAction(txtXmfaFile));
		btnXmfaFile.setToolTipText(ToolTips.alignmentfileTip);

		JLabel lblDataPath = new JLabel("Output Data Path");
		lblDataPath.setToolTipText(ToolTips.outputpathTip);
		GridBagConstraints gbc_lblDataPath = new GridBagConstraints();
		gbc_lblDataPath.insets = new Insets(0, 0, 5, 5);

		gbc_lblDataPath.anchor = GridBagConstraints.EAST;
		gbc_lblDataPath.gridx = 0;
		gbc_lblDataPath.gridy = 1;
		panel_files.add(lblDataPath, gbc_lblDataPath);

		txtDataPath = new JTextField();
		txtDataPath.setToolTipText(ToolTips.outputpathTip);
		GridBagConstraints gbc_txtDataPath = new GridBagConstraints();
		gbc_txtDataPath.gridwidth = 6;
		gbc_txtDataPath.insets = new Insets(0, 0, 5, 5);
		gbc_txtDataPath.fill = GridBagConstraints.HORIZONTAL;
		gbc_txtDataPath.gridx = 1;
		gbc_txtDataPath.gridy = 1;
		panel_files.add(txtDataPath, gbc_txtDataPath);
		txtDataPath.setColumns(10);

		JButton btnSelectDataPath = new JButton("...");
		GridBagConstraints gbc_btnSelectDataPath = new GridBagConstraints();
		gbc_btnSelectDataPath.insets = new Insets(0, 0, 5, 0);
		gbc_btnSelectDataPath.gridx = 7;
		gbc_btnSelectDataPath.gridy = 1;
		panel_files.add(btnSelectDataPath, gbc_btnSelectDataPath);
		btnSelectDataPath.setAction(new ChooseFileAction(txtDataPath, JFileChooser.DIRECTORIES_ONLY));
		btnSelectDataPath.setToolTipText(ToolTips.outputpathTip);

		lblNumberOfGenomes = new JLabel("Number of Genomes");
		lblNumberOfGenomes.setToolTipText(ToolTips.numGenomesTip);
		GridBagConstraints gbc_lblNumberOfGenomes = new GridBagConstraints();
		gbc_lblNumberOfGenomes.gridwidth = 1;
		gbc_lblNumberOfGenomes.anchor = GridBagConstraints.WEST;
		//	gbc_lblNumberOfGenomes.insets = new Insets(0, 0, 5, 5);
		gbc_lblNumberOfGenomes.gridx = 0;
		gbc_lblNumberOfGenomes.gridy = 2;
		panel_files.add(lblNumberOfGenomes, gbc_lblNumberOfGenomes);

		spinnerGenomes = new JSpinner();
		spinnerGenomes.setToolTipText(ToolTips.numGenomesTip);
		spinnerGenomes.setModel(new SpinnerNumberModel(1, 1, 100, 1));
		GridBagConstraints gbc_spinnerGenomes = new GridBagConstraints();
		gbc_spinnerGenomes.anchor = GridBagConstraints.WEST;
		//	gbc_spinnerGenomes.insets = new Insets(0, 0, 5, 0);
		gbc_spinnerGenomes.gridx = 1;
		gbc_spinnerGenomes.gridy = 2;
		panel_files.add(spinnerGenomes, gbc_spinnerGenomes);

		btnSetNoGenomes = new JButton("Set");
		btnSetNoGenomes.setAction(new GenomesSetAction());
		btnSetNoGenomes.setToolTipText(ToolTips.numGsRepsBtnTip);
		GridBagConstraints gbc_btnSetNoGenomes = new GridBagConstraints();
		gbc_btnSetNoGenomes.anchor = GridBagConstraints.WEST;
		//gbc_btnSetNoGenomes.insets = new Insets(0, 0, 5, 0);
		gbc_btnSetNoGenomes.gridx = 2;
		gbc_btnSetNoGenomes.gridy = 2;
		panel_files.add(btnSetNoGenomes, gbc_btnSetNoGenomes);



		JLabel lblFastaPath = new JLabel("FASTA files Path");
		//TODO		lblDataPath.setToolTipText(ToolTips.outputpathTip);
		GridBagConstraints gbc_lblFastaPath = new GridBagConstraints();
		//	gbc_lblFastaPath.insets = new Insets(0, 0, 5, 5);
		gbc_lblFastaPath.anchor = GridBagConstraints.EAST;
		gbc_lblFastaPath.gridx = 0;
		gbc_lblFastaPath.gridy = 3;
		panel_files.add(lblFastaPath, gbc_lblFastaPath);

		txtFastaPath = new JTextField();
		txtFastaPath.setToolTipText(ToolTips.outputpathTip);
		GridBagConstraints gbc_txtFastaPath = new GridBagConstraints();
		gbc_txtFastaPath.gridwidth = 5;
		gbc_txtFastaPath.insets = new Insets(0, 0, 5, 5);
		gbc_txtFastaPath.fill = GridBagConstraints.HORIZONTAL;
		gbc_txtFastaPath.gridx = 1;
		gbc_txtFastaPath.gridy = 3;
		panel_files.add(txtFastaPath, gbc_txtFastaPath);
		txtFastaPath.setColumns(10);

		JButton btnSelectFastaPath = new JButton("...");
		GridBagConstraints gbc_btnSelectFastaPath = new GridBagConstraints();
		gbc_btnSelectFastaPath.insets = new Insets(0, 0, 5, 0);
		gbc_btnSelectFastaPath.gridx = 7;
		gbc_btnSelectFastaPath.gridy = 3;
		panel_files.add(btnSelectFastaPath, gbc_btnSelectFastaPath);
		btnSelectFastaPath.setAction(new ChooseFileAction(txtFastaPath, JFileChooser.DIRECTORIES_ONLY));
		//TODO		btnSelectDataPath.setToolTipText(ToolTips.outputpathTip);


		JLabel lblGFFPath = new JLabel("GFF files Path");
		//TODO		lblDataPath.setToolTipText(ToolTips.outputpathTip);
		GridBagConstraints gbc_lblGFFPath = new GridBagConstraints();
		gbc_lblGFFPath.insets = new Insets(0, 0, 5, 5);
		gbc_lblGFFPath.anchor = GridBagConstraints.EAST;
		gbc_lblGFFPath.gridx = 0;
		gbc_lblGFFPath.gridy = 4;
		panel_files.add(lblGFFPath, gbc_lblGFFPath);

		txtGFFPath = new JTextField();
		txtGFFPath.setToolTipText(ToolTips.outputpathTip);
		GridBagConstraints gbc_txtGFFPath = new GridBagConstraints();
		gbc_txtGFFPath.gridwidth = 5;
		gbc_txtGFFPath.insets = new Insets(0, 0, 5, 5);
		gbc_txtGFFPath.fill = GridBagConstraints.HORIZONTAL;
		gbc_txtGFFPath.gridx = 1;
		gbc_txtGFFPath.gridy = 4;
		panel_files.add(txtGFFPath, gbc_txtGFFPath);
		txtGFFPath.setColumns(10);

		JButton btnSelectGFFPath = new JButton("...");
		GridBagConstraints gbc_btnSelectGFFPath = new GridBagConstraints();
		gbc_btnSelectGFFPath.insets = new Insets(0, 0, 5, 0);
		gbc_btnSelectGFFPath.gridx = 7;
		gbc_btnSelectGFFPath.gridy = 4;
		panel_files.add(btnSelectGFFPath, gbc_btnSelectGFFPath);
		btnSelectGFFPath.setAction(new ChooseFileAction(txtGFFPath, JFileChooser.DIRECTORIES_ONLY));
		//TODO		btnSelectDataPath.setToolTipText(ToolTips.outputpathTip);




		lblNumberOfCores = new JLabel("CPU cores to be used");
		//lblNumberOfCores.setToolTipText(ToolTips.numGenomesTip);
		GridBagConstraints gbc_lblNumberOfCores = new GridBagConstraints();
		gbc_lblNumberOfCores.gridwidth = 1;
		gbc_lblNumberOfCores.anchor = GridBagConstraints.EAST;
		gbc_lblNumberOfCores.insets = new Insets(0, 0, 5, 5);
		gbc_lblNumberOfCores.gridx = 0;
		gbc_lblNumberOfCores.gridy = 5;
		panel_files.add(lblNumberOfCores, gbc_lblNumberOfCores);

		cores = new JSpinner();
		//cores.setToolTipText(ToolTips.numGenomesTip);
		cores.setModel(new SpinnerNumberModel(Runtime.getRuntime().availableProcessors(), 1, 100, 1));
		GridBagConstraints gbc_cores = new GridBagConstraints();
		gbc_cores.anchor = GridBagConstraints.WEST;
		//	gbc_spinnerGenomes.insets = new Insets(0, 0, 5, 0);
		gbc_cores.gridx = 1;
		gbc_cores.gridy = 5;
		panel_files.add(cores, gbc_cores);

		btnSetMaxCores = new JButton("Max");
		btnSetMaxCores.setAction(new MaxCoreSetAction());
		//btnSetMaxCores.setToolTipText(ToolTips.numGsRepsBtnTip);
		GridBagConstraints gbc_btnSetMaxCores = new GridBagConstraints();
		gbc_btnSetMaxCores.anchor = GridBagConstraints.WEST;
		//gbc_btnSetNoGenomes.insets = new Insets(0, 0, 5, 0);
		gbc_btnSetMaxCores.gridx = 2;
		gbc_btnSetMaxCores.gridy = 5;
		panel_files.add(btnSetMaxCores, gbc_btnSetMaxCores);


		JLabel applySettigns = new JLabel("Apply Settings");
		GridBagConstraints gbc_applySettigns = new GridBagConstraints();
		gbc_applySettigns.gridwidth = 1;
		gbc_applySettigns.anchor = GridBagConstraints.EAST;
		gbc_applySettigns.insets = new Insets(0, 0, 5, 5);
		gbc_applySettigns.gridx = 0;
		gbc_applySettigns.gridy = 6;
		panel_files.add(applySettigns, gbc_applySettigns);
		
		
		
		JButton btnRefresh = new JButton("Refresh");
		btnRefresh.setAction(new RefreshAction());
		//btnSetMaxCores.setToolTipText(ToolTips.numGsRepsBtnTip);
		GridBagConstraints gbc_btnRefresh = new GridBagConstraints();
		gbc_btnRefresh.anchor = GridBagConstraints.WEST;
		//gbc_btnSetNoGenomes.insets = new Insets(0, 0, 5, 0);
		gbc_btnRefresh.gridx = 1;
		gbc_btnRefresh.gridy = 6;
		panel_files.add(btnRefresh, gbc_btnRefresh);

		///

		//Parameter


		JPanel panel_1 = new JPanel();
//		panel_1.setBorder(new TitledBorder(null, "Parameters", TitledBorder.LEADING, TitledBorder.TOP, null, null));
		GridBagConstraints gbc_panel_1 = new GridBagConstraints();
		gbc_panel_1.insets = new Insets(0, 0, 5, 0);
		gbc_panel_1.gridwidth = 7;
		gbc_panel_1.fill = GridBagConstraints.BOTH;
		gbc_panel_1.gridx = 0;
		gbc_panel_1.gridy = 6;
//		panel.add(panel_1, gbc_panel_1);
		GridBagLayout gbl_panel_1 = new GridBagLayout();
		gbl_panel_1.columnWidths = new int[]{0, 0, 0, 0, 0, 10, 0, 0, 10, 0, 0, 0};
		gbl_panel_1.rowHeights = new int[]{0, 5, 0, 5, 0, 5, 0, 5, 0, 5, 0, 5, 0, 0};
		gbl_panel_1.columnWeights = new double[]{0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, Double.MIN_VALUE};
		gbl_panel_1.rowWeights = new double[]{0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, Double.MIN_VALUE};
		panel_1.setLayout(gbl_panel_1);

		lblPresets = new JLabel("parameter preset");
		GridBagConstraints gbc_lblPresets = new GridBagConstraints();
		gbc_lblPresets.anchor = GridBagConstraints.EAST;
		gbc_lblPresets.insets = new Insets(0, 0, 5, 5);
		gbc_lblPresets.gridx = 0;
		gbc_lblPresets.gridy = 0;
		panel_1.add(lblPresets, gbc_lblPresets);

		comboBoxPresets = new JComboBox();
		GridBagConstraints gbc_comboBoxPrestets = new GridBagConstraints();
		gbc_comboBoxPrestets.insets = new Insets(0, 0, 5, 5);
		comboBoxPresets.setModel(new DefaultComboBoxModel(ParameterPresets.presets));
		comboBoxPresets.setSelectedItem(ParameterPresets.standard);
		comboBoxPresets.addActionListener(ParameterPresets.instance.new PresetListener());
		gbc_comboBoxPrestets.gridwidth = 2;
		gbc_comboBoxPrestets.fill = GridBagConstraints.HORIZONTAL;
		gbc_comboBoxPrestets.gridx = 1;
		gbc_comboBoxPrestets.gridy = 0;
		panel_1.add(comboBoxPresets, gbc_comboBoxPrestets);

	
		panIdPrefix = new JTextField();
		//TODO		panIdPrefix.setToolTipText(ToolTips.outputpathTip);
		GridBagConstraints gbc_panIdPrefix = new GridBagConstraints();
		gbc_panIdPrefix.gridwidth = 3;
		gbc_panIdPrefix.insets = new Insets(0, 0, 5, 5);
		gbc_panIdPrefix.fill = GridBagConstraints.HORIZONTAL;
		gbc_panIdPrefix.gridx = 8;
		gbc_panIdPrefix.gridy = 0;
		panel_1.add(panIdPrefix, gbc_panIdPrefix);
		panIdPrefix.setColumns(10);

		separator = new JSeparator();
		GridBagConstraints gbc_separator = new GridBagConstraints();
		gbc_separator.fill = GridBagConstraints.HORIZONTAL;
		gbc_separator.gridwidth = 14;
		gbc_separator.insets = new Insets(0, 0, 5, 0);
		gbc_separator.gridx = 0;
		gbc_separator.gridy = 2;
		panel_1.add(separator, gbc_separator);

		JLabel lblOverLap = new JLabel("Gene Overlap Threshold");
		//TODO		lblCliffHeight.setToolTipText(ToolTips.stepHeightTip);
		GridBagConstraints gbc_lblOverLap = new GridBagConstraints();
		gbc_lblOverLap.insets = new Insets(0, 0, 5, 5);
		gbc_lblOverLap.anchor = GridBagConstraints.EAST;
		gbc_lblOverLap.gridx = 0;
		gbc_lblOverLap.gridy = 3;
		panel_1.add(lblOverLap, gbc_lblOverLap);

		frmtdtxtfldOverLap = new JSpinner();
		frmtdtxtfldOverLap.setToolTipText(ToolTips.stepHeightTip);
		frmtdtxtfldOverLap.setModel(new SpinnerNumberModel(new Double(0.5), new Double(0), new Double(1), new Double(0.05)));
		frmtdtxtfldOverLap.addChangeListener(ParameterPresets.instance.new SetToCustomListener());
		GridBagConstraints gbc_frmtdtxtfldOverLap = new GridBagConstraints();
		gbc_frmtdtxtfldOverLap.insets = new Insets(0, 0, 5, 5);
		gbc_frmtdtxtfldOverLap.fill = GridBagConstraints.HORIZONTAL;
		gbc_frmtdtxtfldOverLap.gridx = 2;
		gbc_frmtdtxtfldOverLap.gridy = 3;
		panel_1.add(frmtdtxtfldOverLap, gbc_frmtdtxtfldOverLap);

		JLabel lblDistanceThres = new JLabel("Gene Distance Threshold");
		//TODO		lblCliffHeight.setToolTipText(ToolTips.stepHeightTip);
		GridBagConstraints gbc_lblDistanceThresp = new GridBagConstraints();
		gbc_lblDistanceThresp.insets = new Insets(0, 0, 5, 5);
		gbc_lblDistanceThresp.anchor = GridBagConstraints.EAST;
		gbc_lblDistanceThresp.gridx = 0;
		gbc_lblDistanceThresp.gridy = 4;
		panel_1.add(lblDistanceThres, gbc_lblDistanceThresp);

		frmtdtxtfldDistanceThres = new JSpinner();
		frmtdtxtfldDistanceThres.setToolTipText(ToolTips.stepHeightTip);
		frmtdtxtfldDistanceThres.setModel(new SpinnerNumberModel(new Double(0.5), new Double(0), new Double(1), new Double(0.05)));
		frmtdtxtfldDistanceThres.addChangeListener(ParameterPresets.instance.new SetToCustomListener());
		GridBagConstraints gbc_frmtdtxtfldDistanceThres = new GridBagConstraints();
		gbc_frmtdtxtfldDistanceThres.insets = new Insets(0, 0, 5, 5);
		gbc_frmtdtxtfldDistanceThres.fill = GridBagConstraints.HORIZONTAL;
		gbc_frmtdtxtfldDistanceThres.gridx = 2;
		gbc_frmtdtxtfldDistanceThres.gridy = 4;
		panel_1.add(frmtdtxtfldDistanceThres, gbc_frmtdtxtfldDistanceThres);


		JLabel lblMaximumGeneSize = new JLabel("Maximum Gene Size");
		//TODO		lblCliffHeight.setToolTipText(ToolTips.stepHeightTip);
		GridBagConstraints gbc_lblMaximumGeneSize = new GridBagConstraints();
		gbc_lblMaximumGeneSize.insets = new Insets(0, 0, 5, 5);
		gbc_lblMaximumGeneSize.anchor = GridBagConstraints.EAST;
		gbc_lblMaximumGeneSize.gridx = 7;
		gbc_lblMaximumGeneSize.gridy = 3;
		panel_1.add(lblMaximumGeneSize, gbc_lblMaximumGeneSize);

		frmtdtxtstrMaximumGeneSize = new JTextField("20000");
		//TODO		panIdPrefix.setToolTipText(ToolTips.outputpathTip);
		GridBagConstraints gbc_frmtdtxtstrMaximumGeneSize = new GridBagConstraints();
		gbc_frmtdtxtstrMaximumGeneSize.gridwidth = 1;
		gbc_frmtdtxtstrMaximumGeneSize.insets = new Insets(0, 0, 5, 5);
		gbc_frmtdtxtstrMaximumGeneSize.fill = GridBagConstraints.HORIZONTAL;
		gbc_frmtdtxtstrMaximumGeneSize.gridx = 8;
		gbc_frmtdtxtstrMaximumGeneSize.gridy = 3;
		panel_1.add(frmtdtxtstrMaximumGeneSize, gbc_frmtdtxtstrMaximumGeneSize);
		frmtdtxtstrMaximumGeneSize.setColumns(10);

		chchbxPerformeRefinement = new JCheckBox();
		chchbxPerformeRefinement.setAction(new BlastDirectory());
		GridBagConstraints gbc_chckbxPerformeRefinement = new GridBagConstraints();
		gbc_chckbxPerformeRefinement.gridwidth = 1;
		gbc_chckbxPerformeRefinement.anchor = GridBagConstraints.WEST;
		gbc_chckbxPerformeRefinement.insets = new Insets(0, 0, 5, 5);
		gbc_chckbxPerformeRefinement.gridx = 0;
		gbc_chckbxPerformeRefinement.gridy = 5;
		panel_1.add(chchbxPerformeRefinement, gbc_chckbxPerformeRefinement);


		
		JLabel lblBlastPath = new JLabel("Path to Blast");
		//TODO		lblDataPath.setToolTipText(ToolTips.outputpathTip);
		GridBagConstraints gbc_lblBlastPath = new GridBagConstraints();
		gbc_lblBlastPath.insets = new Insets(0, 0, 5, 5);
		gbc_lblBlastPath.anchor = GridBagConstraints.EAST;
		gbc_lblBlastPath.gridx = 7;
		gbc_lblBlastPath.gridy = 5;
		panel_1.add(lblBlastPath, gbc_lblBlastPath);

		txtBlastPath = new JTextField();
		txtBlastPath.setToolTipText(ToolTips.outputpathTip);
		GridBagConstraints gbc_txtBlastPath = new GridBagConstraints();
		gbc_txtBlastPath.gridwidth = 5;
		gbc_txtBlastPath.insets = new Insets(0, 0, 5, 5);
		gbc_txtBlastPath.fill = GridBagConstraints.HORIZONTAL;
		gbc_txtBlastPath.gridx = 8;
		gbc_txtBlastPath.gridy = 5;
		panel_1.add(txtBlastPath, gbc_txtBlastPath);
		txtBlastPath.setColumns(10);
		txtBlastPath.setEditable(false);

		btnBlastFolder = new JButton("...");
		GridBagConstraints gbc_btnBlastFolder = new GridBagConstraints();
		gbc_btnBlastFolder.insets = new Insets(0, 0, 5, 0);
		gbc_btnBlastFolder.gridx = 20;
		gbc_btnBlastFolder.gridy = 5;
		panel_1.add(btnBlastFolder, gbc_btnBlastFolder);
		btnBlastFolder.setAction(new ChooseBlastFolder(txtBlastPath));
//		btnBlastFolder.setToolTipText(ToolTips.alignmentfileTip);
		btnBlastFolder.setEnabled(false);
		
		
		
		lblRefinementWindow = new JLabel("Refinement window");
		//lblNumberOfCores.setToolTipText(ToolTips.numGenomesTip);
		GridBagConstraints gbc_lblRefinementWindow = new GridBagConstraints();
		gbc_lblRefinementWindow.gridwidth = 1;
		gbc_lblRefinementWindow.anchor = GridBagConstraints.EAST;
		gbc_lblRefinementWindow.insets = new Insets(0, 0, 5, 5);
		gbc_lblRefinementWindow.gridx = 7;
		gbc_lblRefinementWindow.gridy = 6;
		panel_1.add(lblRefinementWindow, gbc_lblRefinementWindow);

		refinementWindow = new JSpinner();
		//cores.setToolTipText(ToolTips.numGenomesTip);
		refinementWindow.setModel(new SpinnerNumberModel(100, 10, Integer.MAX_VALUE, 25));
		GridBagConstraints gbc_refinementWindow = new GridBagConstraints();
		gbc_refinementWindow.anchor = GridBagConstraints.WEST;
		//	gbc_spinnerGenomes.insets = new Insets(0, 0, 5, 0);
		gbc_refinementWindow.gridx = 8;
		gbc_refinementWindow.gridy = 6;
		panel_1.add(refinementWindow, gbc_refinementWindow);
		refinementWindow.setEnabled(false);
		
		
		JTabbedPane inputParameterTab = new JTabbedPane(JTabbedPane.TOP);
		GridBagConstraints gbc_inputParameterTab = new GridBagConstraints();
		gbc_inputParameterTab.insets = new Insets(0, 0, 5, 0);
		gbc_inputParameterTab.gridwidth = 7;
		gbc_inputParameterTab.fill = GridBagConstraints.BOTH;
		gbc_inputParameterTab.gridx = 0;
		gbc_inputParameterTab.gridy = 4;
		panel.add(inputParameterTab, gbc_inputParameterTab);
		inputParameterTab.addTab("Input",panel_files);
		inputParameterTab.addTab("Parameter", panel_1);


		
		
		
		// Output

//		JPanel panel_2 = new JPanel();
//		panel_2.setBorder(new TitledBorder(null, "Output Settings", TitledBorder.LEADING, TitledBorder.TOP, null, null));
//		GridBagConstraints gbc_panel_2 = new GridBagConstraints();
//		gbc_panel_2.insets = new Insets(0, 0, 5, 0);
//		gbc_panel_2.gridwidth = 7;
//		gbc_panel_2.fill = GridBagConstraints.BOTH;
//		gbc_panel_2.gridx = 0;
//		gbc_panel_2.gridy = 7;
//		panel.add(panel_2, gbc_panel_2);
//		GridBagLayout gbl_panel_2 = new GridBagLayout();
//		gbl_panel_2.columnWidths = new int[]{0, 0, 0, 0, 0, 10, 0, 0, 10, 0, 0, 0};
//		gbl_panel_2.rowHeights = new int[]{0, 5, 0, 5, 0, 5, 0, 5, 0, 5, 0, 5, 0, 0};
//		gbl_panel_2.columnWeights = new double[]{0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, Double.MIN_VALUE};
//		gbl_panel_2.rowWeights = new double[]{0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, Double.MIN_VALUE};
//		panel_2.setLayout(gbl_panel_2);
//		
//		
//		
//
//		JCheckBox chchbxWriteFrequencyMatrix = new JCheckBox("Save position-specific scoring matrix (PSSM)");
//		GridBagConstraints gbc_chckbxWriteFrequencyMatrix = new GridBagConstraints();
//		gbc_chckbxWriteFrequencyMatrix.gridwidth = 2;
//		gbc_chckbxWriteFrequencyMatrix.anchor = GridBagConstraints.WEST;
//		gbc_chckbxWriteFrequencyMatrix.insets = new Insets(0, 0, 5, 5);
//		gbc_chckbxWriteFrequencyMatrix.gridx = 0;
//		gbc_chckbxWriteFrequencyMatrix.gridy = 0;
//		panel_2.add(chchbxWriteFrequencyMatrix, gbc_chckbxWriteFrequencyMatrix);
//	
//		JCheckBox chchbxWriteMultiFastaDispensable = new JCheckBox("Save dispensable Genome");
//		chchbxWriteMultiFastaDispensable.setToolTipText(ToolTips.multiFastaDispensableTip);
//		GridBagConstraints gbc_chckbxWriteMultiFastaDispensable = new GridBagConstraints();
//		gbc_chckbxWriteMultiFastaDispensable.gridwidth = 1;
//		gbc_chckbxWriteMultiFastaDispensable.anchor = GridBagConstraints.EAST;
//		gbc_chckbxWriteMultiFastaDispensable.insets = new Insets(0, 0, 5, 5);
//		gbc_chckbxWriteMultiFastaDispensable.gridx = 0;
//		gbc_chckbxWriteMultiFastaDispensable.gridy = 1;

//		panel_2.add(chchbxWriteMultiFastaDispensable, gbc_chckbxWriteMultiFastaDispensable);

		JLabel lblPanPrefix = new JLabel("PanID Prefix");
		//TODO		lblCliffHeight.setToolTipText(ToolTips.stepHeightTip);
		GridBagConstraints gbc_lblPanPrefix = new GridBagConstraints();
		gbc_lblPanPrefix.insets = new Insets(0, 0, 5, 5);
		gbc_lblPanPrefix.anchor = GridBagConstraints.EAST;
		gbc_lblPanPrefix.gridx = 7;
		gbc_lblPanPrefix.gridy = 0;
		panel_1.add(lblPanPrefix, gbc_lblPanPrefix);


		
		// tabs for genomes

		tabbedPane = new JTabbedPane(JTabbedPane.TOP);
		GridBagConstraints gbc_tabbedPane = new GridBagConstraints();
		gbc_tabbedPane.insets = new Insets(0, 0, 5, 0);
		gbc_tabbedPane.gridwidth = 7;
		gbc_tabbedPane.fill = GridBagConstraints.BOTH;
		gbc_tabbedPane.gridx = 0;
		gbc_tabbedPane.gridy = 8;
		panel.add(tabbedPane, gbc_tabbedPane);



	

		
		//output text area
		
		JScrollPane scrollPane_1 = new JScrollPane();
		GridBagConstraints gbc_scrollPane_1 = new GridBagConstraints();
		gbc_scrollPane_1.gridwidth = 7;
		gbc_scrollPane_1.weighty = 1;
		gbc_scrollPane_1.insets = new Insets(0, 0, 5, 0);
		gbc_scrollPane_1.fill = GridBagConstraints.BOTH;
		gbc_scrollPane_1.gridx = 0;
		gbc_scrollPane_1.gridy = 9;

		panel.add(scrollPane_1, gbc_scrollPane_1);
		
		textAreaConsole = new JTextArea();
		textAreaConsole.setRows(5);
		((DefaultCaret)textAreaConsole.getCaret()).setUpdatePolicy(DefaultCaret.ALWAYS_UPDATE);
		scrollPane_1.setViewportView(textAreaConsole);


		JPanel panel_5 = new JPanel();
		GridBagConstraints gbc_panel_5 = new GridBagConstraints();
		gbc_panel_5.gridwidth = 7;
		gbc_panel_5.fill = GridBagConstraints.BOTH;
		gbc_panel_5.gridx = 0;
		gbc_panel_5.gridy = 10;
		panel.add(panel_5, gbc_panel_5);
		GridBagLayout gbl_panel_5 = new GridBagLayout();
		gbl_panel_5.columnWidths = new int[]{0, 0, 0, 0, 0, 0,0};
		gbl_panel_5.rowHeights = new int[]{0, 0};
		gbl_panel_5.columnWeights = new double[]{0.0, 0.0, 1.0, 0.0, 0.0, Double.MIN_VALUE};
		gbl_panel_5.rowWeights = new double[]{0.0, Double.MIN_VALUE};
		panel_5.setLayout(gbl_panel_5);

		JButton btnLoad = new JButton("Load");
		GridBagConstraints gbc_btnLoad = new GridBagConstraints();
		gbc_btnLoad.insets = new Insets(0, 0, 0, 5);
		gbc_btnLoad.gridx = 0;
		gbc_btnLoad.gridy = 0;
		panel_5.add(btnLoad, gbc_btnLoad);
		btnLoad.setAction(new LoadConfigAction());

		JButton btnSave = new JButton("Save");
		GridBagConstraints gbc_btnSave = new GridBagConstraints();
		gbc_btnSave.insets = new Insets(0, 0, 0, 5);
		gbc_btnSave.gridx = 1;
		gbc_btnSave.gridy = 0;
		panel_5.add(btnSave, gbc_btnSave);
		btnSave.setAction(new SaveConfigAction());

		btnCancel = new JButton("cancel");
		GridBagConstraints gbc_btnCancel = new GridBagConstraints();
		gbc_btnCancel.insets = new Insets(0, 0, 0, 5);
		gbc_btnCancel.gridx = 3;
		gbc_btnCancel.gridy = 0;
		panel_5.add(btnCancel, gbc_btnCancel);
		btnCancel.setAction(new CancelRunAction());

		JButton btnRun = new JButton("RUN");
		GridBagConstraints gbc_btnRun = new GridBagConstraints();
		gbc_btnRun.gridx = 4;
		gbc_btnRun.gridy = 0;
		panel_5.add(btnRun, gbc_btnRun);
		btnRun.setAction(new RunFromGuiAction());
		
		JButton btnExit = new JButton("Exit");
		GridBagConstraints gbc_btnExit = new GridBagConstraints();
		gbc_btnExit.gridx = 5;
		gbc_btnExit.gridy = 0;
		panel_5.add(btnExit, gbc_btnExit);
		btnExit.setAction(new ExitAction());
	}

	private class RefreshAction extends AbstractAction {
		/**
		 * 
		 */
		private static final long serialVersionUID = -2788766605857798245L;
		public RefreshAction() {
			putValue(NAME, "Refresh");
			putValue(SHORT_DESCRIPTION, "Some short description");
		}
		public void actionPerformed(ActionEvent e) {



			if(!(txtFastaPath.getText().equals("")) && !(txtXmfaFile.getText().equals(""))){

				String fasta_folder = txtFastaPath.getText();

				if(fasta_folder.endsWith("/")){
					fasta_folder.subSequence(0, fasta_folder.length()-1);
				}
				
				File fasta_dir = new File(fasta_folder);

				String[] fasta_folder_content = fasta_dir.list(new FilenameFilter() {

					@Override
					public boolean accept(File dir, String name) {
						// TODO Auto-generated method stub
						return (name.endsWith(".fna") || name.endsWith(".fa") || name.endsWith(".fasta"));


					}
				});


				for(Component c : GUIHandler.theMainwin.tabbedPane.getComponents())
				{
					GenomeTab gt = (GenomeTab)c;


					String gt_name = gt.txtGenomename.getText();

					if(gt_name.contains(".")){

						gt_name = gt_name.split("\\.")[0];
						gt.txtGenomename.setText(gt_name);
					}

					for(String s : fasta_folder_content){

						if(s.contains(gt_name)){

							gt.txtGenomefasta.setText(fasta_folder + "/" + s);

						}

					}


				}


			}

			if(!(txtGFFPath.getText().equals("")) && !(txtXmfaFile.getText().equals(""))){

				String gff_folder = txtGFFPath.getText();

				File gff_dir = new File(gff_folder);

				String[] gff_folder_content = gff_dir.list(new FilenameFilter() {

					@Override
					public boolean accept(File dir, String name) {
						// TODO Auto-generated method stub
						return (name.endsWith(".gff") || name.endsWith(".gff3") || name.endsWith(".gb") || name.endsWith(".gbk"));


					}
				});

				for(Component c : GUIHandler.theMainwin.tabbedPane.getComponents())
				{
					GenomeTab gt = (GenomeTab)c;

					String gt_name = gt.txtGenomename.getText();

					if(gt_name.contains(".")){

						gt_name = gt_name.split("\\.")[0];
					}

					for(String s : gff_folder_content){

						if(s.contains(gt_name)){

							gt.txtGenomeanno.setText(gff_folder +"/"+ s);

						}

					}


				}


			}

		}
	}


	private class GenomesSetAction extends AbstractAction {
		/**
		 * 
		 */
		private static final long serialVersionUID = -7242823398209492522L;
		public GenomesSetAction() {
			putValue(NAME, "Set");
			putValue(SHORT_DESCRIPTION, "Some short description");
		}
		public void actionPerformed(ActionEvent e) {

			int numGenomes = (Integer) GUIHandler.theMainwin.spinnerGenomes.getValue();

			//remove tabs if necessary
			while(GUIHandler.theMainwin.tabbedPane.getComponentCount()>numGenomes)
				GUIHandler.theMainwin.tabbedPane.remove(GUIHandler.theMainwin.tabbedPane.getComponentCount()-1);

			//add tabs if necessary
			if(numGenomes>GUIHandler.theMainwin.tabbedPane.getComponentCount())
			{
				for(int i=GUIHandler.theMainwin.tabbedPane.getComponentCount(); i<numGenomes; i++)
					GUIHandler.theMainwin.tabbedPane.addTab("Genome "+(i+1), new GenomeTab(GUIHandler.theMainwin, 1));
			}

			//clear RNA-seq data cache
			GUIHandler.clearCache();
		}
	}
	
	
	private class ExitAction extends AbstractAction {
		/**
		 * 
		 */
		private static final long serialVersionUID = -7242823398209492522L;
		public ExitAction() {
			putValue(NAME, "Exit");
			
		}
		public void actionPerformed(ActionEvent e) {

			int option = JOptionPane.showConfirmDialog(null,
	                "Do you really want to close the program?",
	                "Exit",
	                JOptionPane.YES_NO_OPTION);
			
			if(option == JOptionPane.YES_OPTION) {
				System.out.println("Bye, bye :-(");
				System.exit(0);
			}
		}
	}

	private class BlastDirectory extends AbstractAction{

		/**
		 * 
		 */
		private static final long serialVersionUID = -8498539470128817022L;

		public BlastDirectory() {
			putValue(NAME, "Perform a refinement");
			putValue(SHORT_DESCRIPTION, "Select if the overlapping orthologous groups should be refined");
		}
		
		@Override
		public void actionPerformed(ActionEvent e) {
			// TODO Auto-generated method stub
			boolean b = GUIHandler.theMainwin.chchbxPerformeRefinement.isSelected();
			GUIHandler.theMainwin.txtBlastPath.setEditable(b);
			GUIHandler.theMainwin.btnBlastFolder.setEnabled(b);
			GUIHandler.theMainwin.refinementWindow.setEnabled(b);
			if(b){
				GUIHandler.theMainwin.txtBlastPath.setBackground(Color.WHITE);
			} else {
				GUIHandler.theMainwin.txtBlastPath.setBackground(Color.lightGray);
			}
		}
		
	}
	
	
	private class ChooseBlastFolder extends AbstractAction {

		/**
		 * 
		 */
		private static final long serialVersionUID = 4320672672779152784L;
		
		private int fileSelMode = JFileChooser.DIRECTORIES_ONLY;
		JTextField myField;
		
		public ChooseBlastFolder(JTextField myField)
		{
			putValue(NAME, "...");
			this.myField = myField;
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
	
	private class MaxCoreSetAction extends AbstractAction {
		/**
		 * 
		 */
		private static final long serialVersionUID = -3030982665405418362L;
		public MaxCoreSetAction() {
			putValue(NAME, "Max");
			putValue(SHORT_DESCRIPTION, "Some short description");
		}
		public void actionPerformed(ActionEvent e) {

			int maxCores = Runtime.getRuntime().availableProcessors();

			//remove tabs if necessary
			GUIHandler.theMainwin.cores.setValue(maxCores);
		}
	}

	public boolean checkConfig()
	{
		//check everything
		boolean somethingWrong = false;

		//Alignment IDs unique and non-empty?
		Set<String> stringSet = new HashSet<String>();
		GenomeTab gt;
		boolean someEmpty = false;
		for(Component c : this.tabbedPane.getComponents())
		{
			gt = (GenomeTab)c;
			stringSet.add(gt.txtAlgnId.getText().trim());

			if(gt.txtAlgnId.getText().trim().length()==0)
				someEmpty=true;
		}
		if(stringSet.size()!=this.tabbedPane.getComponents().length)
		{
			JOptionPane.showMessageDialog(null, "The alignment IDs of the different genomes are not unique.\nMake sure that the alignment ID of each genome matches the one in the alignment file.", "Alignment IDs not unique!", JOptionPane.WARNING_MESSAGE);
			somethingWrong=true;
		}
		if(someEmpty)
		{
			JOptionPane.showMessageDialog(null, "One or more alignment IDs are empty.\nMake sure that the alignment ID of each genome matches the one in the alignment file.", "Alignment IDs empty!", JOptionPane.WARNING_MESSAGE);
			somethingWrong=true;
		}

		//Genome Names unique and non-empty?
		stringSet = new HashSet<String>();
		someEmpty = false;
		for(Component c : this.tabbedPane.getComponents())
		{
			gt = (GenomeTab)c;
			stringSet.add(gt.txtGenomename.getText().trim());

			if(gt.txtGenomename.getText().trim().length()==0)
				someEmpty=true;
		}
		if(stringSet.size()!=this.tabbedPane.getComponents().length)
		{
			JOptionPane.showMessageDialog(null, "The names of the different genomes are not unique.", "Genome names not unique!", JOptionPane.WARNING_MESSAGE);
			somethingWrong=true;
		}
		if(someEmpty)
		{
			JOptionPane.showMessageDialog(null, "One or more genome names are empty.", "Genome names empty!", JOptionPane.WARNING_MESSAGE);
			somethingWrong=true;
		}

//		if(this.panIdPrefix.getText().equals("")){
			
//			JOptionPane.showMessageDialog(null, "Please set PanID Prefix", "PanID Prefix is empty!", JOptionPane.WARNING_MESSAGE);
//			somethingWrong=true;
//		}

		if(this.txtDataPath.getText().equals("")){

			JOptionPane.showMessageDialog(null, "Please set the Output Directory", "Output Directory is empty!", JOptionPane.WARNING_MESSAGE);
			somethingWrong=true;
		}

		if( this.chchbxPerformeRefinement.isSelected() && this.txtBlastPath.getText().equalsIgnoreCase("")) {
			
			
			JOptionPane.showMessageDialog(null, "Refinement was selected, but no path to local BLAST tool is given!", "Path to local BLAST tool is empty!", JOptionPane.WARNING_MESSAGE);
			somethingWrong=true;
			
		}
		
		
		return somethingWrong;
	}

	public Map<String,String> getConfigValues()
	{
		Map<String, String> values = new HashMap<String, String>();

		//standard
		if(this.txtProjectName.getText().trim().length()>0)
			values.put("projectName", this.txtProjectName.getText());


		//xmfa
		values.put("alignment", this.txtXmfaFile.getText());
		values.put("output", this.txtDataPath.getText());

		//id list
		StringBuffer sb = new StringBuffer();
		boolean first = true;
		for(Component c : tabbedPane.getComponents())
		{
			if(first)
			{
				sb.append(((GenomeTab)c).txtAlgnId.getText());
				first=false;
			}
			else
				sb.append(","+((GenomeTab)c).txtAlgnId.getText());
		}
//		values.put("idList", sb.toString());

//		values.put("numberOfGenomes", ((Integer) this.spinnerGenomes.getValue()).toString());

		//take genome and anno from first tab if conditions are compared
		//	String firstFasta = ((GenomeTab)tabbedPane.getComponentAt(0)).txtGenomefasta.getText();
		//	String firstAnno = ((GenomeTab)tabbedPane.getComponentAt(0)).txtGenomeanno.getText();

		values.put("prefix", this.panIdPrefix.getText());

		//names
		for(Component c : tabbedPane.getComponents())
		{
			values.put("outputPrefix_"+((GenomeTab)c).txtAlgnId.getText(),((GenomeTab)c).txtGenomename.getText());
		}

		//fasta
		for(Component c : tabbedPane.getComponents())
		{
			values.put("genome_"+((GenomeTab)c).txtAlgnId.getText(),((GenomeTab)c).txtGenomefasta.getText());
		}

		//annotation
		for(Component c : tabbedPane.getComponents())
		{
			values.put("annotation_"+((GenomeTab)c).txtAlgnId.getText(),((GenomeTab)c).txtGenomeanno.getText());
		}

		values.put("overlap_threshold", ((Double) this.frmtdtxtfldOverLap.getValue()).toString());
		values.put("distance_threshold", ((Double) this.frmtdtxtfldDistanceThres.getValue()).toString());
		values.put("maximum_gene_size", this.frmtdtxtstrMaximumGeneSize.getText());
		values.put("prefix", this.panIdPrefix.getText());
		values.put("threads", ((Integer) this.cores.getValue()).toString());

//		if( this.preferredGenome  != null){
			values.put("preferred_genome", "1");//this.preferredGenome);
//		} else {
//			values.put("preferred_genome",((GenomeTab) tabbedPane.getComponentAt(0)).txtGenomefasta.getText());
//		}
		
		
		if( this.chchbxPerformeRefinement.isSelected() ){
			
			values.put("refinement", "true");
			values.put("blast", this.txtBlastPath.getText());
			values.put("refinement_window_size", String.valueOf(this.refinementWindow.getValue()));
			
		} else {
			
			values.put("refinement", "false");
		}
		
		
		
		return values;
	}

	public void loadConfigValues(File configFile)
	{
		Config.readConfigFile(configFile.getAbsolutePath());

		//project name
		if(Config.entryExists("projectName"))
			this.txtProjectName.setText(Config.getString("projectName"));

		

		this.btnSetNoGenomes.doClick();

		//parameters
		this.frmtdtxtfldOverLap.setValue(Config.getDouble("overlap_threshold"));
		this.frmtdtxtfldDistanceThres.setValue(Config.getDouble("distance_threshold"));
		this.frmtdtxtstrMaximumGeneSize.setText(Config.getString("maximum_gene_size"));
		this.panIdPrefix.setText(Config.getString("prefix"));
		this.preferredGenome = Config.getString("preferred_genome");
		this.cores.setValue(Config.getInt("threads"));


		//xmfa

		this.txtXmfaFile.setText(Config.getString("alignment"));

		//id list

//		String[] ids = Config.getString("idList").split(",");


		this.txtDataPath.setText(Config.getString("output"));

		GenomeTab gt;

		
		int ids = Config.getGenomeSequenceFiles().size();
		
		this.spinnerGenomes.setValue(ids);
		
		GenomesSetAction gsa = new GenomesSetAction();
		gsa.actionPerformed(null);
		
		
		
		for(int i=1; i<=ids; i++)
		{
			String id = String.valueOf(i);
			
			gt = (GenomeTab) tabbedPane.getComponentAt(i-1);

			gt.txtAlgnId.setText(id);

			gt.txtGenomename.setText(Config.getString("outputPrefix_"+id));

			//			if(this.comboBoxStudy.getSelectedIndex()==0 || i==0)//for the first one in any case
			//			{
			gt.txtGenomefasta.setText(Config.getString("genome_"+id ));
			gt.txtGenomeanno.setText(Config.getString("annotation_"+id ));
			//			}

//			if(this.preferredGenome.equals(gt.txtGenomefasta.getText())){
//
//				gt.prefGenome.setSelected(true);
//
//			}

			
		}
		
		gt = (GenomeTab) tabbedPane.getComponentAt(0);
		this.txtFastaPath.setText( gt.txtGenomefasta.getText().split(gt.txtGenomename.getText())[0]);
		this.txtGFFPath.setText( gt.txtGenomeanno.getText().split(gt.txtGenomename.getText())[0]);

		for(int i=1; i<=ids ; i++)
		{
			this.tabbedPane.setTitleAt(i-1, Config.getString("outputPrefix_"+String.valueOf(i)));
		}
		
		
		boolean refine = Config.getBoolean("refinement");

		if(refine){
			this.chchbxPerformeRefinement.setSelected(refine);
			this.txtBlastPath.setText(Config.getString("blast"));
			this.refinementWindow.setValue(Config.getRefinementWindowSize());
			
			this.txtBlastPath.setEditable(refine);
			this.refinementWindow.setEnabled(refine);
			this.btnBlastFolder.setEnabled(refine);
		}

	}

	public void setNamesAndIDsFromXMFA()
	{
		try{

			Map<String,String> nameMap = new HashMap<String, String>();

			BufferedReader br = new BufferedReader(new FileReader(txtXmfaFile.getText()));

			int i=1;
			String[] fields;
			for(String line=br.readLine();line!=null;line=br.readLine())
			{
				line=line.trim();

				if(line.length()==0)
					continue;

				//header finished
				if(line.startsWith(">"))
					break;

				//entry
				if(line.startsWith("#Sequence"+i+"File"))
				{
					fields = line.split("\t");

					if(fields.length<2)
					{
						JOptionPane.showMessageDialog(null, "The header of the alignment file is missing or not in proper format (Mauve xmfa format).\nGenome names and alignment IDs cannot be parsed from the file.\nPlease set them manually.", "Error", JOptionPane.ERROR_MESSAGE);
						return;
					}

					fields = fields[1].split("/|\\\\");

					nameMap.put(Integer.toString(i++), fields[fields.length-1]);
				}
			}

			br.close();

			//no entries
			if(nameMap.size()==0)
			{
				JOptionPane.showMessageDialog(null, "The header of the alignment file is missing or not in proper format (Mauve xmfa format).\nGenome names and alignment IDs cannot be parsed from the file.\nPlease set them manually.", "Error", JOptionPane.ERROR_MESSAGE);
				return;
			}


			//number of entries does not match
			if(nameMap.size()!=(Integer)this.spinnerGenomes.getValue())
			{
				int option = JOptionPane.showConfirmDialog(null, "The number of genomes in the alignment file is "+nameMap.size()+".\nDo you want to set the number of genomes in the study to that value?");
				if(option == JOptionPane.YES_OPTION)
				{
					this.spinnerGenomes.setValue(nameMap.size());
					this.btnSetNoGenomes.doClick();
				}
				else
					return;
			}

			//set values
			GenomeTab gt;
			for(int j=0; j<nameMap.size(); j++)
			{
				gt = (GenomeTab) this.tabbedPane.getComponentAt(j);
				gt.txtGenomename.setText(nameMap.get(Integer.toString(j+1)));
				gt.txtAlgnId.setText(Integer.toString(j+1));
			}

		}catch(Throwable t)
		{
			JOptionPane.showMessageDialog(null, "An error occured while parsing the alignment file:\n"+t.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
		}

	}
}
