package nl.saxion.cds.collection;

import org.w3c.dom.Node;

public class SaxListNode<T> {
    T data;
    SaxListNode<T> next;
    SaxListNode<T> prev;

    public SaxListNode(T data){
        this.data = data;
        this.next = null;
        this.prev = null;
    }

    public T getData() {
        return data;
    }

    public void setData(T data) {
        this.data = data;
    }

    public SaxListNode<T> getNext() {
        return next;
    }

    public void setNext(SaxListNode<T> next) {
        this.next = next;
    }

    public SaxListNode<T> getPrev() {
        return prev;
    }

    public void setPrev(SaxListNode<T> prev) {
        this.prev = prev;
    }


}
