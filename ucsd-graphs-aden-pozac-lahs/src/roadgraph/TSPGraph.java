package roadgraph;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.ListIterator;
import java.util.Set;

import geography.GeographicPoint;
import util.GraphLoader;

// TODO: Auto-generated Javadoc
/**
 * The Class TSPGraph.
 */
public class TSPGraph {
	
	/** The num vertices. */
	private int numVertices;
	
	/** The num edges. */
	private int numEdges;
	
	/** The vertices. */
	private HashMap<GeographicPoint, MapNode> vertices;
	
	/** The capitals map. */
	private HashMap<String, GeographicPoint> capitalsMap;
	
	/** The reverse cap map. */
	private HashMap<GeographicPoint, String> reverseCapMap;
	
	/** The greedy path length. */
	private double greedyPathLength;
	
	/** The optimized path length. */
	private double optimizedPathLength;
	
	/** The map distances. */
	private HashMap<GeographicPoint, TSP_Node> mapDistances;
	
	/** The visited. */
	private Set<GeographicPoint> visited;
	
	/** The debug. */
	private boolean DEBUG = false;
	
	/**
	 * Create a new empty MapGraph.
	 */
	public TSPGraph() {
		numVertices = 0;
		numEdges = 0;
		vertices = new HashMap<GeographicPoint, MapNode>();
		greedyPathLength = Double.POSITIVE_INFINITY;
		optimizedPathLength = Double.POSITIVE_INFINITY;
	}

	/**
	 * Gets the greedy path length.
	 *
	 * @return the greedy path length
	 */
	double getGreedyPathLength() {
		return greedyPathLength;
	}
	
	/**
	 * Gets the optimized path length.
	 *
	 * @return the optimized path length
	 */
	double getOptimizedPathLength() {
		return optimizedPathLength;
	}
	
	/**
	 * Gets the reverseCapMap (maps a geographic point to a city).
	 *
	 * @return the reverse cap map
	 */
	HashMap<GeographicPoint,String> getReverseCapMap() {
		return reverseCapMap;
	}
	
	/**
	 * Add a node corresponding to an intersection at a Geographic Point If the
	 * location is already in the graph or null, this method does not change the
	 * graph.
	 * 
	 * @param location The location of the intersection
	 * @return true if a node was added, false if it was not (the node was already
	 *         in the graph, or the parameter is null).
	 */
	public boolean addVertex(GeographicPoint location) {
		if (location == null) {
			return false;
		} else if (vertices.containsKey(location)) {
			return false;
		}

		MapNode mapNode = new MapNode();
		vertices.put(location, mapNode);
		numVertices++;

		return true;
	}

	/**
	 * Adds a directed edge to the graph from pt1 to pt2. Precondition: Both
	 * GeographicPoints have already been added to the graph
	 * 
	 * @param from     The starting point of the edge
	 * @param to       The ending point of the edge
	 * @param roadName The name of the road
	 * @param roadType The type of the road
	 * @param length   The length of the road, in km
	 * @throws IllegalArgumentException If the points have not already been added as
	 *                                  nodes to the graph, if any of the arguments
	 *                                  is null, or if the length is less than 0.
	 */
	public void addEdge(GeographicPoint from, GeographicPoint to, String roadName, String roadType, double length)
			throws IllegalArgumentException {

		if ((from == null) || (!vertices.containsKey(from)))
			throw new IllegalArgumentException("\'from\' node cannot be null and must exist in graph");
		if ((to == null) || (!vertices.containsKey(to)))
			throw new IllegalArgumentException("\'to\' node cannot be null and must exist in graph");
		if (roadName == null)
			throw new IllegalArgumentException("roadName cannot be null");
		if (roadType == null)
			throw new IllegalArgumentException("roadType cannot be null");
		if (length < 0)
			throw new IllegalArgumentException("length cannot be negative");

		vertices.get(from).addEdge(to, roadName, roadType, length);
		numEdges++;
	}

