import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.util.ListIterator;

import building.Building;
import genericqueue.GenericQueue;
import myfileio.MyFileIO;
import passengers.Passengers;

// TODO: Auto-generated Javadoc
/**
 * The Class ElevatorSimController.
 *
 * @author Vihaan Mishra The Class ElevatorSimController.
 */
// TODO: Auto-generated Javadoc
public class ElevatorSimController {

	/** Constant to specify the configuration file for the simulation. */
	private static final String SIM_CONFIG = "ElevatorSimConfig.csv";

	/**
	 * Constant to make the Passenger queue contents visible after initialization.
	 */
	private boolean PASSQ_DEBUG = false;

	/** The gui. */
	private ElevatorSimulation gui;

	/** The building. */
	private Building building;

	/** The fio. */
	private MyFileIO fio;

	/** The num floors. */
	private final int NUM_FLOORS;

	/** Column # for time in PassengerCSV file. */
	private final int TIME_COL = 0;

	/** Column # for number of passengers in PassengerCSV file. */
	private final int PASS_COL = 1;

	/** Column # for the floor passenger is on in PassengerCSV file. */
	private final int FROM_COL = 2;

	/** Column # for the passenger dest floor in PassengerCSV file. */
	private final int TO_COL = 3;

	/** Column # for passenger politeness in PassengerCSV file. */
	private final int POLITE_COL = 4;

	/** Column # for wait time in PassengerCSV file. */
	private final int WAIT_COL = 5;

	/** The num floors. */
	private int numFloors;

	/** The capacity. */
	private int capacity;

	/** The floor ticks. */
	private int floorTicks;

	/** The door ticks. */
	private int doorTicks;

	/** The pass per tick. */
	private int passPerTick;

	/** The testfile. */
	private String testfile;

	/** The logfile. */
	private String logfile;

	/** The step cnt. */
	private int stepCnt = 0;

	/** The end sim. */
	private boolean endSim = false;

	/**
	 * passQ holds the time-ordered queue of Passengers, initialized at the start of
	 * the simulation. At the end of the simulation, the queue will be empty.
	 */
	private GenericQueue<Passengers> passQ;

	/** The size of the queue to store Passengers at the start of the simulation. */
	private final int PASSENGERS_QSIZE = 1000;

	/** By default, passengers will wait 1000 ticks before giving up. */
	private final int DEFAULT_WAIT_TIME = 1000;

	/**
	 * Instantiates a new elevator sim controller. Reads the configuration file to
	 * configure the building and the elevator characteristics and also select the
	 * test to run. Reads the passenger data for the test to run to initialize the
	 * passenger queue in building...
	 *
	 * @param gui the gui
	 */
	public ElevatorSimController(ElevatorSimulation gui) {
		this.gui = gui;
		fio = new MyFileIO();
		// IMPORTANT: DO NOT CHANGE THE NEXT LINE!!! Update the config file itself
		// (ElevatorSimConfig.csv) to change the configuration or test being run.
		configSimulation(SIM_CONFIG);
		NUM_FLOORS = numFloors;
		logfile = testfile.replaceAll("test_data/", "").replaceAll(".csv", ".log");
		building = new Building(NUM_FLOORS, logfile);
		passQ = new GenericQueue<>(PASSENGERS_QSIZE);
		// TODO: YOU still need to configure the elevator in the building here....
		building.configElevator(numFloors, capacity, floorTicks, doorTicks, passPerTick);
		initializePassengerData(testfile);
	}

	// TODO: Write methods to update the GUI display
	// Needs to cover the Elevator state, Elevator passengers
	// and queues for each floor, as well as the current time

	/**
	 * Config simulation. Reads the filename, and parses the parameters.
	 *
	 * @param filename the filename
	 */
	private void configSimulation(String filename) {
		File configFile = fio.getFileHandle(filename);
		try (BufferedReader br = fio.openBufferedReader(configFile)) {
			String line;
			while ((line = br.readLine()) != null) {
				parseElevatorConfigData(line);
			}
			fio.closeFile(br);
		} catch (IOException e) {
			System.err.println("Error in reading file: " + filename);
			e.printStackTrace();
		}
	}

	/**
	 * Parses the elevator simulation config file to configure the simulation:
	 * number of floors and elevators, the actual test file to run, and the elevator
	 * characteristics.
	 *
	 * @param line the line
	 * @throws IOException Signals that an I/O exception has occurred.
	 */
	private void parseElevatorConfigData(String line) throws IOException {
		String[] values = line.split(",");
		if (values[0].equals("numFloors")) {
			numFloors = Integer.parseInt(values[1]);
		} else if (values[0].equals("passCSV")) {
			testfile = values[1];
		} else if (values[0].equals("capacity")) {
			capacity = Integer.parseInt(values[1]);
		} else if (values[0].equals("floorTicks")) {
			floorTicks = Integer.parseInt(values[1]);
		} else if (values[0].equals("doorTicks")) {
			doorTicks = Integer.parseInt(values[1]);
		} else if (values[0].equals("passPerTick")) {
			passPerTick = Integer.parseInt(values[1]);
		}
	}

