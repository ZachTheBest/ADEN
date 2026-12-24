package tree;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

//import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.MethodOrderer.OrderAnnotation;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;

@TestMethodOrder(OrderAnnotation.class)
class MyBSTTest {
	MyBST<String> letters;
    String[] letterInit = {"a","b","c","d","e","A"};
	MyBST<Integer> bst;

	private void initIntegerBST() {
		bst = new MyBST<>();
		bst.insert(20);
		bst.insert(10);
		bst.insert(5);
		bst.insert(15);
		bst.insert(7);
		bst.insert(12);
		bst.insert(30);
		bst.insert(25);
		bst.insert(28);
		bst.insert(42);
		bst.insert(36);
		bst.insert(44);
	
	}

	@Test
	@Order(1)
	void BST_InsertTest() {
		int size = 0;
		System.out.println("BST: Testing Insertion");
		letters = new MyBST<>();
		System.out.println("   Testing creation of BST");
		assertNull(letters.getRoot());
		assertEquals(size,letters.getSize());
		
		// checking first insertion
		System.out.println("   Testing insert of a");
		assertTrue(letters.insert("a"));
		size++;
		assertTrue(letters.getRoot()!= null);
		assertEquals(size,letters.getSize());
		BSTNode<String> root = letters.getRoot();
		assertEquals("a",root.getData());
		assertNull(root.getLeftChild());
		assertNull(root.getRightChild());
		
		System.out.println("   Testing insert of b");
		assertTrue(letters.insert("b"));
		size++;
		assertEquals(size,letters.getSize());
		assertNull(root.getLeftChild());
		BSTNode<String> node = root.getRightChild();
		assertTrue(node != null);
		assertEquals("b",node.getData());
		
		System.out.println("   Testing insert of d");
		assertTrue(letters.insert("d"));
		size++;
		assertEquals(size,letters.getSize());
		assertNull(root.getLeftChild());
		assertNull(node.getLeftChild());
		node = node.getRightChild();
		assertEquals("d",node.getData());
		
		System.out.println("   Testing insert of c");
		assertTrue(letters.insert("c"));
		size++;
		assertEquals(size,letters.getSize());
		assertNull(root.getLeftChild());
		assertTrue(node.getLeftChild() != null);
		assertTrue(node.getRightChild() == null);
		assertEquals("c",node.getLeftChild().getData());
		
		System.out.println("   Testing insert of e");
		assertTrue(letters.insert("e"));
		size++;
		assertEquals(size,letters.getSize());
		assertNull(root.getLeftChild());
		assertTrue(node.getLeftChild() != null);
		assertTrue(node.getRightChild() != null);
		assertEquals("e",node.getRightChild().getData());
		
		System.out.println("   Testing insert of A");
		assertTrue(letters.insert("A"));
		size++;
		assertEquals(size,letters.getSize());
		assertTrue(root.getLeftChild() != null);
		assertTrue(root.getLeftChild().getLeftChild() == null);
		assertTrue(root.getLeftChild().getRightChild() == null);
		assertEquals("A",root.getLeftChild().getData());
		
		System.out.println("   Testing insert of duplicate values");
		assertFalse(letters.insert("a"));
		assertFalse(letters.insert("b"));
		assertFalse(letters.insert("c"));
		assertFalse(letters.insert("d"));
		assertFalse(letters.insert("e"));
		assertFalse(letters.insert("A"));
	}

	private void initLetters() {
		letters = new MyBST<>();
		int size = 0;
		for (String letter : letterInit) {
			letters.insert(letter);
			size++;
			assertEquals(size, letters.getSize());
		}
	}
	
