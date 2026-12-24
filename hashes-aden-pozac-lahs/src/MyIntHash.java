import java.util.LinkedList;

// TODO: Auto-generated Javadoc
/**
 * The Class MyIntHash.
 */
public class MyIntHash {

	/**
	 * The Enum MODE.
	 */
	enum MODE {

		/** The Linear. */
		Linear,
		/** The Quadratic. */
		Quadratic,
		/** The Linked list. */
		LinkedList,
		/** The Cuckoo. */
		Cuckoo
	};

	/** The Constant INITIAL_SIZE. */
	private final static int INITIAL_SIZE = 31;

	/** constant to indicate that the hash entry is empty. */
	private final int EMPTY = -1;

	/**
	 * constant to indicate that the hash entry has been removed, but is available
	 * for placing a new key.
	 */
	private final int REMOVED = -2;

	/** The mode of operation. */
	private MODE mode = MODE.Linear;

	/** The physical table size. */
	private int tableSize;

	/** The size of the hash - the number of elements in the hash. */
	private int size;

	/**
	 * The load factor. When the hash utilization exceeds this factor, the hash will
	 * automatically grow.
	 */
	private double load_factor;

	/** The hash table 1. */
	private int[] hashTable1;

	// The following variables will be defined but not used until later in the
	// project..
	/** Multiplier for the number of tables. */
	private int mult_factor;

	/** The hash table 2. */
	private int[] hashTable2;

	/** The hash table LL. */
	private LinkedList<Integer>[] hashTableLL;

	/** Loop limit for quadratic probing before growing the hash. */
	private int max_QP_LOOP;

	/** constant to limit QP searching so that it doesn't overflow. */
	private final int MAX_QP_OFFSET = 2 << 15;

	/** constant to control printing of debug information. */
	private final boolean DEBUG = true;

	/**
	 * Instantiates a new my int hash. For Part1 JUnit Testing, the load_factor will
	 * be set to 1.0
	 *
	 * @param mode        the mode
	 * @param load_factor the load factor
	 * @param tableSize   - the initial size of the hashTable
	 */
	public MyIntHash(MODE mode, double load_factor, int tableSize) {
		// TODO Part1: initialize table size, size, mode, and load_factor
		// Instantiate hashTable1 and initialize it
		this.tableSize = tableSize;
		size = 0;
		this.mode = mode;
		this.load_factor = load_factor;
		hashTable1 = new int[this.tableSize];
		hashTableLL = new LinkedList[this.tableSize];
		initHashTable(hashTable1);
		initHashTableLL(hashTableLL);
		max_QP_LOOP = Math.min(tableSize / 2, MAX_QP_OFFSET);
		if (mode == MODE.Cuckoo) {
			hashTable2 = new int[tableSize];
			initHashTable(hashTable2);
		}
	}

	/**
	 * Instantiates a new my int hash - using INITIAL_SIZE as the tableSize.
	 *
	 * @param mode        the mode
	 * @param load_factor the load factor
	 */
	public MyIntHash(MODE mode, double load_factor) {
		// TODO Part1:
		this(mode, load_factor, INITIAL_SIZE);
	}

	/**
	 * Initializes the provided int[] hashTable - setting all entries to -1 Note
	 * that this function will be overloaded to initialize hash tables in other
	 * modes of operation. This method should also reset size to 0!
	 *
	 * @param hashTable the hash table
	 */
	private void initHashTable(int[] hashTable) {
		// TODO Part1: Write this method
		for (int i = 0; i < tableSize; i++) {
			hashTable[i] = EMPTY;
		}
		size = 0;
	}

	/**
	 * Initializes the provided LinkedList[] hashTable - setting all entries to -1
	 * Note that this function will be overloaded to initialize hash tables in other
	 * modes of operation. This method should also reset size to 0!
	 *
	 * @param hashTable the hash table
	 */
	private void initHashTableLL(LinkedList<Integer>[] hashTable) {
		for (int i = 0; i < tableSize; i++) {
			hashTable[i] = null;
		}
		size = 0;
	}