	/**
	 * Return the intersections, which are the vertices in this graph.
	 * 
	 * @return The vertices in this graph as GeographicPoints
	 */
	public Set<GeographicPoint> getVertices() {
		return vertices.keySet();
	}

	/**
	 * Given the a list of points traversed in order, return the total distance
	 * traveled by looking up distance between points (calculated by explicit
	 * traversal previously) from a distanceMap.
	 *
	 * @param path        The in-order list of points
	 * @return - the total distance
	 */
	private Double calcTotalPathDistance(List<GeographicPoint> path) {
		double distance = 0.0;

		GeographicPoint curr;
		GeographicPoint next;

		ListIterator<GeographicPoint> it = path.listIterator();
		curr = it.next();
		while (it.hasNext()) {
			next = it.next();
			distance += mapDistances.get(curr).getDistToPoint(next);
			curr = next;
		}

		return distance;
	}

	/**
	 * Given a list of points to visit - assumed to be fully connected - calculate
	 * the distance between each point and every other point. Store the distance of
	 * each path in an HashMap. Throws an IllegalArgumentException if there are a
	 * pair of points that are unreachable (no path exists between them - this
	 * should be impossible).
	 *
	 * @param verticesTSP the vertices TSP
	 * @return - HashMap of TSP_Nodes - that contain the lengths of all paths from
	 *         the key node to all other nodes
	 * @throws IllegalArgumentException the illegal argument exception
	 */
	private void TSPDataInit(List<GeographicPoint> verticesTSP) throws IllegalArgumentException {
		mapDistances = new HashMap<GeographicPoint, TSP_Node>();
		TSP_Node node_TSP;

		for (GeographicPoint from : verticesTSP) {
			node_TSP = new TSP_Node(from,reverseCapMap.get(from));
			for (GeographicPoint to : verticesTSP) {
				if (!from.equals(to)) {
					node_TSP.setDistanceToPoint(to);
				}
			}
			mapDistances.put(from, node_TSP);
		}
	}

	/**
	 * Helper method to determine whether we have visited all the nodes. Returns
	 * true if all nodes have been visited
	 * 
	 * @return - true if all nodes have been visited; false otherwise
	 */
	private boolean visitedAllTSPNodes() {
		for (GeographicPoint pt : mapDistances.keySet()) {
			if (!visited.contains(pt))
				return false;
		}
		return (mapDistances.keySet().size() == visited.size());
	}

	/**
	 * Executes the greedy search algorithm for the TSP problem: From any given
	 * node, find an adjacent node that a) has not been visited and b) with the
	 * shortest distance. A node that has been visited already cannot be used again.
	 *
	 * @param start           - the starting (and ending) node of the search
	 * @return - an ArrayList of the identified path in order.
	 */
	private ArrayList<GeographicPoint> greedySearch(GeographicPoint start) {
		// TODO: Find a path through all the nodes, starting and ending at
		//       the GeographicPoint start, using greedy algorithm (the next
		//       node is also the closest one to the current node.
		//       After all nodes have been visited, remember to:
		//       - add the start GeographicPoint to the path (you have to go home)
		//       - calculate the path length and set greedyPathLength
		//       - then return the path
		ArrayList<GeographicPoint> path = new ArrayList<GeographicPoint>();
		GeographicPoint curr = start;
		path.add(curr);
		visited.add(curr);
		while (!visitedAllTSPNodes()) {
			GeographicPoint next = mapDistances.get(curr).findMinPath(visited);
			if (next == null) {
				break;
			}
			path.add(next);
			visited.add(next);
			curr = next;
		}
		path.add(start);
		greedyPathLength = calcTotalPathDistance(path);
		return path;
	}

