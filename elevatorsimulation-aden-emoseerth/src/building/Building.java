package building;

import java.io.BufferedWriter;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.logging.FileHandler;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.logging.SimpleFormatter;

import myfileio.MyFileIO;
import passengers.Passengers;

// TODO: Auto-generated Javadoc
/**
 * The Class Building. @author Orin Mukherjee
 */
public class Building {

	/** Constants for direction. */
	private final static int UP = 1;

	/** The Constant DOWN. */
	private final static int DOWN = -1;

	/** The Constant LOGGER. */
	private final static Logger LOGGER = Logger.getLogger(Building.class.getName());

	/** The fh - used by LOGGER to write the log messages to a file. */
	private FileHandler fh;

	/** The fio for writing necessary files for data analysis. */
	private MyFileIO fio;

	/** File that will receive the information for data analysis. */
	private File passDataFile;

	/** passSuccess holds all Passengers who arrived at their destination floor. */
	private ArrayList<Passengers> passSuccess;

	/** gaveUp holds all Passengers who gave up and did not use the elevator. */
	private ArrayList<Passengers> gaveUp;

	/** The number of floors - must be initialized in constructor. */
	private final int NUM_FLOORS;

	/** The size of the up/down queues on each floor. */
	private final int FLOOR_QSIZE = 10;

	/** The floors. */
	private Floor[] floors;

	/** The elevator. */
	private Elevator elevator;

	/**
	 * The Call Manager - it tracks calls for the elevator, analyzes them to answer
	 * questions and prioritize calls.
	 */
	private CallManager callMgr;

	// Add any fields that you think you might need here...

	/** The num boarded. used in board state */
	private int numBoarded;

	/** The num offloaded. used in offld state */
	private int numOffloaded;

	/** The already skipped. */
	private boolean alreadySkipped;

	/** The Constant FILE_OK. */
	public static final int FILE_OK = 0;

	/** The Constant WRITE_EXISTS. */
	public static final int WRITE_EXISTS = 7;

	/**
	 * Instantiates a new building.
	 *
	 * @param numFloors the number of floors
	 * @param logfile   the logfile for saving LOGGER information
	 */
	public Building(int numFloors, String logfile) {
		Passengers.resetStaticID();
		NUM_FLOORS = numFloors;
		passSuccess = new ArrayList<Passengers>();
		gaveUp = new ArrayList<Passengers>();
		initializeBuildingLogger(logfile);
		// passDataFile is where you will write all the results for those passengers who
		// successfully
		// arrived at their destination and those who gave up...
		fio = new MyFileIO();
		passDataFile = fio.getFileHandle(logfile.replaceAll(".log", "PassData.csv"));

		// create the floors, call manager and the elevator arrays
		// note that YOU will need to create and config each specific elevator...
		floors = new Floor[NUM_FLOORS];
		for (int i = 0; i < NUM_FLOORS; i++) {
			floors[i] = new Floor(FLOOR_QSIZE);
		}
		callMgr = new CallManager(floors, NUM_FLOORS);
		// REMEMBER ELEVATOR IS CONSIDERED TO HAVE CHANGED STATE WHEN EITHER
		// CURRSTATE!=PREVSTATE OR CURRFLOOR!=PREVFLOOR
		alreadySkipped = false;
	}

	/**
	 * Adds the passengers to floors queue, updates callMgr.
	 *
	 * @param p the passenger
	 */
	public void addPassengersToQueue(Passengers p) {
		floors[p.getOnFloor()].addPassengerToQueue(p);
		logCalls(p.getTime(), p.getNumPass(), p.getOnFloor(), p.getDirection(), p.getId());
		callMgr.updateCallStatus(); // updates the call status so that callMgr can see the calls
	}

	/**
	 * Config elevator using the controllers parameter.
	 *
	 * @param numFloor       the num floor
	 * @param capacity       the capacity
	 * @param floorTicks     the floor ticks
	 * @param doorTicks      the door ticks
	 * @param tickPassengers the tick passengers
	 */
	public void configElevator(int numFloor, int capacity, int floorTicks, int doorTicks, int tickPassengers) {
		elevator = new Elevator(numFloor, capacity, floorTicks, doorTicks, tickPassengers); // gives elevator the
																							// variability
	}

