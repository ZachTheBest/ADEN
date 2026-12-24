package building;

import java.util.ArrayList;

import passengers.Passengers;

// TODO: Auto-generated Javadoc
/**
 * The Class Elevator.
 *
 * @author Zachary Po This class will represent an elevator, and will contain
 *         configuration information (capacity, speed, etc) as well as state
 *         information - such as stopped, direction, and count of passengers
 *         targeting each floor...
 */
public class Elevator {

	/**
	 * Default configuration parameters for the elevator. These should be updated in
	 * the constructor.
	 */
	private int capacity = 15; // The number of PEOPLE the elevator can hold

	/** The ticks per floor. */
	private int ticksPerFloor = 5; // The time it takes the elevator to move between floors

	/** The ticks door open close. */
	private int ticksDoorOpenClose = 2; // The time it takes for doors to go from OPEN <=> CLOSED

	/** The pass per tick. */
	private int passPerTick = 3; // The number of PEOPLE that can enter/exit the elevator per tick

	/** Finite State Machine State Variables. */
	private ElStates currState; // current state

	/** The prev state. */
	private ElStates prevState; // prior state

	/** The prev floor. */
	private int prevFloor; // prior floor

	/** The curr floor. */
	private int currFloor; // current floor

	/** The direction. */
	private int direction; // direction the Elevator is traveling in.

	/** The time in state. */
	private int timeInState; // represents the time in a given state
								// reset on state entry, used to determine if
								// state has completed or if floor has changed
								// *not* used in all states

	/** The door state. */
	private int doorState; // used to model the state of the doors - OPEN, CLOSED
	// or moving

	/** The Constant DOOR_CLOSED. */
	public static final int DOOR_CLOSED = 0;

	/** The Constant DOOR_OPEN. */
	public static final int DOOR_OPEN = 1;

	/** The Constant DOOR_MOVING. */
	public static final int DOOR_MOVING = 2;

	/** The passengers. */
	private int passengers; // the number of people in the elevator

	/** The pass by floor. */
	private ArrayList<Passengers>[] passByFloor; // Passengers to exit on the corresponding floor

	/** The move to floor. */
	private int moveToFloor; // When exiting the STOP state, this is the floor to move to without
								// stopping.

	/** The post move to floor dir. */
	private int postMoveToFloorDir; // This is the direction that the elevator will travel AFTER reaching

	/** The num passengers board. */
	// the moveToFloor in MVTOFLR state.
	private int numPassengersBoard = 0;

	/** The num passengers offload. */
	private int numPassengersOffload = 0;

	/**
	 * Instantiates a new elevator.
	 *
	 * @param numFloors   the num floors
	 * @param capacity    the capacity
	 * @param floorTicks  the floor ticks
	 * @param doorTicks   the door ticks
	 * @param passPerTick the pass per tick
	 */
	public Elevator(int numFloors, int capacity, int floorTicks, int doorTicks, int passPerTick) {
		this.prevState = ElStates.STOP;
		this.currState = ElStates.STOP;
		this.timeInState = 0;
		this.prevFloor = 0;
		this.currFloor = 0;
		passByFloor = new ArrayList[numFloors];

		for (int i = 0; i < numFloors; i++)
			passByFloor[i] = new ArrayList<Passengers>();

		this.capacity = capacity;
		this.ticksPerFloor = floorTicks;
		this.ticksDoorOpenClose = doorTicks;
		this.passPerTick = passPerTick;
		this.direction = 0;
		this.passengers = 0;
		this.moveToFloor = 0;
		this.postMoveToFloorDir = 0;
		this.doorState = DOOR_CLOSED;
		// TODO: Finish this constructor, adding configuration initialiation and
		// initialization of any other private fields, etc.
	}

	// TODO: Add Getter/Setters and any methods that you deem are required. Examples
	// include:
	// 1) moving the elevator
	// 2) closing the doors
	// 3) opening the doors
	/**
	 * Open door.
	 *
	 * @return true, if successful
	 */
	// and so on...

