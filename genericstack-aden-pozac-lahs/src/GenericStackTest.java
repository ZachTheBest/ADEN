import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.fail;

import java.util.EmptyStackException;

import org.junit.jupiter.api.MethodOrderer.OrderAnnotation;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;

/**
 * @author Zachary Po
 *
 */
@TestMethodOrder(OrderAnnotation.class)
class GenericStackTest {
	/**
	 * Tests proper behavior of empty() and size() methods when the stack actually is empty.
	 */
	@Test
	@Order(1)
	void test_EmptyStack() {
		GenericStack<String> s = new GenericStack<String>(); 
		assertTrue(s.empty());
		assertEquals(0, s.size());
		System.out.println("Testing EmptyStack PASSED");
	}
	
	/**
	 * Test that stack exceptions are appropriately thrown by peek and pop methods.
	 */
	@Test
	@Order(2)
	void test_StackExceptions() {
		GenericStack<String> s = new GenericStack<String>();
		assertThrows(EmptyStackException.class, () -> s.peek(), "peek() should throw EmptyStackException when empty");
		assertThrows(EmptyStackException.class, () -> s.pop(), "pop() should throw EmptyStackException when empty");
		System.out.println("Testing StackExceptions PASSED");
	}
	
	/**
	 * Test push and peek methods. Must actually check:
	 * a) size(), empty() behave correctly
	 * b) data is correctly stored in LIFO order.
	 */
	@Test
	void test_PushPeek() {
		GenericStack<String> s = new GenericStack<String>();
		s.push("A");
		assertFalse(s.empty());
		assertEquals(1, s.size());
		assertEquals("A", s.peek(), "Top element should be A");

		s.push("B");
		assertEquals(2, s.size());
		assertEquals("B", s.peek(), "Top element should now be B");
		assertFalse(s.empty());

		System.out.println("Testing PushPeek PASSED");
	}

	/**
	 * Test pop - tests that 
	 * a)  data is retrieved from the stack in LIFO order, and
	 * b)  that size(), empty() behave as expected.
	 */
	@Test
	void test_Pop() {
		GenericStack<String> s = new GenericStack<String>();
		s.push("A");
		s.push("B");
		s.push("C");

		assertEquals(3, s.size());
		assertEquals("C", s.pop(), "First pop should return C");
		assertEquals(2, s.size());
		assertEquals("B", s.pop(), "Next pop should return B");
		assertEquals(1, s.size());
		assertEquals("A", s.pop(), "Final pop should return A");
		assertTrue(s.empty());

		System.out.println("Testing Pop PASSED");
	}

}