	/**
	 * Checks if is finished.
	 *
	 * @return true, if is finished
	 */
	public boolean isFinished() {
		if (elevator.getCurrState() == ElStates.STOP && elevator.isStopped()) {
			writeToFile(passDataFile);
			return true;
		}
		return false;
	}

	/**
	 * All floors empty.
	 *
	 * @return true, if no calls pending
	 */
	public boolean allFloorsEmpty() {
		return !callMgr.anyCallsPending();
	}

	/**
	 * Log passenger calls.
	 *
	 * @param time the time
	 */
	public void logPassengerCalls(int time) {
		for (int i = 0; i < NUM_FLOORS; i++) {
			Passengers temp = floors[i].peek(UP);
			if (temp.getTime() == time) {
				logArrival(temp.getTime(), temp.getNumPass(), temp.getOnFloor(), temp.getId());
			}
			temp = floors[i].peek(DOWN);
			if (temp.getTime() == time) {
				logArrival(temp.getTime(), temp.getNumPass(), temp.getOnFloor(), temp.getId());
			}
		}
	}

	/**
	 * Gets the current state.
	 *
	 * @return the current state
	 */
	public ElStates getCurrState() {
		return elevator.getCurrState();
	}

	/**
	 * Gets the current floor.
	 *
	 * @return the current floor
	 */
	public int getCurrFloor() {
		return elevator.getCurrFloor();
	}

	/**
	 * Gets the direction.
	 *
	 * @return the direction
	 */
	public int getDirection() {
		return elevator.getDirection();
	}

	/**
	 * Gets the passenger count.
	 *
	 * @return the passenger count
	 */
	public int getPassengerCount() {
		return elevator.getPassengerCount();
	}

	/**
	 * Gets the up count at floor.
	 *
	 * @param floor the floor
	 * @return the up count at floor
	 */
	public int getUpCountAtFloor(int floor) {
		return floors[floor].getUpPassengerCount();
	}

	/**
	 * Gets the down count at floor. (most of these are for controller)
	 *
	 * @param floor the floor
	 * @return the down count at floor
	 */
	public int getDownCountAtFloor(int floor) {
		return floors[floor].getDownPassengerCount();
	}

	/**
	 * Write to file.
	 *
	 * @param file the file
	 */
	public void writeToFile(File file) {
		try {
			if (fio.checkTextFile(passDataFile, false) == FILE_OK
					|| fio.checkTextFile(passDataFile, false) == WRITE_EXISTS) {
				BufferedWriter bw = fio.openBufferedWriter(passDataFile);
				for (Passengers p : passSuccess) {
					bw.write(p.getId() + p.getNumPass() + p.getOnFloor() + p.getDestFloor() + p.getBoardTime()
							+ p.getTimeArrived());
					bw.newLine();
				}
			}
		} catch (IOException e) {
			e.printStackTrace();
		}

	}

	/**
	 * Did give up.
	 *
	 * @param p the p
	 */
	private void didGiveUp(Passengers p) {

	}

	/**
	 * Curr state stop.
	 *
	 * @param time the time
	 * @return the int
	 */
	private ElStates currStateStop(int time) {
		if (!callMgr.anyCallsPending()) {
			return ElStates.STOP;
		}
		Passengers p = callMgr.prioritizePassengerCalls(elevator.getCurrFloor());
		int postMoveToFloorDir = p.getDestFloor();
		if (floors[elevator.getCurrFloor()].hasUpCall() || floors[elevator.getCurrFloor()].hasDownCall()) {
			if (elevator.getCurrFloor() > p.getOnFloor()) { // if call then check which direction to go
				elevator.setDirection(DOWN);
			} else if (elevator.getCurrFloor() < p.getOnFloor()) {
				elevator.setDirection(UP);
			} else if (elevator.getCurrFloor() < postMoveToFloorDir) {
				elevator.setDirection(UP);
			} else {
				elevator.setDirection(DOWN);
			}
			return ElStates.OPENDR; // openDr cases, call on floor cases
		} else {
			if (elevator.getCurrFloor() > p.getOnFloor()) {
				elevator.setDirection(DOWN);
			} else if (elevator.getCurrFloor() < p.getOnFloor()) {
				elevator.setDirection(UP);
			}
			if (p.getOnFloor() > postMoveToFloorDir) {
				elevator.setPostMoveToFloorDir(DOWN);
			} else if (p.getOnFloor() < postMoveToFloorDir) {
				elevator.setPostMoveToFloorDir(UP);
			}
			elevator.setMoveToFloor(p.getOnFloor());
			return ElStates.MVTOFLR; // call not on floor
		}
	}