	/**
	 * Hash fx. This is the hash function that translates the key into the index
	 * into the hash table.
	 *
	 * @param key the key
	 * @return the int
	 */
	private int hashFx(int key) {
		// TODO Part1: Write this method.
		return Math.abs(key) % tableSize;
	}

	/**
	 * Hash fx 2.
	 *
	 * @param key the key
	 * @return the int
	 */
	private int hashFx2(int key) {
		return Math.abs(key / tableSize) % tableSize;
	}

	/**
	 * Adds the key to the hash table. Note that this is a helper function that will
	 * call the required add function based upon the operating mode. However, before
	 * calling the specific add function, determine if the hash should be resized;
	 * if so, grow the hash.
	 *
	 * @param key the key
	 * @return true, if successful
	 */
	public boolean add(int key) {

		// TODO: Part2 - if adding this key would cause the the hash load to exceed the
		// load_factor, grow the hash.
		// Note that you cannot just use size in the numerator...
		// Write the code to implement this check and call growHash() if required (no
		// parameters)
		if (contains(key)) {
			return false;
		}

		double projectedLoad;
		if (mode == MODE.Cuckoo) {
			projectedLoad = (double) (size + 1) / (2 * tableSize);
		} else {
			projectedLoad = (double) (size + 1) / tableSize;
		}

		if (projectedLoad > load_factor) {
			growHash();
		}

		switch (mode) {
		case Linear:
			return add_LP(key);
		case Quadratic:
			return add_QP(key);
		case LinkedList:
			return add_LL(key);
		case Cuckoo:
			return add_Cuckoo(key);
		default:
			return false;
		}
	}

	/**
	 * Contains. Note that this is a helper function that will call the required
	 * contains function based upon the operating mode
	 *
	 * @param key the key
	 * @return true, if successful
	 */
	public boolean contains(int key) {
		switch (mode) {
		case Linear:
			return contains_LP(key);
		case Quadratic:
			return contains_QP(key);
		case LinkedList:
			return contains_LL(key);
		case Cuckoo:
			return contains_Cuckoo(key);
		default:
			return false;
		}
	}

	/**
	 * Remove. Note that this is a helper function that will call the required
	 * remove function based upon the operating mode
	 *
	 * @param key the key
	 * @return true, if successful
	 */
	public boolean remove(int key) {
		switch (mode) {
		case Linear:
			return remove_LP(key);
		case Quadratic:
			return remove_QP(key);
		case LinkedList:
			return remove_LL(key);
		case Cuckoo:
			return remove_Cuckoo(key);
		default:
			return false;
		}
	}

	/**
	 * Grow hash. Note that this is a helper function that will call the required
	 * overloaded growHash function based upon the operating mode. It will get the
	 * new size of the table, and then grow the Hash. Linear case is provided as an
	 * example....
	 */
	private void growHash() {
		int newSize = getNewTableSize(tableSize);
		switch (mode) {
		case Linear:
			growHash(hashTable1, newSize);
			break;
		case Quadratic:
			growHash(hashTable1, newSize);
			break;
		case LinkedList:
			growHash(hashTableLL, newSize);
			break;
		case Cuckoo:
			newSize = getNewTableSizeCuckoo(tableSize);
			growHashCuckoo(newSize);
			break;
		}
	}

	/**
	 * Gets the new table size cuckoo.
	 *
	 * @param startSize the start size
	 * @return the new table size cuckoo
	 */
	private int getNewTableSizeCuckoo(int startSize) {
		int candidate = startSize + 1000;
		while (!isPrime(candidate)) {
			candidate++;
		}
		return candidate;
	}

	/**
	 * Grow hash. This the specific function that will grow the hash table in Linear
	 * or Quadratic modes. This method will: 1. save the current hash table, 2.
	 * create a new version of hashTable1 3. update tableSize and size 4. add all
	 * valid entries from the old hash table into the new hash table
	 * 
	 * @param table   the table
	 * @param newSize the new size
	 */
	private void growHash(int[] table, int newSize) {
		// TODO Part2: Write this method
		int[] oldTable = table;

		hashTable1 = new int[newSize];
		tableSize = newSize;
		initHashTable(hashTable1);
		max_QP_LOOP = Math.min(tableSize / 2, MAX_QP_OFFSET);

		for (int i = 0; i < oldTable.length; i++) {
			if (oldTable[i] != EMPTY && oldTable[i] != REMOVED) {
				switch (mode) {
				case Linear:
					add_LP(oldTable[i]);
					break;
				case Quadratic:
					add_QP(oldTable[i]);
					break;
				}

			}
		}
	}

