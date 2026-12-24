/**
f * @author UCSD MOOC development team and YOU
 * 
 * A class which reprsents a graph of geographic locations
 * Nodes in the graph are intersections between 
 *
 */
package roadgraph;

import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Queue;
import java.util.Set;
import java.util.function.Consumer;

import geography.GeographicPoint;
import util.GraphLoader;

/**
 * @author UCSD MOOC development team and YOU
 * 
 *         A class which represents a graph of geographic locations Nodes in the
 *         graph are intersections between
 *
 */
public class MapGraph {
	private int numVertices;
	private int numEdges;
	private HashMap<GeographicPoint, MapNode> vertices;

	/**
	 * Create a new empty MapGraph
	 */
	public MapGraph() {
		// TODO: Implement in this constructor
		numVertices = 0;
		numEdges = 0;
		vertices = new HashMap<>();
	}

	/**
	 * Get the number of vertices (road intersections) in the graph
	 * 
	 * @return The number of vertices in the graph.
	 */
	public int getNumVertices() {
		// TODO: Implement this method
		return numVertices;
	}

	/**
	 * Return the intersections, which are the vertices in this graph.
	 * 
	 * @return The vertices in this graph as GeographicPoints
	 */
	public Set<GeographicPoint> getVertices() {
		// TODO: Implement this method
		return vertices.keySet();
	}

	/**
	 * Get the number of road segments in the graph
	 * 
	 * @return The number of edges in the graph.
	 */
	public int getNumEdges() {
		// TODO: Implement this method.
		return numEdges;
	}

	/**
	 * Add a node corresponding to an intersection at a Geographic Point If the
	 * location is already in the graph or null, this method does not change the
	 * graph.
	 * 
	 * @param location The location of the intersection
	 * @return true if a node was added, false if it was not (ONLY if the node was
	 *         already in the graph, or the parameter is null).
	 */
	public boolean addVertex(GeographicPoint location) {
		// TODO: Implement this method
		if (location == null || vertices.containsKey(location)) {
			return false;
		}

		MapNode node = new MapNode();
		vertices.put(location, node);
		numVertices++;
		return true;
	}

	/**
	 * Adds a directed edge to the graph from pt1 to pt2. This will perform the
	 * required error checking, get the MapNode associated with the "from" point and
	 * call the addEdge() method of the MapNode instance. Precondition: Both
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

		// TODO: Implement this method
		if (from == null || to == null || roadName == null || roadType == null || length < 0) {
			throw new IllegalArgumentException();
		}

		if (!vertices.containsKey(from) || !vertices.containsKey(to)) {
			throw new IllegalArgumentException();
		}

		MapNode fromNode = vertices.get(from);
		boolean added = fromNode.addEdge(to, roadName, roadType, length);

		if (added) {
			numEdges++;
		}
	}

	/**
	 * Find the path from start to goal using breadth first search - without MapApp.
	 * Calls the MapApp version to actually execute the search
	 * 
	 * @param start The starting location
	 * @param goal  The goal location
	 * @return The list of intersections that form the shortest (unweighted) path
	 *         from start to goal (including both start and goal).
	 */
	public List<GeographicPoint> bfs(GeographicPoint start, GeographicPoint goal) {
		// Dummy variable for calling the search algorithms
		// You do not need to change this method.
		Consumer<GeographicPoint> temp = (x) -> {
		};
		return bfs(start, goal, temp);
	}

