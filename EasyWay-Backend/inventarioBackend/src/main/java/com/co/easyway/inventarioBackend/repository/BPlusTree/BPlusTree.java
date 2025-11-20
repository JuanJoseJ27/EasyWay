package com.co.easyway.inventarioBackend.repository.BPlusTree;

import java.io.IOException;
import java.nio.file.Path;

import com.fasterxml.jackson.databind.ObjectMapper;

public class BPlusTree<K extends Comparable<K>, V> {

    private BPlusNode<K,V> root;
    private final int order;

    public BPlusTree(int order) {
        this.order = order;
        this.root = new BPlusLeafNode<>(order);
    }

    public void insert(K key, V value) {
        BPlusLeafNode<K,V> leaf = findLeaf(key);
        leaf.insert(key, value);

        if (leaf.isOverflow()) {
            BPlusNode.SplitResult<K,V> res = leaf.split();
            BPlusInternalNode<K,V> newRoot = new BPlusInternalNode<>(order);
            newRoot.keys.add(res.key);
            newRoot.children.add(leaf);
            newRoot.children.add(res.right);
            root = newRoot;
        }
    }

    public V search(K key) {
        return findLeaf(key).search(key);
    }

    private BPlusLeafNode<K,V> findLeaf(K key) {
        BPlusNode<K,V> node = root;
        while (!node.isLeaf()) {
            node = ((BPlusInternalNode<K,V>) node).childForKey(key);
        }
        return (BPlusLeafNode<K,V>) node;
    }

    // ======== Persistencia ========
    public void save(Path file) throws IOException {
        ObjectMapper mapper = new ObjectMapper();
        mapper.writeValue(file.toFile(), this);
    }

    public static <K extends Comparable<K>, V> BPlusTree<K,V> load(
            Path file, Class<K> keyClass, Class<V> valClass, int order
    ) throws IOException {
        if (!file.toFile().exists())
            return new BPlusTree<>(order);

        ObjectMapper mapper = new ObjectMapper();
        return mapper.readValue(file.toFile(), BPlusTree.class);
    }

    public void delete(K key) {
    BPlusLeafNode<K, V> leaf = findLeaf(key);
    leaf.delete(key);
    }

}