	/**
	 * Curr state mv to flr.
	 *
	 * @param time the time
	 * @return the int
	 */
	private ElStates currStateMvToFlr(int time) {
		elevator.moveElevator();// state action
		if (elevator.isMoving()) {
			return ElStates.MVTOFLR;
		}
		if (!elevator.elevatorArrived()) {
			return ElStates.MVTOFLR;
		}
		elevator.setDirection(elevator.getPostMoveToFloorDir());
		return ElStates.OPENDR;
	}

	/**
	 * Curr state open dr.
	 *
	 * @param time the time22
	 * @return the int
	 */
	private ElStates currStateOpenDr(int time) {
		if (!elevator.openDoor()) {
			return ElStates.OPENDR;
		}

		if (elevator.getPassengersForFloor(elevator.getCurrFloor()).size() > 0) {// if passenger to get off
			return ElStates.OFFLD;
		} else if (callMgr.hasCallOnFloorInDirection(elevator.getCurrFloor(), elevator.getDirection())) {
			return ElStates.BOARD;
		}
		return ElStates.CLOSEDR;
	}

	/**
	 * Curr state off ld.
	 *
	 * @param time the time
	 * @return the int
	 */
	private ElStates currStateOffLd(int time) {
		if (elevator.getPrevState() != ElStates.OFFLD) {// first time in offld
			ArrayList<Passengers> offloading = elevator.unloadPassengersAtCurrentFloor();
			for (Passengers p : offloading) {
				numOffloaded += p.getNumPass();
				logArrival(time, p.getNumPass(), p.getDestFloor(), p.getId());
				p.setTimeArrived(time);
				passSuccess.add(p);
			}
			alreadySkipped = false;
		}
		numOffloaded = elevator.decreaseDelayTime(numOffloaded);
		if (numOffloaded > 0) {
			return ElStates.OFFLD;
		}
		// remember to set timeArrived in each passenger object with current time
		// calculate offload delay, all passengers leave in one tick, can continue when
		// timeInState==offloadDelay
		numOffloaded = 0;
		callMgr.updateCallStatus();
		if (callMgr.hasCallOnFloorInDirection(elevator.getCurrFloor(), elevator.getDirection())) {
			return ElStates.BOARD;
		} else if (callMgr.anyCallsInElevatorDir(elevator.getCurrFloor(), elevator.getDirection())
				|| elevator.getPassengerCount() != 0) {
			return ElStates.CLOSEDR;
		} else if (callMgr.hasCallOnFloorInDirection(elevator.getCurrFloor(), elevator.getDirection() * -1)) {
			elevator.setDirection(elevator.getDirection() * -1);
			return ElStates.BOARD;
		}
		return ElStates.CLOSEDR;
	}
	/**
	 * Curr state board.
	 *
	 * @param time the time
	 * @return the int
	 */
	private ElStates currStateBoard(int time) {
		boolean full = false;
		while (canAttemptBoarding()) {
			Passengers currP = peekCurrentPassenger();
			if (handleGiveUp(currP, time)) {
				continue;
			}
			if (cannotFitPassenger(currP, time)) {
				if (handleSkip(currP, time)) {
					full = true;
					break;
				}
			} else {
				boardPassenger(currP, time);
			}
		}
		return finalizeBoardingState(full);
	}

	private boolean canAttemptBoarding() {
		return elevator.getAvailableSpace() >= 0 && 
				floors[elevator.getCurrFloor()].peek(elevator.getDirection()) != null;
	}

	private Passengers peekCurrentPassenger() {
		return floors[elevator.getCurrFloor()].peek(elevator.getDirection());
	}

	private boolean handleGiveUp(Passengers currP, int time) {
		while (currP.getTimeWillGiveUp() <= time) {
			logGiveUp(time, currP.getNumPass(),
					  currP.getOnFloor(),
					  currP.getDirection(),
					  currP.getId());
			System.out.println("aaa");
			floors[elevator.getCurrFloor()].poll(elevator.getDirection());
			gaveUp.add(currP);
			if (peekCurrentPassenger() == null || peekCurrentPassenger().getTimeWillGiveUp() > time) {
				return true;
			}
			currP = peekCurrentPassenger();
			alreadySkipped = false;
		}
		return false;
	}

