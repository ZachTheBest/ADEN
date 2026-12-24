package spelling;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.MethodOrderer.OrderAnnotation;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;

@TestMethodOrder(OrderAnnotation.class)
class NearbyWordsTest {
	
	static Dictionary d;
	static NearbyWords nw;

	@BeforeAll
	static void setUpBeforeClass() throws Exception {
		d = new DictionaryHashSet();
		DictionaryLoader.loadDictionary(d, "test_cases/dict.txt");
		nw = new NearbyWords(d);
	}

	@AfterAll
	static void tearDownAfterClass() throws Exception {
	}

	@BeforeEach
	void setUp() throws Exception {
	}

	@AfterEach
	void tearDown() throws Exception {
	}

	@Test
	@Order(1)
	void testDeletions() {
		List<String> d1 = new ArrayList<String>();
		System.out.println("Testing deletions method using 'makers' - words only - expecting 2 words");
		String[] expWords = new String[]{"makes","maker"};
		nw.deletions("makers",d1,true);
		System.out.println("** Test 1: deletions list size... ");
		assertEquals(2,d1.size());
		System.out.println("** Test 2: deletions returned words... ");
		boolean result = true;
		boolean expResult = true;
		for (String word: expWords) {
			result = d1.contains(word);
			System.out.println("Check that deletion returned '"+word+"' :"+result);
			expResult = expResult && result;
		}
		System.out.println("deletion Word Check "+((expResult)?"PASSED":"FAILED"));
		assertTrue(expResult);
	}

	@Test
	@Order(2)
	void testInsertions() {
		List<String> d1 = new ArrayList<String>();
		System.out.println("Testing insertions method using 'or' - words only - expecting 3 words");
		String[] expWords = new String[]{"tor","oar","ore"};
		nw.insertions("or",d1,true);
		System.out.println("** Test 3: insertions list size... ");
		assertEquals(3,d1.size());
		System.out.println("** Test 4: insertions returned words... ");
		boolean result = true;
		boolean expResult = true;
		for (String word: expWords) {
			result = d1.contains(word);
			System.out.println("Check that insertion returned '"+word+"' :"+result);
			expResult = expResult && result;
		}
		System.out.println("insertion Word Check "+((expResult)?"PASSED":"FAILED"));
		assertTrue(expResult);

	}

	@Test
	@Order(3)
	void testDistanceOne() {
		List<String> d1 = new ArrayList<String>();
		System.out.println("Testing distanceOne method using 'word' - words only - expecting 5 words");
		String[] expWords = new String[]{"words","lord","ward","wore","worn"};
		d1 = nw.distanceOne("word",true);
		System.out.println("** Test 5: distanceOne list size... ");
		assertEquals(5,d1.size());
		System.out.println("** Test 6: distanceOne returned words... ");
		expWords = new String[]{"words","lord","ward","wore","worn"};
		boolean result = true;
		boolean expResult = true;
		for (String word: expWords) {
			result = d1.contains(word);
			System.out.println("Check that distanceOne returned '"+word+"' :"+result);
			expResult = expResult && result;
		}
		System.out.println("distanceOne Word Check "+((expResult)?"PASSED":"FAILED"));

		System.out.println("** Test 7: distanceOne list size... wordOnly = false. Expect 230 words");
		d1 = nw.distanceOne("word",false);
		System.out.println("distanceOne(\"word\", false) returned "+d1.size()+" words");
		assertEquals(230,d1.size());

	}
	
	@Test
	@Order(4)
	void testSuggestions() {
		d = new DictionaryHashSet();
		DictionaryLoader.loadDictionary(d, "test_cases/dict2.txt");
		nw = new NearbyWords(d);
		System.out.println("** Test 8: request 4 suggestions for 'dag' - expect 2 suggestions returned");
		List<String> d1 = nw.suggestions("dag",4);
		System.out.println("suggestions(\"dag\", 2) returned "+d1.size()+" suggestions");
		assertEquals(2,d1.size());
		System.out.println("** Test 9: checking correctness of returned suggestions");		
		String[] expWords = new String[]{"dog","dogs"};
		boolean result = true;
		boolean expResult = true;
		for (String word: expWords) {
			result = d1.contains(word);
			System.out.println("Check that suggestions returned '"+word+"' :"+result);
			expResult = expResult && result;
		}
		System.out.println("suggestions Word Check "+((expResult)?"PASSED":"FAILED"));
		assertTrue(expResult);

		System.out.println("** Test 10: request 3 suggestions for 'fare' - expect 3 suggestions returned");
		d1 = nw.suggestions("fare",3);
		System.out.println("suggestions(\"fare\", 3) returned "+d1.size()+" suggestions");
		assertEquals(3,d1.size());
		System.out.println("** Test 11: checking correctness of returned suggestions");		
		expWords = new String[]{"fire","fired","fir"};
		result = true;
		expResult = true;
		for (String word: expWords) {
			result = d1.contains(word);
			System.out.println("Check that suggestions returned '"+word+"' :"+result);
			expResult = expResult && result;
		}
		System.out.println("suggestions Word Check "+((expResult)?"PASSED":"FAILED"));
		assertTrue(expResult);
		

	}
	
	

}
