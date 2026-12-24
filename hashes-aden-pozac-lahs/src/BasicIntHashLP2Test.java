import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Random;
import java.util.Set;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.MethodOrderer.OrderAnnotation;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;

// TODO: Auto-generated Javadoc
/**
 * The Class BasicIntHashLP2Test.
 */
@TestMethodOrder(OrderAnnotation.class)
class BasicIntHashLP2Test {
	private final boolean DEBUG = false;
	private final int EMPTY = -1;
	private final int REMOVED = -2;
	private MyIntHash hash;
    static boolean validBranch = true;
    static Set<String> branches = new HashSet<String>(Arrays.asList("main","lp2","qp","ll","cuckoo"));
    
    
	/**
	 * Extract process output.
	 *
	 * @param br the br
	 * @return the array list
	 * @throws Exception the exception
	 */
	private static String extractActiveBranch(BufferedReader br) throws Exception {
		String output;
		while ((output = br.readLine()) != null) {
			if (output.contains("*")) {
				output = output.replaceAll(".*\\s+", "");
				return output;
			}
		}
		return "main";
	}

	/**
	 * Execute process.
	 *
	 * @param cmd       the cmd
	 * @param directory the directory
	 * @param timeout   the timeout
	 * @return the process results
	 */
	private static String getActiveBranch() {
		BufferedReader br;
		String[] cmd = { "git", "branch" };
		String output = "main";
		ProcessBuilder pb = new ProcessBuilder(cmd);
		pb.redirectErrorStream(true);
		try {
			Process proc = pb.start();
			br = new BufferedReader(new InputStreamReader(proc.getInputStream()));
			proc.waitFor();
			output = extractActiveBranch(br);
			br.close();
		} catch (Exception e) {
			System.out.println("Exception executing cmd");
		}
		return output;
	}
    
	
	/**
	 * Sets the up before class.
	 *
	 * @throws Exception the exception
	 */
	@BeforeAll
	static void setUpBeforeClass() throws Exception {
		String branch = getActiveBranch();
		validBranch = branches.contains(branch);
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
	 * Basic init test. Check that every entry is initialized to EMPTY
	 */

	/**
	 * Basic hash Remove test with collisions and wraparound. This is the example that is in the
	 * foils and that we went through in class.
	 */
	@Test
	@Order(1)
	void LPBasicHashRemove0_test() {
		Assumptions.assumeTrue(validBranch);
		hash = new MyIntHash(MyIntHash.MODE.Linear,1.1);
		System.out.println("Basic Test #1: Hash Remove no collisions handling method");
		int size = hash.getTableSize();
		hash.add(0);
		hash.add(30);
		hash.add(31);
		hash.add(61);
		hash.add(2);
		assertEquals(0,hash.getHashAt(0, 0));
		assertEquals(31,hash.getHashAt(1, 0));
		assertEquals(61,hash.getHashAt(2, 0));
		assertEquals(2,hash.getHashAt(3, 0));
		assertEquals(30,hash.getHashAt(30, 0));
		if (DEBUG) printHash();
		
		hash.remove(0);
		assertEquals(REMOVED,hash.getHashAt(0, 0));
		assertEquals(31,hash.getHashAt(1, 0));
		assertEquals(61,hash.getHashAt(2, 0));
		assertEquals(2,hash.getHashAt(3, 0));
		assertEquals(30,hash.getHashAt(30, 0));
		if (DEBUG) printHash();
	}
	
	/**
	 * Basic hash Remove no collisions test. Base case where there are no collisions, so should just
	 * remove the matching key...Makes sure that the value did exist, that the Remove passed, and that the
	 * value has been removed from the hash at the expected index.
	 */
	@Test
	@Order(2)
	void LPBasicHashRemoveNoCollisions_test() {
		Assumptions.assumeTrue(validBranch);
		hash = new MyIntHash(MyIntHash.MODE.Linear,1.1);
		System.out.println("Basic Test #2: Hash Remove no collisions handling method");
		int size = hash.getTableSize();
		assertEquals(31,size);
		for (int i = 0; i < size; i++) {
			assertFalse(hash.contains(i));
			assertTrue(hash.add(i));
		}
		
		for (int i = 0; i < size; i++) {
			assertTrue(hash.contains(i));
			assertEquals(i,hash.getHashAt(i, 0));
			assertTrue(hash.remove(i));
			System.out.println("   Checking that "+i+" has been properly removed from the hash");
			assertFalse(hash.contains(i));
			assertEquals(REMOVED,hash.getHashAt(i, 0));	
		}
	}
	
	/**
	 * Basic hash Remove no collisions test. Base case where there are no collisions, so should just
	 * remove the matching key...However, makes sure that the value did exist, that the Remove passed, and that the
	 * value has been removed from the hash at the expected index and set = EMPTY...
	 */
	@Test
	@Order(3)
	void LPBasicHashRemoveNoCollisionsEmpty_test() {
		Assumptions.assumeTrue(validBranch);
		hash = new MyIntHash(MyIntHash.MODE.Linear,1.1);
		System.out.println("Basic Test #3: Hash Remove no collisions handling method but marked as EMPTY");
		int size = hash.getTableSize();
		assertEquals(31,size);
		for (int i = 0; i < size; i++) {
			assertFalse(hash.contains(i));
			assertTrue(hash.add(i));
			assertTrue(hash.contains(i));
			System.out.println("   "+i+" has been added to the hash at index "+i);
			assertTrue(hash.remove(i));
			System.out.println("   Checking that "+i+" has been properly removed from the hash");
			assertFalse(hash.contains(i));
			assertEquals(EMPTY,hash.getHashAt(i, 0));	
		}
		assertTrue(hash.size() == 0);
	}
	/**
	 * Basic hash Remove no collisions test. Base case where there are no collisions, so should just
	 * remove the matching key...However, makes sure that the value did exist, that the Remove passed, and that the
	 * value has been removed from the hash at the expected index and set = EMPTY...Then add the value back 
	 * and make sure that it went to the same entry
	 */
	@Test
	@Order(4)
	void LPBasicHashRemoveNoCollisionsAdd_test() {
		Assumptions.assumeTrue(validBranch);
		hash = new MyIntHash(MyIntHash.MODE.Linear,1.1);
		System.out.println("Basic Test #4: Hash Remove no collisions handling method followed by add of same data");
		int size = hash.getTableSize();
		assertEquals(31,size);
		for (int i = 0; i < size; i++) {
			assertFalse(hash.contains(i));
			assertTrue(hash.add(i));
			assertTrue(hash.contains(i));
			assertEquals(i,hash.getHashAt(i, 0));
			System.out.println("   "+i+" has been added to the hash at index "+i);
			assertTrue(hash.remove(i));
			System.out.println("   Checking that "+i+" has been properly removed from the hash");
			assertFalse(hash.contains(i));
			if ((i+1)==size) 
				assertEquals(REMOVED,hash.getHashAt(i, 0));
			else
				assertEquals(EMPTY,hash.getHashAt(i, 0));
			assertTrue(hash.add(i));
			assertTrue(hash.contains(i));
			assertEquals(i,hash.getHashAt(i, 0));			
		}
		assertTrue(hash.size() == 31);
	}	
	/**
	 * Basic hash rand Remove no collisions test. Same as #8 but with randomize data that will not collide
	 */
	@Test
	@Order(5)
	void LPBasicHashRandRemoveNoCollisions_test() {
		Assumptions.assumeTrue(validBranch);
		hash = new MyIntHash(MyIntHash.MODE.Linear,1.1);
		Random random = new Random();
		System.out.println("Basic Test #5: Hash Remove no collisions handling method- randomized");
		int size = hash.getTableSize();
		assertEquals(31,size);
		ArrayList<Integer> randInts = new ArrayList<Integer>();
		int rndIndex = random.nextInt(size); // generate the random index;
		System.out.println("   Generating key: (random base * table size) + index");
		while (randInts.size() < size) {
			Integer randomInt = random.nextInt(1024);
			if (!randInts.contains(randomInt)) {
				System.out.println("   i = "+randInts.size()+"  index = "+randomInt);
				randInts.add(randomInt);
			}
		}
		
		for (int i = 0; i < size; i++) {
			int key = randInts.get(i)*size+i;
			assertFalse(hash.contains(key));
			assertTrue(hash.add(key));
		}
		
		for (int i = 0; i < size; i++) {
			int key = randInts.get(i)*size+i;
			assertTrue(hash.contains(key));
			assertEquals(key,hash.getHashAt(i, 0));
			assertTrue(hash.remove(key));
			System.out.println("   Checking that "+key+" has been properly removed from the hash");
			assertFalse(hash.contains(key));
			assertEquals(REMOVED,hash.getHashAt(i, 0));	
		}
	}
	
	/**
	 * Basic hash Remove collision test. This test fills the hash with colliding indexes, and the
	 * removes them in the same order. This should leave the entire array filled with REMOVED
	 */
	@Test
	@Order(6)
	void LPBasicHashRemoveCollision_test() {
		Assumptions.assumeTrue(validBranch);
		hash = new MyIntHash(MyIntHash.MODE.Linear,1.1);
		System.out.println("Basic Test #6: Hash Remove with Collision handling");
		int size = hash.getTableSize();
		assertEquals(31,size);
		int stIndex = 3;
		for (int i = 0; i < size; i++) {
			int key = i*size + stIndex ;
			assertFalse(hash.contains(key));
			assertTrue(hash.add(key));
		}
		
		int replIndex =stIndex;
		int key = stIndex;
		for (int i = 0; i < size; i++) {
			assertTrue(hash.remove(key));
			assertFalse(hash.contains(key));
			assertEquals(REMOVED,hash.getHashAt(replIndex, 0));
			System.out.println("   Successfully set contents at replIndex ["+replIndex+"] to REMOVED");
			replIndex ++;
			if (replIndex == size) replIndex = 0;
			int index = replIndex;
			for (int j = i+1; j < size; j++) {
				int expect = j*size+stIndex;
				assertTrue(hash.contains(expect));
				assertEquals(expect,hash.getHashAt(index,0));
				index++;
				if (index == size) index = 0;
			}
			key = (i+1)*size+stIndex;	
		}
		assertEquals(0, hash.size());
	}	

	/**
	 * Basic hash Remove collision test. This test fills all but one entry in the hash with colliding indexes, and the
	 * removes them in the reverse order. This should leave the entire array filled with EMPTY
	 */
	@Test
	@Order(7)
	void LPBasicHashRemoveCollisionB_test() {
		Assumptions.assumeTrue(validBranch);
		hash = new MyIntHash(MyIntHash.MODE.Linear,1.1);
		System.out.println("Basic Test #7: Hash Remove with Collision handling");
		int size = hash.getTableSize();
		assertEquals(31,size);
		int stIndex = 3;
		for (int i = 0; i < size-1; i++) {
			int key = i*size + stIndex ;
			assertFalse(hash.contains(key));
			assertTrue(hash.add(key));
		}
		
		int replIndex =(stIndex+size-2)%size;
		int key = hash.getHashAt(replIndex,0);
		for (int i = size-2; i >= 0; i--) {
			assertTrue(hash.remove(key));
			assertFalse(hash.contains(key));
			assertEquals(EMPTY,hash.getHashAt(replIndex, 0));
			System.out.println("   Successfully set contents at replIndex ["+replIndex+"] to REMOVED");
			replIndex --;
			if (replIndex < 0) replIndex += size;
			int index = replIndex;
			for (int j = i-1; j >=0; j--) {
				int expect = j*size+stIndex;
				assertTrue(hash.contains(expect));
				assertEquals(expect,hash.getHashAt(index,0));
				index--;
				if (index < 0) index +=size;
			}
			key = (i-1)*size+stIndex;	
		}
		assertEquals(0, hash.size());
	}		
	/**
	 * Basic hash Remove collision test. This test fills the hash with colliding indexes, and the
	 * removes them in the same order. This should leave the entire array filled with REMOVED
	 */
	@Test
	@Order(8)
	void LPBasicHashRemoveCollisionAdd_test() {
		Assumptions.assumeTrue(validBranch);
		hash = new MyIntHash(MyIntHash.MODE.Linear,1.1);
		System.out.println("Basic Test #8: Hash Remove with Collision handling followed by Add");
		int size = hash.getTableSize();
		assertEquals(31,size);
		int stIndex = 3;
		for (int i = 0; i < size; i++) {
			int key = i*size + stIndex ;
			assertFalse(hash.contains(key));
			assertTrue(hash.add(key));
		}
		
		int replIndex =stIndex;
		int key = stIndex;
		for (int i = 0; i < size; i++) {
			assertTrue(hash.remove(key));
			assertFalse(hash.contains(key));
			assertEquals(REMOVED,hash.getHashAt(replIndex, 0));
			System.out.println("   Successfully set contents at replIndex ["+replIndex+"] to REMOVED");
			int index = replIndex;
			for (int j = i+1; j < size; j++) {
				index++;
				if (index == size) index = 0;
				int expect = j*size+stIndex;
				assertTrue(hash.contains(expect));
				assertEquals(expect,hash.getHashAt(index,0));
			}
			assertTrue(hash.add(key));
			assertTrue(hash.contains(key));
			assertEquals(key,hash.getHashAt(replIndex, 0));
			replIndex ++;
			if (replIndex == size) replIndex = 0;
			key = (i+1)*size+stIndex;	
		}
		assertEquals(31, hash.size());
	}	

	/**
	 * Basic hash Remove Add Dup test. This test fills the hash with conflicting indexes, and then
	 * removes one of them and tries to add a duplicate item. This should return false. Then
	 * the original item is re-added. This is done for size >> 1 entries.
	 */
	@Test
	@Order(9)
	void LPBasicHashRemoveAddDuplicate_test() {
		Assumptions.assumeTrue(validBranch);
		hash = new MyIntHash(MyIntHash.MODE.Linear,1.1);
		System.out.println("Basic Test #9: Hash Remove followed by duplicate add");
		int size = hash.getTableSize();
		assertEquals(31,size);
		int stIndex = 0;
		for (int i = 0; i < size; i++) {
			assertFalse(hash.contains(i*size));
			assertTrue(hash.add(i*size));
		}
		for (int i = 0; i < (size >>1); i++) {
			assertTrue(hash.contains(i*size));
			assertTrue(hash.remove(i*size));
			assertFalse(hash.add(size*(i+(size >> 1))));
			assertTrue(hash.add(i*size));
		}
	}
	
	/**
	 * Basic hash Remove rand test. Same as test #4, but with randomized data. This is not a comprehensive test.
	 */
	@Test
	@Order(10)
	void LPBasicHashRemoveRand_test() {
		Assumptions.assumeTrue(validBranch);
		hash = new MyIntHash(MyIntHash.MODE.Linear,1.1);
		Random random = new Random();
		System.out.println("Basic Test #10: Hash Remove with Collision handling - Randomized");
		int size = hash.getTableSize();
		assertEquals(31,size);
		ArrayList<Integer> randInts = new ArrayList<Integer>();
		int rndIndex = random.nextInt(size); // generate the random index;
		System.out.println("   Generating key: (random base * table size) + index");
		while (randInts.size() < size) {
			Integer randomInt = random.nextInt(1024);
			if (!randInts.contains(randomInt)) {
				System.out.println("   i = "+randInts.size()+"  index = "+randomInt);
				randInts.add(randomInt);
			}
		}
		
		for (int i = 0; i < size; i++) {
			int key = randInts.get(i)*size + rndIndex;
			assertFalse(hash.contains(key));
			assertTrue(hash.add(key));
		}
		
		int replIndex = rndIndex;
		int key = randInts.get(0)*size + rndIndex;
		for (int i = 0; i < size; i++) {
			assertTrue(hash.remove(key));
			assertFalse(hash.contains(key));
			assertEquals(REMOVED,hash.getHashAt(replIndex, 0));
			System.out.println("   Successfully set contents at index ["+replIndex+"] to REMOVED");
			replIndex++;
			if (replIndex == size) replIndex = 0;
			int index = replIndex;
			for (int j = i+1; j < size; j++) {
				int expect = randInts.get(j)*size+rndIndex;
				assertTrue(hash.contains(expect));
				assertEquals(expect,hash.getHashAt(index,0));
				index++;
				if (index == size) index = 0;
			}
			if ((i+1) < size)
				key = randInts.get(i+1)*size+rndIndex;
		}
		assertEquals(0, hash.size());
	}	
	
	/**
	 * Basic hash grow test. Tests to see that the hash grows as expected when the addition of a new value would
	 * exceed the load factor. Uses basic data from 0 to size - 1
	 */
	@Test
	@Order(11)
	void LPBasicHashGrow_test() {
		Assumptions.assumeTrue(validBranch);
		hash = new MyIntHash(MyIntHash.MODE.Linear,0.75);
		System.out.println("Basic Test #11: Hash Growth - Exceeding Load Factor ");
		int size = hash.getTableSize();
		assertEquals(31,size);
		int checkSize = size;
		for (int i = 0; i < size; i++) {
			assertEquals(checkSize,hash.getTableSize());
			assertTrue(hash.add(i));
			assertEquals(i,hash.getHashAt(i, 0));
			if ((i+1)/(1.0*checkSize)>0.75) {
				System.out.println("   Exceeded load factor: "+hash.getLoad_factor()+" size="+hash.size()+
						           "  table size = "+size);
				
				System.out.println("   New table size is "+hash.getTableSize());
			    assertFalse(checkSize == hash.getTableSize());
			    checkSize = hash.getTableSize();
			    assertEquals(67,checkSize);
			    for (int j = 0; j < i; j++) {
			    	assertTrue(hash.contains(j));
			    }
			}
			assertEquals(checkSize,hash.getTableSize());
		}
		for (int i = 0; i < size; i++) {
			assertEquals(i, hash.getHashAt(i,0));
		}
		assertTrue(hash.add(checkSize - 1));  
		assertEquals(checkSize -1, hash.getHashAt(checkSize-1,0));
	}
	
	/**
	 * Basic hash grow test. Tests to see that the hash grows as expected when the addition of a new value would
	 * exceed the load factor. Uses basic data from 31 to 61
	 */
	@Test
	@Order(12)
	void LPBasicHashGrowB_test() {
		Assumptions.assumeTrue(validBranch);
		hash = new MyIntHash(MyIntHash.MODE.Linear,0.75);
		System.out.println("Basic Test #12: Hash GrowthB - Exceeding Load Factor ");
		int size = hash.getTableSize();
		assertEquals(31,size);
		int checkSize = size;
		for (int i = 0; i < size; i++) {
			assertEquals(checkSize,hash.getTableSize());
			assertTrue(hash.add(i+size));
			if (hash.getTableSize() == 31) 
				assertEquals(i+31,hash.getHashAt(i, 0));
			else 
				assertEquals(i+31,hash.getHashAt(i+31, 0));
				
			if ((i+1)/(1.0*checkSize)>0.75) {
				System.out.println("   Exceeded load factor: "+hash.getLoad_factor()+" size="+hash.size()+
						           "  table size = "+size);
				System.out.println("   New table size is "+hash.getTableSize());
			    assertFalse(checkSize == hash.getTableSize());
			    checkSize = hash.getTableSize();
			    assertEquals(67,checkSize);
			    for (int j = 0; j < i; j++) {
			    	assertTrue(hash.contains(j+31));
			    }
			}
			assertEquals(checkSize,hash.getTableSize());
		}
		for (int i = 0; i < size; i++) {
			assertEquals(i+31, hash.getHashAt(i+31,0));
		}
		assertTrue(hash.add(checkSize - 1));  
		assertEquals(checkSize -1, hash.getHashAt(checkSize-1,0));
	}
	
	/**
	 * Basic hash grow test. Tests to see that the hash grows as expected when the addition of a new value would
	 * exceed the load factor. Designed so that each of the first 3 adds will grow the hash
	 */
	@Test
	@Order(13)
	void LPBasicHashGrowC_test() {
		Assumptions.assumeTrue(validBranch);
		hash = new MyIntHash(MyIntHash.MODE.Linear,0.1,5);
		System.out.println("Basic Test #13: Hash GrowthC - Exceeding Load Factor ");
		int size=0;
		assertEquals(5,hash.getTableSize());
		System.out.println("   Adding 0 to the hash - should grow to 11");
		hash.add(0);
		assertEquals(11,hash.getTableSize());
		for (int i = 0; i < 11; i++) 
			if (hash.getHashAt(i, 0)>=0) size++;
		assertEquals(1,size);
		System.out.println("   Adding 1 to the hash - should grow to 23");
		hash.add(1);
		assertEquals(23,hash.getTableSize());
		size = 0;
		for (int i = 0; i < 23; i++) 
			if (hash.getHashAt(i, 0)>=0) size++;
		assertEquals(2,size);
		System.out.println("   Adding 2 to the hash - should grow to 47");
		hash.add(2);
		assertEquals(47,hash.getTableSize());
		size = 0;
		for (int i = 0; i < 47; i++) 
			if (hash.getHashAt(i, 0)>=0) size++;
		assertEquals(3,size);
		System.out.println("   Adding 3 to the hash - should stay at 47");
		hash.add(3);
		assertEquals(47,hash.getTableSize());
		size = 0;
		for (int i = 0; i < 47; i++) 
			if (hash.getHashAt(i, 0)>=0) size++;
		assertEquals(4,size);	
	}
	
	/**
	 * Basic hash grow rand test. Similar to Test 6, but with randomize data - collisions are not prevented, and
	 * are likely to occur naturally.
	 */
	@Test
	@Order(14)
	void LPBasicHashGrowRand_test() {
		Assumptions.assumeTrue(validBranch);
		hash = new MyIntHash(MyIntHash.MODE.Linear,0.75);
		Random random = new Random();
		System.out.println("Basic Test #14: Hash Function - Randomized");
		int size = hash.getTableSize();
		assertEquals(31,size);
		
		ArrayList<Integer> randInts = new ArrayList<Integer>();
		int rndIndex = random.nextInt(size); // generate the random index;
		System.out.println("   Generating key: (random base * table size) + index");
		while (randInts.size() < size) {
			Integer randomInt = random.nextInt(256);
			if (!randInts.contains(randomInt)) {
				System.out.println("   i = "+randInts.size()+"  index = "+randomInt);
				randInts.add(randomInt);
			}
		}

		int checkSize = size;
		for (int i = 0; i < size; i++) {
			assertTrue(hash.add(randInts.get(i)));
			assertTrue(hash.contains(randInts.get(i)));
			if ((i+1)/(1.0*checkSize)>0.75) {
				System.out.println("   Exceeded load factor: "+hash.getLoad_factor()+" size="+hash.size()+
						           "  table size = "+size);
				System.out.println("   New table size is "+hash.getTableSize());
			    assertFalse(checkSize == hash.getTableSize());
			    checkSize = hash.getTableSize();
			    assertEquals(67,checkSize);
			    for (int j = 0; j <i; j++) {
			    	assertTrue(hash.contains(randInts.get(j)));
			    }
			}
			assertEquals(checkSize,hash.getTableSize());
		}	
	}
	
	/**
	 * Debug hash Remove collision test.
	 * 
	 * Tests correct Remove Handling over the wrap-around....
	 * Review the Remove Scenarios covered in class
	 */
	@Test
	@Order(15)
	void LPDebugHashRemoveCollision_test() {
		Assumptions.assumeTrue(validBranch);
		hash = new MyIntHash(MyIntHash.MODE.Linear,1.1);
		System.out.println("Basic Test #15: Hash Remove with Collision handling - wrap around");
		int size = hash.getTableSize();
		assertEquals(31,size);

		hash.add(30);
		hash.add(0);
		hash.add(31);  // collides with 0 = should be in 1
		hash.add(61);  // collides with 30 = should be in 2
		hash.add(2);   // collides with 61 - should be in 3
		
		//hash.printHashTable1();
		assertTrue(hash.getHashAt(30,0)==30);
		assertTrue(hash.getHashAt(0,0)==0);
		assertTrue(hash.getHashAt(1,0)==31);
		assertTrue(hash.getHashAt(2,0)==61);
		assertTrue(hash.getHashAt(3,0)==2);
		hash.remove(0);
		//hash.printHashTable1();
		assertFalse(hash.contains(0));
		assertTrue(hash.contains(30));
		assertTrue(hash.contains(2));
		assertTrue(hash.contains(31));
		assertTrue(hash.contains(61));
		hash.remove(30);
		//hash.printHashTable1();
		assertFalse(hash.contains(30));
		assertTrue(hash.contains(2));
		assertTrue(hash.contains(31));
		assertTrue(hash.contains(61));
		
	}	
	
	/**
	 * Debug hash Remove collision 2 test.
	 * Variant of test 17 - testing correct Remove when data wraps
	 */
	@Test
	@Order(16)
	void LPDebugHashRemoveCollision2_test() {
		Assumptions.assumeTrue(validBranch);
		hash = new MyIntHash(MyIntHash.MODE.Linear,1.1);
		System.out.println("Basic Test #16: Hash Remove with Collision handling - wrap around");
		int size = hash.getTableSize();
		assertEquals(31,size);

		hash.add(29);  // in 29
		hash.add(60);  // in 30, but should be 29
		hash.add(30);  // in 0, but should be 30...
		hash.add(31);  // collides with 0 = should be in 1
		hash.add(61);  // collides with 29 = should be in 2
		hash.add(2);   // collides with 61 - should be in 3
		
		//hash.printHashTable1();
		assertTrue(hash.getHashAt(29,0)==29);
		assertTrue(hash.getHashAt(30,0)==60);
		assertTrue(hash.getHashAt(0,0)==30);
		assertTrue(hash.getHashAt(1,0)==31);
		assertTrue(hash.getHashAt(2,0)==61);
		assertTrue(hash.getHashAt(3,0)==2);
		hash.remove(29);
		//hash.printHashTable1();
		assertFalse(hash.contains(0));
		assertTrue(hash.contains(30));
		assertTrue(hash.contains(2));
		assertTrue(hash.contains(31));
		assertTrue(hash.contains(61));
		hash.remove(30);
		//hash.printHashTable1();
		assertFalse(hash.contains(30));
		assertTrue(hash.contains(2));
		assertTrue(hash.contains(31));
		assertTrue(hash.contains(61));
		
	}
	
	/**
	 * Basic hash Remove Add DupCollision test. This test fills the hash with conflicting indexes, and then
	 * removes two of them and tries to add a duplicate item. This should return false. 
	 * This is done for size >> 1 entries.
	 */
	@Test
	@Order(17)
	void LPBasicHashRemoveAddDupCollision_test() {
		Assumptions.assumeTrue(validBranch);
		hash = new MyIntHash(MyIntHash.MODE.Linear,1.1);
		System.out.println("Basic Test #17: Hash Remove of two items followed by duplicate add");
		int size = hash.getTableSize();
		assertEquals(31,size);
		int stIndex = 0;
		for (int i = 0; i < size-1; i++) {
			assertFalse(hash.contains(i*size));
			assertTrue(hash.add(i*size));
		}
		// going to remove data at index 0 and 1;
		for (int i = 0; i < 2; i++) {
			assertTrue(hash.remove(i*size));
			assertFalse(hash.contains(i*size));
			assertEquals(REMOVED,hash.getHashAt(i, 0));
		}
		
		for (int i = 2; i < (size >>1); i++) {
			assertTrue(hash.contains(i*size));
			assertFalse(hash.add(size*i));
		}
	}
	
	
	/**
	 * Basic hash Remove Add DupPlacement test. This test fills the hash with conflicting indexes, and then
	 * removes four of them and then re-adds them and checks placement. They should be in the same slots.
	 */
	@Test
	@Order(18)
	void LPBasicHashRemoveAddDupPlacement_test() {
		Assumptions.assumeTrue(validBranch);
		hash = new MyIntHash(MyIntHash.MODE.Linear,1.1);
		System.out.println("Basic Test #18: Hash Remove 4 entries followed by re-add and check placement");
		int size = hash.getTableSize();
		assertEquals(31,size);
		int stIndex = 0;
		for (int i = 0; i < size-1; i++) {
			assertFalse(hash.contains(i*size));
			assertTrue(hash.add(i*size));
		}
		// going to remove data at indices 0 - 3;
		for (int i = 0; i < 4; i++) {
			assertTrue(hash.remove(i*size));
			assertFalse(hash.contains(i*size));
			assertEquals(REMOVED,hash.getHashAt(i, 0));
		}
		
		// now add them back and ensure that they are in the same slot...
		for (int i = 0; i < 4; i++) {
			assertTrue(hash.add(i*size));
			assertTrue(hash.contains(i*size));
			assertEquals(i*size,hash.getHashAt(i, 0));
		}
			
	}
	
	/**
	 * Basic hash grow test. Tests to see that the hash does NOT grow if the hash already contains the key
	 */
	@Test
	@Order(19)
	void LPBasicHashGrowD_test() {
		Assumptions.assumeTrue(validBranch);
		hash = new MyIntHash(MyIntHash.MODE.Linear,0.1,5);
		System.out.println("Basic Test #19: Hash GrowthD - checking Contains vs GrowHash ordering");
		int size=0;
		assertEquals(5,hash.getTableSize());
		System.out.println("   Adding 0 to the hash - should grow to 11");
		assertTrue(hash.add(0));
		assertEquals(11,hash.getTableSize());
		for (int i = 0; i < 11; i++) 
			if (hash.getHashAt(i, 0)>=0) size++;
		assertEquals(1,size);
		System.out.println("   Adding 0 (duplicate) to the hash - should stay at 11");
		assertFalse(hash.add(0));
		assertEquals(11,hash.getTableSize());
		size = 0;
		for (int i = 0; i < 11; i++) 
			if (hash.getHashAt(i, 0)>=0) size++;
		assertEquals(1,size);
		System.out.println("   Adding 31 (collision) to the hash - should grow to 23");
		assertTrue(hash.add(31));
		assertEquals(23,hash.getTableSize());
		size = 0;
		for (int i = 0; i < 23; i++) 
			if (hash.getHashAt(i, 0)>=0) size++;
		assertEquals(2,size);
		System.out.println("   Adding 31 (duplicate) to the hash - should stay at 23");
		assertFalse(hash.add(31));
		assertEquals(23,hash.getTableSize());
		size = 0;
		for (int i = 0; i < 23; i++) 
			if (hash.getHashAt(i, 0)>=0) size++;
		assertEquals(2,size);
		System.out.println("   Adding 62 (collision) to the hash - should grow to 47");
		assertTrue(hash.add(62));
		assertEquals(47,hash.getTableSize());
		size = 0;
		for (int i = 0; i < 47; i++) 
			if (hash.getHashAt(i, 0)>=0) size++;
		assertEquals(3,size);
		System.out.println("   Adding 62 (duplicate) to the hash - should stay at 47");
		assertFalse(hash.add(62));
		assertEquals(47,hash.getTableSize());
		size = 0;
		for (int i = 0; i < 47; i++) 
			if (hash.getHashAt(i, 0)>=0) size++;
		assertEquals(3,size);
		System.out.println("   Adding 93 (collision) to the hash - should stay at 47");
		assertTrue(hash.add(93));
		assertEquals(47,hash.getTableSize());
		size = 0;
		for (int i = 0; i < 47; i++) 
			if (hash.getHashAt(i, 0)>=0) size++;
		assertEquals(4,size);	
		System.out.println("   Adding 93 (duplicate) to the hash - should stay at 47");
		assertFalse(hash.add(93));
		assertEquals(47,hash.getTableSize());
		size = 0;
		for (int i = 0; i < 47; i++) 
			if (hash.getHashAt(i, 0)>=0) size++;
		assertEquals(4,size);	
	}
	
	
	/**
	 * Prints the contents of HashTable1
	 * 
	 */
	void printHash() {
		System.out.println("Printing HashTable1 (LP):");
		for (int i =0 ; i < hash.getTableSize(); i++) {
			System.out.println("   ["+i+"] : "+hash.getHashAt(i, 0));
		}

	}

}
