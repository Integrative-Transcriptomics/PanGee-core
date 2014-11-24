package supergenome;

import java.util.LinkedList;
import java.util.List;



public class XmfaSequence 
{

	private String sourceId;
	private int start;
	private int end;
	private char strand;
	private String seq;
	
	public XmfaSequence(String sourceId, int start, int end, char strand,String seq) 
	{
		this.sourceId = sourceId;
		this.start = start;
		this.end = end;
		this.strand = strand;
		this.seq = seq;
	}
	
	public XmfaSequence(XmfaSequence xmfa1, XmfaSequence xmfa2)
	{
		if(!xmfa1.getSourceId().equals(xmfa2.getSourceId()))
			throw new IllegalArgumentException();
		
		if(xmfa1.getStrand()!=xmfa2.getStrand())
			throw new IllegalArgumentException();
		
		if( xmfa1.getStart()<xmfa2.getStart() && xmfa1.getEnd()>xmfa2.getStart() || xmfa2.getStart()<xmfa1.getStart() && xmfa2.getEnd()>xmfa1.getStart())
			throw new IllegalArgumentException();
		
		StringBuffer s = new StringBuffer();
		
		//todo continue
	}

	public String getSourceId() {
		return sourceId;
	}

	public int getStart() {
		return start;
	}

	public int getEnd() {
		return end;
	}

	public char getStrand() {
		return strand;
	}

	public String getSeq() {
		return seq;
	}

	public String markBigGaps(int minGapLength)
	{
		StringBuffer tmp = new StringBuffer(seq);
		
		int memIndex = 0;
		int tmpLength=0;
		
		boolean inGap=false;
		
		for(int i=0; i<tmp.length(); i++)
		{
			if(inGap)
			{
				//gap extension?
				if(tmp.charAt(i)=='-')
					tmpLength++;
				else
				{
					//long enough
					if(tmpLength>=minGapLength)
					{
						for(int j=memIndex; j<=memIndex+tmpLength-1; j++)
							tmp.setCharAt(j, '_');
					}
					memIndex=0;
					tmpLength=0;
					
					inGap=false;
				}
			}
			else
			{
				//start gap?
				if(tmp.charAt(i)=='-')
				{
					memIndex=i;
					tmpLength=1;
					inGap=true;
				}
			}
		}
		return tmp.toString();
	}
	
	public List<Integer> getBreakPoints(int minGapLength)
	{
		int tmpLength=0;
		
		List<Integer> breaks = new LinkedList<Integer>();
		
		if( false)//!Config.getBoolean("createSubBlocks"))
		{
			breaks.add(seq.length()-1);
			return breaks;
		}
		
		boolean inGap=seq.charAt(0)=='-';
		
		for(int i=0; i<seq.length(); i++)
		{
			if(inGap)
			{
				//gap extension?
				if(seq.charAt(i)=='-')
					tmpLength++;
				else
				{
					//long enough
					if(tmpLength>=minGapLength)
					{
						breaks.add(-(i-1));
					}
					
					tmpLength=0;
					
					inGap=false;
				}
			}
			else
			{
				//start gap?
				if(seq.charAt(i)=='-')
				{
					breaks.add(i-1);
					tmpLength=1;
					inGap=true;
				}
			}
		}
		
		if(inGap)
			if(tmpLength>=minGapLength)
			{
				breaks.add(-(seq.length()-1));
			}
			else
				breaks.add(seq.length()-1);
		else
			breaks.add(seq.length()-1);
		
		return breaks;
	}
	
	public String getXmfaRegion(int startPos, int endPos, String newSeq){

		int count = this.getStart() -1;
		int startOfExchange = -1;
		int endOfExchange = -1;

		char[] align = 	this.getSeq().toCharArray();

		for(int i = 0; i < align.length; i++){	

			if (align[i] != '-') {
				count++;	    	 
			}


			if(count == startPos && startOfExchange == -1){
				startOfExchange = i;
			}

			if(count == endPos +1){
				endOfExchange = i;
			}

		}
		
		return this.getSeq().substring(startOfExchange, endOfExchange);
		
	}
	
	public int positionInAlignment(int positionInGenome){


		int count = 0;

		int tmp = 0;

		char[] align = 	this.getSeq().toCharArray();

		if(this.strand == '+'){

			count = this.getStart() -1;
			tmp = count;
			for(int i = 0; i < align.length; i++){	

				if(count == positionInGenome){
					return i;
				}

				if (align[i] != '-') {
					count++;	    	 
				}
			}

		} else {

			count = this.getEnd();
			tmp = count;
			for(int i =  0 ; i < align.length; i++){	

				if(count == positionInGenome){
					return i;
				}

				if (align[i] != '-') {
					count--;	    	 
				}
			}
		}

		System.out.println("count start " + tmp);
		System.out.println("posInGenome " + positionInGenome);
		System.out.println("count " + count);

		return -1;


	}
	
	public int positionInGenome(int positionInAlignment){




		char[] align = 	this.getSeq().toCharArray();

		if(this.strand == '+'){

			int count = this.getStart() -1;

			for(int i = 0; i < align.length; i++){	

				if (align[i] != '-') {
					count++;	    	 
				}

				if(i == positionInAlignment){
					return count;
				}


			}

		} else {

			int count = this.getEnd() +1;

			for(int i = align.length; i > 0; i--){	

				if (align[i] != '-') {
					count--;	    	 
				}

				if(i == positionInAlignment){
					return count;
				}


			}

		}
		return -1;

	}
	
	public XmfaSequence replaceLocalRegion(int startPos, int endPos, String newSeq){
		 		
	        		
	    String seq = this.seq.substring(0,startPos-1) + newSeq + this.seq.substring(endPos, this.seq.length());

		return new XmfaSequence(this.getSourceId(), this.getStart(), this.getEnd(), this.getStrand(),seq);
	
	
	}
	
	
	public int numberOfBases(String s){
		
		int result = 0;
		
		for(char c : s.toCharArray()){
			
			if(c != '-'){
				result++;
			}
			
		}
		return result;
	}
	
	public XmfaSequence replaceLocalRegion2(String oldSeq, String newSeq){
		
		//System.out.println("before replacing : " + this.seq.length());
		//System.out.println("new seq length : "  + newSeq.length());
		
		String s = this.seq;
		int start = s.indexOf(oldSeq);
		int end = start + oldSeq.length();
		
		if(start == -1){
			
			System.err.println("Problem occured while improving old Alignment");
		//	System.out.println(start);
		} else {
			
			s = s.substring(0, start) + newSeq + s.substring(end, s.length());
			
			
		}
		
		this.seq =  s;
	
		
		
		//System.out.println("after : " + this.seq.length());
		
		return new XmfaSequence(this.getSourceId(), this.getStart(), this.getEnd(), this.getStrand(),this.getSeq());
	
	
	}
	
	
	public boolean withinSequence(int s , int e){
		
		return this.getStart() <= s && e <= this.getEnd() ;
	}
	
}
