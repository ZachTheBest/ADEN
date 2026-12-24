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
class ExpressionEvaluatorAdvancedTest {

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
	 * Test implicit multiplication.... Validates that all combinations of
	 * implicit multiplication are identified and properly handled.
	 */
	@Test
	@Order(6)
	void test_ImplicitMult() {
		ExpressionEvaluator exprEval = new ExpressionEvaluator();
		String evalResults;
		String[] results;
		int testNum =0;
		Double drslt;
		
		System.out.println("Implicit Multiplication");

		// test #
		testNum++;
		evalResults = exprEval.evaluateExpression("(9)(7)(3)");
		results = evalResults.split("=");
		drslt = Double.parseDouble(results[1].trim());
		System.out.println("Test # "+testNum+"\nExpression Results: "+evalResults+"\nResult: "+drslt+"\n\n");
		assertEquals(189,drslt,0.00005);  

		// test #
		testNum++;
		evalResults = exprEval.evaluateExpression("(9)7+3(3)");
		results = evalResults.split("=");
		drslt = Double.parseDouble(results[1].trim());
		System.out.println("Test # "+testNum+"\nExpression Results: "+evalResults+"\nResult: "+drslt+"\n\n");
		assertEquals(72,drslt,0.00005);  

		// test #
		testNum++;
		evalResults = exprEval.evaluateExpression("(9+7)3");
		results = evalResults.split("=");
		drslt = Double.parseDouble(results[1].trim());
		System.out.println("Test # "+testNum+"\nExpression Results: "+evalResults+"\nResult: "+drslt+"\n\n");
		assertEquals(48,drslt,0.00005);  

		// test #
		testNum++;
		evalResults = exprEval.evaluateExpression("(9+7).3");
		results = evalResults.split("=");
		drslt = Double.parseDouble(results[1].trim());
		System.out.println("Test # "+testNum+"\nExpression Results: "+evalResults+"\nResult: "+drslt+"\n\n");
		assertEquals(4.8,drslt,0.00005);  

		// test #
		testNum++;
		evalResults = exprEval.evaluateExpression("9(2-7)");
		results = evalResults.split("=");
		drslt = Double.parseDouble(results[1].trim());
		System.out.println("Test # "+testNum+"\nExpression Results: "+evalResults+"\nResult: "+drslt+"\n\n");
		assertEquals(-45,drslt,0.00005);  

		// test #
		testNum++;
		evalResults = exprEval.evaluateExpression(".9(2-7)");
		results = evalResults.split("=");
		drslt = Double.parseDouble(results[1].trim());
		System.out.println("Test # "+testNum+"\nExpression Results: "+evalResults+"\nResult: "+drslt+"\n\n");
		assertEquals(-4.5,drslt,0.00005);  

		// test #
		testNum++;
		evalResults = exprEval.evaluateExpression("9+-3+4(-3*2)");
		results = evalResults.split("=");
		drslt = Double.parseDouble(results[1].trim());
		System.out.println("Test # "+testNum+"\nExpression Results: "+evalResults+"\nResult: "+drslt+"\n\n");
		assertEquals(-18,drslt,0.00005);  


	}

