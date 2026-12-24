package MyLinkedList;

public class LLNode<E> {
	LLNode<E> prev;
	LLNode<E> next;
	E data;

	public LLNode(E e) 
	{
		this.data = e;
		this.prev = null;
		this.next = null;
	}
	
	// TODO: Add a parameterized constructor that also inserts the node 
	//       in the correct location and fully connects the node with
    //       prev and next nodes.
	public LLNode(E e, LLNode<E> prev, LLNode<E> next) {
		this.data = e;
	    this.prev = prev;
	    this.next = next;

	    if (prev != null) {
	        prev.next = this;
	    }
	    if (next != null) {
	        next.prev = this;
	    }
	}

}
