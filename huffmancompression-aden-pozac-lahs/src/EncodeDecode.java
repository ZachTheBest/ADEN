import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.IOException;

import myfileio.MyFileIO;

// TODO: Auto-generated Javadoc
/**
 * The Class EncodeDecode.
 */
public class EncodeDecode {

	/** The encodeMap maps each ascii value to its huffman code. */
	private String[] encodeMap;

	/**
	 * Instance of the huffman compression utilites for building the tree and encode
	 * man.
	 */
	private HuffmanCompressionUtilities huffUtil;

	/**
	 * Instance of GenWeights used to generate the frequency weights if no weights
	 * file is specified.
	 */
	private GenWeights gw;

	/**
	 * Instance of HuffCompAlerts for relaying information to the GUI or console.
	 */
	private HuffCompAlerts hca;

	/** Provides facilities to robustly handle external file IO. */
	private MyFileIO fio;

	/** The bin util. */
	private BinaryIO binUtil;

	/** The array for storing the frequency weights. */
	private int[] weights;

	/** The byte. */
	private final int BYTE = 8;

	/**
	 * Instantiates a new EncodeDecode instance.
	 *
	 * @param gw  - instance of GenWeights
	 * @param hca - instance of HuffCompAlerts
	 */
	public EncodeDecode(GenWeights gw, HuffCompAlerts hca) {
		fio = new MyFileIO();
		this.gw = gw;
		this.hca = hca;
		huffUtil = new HuffmanCompressionUtilities();
		binUtil = new BinaryIO();
	}

	/**
	 * Encode. This function will do the following actions: 1) Error check the
	 * inputs - Perform error checking on the file to encode, using MyFileIO fio. -
	 * Generate the array of frequency weights - either read from a file in the
	 * output/ directory or regenerate from the file to encode in the data/directory
	 * - Error check the output file... Any errors will abort the conversion...
	 * 
	 * 2) set the weights in huffUtils 3) build the Huffman tree using huffUtils; 4)
	 * create the Huffman codes by traversing the trees. 5) call executeEncode to
	 * perform the conversion.
	 *
	 * @param fName    the name of the input file to be encoded
	 * @param bfName   the name of the binary (compressed) file to be created
	 * @param freqWts  the name of the file to read for the frequency weights. If
	 *                 blank, or other error, generate the frequency weights from
	 *                 fName.
	 * @param optimize if true, ONLY add leaf nodes with non-zero weights to the
	 *                 priority queue
	 */
	void encode(String fName, String bfName, String freqWts, boolean optimize) {
		// TODO: write this method and any required helper methods
		File inFile = fio.getFileHandle(fName);
		if (!inFile.exists() || inFile.length() == 0 || !inFile.isFile() || !inFile.canRead()) {
			hca.issueAlert(HuffAlerts.INPUT, "Input Error",
					"Input file does not exist, is empty, is not a file, or cannot be read.");
			return;
		}
		weightChecking(freqWts, fName);

		File binFile = fio.getFileHandle(bfName);
		if (!binFileEncode(binFile)) {
			return;
		}

		huffUtil.setWeights(weights);
		huffUtil.buildHuffmanTree(optimize);
		huffUtil.createHuffmanCodes(huffUtil.getTreeRoot(), "", 0);
		encodeMap = huffUtil.getEncodeMap();

		executeEncode(inFile, binFile);
	}

	/**
	 * Weight checking.
	 *
	 * @param freqWts the freq wts
	 * @param fName   the f name
	 */
	void weightChecking(String freqWts, String fName) {
		boolean weightsOk = true;
		File wtFile = null;

		if (freqWts == null || freqWts.isBlank()) {
			weightsOk = false;
		} else {
			wtFile = fio.getFileHandle(freqWts);
			if (!wtFile.exists() || !wtFile.isFile() || wtFile.length() == 0 || !wtFile.canRead()) {
				weightsOk = false;
			}
		}

		if (!weightsOk) {
			hca.issueAlert(HuffAlerts.INPUT, "Weights Warning",
					"Weights file is invalid; generating weights from input file.");
			weights = gw.readInputFileAndReturnWeights(fName);
		} else {
			weights = huffUtil.readFreqWeights(wtFile);
		}
	}

	/**
	 * Bin file encode.
	 *
	 * @param binFile the bin file
	 * @return true, if successful
	 */
	boolean binFileEncode(File binFile) {

		if (binFile.exists() && !binFile.isFile()) {
			hca.issueAlert(HuffAlerts.OUTPUT, "Output Error", "Encoded path is not a file");
			return false;
		}

		if (binFile.exists()) {
			if (!binFile.canWrite()) {
				hca.issueAlert(HuffAlerts.OUTPUT, "Output Error", "Encoded file is not writable");
				return false;
			}
			boolean ok = hca.issueAlert(HuffAlerts.CONFIRM, "Confirm Overwrite", "File already exists.");
			if (!ok)
				return false;
		}
		return true;
	}

