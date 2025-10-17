package nl.saxion.cds.collection;

import nl.saxion.cds.collection.exceptions.ElementNotFoundException;
import nl.saxion.cds.collection.exceptions.NullNotAllowedException;

import java.util.Comparator;
import java.util.Iterator;

/**
 * A binary search tree, in which each element is stored in a node, which can reference to a left
 * child node and a right child node and where the element of the left child (if any) is smaller or
 * equal than that the element of the parent node while the element of the right child (if any) node
 * is always bigger.
 *
 * @param <T> the type of elements to store
 */
public class SaxBinarySearchTree<T> implements SaxCollection<T> {
    protected final Comparator<T> comparator;
    protected Node<T> root;
    protected int size;

    protected static class Node<T>{
        T value;
        Node<T> left, right;

        public Node(T value){
            this.value = value;
        }


        public String graphViz(){
            assert value != null;
            StringBuilder sb = new StringBuilder();
            sb.append(String.format("\"%d\"[label=\"" + value + "\"]\n", hashCode()));
            if(left != null){
                sb.append(String.format("\"%d\" -> \"%d\"\n", hashCode(), left.hashCode()));
                sb.append(left.graphViz());
            }
            if(right != null){
                sb.append(String.format("\"%d\" -> \"%d\"\n", hashCode(), right.hashCode()));
                sb.append(right.graphViz());
            }
            return sb.toString();
        }
    }

    /**
     * Create a SaxBinarySearchTree
     *
     * @param comparator the Comparator to compare different T's
     */
    public SaxBinarySearchTree(Comparator<T> comparator) {
        this.comparator = comparator;
    }

    // *** SaxCollection methods ***

    @Override
    public int getSize() {
        return size;
    }

    @Override
    public void clear() {
        root = null;
        size = 0;
    }

    @IgnoreCoverage
    @Override
    public String graphViz(String name) {
        StringBuilder sb = new StringBuilder();
        sb.append("digraph " + name + " {\n");
        if(root != null){
            sb.append(root.graphViz());
        }
        sb.append("}\n");
        return sb.toString();
    }

    @Override
    public String toString() {
        return defaultToString();
    }

    @Override
    public Iterator<T> iterator() {
        var iterator = new Iterator<T>() {
            private final SaxStack<Node<T>> stack = new SaxStack<>();


            @Override
            public boolean hasNext() {
                return (stack.getSize() != 0);
            }

            @Override
            public T next() {
                Node<T> currentNode = stack.pop();
                for (var node = currentNode.right; node != null; node = node.left) {
                    stack.push(node);
                }
                return currentNode.value;
            }
        };
        for(var node = root; node != null; node = node.left){
            iterator.stack.push(node);
        }
        return iterator;
    }


    public void add(T element) throws NullNotAllowedException {
            if(element == null) throw new NullNotAllowedException();
            root = addRecursive(root, element);
            size++;
    }

    /*De reden dat ik dit recursion doe is omdat ik het leesbaarder vind*/
    private Node<T> addRecursive(Node<T> node, T element) {
        if(node == null) return new Node<>(element);

        int compare = comparator.compare(element, node.value);
        if(compare <= 0){
            node.left = addRecursive(node.left, element);
        }else{
            node.right = addRecursive(node.right, element);
        }
        return node;
    }

    /**
     * Removes the provided element from this binary search tree.
     *
     * @param element the element to remove.
     * @throws ElementNotFoundException if the element is not found.
     */
    public void remove(T element) throws ElementNotFoundException, NullNotAllowedException {
        if(element == null) throw new  NullNotAllowedException();
        if(!contains(element)) throw new   ElementNotFoundException("Element not found");
        root = removeRecursion(root, element);
        size--;
    }

    private Node<T> removeRecursion(Node<T> node, T element) {
        if(node == null) return node;


        int compare = comparator.compare(element, node.value);
        if(compare < 0){
            node.left = removeRecursion(node.left, element);
        }
        else if(compare > 0){
            node.right = removeRecursion(node.right, element);
        }else{
            if(node.left == null) return node.right;
            if(node.right == null) return node.left;

            Node<T> minNode = findMin(node.right);
            node.value = minNode.value;
            node.right = removeRecursion(node.right, minNode.value);
        }
        return node;
    }

    private Node<T> findMin(Node<T> node) {
        while(node.left != null) node = node.left;
        return node;
    }

    /**
     * Use comparator to find an element.
     *
     * @param element element to search for
     * @return if the element is found (node with an element which compare as 0)
     */
    public boolean contains(T element) {
        Node<T> current = root;
        while (current != null) {
            int compare = comparator.compare(element, current.value);
            if (compare == 0) {
                return true;
            }
            if (compare < 0) {
                current = current.left;
            } else {
                current = current.right;
            }
        }
        return false;
    }

    /**
     * Determine the longest path (number of edges) from the root to a leaf.
     *
     * @return counted edges
     */
    public int getHeight() {
        if (root == null) return -1;

        SaxQueue<Node<T>> queue = new SaxQueue<>();
        queue.push(root);

        int height = -1;

        while (queue.getSize() > 0) {
            int levelSize = queue.getSize();

            for (int i = 0; i < levelSize; i++) {
                Node<T> current = queue.pop();
                if (current.left != null) queue.push(current.left);
                if (current.right != null) queue.push(current.right);
            }
            height++;
        }
        return height;
    }

    /**
     * Determine if every node in the tree is balanced i.e. difference in height of
     * the child nodes of every node is no more than 1.
     *
     * @return if the BST is balanced or not.
     */
    public boolean isBalanced() {
        return checkBalanced(root) != -1;
    }

    private int checkBalanced(Node<T> node) {
        if (node == null) {
            return 0;
        }

        // hoogte van de linkersubboom
        int left = checkBalanced(node.left);
        if (left == -1) {
            return -1;
        }

        // hoogte van de rechtersubboom
        int right = checkBalanced(node.right);
        if (right == -1) {
            return -1;
        }

        // verschil in hoogte berekenen
        int difference;
        if (left > right) {
            difference = left - right;
        } else {
            difference = right - left;
        }

        if (difference > 1) {
            return -1;
        }

        // grootste van left en right bepalen
        int maxChildHeight;
        if (left > right) {
            maxChildHeight = left;
        } else {
            maxChildHeight = right;
        }

        // huidige hoogte = 1 + grootste kindhoogte
        int currentHeight = 1 + maxChildHeight;
        return currentHeight;
    }
}
