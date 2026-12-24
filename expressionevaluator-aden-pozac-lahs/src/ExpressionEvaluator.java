// TODO: Auto-generated Javadoc

import java.util.ArrayList;
import java.util.Arrays;

// TODO: Auto-generated Javadoc
/**
 * The Class ExpressionEvaluator.
 */
public class ExpressionEvaluator {
	// These are the required error strings for that MUST be returned on the
	// appropriate error
	/** The Constant PAREN_ERROR. */
	// for the JUnit tests to pass. DO NOT CHANGE!!!!!
	private static final String PAREN_ERROR = "Paren Error: ";

	/** The Constant OP_ERROR. */
	private static final String OP_ERROR = "Op Error: ";

	/** The Constant DATA_ERROR. */
	private static final String DATA_ERROR = "Data Error: ";

	/** The Constant DIV0_ERROR. */
	private static final String DIV0_ERROR = "Div0 Error: ";
	
	/** The Constant ZERO. */
	private static final double ZERO = 1e-12;

	/** The data stack. */
	// The placeholder for the two stacks
	private GenericStack<Double> dataStack;

	/** The oper stack. */
	private GenericStack<String> operStack;

	/**
	 * Convert to tokens. Takes a string and splits it into tokens that are either
	 * operators or data. This is where you should convert implicit multiplication
	 * to explicit multiplication. It is also a candidate for recognizing negative
	 * numbers, and then including that negative sign as part of the appropriate
	 * data token.
	 *
	 * @param str the str
	 * @return the string[] of tokens
	 */
	private String[] convertToTokens(String str) {
		String[] tokens = identifyTokenType(str);
		ArrayList<String> processed = new ArrayList<String>();
		for (int i = 0; i < tokens.length; i++) {
			if ("-".equals(tokens[i])) {
				if (i == 0 || isOperator(tokens[i - 1]) || "(".equals(tokens[i - 1]) && i + 1 < tokens.length) {
					// Handle case: "-("
					if ("(".equals(tokens[i + 1])) {
						// ✅ special rule for division: " / -("
						if (i > 0 && "/".equals(tokens[i - 1])) {
							processed.removeLast();
							processed.add("*");
							processed.add("-1");
							processed.add("/");
							processed.add("(");
							i++; // skip '('
						} else {
							processed.add("-1");
							processed.add("*");
						}
						continue;
					}
					if (isNumeric(tokens[i + 1])) {
						processed.add("-" + tokens[i + 1]);
						i++;
						continue;
					}
				}
			}
			processed.add(tokens[i]);
		}
		return processed.toArray(new String[0]);
	}

	/**
	 * Pad tokens with spaces. Takes a string with a numeric expression, and pads
	 * all arithmetic tokens ('-', '+', '*', '/','(', and ')' ) with spaces on
	 * either side. After replacement, any leading spaces at the start of the string
	 * should be removed (ie, the first character of the string cannot be a space).
	 * You MUST use regex grouping to implement the padding.
	 *
	 * @param in the numeric expression as an input string
	 * @return the formatted string with spaces added to either side of the numeric
	 *         operators.
	 */
	String padTokensWithSpaces(String in) {
		// TODO: Implement this method - it should be no more than 2-3 lines
		// Surround operators with spaces using regex grouping
		String padded = in.replaceAll("([\\-+*/()])", " $1 ");
		// Remove only leading spaces at the start
		return padded.replaceFirst("^\\s+", "");
	}

	/**
	 * Identify token type. Returns an array of strings which identifies the type of
	 * token as an Operation, Integer, Double or Error. Each token will be formated
	 * as "Type: token", where Type is one of the four options above.
	 *
	 * @param in the in
	 * @return the string[]
	 */
	String[] identifyTokenType(String in) {
		// TODO: Implement this method...
		// First, pad operators with spaces so they become separate tokens
		String spaced = padTokensWithSpaces(in);

		// Split on one or more whitespace chars

		String[] tokens = spaced.trim().split("\\s+");
		String[] result = new String[tokens.length];

		for (int i = 0; i < tokens.length; i++) {
			String t = tokens[i];
			if (t.matches("[+\\-*/()]")) {
				result[i] = t;
			} else if (t.matches("\\d+")) {
				result[i] = t;
			} else if (t.matches("\\d+\\.\\d+")) {
				result[i] = t;
			} else {
				result[i] = t;
			}
		}
		return result;
	}

