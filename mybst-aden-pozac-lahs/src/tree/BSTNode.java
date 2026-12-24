package tree;

// TODO: Auto-generated Javadoc
/**
 * The Class BSTNode. This is a Generic Binary Search Tree, and includes the methods for operating on 
 * that tree
 *
 * @param <E> the element type
 */
public class BSTNode<E> {
	
	/** The data that this node contains. */
	private E data;
	
	/** The parent of this node; null if this node is the root. */
	private BSTNode<E> parent;
	
	/** The left child of this node, if it exists. */
	private BSTNode<E> left;
	
	/** The right child of this node, if it exists. */
	private BSTNode<E> right;
	
	
	/**
	 * Instantiates a new BST node.
	 *
	 * @param e the data element
	 * @param parent the parent
	 */
	public BSTNode(E e, BSTNode<E> parent) {
		// TODO: Complete the constructor
		data = e;
		this.parent = parent;
		left = null;
		right = null;
	}

	/**
	 * Gets the data.
	 *
	 * @return the data
	 */
	E getData() {
		// TODO: Complete this method
		return data;
	}
	
	/**
	 * Sets the data.
	 *
	 * @param data the new data
	 */
	void setData(E data) {
		// TODO: Complete this method
		data = this.data;
	}
	
	/**
	 * Sets the parent to node
	 *
	 * @param node the new parent
	 */
	void setParent(BSTNode<E> node) {
		// TODO: Complete this method
		parent = node;
	}
	
	/**
	 * Gets the parent node
	 *
	 * @return the parent
	 */
	BSTNode<E> getParent() {
		// TODO: Complete this method
		return parent;
	}
	
	/**
	 * Gets the left child.
	 *
	 * @return the left child
	 */
	 BSTNode<E> getLeftChild() {
		// TODO: Complete this method
		return left;
	}

	/**
	 * Gets the right child.
	 *
	 * @return the right child
	 */
	BSTNode<E> getRightChild() {
		// TODO: Complete this method
		return right;
	}
	
	/**
	 * Sets the left child to the passed in node.
	 *
	 * @param node the new left child
	 */
	void setLeftChild(BSTNode<E> node) {
		// TODO: Complete this method
		left = node;
	}
	
	/**
	 * Sets the right child to the passed in node.
	 *
	 * @param node the new right child
	 */
	void setRightChild(BSTNode<E> node) {
		// TODO: Complete this method
		right = node;
	}
	
	
	/**
	 * Creates and initializes a new left child.
	 *
	 * @param element the new left child
	 */
	void addLeftChild(E element) {
		// TODO: Complete this method
		left = new BSTNode<E>(element, this);
	}

	/**
	 * Creates and initializes a new right child.
	 *
	 * @param element the new right child
	 */
	void addRightChild(E element) {
		// TODO: Complete this method
		right = new BSTNode<E>(element, this);
	}
	
	/**
	 * Checks if the current node is a leaf node.
	 *
	 * @return true, if is leaf
	 */
	boolean isLeaf() {
		// TODO: Complete this method
		return (left == null && right == null);
	}
	
	/**
	 * Checks if the current node has a left child
	 *
	 * @return true, if the current node has a left child; otherwise false
	 */
	boolean hasLeft() {
		// TODO: Complete this method
		return left != null;
	}

	/**
	 * Checks for right.
	 *
	 * @return true, if the current node has a right child; otherwise false
	 */
	boolean hasRight() {
		// TODO: Complete this method
		return right != null;
	}
}
