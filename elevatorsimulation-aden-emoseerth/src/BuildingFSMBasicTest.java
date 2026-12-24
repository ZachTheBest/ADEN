import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Arrays;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.MethodOrderer.OrderAnnotation;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;

import building.Building;
import myfileio.MyFileIO;

@TestMethodOrder(OrderAnnotation.class)
class BuildingFSMBasicTest {
	private ElevatorSimController c;
	private Building b;
	private MyFileIO fio = new MyFileIO();
	private static boolean DEBUG = false;
	private static String os = null;
	private static String javaHome = null;
	private ElevatorLogCompare cmpLog = new ElevatorLogCompare();
	private static String test = "";
	private static int[] expWaitTime = {3, 13, 73, 63, 53};
	private static int[] expTotalTime = {38, 38, 83, 83, 83};

	private void updateSimConfigCSV(String fname) {
		File fh = fio.getFileHandle("ElevatorSimConfig.csv");
		String line = "";
		ArrayList<String> fileData = new ArrayList<>();
		try {
			BufferedReader br = fio.openBufferedReader(fh);
			while ( (line = br.readLine())!=null) {
				if (line.matches("passCSV.*")) 
					fileData.add("passCSV,"+fname);
				else
					fileData.add(line);
			}
			fio.closeFile(br);
			BufferedWriter bw = fio.openBufferedWriter(fh);
			for (String l : fileData)
				bw.write(l+"\n");
			fio.closeFile(bw);
		} catch (IOException e) {
			e.printStackTrace();
		}
	}
	
	private void copyTestFile(String fname) {
//		File ifh = fio.getFileHandle("test_data/"+fname);
//		File ofh = fio.getFileHandle(fname);
//		Path src = Paths.get(ifh.getPath());
//		Path dest = Paths.get(ofh.getPath());
//		try {
//			Files.copy(src, dest,StandardCopyOption.REPLACE_EXISTING);
//		} 
//		catch (IOException e) {
//			e.printStackTrace();
//		}
		updateSimConfigCSV("test_data/"+fname);
	}
	
	private void deleteTestCSV(String fname) {
		MyFileIO fio = new MyFileIO();
//		File ifh = fio.getFileHandle(fname);
//		ifh.delete();
		File ifh = fio.getFileHandle(fname.replaceAll(".csv", "PassData.csv"));
		ifh.delete();
	}
	
	private static void deleteTestLog(String fname) {
		MyFileIO fio = new MyFileIO();
		File fh = fio.getFileHandle(fname);
		if (fh.exists()) {
			boolean status = fh.delete();
			if (!status) {
				System.out.println("Warning: Unable to delete "+fname+"\n"+
						"       You should remove this manually or cmpElevator results\n"+
						"       may be incorrect\n");
			}
		} 		
	}
	
	private static void deletePassDataCSV(String fname) {
		MyFileIO fio = new MyFileIO();
		File fh = fio.getFileHandle(fname);
		if (fh.exists()) {
			boolean status = fh.delete();
			if (!status) {
				System.out.println("Warning: Unable to delete "+fname+"\n"+
						"       You should remove this manually\n");
			}
		} 		
	}

	private static String getOperatingSystem() {
    	os = System.getProperty("os.name");
    	return os;
    }

    private static void getJavaHome() {
    	File fh = null;
    	javaHome = System.getProperty("java.home").replaceAll("jre","bin");
		if (DEBUG) System.out.println("JavaHome: "+javaHome);
		fh = new File(javaHome);
		if (!fh.exists()) 
			javaHome = null;
    }

    private void moveCmpFiles(String base) {
    	File ifh = new File(base+".log");
    	File ofh = new File("JUnitTestLogs/"+base+".log");
		Path src = Paths.get(ifh.getPath());
		Path dest = Paths.get(ofh.getPath());
		try {
			Files.move(src,dest,StandardCopyOption.REPLACE_EXISTING);
		}
		catch (IOException e) {
			e.printStackTrace();
		}
    	ifh = new File(base+".cmp");
    	ofh = new File("JUnitTestLogs/"+base+".cmp");
		src = Paths.get(ifh.getPath());
		dest = Paths.get(ofh.getPath());
		try {
			Files.move(src,dest,StandardCopyOption.REPLACE_EXISTING);
		}
		catch (IOException e) {
			e.printStackTrace();
		}
    }
    
	@BeforeAll
	static void setUpBeforeClass() throws Exception {
		System.out.println("Running on: "+getOperatingSystem());
		getJavaHome();
		File ifh = new File("ElevatorSimConfig.csv");
		File ofh = new File("ElevatorSimConfig.save");
		Path src = Paths.get(ifh.getPath());
		Path dest = Paths.get(ofh.getPath());
		Files.copy(src, dest,StandardCopyOption.REPLACE_EXISTING);
		ifh = new File("JUnitTestLogs");
		if (!ifh.exists()) {
			ifh.mkdir();
			System.out.println("Created file: JUnitTestLogs");
		}
	}

