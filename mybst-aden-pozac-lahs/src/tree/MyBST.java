package tree;

import java.util.LinkedList;
import java.util.Queue;

// TODO: Auto-generated Javadoc
//Note: You will need to uncomment this when we implement Level-Order traversal
//import java.util.LinkedList;
//import java.util.Queue;

// TODO: Auto-generated Javadoc
/**
 * The Class MyBST.
 *
 * @param <E> the element type
 */
public class MyBST<E extends Comparable<E>> {

	/** The root of the BST. */
	private BSTNode<E> root;

	/** The size of the BST. */
	int size;

	/** The BST contents as a string in order of the selected traversal methods. */
	String strOrder;

	// =================================================================================
	// Part 1 - code and validate the insert and search methods,
	// as well as the recursive traversals
	// =================================================================================

	/**
	 * Instantiates a new MyBST .
	 */
	public MyBST() {
		// TODO: Complete this constructor
		root = null;
		size = 0;
		strOrder = "";
	}

	/**
	 * Gets the root.
	 *
	 * @return the root node of the Binary Search Tree
	 */
	public BSTNode<E> getRoot() {
		// TODO: Write this method
		return root;
	}

	/**
	 * Gets the size of the Binary Search Tree.
	 *
	 * @return the size of the Binary Search Tree
	 */
	public int getSize() {
		// TODO: Write this method
		return size;
	}

	/**
	 * Insert.
	 *
	 * @param e the element to insert into the BST
	 * @return true, if successful; false if e already exists in the BST or if e is
	 *         null.
	 */
	public boolean insert(E e) {
		// TODO: Write the insert method. Refer to the pseudocode in the
		// slides to help you if needed.
		if (e == null) {
			return false;
		}
		if (root == null) {
			root = new BSTNode<E>(e, null);
		} else {
			BSTNode<E> runner = root;
			while ((e.compareTo(runner.getData()) < 0 && runner.hasLeft())
					|| (e.compareTo(runner.getData()) > 0 && runner.hasRight())) {
				if (e.compareTo(runner.getData()) < 0)
					runner = runner.getLeftChild();
				else if (e.compareTo(runner.getData()) > 0)
					runner = runner.getRightChild();
			}
			if (e.compareTo(runner.getData()) < 0)
				runner.setLeftChild(new BSTNode<>(e, runner));
			else if (e.compareTo(runner.getData()) > 0)
				runner.setRightChild(new BSTNode<>(e, runner));
			else
				return false;
		}
		size++;
		return true;
	}

	/**
	 * Search the BST.
	 *
	 * @param e the element to search for
	 * @return true, if the element was found in the list...
	 */
	public boolean search(E e) {
		// TODO: Write the search method. Refer to the pseudocode in the
		// slides to help you if needed.
		if (root == null)
			return false;
		BSTNode<E> runner = root;
		while ((e.compareTo(runner.getData()) < 0 && runner.hasLeft())
				|| (e.compareTo(runner.getData()) > 0 && runner.hasRight())) {
			if (e.compareTo(runner.getData()) < 0)
				runner = runner.getLeftChild();
			else if (e.compareTo(runner.getData()) > 0)
				runner = runner.getRightChild();
		}
		return e.compareTo(runner.getData()) == 0;
	}

	/**
	 * Helper method used to get strOrder (the order of elements encountered .
	 * during one of the traversals) for testing/debug purposes.
	 *
	 * @return the str order
	 */
	public String getStrOrder() {
		return (strOrder);
	}

	/**
	 * Preorder - traverse the BST using the preorder search algorithm. This should
	 * be written recursively, and will require two overloaded methods: a public
	 * version that starts the recursive traversal, and a private version that
	 * actually executes the traversal.
	 */
	public void preorder() {
		// TODO: Write this method
		strOrder = "";
		if (root == null)
			return;
		preorder(root);
	}

	/**
	 * Preorder traversal - process node, then left then right. Update strOrder with
	 * node.getData() when processed
	 *
	 * @param node the node
	 */
	private void preorder(BSTNode<E> node) {
		// TODO: write the private preorder recursive method
		strOrder += node.getData() + ",";
		if (node.hasLeft())
			preorder(node.getLeftChild());
		if (node.hasRight())
			preorder(node.getRightChild());
	}

	/**
	 * Inorder - traverse the BST using the inorder search algorithm. This should be
	 * written recursively, and will require two overloaded methods: a public
	 * version that starts the recursive traversal, and a private version that
	 * actually executes the traversal.
	 */
	public void inorder() {
		// TODO: Write this method
		strOrder = "";
		if (root == null)
			return;
		inorder(root);
	}

	/**
	 * Inorder traversal - process left, then node then right. Update strOrder with
	 * node.getData() when processed
	 *
	 * @param node the node being traversed
	 */
	private void inorder(BSTNode<E> node) {
		// TODO: write the private postorder recursive method
		if (node.hasLeft())
			inorder(node.getLeftChild());
		strOrder += node.getData() + ",";
		if (node.hasRight())
			inorder(node.getRightChild());
	}

	/**
	 * Postorder - traverse the BST using the postorder search algorithm. This
	 * should be written recursively, and will require two overloaded methods: a
	 * public version that starts the recursive traversal, and a private version
	 * that actually executes the traversal.
	 */
	public void postorder() {
		strOrder = "";
		if (root == null)
			return;
		postorder(root);
		// TODO: Write this method
	}

	/**
	 * Postorder traversal - process left, then right then node. Update strOrder
	 * with node.getData() when processed
	 *
	 * @param node the node being traversed
	 */
	private void postorder(BSTNode<E> node) {
		// TODO: write the private postorder recursive method
		if (node.hasLeft())
			postorder(node.getLeftChild());
		if (node.hasRight())
			postorder(node.getRightChild());
		strOrder += node.getData() + ",";
	}