	/**
	 * Find the path from start to goal using breadth first search - Called by
	 * MapApp Use of helper methods is encouraged
	 * 
	 * @param start        The starting location
	 * @param goal         The goal location
	 * @param nodeSearched A hook for visualization. See assignment instructions for
	 *                     how to use it.
	 * @return The list of intersections that form the shortest (unweighted) path
	 *         from start to goal (including both start and goal).
	 */
	public List<GeographicPoint> bfs(GeographicPoint start, GeographicPoint goal,
			Consumer<GeographicPoint> nodeSearched) {
		// TODO: Implement this method and any helper methods.

		// Hook for visualization. See writeup. Note that this may actually need to be
		// located in a helper method.
		if (start == null || goal == null || !vertices.containsKey(start) || !vertices.containsKey(goal)) {
			return null;
		}

		Set<GeographicPoint> visited = new HashSet<>();
		Map<GeographicPoint, GeographicPoint> parentMap = new HashMap<>();
		Queue<GeographicPoint> queue = new LinkedList<>();

		queue.add(start);
		visited.add(start);

		while (!queue.isEmpty()) {
			GeographicPoint current = queue.remove();
			nodeSearched.accept(current);

			if (current.equals(goal)) {
				return constructPath(parentMap, start, goal);
			}

			for (GeographicPoint neighbor : vertices.get(current).getNeighborPoints()) {
				if (!visited.contains(neighbor)) {
					visited.add(neighbor);
					parentMap.put(neighbor, current);
					queue.add(neighbor);
				}
			}
		}

		return null;
	}

	/**
	 * Construct path.
	 *
	 * @param parentMap the parent map
	 * @param start     the start
	 * @param goal      the goal
	 * 
	 * @return the list
	 */
	private List<GeographicPoint> constructPath(Map<GeographicPoint, GeographicPoint> parentMap, GeographicPoint start,
			GeographicPoint goal) {

		LinkedList<GeographicPoint> path = new LinkedList<>();
		GeographicPoint current = goal;

		while (!current.equals(start)) {
			path.addFirst(current);
			current = parentMap.get(current);
		}

		path.addFirst(start);
		return path;
	}

	// DO NOT CODE ANYTHING BELOW THIS LINE UNTIL PART2

	/**
	 * Find the path from start to goal using Dijkstra's algorithm - without MapApp.
	 * Calls the MapApp version to actually execute the search
	 * 
	 * @param start The starting location
	 * @param goal  The goal location
	 * @return The list of intersections that form the shortest path from start to
	 *         goal (including both start and goal).
	 */
	public List<GeographicPoint> dijkstra(GeographicPoint start, GeographicPoint goal) {
		// Dummy variable for calling the search algorithms
		// You do not need to change this method.
		Consumer<GeographicPoint> temp = (x) -> {
		};
		return dijkstra(start, goal, temp);
	}

	/**
	 * Find the path from start to goal using Dijkstra's algorithm - Called by
	 * MapApp Use of helper methods is encouraged
	 * 
	 * @param start        The starting location
	 * @param goal         The goal location
	 * @param nodeSearched A hook for visualization. See assignment instructions for
	 *                     how to use it.
	 * @return The list of intersections that form the shortest path from start to
	 *         goal (including both start and goal).
	 */
	public List<GeographicPoint> dijkstra(GeographicPoint start, GeographicPoint goal,
			Consumer<GeographicPoint> nodeSearched) {
		// TODO: Implement this method with Part 2

		// Hook for visualization. See writeup. Note that this may actually need to be
		// located in a helper method.
		// nodeSearched.accept(next.getLocation());
		if (start == null || goal == null || !vertices.containsKey(start) || !vertices.containsKey(goal)) {
			return null;
		}

		Set<GeographicPoint> visited = new HashSet<>();
		Map<GeographicPoint, GeographicPoint> parentMap = new HashMap<>();
		Map<GeographicPoint, Double> distToNode = new HashMap<>();

		PriorityQueue<QueueElement> pq = new PriorityQueue<>();

		for (GeographicPoint pt : vertices.keySet()) {
			distToNode.put(pt, Double.POSITIVE_INFINITY);
		}

		distToNode.put(start, 0.0);
		pq.add(new QueueElement(start, 0.0));

		while (!pq.isEmpty()) {

			QueueElement currElem = pq.remove();
			GeographicPoint curr = currElem.getPoint();

			if (!visited.contains(curr)) {

				visited.add(curr);
				nodeSearched.accept(curr);

				if (curr.equals(goal)) {
					return constructPath(parentMap, start, goal);
				}
				enqueueDijkstraNeighbors(curr, visited, parentMap, distToNode, pq);
			}
		}
		return null;
	}

