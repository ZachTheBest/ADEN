// TODO: Auto-generated Javadoc
/**
* The Class IntegerConverter. This class provides static methods for converting
* integer, binary and hex strings to specified numeric primitives (int, byte)
*/
public class IntegerConvert {
	/**
	 * Instantiates a new integer converter.
	 */
	public IntegerConvert() {
		// TODO Auto-generated constructor stub
	}
	
	/**
	 * Convert string of decimal numbers to an int.
	 *
	 * @param in the String to convert
	 * @return the converted value of the string represented as an int
	 * @throws NumberFormatException the number format exception
	 */
	public static int parseInt(String in) throws NumberFormatException {
		if(in.length() == 0) throw new NumberFormatException("Invalid number. Empty string.");
		int value = 0;
		boolean neg = false;
		int i = 0;
		if(in.charAt(0) == '-') {
			neg = true;
			i++;
		}
		else if(in.charAt(0) == '+') i++;
		else if(in.charAt(0) < '0' || in.charAt(0) > '9') throw new NumberFormatException("Invalid Integer");
		boolean hasDigit = false;
		for(; i < in.length(); i++) {
			char c = in.charAt(i);
			if(c == '_') {
				continue;
			}
			else if(c >= '0' && c <= '9') {
				hasDigit = true;
				if ((value > (Integer.MAX_VALUE - (c - '0')) / 10 && neg == false) || 
						(value > -((Integer.MIN_VALUE + (c - '0')) / 10) && neg)) {
	                throw new NumberFormatException("Integer value out of range");
	            }
				value = value * 10 + (c - '0');
			}
			else {
				throw new NumberFormatException("Invalid number format. Try Again.");
			}
		}
		if(!hasDigit) {
			throw new NumberFormatException("Invalid number. Try Again.");
		}
		return neg ? -value : value;
	}
	/**
	 * Converts string of decimal numbers to a byte.
	 *
	 * @param in the String to convert
	 * @return the byte
	 * @throws NumberFormatException the number format exception
	 */
	public static byte parseByte(String in) throws NumberFormatException {
		int val = parseInt(in);
		if(val > Byte.MAX_VALUE || val < Byte.MIN_VALUE) {
			throw new NumberFormatException("Byte is out of range");
		}
		return (byte) val;
	}
	
	/**Parses an unsigned binary string and returns the equivalent either integer value(signed)
	 * Additional method I created
	 * 
	 * @param in   the input binary string. Should have a leading "0b" 
	 * @param maxBit  the maximum bits of that primitive type
	 * @return  the integer value of the converted string
	 * @throws NumberFormatException the number format exception
	 */
	private static int parseBinStr(String in, int maxBit) throws NumberFormatException {
		if(in == null || in.length() < 3 || !in.startsWith("0b")) {
			throw new NumberFormatException("Invalid binary string.");
		}
		int value = 0;
		int digitCount = 0;
		for (int i = 2; i < in.length(); i++) {
			char c = in.charAt(i);
			if(c == '_') continue;
			else if(c == '0' || c == '1') {
				digitCount++;
				if (digitCount > maxBit) {
                   throw new NumberFormatException("Binary integer out of range");
                }
				value = value * 2 + (c - '0');
			} else {
	            throw new NumberFormatException("Invalid binary digit.");
	        }
		}
		if(digitCount == 0) {
	        throw new NumberFormatException("Invalid binary number. No digits found.");
	    }
		return value;
	}
	
	final static int INT_NUM_BITS = 32;
	/**
	 * Parses an unsigned binary string and returns the equivalent integer value (signed)
	 *
	 * @param in   the input binary string. Should have a leading "0b"
	 * @return  the integer value of the converted string
	 * @throws NumberFormatException the number format exception
	 */
	public static int parseBinStrToInt(String in) throws NumberFormatException {
		return parseBinStr(in, INT_NUM_BITS);
	}
	
