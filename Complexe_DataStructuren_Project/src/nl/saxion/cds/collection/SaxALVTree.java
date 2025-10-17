package nl.saxion.cds.collection;

import nl.saxion.cds.collection.exceptions.NullNotAllowedException;

import java.util.Comparator;

public class SaxALVTree<T> extends SaxBinarySearchTree<T>{
    /**
     * Create a SaxBinarySearchTree
     * @param comparator the Comparator to compare different T's
     */
    public SaxALVTree(Comparator<T> comparator) {
        super(comparator);
    }


    @Override
    public void add(T element) {
        if (element == null) throw new NullNotAllowedException();
        root = addRecursiveAVL(root, element);
        size++;
    }

    private Node<T> addRecursiveAVL(Node<T> node, T element) {
        if (node == null) return new Node<>(element);

        int compare = comparator.compare(element, node.value);
        if (compare <= 0) {
            node.left = addRecursiveAVL(node.left, element);
        } else {
            node.right = addRecursiveAVL(node.right, element);
        }

        return balance(node);
    }



    public int height(Node<T> node) {
        if (node == null) return 0;
        return 1 + Math.max(height(node.left), height(node.right));
    }

    public int getBalance(Node<T> node) {
        if (node == null) return 0;
        return height(node.left) - height(node.right);
    }

    private Node<T> balance(Node<T> node) {
        int balance = getBalance(node);

        // LL-Case
        if (balance > 1 && getBalance(node.left) >= 0) {
            return rotateRight(node);
        }

        // RR-Case
        if (balance < -1 && getBalance(node.right) <= 0) {
            return rotateLeft(node);
        }

        // LR-Case
        if (balance > 1 && getBalance(node.left) < 0) {
            node.left = rotateLeft(node.left);
            return rotateRight(node);
        }

        // RL-Case
        if (balance < -1 && getBalance(node.right) > 0) {
            node.right = rotateRight(node.right);
            return rotateLeft(node);
        }

        return node;
    }


    private Node<T> rotateRight(Node<T> y) {
        Node<T> x = y.left;
        Node<T> T2 = x.right;

        x.right = y;
        y.left = T2;

        return x;
    }

    private Node<T> rotateLeft(Node<T> x) {
        Node<T> y = x.right;
        Node<T> T2 = y.left;

        y.left = x;
        x.right = T2;

        return y;
    }

}