	/**
	 * Grow hash. This the specific function that will grow the hash table in Linked
	 * List modes. This method will: 1. save the current hash table, 2. create a new
	 * version of hashTable1 3. update tableSize and size 4. add all valid entries
	 * from the old hash table into the new hash table
	 * 
	 * @param table   the table
	 * @param newSize the new size
	 */
	private void growHash(LinkedList<Integer>[] table, int newSize) {
		// TODO Part2: Write this method
		LinkedList<Integer>[] oldTable = table;

		hashTableLL = new LinkedList[newSize];
		tableSize = newSize;
		initHashTableLL(hashTableLL);
		size = 0;

		for (int i = 0; i < newSize; i++) {
			hashTableLL[i] = null;
		}

		for (int i = 0; i < oldTable.length; i++) {

			if (oldTable[i] != null) {

				for (Integer key : oldTable[i]) {
					add_LL(key);
				}

			}
		}
	}

	/**
	 * Grow hash cuckoo.
	 *
	 * @param newSize the new size
	 */
	private void growHashCuckoo(int newSize) {

		int[] old1 = hashTable1;
		int[] old2 = hashTable2;

		hashTable1 = new int[newSize];
		hashTable2 = new int[newSize];

		tableSize = newSize;

		initHashTable(hashTable1);
		initHashTable(hashTable2);

		int oldSize = size;
		size = 0;

		for (int v : old1)
			if (v != EMPTY)
				add_Cuckoo(v);

		for (int v : old2)
			if (v != EMPTY)
				add_Cuckoo(v);
	}

	/**
	 * Gets the new table size. Finds the next prime number that is greater than 2x
	 * the passed in size (startSize)
	 *
	 * @param startSize the start size
	 * @return the new table size
	 */
	private int getNewTableSize(int startSize) {
		// TODO Part2: Write this method
		int candidate = startSize * 2;
		while (!isPrime(candidate)) {
			candidate++;
		}
		return candidate;
	}

	/**
	 * Checks if is prime.
	 *
	 * @param size the size
	 * @return true, if is prime
	 */
	private boolean isPrime(int size) {
		// TODO Part2: Write this method
		if (size <= 1)
			return false;
		if (size <= 3)
			return true;
		if (size % 2 == 0 || size % 3 == 0)
			return false;
		for (int i = 5; i * i <= size; i += 6) {
			if (size % i == 0 || size % (i + 2) == 0)
				return false;
		}
		return true;
	}

	/**
	 * Adds the key using the Linear probing strategy:
	 * 
	 * 1) Find the first empty slot sequentially, starting at the index from
	 * hashFx(key) 2) Update the hash table with the key 3) increment the size
	 * 
	 * If no empty slots are found, return false - this would indicate that the hash
	 * needs to grow...
	 *
	 * @param key the key
	 * @return true, if successful
	 */
	private boolean add_LP(int key) {
		// TODO Part1: Write this function
		int index = hashFx(key);
		int startIndex = index;
		int firstRemoved = -1;
		while (hashTable1[index] != EMPTY) {
			if (hashTable1[index] == key) {
				return false;
			}
			if (hashTable1[index] == REMOVED && firstRemoved == -1) {
				firstRemoved = index;
			}
			index = (index + 1) % tableSize;
			if (index == startIndex) {
				break;
			}
		}
		if (hashTable1[index] != EMPTY && firstRemoved == -1) {
			return false;
		}
		if (firstRemoved != -1) {
			hashTable1[firstRemoved] = key;
		} else {
			hashTable1[index] = key;
		}
		size++;
		return true;
	}

