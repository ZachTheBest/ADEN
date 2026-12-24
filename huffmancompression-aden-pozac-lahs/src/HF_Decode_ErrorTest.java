/*
 *  JUnit test for the GenWeights Class.
 */
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

import org.aden.hf_lib.HuffCompTestLib;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.MethodOrderer.OrderAnnotation;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;

@TestMethodOrder(OrderAnnotation.class)
class HF_Decode_ErrorTest {
	private final int ordCR = 13;
	HuffCompTestLib hflib = new HuffCompTestLib();
	GenWeights gw;
	HuffCompAlerts hca;
	EncodeDecode enc;
	EncodeDecode dec;
    String dir = "data/";

    static boolean validBranch = true;
    static Set<String> branches = new HashSet<String>(Arrays.asList("main","decode"));
    
    
	/**
	 * Extract process output.
	 *
	 * @param br the br
	 * @return the array list
	 * @throws Exception the exception
	 */
	private static String extractActiveBranch(BufferedReader br) throws Exception {
		String output;
		while ((output = br.readLine()) != null) {
			if (output.contains("*")) {
				output = output.replaceAll(".*\\s+", "");
				return output;
			}
		}
		return "main";
	}

	/**
	 * Execute process.
	 *
	 * @param cmd       the cmd
	 * @param directory the directory
	 * @param timeout   the timeout
	 * @return the process results
	 */
	private static String getActiveBranch() {
		BufferedReader br;
		String[] cmd = { "git", "branch" };
		String output = "main";
		ProcessBuilder pb = new ProcessBuilder(cmd);
		pb.redirectErrorStream(true);
		try {
			Process proc = pb.start();
			br = new BufferedReader(new InputStreamReader(proc.getInputStream()));
			proc.waitFor();
			output = extractActiveBranch(br);
			br.close();
		} catch (Exception e) {
			System.out.println("Exception executing cmd");
		}
		return output;
	}
    

    /**
     * Gets the operating system from the System.
     *
     * @return the operating system from the 
     */
    private static String getOperatingSystem() {
    	String os = System.getProperty("os.name");
    	return os;
    }
	
	/**
	 * Determines which OS the test is running on, as it makes a difference
	 *
	 * @throws Exception the exception
	 */
	@BeforeAll
	static void setUpBeforeClass() throws Exception {
		System.out.println("Running on: "+getOperatingSystem());
		String branch = getActiveBranch();
		validBranch = branches.contains(branch);
	}

	/**
	 * Tear down after class.
	 *
	 * @throws Exception the exception
	 */
	@AfterAll
	static void tearDownAfterClass() throws Exception {
	}

	/**
	 * Sets the up.
	 *
	 * @throws Exception the exception
	 */
	@BeforeEach
	void setUp() throws Exception {
	}

	/**
	 * Tear down.
	 *
	 * @throws Exception the exception
	 */
	@AfterEach
	void tearDown() throws Exception {
	}

	@Test
	@Order(1)
	void test_errorCheck_encodeFile() {
		Assumptions.assumeTrue(validBranch);
		hca = new HuffCompAlerts(null);
		gw = new GenWeights(hca);
		enc = new EncodeDecode(gw,hca);
		dec = new EncodeDecode(gw,hca);
		File encFile = new File("encode/test.bin");
		File decFile = new File("decode/test.txt");
		ArrayList<String> alerts;
		// create valid weights file
		gw.generateWeights("data/simple.txt");
		gw.saveWeightsToFile("weights/simple.csv");
		enc.encode("data/simple.txt","encode/test.bin","weights/simple.csv",false);
		if (decFile.exists())
			assertTrue(decFile.delete());
		assertTrue(encFile.exists());
		hca.resetLastAlertType();

		
		System.out.println("Testing input text file Error Check Functionality:");
		// empty file name
		dec.decode("","decode/test.txt", "weights/simple.csv", false);
		alerts = hca.getLastAlertType();
		assertTrue(alerts.size() == 1);
		assertTrue("INPUT".equals(alerts.get(0)));
		assertTrue(!decFile.exists());
		hca.resetLastAlertType();
		
		// file name is not a file
		dec.decode("encode", "decode/test.txt","weights/simple.csv", false);
		alerts = hca.getLastAlertType();
		assertTrue(alerts.size() == 1);
		assertTrue("INPUT".equals(alerts.get(0)));
		assertTrue(!decFile.exists());
		hca.resetLastAlertType();
		
		// file does not exist
		dec.decode("encode/test.bix", "decode/test.txt","weights/simple.csv", false);
		alerts = hca.getLastAlertType();
		assertTrue(alerts.size() == 1);
		assertTrue("INPUT".equals(alerts.get(0)));
		assertTrue(!decFile.exists());
		hca.resetLastAlertType();
		
		
		// remove testFile if it exists...
		File testFile = new File("encode/test_empty.bin");
		if (testFile.exists()) 
			assertTrue(testFile.delete());
		
		// tests existing but empty testFile
		try {
			assertTrue(testFile.createNewFile());
			dec.decode("encode/test_empty.bin","decode/test.txt", "weights/simple.csv", false);
			alerts = hca.getLastAlertType();
			assertTrue(alerts.size() == 1);
			assertTrue("INPUT".equals(alerts.get(0)));
			assertTrue(!decFile.exists());
			assertTrue(testFile.delete());
			hca.resetLastAlertType();
		} catch (IOException e) {
			//e.printStackTrace();
			fail(); // just fail the test on an error...
		}	
		assertTrue(encFile.delete());
	}