	private boolean cannotFitPassenger(Passengers p, int time) {
		return elevator.getAvailableSpace() < p.getNumPass()
			   && p.getTimeWillGiveUp() >= time;
	}

	private boolean handleSkip(Passengers p, int time) {
		if (!alreadySkipped) {
			logSkip(time, p.getNumPass(),
					p.getOnFloor(),
					p.getDirection(),
					p.getId());
			alreadySkipped = true;
			return false;
		}
		return true;
	}

	private void boardPassenger(Passengers p, int time) {
		elevator.boardPassengerGroup(p);
		numBoarded += p.getNumPass();

		logBoard(time, p.getNumPass(),
				 p.getOnFloor(),
				 p.getDirection(),
				 p.getId());

		p.setBoardTime(time);
		floors[elevator.getCurrFloor()].poll(elevator.getDirection());
	}
	
	private ElStates finalizeBoardingState(boolean full) {
		numBoarded = elevator.decreaseDelayTime(numBoarded);
		if (elevator.delayTime(numBoarded) > 0) {
			return ElStates.BOARD;
		}
		numBoarded = 0;
		if (full || peekCurrentPassenger() == null) {
			callMgr.updateCallStatus();
			return ElStates.CLOSEDR;
		}
		return ElStates.BOARD;
	}


	/**
	 * Curr state close dr.
	 *
	 * @param time the time
	 * @return the int
	 */
	private ElStates currStateCloseDr(int time) {
		Passengers currP = floors[elevator.getCurrFloor()].peek(elevator.getDirection());
		if (currP != null && !currP.isPolite() && !alreadySkipped) {
			return ElStates.OPENDR;
		}
		if (!elevator.closeDoor()) {
			return ElStates.CLOSEDR;
		}
		if (elevator.getPassengerCount() != 0) {
			return ElStates.MV1FLR;// if ppl in elevator mv1flr
		} else {
			if (!callMgr.anyCallsPending()) {// order matters
				return ElStates.STOP;
			} else if (callMgr.anyCallsInElevatorDir(elevator.getCurrFloor(), elevator.getDirection())) {
				return ElStates.MV1FLR;
			} else if (callMgr.hasCallOnFloorInDirection(elevator.getCurrFloor(), elevator.getDirection())) {
				System.out.print("here");
				return ElStates.OPENDR;
			} else if (callMgr.hasCallOnFloorInDirection(elevator.getCurrFloor(), elevator.getDirection() * -1)) {
				elevator.setDirection(elevator.getDirection() * -1);
				return ElStates.OPENDR;
			} else if (callMgr.anyCallsInElevatorDir(elevator.getCurrFloor(), elevator.getDirection() * -1)) {
				elevator.setDirection(elevator.getDirection() * -1);
				return ElStates.MV1FLR;
			}
			return ElStates.STOP;
		}
	}

	/**
	 * Curr state mv 1 flr.
	 *
	 * @param time the time
	 * @return the int
	 */
	private ElStates currStateMv1Flr(int time) {
		elevator.moveElevator(); // state action
		if (elevator.isMoving()) {
			return ElStates.MV1FLR;
		} else if (elevator.getPassengersForFloor(elevator.getCurrFloor()).size() != 0) {// if pass getting off
			return ElStates.OPENDR;
		} else if (callMgr.hasCallOnFloorInDirection(elevator.getCurrFloor(), elevator.getDirection())) {// if call

			return ElStates.OPENDR;
		}
		if (elevator.getPassengerCount() == 0
				&& callMgr.shouldChangeDirection(elevator.getCurrFloor(), elevator.getDirection())) {
			elevator.setDirection(elevator.getDirection() * -1);// if no calls in currDir, but calls in other
			return ElStates.OPENDR;
		}
		return ElStates.MV1FLR;
	}

	/**
	 * Elevator state or floor changed.
	 *
	 * @return true, if successful
	 */
	private boolean elevatorStateOrFloorChanged() {

		if (elevator.getPrevFloor() != elevator.getCurrFloor() && !elevator.isMoving()) {
			alreadySkipped = false;
			return true;
		}
		if (elevator.getCurrState() != elevator.getPrevState()) {
			return true;
		}
		return false;
	}

