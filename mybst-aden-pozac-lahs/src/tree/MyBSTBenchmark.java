package tree;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Random;

// TODO: Auto-generated Javadoc
/**
 * The Class MyBSTBenchmark.
 */
public class MyBSTBenchmark {

	/** The a dict. */
	private static ArrayList<String> aDict;
	
	/** The a small. */
	private static ArrayList<String> aSmall;
	
	/** The b dict. */
	private static MyBST<String> bDict;
	
	/** The b small. */
	private static MyBST<String> bSmall;
	
	/** The rnd string. */
	private static String[] rndString;
	
	/** The alist results. */
	private static long[] alistResults = new long[10];
	
	/** The bst results 1. */
	private static long[] bstResults1 = new long[10];
	
	/** The bst results 2. */
	private static long[] bstResults2 = new long[10];
	
	/** The num trials. */
	private static int numTrials = 10;
	
	/** The num search. */
	private static int numSearch = 5000;
	
	/** The inc search. */
	private static int incSearch = 5000;
	
	/** The bw. */
	private BufferedWriter bw;
	
	/**
	 * Instantiates a new my BST benchmark.
	 */
	public MyBSTBenchmark() {
		aDict = new ArrayList<String>();
		aSmall = new ArrayList<String>();
		bDict = new MyBST<String>();
		bSmall = new MyBST<String>();
	}
	
	
	/**
	 * Benchmark dictionary. Compares the search performance for a dictionary implemented as an
	 * ArrayList vs two BST structures, then prints the results.
	 *
	 * @param dictionary the dictionary
	 * @param aListDict the a list dict
	 * @param bstDict the bst dict
	 */
	void benchmarkDictionary(String dictionary, ArrayList<String> aListDict, MyBST<String> bstDict) {
		// initialize the array list from the dictionary  - this method is provided for you
		initArrayList(dictionary,aListDict);
		// initialize an array of 4096 strings with random words from the arrayList
		// This method is provided for you...
		initRandomSearchArray(aListDict);
		System.out.println("Benchmarking ArrayList on "+dictionary);
		// Benchmark linear searches on the ArrayList. This method is provided for you
		benchmarkArrayList(aListDict, alistResults);
		aListDict = new ArrayList<String>();   // frees the memory used by the ArrayList
 
		// TODO #1 - write the initBST method - it will be reused 
		initBST(dictionary,bstDict);
		System.out.println("Benchmarking BST on "+dictionary);
		// TODO #2 - write the benchmarkBST method - it will be reused.
		benchmarkBST(bstDict,bstResults1);
		bstDict = new MyBST<String>();
		
		// Rerun BST testing using _po version of dictionary
		dictionary = dictionary.replaceAll(".txt", "_po.txt");
		initBST(dictionary,bstDict);
		System.out.println("Benchmarking BST on "+dictionary);
		benchmarkBST(bstDict,bstResults2);
		bstDict = new MyBST<String>();
	}
	
	/**
	 * Prints the results.
	 *
	 * @param dictionary the dictionary
	 */
	void printResults(String dictionary) {
		System.out.println("Search performance on "+dictionary);
		System.out.println("numSearch\tArrayList\tBST1\tBST2");
		writeBenchmarkData("Search performance on "+dictionary);
		writeBenchmarkData("numSearch,ArrayList,BST1,BST2");

		numSearch = 5000;
		for (int i = 0; i < numTrials; i++ ) {
			System.out.println(numSearch+"\t"+alistResults[i]+"\t"+bstResults1[i]+"\t"+bstResults2[i]);
			writeBenchmarkData(numSearch+","+alistResults[i]+","+bstResults1[i]+","+bstResults2[i]);
			numSearch += 5000;
		}
	}
	
	/**
	 * The main method.
	 *
	 * @param args the arguments
	 */
	public static void main(String[] args) {
		MyBSTBenchmark bm = new MyBSTBenchmark();
		/* You will be benchmarking a BST against a ArrayList against two dictionaries:
		 * words.small.txt and dict.txt - we will be using these in a later project. You will also be comparing
		 * your BST performance against words.small_po.txt and dict_po.txt - so for each dictionary, there will be 
		 * 3 sets of data: the performance of the ArrayList using a linear search strategy, the performance of the 
		 * BST search on the same dictionary, and the performance of the BST search on the "_po" version of the 
		 * dictionary.
		 */

		bm.openCSVFile("alist_vs_bst.csv");
		// Start with the small dictionary: words.small.txt
		String dictionary = "resources/words.small.txt";
		bm.benchmarkDictionary(dictionary,aSmall,bSmall);
		bm.printResults(dictionary);
		
		// Now use the large dictionary....
		dictionary = "resources/dict.txt";
		bm.benchmarkDictionary(dictionary,aDict,bDict);
		bm.printResults(dictionary);
		bm.closeCSVFile();
	}

