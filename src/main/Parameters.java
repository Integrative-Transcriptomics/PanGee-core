package main;


public class Parameters {
	

	
	
	

/*		
		public static int maxGapLengthInGene =  Config.getInt("MaxGapLengthInGene");
		public static double overlapThreshold = Config.getDouble("OverlapThreshold");
		public static double distanceThreshold = Config.getDouble("DistanceThreshold");
		public static int maximumGeneSize = Config.getInt("maximumGeneSize");
		public static double simpleOverlapTreshold = Config.getDouble("simpleOverlapTreshold");
		public static boolean clustal_refinement = Config.getBoolean("clustal_refinement");
		public static boolean ortholog_validation = Config.getBoolean("ortholog_validation");
		public static String prefix = Config.getString("prefix");
		public static String preferredGenome = Config.getString("preferredGenome");
*/
	
	public static int maxGapLengthInGene =  1000000000;//Config.getInt("MaxGapLengthInGene");
	public static double overlapThreshold = 0.5;//Config.getDouble("OverlapThreshold");
	public static double distanceThreshold = 0.5;//Config.getDouble("DistanceThreshold");
	public static int maximumGeneSize = 20000;//Config.getInt("maximumGeneSize");
	public static double simpleOverlapThreshold = 0.0;//Config.getDouble("simpleOverlapTreshold");
	public static boolean clustal_refinement = false;//Config.getBoolean("clustal_refinement");
	public static boolean ortholog_validation = false;//Config.getBoolean("ortholog_validation");
	public static String prefix = Config.getString("prefix");
	public static String preferredGenome = Config.getString("preferred_genome");
	public static int threads = Config.getInt("threads");
	
	
	/*
	
	//normalization
	public static double normPercentile			= Config.getDouble("normPercentile");

	//core prediction
	public static double minCliffHeight			= Config.getDouble("minCliffHeight");
	public static double minCliffHeightDiscount	= Config.getDouble("minCliffHeightDiscount");
	public static double minCliffFactor			= Config.getDouble("minCliffFactor");
	public static double minCliffFactorDiscount	= Config.getDouble("minCliffFactorDiscount");
	public static int    minPlateauLength		= Config.getInt("minPlateauLength");
	public static double minNormalHeight		= Config.getDouble("minNormalHeight");
	public static double min5primeToNormalFactor= Config.getDouble("min5primeToNormalFactor");
	public static double maxNormalTo5primeFactor= Config.getDouble("maxNormalTo5primeFactor");
	
	//TEX normalization
	public static double	texNormPercentile	= Config.getDouble("texNormPercentile");
	//public static int	texNormReferenceIndex	= Config.getInt("texNormReferenceIndex");
	
	//clustering
	public static int maxTSSinClusterDistance			= Config.getInt("maxTSSinClusterDistance");
	public static String TSSinClusterSelectionMethod	= Config.getString("TSSinClusterSelectionMethod");
	
	//comparison
	public static int minNumMatches	= 3;
	public static int allowedShift	= Config.getInt("allowedCompareShift");
	public static double minHeightFactorForDoubleCount = 10.0;
	
	//replicates
	public static int numReplicates = Config.getInt("numReplicates");
	public static int minNumRepMatches = Config.getInt("minNumRepMatches");
	public static int allowedRepShift	= Config.getInt("allowedRepCompareShift");

	//classification
	public static int maxUTRlength		= Config.getInt("maxUTRlength");
	public static int maxASutrLength	= Config.getInt("maxASutrLength");
	
	//other
	public static int maxGapLengthInGene = Config.getInt("maxGapLengthInGene");
	public static boolean writeNocornacFiles = Config.getBoolean("writeNocornacFiles");
	
	public static void refresh()
	{
		normPercentile			= Config.getDouble("normPercentile");

		//core prediction
		minCliffHeight			= Config.getDouble("minCliffHeight");
		minCliffHeightDiscount	= Config.getDouble("minCliffHeightDiscount");
		minCliffFactor			= Config.getDouble("minCliffFactor");
		minCliffFactorDiscount	= Config.getDouble("minCliffFactorDiscount");
		minPlateauLength		= Config.getInt("minPlateauLength");
		minNormalHeight			= Config.getDouble("minNormalHeight");
		min5primeToNormalFactor	= Config.getDouble("min5primeToNormalFactor");
		maxNormalTo5primeFactor	= Config.getDouble("maxNormalTo5primeFactor");
		
		//TEX normalization
		texNormPercentile	= Config.getDouble("texNormPercentile");
		//public static int	texNormReferenceIndex	= Config.getInt("texNormReferenceIndex");
		
		//clustering
		maxTSSinClusterDistance			= Config.getInt("maxTSSinClusterDistance");
		TSSinClusterSelectionMethod	= Config.getString("TSSinClusterSelectionMethod");
		
		//comparison
		minNumMatches	= 3;
		allowedShift	= Config.getInt("allowedCompareShift");
		minHeightFactorForDoubleCount = 10.0;
		
		//replicates
		numReplicates = Config.getInt("numReplicates");
		minNumRepMatches = Config.getInt("minNumRepMatches");
		allowedRepShift	= Config.getInt("allowedRepCompareShift");

		//classification
		maxUTRlength		= Config.getInt("maxUTRlength");
		maxASutrLength	= Config.getInt("maxASutrLength");
		
		//other
		maxGapLengthInGene = Config.getInt("maxGapLengthInGene");
		writeNocornacFiles = Config.getBoolean("writeNocornacFiles");
	}

	*/
}