	@AfterAll
	static void tearDownAfterClass() throws Exception {
		File ifh = new File("ElevatorSimConfig.save");
		File ofh = new File("ElevatorSimConfig.csv");
		Path src = Paths.get(ifh.getPath());
		Path dest = Paths.get(ofh.getPath());
		Files.copy(src, dest,StandardCopyOption.REPLACE_EXISTING);
		ifh.delete();
	}

	@BeforeEach
	void setUp() throws Exception {
	}

	@AfterEach
	void tearDown() throws Exception {
		deleteTestLog(test+".log");
	}
	
	private void copyLogFiles(String base) {
    	File ifh = new File(base+".log");
    	File ofh = new File("JUnitTestLogs/"+base+".log");
		Path src = Paths.get(ifh.getPath());
		Path dest = Paths.get(ofh.getPath());
		try {
			Files.copy(src,dest,StandardCopyOption.REPLACE_EXISTING);
		}
		catch (IOException e) {
			e.printStackTrace();
		}		
	}
	
	private void runFSMTest (String cmd) {
		deleteTestCSV(test+".csv");
		copyLogFiles(test);
		boolean compareStatus = cmpLog.executeCompare(cmd.split("\\s+"));
		moveCmpFiles(test);
		assertTrue(compareStatus);
	}
	
	void checkPassengerData(String test) {
		File passDataFile = new File(test+"PassData.csv");
		String line = "";
		int[] actWaitTime = new int[expWaitTime.length];
		Arrays.fill(actWaitTime, -1);
		int[] actTotalTime = new int[expTotalTime.length];
		Arrays.fill(actTotalTime, -1);
		
		if (!passDataFile.exists()) {
		    System.out.println(passDataFile.getName()+" was not created.");
		    fail();
		}
		try {
			BufferedReader br = new BufferedReader(new FileReader(passDataFile));
			line = br.readLine();  // get rid of header
			while ((line = br.readLine()) != null) {
				String[] tokens = line.split(",");
				int id = Integer.parseInt(tokens[0]);
				int wait = Integer.parseInt(tokens[tokens.length - 2]);
				int total = Integer.parseInt(tokens[tokens.length - 1]);
				actWaitTime[id] = wait;
				actTotalTime[id] = total;
			}
			br.close();
		} catch (Exception e) {
			System.out.println("Exception while reading "+passDataFile.getName());
			fail();
		}
		if ((expWaitTime.length != actWaitTime.length) || (expTotalTime.length != actTotalTime.length)) {
			System.out.println("Mismatch in expected vs actual array data lengths");
			fail();
		}
		for (int i = 0; i < expWaitTime.length; i++) {
			if (expWaitTime[i] != actWaitTime[i] || expTotalTime[i] != actTotalTime[i]) {
				System.out.println("PassID: "+i+" Expected Wait Time: "+ expWaitTime[i] + 
						           "  Actual Wait Time: "+actWaitTime[i]);
				System.out.println("PassID: "+i+" Expected Total Time: "+ expTotalTime[i] + 
				           "  Actual Total Time: "+actTotalTime[i]);
				fail();
			}
		}
		//deletePassDataCSV(passDataFile.getName());
	}
	
	@Test
	@Order(1)
	//@Disabled
	void testBasicCheckPassengers() {
		test = "basicCheckPassengers";
		System.out.println("\n\nExecuting Test: "+test+".csv");
		copyTestFile(test+".csv");
		c = new ElevatorSimController(null);
		b = c.getBuilding();
		b.enableLogging();
	    int i;
		for (i = 0; i < 10;i++) c.stepSim();
		b.closeLogs(i);
		String cmd = "java -jar cmpElevator.jar --ckCalls "+test+".log";
	    runFSMTest(cmd);
	}

	@Test
	@Order(2)
	//@Disabled
	void testBasicCheckResetID() {
		test = "basicCheckPassengers";
		System.out.println("\n\nChecking ID Reset using Test: "+test+".csv");
		copyTestFile(test+".csv");
		// run once
		c = new ElevatorSimController(null);
		b = c.getBuilding();
		b.enableLogging();
	    int i;
		for (i = 0; i < 10;i++) c.stepSim();
		b.closeLogs(i);
		
		// run second time - should make sure that IDs still match
		c = new ElevatorSimController(null);
		b = c.getBuilding();
		b.enableLogging();
		for (i = 0; i < 10;i++) c.stepSim();
		b.closeLogs(i);		
		String cmd = "java -jar cmpElevator.jar --ckCalls "+test+".log";
	    runFSMTest(cmd);
	}

