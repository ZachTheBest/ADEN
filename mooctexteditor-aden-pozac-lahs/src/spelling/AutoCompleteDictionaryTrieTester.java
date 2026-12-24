/**
 * 
 */
package spelling;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.MethodOrderer.OrderAnnotation;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;


/**
 * @author UC San Diego MOOC team
 *
 */

@TestMethodOrder(OrderAnnotation.class)
public class AutoCompleteDictionaryTrieTester {

	private String dictFile = "data/words.small.txt";

	AutoCompleteDictionaryTrie emptyDict;
	AutoCompleteDictionaryTrie smallDict;
	AutoCompleteDictionaryTrie largeDict;
	String[] addWordsArray = new String[] {"dog","downhill","downhiller","doge","dogg","dawg","dage","doggo","doggie",
		                             "doggos","doggoes","doggies","test","tester","testing","tested","testin",
		                             "teston","testone","testine","testell","testcase","testbase","testcases"};
        
        /**
	 * @throws java.lang.Exception
	 */
	@BeforeEach
	public void setUp() throws Exception {
		emptyDict = new AutoCompleteDictionaryTrie();
		smallDict = new AutoCompleteDictionaryTrie();
		largeDict = new AutoCompleteDictionaryTrie();

		smallDict.addWord("Hello");
		smallDict.addWord("HElLo");
		smallDict.addWord("help");
		smallDict.addWord("he");
		smallDict.addWord("hem");
		smallDict.addWord("hot");
		smallDict.addWord("hey");
		smallDict.addWord("a");
		smallDict.addWord("subsequent");

		DictionaryLoader.loadDictionary(largeDict, dictFile);
	}

	/**
	 * Test if the size method is working correctly.
	 */
	@Test
	@Order(2)
	public void testSize() {
		assertEquals(0, emptyDict.size(), "Testing size for empty dict");
		assertEquals(8, smallDict.size(), "Testing size for small dict");
		assertEquals(4438, largeDict.size(), "Testing size for large dict");
	}

	/** Test the isWord method */
	@Test
	@Order(3)
	public void testIsWord() {
		assertEquals(false, emptyDict.isWord("Hello"), "Testing isWord on empty: Hello");
		assertEquals(true, smallDict.isWord("Hello"), "Testing isWord on small: Hello");
		assertEquals(true, largeDict.isWord("Hello"), "Testing isWord on large: Hello");

		assertEquals(true, smallDict.isWord("hello"), "Testing isWord on small: hello");
		assertEquals(true, largeDict.isWord("hello"), "Testing isWord on large: hello");

		assertEquals(false, smallDict.isWord("hellow"), "Testing isWord on small: hellow");
		assertEquals(false, largeDict.isWord("hellow"), "Testing isWord on large: hellow");

		assertEquals(false, emptyDict.isWord(""), "Testing isWord on empty: empty string");
		assertEquals(false, smallDict.isWord(""), "Testing isWord on small: empty string");
		assertEquals(false, largeDict.isWord(""), "Testing isWord on large: empty string");

		assertEquals(false, smallDict.isWord("no"), "Testing isWord on small: no");
		assertEquals(true, largeDict.isWord("no"), "Testing isWord on large: no");

		assertEquals(true, smallDict.isWord("subsequent"), "Testing isWord on small: subsequent");
		assertEquals(true, largeDict.isWord("subsequent"), "Testing isWord on large: subsequent");

	}

	/** Test the addWord method */
	@Test
	@Order(1)
	public void testAddWord() {
		assertEquals(false, emptyDict.isWord("hellow"), "Asserting hellow is not in empty dict");
		assertEquals(false, smallDict.isWord("hellow"), "Asserting hellow is not in small dict");
		assertEquals(false, largeDict.isWord("hellow"), "Asserting hellow is not in large dict");

		emptyDict.addWord("hellow");
		smallDict.addWord("hellow");
		largeDict.addWord("hellow");

		assertEquals(true, emptyDict.isWord("hellow"), "Asserting hellow is in empty dict");
		assertEquals(true, smallDict.isWord("hellow"), "Asserting hellow is in small dict");
		assertEquals(true, largeDict.isWord("hellow"), "Asserting hellow is in large dict");

		assertEquals(false, emptyDict.isWord("xyzabc"), "Asserting xyzabc is not in empty dict");
		assertEquals(false, smallDict.isWord("xyzabc"), "Asserting xyzabc is not in small dict");
		assertEquals(false, largeDict.isWord("xyzabc"), "Asserting xyzabc is in large dict");

		emptyDict.addWord("XYZAbC");
		smallDict.addWord("XYZAbC");
		largeDict.addWord("XYZAbC");

		assertEquals(true, emptyDict.isWord("xyzabc"), "Asserting xyzabc is in empty dict");
		assertEquals(true, smallDict.isWord("xyzabc"), "Asserting xyzabc is in small dict");
		assertEquals(true, largeDict.isWord("xyzabc"), "Asserting xyzabc is large dict");

		assertEquals(false, emptyDict.isWord(""), "Testing isWord on empty: empty string");
		assertEquals(false, smallDict.isWord(""), "Testing isWord on small: empty string");
		assertEquals(false, largeDict.isWord(""), "Testing isWord on large: empty string");

		assertEquals(false, smallDict.isWord("no"), "Testing isWord on small: no");
		assertEquals(true, largeDict.isWord("no"), "Testing isWord on large: no");

		assertEquals(true, smallDict.isWord("subsequent"), "Testing isWord on small: subsequent");
		assertEquals(true, largeDict.isWord("subsequent"), "Testing isWord on large: subsequent");
	}

