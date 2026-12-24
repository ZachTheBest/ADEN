import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.MethodOrderer.OrderAnnotation;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;

// TODO: Auto-generated Javadoc
/**
 * The Class ExpressionEvaluatorTest.
 */
@TestMethodOrder(OrderAnnotation.class)
class ExpressionEvaluatorBasicErrorTest {

	/**
	 * Sets the up before class.
	 *
	 * @throws Exception the exception
	 */
	@BeforeAll
	static void setUpBeforeClass() throws Exception {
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


	/**
	 * Test paren error test. Tests that mismatched or other parenthesis errors
	 * are correctly identified
	 */
	@Test
	@Order(3)
	void test_ParenErrorTest() {
		ExpressionEvaluator exprEval = new ExpressionEvaluator();
		String evalResults;;
		int testNum =0;
		boolean errMatch;
		
		System.out.println("Paren Error Tests");

		// test #
		testNum++;
		evalResults = exprEval.evaluateExpression("(");
		errMatch = evalResults.contains("Paren Error:");
		System.out.println("Test # "+testNum+"\nExpression Results: "+evalResults+"\nResult: "+errMatch+"\n\n");
		assertTrue(errMatch);
		
		// test #
		testNum++;
		evalResults = exprEval.evaluateExpression(")");
		errMatch = evalResults.contains("Paren Error");
		System.out.println("Test # "+testNum+"\nExpression Results: "+evalResults+"\nResult: "+errMatch+"\n\n");
		assertTrue(errMatch);

		// test #
		testNum++;
		evalResults = exprEval.evaluateExpression("(6+ (9*15)");
		errMatch = evalResults.contains("Paren Error");
		System.out.println("Test # "+testNum+"\nExpression Results: "+evalResults+"\nResult: "+errMatch+"\n\n");
		assertTrue(errMatch);

	
		// test #
		testNum++;
		evalResults = exprEval.evaluateExpression("6+ (9*15))");
		errMatch = evalResults.contains("Paren Error");
		System.out.println("Test # "+testNum+"\nExpression Results: "+evalResults+"\nResult: "+errMatch+"\n\n");
		assertTrue(errMatch);

		// test #
		testNum++;
		evalResults = exprEval.evaluateExpression("()");
		errMatch = evalResults.contains("Paren Error:");
		System.out.println("Test # "+testNum+"\nExpression Results: "+evalResults+"\nResult: "+errMatch+"\n\n");
		assertTrue(errMatch);
		
		// test #
		testNum++;
		evalResults = exprEval.evaluateExpression("(         )");
		errMatch = evalResults.contains("Paren Error:");
		System.out.println("Test # "+testNum+"\nExpression Results: "+evalResults+"\nResult: "+errMatch+"\n\n");
		assertTrue(errMatch);
		

	}

	/**
	 * Test for data error detection. Checks a variety of data errors to
	 * see if the are properly detected.
	 */
	@Test
	@Order(4)
	void test_DataErrorTest() {
		ExpressionEvaluator exprEval = new ExpressionEvaluator();
		String evalResults;;
		int testNum =0;
		boolean errMatch;
		
		System.out.println("Data Error Tests");

		// test #
		testNum++;
		evalResults = exprEval.evaluateExpression("# + 7");
		errMatch = evalResults.contains("Data Error:");
		System.out.println("Test # "+testNum+"\nExpression Results: "+evalResults+"\nResult: "+errMatch+"\n\n");
		assertTrue(errMatch);
		
		// test #
		testNum++;
		evalResults = exprEval.evaluateExpression("9 + 7q"); // change f to q ==> GUI prevents alpha characters
		errMatch = evalResults.contains("Data Error:");
		System.out.println("Test # "+testNum+"\nExpression Results: "+evalResults+"\nResult: "+errMatch+"\n\n");
		assertTrue(errMatch);
		
		// test #
		testNum++;
		evalResults = exprEval.evaluateExpression("9 * m445");
		errMatch = evalResults.contains("Data Error:");
		System.out.println("Test # "+testNum+"\nExpression Results: "+evalResults+"\nResult: "+errMatch+"\n\n");
		assertTrue(errMatch);
		
		// test #
		testNum++;
		evalResults = exprEval.evaluateExpression("9(m445)");
		errMatch = evalResults.contains("Data Error:");
		System.out.println("Test # "+testNum+"\nExpression Results: "+evalResults+"\nResult: "+errMatch+"\n\n");
		assertTrue(errMatch);
		
		// test #
		testNum++;
		evalResults = exprEval.evaluateExpression("9(4#45)");
		errMatch = evalResults.contains("Data Error:");
		System.out.println("Test # "+testNum+"\nExpression Results: "+evalResults+"\nResult: "+errMatch+"\n\n");
		assertTrue(errMatch);
		
		// test #
		testNum++;
		evalResults = exprEval.evaluateExpression("9 445 + 5");
		errMatch = evalResults.contains("Data Error:");
		System.out.println("Test # "+testNum+"\nExpression Results: "+evalResults+"\nResult: "+errMatch+"\n\n");
		assertTrue(errMatch);
				
		// test #
		testNum++;
		evalResults = exprEval.evaluateExpression("9..5");
		errMatch = evalResults.contains("Data Error:");
		System.out.println("Test # "+testNum+"\nExpression Results: "+evalResults+"\nResult: "+errMatch+"\n\n");
		assertTrue(errMatch);
	}
	
	/**
	 * Test operator errors. Tests a variety of incorrect operators and ensures
	 * that they are properly detected.
	 */
	@Test
	@Order(5)
	void test_OpErrorTest() {
		ExpressionEvaluator exprEval = new ExpressionEvaluator();
		String evalResults;;
		int testNum =0;
		boolean errMatch;
		
		System.out.println("Op Error Tests");

		// test #
		testNum++;
		evalResults = exprEval.evaluateExpression("+ 8");
		errMatch = evalResults.contains("Op Error:");
		System.out.println("Test # "+testNum+"\nExpression Results: "+evalResults+"\nResult: "+errMatch+"\n\n");
		assertTrue(errMatch);
		
		// test #
		testNum++;
		evalResults = exprEval.evaluateExpression("* 8");
		errMatch = evalResults.contains("Op Error:");
		System.out.println("Test # "+testNum+"\nExpression Results: "+evalResults+"\nResult: "+errMatch+"\n\n");
		assertTrue(errMatch);
		
		// test #
		testNum++;
		evalResults = exprEval.evaluateExpression("/ 8");
		errMatch = evalResults.contains("Op Error:");
		System.out.println("Test # "+testNum+"\nExpression Results: "+evalResults+"\nResult: "+errMatch+"\n\n");
		assertTrue(errMatch);
		
		// test #
		testNum++;
		evalResults = exprEval.evaluateExpression("* 8");
		errMatch = evalResults.contains("Op Error:");
		System.out.println("Test # "+testNum+"\nExpression Results: "+evalResults+"\nResult: "+errMatch+"\n\n");
		assertTrue(errMatch);
		
		// test #
		testNum++;
		evalResults = exprEval.evaluateExpression("19 *");
		errMatch = evalResults.contains("Op Error:");
		System.out.println("Test # "+testNum+"\nExpression Results: "+evalResults+"\nResult: "+errMatch+"\n\n");
		assertTrue(errMatch);
		
		// test #
		testNum++;
		evalResults = exprEval.evaluateExpression("19 /");
		errMatch = evalResults.contains("Op Error:");
		System.out.println("Test # "+testNum+"\nExpression Results: "+evalResults+"\nResult: "+errMatch+"\n\n");
		assertTrue(errMatch);
		
		// test #
		testNum++;
		evalResults = exprEval.evaluateExpression("19 +");
		errMatch = evalResults.contains("Op Error:");
		System.out.println("Test # "+testNum+"\nExpression Results: "+evalResults+"\nResult: "+errMatch+"\n\n");
		assertTrue(errMatch);
		
		// test #
		testNum++;
		evalResults = exprEval.evaluateExpression("19 + + 8");
		errMatch = evalResults.contains("Op Error:");
		System.out.println("Test # "+testNum+"\nExpression Results: "+evalResults+"\nResult: "+errMatch+"\n\n");
		assertTrue(errMatch);
		
		// test #
		testNum++;
		evalResults = exprEval.evaluateExpression("19 + * 8");
		errMatch = evalResults.contains("Op Error:");
		System.out.println("Test # "+testNum+"\nExpression Results: "+evalResults+"\nResult: "+errMatch+"\n\n");
		assertTrue(errMatch);
		
		// test #
		testNum++;
		evalResults = exprEval.evaluateExpression("19 - - - 8");
		errMatch = evalResults.contains("Op Error:");
		System.out.println("Test # "+testNum+"\nExpression Results: "+evalResults+"\nResult: "+errMatch+"\n\n");
		assertTrue(errMatch);
		
		// test #
		testNum++;
		evalResults = exprEval.evaluateExpression("19 - - + 8");
		errMatch = evalResults.contains("Op Error:");
		System.out.println("Test # "+testNum+"\nExpression Results: "+evalResults+"\nResult: "+errMatch+"\n\n");
		assertTrue(errMatch);
		
		// test #
		testNum++;
		evalResults = exprEval.evaluateExpression("(9*)*(7*)*(3*)");
		errMatch = evalResults.contains("Op Error:");
		System.out.println("Test # "+testNum+"\nExpression Results: "+evalResults+"\nResult: "+errMatch+"\n\n");
		assertTrue(errMatch);

		// test #
		testNum++;
		evalResults = exprEval.evaluateExpression("(+5)*7");
		errMatch = evalResults.contains("Op Error:");
		System.out.println("Test # "+testNum+"\nExpression Results: "+evalResults+"\nResult: "+errMatch+"\n\n");
		assertTrue(errMatch);

	}
	
}