	@Test
	@Order(3)
	//@Disabled
	void testCallOnFloorUp1() {
		test = "basicCallOnFloorUp1";
		System.out.println("\n\nExecuting Test: "+test+".csv");
		copyTestFile(test+".csv");
		c = new ElevatorSimController(null);
		b = c.getBuilding();
		b.enableLogging();
	    int i;
		for (i = 0; i < 26;i++) c.stepSim();
		b.closeLogs(i);
		String cmd = "java -jar ./cmpElevator.jar "+test+".log";
	    runFSMTest(cmd);
	}

	@Test
	@Order(4)
	//@Disabled
	void testCallOnFloorUp1b() {
		test = "basicCallOnFloorUp1b";
		System.out.println("\n\nExecuting Test: "+test+".csv");
		copyTestFile(test+".csv");
		c = new ElevatorSimController(null);
		b = c.getBuilding();
		b.enableLogging();
	    int i;
		for (i = 0; i < 31;i++) c.stepSim();
		b.closeLogs(i);
		String cmd = "java -jar ./cmpElevator.jar "+test+".log";
	    runFSMTest(cmd);
	}

	@Test
	@Order(5)
	//@Disabled
	void testCallOnFloorUp1c() {
		test = "basicCallOnFloorUp1c";
		System.out.println("\n\nExecuting Test: "+test+".csv");
		copyTestFile(test+".csv");
		c = new ElevatorSimController(null);
		b = c.getBuilding();
		b.enableLogging();
	    int i;
		for (i = 0; i < 46;i++) c.stepSim();
		b.closeLogs(i);
		String cmd = "java -jar ./cmpElevator.jar "+test+".log";
	    runFSMTest(cmd);
	}
	
	@Test
	@Order(6)
	//@Disabled
	void testbasicBoardOffld1() {
		test = "basicBoardOffld1";
		System.out.println("\n\nExecuting Test: "+test+".csv");
		copyTestFile(test+".csv");
		c = new ElevatorSimController(null);
		b = c.getBuilding();
		b.enableLogging();
	    int i;
		for (i = 0; i < 34;i++) c.stepSim();
		b.closeLogs(i);
		String cmd = "java -jar ./cmpElevator.jar "+test+".log";
	    runFSMTest(cmd);
	}

	@Test
	@Order(7)
	//@Disabled
	void testbasicBoardOffld2() {
		test = "basicBoardOffld2";
		System.out.println("\n\nExecuting Test: "+test+".csv");
		copyTestFile(test+".csv");
		c = new ElevatorSimController(null);
		b = c.getBuilding();
		b.enableLogging();
	    int i;
		for (i = 0; i < 34;i++) c.stepSim();
		b.closeLogs(i);
		String cmd = "java -jar ./cmpElevator.jar "+test+".log";
	    runFSMTest(cmd);
	}

	@Test
	@Order(8)
	//@Disabled
	void testbasicBoardOffld3() {
		test = "basicBoardOffld3";
		System.out.println("\n\nExecuting Test: "+test+".csv");
		copyTestFile(test+".csv");
		c = new ElevatorSimController(null);
		b = c.getBuilding();
		b.enableLogging();
	    int i;
		for (i = 0; i < 63;i++) c.stepSim();
		b.closeLogs(i);
		String cmd = "java -jar ./cmpElevator.jar "+test+".log";
	    runFSMTest(cmd);
	}

	@Test
	@Order(9)
	//@Disabled
	void testbasicBoardOffld4() {
		test = "basicBoardOffld4";
		System.out.println("\n\nExecuting Test: "+test+".csv");
		copyTestFile(test+".csv");
		c = new ElevatorSimController(null);
		b = c.getBuilding();
		b.enableLogging();
	    int i;
		for (i = 0; i < 59;i++) c.stepSim();
		b.closeLogs(i);
		String cmd = "java -jar ./cmpElevator.jar "+test+".log";
	    runFSMTest(cmd);
	}

	@Test
	@Order(10)
//	@Disabled
	void testbrddlylasttick() {
		test = "brddlylasttick";
		System.out.println("\n\nExecuting Test: "+test+".csv");
		copyTestFile(test+".csv");
		c = new ElevatorSimController(null);
		b = c.getBuilding();
		b.enableLogging();
	    int i;
		for (i = 0; i < 62;i++) c.stepSim();
		b.closeLogs(i);
		String cmd = "java -jar ./cmpElevator.jar "+test+".log";
	    runFSMTest(cmd);
	}

