package MyLinkedList;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.util.ArrayList;
import java.util.Random;

public class MyLinkedListBenchmark {
	private static BufferedWriter bw = null;

	private static void openCSVFile(String filename) {
		File csvFile = new File(filename);
		try {
			bw = new BufferedWriter(new FileWriter(csvFile));
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	private static void closeCSVFile() {
		try {
			bw.flush();
			bw.close();
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	private static void writeLine2CSV(String str) {
		try {
			bw.write(str);
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	public static void main(String[] args) {
		ArrayList<Integer> aList = new ArrayList<>();
		MyLinkedList<Integer> lList = new MyLinkedList<>();
		Random rn = new Random();
		openCSVFile("alist_vs_llist.csv");

		System.out.println("Benchmarking ArrayList vs MyLinkedList: Add to index 0");
		writeLine2CSV("Add0\n");
		writeLine2CSV("numAdds,ArrayList,Linked List\n");
		int trials = 10;
		int numIntsToAdd = 5000;
		int trialInc = 5000;
		for (int t = 0; t < trials; t++) {
			long a0StartTime = System.nanoTime();
			for (int i = 0; i < numIntsToAdd; i++)
				aList.add(0, i);
			long a0StopTime = System.nanoTime();
			aList = new ArrayList<>();

			long l0StartTime = System.nanoTime();
			for (int i = 0; i < numIntsToAdd; i++)
				lList.add(0, i);
			long l0StopTime = System.nanoTime();
			lList = new MyLinkedList<>();
			System.out.println(numIntsToAdd + "\t" + (a0StopTime - a0StartTime) + "\t" + (l0StopTime - l0StartTime));
			writeLine2CSV(numIntsToAdd + "," + (a0StopTime - a0StartTime) + "," + (l0StopTime - l0StartTime) + "\n");
			numIntsToAdd += trialInc;
		}

		System.out.println("\n\nBenchmarking ArrayList vs MyLinkedList: Add to end");
		writeLine2CSV("\n\nAdd End\n");
		writeLine2CSV("numAdds,ArrayList,Linked List\n");
		numIntsToAdd = 5000;
		for (int t = 0; t < trials; t++) {
			// TODO: Generate the code to benchmark adding to the end of the list
			long aEndStart = System.nanoTime();
			for (int i = 0; i < numIntsToAdd; i++)
				aList.add(i);
			long aEndStop = System.nanoTime();
			aList = new ArrayList<>();

			long lEndStart = System.nanoTime();
			for (int i = 0; i < numIntsToAdd; i++)
				lList.add(i);
			long lEndStop = System.nanoTime();
			lList = new MyLinkedList<>();

			System.out.println(numIntsToAdd + "\t" + (aEndStop - aEndStart) + "\t" + (lEndStop - lEndStart));
			writeLine2CSV(numIntsToAdd + "," + (aEndStop - aEndStart) + "," + (lEndStop - lEndStart) + "\n");

			numIntsToAdd += trialInc;
		}

		System.out.println("\n\nBenchmarking ArrayList vs MyLinkedList: Add to middle");
		writeLine2CSV("\n\nAdd Middle\n");
		writeLine2CSV("numAdds,ArrayList,Linked List\n");
		numIntsToAdd = 5000;
		for (int t = 0; t < trials; t++) {
			// TODO: Generate the code to benchmark adding to the middle of the list
			long aMidStart = System.nanoTime();
			for (int i = 0; i < numIntsToAdd; i++)
				aList.add(aList.size() / 2, i);
			long aMidStop = System.nanoTime();
			aList = new ArrayList<>();

			long lMidStart = System.nanoTime();
			for (int i = 0; i < numIntsToAdd; i++)
				lList.add(lList.size() / 2, i);
			long lMidStop = System.nanoTime();
			lList = new MyLinkedList<>();

			System.out.println(numIntsToAdd + "\t" + (aMidStop - aMidStart) + "\t" + (lMidStop - lMidStart));
			writeLine2CSV(numIntsToAdd + "," + (aMidStop - aMidStart) + "," + (lMidStop - lMidStart) + "\n");

			numIntsToAdd += trialInc;
		}

		System.out.println("\n\nBenchmarking ArrayList vs MyLinkedList: Random gets");
		writeLine2CSV("\n\nRandom Gets\n");
		writeLine2CSV("rndGets,ArrayList,Linked List\n");
		numIntsToAdd = 5000;
		for (int t = 0; t < trials; t++) {
			// TODO: Generate the code to benchmark random gets from the lists
			// Follow the instructions from class to generate an array of random
			// indices for each trial. The size of the array is numIntsToAdd.
			// build lists up to numIntsToAdd first
			for (int i = 0; i < numIntsToAdd; i++) {
				aList.add(i);
				lList.add(i);
			}

			int[] rndIdx = new int[numIntsToAdd];
			for (int i = 0; i < numIntsToAdd; i++)
				rndIdx[i] = rn.nextInt(numIntsToAdd);

			long aGetStart = System.nanoTime();
			for (int i = 0; i < numIntsToAdd; i++)
				aList.get(rndIdx[i]);
			long aGetStop = System.nanoTime();

			long lGetStart = System.nanoTime();
			for (int i = 0; i < numIntsToAdd; i++)
				lList.get(rndIdx[i]);
			long lGetStop = System.nanoTime();

			System.out.println(numIntsToAdd + "\t" + (aGetStop - aGetStart) + "\t" + (lGetStop - lGetStart));
			writeLine2CSV(numIntsToAdd + "," + (aGetStop - aGetStart) + "," + (lGetStop - lGetStart) + "\n");

			aList = new ArrayList<>();
			lList = new MyLinkedList<>();
			numIntsToAdd += trialInc;
		}

		closeCSVFile();
	}

}