	// =================================================================================
	// Part 2: DO NOT WORK ON THIS until assigned...
	// =================================================================================
	/**
	 * Levelorder. Processes the nodes of a binary tree by level, starting at the
	 * root. Note that this is not recursive. Update strOrder when a node is removed
	 * from the queue.
	 */
	public void levelorder() {
		strOrder = "";
		// TODO: write the levelorder method
		Queue<BSTNode<E>> levelQ = new LinkedList<BSTNode<E>>();
		levelQ.add(root);
		while (!levelQ.isEmpty()) {
			BSTNode<E> node = levelQ.element();
			levelQ.remove();
			if (node != null) {
				strOrder += node.getData() + ",";
				levelQ.add(node.getLeftChild());
				levelQ.add(node.getRightChild());
			}
		}
	}

	/**
	 * Returns the BSTNode whose data contains the given element.
	 *
	 * @param e the element to be matched
	 * @return the matching BSTNode if element was found; null otherwise.
	 */
	private BSTNode<E> getMatchingNode(E e) {
		// TODO: write this method - should be similar to search except that it
		// returns a BSTNode
		if (root == null)
			return null;
		BSTNode<E> runner = root;
		while ((e.compareTo(runner.getData()) < 0 && runner.hasLeft())
				|| (e.compareTo(runner.getData()) > 0 && runner.hasRight())) {
			if (e.compareTo(runner.getData()) < 0)
				runner = runner.getLeftChild();
			else if (e.compareTo(runner.getData()) > 0)
				runner = runner.getRightChild();
		}
		if (e.compareTo(runner.getData()) == 0) {
			return runner;
		}
		return null;
	}

	/**
	 * Connect to parent node to the child node in both directions. Must handle the
	 * case where the parent is null - connect to root Must handle the case where
	 * the child is null and NOT attempt to set the parent of the child!
	 *
	 * @param left   - if true, connect the child to parent->left, otherwise
	 *               parent->right
	 * @param parent the parent
	 * @param child  the child
	 */
	private void connectToParent(boolean left, BSTNode<E> parent, BSTNode<E> child) {
		// TODO: write this method
		// parent null => connect at root
		if (parent == null) {
			root = child;
			if (child != null)
				child.setParent(null);
			return;
		}
		if (left)
			parent.setLeftChild(child);
		else
			parent.setRightChild(child);
		if (child != null)
			child.setParent(parent);
	}

	/**
	 * Finds left-most node in the right child of the specified node.
	 *
	 * @param node the node
	 * @return the BST node
	 */
	private BSTNode<E> findLeftMostNode(BSTNode<E> node) {
		// TODO: write this method
		if (node == null) {
			return null;
		}
		BSTNode<E> runner = node;
		while (runner.hasLeft()) {
			runner = runner.getLeftChild();
		}
		return runner;
	}

	/**
	 * Case 23.
	 *
	 * @param node   the node
	 * @param parent the parent
	 * @return true, if successful
	 */
	private boolean case2(BSTNode<E> node, BSTNode<E> parent) {
		if (node.hasLeft() ^ node.hasRight()) {
			BSTNode<E> child = node.hasLeft() ? node.getLeftChild() : node.getRightChild();

			if (parent == null) {
				root = child;
				child.setParent(null);
			} else if (parent.getLeftChild() == node) {
				connectToParent(true, parent, child);
			} else {
				connectToParent(false, parent, child);
			}

			node.setParent(null);
			node.setLeftChild(null);
			node.setRightChild(null);

			size--;
			return true;
		}
		return false;
	}

	/**
	 * Case 3.
	 *
	 * @param node the node
	 * @param parent the parent
	 */
	private void case3(BSTNode<E> node, BSTNode<E> parent) {
		// Case 3a/3b: two children
		BSTNode<E> lmNode = findLeftMostNode(node.getRightChild());
		BSTNode<E> lmParent = lmNode.getParent();

		if (lmParent != node) {
			connectToParent(true, lmParent, lmNode.getRightChild());
			lmNode.setRightChild(node.getRightChild());
			if (lmNode.getRightChild() != null)
				lmNode.getRightChild().setParent(lmNode);
		}
		// Case 3a: lmNode == node.right, its right subtree is already correct
		lmNode.setLeftChild(node.getLeftChild());
		if (lmNode.getLeftChild() != null)
			lmNode.getLeftChild().setParent(lmNode);

		if (parent == null) {
			root = lmNode;
			lmNode.setParent(null);
		} else if (parent.getLeftChild() == node) {
			connectToParent(true, parent, lmNode);
		} else {
			connectToParent(false, parent, lmNode);
		}
	}

	/**
	 * Remove the BST node that contains the supplied element.
	 *
	 * @param e the element to be searched for in the BST
	 * @return true if the element was found and deleted; false otherwise
	 */
	public boolean remove(E e) {
		// TODO: write this method. Refer to the slides to review all cases
		// that must be handled. Use the helper methods above to simplify
		// your code.
		BSTNode<E> node = getMatchingNode(e);

		// Case 0: not found
		if (node == null)
			return false;

		BSTNode<E> parent = node.getParent();

		// Case 1: leaf
		if (!node.hasLeft() && !node.hasRight()) {
			if (parent == null) {
				root = null;
			} else if (parent.getLeftChild() == node) {
				connectToParent(true, parent, null);
			} else {
				connectToParent(false, parent, null);
			}
			node.setParent(null);
			size--;
			return true;
		}

		if (case2(node, parent)) {
			return true;
		}
		case3(node, parent);

		// fully detach node (slides mention nulling pointers)
		node.setParent(null);
		node.setLeftChild(null);
		node.setRightChild(null);

		size--;
		return true;
	}
}