	@Test
	@Order(11)
	//@Disabled
	void testmvupbrdup() {
		test = "mvupbrdup";
		System.out.println("\n\nExecuting Test: "+test+".csv");
		copyTestFile(test+".csv");
		c = new ElevatorSimController(null);
		b = c.getBuilding();
		b.enableLogging();
	    int i;
		for (i = 0; i < 84;i++) c.stepSim();
		b.closeLogs(i);
		String cmd = "java -jar ./cmpElevator.jar "+test+".log";
	    runFSMTest(cmd);
	}

	@Test
	@Order(12)
	//@Disabled
	void testmvudnbrddn() {
		test = "mvdnbrddn";
		System.out.println("\n\nExecuting Test: "+test+".csv");
		copyTestFile(test+".csv");
		c = new ElevatorSimController(null);
		b = c.getBuilding();
		b.enableLogging();
	    int i;
		for (i = 0; i < 115;i++) c.stepSim();
		b.closeLogs(i);
		String cmd = "java -jar ./cmpElevator.jar "+test+".log";
	    runFSMTest(cmd);
	}

	@Test
	@Order(13)
//	@Disabled
	void testmvtoflrabsval() {
		test = "mvtoflrabsval";
		System.out.println("\n\nExecuting Test: "+test+".csv");
		copyTestFile(test+".csv");
		c = new ElevatorSimController(null);
		b = c.getBuilding();
		b.enableLogging();
	    int i;
		for (i = 0; i < 72;i++) c.stepSim();
		b.closeLogs(i);
		String cmd = "java -jar ./cmpElevator.jar "+test+".log";
	    runFSMTest(cmd);
	}

	@Test
	@Order(14)
	//@Disabled
	void testbasicMvToFChgDir1() {
		test = "basicMvToFChgDir1";
		System.out.println("\n\nExecuting Test: "+test+".csv");
		copyTestFile(test+".csv");
		c = new ElevatorSimController(null);
		b = c.getBuilding();
		b.enableLogging();
	    int i;
		for (i = 0; i < 57;i++) c.stepSim();
		b.closeLogs(i);
		String cmd = "java -jar ./cmpElevator.jar "+test+".log";
	    runFSMTest(cmd);
	}

	@Test
	@Order(15)
	//@Disabled
	void testbasicMvToFChgDir2() {
		test = "basicMvToFChgDir2";
		System.out.println("\n\nExecuting Test: "+test+".csv");
		copyTestFile(test+".csv");
		c = new ElevatorSimController(null);
		b = c.getBuilding();
		b.enableLogging();
	    int i;
		for (i = 0; i < 97;i++) c.stepSim();
		b.closeLogs(i);
		String cmd = "java -jar ./cmpElevator.jar "+test+".log";
	    runFSMTest(cmd);
	}

	@Test
	@Order(16)
	//@Disabled
	void testbasicMvToFChgDir3() {
		test = "basicMvToFChgDir3";
		System.out.println("\n\nExecuting Test: "+test+".csv");
		copyTestFile(test+".csv");
		c = new ElevatorSimController(null);
		b = c.getBuilding();
		b.enableLogging();
	    int i;
		for (i = 0; i < 47;i++) c.stepSim();
		b.closeLogs(i);
		String cmd = "java -jar ./cmpElevator.jar "+test+".log";
	    runFSMTest(cmd);
	}

	@Test
	@Order(17)
	//@Disabled
	void testbasicMvToFChgDir4() {
		test = "basicMvToFChgDir4";
		System.out.println("\n\nExecuting Test: "+test+".csv");
		copyTestFile(test+".csv");
		c = new ElevatorSimController(null);
		b = c.getBuilding();
		b.enableLogging();
	    int i;
		for (i = 0; i < 87;i++) c.stepSim();
		b.closeLogs(i);
		String cmd = "java -jar ./cmpElevator.jar "+test+".log";
	    runFSMTest(cmd);
	}
	
	@Test
	@Order(18)
	//@Disabled
	void testmvtoflrchgdir_new0() {
		test = "mvtoflrchgdir_new0";
		System.out.println("\n\nExecuting Test: "+test+".csv");
		copyTestFile(test+".csv");
		c = new ElevatorSimController(null);
		b = c.getBuilding();
		b.enableLogging();
	    int i;
		for (i = 0; i < 110;i++) c.stepSim();
		b.closeLogs(i);
		String cmd = "java -jar ./cmpElevator.jar "+test+".log";
	    runFSMTest(cmd);
	}

	@Test
	@Order(19)
	//@Disabled
	void testmvtoflrchgdir_new1() {
		test = "mvtoflrchgdir_new1";
		System.out.println("\n\nExecuting Test: "+test+".csv");
		copyTestFile(test+".csv");
		c = new ElevatorSimController(null);
		b = c.getBuilding();
		b.enableLogging();
	    int i;
		for (i = 0; i < 89;i++) c.stepSim();
		b.closeLogs(i);
		String cmd = "java -jar ./cmpElevator.jar "+test+".log";
	    runFSMTest(cmd);
	}

