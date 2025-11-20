package com.co.easyway.inventarioBackend.repository.BPlusTree;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class BPlusLeafNode<K extends Comparable<K>, V> extends BPlusNode<K,V> {

    public List<K> keys;
    public List<V> values;
    public BPlusLeafNode<K,V> next;

    public BPlusLeafNode(int order) {
        this.order = order;
        keys = new ArrayList<>();
        values = new ArrayList<>();
    }

    @Override
    public boolean isLeaf() { return true; }

    @Override
    public boolean isOverflow() {
        return keys.size() > order;
    }

    @Override
    public K getMaxKey() {
        return keys.get(keys.size() - 1);
    }

    public V search(K key) {
        int pos = Collections.binarySearch(keys, key);
        return pos >= 0 ? values.get(pos) : null;
    }

    public void insert(K key, V value) {
        int pos = Collections.binarySearch(keys, key);
        if (pos >= 0) {
            values.set(pos, value);
        } else {
            pos = -(pos + 1);
            keys.add(pos, key);
            values.add(pos, value);
        }
    }

    public void delete(K key) {
    for (int i = 0; i < keys.size(); i++) {
        if (keys.get(i).compareTo(key) == 0) {
            keys.remove(i);
            values.remove(i);
            return;
        }
    }
}


    @Override
    public SplitResult<K,V> split() {
        int mid = keys.size() / 2;

        BPlusLeafNode<K,V> right = new BPlusLeafNode<>(order);
        right.keys.addAll(keys.subList(mid, keys.size()));
        right.values.addAll(values.subList(mid, values.size()));

        keys = new ArrayList<>(keys.subList(0, mid));
        values = new ArrayList<>(values.subList(0, mid));

        right.next = this.next;
        this.next = right;

        return new SplitResult<>(right.keys.get(0), right);
    }
}


