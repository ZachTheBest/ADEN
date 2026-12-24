package building;

public enum ElStates {
	/**
	 * Elevator is not moving, doors are closed, no passengers or calls
	 */
	STOP,			 
	/**
	 * Elevator is moving, doors are closed, no passengers but answering a call
	 * from STOP state!
	 */
	MVTOFLR,
	/**
	 * Elevator has arrived at a floor and is opening the doors
	 */
	OPENDR,
	/**
	 * Elevator has opened doors, and passengers are getting off.
	 */
	OFFLD,
	/**
	 * Elevator has doors open, and passengers are getting on if there is room
	 */
	BOARD,
	/**
	 * Elevator has completed unloading and loading passengers, closing the doors
	 */
	CLOSEDR,
	/**
	 * Default move state of the Elevator. Doors are closed and there are either
	 * passengers on the elevator or on a floor waiting to board. Moves 1 floor
	 * at a time to determine if it needs to stop or continue moving.
	 */
	MV1FLR,
	/**
	 * Undefined state for initial conditions at Time 0, error conditions.
	 */
	UNDEF;
}
