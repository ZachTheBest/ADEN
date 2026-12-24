package genericqueue;
import java.util.LinkedList;
import java.util.ListIterator;
import java.util.NoSuchElementException;

/**
 * The Class GenericQueue.
 *
 * @param <E> the element type
 */
public class GenericQueue<E> {
	
	/** The max queue size - MUST BE INITIALIZED IN THE CONSTRUCTOR */
	private final int MAX_QUEUE_SIZE;

	/** The default max queue size */
	private final int DEFAULT_QUEUE_SIZE=20;

	/** The queue. */
	private LinkedList<E> queue = new LinkedList<>();

	/**
	 * Instantiates a new generic queue with a default size of 20
	 */
	public GenericQueue() {		
		// TODO: Write the constructor for GenericQueue with a default size
		this.MAX_QUEUE_SIZE = DEFAULT_QUEUE_SIZE;
	}

	/**
	 * Instantiates a new generic queue of the specified size
	 *
	 * @param qSize - the size of the queue
	 */
	public GenericQueue(int qSize) {		
		// TODO: Write the constructor for GenericQueue with a user-specified size
		this.MAX_QUEUE_SIZE = qSize;
	}

	/**
	 * Adds an object to the queue
	 *
	 * @param o the object to add to the end of the queue
	 * @return true, if successful
	 * @throws IllegalStateException if the queue is full
	 */
	public boolean add (E o) throws IllegalStateException {
		// TODO: Write this method
		if (queue.size() >= MAX_QUEUE_SIZE) {
            throw new IllegalStateException("Queue full");
        }
        queue.addLast(o);
        return true;
	}

	/**
	 * Removes and returns the object at the head of the queue.
	 *
	 * @return the removed object.
	 * @throws NoSuchElementException if the queue is empty
	 */
	public E remove() throws NoSuchElementException {
		// TODO: Write this method
		if (queue.isEmpty()) {
            throw new NoSuchElementException("Queue empty");
        }
        return queue.removeFirst();
	}

	/**
	 * Returns the object at the head of the queue but does not remove it.
	 *
	 * @return the object at the head of the queue
	 * @throws NoSuchElementException if the queue is empty
	 */
	public E element() throws NoSuchElementException {	
		// TODO: Write this method
		if (queue.isEmpty()) {
            throw new NoSuchElementException("Queue empty");
        }
        return queue.getFirst();
	}

	/**
	 * Offer - adds the object to the end of the queue, if possible
	 *
	 * @param o the object to add to the queue
	 * @return true, if the add is successful; false, if the queue is already full
	 */
	public boolean offer (E o) {
		// TODO: Write this method
		if (queue.size() >= MAX_QUEUE_SIZE) {
            return false;
        }
        queue.addLast(o);
        return true;
	}

	/**
	 * Poll - removes and returns the object at the head of the queue. 
	 *
	 * @return the object that was at the head of the queue or null if the queue is empty
	 */
	public E poll() {
		// TODO: Write this method
		if (queue.isEmpty()) {
            return null;
        }
        return queue.removeFirst();
	}

	/**
	 * Peek - returns the object at the head of the queue.
	 *
	 * @return the object at the head of the queue or null if the queue is empty
	 */
	public E peek() {	
		// TODO: Write this method
		if (queue.isEmpty()) {
            return null;
        }
        return queue.getFirst();
	}

	/**
	 * Checks if the queue is empty.
	 *
	 * @return true, if queue is empty; false if the queue is not empty
	 */
	public boolean isEmpty() {
		// TODO: Write this method
		return queue.isEmpty();
	}

	/**
	 * Size - returns the number of objects currently in the queue.
	 *
	 * @return the int
	 */
	public int size() {
		// TODO: Write this method
		return queue.size();
	}
	
	/**
	 * To string. Uses an iterator to non-destructively look at the contents of the queue.
	 *
	 * @return the string
	 */
	// Do NOT TOUCH THIS!!
	@Override
	public String toString() {
		String str = "queue: [";
		ListIterator<E> list = queue.listIterator(0);
		if (list != null) {
			while (list.hasNext()) {
				str += list.next();
				if (list.hasNext()) str += ",";
			}
		}
		str += "]";
		return str;
	}

}