	/**
	 * Contains - uses the Linear Probing method to determine if the key exists in
	 * the hash A key condition is that there are no open spaces between any values
	 * with collisions, independent of where they are stored.
	 * 
	 * Starting a the index from hashFx(key), sequentially search through the hash
	 * until: a) the key matches the value at the index --> return true b) there is
	 * no valid data at the current index --> return false
	 * 
	 * If no matches found after walking through the entire table, return false
	 *
	 * @param key the key
	 * @return true, if successful
	 */
	private boolean contains_LP(int key) {
		// TODO Part1: Write this method.
		int index = hashFx(key);
		int startIndex = index;
		while (hashTable1[index] != EMPTY) {
			if (hashTable1[index] == key) {
				return true;
			}
			index = (index + 1) % tableSize;
			if (index == startIndex) {
				return false;
			}
		}
		return false;
	}

	/**
	 * Remove - uses the Linear Problem method to evict a key from the hash, if it
	 * exists A key requirement of this function is that the evicted key cannot
	 * introduce an open space if there are subsequent values which had
	 * collisions...
	 * 
	 * 1) Identify if the key exists by walking sequentially through the hash table,
	 * starting at hashFx(key) - if not return false, 2) Once the key is found at an
	 * index, the hashTable entry at that index will be marked either as REMOVED or
	 * as EMPTY. If the next incremental index is EMPTY, then the mark the removed
	 * entry as EMPTY; otherwise, mark it as removed. This is required to support
	 * the assumptions of the contains_LP method. 3) decrement size and return true.
	 *
	 * @param key the key
	 * @return true, if successful
	 */
	private boolean remove_LP(int key) {
		// TODO Part2: Write this function
		int index = hashFx(key);
		int startIndex = index;
		while (hashTable1[index] != EMPTY) {
			if (hashTable1[index] == key) {
				int nextIndex = (index + 1) % tableSize;
				if (hashTable1[nextIndex] == EMPTY) {
					hashTable1[index] = EMPTY;
				} else {
					hashTable1[index] = REMOVED;
				}
				size--;
				return true;
			}
			index = (index + 1) % tableSize;
			if (index == startIndex) {
				return false;
			}
		}
		return false;
	}

	/**
	 * Adds the key using the Quadratic probing strategy:
	 * 
	 * 1) Find the first empty slot quadratically, starting at the index from
	 * hashFx(key) 2) Update the hash table with the key 3) increment the size
	 * 
	 * If no empty slots are found, return false - this would indicate that the hash
	 * needs to grow...
	 *
	 * @param key the key
	 * @return true, if successful
	 */
	private boolean add_QP(int key) {
		int start = hashFx(key);

		for (int i = 0; i < max_QP_LOOP; i++) {
			int index = (start + i * i) % tableSize;

			if (hashTable1[index] == key) {
				return false;
			}

			if (hashTable1[index] == EMPTY || hashTable1[index] == REMOVED) {
				hashTable1[index] = key;
				size++;
				return true;
			}
		}

		growHash();
		return add_QP(key);
	}

	/**
	 * Contains - uses the Quadratic Probing method to determine if the key exists
	 * in the hash A key condition is that there are no open spaces between any
	 * values with collisions, independent of where they are stored.
	 * 
	 * Starting a the index from hashFx(key), quadratically search through the hash
	 * until: a) the key matches the value at the index --> return true b) there is
	 * no valid data at the current index --> return false
	 * 
	 * If no matches found after walking through the entire table, return false
	 *
	 * @param key the key
	 * @return true, if successful
	 */
	private boolean contains_QP(int key) {
		int start = hashFx(key);

		for (int i = 0; i < max_QP_LOOP; i++) {
			int index = (start + i * i) % tableSize;

			if (hashTable1[index] == EMPTY) {
				return false;
			}

			if (hashTable1[index] == key) {
				return true;
			}
		}

		return false;
	}