	/**
	 * Helper method to implement the 2-opt optimization. It generates a proposed
	 * path optimization by switching the nodes in locations n1 and n2, and
	 * reversing the order of all nodes between them
	 * 
	 * @param n1   - index of node to be swapped - guaranteed to be < n2
	 * @param n2   - index of node to be swapped - guaranteed to be > n1
	 * @param path - the existing path
	 * @return - proposed new path optimization
	 */
	private ArrayList<GeographicPoint> swap2opt(int n1, int n2, ArrayList<GeographicPoint> path) {
		ArrayList<GeographicPoint> propPath = new ArrayList<GeographicPoint>();
		// TODO: Write this method. It should create a proposed path that reverses the order of the 
		//       path between the nodes at indices n1 and n2 (both inclusive), but preserve the 
		//       ordering of all nodes before n1 and all nodes after n2.
		for (int i = 0; i < n1; i++) {
			propPath.add(path.get(i));
		}
		for (int i = n2; i >= n1; i--) {
			propPath.add(path.get(i));
		}
		for (int i = n2 + 1; i < path.size(); i++) {
			propPath.add(path.get(i));
		}
		return propPath;
	}

	/**
	 * implements the 2opt optimization of a path found by the greedy algorithm.
	 *
	 * @param path        - the initial path found by the greedy search
	 * @return - the best path found after completing the optimization - no worse
	 *         than the original path.
	 */
	ArrayList<GeographicPoint> optimizeGreedyPath(ArrayList<GeographicPoint> path) {
		optimizedPathLength = Double.POSITIVE_INFINITY;
		boolean betterPathFound = false;
		ArrayList<GeographicPoint> propPath;

		// TODO: Write this method. It employs the 2-opt strategy iteratively to
		//       generate proposed paths, and then checks to see if the proposed 
		//       path is shorter that the current best-known-path (path). If it
		//       is shorter:
		//       - set betterPathFound to true
		//       - update path to the proposed path
		//       - update optimizedPathLength to the new path length
		//       - restart the 2-opt search from the beginning (reset both loop 
		//         variables.
		//  
		//       Notes: You should use the swap2opt() helper method to generate the proposed
		//              path. Also, 2-opt can only run on vertices between the first and last
		//              nodes, since they are where you are starting and ending...
		
		optimizedPathLength = calcTotalPathDistance(path);

		for (int n1 = 1; n1 < path.size() - 2; n1++) {
			for (int n2 = n1 + 1; n2 < path.size() - 1; n2++) {

				propPath = swap2opt(n1, n2, path);
				double propPathLength = calcTotalPathDistance(propPath);

				if (TSPCompare.isBetterPath(propPathLength, optimizedPathLength)) {
					betterPathFound = true;
					path = propPath;
					optimizedPathLength = propPathLength;
					n1 = 0;
					break;
				}
			}
		}

		if (betterPathFound) {
			System.out.println("Greedy 2-opt found a better path: " + printPath(path));
			System.out.println("Greedy Path Length = " + greedyPathLength);
			System.out.println("2-opt  Path Length = " + optimizedPathLength);
			System.out.println("Distance Delta     = " + (greedyPathLength - optimizedPathLength));
		}
		return path;
	}

	/**
	 * Helper function for debugging to show the path connectivity.
	 *
	 * @param path - the in-order points in the path
	 * @return the string
	 */
	private String printPath(List<GeographicPoint> path) {
		String str = "";
		boolean first = true;
		for (GeographicPoint pt : path) {
			if (!first)
				str += " ==> ";
			str += reverseCapMap.get(pt);
			first = false;
		}
		return str;
	}

	/**
	 * implements the TSP search - takes a list of points and then tries to find a
	 * path that connects them such that each point is visited only once before
	 * returning to the start point. The start point is assumed to be the first
	 * point of the list;
	 *
	 * @param verticesTSP - list of points to find a connecting path through
	 * @return - an path connecting the points such that each point is visited once
	 *         using the greedy algorithm.
	 * @throws IllegalArgumentException the illegal argument exception
	 */
	public ArrayList<GeographicPoint> TSPSearch(List<GeographicPoint> verticesTSP) throws IllegalArgumentException {
		for (int i = 0; i < verticesTSP.size(); i++) {
			if (!vertices.containsKey(verticesTSP.get(i))) {
				throw new IllegalArgumentException("Point at " + verticesTSP.get(i) + "not found in graph.");
			}
		}

		visited = new HashSet<GeographicPoint>();
		TSPDataInit(verticesTSP);

		ArrayList<GeographicPoint> solution = greedySearch(verticesTSP.get(0));
		System.out.println(printPath(solution));
		System.out.println("Total Greedy Path Length = " + greedyPathLength);
		return solution;
	}

