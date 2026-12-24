package roadgraph;

import geography.GeographicPoint;

// TODO: Auto-generated Javadoc
/**
 * Class to hold an element of the PriorityQueue. Relates a point to distance
 * from start and straightline distance to goal.
 * 
 * @author Mr. Murray
 *
 */
public class QueueElement implements Comparable<QueueElement> {

	/** The point. */
	private GeographicPoint point;
	
	/** The dist from start. */
	private double distFromStart;
	
	/** The priority distance. */
	private double priorityDistance;

	/**
	 * Constructor for Dijsktra search.
	 *
	 * @param pt - current point
	 * @param d1 - distance from start to this pt on current path
	 */
	public QueueElement(GeographicPoint pt, double d1) {
		this.point = pt;
		this.distFromStart = d1;
		this.priorityDistance = d1;
	}

	/**
	 * Instantiates a new queue element.
	 *
	 * @param pt the pt
	 * @param d1 the d 1
	 * @param goal the goal
	 */
	public QueueElement(GeographicPoint pt, double d1, GeographicPoint goal) {

		this.point = pt;
		this.distFromStart = d1;
		this.priorityDistance = d1 + pt.distance(goal);
	}

	/**
	 * gets the current point.
	 *
	 * @return the point
	 */
	public GeographicPoint getPoint() {
		return point;
	}

	/**
	 * Gets the best known distance from start at the time this QueueElement was
	 * created.
	 *
	 * @return the dist from start
	 */
	public double getDistFromStart() {
		return distFromStart;
	}
	
	/**
	 * Gets the priority distance.
	 *
	 * @return the priority distance
	 */
	public double getPriorityDistance() {
        return priorityDistance;
    }

	/**
	 * Comparator function for the priority queue for Dijkstra.
	 *
	 * @param o the o
	 * @return the int
	 */
	public int compareTo(QueueElement o) {
		return Double.compare(this.priorityDistance, o.getPriorityDistance());
	}

}
