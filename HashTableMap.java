import java.util.LinkedList;
import java.util.NoSuchElementException;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Hash table implementation that uses chaining with linked lists
 * to resolve collisions.
 */
public class HashTableMap<KeyType, ValueType> implements MapADT<KeyType, ValueType> {

    /**
     * Stores a single key-value pair.
     */
    protected class Pair {

        public KeyType key;
        public ValueType value;

        public Pair(KeyType key, ValueType value) {
            this.key = key;
            this.value = value;
        }
    }

    // required table field
    protected LinkedList<Pair>[] table = null;

    // tracks number of key-value pairs stored in the hash table
    private int size;

    /**
     * Creates a new hash table with the specified starting capacity.
     *
     * @param capacity initial capacity of the hash table
     * @throws IllegalArgumentException if capacity is less than 1
     */
    @SuppressWarnings("unchecked")
    public HashTableMap(int capacity) {
        if (capacity < 1) {
            throw new IllegalArgumentException("Capacity must be at least 1.");
        }
        table = (LinkedList<Pair>[]) new LinkedList[capacity];
        size = 0;
    }

    /**
     * Creates a new hash table with default capacity 8.
     */
    public HashTableMap() {
        this(8);
    }

    /**
     * Computes the array index for a key.
     *
     * @param key key to hash
     * @return index where that key belongs
     */
    private int getIndex(KeyType key) {
        int hash = key.hashCode();
        if (hash < 0) {
            hash = -hash;
        }
        if (hash < 0) { // handles Integer.MIN_VALUE case
            hash = 0;
        }
        return hash % table.length;
    }

    /**
     * Doubles the table capacity and rehashes all existing key-value pairs.
     */
    @SuppressWarnings("unchecked")
    private void resize() {
        LinkedList<Pair>[] oldTable = table;
        table = (LinkedList<Pair>[]) new LinkedList[oldTable.length * 2];
        int oldSize = size;
        size = 0;

        for (int i = 0; i < oldTable.length; i++) {
            if (oldTable[i] != null) {
                for (Pair pair : oldTable[i]) {
                    int newIndex = getIndex(pair.key);
                    if (table[newIndex] == null) {
                        table[newIndex] = new LinkedList<Pair>();
                    }
                    table[newIndex].add(new Pair(pair.key, pair.value));
                    size++;
                }
            }
        }

        size = oldSize;
    }

    /**
     * Inserts a key-value pair into the hash table.
     *
     * @param key key to insert
     * @param value value to associate with key
     * @return false if the key already exists, true otherwise
     */
    @Override
    public boolean put(KeyType key, ValueType value) {
        int index;
        LinkedList<Pair> chain;

        if (key == null) {
            throw new NullPointerException("Null keys are not allowed.");
        }

        index = getIndex(key);

        if (table[index] == null) {
            table[index] = new LinkedList<Pair>();
        }

        chain = table[index];

        for (Pair pair : chain) {
            if (pair.key.equals(key)) {
                return false;
            }
        }

        chain.add(new Pair(key, value));
        size++;

        if ((double) size / table.length >= 0.75) {
            resize();
        }

        return true;
    }

    /**
     * Checks whether the table contains the given key.
     *
     * @param key key to search for
     * @return true if key exists, false otherwise
     */
    @Override
    public boolean containsKey(KeyType key) {
        int index;

        if (key == null) {
            return false;
        }

        index = getIndex(key);

        if (table[index] == null) {
            return false;
        }

        for (Pair pair : table[index]) {
            if (pair.key.equals(key)) {
                return true;
            }
        }

        return false;
    }

    /**
     * Returns the value associated with a given key.
     *
     * @param key key to look up
     * @return value associated with key
     * @throws NoSuchElementException if key is not found
     */
    @Override
    public ValueType get(KeyType key) throws NoSuchElementException {
        int index;

        if (key == null) {
            throw new NoSuchElementException("Key not found.");
        }

        index = getIndex(key);

        if (table[index] != null) {
            for (Pair pair : table[index]) {
                if (pair.key.equals(key)) {
                    return pair.value;
                }
            }
        }

        throw new NoSuchElementException("Key not found.");
    }

    /**
     * Removes the key-value pair associated with the given key.
     *
     * @param key key to remove
     * @return removed value, or null if key was not found
     */
    @Override
    public ValueType remove(KeyType key) {
        int index;

        if (key == null) {
            return null;
        }

        index = getIndex(key);

        if (table[index] == null) {
            return null;
        }

        for (int i = 0; i < table[index].size(); i++) {
            Pair pair = table[index].get(i);
            if (pair.key.equals(key)) {
                table[index].remove(i);
                size--;
                return pair.value;
            }
        }

        return null;
    }

