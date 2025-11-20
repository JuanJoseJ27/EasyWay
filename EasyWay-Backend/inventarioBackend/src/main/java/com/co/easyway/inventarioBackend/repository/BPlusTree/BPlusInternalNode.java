package com.co.easyway.inventarioBackend.repository.BPlusTree;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class BPlusInternalNode<K extends Comparable<K>, V> extends BPlusNode<K,V> {

    public List<K> keys;
    public List<BPlusNode<K,V>> children;

    public BPlusInternalNode(int order) {
        this.order = order;
        keys = new ArrayList<>();
        children = new ArrayList<>();
    }

    @Override
    public boolean isLeaf() { return false; }

    @Override
    public boolean isOverflow() {
        return children.size() > order + 1;
    }

    @Override
    public K getMaxKey() {
        return keys.get(keys.size() - 1);
    }

    public BPlusNode<K,V> childForKey(K key) {
        int pos = Collections.binarySearch(keys, key);
        int idx = pos >= 0 ? pos + 1 : -(pos + 1);
        return children.get(idx);
    }

    public void insertChild(K key, BPlusNode<K,V> rightChild) {
        int pos = Collections.binarySearch(keys, key);
        int idx = pos >= 0 ? pos + 1 : -(pos + 1);

        keys.add(idx, key);
        children.add(idx + 1, rightChild);
    }

    @Override
    public SplitResult<K,V> split() {
        int mid = keys.size() / 2;

        K midKey = keys.get(mid);

        BPlusInternalNode<K,V> right = new BPlusInternalNode<>(order);
        right.keys.addAll(keys.subList(mid + 1, keys.size()));
        right.children.addAll(children.subList(mid + 1, children.size()));

        keys = new ArrayList<>(keys.subList(0, mid));
        children = new ArrayList<>(children.subList(0, mid + 1));

        return new SplitResult<>(midKey, right);
    }
}