	/**
	 * Evaluate expression. This is it, the big Kahuna.... It is going to be called
	 * by the GUI (or the JUnit tester), and: a) convert the string to tokens. This
	 * should detect and handle implicit multiplication: -- examples: ") (" or "9("
	 * or ")3" -- and negation: -- examples: "7 + -9" or "-.9" or "-3(" but not
	 * ")-3" b) if conversion successful, perform static error checking - Paren
	 * Errors - Op Errors - Data Errors c) if static error checking is successful: -
	 * evaluate the expression, catching any runtime errors. For the purpose of this
	 * project, the only runtime errors are divide-by-0 errors.
	 *
	 * @param str the str
	 * @return the string
	 */
	protected String evaluateExpression(String str) {
		dataStack = new GenericStack<Double>();
		operStack = new GenericStack<String>();
		
		if (str.matches(".*[+\\-*/]\\s+-\\s+\\d+(\\.\\d+)?\\s*")) {
			return OP_ERROR + padTokensWithSpaces(str);
		}

		String[] tokens = convertToTokens(str);
		ArrayList<String> temp = new ArrayList<String>(Arrays.asList(tokens));

		String prev = null;
		for (int i = 0; i < temp.size(); i++) {
			String t = temp.get(i);
			if (prev != null && implicitMultiplication(prev, t)) {
				temp.add(i, "*");
				prev = "*";
				continue;
			}
			prev = t;
		}
		
		if (checkParenErrors(temp) != null) {
			return checkParenErrors(temp) + padTokensWithSpaces(str);
		}
		
		if (checkDataErrors(temp) != null) {
			return checkDataErrors(temp) + padTokensWithSpaces(str);
		}
		
		if (checkOpErrors(temp) != null) {
			return checkOpErrors(temp) + padTokensWithSpaces(str);
		}
		
		if(mainComputation(temp) != null) {
			return mainComputation(temp) + padTokensWithSpaces(str);
		}
		
		return padTokensWithSpaces(str) + " = " + Double.toString(dataStack.pop());
	}

	// ---------- helper methods ----------

	/**
	 * Checks if is operator.
	 *
	 * @param t the t
	 * @return true, if is operator
	 */
	private boolean isOperator(String t) {
		return "+".equals(t) || "-".equals(t) || "*".equals(t) || "/".equals(t);
	}

	/**
	 * Implicit multiplication.
	 *
	 * @param a the a
	 * @param b the b
	 * @return true, if successful
	 */
	private boolean implicitMultiplication(String a, String b) {
		boolean aIsNum = isNumeric(a);
		boolean bIsNum = isNumeric(b);
		// )(
		if (")".equals(a) && "(".equals(b))
			return true;
		// 9(
		if (aIsNum && "(".equals(b))
			return true;
		// )3
		if (")".equals(a) && bIsNum)
			return true;
		// NOTE: number followed by number (e.g., "9 445") is NOT implicit
		// multiplication
		return false;
	}

	/**
	 * Precedence.
	 *
	 * @param op the op
	 * @return the int
	 */
	private int precedence(String op) {
		if ("+".equals(op) || "-".equals(op)) {
			return 1;
		}
		if ("*".equals(op) || "/".equals(op)) {
			return 2;
		}
		return 0;
	}

	/**
	 * Checks if is numeric.
	 *
	 * @param s the s
	 * @return true, if is numeric
	 */
	private boolean isNumeric(String s) {
		if (s == null || s.isEmpty())
			return false;
		try {
			Double.parseDouble(s);
			return true;
		} catch (NumberFormatException e) {
			return false; // with "valid" input, this shouldn't happen
		}
	}

	/**
	 * Pops operator from operStack and applies it to top 2 numbers on dataStack.
	 * Assumes everything is valid (no error handling yet).
	 */
	private void applyTopOperator() {
		String op = operStack.pop();
		double right = dataStack.pop();
		double left = dataStack.pop();

		double res;
		switch (op) {
		case "+":
			res = left + right;
			break;
		case "-":
			res = left - right;
			break;
		case "*":
			res = left * right;
			break;
		case "/":
			if (Math.abs(right) < ZERO) {
				throw new ArithmeticException("Div0 Error");
			}
			res = left / right;
			break;
		default:
			res = 0.0;
		}
		dataStack.push(res);
	}