    /**
     * Removes all key-value pairs from the table.
     */
    @Override
    public void clear() {
        for (int i = 0; i < table.length; i++) {
            table[i] = null;
        }
        size = 0;
    }

    /**
     * Returns the number of stored key-value pairs.
     *
     * @return current size
     */
    @Override
    public int getSize() {
        return size;
    }

    /**
     * Returns the current table capacity.
     *
     * @return current capacity
     */
    @Override
    public int getCapacity() {
        return table.length;
    }

    /**
     * Tests constructor behavior, default capacity, custom capacity,
     * and invalid capacity handling.
     */
    @Test
    public void testConstructors() {
        // create a map with the default constructor
        HashTableMap<String, Integer> defaultMap = new HashTableMap<String, Integer>();
        assertEquals(8, defaultMap.getCapacity());
        assertEquals(0, defaultMap.getSize());

        // create a map with a custom capacity
        HashTableMap<String, Integer> customMap = new HashTableMap<String, Integer>(12);
        assertEquals(12, customMap.getCapacity());
        assertEquals(0, customMap.getSize());

        // verify that invalid capacities throw an exception
        assertThrows(IllegalArgumentException.class, () -> {
            new HashTableMap<String, Integer>(0);
        });
    }

    /**
     * Tests put, containsKey, get, and duplicate key handling.
     */
    @Test
    public void testPutGetContainsDuplicate() {
        // create a fresh hash table
        HashTableMap<String, Integer> map = new HashTableMap<String, Integer>(8);

        // insert two unique key-value pairs
        assertTrue(map.put("A", 1));
        assertTrue(map.put("B", 2));

        // inserting a duplicate key should fail
        assertFalse(map.put("A", 99));

        // verify containsKey works correctly
        assertTrue(map.containsKey("A"));
        assertTrue(map.containsKey("B"));
        assertFalse(map.containsKey("C"));

        // verify get returns the correct values
        assertEquals(1, map.get("A"));
        assertEquals(2, map.get("B"));

        // size should only count unique keys
        assertEquals(2, map.getSize());
    }

    /**
     * Tests collision handling through chaining.
     */
    @Test
    public void testCollisionHandling() {
        // capacity 4 makes 1, 5, and 9 collide
        HashTableMap<Integer, String> map = new HashTableMap<Integer, String>(4);

        // add several colliding keys
        assertTrue(map.put(1, "one"));
        assertTrue(map.put(5, "five"));
        assertTrue(map.put(9, "nine"));

        // verify all colliding keys are still retrievable
        assertEquals("one", map.get(1));
        assertEquals("five", map.get(5));
        assertEquals("nine", map.get(9));

        // verify all keys are present
        assertTrue(map.containsKey(1));
        assertTrue(map.containsKey(5));
        assertTrue(map.containsKey(9));
    }

    /**
     * Tests that resizing happens at the load factor threshold
     * and that all key-value pairs are rehashed correctly.
     */
    @Test
    public void testResizeAndRehashing() {
        // start with capacity 4
        HashTableMap<Integer, String> map = new HashTableMap<Integer, String>(4);

        // insert until load factor reaches 3/4, which should trigger resize
        assertTrue(map.put(1, "one"));
        assertTrue(map.put(2, "two"));
        assertTrue(map.put(3, "three"));

        // verify capacity doubled from 4 to 8
        assertEquals(8, map.getCapacity());

        // verify all old key-value pairs survived the resize
        assertEquals("one", map.get(1));
        assertEquals("two", map.get(2));
        assertEquals("three", map.get(3));

        // verify size is still correct after rehashing
        assertEquals(3, map.getSize());
    }

    /**
     * Tests remove, clear, and get on a missing key.
     */
    @Test
    public void testRemoveClearAndMissingKey() {
        // create a new hash table and add entries
        HashTableMap<String, Integer> map = new HashTableMap<String, Integer>(8);
        assertTrue(map.put("X", 24));
        assertTrue(map.put("Y", 25));

        // remove one existing key and verify returned value
        assertEquals(24, map.remove("X"));
        assertFalse(map.containsKey("X"));
        assertEquals(1, map.getSize());

        // removing a missing key should return null
        assertNull(map.remove("missing"));

        // getting a missing key should throw NoSuchElementException
        assertThrows(NoSuchElementException.class, () -> {
            map.get("missing");
        });

        // clear the table and verify it is empty
        map.clear();
        assertEquals(0, map.getSize());
        assertFalse(map.containsKey("Y"));
    }
}
