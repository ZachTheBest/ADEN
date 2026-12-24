package roadgraph;

import java.util.HashMap;
import java.util.Set;

import geography.GeographicPoint;

/**
 * The Class TSP_Node
 */
public class TSP_Node {

	/** The coordinates of this point */
	private GeographicPoint point;
	private String name;
	
	/** The distance from this point to every other point (assume fully connected). */
	private HashMap<GeographicPoint, Double> distanceTo;

	/**
	 * Instantiates a new TSP node.
	 *
	 * @param point the point
	 */
	public TSP_Node(GeographicPoint point, String name) {
		this.point = point;
		this.name = name;
		distanceTo = new HashMap<GeographicPoint, Double>();
	}

	/**
	 * Gets the point.
	 *
	 * @return the point
	 */
	public GeographicPoint getPoint() {
		return point;
	}

	/**
	 * Gets the point distance map.
	 *
	 * @return the point distance map
	 */
	public HashMap<GeographicPoint, Double> getPointDistanceMap() {
		return distanceTo;
	}
	
	public String getName() {
		return name;
	}

	/**
	 * Gets the distance from this point to the specified point
	 *
	 * @param to - the end point from this point
	 * @return the distance between this point and the end point 
	 */
	public Double getDistToPoint(GeographicPoint to) {
		if (distanceTo.containsKey(to)) {
			return distanceTo.get(to);
		}
		return (Double.POSITIVE_INFINITY);
	}

	/**
	 * Calculates and stores the distance between this point and the endpoint.
	 *
	 * @param to - the distance between from and to points
	 */
	public void setDistanceToPoint(GeographicPoint to) {
		distanceTo.put(to, (int) (point.distance(to)*100)/100.0);
	}

	/**
	 * Find the remaining unvisited node that is closest to this point.
	 *
	 * @param visited - the set of points that have already been visited
	 * @return the unvisited point that is closest to this point
	 */
	public GeographicPoint findMinPath(Set<GeographicPoint> visited) {
		double distance = Double.POSITIVE_INFINITY;
		GeographicPoint minPoint = null;
		for (GeographicPoint next : distanceTo.keySet()) {
			if (!visited.contains(next)) {
				double distPt = getDistToPoint(next);
				if (distPt < distance) {
					distance = distPt;
					minPoint = next;
				}
			}
		}
		return minPoint;
	}
}