	final static int BYTE_NUM_BITS = 8;
	/**
	 * Parses an unsigned binary string and returns the equivalent byte value (signed)
	 *
	 * @param in  the input binary string. Should have a leading "0b"
	 * @return the byte value of the converted string
	 * @throws NumberFormatException the number format exception
	 */
	public static byte parseBinStrToByte(String in) throws NumberFormatException {
		return (byte) parseBinStr(in, BYTE_NUM_BITS);
	}
	
	/**
	 * Parses an unsigned hex string and returns the equivalent integer value (signed).
	 *
	 * @param in  the input hex string. Should have a leading "0x"
	 * @return the integer value of the converted string
	 * @throws NumberFormatException the number format exception
	 */
	public static int parseHexStrToInt(String in) throws NumberFormatException {
		return 0;
	}
	
	/**
	 * Parses an unsigned hex string and returns the equivalent byte value (signed).
	 *
	 * @param in  the input hex string. Should have a leading "0x"
	 * @return the byte value of the converted string
	 * @throws NumberFormatException the number format exception
	 */
	public static byte parseHexStrToByte(String in) throws NumberFormatException {
		return 0;
	}
	
	public static String[] nib2BinStr = {"0000","0001","0010","0011","0100","0101","0110","0111", "1000","1001","1010",
			"1011", "1100","1101","1110","1111"}; //String array for all binary nibbles
	/**
	 * Returns the equivalent unsigned binary string (32 bits)
	 *
	 * @param in the integer to convert
	 * @return the equivalent binary string representation (32 bits)
	 */
	public static String intToBinaryString(int in) {
		int a = in;
		String b = "";
		for(int i = 0; i < 4; i++) {
			b = byteToBinaryString((byte)a) + b;
			a = (a >> 8);
		}
		
		return(b);
	}
	
	/**
	 * Returns the equivalent unsigned binary string (8 bits)
	 *
	 * @param in the byte to convert
	 * @return the equivalent binary string representation (8 bits)
	 */
	public static String byteToBinaryString(byte in) {
		int a = in & 0xFF;
		
		return( nib2BinStr[(a >> 4) & 0x0F] + nib2BinStr[a & 0x0F]);
	}
	
	public static String[] nib2HexStr = {
	        "0","1","2","3","4","5","6","7",
	        "8","9","a","b","c","d","e","f"
	    }; //String array for all hex nibbles
	
	/**
	 * Returns the equivalent unsigned hex string (8 hex chars)
	 *
	 * @param in the integer to convert
	 * @return the equivalent hex string representation (8 hex chars)
	 */
	public static String intToHexString(int in) {
		String b = "";
	    for (int i = 0; i < 4; i++) {
	        int byteVal = (in >> (i * 8)) & 0xFF;  // isolate each byte
	        b = byteToHexString((byte) byteVal) + b;
	    }
	    return b;
	}
	
	/**
	 * Returns the equivalent unsigned hex string (2 hex chars)
	 *
	 * @param in the integer to convert
	 * @return the equivalent hex string representation (2 hex chars)
	 */
	public static String byteToHexString(byte in) {
		int a = in & 0xFF;
		return(nib2HexStr[(a >> 4) & 0x0F] + nib2HexStr[a & 0x0F]);
	}
	