	@Test
	@Order(5)
	public void testAddWordsGrader() {
		AutoCompleteDictionaryTrie ac = new AutoCompleteDictionaryTrie();
		int size = 0;
		assertEquals(size, ac.size());
		System.out.println("//TESTING ADDING WORDS (addWord, insert)//");
		System.out.println("Test #1: Adding first word to dictionary...");
		boolean result = ac.addWord(addWordsArray[size]);
		System.out.println("addWord returned " + result);
		assertTrue(result);
		assertEquals(++size, ac.size());
		System.out.println("Test #2: Adding two more words and testing size...");
		result = ac.addWord(addWordsArray[size]);
		assertTrue(result);
		assertEquals(++size,ac.size());
		result = ac.addWord(addWordsArray[size]);
		assertTrue(result);
		assertEquals(++size,ac.size());
		
		System.out.println("Test #3: Adding more words and testing size...");
		for (;size < addWordsArray.length;) {
			result = ac.addWord(addWordsArray[size]);
			assertTrue(result);
			System.out.println("Dict size is "+ac.size());	
			assertEquals(++size,ac.size());			
		}	
		
		System.out.println("Test #4: Adding duplicate word...");
		result = ac.addWord(addWordsArray[0]);
		assertFalse(result);
		System.out.println("Test #5: Checking size after trying to add duplicate word...");	
		assertEquals(size,ac.size());
		System.out.println("Dict size is "+ac.size());	
	}
	
	@Test
	@Order(6)
	public void testWordsInOutGrader() {
		AutoCompleteDictionaryTrie ac = new AutoCompleteDictionaryTrie();
		for (String word : addWordsArray) {
			assertTrue(ac.addWord(word));
		}
		int size = ac.size();
		assertEquals(addWordsArray.length, size);
		System.out.println("\n\n\n//TESTING FOR WORDS IN/OUT OF DICTIONARY (isWord)//");
		System.out.println("Test #6: Checking empty string...");
		boolean result = ac.isWord("");
		assertFalse(result);
		System.out.println("Empty string in dictionary: " + result);
		System.out.println("Test #7: Checking for word in dictionary...");
		result = ac.isWord("doggoes");
		assertTrue(result);
		System.out.println("'doggoes' in dictionary: " + result);
		System.out.println("Test #8: Testing word only missing last letter...");
		result = ac.isWord("downhil");
		assertFalse(result);
		System.out.println("'downhil' in dictionary: " + result);
		System.out.println("Test #9: Testing word with extra letter...");
		result = ac.isWord("downhille");
		assertFalse(result);
		System.out.println("'downhille' in dictionary: " + result);
		System.out.println("Test #10: Testing for more words in dictionary...");
		result = ac.isWord("test");
		assertTrue(result);
		System.out.println("'test' in dictionary: " + result);
		result = ac.isWord("testcases");
		assertTrue(result);
		System.out.println("'testcases' in dictionary: " + result);
		System.out.println("Test #11: Testing word with capital letters...");
		result = ac.isWord("TeSt");
		assertTrue(result);
		System.out.println("'TeSt' in dictionary: " + result);
	}