	/**
	 * Helper Method to allow the user to specify the start point of the TSP search.
	 * Reorders the list of nodes to search such that the desired node is at the top
	 * of the list, and then calls the default TSPSearch method
	 * 
	 * @param verticesTSP - list of points to search for a path
	 * @param start       - the point to start at
	 * @return - the optimized path (if found).
	 */
	public ArrayList<GeographicPoint> TSPSearch(List<GeographicPoint> verticesTSP, GeographicPoint start) {

		List<GeographicPoint> orderedList = new ArrayList<GeographicPoint>();

		orderedList.add(start);
		for (GeographicPoint pt : verticesTSP) {
			if (!pt.equals(start)) {
				orderedList.add(pt);
			}
		}

		return TSPSearch(orderedList);
	}

	/**
	 * takes a map with String Keys and GeographicPoint values and creates the
	 * inverse map This allows mapping a point to named location (such as a City in
	 * the capital searches).
	 *
	 * @param aMap the a map
	 */
	void reverseMap(HashMap<String, GeographicPoint> aMap) {
		reverseCapMap = new HashMap<GeographicPoint, String>();

		for (String key : aMap.keySet()) {
			reverseCapMap.put(aMap.get(key), key);
		}
	}

	/**
	 * Test state capitals.
	 */
	public void testStateCapitals() {
		List<GeographicPoint> route = new ArrayList<GeographicPoint>();

		System.out.println("\n\nTesting State Capitals");
		capitalsMap = new HashMap<String, GeographicPoint>();
		GraphLoader.loadCapitals("data/testdata/statecapitals.map", this, capitalsMap);
		reverseMap(capitalsMap);
		ArrayList<GeographicPoint> capPath;
		
		route.clear();
		for (GeographicPoint cap : getVertices()) {
			route.add(cap);
		}
		capPath = TSPSearch(route, capitalsMap.get("Sacramento"));
		System.out.println("Greedy path through all state capitals, starting in Sacramento");
		for (int i = 0; i < capPath.size(); i++) {
			System.out.println("   " + reverseCapMap.get(capPath.get(i)));
		}
		System.out.println("Optimizing greedy path through all state capitals, starting in Sacramento");
		capPath = optimizeGreedyPath(capPath);
		for (int i = 0; i < capPath.size(); i++) {
			System.out.println("   " + reverseCapMap.get(capPath.get(i)));
		}

		route.clear();
		String[] capList = { "Phoenix", "Albany", "Columbus", "Cheyenne", "Baton Rouge", "St. Paul", "Jackson",
				"Helena", "Springfield", "Honolulu", "Topeka" };
		for (int i = 0; i < capList.length; i++) {
			route.add(capitalsMap.get(capList[i]));
		}

		for (String startCity : capList) {
			System.out.println("\n\nTesting Greedy optmization with subset of capitals: Start in " + startCity);
			capPath = TSPSearch(route,capitalsMap.get(startCity));
			for (int i = 0; i < capPath.size(); i++) {
				System.out.println("   " + reverseCapMap.get(capPath.get(i)));
			}
			capPath = optimizeGreedyPath(capPath);
			for (int i = 0; i < capPath.size(); i++) {
				System.out.println("   " + reverseCapMap.get(capPath.get(i)));
			}
		}

	}

	/**
	 * The main method.
	 *
	 * @param args the arguments
	 */
	public static void main(String[] args) {
		TSPGraph capitalsGraph = new TSPGraph();
		capitalsGraph.testStateCapitals();

	}
}