	/**
	 * The main method.
	 *
	 * @param args the arguments
	 */
	public static void main(String[] args) {
		// TODO Auto-generated method stub
		// You should write basic testing of each of your methods here.
		// I will provide a more comprehensive testing using JUnit.
		
		// ===== Testing parseInt =====
	    System.out.println("parseInt(\"123\") = " + parseInt("123"));   // expected 123
	    System.out.println("parseInt(\"-456\") = " + parseInt("-456")); // expected -456
	    System.out.println("parseInt(\"+789\") = " + parseInt("+789")); // expected 789
	    System.out.println("parseInt(\"1_000\") = " + parseInt("1_000")); // expected 1000
	    // ===== Testing parseByte =====
	    System.out.println("parseByte(\"127\") = " + parseByte("127"));   // expected 127
	    System.out.println("parseByte(\"-128\") = " + parseByte("-128")); // expected -128
	    // ===== Testing parseBinStrToInt =====
	    System.out.println("parseBinStrToInt(\"0b1010\") = " + parseBinStrToInt("0b1010")); // expected 10
	    System.out.println("parseBinStrToInt(\"0b1111_0000\") = " + parseBinStrToInt("0b1111_0000")); // expected 240
	    // ===== Testing parseBinStrToByte =====
	    System.out.println("parseBinStrToByte(\"0b00001010\") = " + parseBinStrToByte("0b00001010")); // expected 10
	    System.out.println("parseBinStrToByte(\"0b11111111\") = " + parseBinStrToByte("0b11111111")); // expected -1 (because signed byte)
	   
	    // ===== Testing intToBinaryString =====
	    System.out.println("intToBinaryString(42) = " + intToBinaryString(42)); // expected 00000000000000000000000000101010
	    System.out.println("intToBinaryString(255) = " + intToBinaryString(255)); // expected 00000000000000000000000011111111
	    // ===== Testing byteToBinaryString =====
	    System.out.println("byteToBinaryString((byte)42) = " + byteToBinaryString((byte)42));   // expected 00101010
	    System.out.println("byteToBinaryString((byte)15) = " + byteToBinaryString((byte)15));   // expected 00001111
	    // ===== Testing intToHexString =====
	    System.out.println("intToHexString(255) = " + intToHexString(255));   // expected 000000ff
	    System.out.println("intToHexString(305419896) = " + intToHexString(305419896)); // expected 12345678
	    // ===== Testing byteToHexString =====
	    System.out.println("byteToHexString((byte)255) = " + byteToHexString((byte)255)); // expected ff
	    System.out.println("byteToHexString((byte)16) = " + byteToHexString((byte)16));   // expected 10
	    
	    // ================== Edge Cases for parseInt ==================
	    System.out.println("=== Edge Cases: parseInt ===");
	    try { parseInt(""); System.out.println("FAIL"); } catch (NumberFormatException e) { System.out.println("PASS"); }
	    try { parseInt("+"); System.out.println("FAIL"); } catch (NumberFormatException e) { System.out.println("PASS"); }
	    try { parseInt("-"); System.out.println("FAIL"); } catch (NumberFormatException e) { System.out.println("PASS"); }
	    try { parseInt("12a3"); System.out.println("FAIL"); } catch (NumberFormatException e) { System.out.println("PASS"); }
	    try { parseInt("2147483648"); System.out.println("FAIL"); } catch (NumberFormatException e) { System.out.println("PASS"); }
	    try { parseInt("-2147483649"); System.out.println("FAIL"); } catch (NumberFormatException e) { System.out.println("PASS"); }
	    if (parseInt("0000000000") == 0) System.out.println("PASS"); else System.out.println("FAIL");
	    if (parseInt("1_2_3") == 123) System.out.println("PASS"); else System.out.println("FAIL");
	    try { parseInt("_123"); System.out.println("FAIL"); } catch (NumberFormatException e) { System.out.println("PASS"); }

	    // ================== Edge Cases for parseByte ==================
	    System.out.println("\n=== Edge Cases: parseByte ===");
	    try { parseByte("128"); System.out.println("FAIL"); } catch (NumberFormatException e) { System.out.println("PASS"); }
	    try { parseByte("-129"); System.out.println("FAIL"); } catch (NumberFormatException e) { System.out.println("PASS"); }
	    if (parseByte("+127") == (byte)127) System.out.println("PASS"); else System.out.println("FAIL");
	    try { parseByte("12a"); System.out.println("FAIL"); } catch (NumberFormatException e) { System.out.println("PASS"); }

	    // ================== Edge Cases for parseBinStrToInt ==================
	    System.out.println("\n=== Edge Cases: parseBinStrToInt ===");
	    try { parseBinStrToInt("1010"); System.out.println("FAIL"); } catch (NumberFormatException e) { System.out.println("PASS"); }
	    try { parseBinStrToInt("0b"); System.out.println("FAIL"); } catch (NumberFormatException e) { System.out.println("PASS"); }
	    try { parseBinStrToInt("0b2"); System.out.println("FAIL"); } catch (NumberFormatException e) { System.out.println("PASS"); }
	    try { parseBinStrToInt("0b111111111111111111111111111111111111"); System.out.println("FAIL"); } catch (NumberFormatException e) { System.out.println("PASS"); }
	    if (parseBinStrToInt("0b0000") == 0) System.out.println("PASS"); else System.out.println("FAIL");
	    if (parseBinStrToInt("0b1_0_1_0") == 10) System.out.println("PASS"); else System.out.println("FAIL");

	    // ================== Edge Cases for parseBinStrToByte ==================
	    System.out.println("\n=== Edge Cases: parseBinStrToByte ===");
	    try { parseBinStrToByte("0b111111111"); System.out.println("FAIL"); } catch (NumberFormatException e) { System.out.println("PASS"); }
	    if (parseBinStrToByte("0b00000000") == (byte)0) System.out.println("PASS"); else System.out.println("FAIL");
	    if (parseBinStrToByte("0b11111111") == (byte)-1) System.out.println("PASS"); else System.out.println("FAIL");
	    try { parseBinStrToByte("0b"); System.out.println("FAIL"); } catch (NumberFormatException e) { System.out.println("PASS"); }

	    // ================== Edge Cases for intToBinaryString ==================
	    System.out.println("\n=== Edge Cases: intToBinaryString ===");
	    if (intToBinaryString(0).equals("00000000000000000000000000000000")) System.out.println("PASS"); else System.out.println("FAIL");
	    if (intToBinaryString(-1).equals("11111111111111111111111111111111")) System.out.println("PASS"); else System.out.println("FAIL");
	    if (intToBinaryString(Integer.MAX_VALUE).equals("01111111111111111111111111111111")) System.out.println("PASS"); else System.out.println("FAIL");
	    if (intToBinaryString(Integer.MIN_VALUE).equals("10000000000000000000000000000000")) System.out.println("PASS"); else System.out.println("FAIL");

	    // ================== Edge Cases for byteToBinaryString ==================
	    System.out.println("\n=== Edge Cases: byteToBinaryString ===");
	    if (byteToBinaryString((byte)0).equals("00000000")) System.out.println("PASS"); else System.out.println("FAIL");
	    if (byteToBinaryString((byte)-1).equals("11111111")) System.out.println("PASS"); else System.out.println("FAIL");
	    if (byteToBinaryString(Byte.MAX_VALUE).equals("01111111")) System.out.println("PASS"); else System.out.println("FAIL");
	    if (byteToBinaryString(Byte.MIN_VALUE).equals("10000000")) System.out.println("PASS"); else System.out.println("FAIL");

	    // ================== Edge Cases for intToHexString ==================
	    System.out.println("\n=== Edge Cases: intToHexString ===");
	    if (intToHexString(0).equals("00000000")) System.out.println("PASS"); else System.out.println("FAIL");
	    if (intToHexString(-1).equals("ffffffff")) System.out.println("PASS"); else System.out.println("FAIL");
	    if (intToHexString(Integer.MAX_VALUE).equals("7fffffff")) System.out.println("PASS"); else System.out.println("FAIL");
	    if (intToHexString(Integer.MIN_VALUE).equals("80000000")) System.out.println("PASS"); else System.out.println("FAIL");

	    // ================== Edge Cases for byteToHexString ==================
	    System.out.println("\n=== Edge Cases: byteToHexString ===");
	    if (byteToHexString((byte)0).equals("00")) System.out.println("PASS"); else System.out.println("FAIL");
	    if (byteToHexString((byte)-1).equals("ff")) System.out.println("PASS"); else System.out.println("FAIL");
	    if (byteToHexString(Byte.MAX_VALUE).equals("7f")) System.out.println("PASS"); else System.out.println("FAIL");
	    if (byteToHexString(Byte.MIN_VALUE).equals("80")) System.out.println("PASS"); else System.out.println("FAIL");
	}
}