	// DO NOT CHANGE ANYTHING BELOW THIS LINE:
	/**
	 * Initialize building logger. Sets formating, file to log to, and turns the
	 * logger OFF by default
	 *
	 * @param logfile the file to log information to
	 */
	void initializeBuildingLogger(String logfile) {
		System.setProperty("java.util.logging.SimpleFormatter.format", "%4$-7s %5$s%n");
		LOGGER.setLevel(Level.OFF);
		try {
			fh = new FileHandler(logfile);
			LOGGER.addHandler(fh);
			SimpleFormatter formatter = new SimpleFormatter();
			fh.setFormatter(formatter);
		} catch (IOException e) {
			e.printStackTrace();
		}
	}

	/**
	 * Update elevator - this is called AFTER time has been incremented. - Logs any
	 * state changes, if the have occurred, - Calls appropriate method based upon
	 * currState to perform any actions and calculate next state...
	 *
	 * @param time the time
	 */
	public void updateElevator(int time) {
		// YOU WILL NEED TO CODE ANY MISSING METHODS IN THE APPROPRIATE CLASSES...

		if (elevatorStateOrFloorChanged())
			logElevatorStateOrFloorChanged(time, elevator.getPrevState(), elevator.getCurrState(),
					elevator.getPrevFloor(), elevator.getCurrFloor());

		switch (elevator.getCurrState()) {
		case STOP:
			elevator.updateCurrState(currStateStop(time));
			break;
		case MVTOFLR:
			elevator.updateCurrState(currStateMvToFlr(time));
			break;
		case OPENDR:
			elevator.updateCurrState(currStateOpenDr(time));
			break;
		case OFFLD:
			elevator.updateCurrState(currStateOffLd(time));
			break;
		case BOARD:
			elevator.updateCurrState(currStateBoard(time));
			break;
		case CLOSEDR:
			elevator.updateCurrState(currStateCloseDr(time));
			break;
		case MV1FLR:
			elevator.updateCurrState(currStateMv1Flr(time));
			break;
		}

	}

	/**
	 * Process passenger data. Do NOT change this - it simply dumps the collected
	 * passenger data for successful arrivals and give ups. These are assumed to be
	 * ArrayLists...
	 */
	public void processPassengerData() {

		try {
			BufferedWriter out = fio.openBufferedWriter(passDataFile);
			out.write("ID,Number,From,To,WaitToBoard,TotalTime\n");
			for (Passengers p : passSuccess) {
				String str = p.getId() + "," + p.getNumPass() + "," + (p.getOnFloor() + 1) + ","
						+ (p.getDestFloor() + 1) + "," + (p.getBoardTime() - p.getTime()) + ","
						+ (p.getTimeArrived() - p.getTime()) + "\n";
				out.write(str);
			}
			for (Passengers p : gaveUp) {
				String str = p.getId() + "," + p.getNumPass() + "," + (p.getOnFloor() + 1) + ","
						+ (p.getDestFloor() + 1) + "," + p.getWaitTime() + ",-1\n";
				out.write(str);
			}
			fio.closeFile(out);
		} catch (IOException e) {
			e.printStackTrace();
		}
	}

	/**
	 * Enable logging. Prints the initial configuration message. For testing,
	 * logging must be enabled BEFORE the run starts.
	 */
	public void enableLogging() {
		LOGGER.setLevel(Level.INFO);
		logElevatorConfig(elevator.getCapacity(), elevator.getTicksPerFloor(), elevator.getTicksDoorOpenClose(),
				elevator.getPassPerTick(), elevator.getCurrState(), elevator.getCurrFloor());

	}

	/**
	 * Close logs, and pause the timeline in the GUI.
	 *
	 * @param time the time
	 */
	public void closeLogs(int time) {
		if (LOGGER.getLevel() == Level.INFO) {
			logEndSimulation(time);
			fh.flush();
			fh.close();
		}
	}

	/**
	 * Prints the state.
	 *
	 * @param state the state
	 * @return the string
	 */
	private String printState(ElStates state) {
		String str = "";

		switch (state) {
		case STOP:
			str = "STOP   ";
			break;
		case MVTOFLR:
			str = "MVTOFLR";
			break;
		case OPENDR:
			str = "OPENDR ";
			break;
		case CLOSEDR:
			str = "CLOSEDR";
			break;
		case BOARD:
			str = "BOARD  ";
			break;
		case OFFLD:
			str = "OFFLD  ";
			break;
		case MV1FLR:
			str = "MV1FLR ";
			break;
		default:
			str = "UNDEF  ";
			break;
		}
		return (str);
	}

