package roadgraph;

public class TSPCompare {
	
	public static boolean isBetterPath(double propPath, double currPath) {
		return ( (int) ((currPath+0.005)*100) > (int) ((propPath+0.005)*100));
	}
}
