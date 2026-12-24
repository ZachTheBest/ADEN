package building;

import passengers.Passengers;

// TODO: Auto-generated Javadoc
/**
 * The Class CallManager.
 *
 * @author Zachary Po The Class CallManager. This class models all of the calls
 *         on each floor, and then provides methods that allow the building to
 *         determine what needs to happen (ie, state transitions).
 */
public class CallManager {

	/** The floors. */
	private Floor[] floors;

	/** The num floors. */
	private final int NUM_FLOORS;

	/** The Constant UP. */
	private final static int UP = 1;

	/** The Constant DOWN. */
	private final static int DOWN = -1;

	/**
	 * The up calls array indicates whether or not there is a up call on each floor.
	 */
	private boolean[] upCalls;

	/**
	 * The down calls array indicates whether or not there is a down call on each
	 * floor.
	 */
	private boolean[] downCalls;

	/** The up call pending - true if any up calls exist. */
	private boolean upCallPending;

	/** The down call pending - true if any down calls exit. */
	private boolean downCallPending;

	// TODO: Add any additional fields here..

	/**
	 * Instantiates a new call manager.
	 *
	 * @param floors    the floors
	 * @param numFloors the num floors
	 */
	public CallManager(Floor[] floors, int numFloors) {
		this.floors = floors;
		NUM_FLOORS = numFloors;
		upCalls = new boolean[NUM_FLOORS];
		downCalls = new boolean[NUM_FLOORS];
		upCallPending = false;
		downCallPending = false;
		updateCallStatus();
		// TODO: Initialize any added fields here
	}

	/**
	 * Update call status. This is an optional method that could be used to compute
	 * the values of all up and down call fields statically once per tick (to be
	 * more efficient, could only update when there has been a change to the floor
	 * queues - either passengers being added or being removed. The alternative is
	 * to dynamically recalculate the values of specific fields when needed.
	 */
	void updateCallStatus() {
		// TODO: Write this method if you choose to implement it...
		upCallPending = false;
		downCallPending = false;

		for (int f = 0; f < NUM_FLOORS; f++) {
			boolean up = floors[f].hasUpCall();
			boolean down = floors[f].hasDownCall();

			upCalls[f] = up;
			downCalls[f] = down;

			if (up) {
				upCallPending = true;
			}
			if (down) {
				downCallPending = true;
			}
		}
	}

	/**
	 * Prioritize passenger calls.
	 *
	 * @param floor the floor
	 * @return the passengers
	 */
	Passengers prioritizePassengerCalls(int floor) {
		if (floor < 0 || floor >= NUM_FLOORS)
			return null;

		updateCallStatus();
		if (!anyCallsPending())
			return null;

		int[] decision = chooseDirectionAndTarget(floor);
		if (decision == null)
			return null;

		return floors[decision[1]].peek(decision[0]);
	}

	/**
	 * Choose direction and target.
	 *
	 * @param floor the floor
	 * @return the int[]
	 */
	private int[] chooseDirectionAndTarget(int floor) {
		boolean upHere = upCalls[floor];
		boolean downHere = downCalls[floor];

		if (upHere || downHere) {
			if (upHere && !downHere)
				return new int[] { UP, floor };
			if (!upHere && downHere)
				return new int[] { DOWN, floor };

			int upCount = countUpCallsAtOrAbove(floor);
			int downCount = countDownCallsAtOrBelow(floor);
			return new int[] { (upCount >= downCount) ? UP : DOWN, floor };
		}

		int totalUp = countUpCalls();
		int totalDown = countDownCalls();
		int lowestUp = lowestUpFloor();
		int highestDn = highestDownFloor();

		if (totalUp > totalDown)
			return new int[] { UP, lowestUp };
		if (totalDown > totalUp)
			return new int[] { DOWN, highestDn };

		return breakTie(floor, lowestUp, highestDn);
	}

	/**
	 * Break tie.
	 *
	 * @param floor     the floor
	 * @param lowestUp  the lowest up
	 * @param highestDn the highest dn
	 * @return the int[]
	 */
	private int[] breakTie(int floor, int lowestUp, int highestDn) {
		if (lowestUp == -1 && highestDn == -1)
			return null;
		if (lowestUp == -1)
			return new int[] { DOWN, highestDn };
		if (highestDn == -1)
			return new int[] { UP, lowestUp };

		int distUp = Math.abs(lowestUp - floor);
		int distDn = Math.abs(highestDn - floor);

		return (distUp <= distDn) ? new int[] { UP, lowestUp } : new int[] { DOWN, highestDn };

	}

	// TODO: Write any additional methods here. Things that you might consider:
	// 1. pending calls - are there any? only up? only down?
	// 2. is there a call on the current floor in the current direction
	// 3. How many up calls are pending? how many down calls are pending?
	// 4. How many calls are pending in the direction that the elevator is going
	// 5. Should the elevator change direction?
	//
	// These are an example - you may find you don't need some of these, or you may
	// need more...
	// ===== Simple query helpers for Building =====