	/**
	 * Log elevator config.
	 *
	 * @param capacity           the capacity
	 * @param ticksPerFloor      the ticks per floor
	 * @param ticksDoorOpenClose the ticks door open close
	 * @param passPerTick        the pass per tick
	 * @param state              the state
	 * @param floor              the floor
	 */
	private void logElevatorConfig(int capacity, int ticksPerFloor, int ticksDoorOpenClose, int passPerTick,
			ElStates state, int floor) {
		LOGGER.info("CONFIG:   Capacity=" + capacity + "   Ticks-Floor=" + ticksPerFloor + "   Ticks-Door="
				+ ticksDoorOpenClose + "   Ticks-Passengers=" + passPerTick + "   CurrState=" + (printState(state))
				+ "   CurrFloor=" + (floor + 1));
	}

	/**
	 * Log elevator state changed.
	 *
	 * @param time      the time
	 * @param prevState the prev state
	 * @param currState the curr state
	 * @param prevFloor the prev floor
	 * @param currFloor the curr floor
	 */
	private void logElevatorStateOrFloorChanged(int time, ElStates prevState, ElStates currState, int prevFloor,
			int currFloor) {
		LOGGER.info("Time=" + time + "   Prev State: " + printState(prevState) + "   Curr State: "
				+ printState(currState) + "   PrevFloor: " + (prevFloor + 1) + "   CurrFloor: " + (currFloor + 1));
	}

	/**
	 * Log arrival.
	 *
	 * @param time    the time
	 * @param numPass the num pass
	 * @param floor   the floor
	 * @param id      the id
	 */
	private void logArrival(int time, int numPass, int floor, int id) {
		LOGGER.info("Time=" + time + "   Arrived=" + numPass + " Floor=" + (floor + 1) + " passID=" + id);
	}

	/**
	 * Log calls.
	 *
	 * @param time    the time
	 * @param numPass the num pass
	 * @param floor   the floor
	 * @param dir     the dir
	 * @param id      the id
	 */
	private void logCalls(int time, int numPass, int floor, int dir, int id) {
		LOGGER.info("Time=" + time + "   Called=" + numPass + " Floor=" + (floor + 1) + " Dir="
				+ ((dir > 0) ? "Up" : "Down") + "   passID=" + id);
	}

	/**
	 * Log give up.
	 *
	 * @param time    the time
	 * @param numPass the num pass
	 * @param floor   the floor
	 * @param dir     the dir
	 * @param id      the id
	 */
	private void logGiveUp(int time, int numPass, int floor, int dir, int id) {
		LOGGER.info("Time=" + time + "   GaveUp=" + numPass + " Floor=" + (floor + 1) + " Dir="
				+ ((dir > 0) ? "Up" : "Down") + "   passID=" + id);
	}

	/**
	 * Log skip.
	 *
	 * @param time    the time
	 * @param numPass the num pass
	 * @param floor   the floor
	 * @param dir     the dir
	 * @param id      the id
	 */
	private void logSkip(int time, int numPass, int floor, int dir, int id) {
		LOGGER.info("Time=" + time + "   Skip=" + numPass + " Floor=" + (floor + 1) + " Dir="
				+ ((dir > 0) ? "Up" : "Down") + "   passID=" + id);
	}

	/**
	 * Log board.
	 *
	 * @param time    the time
	 * @param numPass the num pass
	 * @param floor   the floor
	 * @param dir     the dir
	 * @param id      the id
	 */
	private void logBoard(int time, int numPass, int floor, int dir, int id) {
		LOGGER.info("Time=" + time + "   Board=" + numPass + " Floor=" + (floor + 1) + " Dir="
				+ ((dir > 0) ? "Up" : "Down") + "   passID=" + id);
	}

	/**
	 * Log end simulation.
	 *
	 * @param time the time
	 */
	private void logEndSimulation(int time) {
		LOGGER.info("Time=" + time + "   Detected End of Simulation");
	}

	/**
	 * Stop curr state.
	 *
	 * @return true, if successful
	 */
	public boolean stopCurrState() {
		return elevator.getCurrState() == ElStates.STOP;
	}
}