	/**
	 * Remove - uses the Quadratic Problem method to evict a key from the hash, if
	 * it exists A key requirement of this function is that the evicted key cannot
	 * introduce an open space if there are subsequent values which had
	 * collisions...
	 * 
	 * 1) Identify if the key exists by walking quadratically through the hash
	 * table, starting at hashFx(key) - if not return false, 2) Once the key is
	 * found at an index, the hashTable entry at that index will be marked either as
	 * REMOVED or as EMPTY. If the next incremental index is EMPTY, then the mark
	 * the removed entry as EMPTY; otherwise, mark it as removed. This is required
	 * to support the assumptions of the contains_LP method. 3) decrement size and
	 * return true.
	 *
	 * @param key the key
	 * @return true, if successful
	 */
	private boolean remove_QP(int key) {
		int start = hashFx(key);

		for (int i = 0; i < max_QP_LOOP; i++) {
			int index = (start + i * i) % tableSize;

			if (hashTable1[index] == EMPTY) {
				return false;
			}

			if (hashTable1[index] == key) {
				hashTable1[index] = REMOVED;
				size--;
				return true;
			}
		}

		return false;
	}

	/**
	 * Adds the key using the LinkedList probing strategy:
	 * 
	 * 1) Find the first empty slot sequentially, starting at the index from
	 * hashFx(key) 2) Update the hash table with the key 3) increment the size
	 * 
	 * If no empty slots are found, return false - this would indicate that the hash
	 * needs to grow...
	 *
	 * @param key the key
	 * @return true, if successful
	 */
	private boolean add_LL(int key) {
		// TODO Part1: Write this function
		int index = hashFx(key);

		if (hashTableLL[index] == null) {
			hashTableLL[index] = new LinkedList<>();
		}

		if (hashTableLL[index].contains(key)) {
			return false;
		}

		hashTableLL[index].add(key);
		size++;
		return true;
	}

	/**
	 * Contains - uses the LinkedList Probing method to determine if the key exists
	 * in the hash A key condition is that there are no open spaces between any
	 * values with collisions, independent of where they are stored.
	 * 
	 * Starting a the index from hashFx(key), sequentially search through the hash
	 * until: a) the key matches the value at the index --> return true b) there is
	 * no valid data at the current index --> return false
	 * 
	 * If no matches found after walking through the entire table, return false
	 *
	 * @param key the key
	 * @return true, if successful
	 */
	private boolean contains_LL(int key) {
		// TODO Part1: Write this method.
		int index = hashFx(key);

		if (hashTableLL[index] == null) {
			return false;
		}

		return hashTableLL[index].contains(key);
	}

	/**
	 * Remove - uses the LinkedList Problem method to evict a key from the hash, if
	 * it exists A key requirement of this function is that the evicted key cannot
	 * introduce an open space if there are subsequent values which had
	 * collisions...
	 * 
	 * 1) Identify if the key exists by walking sequentially through the hash table,
	 * starting at hashFx(key) - if not return false, 2) Once the key is found at an
	 * index, the hashTable entry at that index will be marked either as REMOVED or
	 * as EMPTY. If the next incremental index is EMPTY, then the mark the removed
	 * entry as EMPTY; otherwise, mark it as removed. This is required to support
	 * the assumptions of the contains_LP method. 3) decrement size and return true.
	 *
	 * @param key the key
	 * @return true, if successful
	 */
	private boolean remove_LL(int key) {
		// TODO Part2: Write this function
		int index = hashFx(key);

		if (hashTableLL[index] == null) {
			return false;
		}
		boolean removed = hashTableLL[index].remove(Integer.valueOf(key));
		if (removed) {
			size--;
			if (hashTableLL[index].isEmpty()) {
				hashTableLL[index] = null;
			}
		}
		return removed;
	}

	/**
	 * Adds the cuckoo.
	 *
	 * @param key the key
	 * @return true, if successful
	 */
	private boolean add_Cuckoo(int key) {

		int curr = key;
		boolean primary = true;

		for (int i = 0; i < tableSize; i++) {

			if (primary) {
				int idx = hashFx(curr);
				if (hashTable1[idx] == EMPTY) {
					hashTable1[idx] = curr;
					size++;
					return true;
				}
				int tmp = hashTable1[idx];
				hashTable1[idx] = curr;
				curr = tmp;
			} else {
				int idx = hashFx2(curr);
				if (hashTable2[idx] == EMPTY) {
					hashTable2[idx] = curr;
					size++;
					return true;
				}
				int tmp = hashTable2[idx];
				hashTable2[idx] = curr;
				curr = tmp;
			}

			primary = !primary;
		}

		growHash();
		return add_Cuckoo(curr);
	}