	@Test
	@Order(2)
	void test_errorCheck_weightsFile() {
		Assumptions.assumeTrue(validBranch);
		hca = new HuffCompAlerts(null);
		gw = new GenWeights(hca);
		enc = new EncodeDecode(gw,hca);
		dec = new EncodeDecode(gw,hca);
		File encFile = new File("encode/test.bin");
		File decFile = new File("decode/test.txt");
		ArrayList<String> alerts;
		gw.generateWeights("data/simple.txt");
		gw.saveWeightsToFile("weights/simple.csv");
		enc.encode("data/simple.txt","encode/test.bin","weights/simple.csv",false);
		assertTrue(encFile.exists());
		if (decFile.exists())
			assertTrue(decFile.delete());
		hca.resetLastAlertType();

		System.out.println("Testing weights file errors Error Check Functionality:");

		// test weights file name is empty error
		dec.decode("encode/test.bin","decode/test.txt", "", false);
		alerts = hca.getLastAlertType();
		assertTrue(alerts.size() >= 1);
		assertTrue("INPUT".equals(alerts.get(0)));
		assertTrue(!decFile.exists());
		hca.resetLastAlertType();

		// test weights file not a file
		dec.decode("encode/test.bin","decode/test.txt", "weights", false);
		alerts = hca.getLastAlertType();
		assertTrue(alerts.size() >= 1);
		assertTrue("INPUT".equals(alerts.get(0)));
		assertTrue(!decFile.exists());
		hca.resetLastAlertType();

		// test weights file does not exist.
		File testFile = new File("weights/simple.cvs");
		if (testFile.exists()) 
			assertTrue(testFile.delete());
		dec.decode("encode/test.bin","decode/test.txt", "weights/simple.cvs", false);
		alerts = hca.getLastAlertType();
		assertTrue(alerts.size() >= 1);
		assertTrue("INPUT".equals(alerts.get(0)));
		assertTrue(!decFile.exists());
		hca.resetLastAlertType();

		// test empty weights file
		try {
			assertTrue(testFile.createNewFile());
			dec.decode("encode/test.bin","decode/test.txt", "weights/simple.cvs", false);
			alerts = hca.getLastAlertType();
			assertTrue(alerts.size() >= 1);
			assertTrue("INPUT".equals(alerts.get(0)));
			assertTrue(!decFile.exists());
			hca.resetLastAlertType();
		} catch (IOException e) {
			e.printStackTrace();
		}	
		assertTrue(testFile.delete());
		assertTrue(encFile.delete());
	}

	@Test
	@Order(3)
	void test_errorCheck_decodeFile() {
		Assumptions.assumeTrue(validBranch);
		hca = new HuffCompAlerts(null);
		gw = new GenWeights(hca);
		enc = new EncodeDecode(gw,hca);
		dec = new EncodeDecode(gw,hca);
		File encFile = new File("encode/test.bin");
		File decFile = new File("decode/test.txt");
		ArrayList<String> alerts;
		gw.generateWeights("data/simple.txt");
		gw.saveWeightsToFile("weights/simple.csv");
		enc.encode("data/simple.txt","encode/test.bin","weights/simple.csv",false);
		assertTrue(encFile.exists());
		hca.resetLastAlertType();
		assertTrue(encFile.exists());
		if (decFile.exists())
			assertTrue(decFile.delete());
		
		System.out.println("Testing weights file errors Error Check Functionality:");

		// test empty decode filename
		dec.decode("encode/test.bin","", "weights/simple.csv", false);
		alerts = hca.getLastAlertType();
		assertTrue(alerts.size() >= 1);
		assertTrue("OUTPUT".equals(alerts.get(0)));
		assertTrue(!decFile.exists());
		hca.resetLastAlertType();

		// test decode file is not a file
		dec.decode("encode/test.bin","decode", "weights/simple.csv", false);
		alerts = hca.getLastAlertType();
		assertTrue(alerts.size() >= 1);
		assertTrue("OUTPUT".equals(alerts.get(0)));
		assertTrue(!decFile.exists());
		hca.resetLastAlertType();

		// test successful decode - raises DONE alert 
		dec.decode("encode/test.bin","decode/test.txt", "weights/simple.csv", false);
		alerts = hca.getLastAlertType();
		assertTrue(alerts.size() > 0 );  
		assertTrue("DONE".equals(alerts.get(0)));
		hca.resetLastAlertType();
		assertTrue(decFile.exists());
		
		// test decode with overwrite - generates CONFIRM alert
		dec.decode("encode/test.bin","decode/test.txt", "weights/simple.csv", false);
		alerts = hca.getLastAlertType();
		assertTrue(alerts.size() >= 1);
		assertTrue("CONFIRM".equals(alerts.get(0)));
		assertTrue(decFile.exists());
		assertTrue(decFile.delete());
		hca.resetLastAlertType();
		
		assertTrue(encFile.delete());
	}

}