	@Test
	@Order(20)
	//@Disabled
	void testmvtoflrchgdir_new2() {
		test = "mvtoflrchgdir_new2";
		System.out.println("\n\nExecuting Test: "+test+".csv");
		copyTestFile(test+".csv");
		c = new ElevatorSimController(null);
		b = c.getBuilding();
		b.enableLogging();
	    int i;
		for (i = 0; i < 117;i++) c.stepSim();
		b.closeLogs(i);
		String cmd = "java -jar ./cmpElevator.jar "+test+".log";
	    runFSMTest(cmd);
	}

	@Test
	@Order(21)
	//@Disabled
	void testmvtoflrchgdir_new3() {
		test = "mvtoflrchgdir_new3";
		System.out.println("\n\nExecuting Test: "+test+".csv");
		copyTestFile(test+".csv");
		c = new ElevatorSimController(null);
		b = c.getBuilding();
		b.enableLogging();
	    int i;
		for (i = 0; i < 117;i++) c.stepSim();
		b.closeLogs(i);
		String cmd = "java -jar ./cmpElevator.jar "+test+".log";
	    runFSMTest(cmd);
	}

	@Test
	@Order(22)
	//@Disabled
	void testbasicMv1FChgDir1() {
		test = "basicMv1FChgDir1";
		System.out.println("\n\nExecuting Test: "+test+".csv");
		copyTestFile(test+".csv");
		c = new ElevatorSimController(null);
		b = c.getBuilding();
		b.enableLogging();
	    int i;
		for (i = 0; i < 66;i++) c.stepSim();
		b.closeLogs(i);
		String cmd = "java -jar ./cmpElevator.jar "+test+".log";
	    runFSMTest(cmd);
	}

	@Test
	@Order(23)
	//@Disabled
	void testbasicMv1FChgDir2() {
		test = "basicMv1FChgDir2";
		System.out.println("\n\nExecuting Test: "+test+".csv");
		copyTestFile(test+".csv");
		c = new ElevatorSimController(null);
		b = c.getBuilding();
		b.enableLogging();
	    int i;
		for (i = 0; i < 111;i++) c.stepSim();
		b.closeLogs(i);
		String cmd = "java -jar ./cmpElevator.jar "+test+".log";
	    runFSMTest(cmd);
	}

	@Test
	@Order(24)
	//@Disabled
	void testbasicClDrChgDir1() {
		test = "basicClDrChgDir1";
		System.out.println("\n\nExecuting Test: "+test+".csv");
		copyTestFile(test+".csv");
		c = new ElevatorSimController(null);
		b = c.getBuilding();
		b.enableLogging();
	    int i;
		for (i = 0; i < 76;i++) c.stepSim();
		b.closeLogs(i);
		String cmd = "java -jar ./cmpElevator.jar "+test+".log";
	    runFSMTest(cmd);
	}

	@Test
	@Order(25)
	//@Disabled
	void testbasicClDrChgDir2() {
		test = "basicClDrChgDir2";
		System.out.println("\n\nExecuting Test: "+test+".csv");
		copyTestFile(test+".csv");
		c = new ElevatorSimController(null);
		b = c.getBuilding();
		b.enableLogging();
	    int i;
		for (i = 0; i < 106;i++) c.stepSim();
		b.closeLogs(i);
		String cmd = "java -jar ./cmpElevator.jar "+test+".log";
	    runFSMTest(cmd);
	}

	@Test
	@Order(26)
	//@Disabled
	void testbasicClDrChgDir3() {
		test = "basicClDrChgDir3";
		System.out.println("\n\nExecuting Test: "+test+".csv");
		copyTestFile(test+".csv");
		c = new ElevatorSimController(null);
		b = c.getBuilding();
		b.enableLogging();
	    int i;
		for (i = 0; i < 82;i++) c.stepSim();
		b.closeLogs(i);
		String cmd = "java -jar ./cmpElevator.jar "+test+".log";
	    runFSMTest(cmd);
	}

	@Test
	@Order(27)
	//@Disabled
	void testbasicClDrChgDir4() {
		test = "basicClDrChgDir4";
		System.out.println("\n\nExecuting Test: "+test+".csv");
		copyTestFile(test+".csv");
		c = new ElevatorSimController(null);
		b = c.getBuilding();
		b.enableLogging();
	    int i;
		for (i = 0; i < 127;i++) c.stepSim();
		b.closeLogs(i);
		String cmd = "java -jar ./cmpElevator.jar "+test+".log";
	    runFSMTest(cmd);
	}