	/**
	 * Contains cuckoo.
	 *
	 * @param key the key
	 * @return true, if successful
	 */
	private boolean contains_Cuckoo(int key) {

		int pIndex = hashFx(key);
		int sIndex = hashFx2(key);

		if (hashTable1[pIndex] == key)
			return true;
		if (hashTable2[sIndex] == key)
			return true;

		return false;
	}

	/**
	 * Removes the cuckoo.
	 *
	 * @param key the key
	 * @return true, if successful
	 */
	private boolean remove_Cuckoo(int key) {

		int pIndex = hashFx(key);
		int sIndex = hashFx2(key);

		if (hashTable1[pIndex] == key) {
			hashTable1[pIndex] = EMPTY;
			size--;
			return true;
		}

		if (hashTable2[sIndex] == key) {
			hashTable2[sIndex] = EMPTY;
			size--;
			return true;
		}

		return false;
	}

	/**
	 * Gets the hash at. Returns the value of the hash at the specified index, and
	 * (if required by the operating mode) the specified offset.
	 * 
	 * Use a switch statement to implement this code. This is FOR DEBUG AND TESTING
	 * PURPOSES ONLY
	 * 
	 * @param index  the index
	 * @param offset the offset
	 * @return the value of the hash at the specified index,offset (if applicable)
	 *         as an Integer (required for LL)
	 */
	Integer getHashAt(int index, int offset) {
		// TODO Part1: as you code this project, you will add different cases.
		// for now, complete the case for Linear Probing
		switch (mode) {
		case Linear:
			return hashTable1[index];
		case Quadratic:
			return hashTable1[index];
		case LinkedList:
			if (hashTableLL[index] == null) {
				return null;
			}
			if (offset < 0 || offset >= hashTableLL[index].size()) {
				return -1;
			}
			return hashTableLL[index].get(offset);
		case Cuckoo:

			if (offset == 0)
				return hashTable1[index];

			if (offset == 1)
				return hashTable2[index];

			return -1;
		default:
			break;
		}
		return -1;
	}

	/**
	 * Gets the number of elements in the Hash.
	 *
	 * @return size
	 */
	public int size() {
		// TODO Part1: Write this method
		return size;
	}

	/**
	 * resets all entries of the hash to -1. This should reuse existing code!!
	 *
	 */
	public void clear() {
		// TODO Part1: Write this method
		switch (mode) {
		case LinkedList:
			initHashTableLL(hashTableLL);
			break;
		case Cuckoo:
			initHashTable(hashTable1);
			initHashTable(hashTable2);
			break;
		default:
			initHashTable(hashTable1);
			break;
		}
	}

	/**
	 * Returns a boolean to indicate of the hash is empty.
	 *
	 * @return ????
	 */
	public boolean isEmpty() {
		// TODO Part1: Write this method
		return size == 0;
	}

	/**
	 * return the calculated loading based upon the number of entries, size and
	 * number of hashTables.
	 * 
	 * @return a double representing the loading.
	 */
	public double getCurrLoadFactor() {
		// TODO: write this method
		if (mode == MODE.Cuckoo)
			return (double) size / (2 * tableSize);
		return (double) size / tableSize;
	}

	/**
	 * Gets the load factor.
	 *
	 * @return the load factor
	 */
	public double getLoad_factor() {
		return load_factor;
	}

	/**
	 * Sets the load factor.
	 *
	 * @param load_factor the new load factor
	 */
	public void setLoad_factor(double load_factor) {
		this.load_factor = load_factor;
	}

	/**
	 * Gets the table size.
	 *
	 * @return the table size
	 */
	public int getTableSize() {
		return tableSize;
	}

}
