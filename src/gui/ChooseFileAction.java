package gui;

import java.awt.Component;
import java.awt.event.ActionEvent;
import java.io.File;
import java.io.FilenameFilter;

import javax.swing.AbstractAction;
import javax.swing.JFileChooser;
import javax.swing.JTextField;

import main.GUIHandler;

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
		
		if(this.myField == GUIHandler.theMainwin.txtDataPath){
			return;
		}

		
		if(!(GUIHandler.theMainwin.txtFastaPath.getText().equals("")) && !(GUIHandler.theMainwin.txtXmfaFile.getText().equals(""))){

			String fasta_folder = GUIHandler.theMainwin.txtFastaPath.getText();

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
				}

				for(String s : fasta_folder_content){

					if(s.contains(gt_name)){

						gt.txtGenomefasta.setText(fasta_folder + "/" + s);

					}

				}


			}


		}

		if(!(GUIHandler.theMainwin.txtGFFPath.getText().equals("")) && !(GUIHandler.theMainwin.txtXmfaFile.getText().equals(""))){

			String gff_folder = GUIHandler.theMainwin.txtGFFPath.getText();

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