	/**
	 * Test negative numbers. Ensures that negative numbers are properly detected.
	 * Note that this does not detect something like "7 + - 9"; this would be expected 
	 * to be return -2.... even though you might argue that this should be an error....
	 */
	@Test
	@Order(7)
	void test_NegativeNumbers() {
		ExpressionEvaluator exprEval = new ExpressionEvaluator();
		String evalResults;
		String[] results;
		int testNum =0;
		Double drslt;
		
		System.out.println("Negative Numbers");

		// test #
		testNum++;
		evalResults = exprEval.evaluateExpression("-5");
		results = evalResults.split("=");
		results[1] = results[1].trim();
		drslt = Double.parseDouble(results[1]);
		System.out.println("Test # "+testNum+"\nExpression Results: "+evalResults+"\nResult: "+results[1]+"\n\n");
		assertEquals(-5.0, drslt, 0.00005);

		// test #
		testNum++;
		evalResults = exprEval.evaluateExpression("-.5");
		results = evalResults.split("=");
		results[1] = results[1].trim();
		drslt = Double.parseDouble(results[1]);
		System.out.println("Test # "+testNum+"\nExpression Results: "+evalResults+"\nResult: "+results[1]+"\n\n");
		assertEquals(-0.5, drslt, 0.00005);

		// test #
		testNum++;
		evalResults = exprEval.evaluateExpression("16.0+-5");
		results = evalResults.split("=");
		results[1] = results[1].trim();
		drslt = Double.parseDouble(results[1]);
		System.out.println("Test # "+testNum+"\nExpression Results: "+evalResults+"\nResult: "+results[1]+"\n\n");
		assertEquals(11.0, drslt, 0.00005);

		// test #
		testNum++;
		evalResults = exprEval.evaluateExpression("16.0--5");
		results = evalResults.split("=");
		results[1] = results[1].trim();
		drslt = Double.parseDouble(results[1]);
		System.out.println("Test # "+testNum+"\nExpression Results: "+evalResults+"\nResult: "+results[1]+"\n\n");
		assertEquals(21.0, drslt, 0.00005);

		// test #
		testNum++;
		evalResults = exprEval.evaluateExpression("16.0*-5");
		results = evalResults.split("=");
		results[1] = results[1].trim();
		drslt = Double.parseDouble(results[1]);
		System.out.println("Test # "+testNum+"\nExpression Results: "+evalResults+"\nResult: "+results[1]+"\n\n");
		assertEquals(-80.0, drslt, 0.00005);

		// test #
		testNum++;
		evalResults = exprEval.evaluateExpression("16.0/-5");
		results = evalResults.split("=");
		results[1] = results[1].trim();
		drslt = Double.parseDouble(results[1]);
		System.out.println("Test # "+testNum+"\nExpression Results: "+evalResults+"\nResult: "+results[1]+"\n\n");
		assertEquals(-3.2, drslt, 0.00005);

		// test #
		testNum++;
		evalResults = exprEval.evaluateExpression("16.0+(-5)");
		results = evalResults.split("=");
		results[1] = results[1].trim();
		drslt = Double.parseDouble(results[1]);
		System.out.println("Test # "+testNum+"\nExpression Results: "+evalResults+"\nResult: "+drslt+"\n\n");
		assertEquals(11.000, drslt,0.00005);

		// test #
		testNum++;
		evalResults = exprEval.evaluateExpression("-5(90)");
		results = evalResults.split("=");
		results[1] = results[1].trim();
		drslt = Double.parseDouble(results[1]);
		System.out.println("Test # "+testNum+"\nExpression Results: "+evalResults+"\nResult: "+results[1]+"\n\n");
		assertEquals(-450.0, drslt,0.00005);

		// test #
		testNum++;
		evalResults = exprEval.evaluateExpression("-5(-90)");
		results = evalResults.split("=");
		results[1] = results[1].trim();
		drslt = Double.parseDouble(results[1]);
		System.out.println("Test # "+testNum+"\nExpression Results: "+evalResults+"\nResult: "+results[1]+"\n\n");
		assertEquals(450.0, drslt,0.00005);

	}

	/**
	 * Test div 0 test. Checks to see that runtime divide by 0 is correctly
	 * detected.
	 */
	@Test
	@Order(8)
	void test_Div0Test() {
		ExpressionEvaluator exprEval = new ExpressionEvaluator();
		String evalResults;;
		int testNum =0;
		boolean errMatch;
		
		System.out.println("Div0 Tests");

		// test #
		testNum++;
		evalResults = exprEval.evaluateExpression("9/0");
		errMatch = evalResults.contains("Div0 Error:");
		System.out.println("Test # "+testNum+"\nExpression Results: "+evalResults+"\nResult: "+errMatch+"\n\n");
		assertTrue(errMatch);
		
		// test #
		testNum++;
		evalResults = exprEval.evaluateExpression("9/(1+30-5*6-1)");
		errMatch = evalResults.contains("Div0 Error:");
		System.out.println("Test # "+testNum+"\nExpression Results: "+evalResults+"\nResult: "+errMatch+"\n\n");
		assertTrue(errMatch);

		// test #
		testNum++;
		evalResults = exprEval.evaluateExpression("9/(1+30-5*6-1)+16/4");
		errMatch = evalResults.contains("Div0 Error:");
		System.out.println("Test # "+testNum+"\nExpression Results: "+evalResults+"\nResult: "+errMatch+"\n\n");
		assertTrue(errMatch);
		
	}
	