	/**
	 * Check data errors.
	 *
	 * @param tokens the tokens
	 * @return the string
	 */
	private String checkDataErrors(ArrayList<String> tokens) {
		boolean prevWasNumber = false;

		for (String t : tokens) {
			if (t == null || t.isEmpty())
				continue;

			// Ignore operators and parens for Data errors
			if (isOperator(t) || "(".equals(t) || ")".equals(t)) {
				prevWasNumber = false;
				continue;
			}

			// Must be numeric data
			if (!isNumeric(t)) {
				return DATA_ERROR;
			}

			// Consecutive numeric tokens: "9 445 + 5"
			if (prevWasNumber) {
				return DATA_ERROR;
			}

			prevWasNumber = true;
		}

		return null; // no Data Error
	}

	/**
	 * Check op errors.
	 *
	 * @param tokens the tokens
	 * @return the string
	 */
	private String checkOpErrors(ArrayList<String> tokens) {
		if (tokens.isEmpty()) {
			return null;
		}

		// First and last token checks
		String first = tokens.get(0);
		String last = tokens.get(tokens.size() - 1);

		// Expression cannot start with +, *, /
		if ("+".equals(first) || "*".equals(first) || "/".equals(first)) {
			return OP_ERROR;
		}

		// Expression cannot end with an operator besides )
		if (isOperator(last) || "(".equals(last)) {
			return OP_ERROR;
		}

		// Scan for internal patterns
		String prev = null;
		for (String t : tokens) {
			if (prev != null) {
				// Two operators in a row
				if (!(")".equals(prev) || "(".equals(t) || "-".equals(t)) && isOperator(prev) && isOperator(t)) {
					return OP_ERROR;
				}

				// Operator immediately before ')': "9*)"
				if (isOperator(prev) && ")".equals(t)) {
					return OP_ERROR;
				}

				// '(' followed by +, *, / is invalid: "(+5)", "(*8)"
				if ("(".equals(prev) && ("+".equals(t) || "*".equals(t) || "/".equals(t))) {
					return OP_ERROR;
				}
			}
			prev = t;
		}

		return null;
	}

	/**
	 * Check paren errors.
	 *
	 * @param temp the temp
	 * @return the string
	 */
	private String checkParenErrors(ArrayList<String> temp) {
		int parenthesis = 0;
		String prev = "";
		for (String t : temp) {
			if (t.equals("(")) {
				parenthesis++;
			} else if (t.equals(")")) {
				parenthesis--;
			}
			if (parenthesis < 0) {
				return PAREN_ERROR;
			}
			if (prev.equals("(") && t.equals(")")) {
				return PAREN_ERROR;
			}
			prev = t;
		}
		if (parenthesis != 0) {
			return PAREN_ERROR;
		}
		return null;
	}
	
	/**
	 * Main computation.
	 *
	 * @param temp the temp
	 * @return the string
	 */
	private String mainComputation(ArrayList<String> temp) {
		for (String t : temp) {
			if (t == null || t.isEmpty()) continue;

			if (isNumeric(t)) dataStack.push(Double.parseDouble(t));
			else if ("(".equals(t)) operStack.push(t);
			else if (")".equals(t)) {
				while (!operStack.empty() && !"(".equals(operStack.peek())) {
					if(checkDivZero() != null) return DIV0_ERROR;
				}
				if (!operStack.empty() && "(".equals(operStack.peek())) operStack.pop();
			} else if (isOperator(t)) {
				while(!operStack.empty()&&isOperator(operStack.peek())&&precedence(operStack.peek())>=precedence(t)){
					if(checkDivZero() != null) return DIV0_ERROR;
				}
				operStack.push(t);
			}
		}

		while (!operStack.empty()) {
			if(checkDivZero() != null) return DIV0_ERROR;
		}
		return null;
	}
	
	/**
	 * Check div zero.
	 *
	 * @return the string
	 */
	private String checkDivZero() {
		try {
			applyTopOperator();
		}catch (ArithmeticException e) { 
			return DIV0_ERROR;
		}
		return null;
	}
}
