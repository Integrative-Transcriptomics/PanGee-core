package io.snapshot;

import java.io.InputStream;
import java.io.OutputStream;
import java.util.HashMap;

import datastructure.PanGenome;




public abstract class Snapshot {

	
	
	public final static Snapshot getNewestVersion() {
		return new Snapshot_v1_0();
	}

	public final static Snapshot getNewestVersion(PanGenome panG) {
		return new Snapshot_v1_0(panG);
	}
	
	protected abstract String supportedVersion();
	
	public abstract void write(final OutputStream ostr) throws Exception;
	
	public abstract void setPanGenome(PanGenome panGenome);

	public abstract PanGenome read(final InputStream in, PanGenome panG, HashMap<String, String> panIdMap) throws Exception;
	
}