	/**
	 * Open the doors (instantaneous for state modeling).
	 *
	 * Building uses ticksDoorOpenClose together with timeInState to decide when
	 * OPENING is "done".
	 *
	 * @return true if door state actually changed
	 */
	public boolean openDoor() {
		prevFloor = currFloor;
		if (doorState == DOOR_CLOSED) {
			doorState = DOOR_MOVING;
		}
		if (timeInState >= ticksDoorOpenClose) {
			doorState = DOOR_OPEN;
		}

		return doorState == DOOR_OPEN;
	}

	/**
	 * Close the doors (instantaneous for state modeling).
	 *
	 * @return true if door state actually changed
	 */
	public boolean closeDoor() {
		if (doorState == DOOR_OPEN) {
			doorState = DOOR_MOVING;
		}
		if (timeInState >= ticksDoorOpenClose) {
			doorState = DOOR_CLOSED;
		}

		return doorState == DOOR_CLOSED;
	}

	/**
	 * Board a Passenger group if there is enough capacity.
	 * 
	 * NOTE: This does not check time – Building should enforce passPerTick using
	 * getPassPerTick().
	 *
	 * @param group the group
	 * @return true, if successful
	 */
	void boardPassengerGroup(Passengers group) {
		passByFloor[group.getDestFloor()].add(group);
		passengers += group.getNumPass();
		numPassengersBoard -= group.getNumPass();
	}

	/**
	 * Unload all passengers whose destination is the current floor.
	 *
	 * @return list of passengers that exited on this floor
	 */
	ArrayList<Passengers> unloadPassengersAtCurrentFloor() {
		ArrayList<Passengers> exiting = new ArrayList<>();
		for (Passengers p : passByFloor[currFloor]) {
			exiting.add(p);
		}
		ArrayList<Passengers> result = new ArrayList<>();
		if (exiting != null && !exiting.isEmpty()) {
			for (Passengers p : exiting) {
				passengers -= p.getNumPass();
				result.add(p);
				passByFloor[currFloor].remove(p);
				numPassengersOffload -= p.getNumPass();
			}
		}
		return exiting;
	}

	/**
	 * Delay time.
	 *
	 * @param numBoarded the num boarded
	 * @return the int
	 */
	int delayTime(int numBoarded) {
		if(numBoarded < 0) {
			return 0;
		}
		int result = numBoarded / passPerTick;
		if (numBoarded % passPerTick != 0) {
			result++;
		}
		return result;
	}

	/**
	 * Decrease delay time.
	 *
	 * @param numBoarded the num boarded
	 * @return the int
	 */
	int decreaseDelayTime(int numBoarded) {
		return numBoarded - passPerTick;
	}

	/**
	 * Gets the passengers for floor.
	 *
	 * @param floorIndex the floor index
	 * @return the passengers for floor
	 */
	ArrayList<Passengers> getPassengersForFloor(int floorIndex) {
		return passByFloor[floorIndex];
	}

	/**
	 * Gets the capacity.
	 *
	 * @return the capacity
	 */
	int getCapacity() {
		return capacity;
	}

	/**
	 * Gets the ticks per floor.
	 *
	 * @return the ticks per floor
	 */
	int getTicksPerFloor() {
		return ticksPerFloor;
	}

	/**
	 * Gets the ticks door open close.
	 *
	 * @return the ticks door open close
	 */
	int getTicksDoorOpenClose() {
		return ticksDoorOpenClose;
	}

	/**
	 * Gets the pass per tick.
	 *
	 * @return the pass per tick
	 */
	int getPassPerTick() {
		return passPerTick;
	}

	/**
	 * Gets the curr state.
	 *
	 * @return the curr state
	 */
	ElStates getCurrState() {
		return currState;
	}