	@Test
	@Order(28)
	//@Disabled
	void testcldrchgdirup() {
		test = "cldrchgdirup";
		System.out.println("\n\nExecuting Test: "+test+".csv");
		copyTestFile(test+".csv");
		c = new ElevatorSimController(null);
		b = c.getBuilding();
		b.enableLogging();
	    int i;
		for (i = 0; i < 92;i++) c.stepSim();
		b.closeLogs(i);
		String cmd = "java -jar ./cmpElevator.jar "+test+".log";
	    runFSMTest(cmd);
	}

	@Test
	@Order(29)
	//@Disabled
	void testcldrchgdirdn() {
		test = "cldrchgdirdn";
		System.out.println("\n\nExecuting Test: "+test+".csv");
		copyTestFile(test+".csv");
		c = new ElevatorSimController(null);
		b = c.getBuilding();
		b.enableLogging();
	    int i;
		for (i = 0; i < 107;i++) c.stepSim();
		b.closeLogs(i);
		String cmd = "java -jar ./cmpElevator.jar "+test+".log";
	    runFSMTest(cmd);
	}
	
	@Test
	@Order(30)
//	@Disabled
	void testcldrchdiropdr_new() {
		test = "cldrchdiropdr_new";
		System.out.println("\n\nExecuting Test: "+test+".csv");
		copyTestFile(test+".csv");
		c = new ElevatorSimController(null);
		b = c.getBuilding();
		b.enableLogging();
	    int i;
		for (i = 0; i < 53;i++) c.stepSim();
		b.closeLogs(i);
		String cmd = "java -jar ./cmpElevator.jar "+test+".log";
	    runFSMTest(cmd);
	}

	@Test
	@Order(31)
//	@Disabled
	void testcldrchdiropdr_new1() {
		test = "cldrchdiropdr_new1";
		System.out.println("\n\nExecuting Test: "+test+".csv");
		copyTestFile(test+".csv");
		c = new ElevatorSimController(null);
		b = c.getBuilding();
		b.enableLogging();
	    int i;
		for (i = 0; i < 74;i++) c.stepSim();
		b.closeLogs(i);
		String cmd = "java -jar ./cmpElevator.jar "+test+".log";
	    runFSMTest(cmd);
	}

	@Test
	@Order(32)
//	@Disabled
	void testcldrnochgdirmv1f() {
		test = "cldrnochgdirmv1f";
		System.out.println("\n\nExecuting Test: "+test+".csv");
		copyTestFile(test+".csv");
		c = new ElevatorSimController(null);
		b = c.getBuilding();
		b.enableLogging();
	    int i;
		for (i = 0; i < 90;i++) c.stepSim();
		b.closeLogs(i);
		String cmd = "java -jar ./cmpElevator.jar "+test+".log";
	    runFSMTest(cmd);
	}

	@Test
	@Order(33)
//	@Disabled
	void testcldrnochgdirmv1f_1() {
		test = "cldrnochgdirmv1f_1";
		System.out.println("\n\nExecuting Test: "+test+".csv");
		copyTestFile(test+".csv");
		c = new ElevatorSimController(null);
		b = c.getBuilding();
		b.enableLogging();
	    int i;
		for (i = 0; i < 136;i++) c.stepSim();
		b.closeLogs(i);
		String cmd = "java -jar ./cmpElevator.jar "+test+".log";
	    runFSMTest(cmd);
	}

	@Test
	@Order(34)
	//@Disabled
	void testbasicOffldChgDir1() {
		test = "basicOffldChgDir1";
		System.out.println("\n\nExecuting Test: "+test+".csv");
		copyTestFile(test+".csv");
		c = new ElevatorSimController(null);
		b = c.getBuilding();
		b.enableLogging();
	    int i;
		for (i = 0; i < 76;i++) c.stepSim();
		b.closeLogs(i);
		String cmd = "java -jar ./cmpElevator.jar "+test+".log";
	    runFSMTest(cmd);
	}

	@Test
	@Order(35)
	//@Disabled
	void testbasicOffldChgDir2() {
		test = "basicOffldChgDir2";
		System.out.println("\n\nExecuting Test: "+test+".csv");
		copyTestFile(test+".csv");
		c = new ElevatorSimController(null);
		b = c.getBuilding();
		b.enableLogging();
	    int i;
		for (i = 0; i < 62;i++) c.stepSim();
		b.closeLogs(i);
		String cmd = "java -jar ./cmpElevator.jar "+test+".log";
	    runFSMTest(cmd);
	}