	/**
	 * Inits the random search array. Note that this will randomly select
	 * 4096 words to search for. Why 4096? That is because 4096 is 2^12, so
	 * implementing a modulo is extremely simple and efficient: if i is incrementing
	 * between 0 and 50000, the index to the rndString is (i & 0xfff) 
	 *
	 * @param alist the alist
	 */
	private void initRandomSearchArray(ArrayList<String> alist) {
		rndString = new String[4096];
		Random rn = new Random();
		int maxIndex = alist.size();
		for (int i = 0; i < rndString.length; i++ ) {
			rndString[i] = alist.get(rn.nextInt(maxIndex));
		}
	}
	
	/**
	 * Inits the array list.
	 *
	 * @param filename the filename
	 * @param aList the ArrayList to initialize
	 */
	private void initArrayList(String filename, ArrayList<String> aList) {
		try (BufferedReader br = new BufferedReader(new FileReader (filename))) {
			String line;
			while ((line = br.readLine())!= null) {
				aList.add(line);
			}
		} catch (IOException e) { 
			System.err.println("Error in reading file: "+filename);
			e.printStackTrace();
		}		
	}

	/**
	 * Inits the BST from the specified file.
	 *
	 * @param filename the filename
	 * @param bst the bst to initialize  
	 */
	private void initBST(String filename, MyBST<String> bst) {
		// TODO - write this method
		try (BufferedReader br = new BufferedReader(new FileReader(filename))) {
			String line;
			while ((line = br.readLine()) != null) {
				bst.insert(line);
			}
		} catch (IOException e) {
			System.err.println("Error in reading file: " + filename);
			e.printStackTrace();
		}
	}
	
	
    /**
     * Benchmark BST. Uses the search method of the BST to find a random word
     *
     * @param bst the bst
     * @param results an array of longs that represent the results of each trial
     */
    private void benchmarkBST(MyBST<String> bst, long[] results) {
    	// TODO - write this method
    	numSearch = 5000;
    	for (int trial = 0; trial < numTrials; trial++) {
    		System.out.println("Trial " + (trial + 1) + " of " + numTrials + ": numSearches = " + numSearch);

    		long start = System.nanoTime();
    		for (int i = 0; i < numSearch; i++) {
    			String word = rndString[i & 0xfff];
    			bst.search(word);
    		}
    		long stop = System.nanoTime();

    		results[trial] = stop - start;
    		numSearch += incSearch;
    	}
    }
	
	/**
	 * Benchmark array list. Performs a linear search for the random word.
	 *
	 * @param aList the a list
	 * @param results the results
	 */
	private void benchmarkArrayList(ArrayList<String> aList, long[] results) {
    	numSearch = 5000;
    	
    	for (int trial = 0;  trial < numTrials; trial++) {
    		System.out.println("Trial "+(trial+1)+" of "+numTrials+": numSearches = "+numSearch);
    		long start = System.nanoTime();
    		for (int i = 0; i < numSearch; i++) {
    			String word = rndString[i & 0xfff];
    			for (int j = 0; !(word.equals(aList.get(j))); j++) ;  // implements a linear search through the arraylist
    		}
    		long stop = System.nanoTime();
    		results[trial] = stop - start;
    		numSearch += incSearch;
    	}
 	}
	
	/**
	 * Open CSV file.
	 *
	 * @param filename the filename
	 */
	private void openCSVFile(String filename) {
		try {
			bw = new BufferedWriter(new FileWriter(new File(filename)));
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
	
	/**
	 * Write benchmark data.
	 *
	 * @param str the str
	 */
	private void writeBenchmarkData(String str) {
		try {
			bw.write(str+"\n");			
		} catch (IOException e) {
			e.printStackTrace();
		}
	}
	
	/**
	 * Close CSV file.
	 */
	private void closeCSVFile() {
		try {
			bw.flush();
			bw.close();
		} catch (IOException e) {
			e.printStackTrace();
		}
	}
	
}