	/**
	 * Enqueue dijkstra neighbors.
	 *
	 * @param curr       the curr
	 * @param visited    the visited
	 * @param parentMap  the parent map
	 * @param distToNode the dist to node
	 * @param pq         the pq
	 */
	private void enqueueDijkstraNeighbors(GeographicPoint curr, Set<GeographicPoint> visited,
			Map<GeographicPoint, GeographicPoint> parentMap, Map<GeographicPoint, Double> distToNode,
			PriorityQueue<QueueElement> pq) {
		if (vertices.get(curr).getNeighborPoints() == null) {
			return;
		}
		for (GeographicPoint next : vertices.get(curr).getNeighborPoints()) {
			if (!visited.contains(next)) {
				MapEdge edge = vertices.get(curr).getEdge(next);
				double distToNext = distToNode.get(curr) + edge.getRoadLength();
				if (distToNext < distToNode.get(next)) {
					parentMap.put(next, curr);
					distToNode.put(next, distToNext);
					pq.add(new QueueElement(next, distToNext));
				}
			}
		}
	}

	/**
	 * Find the path from start to goal using A-Star search - without MapApp. Calls
	 * the MapApp version to actually execute the search
	 * 
	 * @param start The starting location
	 * @param goal  The goal location
	 * @return The list of intersections that form the shortest path from start to
	 *         goal (including both start and goal).
	 */
	public List<GeographicPoint> aStarSearch(GeographicPoint start, GeographicPoint goal) {
		// Dummy variable for calling the search algorithms
		Consumer<GeographicPoint> temp = (x) -> {
		};
		return aStarSearch(start, goal, temp);
	}

	/**
	 * Find the path from start to goal using A-Star search - Called by MapApp Use
	 * of helper methods is encouraged
	 * 
	 * @param start        The starting location
	 * @param goal         The goal location
	 * @param nodeSearched A hook for visualization. See assignment instructions for
	 *                     how to use it.
	 * @return The list of intersections that form the shortest path from start to
	 *         goal (including both start and goal).
	 */
	public List<GeographicPoint> aStarSearch(GeographicPoint start, GeographicPoint goal,
			Consumer<GeographicPoint> nodeSearched) {
		// TODO: Implement this method with Part 2

		// Hook for visualization. See writeup. Note that this may actually need to be
		// located in a helper method.
		// nodeSearched.accept(next.getLocation());
		if (start == null || goal == null || !vertices.containsKey(start) || !vertices.containsKey(goal)) {

			return null;
		}

		Set<GeographicPoint> visited = new HashSet<>();

		Map<GeographicPoint, GeographicPoint> parentMap = new HashMap<>();

		Map<GeographicPoint, Double> distToGoal = new HashMap<>();

		PriorityQueue<QueueElement> pq = new PriorityQueue<>();

		// initialize all distances to infinity
		for (GeographicPoint pt : vertices.keySet()) {

			distToGoal.put(pt, Double.POSITIVE_INFINITY);
		}

		// start node
		distToGoal.put(start, 0.0);

		pq.add(new QueueElement(start, 0.0, goal));

		while (!pq.isEmpty()) {

			QueueElement currElem = pq.remove();

			GeographicPoint curr = currElem.getPoint();

			if (!visited.contains(curr)) {

				visited.add(curr);

				nodeSearched.accept(curr);

				if (curr.equals(goal)) {

					return constructPath(parentMap, start, goal);
				}

				enqueueAStarNeighbors(currElem, goal, visited, parentMap, distToGoal, pq);
			}
		}
		return null;
	}

	private void enqueueAStarNeighbors(QueueElement currElem, GeographicPoint goal, Set<GeographicPoint> visited,
			Map<GeographicPoint, GeographicPoint> parentMap, Map<GeographicPoint, Double> distToGoal,
			PriorityQueue<QueueElement> pq) {

		GeographicPoint curr = currElem.getPoint();

		if (vertices.get(curr).getNeighborPoints() == null) {
			return;
		}

		for (GeographicPoint next : vertices.get(curr).getNeighborPoints()) {
			if (!visited.contains(next)) {
				MapEdge edge = vertices.get(curr).getEdge(next);
				double distFromStart = currElem.getDistFromStart() + edge.getRoadLength();
				QueueElement nextElem = new QueueElement(next, distFromStart, goal);
				double priorityDistance = nextElem.getPriorityDistance();
				if (priorityDistance < distToGoal.get(next)) {
					parentMap.put(next, curr);
					distToGoal.put(next, priorityDistance);
					pq.add(nextElem);
				}
			}
		}
	}