	@Test
	@Order(36)
	//@Disabled
	void testbasicOffldChgDir3() {
		test = "basicOffldChgDir3";
		System.out.println("\n\nExecuting Test: "+test+".csv");
		copyTestFile(test+".csv");
		c = new ElevatorSimController(null);
		b = c.getBuilding();
		b.enableLogging();
	    int i;
		for (i = 0; i < 111;i++) c.stepSim();
		b.closeLogs(i);
		String cmd = "java -jar ./cmpElevator.jar "+test+".log";
	    runFSMTest(cmd);
	}

	@Test
	@Order(37)
	//@Disabled
	void testbasicOffldChgDir4() {
		test = "basicOffldChgDir4";
		System.out.println("\n\nExecuting Test: "+test+".csv");
		copyTestFile(test+".csv");
		c = new ElevatorSimController(null);
		b = c.getBuilding();
		b.enableLogging();
	    int i;
		for (i = 0; i < 97;i++) c.stepSim();
		b.closeLogs(i);
		String cmd = "java -jar ./cmpElevator.jar "+test+".log";
	    runFSMTest(cmd);
	}

	@Test
	@Order(38)
	//@Disabled
	void testoffldchgdirup() {
		test = "offldchgdirup";
		System.out.println("\n\nExecuting Test: "+test+".csv");
		copyTestFile(test+".csv");
		c = new ElevatorSimController(null);
		b = c.getBuilding();
		b.enableLogging();
	    int i;
		for (i = 0; i < 127;i++) c.stepSim();
		b.closeLogs(i);
		String cmd = "java -jar ./cmpElevator.jar "+test+".log";
	    runFSMTest(cmd);
	}

	@Test
	@Order(39)
	//@Disabled
	void testoffldchgdirup1() {
		test = "offldchgdirup1";
		System.out.println("\n\nExecuting Test: "+test+".csv");
		copyTestFile(test+".csv");
		c = new ElevatorSimController(null);
		b = c.getBuilding();
		b.enableLogging();
	    int i;
		for (i = 0; i < 91;i++) c.stepSim();
		b.closeLogs(i);
		String cmd = "java -jar ./cmpElevator.jar "+test+".log";
	    runFSMTest(cmd);
	}

	@Test
	@Order(40)
	//@Disabled
	void testoffldchgdirdn() {
		test = "offldchgdirdn";
		System.out.println("\n\nExecuting Test: "+test+".csv");
		copyTestFile(test+".csv");
		c = new ElevatorSimController(null);
		b = c.getBuilding();
		b.enableLogging();
	    int i;
		for (i = 0; i < 136;i++) c.stepSim();
		b.closeLogs(i);
		String cmd = "java -jar ./cmpElevator.jar "+test+".log";
	    runFSMTest(cmd);
	}

	@Test
	@Order(41)
	//@Disabled
	void testoffldchgdirdn1() {
		test = "offldchgdirdn1";
		System.out.println("\n\nExecuting Test: "+test+".csv");
		copyTestFile(test+".csv");
		c = new ElevatorSimController(null);
		b = c.getBuilding();
		b.enableLogging();
	    int i;
		for (i = 0; i < 87;i++) c.stepSim();
		b.closeLogs(i);
		String cmd = "java -jar ./cmpElevator.jar "+test+".log";
	    runFSMTest(cmd);
	}

	@Test
	@Order(42)
	//@Disabled
	void testbasicClDrOpDr1() {
		test = "basicClDrOpDr1";
		System.out.println("\n\nExecuting Test: "+test+".csv");
		copyTestFile(test+".csv");
		c = new ElevatorSimController(null);
		b = c.getBuilding();
		b.enableLogging();
	    int i;
		for (i = 0; i < 52;i++) c.stepSim();
		b.closeLogs(i);
		String cmd = "java -jar ./cmpElevator.jar "+test+".log";
	    runFSMTest(cmd);
	}

	@Test
	@Order(43)
	//@Disabled
	void testbasicClDrOpDr2() {
		test = "basicClDrOpDr2";
		System.out.println("\n\nExecuting Test: "+test+".csv");
		copyTestFile(test+".csv");
		c = new ElevatorSimController(null);
		b = c.getBuilding();
		b.enableLogging();
	    int i;
		for (i = 0; i < 82;i++) c.stepSim();
		b.closeLogs(i);
		String cmd = "java -jar ./cmpElevator.jar "+test+".log";
	    runFSMTest(cmd);
	}

	@Test
	@Order(44)
	//@Disabled
	void testbasicClDrOpDr3() {
		test = "basicClDrOpDr3";
		System.out.println("\n\nExecuting Test: "+test+".csv");
		copyTestFile(test+".csv");
		c = new ElevatorSimController(null);
		b = c.getBuilding();
		b.enableLogging();
	    int i;
		for (i = 0; i < 82;i++) c.stepSim();
		b.closeLogs(i);
		String cmd = "java -jar ./cmpElevator.jar "+test+".log";
	    runFSMTest(cmd);
	}