	/**
	 * Execute encode. This function will write compressed binary file as part of
	 * part 3
	 * 
	 * This functions should: 1) get the encodeMap from HuffUtils 2) initialize
	 * binStr to "" 3) open a BufferedReader for the text file and a
	 * BufferedOutputStream for the binary file 4) for each character in the
	 * textfile: - append the huffman code to binStr; - if binStr length >= 8, write
	 * the binStr to the binary file using binUtils.writeBinString(); binStr should
	 * be set to any returned string value. 5) when the input file is exhausted,
	 * write the EOF character, padding with 0's if needed 6) close the the input
	 * and output files...
	 *
	 * @param inFile  the File object that represents the file to be compressed
	 * @param binFile the File object that represents the compressed output file
	 */
	private void executeEncode(File inFile, File binFile) {
		// TODO: write this method and any required helper methods
		encodeMap = huffUtil.getEncodeMap();
		String binStr = "";
		try (BufferedReader br = new BufferedReader(new FileReader(inFile));
				BufferedOutputStream bos = new BufferedOutputStream(new FileOutputStream(binFile))) {
			int ch;
			while ((ch = br.read()) != -1) {
				binStr += encodeMap[ch];
				if (binStr.length() >= BYTE) {
					binStr = binUtil.writeBinString(bos, binStr);
				}
			}
			binStr += encodeMap[0];
			binStr = binUtil.writeBinString(bos, binStr);
			if (!binStr.isEmpty()) {
				while (binStr.length() < BYTE)
					binStr += "0";
				binUtil.writeBinString(bos, binStr);
			}
		} catch (IOException e) {
			hca.issueAlert(HuffAlerts.OUTPUT, "Encoding Error", "IO Error during encode.");
		}
	}

	// DO NOT CODE THIS METHOD UNTIL EXPLICITLY INSTRUCTED TO DO SO!!!
	/**
	 * Decode. This function will only be addressed in part 5. It will 1) Error
	 * check the inputs - Perform error checking on the file to decode - Generate
	 * the array of frequency weights - this MUST be provided as a file - Error
	 * check the output file... Any errors will abort the conversion...
	 * 
	 * 2) set the weights in huffUtils 3) build the Huffman tree using huffUtils; 4)
	 * create the Huffman codes by traversing the trees. 5) executeDecode
	 *
	 * @param bfName   the name of the binary file to read
	 * @param ofName   the name of the text file to write...
	 * @param freqWts  the freq wts
	 * @param optimize - exclude 0-weight nodes from the tree
	 */
	void decode(String bfName, String ofName, String freqWts, boolean optimize) {
		File binFile = fio.getFileHandle(bfName);
		if (!binFile.exists() || !binFile.isFile() || binFile.length() == 0 || !binFile.canRead()) {
			hca.issueAlert(HuffAlerts.INPUT, "Input Error", "Binary input file invalid.");
			return;
		}
		File outFile = fio.getFileHandle(ofName);
		if (!binFileEncode(outFile))
			return;
		File wtFile = fio.getFileHandle(freqWts);
		if (!wtFile.exists() || !wtFile.isFile() || wtFile.length() == 0 || !wtFile.canRead()) {
			hca.issueAlert(HuffAlerts.INPUT, "Weights Error", "Weights file invalid.");
			return;
		}
		weights = huffUtil.readFreqWeights(wtFile);
		huffUtil.setWeights(weights);
		huffUtil.buildHuffmanTree(optimize);
		huffUtil.createHuffmanCodes(huffUtil.getTreeRoot(), "", 0);
		encodeMap = huffUtil.getEncodeMap();
		try {
			executeDecode(binFile, outFile);
			hca.issueAlert(HuffAlerts.DONE, "Decode Complete", "");
		} catch (IOException e) {
			hca.issueAlert(HuffAlerts.OUTPUT, "Decode Error", "IO Error during decode.");
		}
	}

	// DO NOT CODE THIS METHOD UNTIL EXPLICITLY INSTRUCTED TO DO SO!!!
	/**
	 * Execute decode. - This is part of PART 5... This function performs the decode
	 * of the binary(compressed) file. It will read each byte from the binary file
	 * and convert it to a string of 1's and 0's This will be appended to any
	 * leftover bits from prior conversions. Starting from the head of the string,
	 * decode occurs by traversing the Huffman Tree from the root until a Leaf node
	 * is reached. If a leaf node is reached, the character is written to the output
	 * file, and the corresponding # of bits is removed from the string. If the end
	 * of the bit string is reached without reaching a leaf node, the next byte is
	 * processed, and so on until the encoded EOF character is encountered. After
	 * completely decoding the file, close the input file and flushed and close the
	 * output file.
	 *
	 * @param binFile the file object for the binary input file
	 * @param outFile the file object for the binary output file
	 * @throws IOException Signals that an I/O exception has occurred.
	 */
	private void executeDecode(File binFile, File outFile) throws IOException {
		String binStr = "";
		int decodedChar;
		try (BufferedInputStream bis = new BufferedInputStream(new FileInputStream(binFile));
				BufferedOutputStream bos = new BufferedOutputStream(new FileOutputStream(outFile))) {
			int aByte;
			while ((aByte = bis.read()) != -1) {
				binStr += binUtil.convBinToStr((byte) aByte);
				while ((decodedChar = huffUtil.decodeString(binStr)) != -1) {
					if (decodedChar == 0) {
						bos.flush();
						return;
					}
					bos.write(decodedChar);
					binStr = binStr.substring(encodeMap[decodedChar].length());
				}
			}
		}
	}

}
