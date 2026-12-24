import java.io.BufferedOutputStream;
import java.io.IOException;

/**
 * The Class BinaryIO.
 */
public class BinaryIO {

	/**
	 * Instantiates a new binary IO.
	 */
	public BinaryIO() {
	}

	/**
	 * Converts a string of eight 1's and 0's to one byte. The caller MUST guarantee
	 * that the string of 1's and 0's is 8 bits - no more, no less.
	 *
	 * @param binStr the incoming binary string for the current character
	 * @return the int generated from the binary string
	 */
	int convStrToBin(String binStr) {
		// TODO: Write this method
		int mask = 0x80;
		int value = 0;

		for (int i = 0; i < 8; i++) {
			if (binStr.charAt(i) == '1') {
				value |= mask;
			}
			mask >>= 1;
		}

		return value;
	}

	/**
	 * Convert a byte value into a string of eight 1's and 0's (MSB to LSB).
	 *
	 * @param aByte the byte to convert
	 * @return the binary string of 1's and 0's that represents aByte
	 */
	String convBinToStr(int aByte) {
		String str = "";
		int mask = 0x80;
		aByte = aByte & 0xFF;
		while (mask != 0) {
			if ((aByte & mask) == 0) {
				str += "0";
			} else {
				str += "1";
			}
			mask >>= 1;
		}

		return str;
	}

	/**
	 * WriteBinStr - this method attempts to convert a binary string to one or more
	 * bytes, and write them to the binary file specified. Any remaining unwritten
	 * bits in the binary string are returned to the caller. Algorithm: While the
	 * binary string has *more* than 8 bits - convert the first 8 bits to a byte
	 * value - write the converted value to the file - remove the first 8 bits from
	 * the binary Str
	 * 
	 * If the binary string has 8 bits - convert the string to a byte value - write
	 * the converted value to the file - return ""; else - return the binary string
	 *
	 * @param bos    - the binary file to be created
	 * @param binStr - the binary string of 1's and 0's to be written to the file
	 * @return the string of any unwritten bits...
	 * @throws IOException Signals that an I/O exception has occurred.
	 */
	String writeBinString(BufferedOutputStream bos, String binStr) throws IOException {
		// TODO: write this method
		while (binStr.length() >= 8) {
			String first8 = binStr.substring(0, 8);
			int val = convStrToBin(first8);
			bos.write(val);
			binStr = binStr.substring(8);
		}
		return binStr;
	}

}
