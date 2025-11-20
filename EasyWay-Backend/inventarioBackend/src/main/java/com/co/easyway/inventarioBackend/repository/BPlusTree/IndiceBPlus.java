package com.co.easyway.inventarioBackend.repository.BPlusTree;

public class IndiceBPlus<K extends Comparable<K>, V> {

    private final BPlusTree<K, V> tree;

    public IndiceBPlus(int order) {
        this.tree = new BPlusTree<>(order);
    }

    public void put(K key, V value) {
        tree.insert(key, value);
    }

    public V get(K key) {
        return tree.search(key);
    }

    public boolean exists(K key) {
        return tree.search(key) != null;
    }
}
