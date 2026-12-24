package building;

import java.util.ListIterator;
import genericqueue.GenericQueue;
import passengers.Passengers;

/**
 * The Class Floor.
 *
 * @author Orin Mukherjee The Class Floor. This class provides the up/down
 *         queues to hold Passengers as they wait for the Elevator.
 */
public class Floor {
	/** Constant for representing direction. */
	private static final int UP = 1;

	/** The Constant DOWN. */
	private static final int DOWN = -1;

	/** The queues to represent Passengers going UP or DOWN. */
	private GenericQueue<Passengers> down;

	/** The up. */
	private GenericQueue<Passengers> up;

	/**
	 * Construct a Floor with up and down queues of the given size.
	 *
	 * @param qSize the q size
	 */
	public Floor(int qSize) {
		down = new GenericQueue<Passengers>(qSize);
		up = new GenericQueue<Passengers>(qSize);
	}

	// TODO: Write the helper methods needed for this class.
	// You probably will only be accessing one queue at any
	// given time based upon direction - you could choose to
	// account for this in your methods.
	/**
	 * Peek.
	 *
	 * @param direction the direction
	 * @return the passengers
	 */
	public Passengers peek(int direction) {
		if (direction == UP) {
			return up.peek();
		}
		return down.peek();
	}

	/**
	 * Poll.
	 *
	 * @param direction the direction
	 * @return the passengers
	 */
	public Passengers poll(int direction) {
		if (direction == UP) {
			return up.poll();
		}
		System.out.println(down.peek());
		return down.poll();
	}

	/**
	 * Up is empty.
	 *
	 * @return true, if successful
	 */
	public boolean upIsEmpty() {
		return up.isEmpty();
	}

	/**
	 * Down is empty.
	 *
	 * @return true, if successful
	 */
	public boolean downIsEmpty() {
		return down.isEmpty();
	}

	/**
	 * Adds the passenger to queue.
	 *
	 * @param p the p
	 */
	public void addPassengerToQueue(Passengers p) {
		if (p.getOnFloor() > p.getDestFloor()) {
			down.add(p);
		} else {
			up.add(p);
		}
	}

	/**
	 * Removes the passenger from queue.
	 *
	 * @param p the p
	 */
	public void removePassengerFromQueue(Passengers p) {
		if (p.getOnFloor() > p.getDestFloor()) {
			down.remove();
		} else {
			up.remove();
		}
	}

	/**
	 * Checks for up call.
	 *
	 * @return true, if successful
	 */
	public boolean hasUpCall() {
		if (!up.isEmpty()) {
			return true;
		}
		return false;
	}

	/**
	 * Checks for down call.
	 *
	 * @return true, if successful
	 */
	public boolean hasDownCall() {
		if (!down.isEmpty()) {
			return true;
		}
		return false;
	}

	/**
	 * Gets the up passenger count.
	 *
	 * @return the up passenger count
	 */
	public int getUpPassengerCount() {
		int total = 0;
		ListIterator<Passengers> it = up.getListIterator();
		if (it != null) {
			while (it.hasNext()) {
				total += it.next().getNumPass();
			}
		}
		return total;
	}

	/**
	 * Gets the down passenger count.
	 *
	 * @return the down passenger count
	 */
	public int getDownPassengerCount() {
		int total = 0;
		ListIterator<Passengers> it = down.getListIterator();
		if (it != null) {
			while (it.hasNext()) {
				total += it.next().getNumPass();
			}
		}
		return total;
	}

	/**
	 * Queue string. This method provides visibility into the queue contents as a
	 * string. What exactly you would want to visualize is up to you
	 *
	 * @param dir determines which queue to look at
	 * @return the string of queue contents
	 */
	String queueString(int dir) {
		String str = "";
		ListIterator<Passengers> list;
		list = (dir == UP) ? up.getListIterator() : down.getListIterator();
		if (list != null) {
			while (list.hasNext()) {
				// choose what you to add to the str here.
				// Example: str += list.next().getNumPass();
				str += list.next().getTime() + " " + list.next().getNumPass() + " " + list.next().getDestFloor();
				if (list.hasNext())
					str += ",";
			}
		}
		return str;
	}

}