	/**
	 * Gets the prev state.
	 *
	 * @return the prev state
	 */
	ElStates getPrevState() {
		return prevState;
	}

	/**
	 * Gets the prev floor.
	 *
	 * @return the prev floor
	 */
	int getPrevFloor() {
		return prevFloor;
	}

	/**
	 * Gets the curr floor.
	 *
	 * @return the curr floor
	 */
	int getCurrFloor() {
		return currFloor;
	}

	/**
	 * Gets the passenger count.
	 *
	 * @return the passenger count
	 */
	int getPassengerCount() {
		return passengers;
	}

	/**
	 * Checks if is full.
	 *
	 * @return true, if is full
	 */
	boolean isFull() {
		return passengers >= capacity;
	}

	/**
	 * Gets the available space.
	 *
	 * @return the available space
	 */
	int getAvailableSpace() {
		return capacity - passengers;
	}

	/**
	 * Gets the direction.
	 *
	 * @return the direction
	 */
	int getDirection() {
		return direction;
	}

	/**
	 * Sets the direction.
	 *
	 * @param direction the new direction
	 */
	void setDirection(int direction) {
		this.direction = direction;
	}

	/**
	 * Gets the post move to floor dir.
	 *
	 * @return the post move to floor dir
	 */
	int getPostMoveToFloorDir() {
		return postMoveToFloorDir;
	}

	/**
	 * Sets the post move to floor dir.
	 *
	 * @param postMoveToFloorDir the new post move to floor dir
	 */
	void setPostMoveToFloorDir(int postMoveToFloorDir) {
		this.postMoveToFloorDir = postMoveToFloorDir;
	}

	/**
	 * Sets the prev floor.
	 *
	 * @param prevFloor the new prev floor
	 */
	public void setPrevFloor(int prevFloor) {
		this.prevFloor = prevFloor;
	}

	/**
	 * Sets the move to floor.
	 *
	 * @param moveToFloor the new move to floor
	 */
	public void setMoveToFloor(int moveToFloor) {
		this.moveToFloor = moveToFloor;
	}

	/**
	 * Gets the move to floor.
	 *
	 * @return the move to floor
	 */
	public int getMoveToFloor() {
		return moveToFloor;
	}

	/**
	 * Checks if is door moving.
	 *
	 * @return true, if is door moving
	 */
	public boolean isDoorMoving() {
		return doorState == DOOR_MOVING;
	}

	/**
	 * Checks if is door open.
	 *
	 * @return true, if is door open
	 */
	public boolean isDoorOpen() {
		return doorState == DOOR_OPEN;
	}

	/**
	 * Checks if is door closed.
	 *
	 * @return true, if is door closed
	 */
	public boolean isDoorClosed() {
		return doorState == DOOR_CLOSED;
	}

	/**
	 * Update curr state.
	 *
	 * @param currState the curr state
	 */
	void updateCurrState(ElStates currState) {
		this.prevState = this.currState;
		this.currState = currState;
		if (this.prevState != this.currState || (currFloor != prevFloor && !isMoving())) {
			timeInState = 1;
			numPassengersBoard = 0;
			numPassengersOffload = 0;
		} else {
			timeInState++;
		}
	}

	/**
	 * Move elevator.
	 */
	void moveElevator() {
		if (timeInState % ticksPerFloor == 0) {
			prevFloor = currFloor;
			currFloor += direction;
		}
	}

	/**
	 * Checks if is moving.
	 *
	 * @return true, if is moving
	 */
	boolean isMoving() {
		return (currState == ElStates.MVTOFLR || currState == ElStates.MV1FLR) && timeInState % ticksPerFloor != 0;
	}

	/**
	 * Checks if is stopped.
	 *
	 * @return true, if is stopped
	 */
	boolean isStopped() {
		return currState == ElStates.STOP && timeInState == 2;
	}
	
	boolean elevatorArrived() {
		return currFloor == moveToFloor;
	}
}