	@Test
	@Order(4)
	public void testPredictCompletions() {
		List<String> completions;
		completions = smallDict.predictCompletions("", 0);
		assertEquals(0, completions.size());

		completions = smallDict.predictCompletions("", 4);
		assertEquals(4, completions.size());
		assertTrue(completions.contains("a"));
		assertTrue(completions.contains("he"));
		boolean twoOfThree = completions.contains("hey") && completions.contains("hot")
				|| completions.contains("hey") && completions.contains("hem")
				|| completions.contains("hot") && completions.contains("hem");
		assertTrue(twoOfThree);

		completions = smallDict.predictCompletions("he", 2);
		boolean allIn = completions.contains("he") && (completions.contains("hem") || completions.contains("hey"));
		assertEquals(2, completions.size());
		assertTrue(allIn);

		completions = smallDict.predictCompletions("hel", 10);
		assertEquals(2, completions.size());
		allIn = completions.contains("hello") && completions.contains("help");
		assertTrue(allIn);

		completions = smallDict.predictCompletions("x", 5);
		assertEquals(0, completions.size());
	}
	
	@Test
	@Order(7)
	public void testPredictionsGrader() {
		AutoCompleteDictionaryTrie ac = new AutoCompleteDictionaryTrie();
		for (String word : addWordsArray) {
			assertTrue(ac.addWord(word));
		}
		System.out.println("\n\n\n//TESTING AUTO COMPLETE FUNCTIONALITY (predictCompletions)//");
		System.out.println("Test #12: 3 completions for 'dog' requested");
		String[] expectWords = new String[] {"dog","doge","dogg"};
		List<String> completions = ac.predictCompletions("dog",3);
		boolean result;
		boolean expResult = true;
		for (String word :expectWords) {
			result = completions.contains(word);
			System.out.println("Checking that completions contains '"+word+"': "+result);
			expResult = expResult && result;
		}
		System.out.println("Word check "+((expResult)?"PASSED":"FAILED"));
		assertTrue(expResult);

		System.out.println("Test #13: Testing size of list....");
		System.out.println("3 completions requested for 'dog', 3 expected...");
		System.out.println("predictCompletions found "+completions.size()+" words");
		assertEquals(3,completions.size());

		System.out.println("Test #14: 6 completions for 'soup' requested");
		completions = ac.predictCompletions("soup",6);
		System.out.println("6 completions requested for 'soup', 0 expected...");
		System.out.println("predictCompletions found "+completions.size()+" words");
		assertEquals(0,completions.size());

		System.out.println("Test #15: 10 completions for 'dogg' requested");
		completions = ac.predictCompletions("dogg",10);
		System.out.println("10 completions requested for 'dogg', 6 expected...");
		System.out.println("predictCompletions found "+completions.size()+" words");
		assertEquals(6,completions.size());

		System.out.println("Test #16: Testing for correctness of 6 words");
		expectWords = new String[] {"dogg","doggo","doggie","doggos","doggies","doggoes"};
		expResult = true;
		for (String word :expectWords) {
			result = completions.contains(word);
			System.out.println("Checking that completions contains '"+word+"': "+result);
			expResult = expResult && result;
		}
		System.out.println("Word check "+((expResult)?"PASSED":"FAILED"));
		assertTrue(expResult);
		System.out.println("Test #17: 7 completions for 'test' requested");
		System.out.println("7 completions requested for 'test', 7 expected...");
		completions = ac.predictCompletions("test",7);
		System.out.println("predictCompletions found "+completions.size()+" words");
		assertEquals(7,completions.size());

		System.out.println("Test #18: Testing that list is sorted from shortest to longest...");
		int priorLen = 0;
		boolean inOrder = true;
		for (String word : completions) {
			int wordLen = word.length();
			System.out.println("Word: "+word+"   Length: "+wordLen);
			if (wordLen < priorLen)
				inOrder = false;
			if (wordLen > priorLen)
				priorLen = wordLen;
		}
		System.out.println("Word length check "+((inOrder)?"PASSED":"FAILED"));
		
		expectWords = new String[] {"test","tester","tested","testin","teston"};
		System.out.println("Test #19: Testing that list contains the correct shorter words...");
		expResult = true;
		for (String word :expectWords) {
			result = completions.contains(word);
			System.out.println("Checking that completions contains '"+word+"': "+result);
			expResult = expResult && result;
		}
		System.out.println("Word check "+((expResult)?"PASSED":"FAILED"));
		assertTrue(expResult);

		expectWords = new String[] {"testone","testine","testell","testing"};
		System.out.println("Test #20: Testing that list contains 2 out of 4 possible longer words...");
		expResult = true;
		int count = 0;
		for (String word :expectWords) {
			result = completions.contains(word);
			System.out.println("Checking that completions contains '"+word+"': "+result);
			if (result) count++; 
		}
		
		System.out.println("Word check "+((count == 2)?"PASSED":"FAILED"));
		assertEquals(2,count);
	}

}