	/**
	 * Are there any calls pending at all?.
	 *
	 * @return true, if successful
	 */
	boolean anyCallsPending() {
		return upCallPending || downCallPending;
	}

	/**
	 * Any calls in elevator dir.
	 *
	 * @param floor the floor
	 * @param dir   the dir
	 * @return true, if successful
	 */
	boolean anyCallsInElevatorDir(int floor, int dir) {
		if (dir == UP) {
			return anyCallsAbove(floor);
		} else if (dir == DOWN) {
			return anyCallsBelow(floor);
		}
		System.out.println("Direction CM Error");
		return false;
	}

	/**
	 * Is there a call on this floor in this direction?.
	 *
	 * @param floor the floor
	 * @param dir   the dir
	 * @return true, if successful
	 */
	boolean hasCallOnFloorInDirection(int floor, int dir) {
		if (floor < 0 || floor >= NUM_FLOORS)
			return false;
		return (dir == UP) ? upCalls[floor] : downCalls[floor];
	}

	/**
	 * Any calls above this floor (in either direction)?.
	 *
	 * @param floor the floor
	 * @return true, if successful
	 */
	boolean anyCallsAbove(int floor) {
		for (int f = floor + 1; f < NUM_FLOORS; f++) {
			if (upCalls[f] || downCalls[f])
				return true;
		}
		return false;
	}

	/**
	 * Any calls below this floor (in either direction)?.
	 *
	 * @param floor the floor
	 * @return true, if successful
	 */
	boolean anyCallsBelow(int floor) {
		for (int f = floor - 1; f >= 0; f--) {
			if (upCalls[f] || downCalls[f])
				return true;
		}
		return false;
	}

	/**
	 * Count number of floors with UP calls.
	 *
	 * @return the int
	 */
	int countUpCalls() {
		int c = 0;
		for (int f = 0; f < NUM_FLOORS; f++) {
			if (upCalls[f])
				c++;
		}
		return c;
	}

	/**
	 * Count number of floors with DOWN calls.
	 *
	 * @return the int
	 */
	int countDownCalls() {
		int c = 0;
		for (int f = 0; f < NUM_FLOORS; f++) {
			if (downCalls[f])
				c++;
		}
		return c;
	}

	/**
	 * Count up calls at or above given floor.
	 *
	 * @param floor the floor
	 * @return the int
	 */
	int countUpCallsAtOrAbove(int floor) {
		int c = 0;
		for (int f = floor; f < NUM_FLOORS; f++) {
			if (upCalls[f])
				c++;
		}
		return c;
	}

	/**
	 * Count down calls at or below given floor.
	 *
	 * @param floor the floor
	 * @return the int
	 */
	int countDownCallsAtOrBelow(int floor) {
		int c = 0;
		for (int f = floor; f >= 0; f--) {
			if (downCalls[f])
				c++;
		}
		return c;
	}

	/**
	 * Lowest floor index with an UP call, or -1 if none.
	 *
	 * @return the int
	 */
	int lowestUpFloor() {
		for (int f = 0; f < NUM_FLOORS; f++) {
			if (upCalls[f])
				return f;
		}
		return -1;
	}

	/**
	 * Highest floor index with a DOWN call, or -1 if none.
	 *
	 * @return the int
	 */
	int highestDownFloor() {
		for (int f = NUM_FLOORS - 1; f >= 0; f--) {
			if (downCalls[f])
				return f;
		}
		return -1;
	}

	/**
	 * Should the elevator change direction?
	 * 
	 * Simple policy: - If going UP and no calls above but there are calls below,
	 * change to DOWN. - If going DOWN and no calls below but there are calls above,
	 * change to UP. - Otherwise, keep current direction.
	 *
	 * @param currentFloor the current floor
	 * @param currentDir   the current dir
	 * @return true, if successful
	 */
	boolean shouldChangeDirection(int currentFloor, int currentDir) {
		updateCallStatus();
		if (currentDir == UP) {
			if (!anyCallsAbove(currentFloor) && anyCallsBelow(currentFloor)) {
				return true;
			}
		} else if (currentDir == DOWN) {
			if (!anyCallsBelow(currentFloor) && anyCallsAbove(currentFloor)) {
				return true;
			}
		}
		if(currentDir==DOWN) {
			if (hasCallOnFloorInDirection(currentFloor, currentDir * -1) && !anyCallsBelow(currentFloor)) {
				return true;
			}
		}
		else if(currentDir==UP) {
			if(hasCallOnFloorInDirection(currentFloor, currentDir*-1) && !anyCallsAbove(currentFloor)) {
				return true;
			}
		}
		return false;
	}

}