	/**
	 * Method to visualize the graph and connections in a text format. Used
	 * primarily for debug
	 * 
	 */
	public void printGraph() {
		System.out.println("Printing Graph information:\n");

		for (GeographicPoint pt : getVertices()) {
			System.out.println("Vertice at (" + pt + "):");
			for (GeographicPoint next : vertices.get(pt).getNeighborPoints()) {
				MapEdge segment = vertices.get(pt).getEdge(next);
				System.out.println("   Connected by " + segment.getRoadName() + " to (" + next + ") Distance ="
						+ segment.getRoadLength());
			}
		}
	}

	public static void main(String[] args) {
		// You can use this method for testing.

		System.out.print("Making a new map...");
		MapGraph firstMap = new MapGraph();
		System.out.print("DONE. \nLoading the map...\n");
		GraphLoader.loadRoadMap("data/testdata/simpletest.map", firstMap);
		System.out.println("Printing all vertices");
		System.out.println(firstMap.getVertices());
		firstMap.printGraph();
		System.out.println("DONE.");
		GeographicPoint testStart = new GeographicPoint(1.0, 1.0);
		GeographicPoint testEnd = new GeographicPoint(8.0, -1.0);
		List<GeographicPoint> path = firstMap.bfs(testStart, testEnd);
		System.out.println("Path: " + path);

		System.out.print("Making a new map...");
		MapGraph secondMap = new MapGraph();
		System.out.print("DONE. \nLoading the map...\n");
		GraphLoader.loadRoadMap("data/graders/mod2/map2.txt", secondMap);
		secondMap.printGraph();
		System.out.println("DONE.");
		testStart = new GeographicPoint(6, 6);
		testEnd = new GeographicPoint(0, 0);
		path = secondMap.bfs(testStart, testEnd);
		System.out.println("Path: " + path);

		/*
		 * MapGraph simpleTestMap = new MapGraph();
		 * GraphLoader.loadRoadMap("data/testdata/simpletest.map", simpleTestMap);
		 * 
		 * GeographicPoint testStart = new GeographicPoint(1.0, 1.0); GeographicPoint
		 * testEnd = new GeographicPoint(8.0, -1.0);
		 * 
		 * System.out.
		 * println("Test 1 using simpletest: Dijkstra should be 9 and AStar should be 5"
		 * ); List<GeographicPoint> testroute =
		 * simpleTestMap.dijkstra(testStart,testEnd); List<GeographicPoint> testroute2 =
		 * simpleTestMap.aStarSearch(testStart,testEnd);
		 * 
		 * 
		 * MapGraph testMap = new MapGraph();
		 * GraphLoader.loadRoadMap("data/maps/utc.map", testMap);
		 * 
		 * // A very simple test using real data testStart = new
		 * GeographicPoint(32.869423, -117.220917); testEnd = new
		 * GeographicPoint(32.869255, -117.216927); System.out.
		 * println("Test 2 using utc: Dijkstra should visit 13 nodes and AStar should visit 5"
		 * ); testroute = testMap.dijkstra(testStart,testEnd); testroute2 =
		 * testMap.aStarSearch(testStart,testEnd);
		 * 
		 * 
		 * // A slightly more complex test using real data testStart = new
		 * GeographicPoint(32.8674388, -117.2190213); testEnd = new
		 * GeographicPoint(32.8697828, -117.2244506); System.out.
		 * println("Test 3 using utc: Dijkstra should visit 37 nodes and AStar should visit 10"
		 * ); testroute = testMap.dijkstra(testStart,testEnd); testroute2 =
		 * testMap.aStarSearch(testStart,testEnd);
		 */

	}

}