	/**
	 * Test implicit multiplication by -1.... 
	 */
	@Test
	@Order(9)
	void test_ImpMultNeg1Test() {
		ExpressionEvaluator exprEval = new ExpressionEvaluator();
		String evalResults;
		String[] results;
		int testNum =0;
		boolean errMatch;
		double drslt;
		
		System.out.println("Implicit Multiplication combined with negation");


		// test #
		testNum++;
		evalResults = exprEval.evaluateExpression("5+-(1-6)");
		results = evalResults.split("=");
		drslt = Double.parseDouble(results[1].trim());
		System.out.println("Test # "+testNum+"\nExpression Results: "+evalResults+"\nResult: "+drslt+"\n\n");
		assertEquals(10,drslt,0.00005);  

		// test #
		testNum++;
		evalResults = exprEval.evaluateExpression("5--(1-6)");
		results = evalResults.split("=");
		drslt = Double.parseDouble(results[1].trim());
		System.out.println("Test # "+testNum+"\nExpression Results: "+evalResults+"\nResult: "+drslt+"\n\n");
		assertEquals(0,drslt,0.00005);  

		// test #
		testNum++;
		evalResults = exprEval.evaluateExpression("5*-(1-6)");
		results = evalResults.split("=");
		drslt = Double.parseDouble(results[1].trim());
		System.out.println("Test # "+testNum+"\nExpression Results: "+evalResults+"\nResult: "+drslt+"\n\n");
		assertEquals(25,drslt,0.00005);  

		// test #
		testNum++;
		evalResults = exprEval.evaluateExpression("5/-(1-6)");
		results = evalResults.split("=");
		drslt = Double.parseDouble(results[1].trim());
		System.out.println("Test # "+testNum+"\nExpression Results: "+evalResults+"\nResult: "+drslt+"\n\n");
		assertEquals(1,drslt,0.00005);  

		// test #
		testNum++;
		evalResults = exprEval.evaluateExpression("5/-(1-6)+(100)");
		results = evalResults.split("=");
		drslt = Double.parseDouble(results[1].trim());
		System.out.println("Test # "+testNum+"\nExpression Results: "+evalResults+"\nResult: "+drslt+"\n\n");
		assertEquals(101,drslt,0.00005);  

		// test #
		testNum++;
		evalResults = exprEval.evaluateExpression("-(1-6)+(100)");
		results = evalResults.split("=");
		drslt = Double.parseDouble(results[1].trim());
		System.out.println("Test # "+testNum+"\nExpression Results: "+evalResults+"\nResult: "+drslt+"\n\n");
		assertEquals(105,drslt,0.00005);  

		// test #
		testNum++;
		evalResults = exprEval.evaluateExpression("-(1+-(10-2)+2)+(100)");
		results = evalResults.split("=");
		drslt = Double.parseDouble(results[1].trim());
		System.out.println("Test # "+testNum+"\nExpression Results: "+evalResults+"\nResult: "+drslt+"\n\n");
		assertEquals(105,drslt,0.00005);  

		// test #
		testNum++;
		evalResults = exprEval.evaluateExpression("-(1+(-(10-2)+2)+100)");
		results = evalResults.split("=");
		drslt = Double.parseDouble(results[1].trim());
		System.out.println("Test # "+testNum+"\nExpression Results: "+evalResults+"\nResult: "+drslt+"\n\n");
		assertEquals(-95,drslt,0.00005);  

		// test #
		testNum++;
		evalResults = exprEval.evaluateExpression("-(1+(-(10+-(2*-5))+2)+100)");
		results = evalResults.split("=");
		drslt = Double.parseDouble(results[1].trim());
		System.out.println("Test # "+testNum+"\nExpression Results: "+evalResults+"\nResult: "+drslt+"\n\n");
		assertEquals(-83,drslt,0.00005);  
	}
	
	@Test
	@Order(10)
	void test_advancedOpErrTests() {
		ExpressionEvaluator exprEval = new ExpressionEvaluator();
		String evalResults;;
		int testNum =0;
		boolean errMatch;
		
		System.out.println("Advanced Op Error Tests");

		// test #
		testNum++;
		evalResults = exprEval.evaluateExpression("5 + - 7");
		errMatch = evalResults.contains("Op Error:");
		System.out.println("Test # "+testNum+"\nExpression Results: "+evalResults+"\nResult: "+errMatch+"\n\n");
		assertTrue(errMatch);
		
		// test #
		testNum++;
		evalResults = exprEval.evaluateExpression("5 - - 7");
		errMatch = evalResults.contains("Op Error:");
		System.out.println("Test # "+testNum+"\nExpression Results: "+evalResults+"\nResult: "+errMatch+"\n\n");
		assertTrue(errMatch);
		
		// test #
		testNum++;
		evalResults = exprEval.evaluateExpression("5 * - 7");
		errMatch = evalResults.contains("Op Error:");
		System.out.println("Test # "+testNum+"\nExpression Results: "+evalResults+"\nResult: "+errMatch+"\n\n");
		assertTrue(errMatch);
		
		// test #
		testNum++;
		evalResults = exprEval.evaluateExpression("5 / - 7");
		errMatch = evalResults.contains("Op Error:");
		System.out.println("Test # "+testNum+"\nExpression Results: "+evalResults+"\nResult: "+errMatch+"\n\n");
		assertTrue(errMatch);
		
	}

}
