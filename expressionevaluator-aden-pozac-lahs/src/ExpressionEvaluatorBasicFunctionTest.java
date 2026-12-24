import static org.junit.jupiter.api.Assertions.assertEquals;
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
class ExpressionEvaluatorBasicFunctionTest {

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
	 * Test basic functionality using only valid expressions with integers and 
	 * compares the returned result against an expected value
	 */
	@Test
	@Order(1)
	void test_BasicFunction() {
		ExpressionEvaluator exprEval = new ExpressionEvaluator();
		String evalResults;
		String[] results;
		int testNum = 0;
		
		System.out.println("Basic Function Tests");
		
		// test #1
		testNum++;
		evalResults = exprEval.evaluateExpression("3+6*9-4");
		results = evalResults.split("=");
		results[1] = results[1].trim();
		System.out.println("Test # "+testNum+"\nExpression Results: "+evalResults+"\nResult: "+results[1]+"\n\n");
		assertTrue(results[1].equals("53.0"));
		
		// test #2 - with arbitrary spacing
		testNum++;
		evalResults = exprEval.evaluateExpression("3+ 6   * 9  -4");
		results = evalResults.split("=");
		results[1] = results[1].trim();
		System.out.println("Test # "+testNum+"\nExpression Results: "+evalResults+"\nResult: "+results[1]+"\n\n");
		assertTrue(results[1].equals("53.0"));
		
		// test #3
		testNum++;
		evalResults = exprEval.evaluateExpression("3*9*7-4");
		results = evalResults.split("=");
		results[1] = results[1].trim();
		System.out.println("Test # "+testNum+"\nExpression Results: "+evalResults+"\nResult: "+results[1]+"\n\n");
		assertTrue(results[1].equals("185.0"));
		
		// test #4
		testNum++;
		evalResults = exprEval.evaluateExpression("3*9*(7-4)");
		results = evalResults.split("=");
		results[1] = results[1].trim();
		System.out.println("Test # "+testNum+"\nExpression Results: "+evalResults+"\nResult: "+results[1]+"\n\n");
		assertTrue(results[1].equals("81.0"));
		
		// test #5
		testNum++;
		evalResults = exprEval.evaluateExpression("3*(9*7-4)");
		results = evalResults.split("=");
		results[1] = results[1].trim();
		System.out.println("Test # "+testNum+"\nExpression Results: "+evalResults+"\nResult: "+results[1]+"\n\n");
		assertTrue(results[1].equals("177.0"));
		
		// test #6
		testNum++;
		evalResults = exprEval.evaluateExpression("((6-7)*9+15/3)/4+((5*2)+7)");
		results = evalResults.split("=");
		results[1] = results[1].trim();
		System.out.println("Test # "+testNum+"\nExpression Results: "+evalResults+"\nResult: "+results[1]+"\n\n");
		assertTrue(results[1].equals("16.0"));
	
		// test #7
		testNum++;
		evalResults = exprEval.evaluateExpression("1+30-5*6-1");
		results = evalResults.split("=");
		results[1] = results[1].trim();
		System.out.println("Test # "+testNum+"\nExpression Results: "+evalResults+"\nResult: "+results[1]+"\n\n");
		assertTrue(results[1].equals("0.0"));

		testNum++;
		evalResults = exprEval.evaluateExpression("(9)");
		results = evalResults.split("=");
		results[1] = results[1].trim();
		System.out.println("Test # "+testNum+"\nExpression Results: "+evalResults+"\nResult: "+results[1]+"\n\n");
		assertTrue(results[1].equals("9.0"));


	}
	
	/**
	 * Test double test. Same concept as Basic functionality, but uses
	 * decimal values in the expression
	 */
	@Test
	@Order(2)
	void test_DoubleTest() {
		ExpressionEvaluator exprEval = new ExpressionEvaluator();
		String evalResults;
		String[] results;
		int testNum =0;
		Double drslt;
		
		System.out.println("Double Tests");

		testNum++;
		evalResults = exprEval.evaluateExpression(".3");
		results = evalResults.split("=");
		results[1] = results[1].trim();
		System.out.println("Test # "+testNum+"\nExpression Results: "+evalResults+"\nResult: "+results[1]+"\n\n");
		assertTrue(results[1].equals("0.3"));

		testNum++;
		evalResults = exprEval.evaluateExpression("49.");
		results = evalResults.split("=");
		results[1] = results[1].trim();
		System.out.println("Test # "+testNum+"\nExpression Results: "+evalResults+"\nResult: "+results[1]+"\n\n");
		assertTrue(results[1].equals("49.0"));

		// test #
		testNum++;
		evalResults = exprEval.evaluateExpression("1.0 + 30.0 -(5.0*6.0)-   1.0");
		results = evalResults.split("=");
		results[1] = results[1].trim();
		System.out.println("Test # "+testNum+"\nExpression Results: "+evalResults+"\nResult: "+results[1]+"\n\n");
		assertTrue(results[1].equals("0.0"));

		// test #
		testNum++;
		evalResults = exprEval.evaluateExpression("1.0 + 30 -(5   *6.0)-   1.0");
		results = evalResults.split("=");
		results[1] = results[1].trim();
		System.out.println("Test # "+testNum+"\nExpression Results: "+evalResults+"\nResult: "+results[1]+"\n\n");
		assertTrue(results[1].equals("0.0"));

		// test #
		testNum++;
		evalResults = exprEval.evaluateExpression("15/4.5");
		results = evalResults.split("=");
		drslt = Double.parseDouble(results[1].trim());
		System.out.println("Test # "+testNum+"\nExpression Results: "+evalResults+"\nResult: "+drslt+"\n\n");
		assertEquals(3.33333,drslt,0.00005);  

		// test #
		testNum++;
		evalResults = exprEval.evaluateExpression("15*3.14159/2");
		results = evalResults.split("=");
		drslt = Double.parseDouble(results[1].trim());
		System.out.println("Test # "+testNum+"\nExpression Results: "+evalResults+"\nResult: "+drslt+"\n\n");
		assertEquals(23.5619,drslt,0.00005);  

		// test #
		testNum++;
		evalResults = exprEval.evaluateExpression("15.*3.14159/2");
		results = evalResults.split("=");
		drslt = Double.parseDouble(results[1].trim());
		System.out.println("Test # "+testNum+"\nExpression Results: "+evalResults+"\nResult: "+drslt+"\n\n");
		assertEquals(23.5619,drslt,0.00005);  
	}

}
