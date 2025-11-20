package com.co.easyway.inventarioBackend.repository.BPlusTree;

public abstract class BPlusNode<K extends Comparable<K>, V> {
    protected int order;

    public abstract boolean isLeaf();
    public abstract boolean isOverflow();
    public abstract K getMaxKey();
    public abstract SplitResult<K, V> split();

    public static class SplitResult<K extends Comparable<K>, V> {
        public K key;
        public BPlusNode<K, V> right;

        public SplitResult(K key, BPlusNode<K, V> right) {
            this.key = key;
            this.right = right;
        }
    }
}