	@Test
	@Order(45)
	//@Disabled
	void testbasicClDrOpDr4() {
		test = "basicClDrOpDr4";
		System.out.println("\n\nExecuting Test: "+test+".csv");
		copyTestFile(test+".csv");
		c = new ElevatorSimController(null);
		b = c.getBuilding();
		b.enableLogging();
	    int i;
		for (i = 0; i < 78;i++) c.stepSim();
		b.closeLogs(i);
		String cmd = "java -jar ./cmpElevator.jar "+test+".log";
	    runFSMTest(cmd);
	}

	@Test
	@Order(46)
	//@Disabled
	void testbasicClDrOpDr5() {
		test = "basicClDrOpDr5";
		System.out.println("\n\nExecuting Test: "+test+".csv");
		copyTestFile(test+".csv");
		c = new ElevatorSimController(null);
		b = c.getBuilding();
		b.enableLogging();
	    int i;
		for (i = 0; i < 92;i++) c.stepSim();
		b.closeLogs(i);
		String cmd = "java -jar ./cmpElevator.jar "+test+".log";
	    runFSMTest(cmd);
	}

	@Test
	@Order(47)
	//@Disabled
	void testbasicClDrOpDr6() {
		test = "basicClDrOpDr6";
		System.out.println("\n\nExecuting Test: "+test+".csv");
		copyTestFile(test+".csv");
		c = new ElevatorSimController(null);
		b = c.getBuilding();
		b.enableLogging();
	    int i;
		for (i = 0; i < 132;i++) c.stepSim();
		b.closeLogs(i);
		String cmd = "java -jar ./cmpElevator.jar "+test+".log";
	    runFSMTest(cmd);
	}

	@Test
	@Order(48)
	//@Disabled
	void testbasicClDrOpDr7() {
		test = "basicClDrOpDr7";
		System.out.println("\n\nExecuting Test: "+test+".csv");
		copyTestFile(test+".csv");
		c = new ElevatorSimController(null);
		b = c.getBuilding();
		b.enableLogging();
	    int i;
		for (i = 0; i < 132;i++) c.stepSim();
		b.closeLogs(i);
		String cmd = "java -jar ./cmpElevator.jar "+test+".log";
	    runFSMTest(cmd);
	}

	@Test
	@Order(49)
	//@Disabled
	void testbasicClDrOpDr8() {
		test = "basicClDrOpDr8";
		System.out.println("\n\nExecuting Test: "+test+".csv");
		copyTestFile(test+".csv");
		c = new ElevatorSimController(null);
		b = c.getBuilding();
		b.enableLogging();
	    int i;
		for (i = 0; i < 127;i++) c.stepSim();
		b.closeLogs(i);
		String cmd = "java -jar ./cmpElevator.jar "+test+".log";
	    runFSMTest(cmd);
	}

	@Test
	@Order(50)
	//@Disabled
	void testbasicClDrOpDr9() {
		test = "basicClDrOpDr9";
		System.out.println("\n\nExecuting Test: "+test+".csv");
		copyTestFile(test+".csv");
		c = new ElevatorSimController(null);
		b = c.getBuilding();
		b.enableLogging();
	    int i;
		for (i = 0; i < 137;i++) c.stepSim();
		b.closeLogs(i);
		String cmd = "java -jar ./cmpElevator.jar "+test+".log";
	    runFSMTest(cmd);
	}

	@Test
	@Order(51)
	//@Disabled
	void testbasicClDrOpDr10() {
		test = "basicClDrOpDr10";
		System.out.println("\n\nExecuting Test: "+test+".csv");
		copyTestFile(test+".csv");
		c = new ElevatorSimController(null);
		b = c.getBuilding();
		b.enableLogging();
	    int i;
		for (i = 0; i < 87;i++) c.stepSim();
		b.closeLogs(i);
		String cmd = "java -jar ./cmpElevator.jar "+test+".log";
	    runFSMTest(cmd);
	}

	@Test
	@Order(52)
	//@Disabled
	void testBoardArriveTimePassengerSuccess() {
		test = "basicCheckPassengers";
		System.out.println("\n\nExecuting Test: "+test+".csv");
		copyTestFile(test+".csv");
		c = new ElevatorSimController(null);
		b = c.getBuilding();
		b.enableLogging();
	    int i;
		for (i = 0; i < 97;i++) c.stepSim();
		b.closeLogs(i);
		b.processPassengerData();
		String cmd = "java -jar cmpElevator.jar --ckCalls "+test+".log";
	    checkPassengerData(test);
	    runFSMTest(cmd);
	}

}