	/**
	 * Initialize passenger data. Reads the supplied filename, and for each
	 * passenger group, identifies the pertinent information and adds it to the
	 * passengers queue in Building...
	 *
	 * @param filename the filename
	 */
	private void initializePassengerData(String filename) {
		boolean firstLine = true;
		File passInput = fio.getFileHandle(filename);
		if (!passInput.exists()) {
			System.out.println("File: " + filename + " does not exist.\n"
					+ "Double check the filename (and path) in ElevatorSimConfig.csv,\n"
					+ "and make sure that it exists.");
			System.exit(1);
		}
		try (BufferedReader br = fio.openBufferedReader(passInput)) {
			String line;
			while ((line = br.readLine()) != null) {
				if (firstLine) {
					firstLine = false;
					continue;
				}
				parsePassengerData(line);
			}
			fio.closeFile(br);
		} catch (IOException e) {
			System.err.println("Error in reading file: " + filename);
			e.printStackTrace();
		}
		if (PASSQ_DEBUG)
			dumpPassQ();
	}

	/**
	 * Parses the line of passenger data into tokens, and passes those values to the
	 * building to be added to the passenger queue.
	 *
	 * @param line the line of passenger input data
	 */
	private void parsePassengerData(String line) {
		int time = 0, numPass = 0, fromFloor = 0, toFloor = 0;
		boolean polite = true;
		int wait = DEFAULT_WAIT_TIME;
		String[] values = line.split(",");
		for (int i = 0; i < values.length; i++) {
			switch (i) {
			case TIME_COL:
				time = Integer.parseInt(values[i]);
				break;
			case PASS_COL:
				numPass = Integer.parseInt(values[i]);
				break;
			case FROM_COL:
				fromFloor = Integer.parseInt(values[i]);
				break;
			case TO_COL:
				toFloor = Integer.parseInt(values[i]);
				break;
			case WAIT_COL:
				wait = Integer.parseInt(values[i]);
				break;
			case POLITE_COL:
				polite = "TRUE".equalsIgnoreCase(values[i]);
				break;
			}
		}
		passQ.add(new Passengers(time, numPass, fromFloor, toFloor, polite, wait));
	}

	/**
	 * Gets the number of floors in the building.
	 *
	 * @return the num floors
	 */
	public int getNumFloors() {
		return NUM_FLOORS;
	}

	/**
	 * Gets the test name.
	 *
	 * @return the test name
	 */
	public String getTestName() {
		return (testfile.replaceAll("test_data/", "").replaceAll(".csv", ""));
	}

	/**
	 * Enable logging. A pass-through from the GUI to building
	 */
	public void enableLogging() {
		building.enableLogging();
	}

	// TODO: Write any other helper methods that you may need to access data from
	// the building...

	/**
	 * Step sim. See the comments below for the functionality you must
	 * implement......
	 */
	public void stepSim() {
		// DO NOT MOVE THIS - YOU MUST INCREMENT TIME FIRST!
		stepCnt++;
		if (endSim) {
			return;
		}
		// TODO: Write the rest of this method
		// If simulation is not completed (not all passengers have been processed
		// or elevator is not all in STOP state), then
		// 1) check passQ for appearance of new passengers at this time
		// - if there are, add all new passengers to building
		// - let building know that all new passengers for this tick have
		// been added.
		// 2) update the elevator
		// 3) update the GUI
		// else
		// 1) update the GUI
		// 2) close the logs
		// 3) process the passenger results
		// 4) send endSimulation to the GUI to stop ticks.
		while (!passQ.isEmpty() && passQ.peek().getTime() == stepCnt) {
			Passengers p = passQ.poll();
			building.addPassengersToQueue(p);
			if (gui != null) {
				gui.updateFloors(p);
			}
		}
		// updateGuiFloors();
		
		building.updateElevator(stepCnt);
		if (gui != null) {
			gui.updateTime(stepCnt);
			gui.updateElevatorState(building.getCurrState().ordinal(), building.getCurrFloor(), building.getDirection(),
					building.getPassengerCount());
			updateGuiFloors();

		}
		
		if (passQ.isEmpty() && building.isFinished()) {
			endSim = true;
			if (gui != null) {
				gui.updateTime(stepCnt);
			}
			building.processPassengerData();
		}
	}

	/**
	 * Update gui floors.
	 */
	private void updateGuiFloors() {
		if (gui == null)
			return;

		for (int f = 0; f < numFloors; f++) {
			int up = building.getUpCountAtFloor(f);
			int down = building.getDownCountAtFloor(f);
			gui.updateFloorCounts(f, up, down);
		}
	}

	/**
	 * Dump passQ contents. Debug hook to view the contents of the passenger
	 * queue...
	 */
	public void dumpPassQ() {
		ListIterator<Passengers> passengers = passQ.getListIterator();
		if (passengers != null) {
			System.out.println("Passengers Queue:");
			while (passengers.hasNext()) {
				Passengers p = passengers.next();
				System.out.println(p);
			}
		}
	}

	/**
	 * Gets the building. ONLY USED FOR JUNIT TESTING - YOUR GUI SHOULD NOT ACCESS
	 * THIS!.
	 *
	 * @return the building
	 */
	Building getBuilding() {
		return building;
	}

}