	@Test
	@Order(2)
	void BST_SearchTest() {
		int size = 0;
		System.out.println("BST: Testing Search Function");
		initLetters();
		// checking first insertion
		System.out.println("   Testing for inserted values");
		assertTrue(letters.search("a"));
		assertTrue(letters.search("A"));
		assertTrue(letters.search("c"));
		assertTrue(letters.search("b"));
		assertTrue(letters.search("d"));
		assertTrue(letters.search("e"));

		System.out.println("   Testing for missing values");
		assertFalse(letters.search("B"));
		assertFalse(letters.search("1"));
		assertFalse(letters.search("C"));
		assertFalse(letters.search("q"));
		assertFalse(letters.search("Z"));
		assertFalse(letters.search("z"));

	}
	
	@Test
	@Order(3)
	void BST_InsertDupTest() {
		int size = 0;
		System.out.println("BST: Testing Insertion of Duplicate Values");
		letters = new MyBST<>();
		assertNull(letters.getRoot());
		assertEquals(size,letters.getSize());
		initLetters();
		
		
		System.out.println("   Testing insert of duplicate values");
		assertFalse(letters.insert("a"));
		assertFalse(letters.insert("b"));
		assertFalse(letters.insert("c"));
		assertFalse(letters.insert("d"));
		assertFalse(letters.insert("e"));
		assertFalse(letters.insert("A"));
		assertEquals(letterInit.length,letters.getSize());
	}
	
	@Test
	@Order(4)
//	@Disabled
	void BST_InsertNullTest() {
		int size = 0;
		System.out.println("BST: Testing Insertion of Null Values");
		letters = new MyBST<>();
		assertNull(letters.getRoot());
		assertEquals(size,letters.getSize());
		System.out.println("   Testing insert of Null values");
		assertFalse(letters.insert(null));
		assertEquals(size,letters.getSize());
		assertNull(letters.getRoot());
	}
	
	@Test
	@Order(5)
	void test_preorder() {
		initIntegerBST();
		System.out.println("\nTesting preorder traversal:");
		bst.preorder();
		String results = bst.getStrOrder();
		System.out.println("   strOrder = "+results);
		assertTrue("20,10,5,7,15,12,30,25,28,42,36,44,".equals(results));
		
	}

	@Test
	@Order(6)
	void test_inorder() {
		initIntegerBST();
		System.out.println("\nTesting inorder traversal:");
		bst.inorder();
		String results = bst.getStrOrder();
		System.out.println("   strOrder = "+results);
		assertTrue("5,7,10,12,15,20,25,28,30,36,42,44,".equals(results));
	}

	@Test
	@Order(7)
	void test_postorder() {
		initIntegerBST();
		System.out.println("\nTesting postorder traversal:");
		bst.postorder();
		String results = bst.getStrOrder();
		System.out.println("   strOrder = "+results);
		assertTrue("7,5,12,15,10,28,25,36,44,42,30,20,".equals(results));

	}
	
	@Test
	@Order(8) 
	void test_emptyPreorder() {
		bst = new MyBST<>();
		System.out.println("\nTesting preorder traversal on empty tree:");
		try {
			bst.preorder();
			String results = bst.getStrOrder();
			assertTrue("".equals(results));
		} catch (NullPointerException e) {
			System.out.println("   Preorder does not handle case where tree is empty\n");
			fail();
		}
	}

	@Test
	@Order(9) 
	void test_emptyInorder() {
		bst = new MyBST<>();
		System.out.println("\nTesting inorder traversal on empty tree:");
		try {
			bst.inorder();
			String results = bst.getStrOrder();
			assertTrue("".equals(results));
		} catch (NullPointerException e) {
			System.out.println("   Inorder does not handle case where tree is empty\n");
			fail();
		}
	}
	
	@Test
	@Order(10) 
	void test_emptyPostorder() {
		bst = new MyBST<>();
		System.out.println("\nTesting postorder traversal on empty tree:");
		try {
			bst.postorder();
			String results = bst.getStrOrder();
			assertTrue("".equals(results));
		} catch (NullPointerException e) {
			System.out.println("   Postorder does not handle case where tree is empty\n");
			fail();
		}
	}


}
