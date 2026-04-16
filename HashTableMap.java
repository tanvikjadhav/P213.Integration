import java.util.LinkedList;
import java.util.List;
import java.util.NoSuchElementException;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Hash table implementation using chaining with linked lists.
 *
 * @param <KeyType> type of keys stored in the table
 * @param <ValueType> type of values stored in the table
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

    // Required table field used to store chains of key-value pairs.
    protected LinkedList<Pair>[] table = null;

    // Tracks the number of key-value pairs stored in this map.
    private int size = 0;

    /**
     * Creates a new hash table with the given capacity.
     *
     * @param capacity initial capacity
     * @throws IllegalArgumentException if capacity is less than 1
     */
    @SuppressWarnings("unchecked")
    public HashTableMap(int capacity) {
        if (capacity < 1) {
            throw new IllegalArgumentException();
        }
        table = (LinkedList<Pair>[]) new LinkedList[capacity];
    }

    /**
     * Creates a new hash table with default capacity 8.
     */
    public HashTableMap() {
        this(8);
    }

    /**
     * Computes the array index for a given key.
     *
     * @param key key to hash
     * @return index in table array
     */
    private int getIndex(KeyType key) {
        return Math.abs(key.hashCode()) % table.length;
    }

    /**
     * Doubles the capacity of the table and rehashes all key-value pairs.
     */
    @SuppressWarnings("unchecked")
    private void resize() {
        LinkedList<Pair>[] oldTable = table;
        table = (LinkedList<Pair>[]) new LinkedList[oldTable.length * 2];
        int oldSize = size;
        size = 0;

        // Reinsert every pair from the old table into the new table.
        for (int i = 0; i < oldTable.length; i++) {
            if (oldTable[i] != null) {
                for (Pair pair : oldTable[i]) {
                    put(pair.key, pair.value);
                }
            }
        }

        // Restore the correct size after rehashing.
        size = oldSize;
    }

    /**
     * Adds a new key-value pair to this table.
     *
     * @param key the key to add
     * @param value the value associated with the key
     * @throws IllegalArgumentException if the key already exists
     * @throws NullPointerException if key is null
     */
    @Override
    public void put(KeyType key, ValueType value) throws IllegalArgumentException {
        if (key == null) {
            throw new NullPointerException();
        }

        if (containsKey(key)) {
            throw new IllegalArgumentException();
        }

        // Resize before insertion if the next insertion would push the
        // load factor to 75% or higher.
        if ((size + 1.0) / table.length >= 0.75) {
            resize();
        }

        int index = getIndex(key);

        // Create a chain at this index if one does not exist yet.
        if (table[index] == null) {
            table[index] = new LinkedList<Pair>();
        }

        // Add the new key-value pair to the chain and update size.
        table[index].add(new Pair(key, value));
        size++;
    }

    /**
     * Checks whether this table contains the given key.
     *
     * @param key key to check
     * @return true if found, false otherwise
     * @throws NullPointerException if key is null
     */
    @Override
    public boolean containsKey(KeyType key) {
        if (key == null) {
            throw new NullPointerException();
        }

        int index = getIndex(key);

        if (table[index] == null) {
            return false;
        }

        // Search through the chain at this index.
        for (Pair pair : table[index]) {
            if (pair.key.equals(key)) {
                return true;
            }
        }

        return false;
    }

    /**
     * Returns the value mapped to the given key.
     *
     * @param key key to look up
     * @return associated value
     * @throws NoSuchElementException if key is not found
     * @throws NullPointerException if key is null
     */
    @Override
    public ValueType get(KeyType key) throws NoSuchElementException {
        if (key == null) {
            throw new NullPointerException();
        }

        int index = getIndex(key);

        if (table[index] != null) {
            // Search through the chain at this index for the key.
            for (Pair pair : table[index]) {
                if (pair.key.equals(key)) {
                    return pair.value;
                }
            }
        }

        throw new NoSuchElementException();
    }

    /**
     * Removes the mapping for the given key.
     *
     * @param key key to remove
     * @return value associated with removed key
     * @throws NoSuchElementException if key is not found
     * @throws NullPointerException if key is null
     */
    @Override
    public ValueType remove(KeyType key) throws NoSuchElementException {
        if (key == null) {
            throw new NullPointerException();
        }

        int index = getIndex(key);

        if (table[index] != null) {
            // Search for the key in the chain so it can be removed.
            for (int i = 0; i < table[index].size(); i++) {
                Pair pair = table[index].get(i);
                if (pair.key.equals(key)) {
                    ValueType removedValue = pair.value;
                    table[index].remove(i);
                    size--;
                    return removedValue;
                }
            }
        }

        throw new NoSuchElementException();
    }

    /**
     * Removes all key-value pairs from this table.
     */
    @Override
    public void clear() {
        // Clear each index without changing array capacity.
        for (int i = 0; i < table.length; i++) {
            table[i] = null;
        }
        size = 0;
    }

    /**
     * Returns the number of keys stored in this table.
     *
     * @return number of stored keys
     */
    @Override
    public int getSize() {
        return size;
    }

    /**
     * Returns the current capacity of this table.
     *
     * @return table capacity
     */
    @Override
    public int getCapacity() {
        return table.length;
    }

    /**
     * Returns a list of all keys currently stored in this table.
     *
     * @return list of keys
     */
    @Override
    public List<KeyType> getKeys() {
        LinkedList<KeyType> keys = new LinkedList<KeyType>();

        // Collect keys from every non-empty chain in the table.
        for (int i = 0; i < table.length; i++) {
            if (table[i] != null) {
                for (Pair pair : table[i]) {
                    keys.add(pair.key);
                }
            }
        }

        return keys;
    }

    /**
     * Tests that put() stores mappings correctly and that get() retrieves the
     * matching values for keys that were inserted.
     */
    @Test
    public void testPutAndGetValues() {
        // Create a new map and add two mappings.
        HashTableMap<String, Integer> map = new HashTableMap<String, Integer>();
        map.put("apple", 10);
        map.put("banana", 20);

        // Check that get() returns the correct values.
        assertEquals(10, map.get("apple"));
        assertEquals(20, map.get("banana"));

        // Check that size tracks the number of inserted keys.
        assertEquals(2, map.getSize());
    }

    /**
     * Tests that duplicate insertions throw IllegalArgumentException and that
     * containsKey() correctly reports whether a key is present.
     */
    @Test
    public void testDuplicateInsertionAndContainsKey() {
        // Create a map and insert one key.
        HashTableMap<String, Integer> map = new HashTableMap<String, Integer>();
        map.put("x", 1);

        // Verify the inserted key is present and a missing key is not.
        assertTrue(map.containsKey("x"));
        assertFalse(map.containsKey("y"));

        // Verify a duplicate insertion throws the required exception.
        assertThrows(IllegalArgumentException.class, () -> {
            map.put("x", 99);
        });
    }

    /**
     * Tests that remove() deletes a key-value mapping, returns its value, and
     * that get() throws NoSuchElementException afterward.
     */
    @Test
    public void testRemoveAndMissingGet() {
        // Create a map and insert two keys.
        HashTableMap<String, Integer> map = new HashTableMap<String, Integer>();
        map.put("cat", 3);
        map.put("dog", 4);

        // Remove one key and check the returned value.
        assertEquals(3, map.remove("cat"));

        // Confirm the removed key is gone and size decreased.
        assertFalse(map.containsKey("cat"));
        assertEquals(1, map.getSize());

        // Confirm get() now throws for the removed key.
        assertThrows(NoSuchElementException.class, () -> {
            map.get("cat");
        });
    }

    /**
     * Tests that clear() removes all mappings without changing the underlying
     * capacity of the table.
     */
    @Test
    public void testClearKeepsCapacity() {
        // Create a map, store a couple of entries, and record capacity.
        HashTableMap<String, Integer> map = new HashTableMap<String, Integer>(8);
        map.put("a", 1);
        map.put("b", 2);
        int originalCapacity = map.getCapacity();

        // Clear the map and verify size becomes zero.
        map.clear();
        assertEquals(0, map.getSize());

        // Verify capacity stays the same after clear().
        assertEquals(originalCapacity, map.getCapacity());

        // Verify keys are no longer present after clearing.
        assertFalse(map.containsKey("a"));
        assertFalse(map.containsKey("b"));
    }

    /**
     * Tests that the table resizes at the 75% threshold, rehashes entries
     * correctly, and that getKeys() returns the keys stored in the table.
     */
    @Test
    public void testResizeAndGetKeys() {
        // Create a small map so resize happens quickly.
        HashTableMap<Integer, String> map = new HashTableMap<Integer, String>(4);

        // Insert three keys so the third insertion triggers resize.
        map.put(1, "one");
        map.put(2, "two");
        map.put(3, "three");

        // Verify the capacity doubled from 4 to 8.
        assertEquals(8, map.getCapacity());

        // Verify all values are still retrievable after rehashing.
        assertEquals("one", map.get(1));
        assertEquals("two", map.get(2));
        assertEquals("three", map.get(3));

        // Verify getKeys() includes all inserted keys.
        List<Integer> keys = map.getKeys();
        assertEquals(3, keys.size());
        assertTrue(keys.contains(1));
        assertTrue(keys.contains(2));
        assertTrue(keys.contains(3));
    }
}
