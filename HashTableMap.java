import java.util.LinkedList;
import java.util.List;
import java.util.NoSuchElementException;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Hash table implementation using chaining with linked lists.
 */
public class HashTableMap<KeyType, ValueType> implements MapADT<KeyType, ValueType> {

    /**
     * Stores one key-value pair.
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

    // number of stored key-value pairs
    private int size;

    /**
     * Creates a new hash table with the specified capacity.
     *
     * @param capacity initial capacity
     * @throws IllegalArgumentException if capacity is less than 1
     */
    @SuppressWarnings("unchecked")
    public HashTableMap(int capacity) {
        if (capacity < 1) {
            throw new IllegalArgumentException("capacity must be at least 1");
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
     * Computes the index for a key in the current table.
     *
     * @param key key to hash
     * @return array index for that key
     */
    private int getIndex(KeyType key) {
        return (key.hashCode() & 0x7fffffff) % table.length;
    }

    /**
     * Resizes the table to double its current capacity and rehashes entries.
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
                    int index = getIndex(pair.key);
                    if (table[index] == null) {
                        table[index] = new LinkedList<Pair>();
                    }
                    table[index].add(new Pair(pair.key, pair.value));
                    size++;
                }
            }
        }

        size = oldSize;
    }

    /**
     * Adds a new key-value pair to this collection.
     *
     * @param key the key to add
     * @param value the value to associate with key
     * @throws IllegalArgumentException if key already exists
     * @throws NullPointerException if key is null
     */
    @Override
    public void put(KeyType key, ValueType value) throws IllegalArgumentException {
        if (key == null) {
            throw new NullPointerException("key is null");
        }

        int index = getIndex(key);

        if (table[index] == null) {
            table[index] = new LinkedList<Pair>();
        }

        for (Pair pair : table[index]) {
            if (pair.key.equals(key)) {
                throw new IllegalArgumentException("duplicate key");
            }
        }

        table[index].add(new Pair(key, value));
        size++;

        if ((double) size / table.length >= 0.75) {
            resize();
        }
    }

    /**
     * Checks whether a key is stored in this collection.
     *
     * @param key key to check
     * @return true if key exists, false otherwise
     * @throws NullPointerException if key is null
     */
    @Override
    public boolean containsKey(KeyType key) {
        if (key == null) {
            throw new NullPointerException("key is null");
        }

        int index = getIndex(key);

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
     * Retrieves the value associated with a key.
     *
     * @param key key to look up
     * @return the associated value
     * @throws NoSuchElementException if key is not found
     * @throws NullPointerException if key is null
     */
    @Override
    public ValueType get(KeyType key) throws NoSuchElementException {
        if (key == null) {
            throw new NullPointerException("key is null");
        }

        int index = getIndex(key);

        if (table[index] != null) {
            for (Pair pair : table[index]) {
                if (pair.key.equals(key)) {
                    return pair.value;
                }
            }
        }

        throw new NoSuchElementException("key not found");
    }

    /**
     * Removes a key-value pair from this collection.
     *
     * @param key key to remove
     * @return removed value
     * @throws NoSuchElementException if key is not found
     * @throws NullPointerException if key is null
     */
    @Override
    public ValueType remove(KeyType key) throws NoSuchElementException {
        if (key == null) {
            throw new NullPointerException("key is null");
        }

        int index = getIndex(key);

        if (table[index] != null) {
            for (int i = 0; i < table[index].size(); i++) {
                Pair pair = table[index].get(i);
                if (pair.key.equals(key)) {
                    table[index].remove(i);
                    size--;
                    return pair.value;
                }
            }
        }

        throw new NoSuchElementException("key not found");
    }

    /**
     * Removes all key-value pairs without changing capacity.
     */
    @Override
    public void clear() {
        for (int i = 0; i < table.length; i++) {
            table[i] = null;
        }
        size = 0;
    }

    /**
     * Returns the number of stored keys.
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
     * @return capacity
     */
    @Override
    public int getCapacity() {
        return table.length;
    }

    /**
     * Returns a list of all keys currently stored in the table.
     *
     * @return list of stored keys
     */
    @Override
    public List<KeyType> getKeys() {
        LinkedList<KeyType> keys = new LinkedList<KeyType>();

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
     * Tests constructors and invalid capacity handling.
     */
    @Test
    public void testConstructors() {
        // test default constructor
        HashTableMap<String, Integer> map1 = new HashTableMap<String, Integer>();
        assertEquals(8, map1.getCapacity());
        assertEquals(0, map1.getSize());

        // test custom constructor
        HashTableMap<String, Integer> map2 = new HashTableMap<String, Integer>(12);
        assertEquals(12, map2.getCapacity());
        assertEquals(0, map2.getSize());

        // invalid capacity should throw exception
        assertThrows(IllegalArgumentException.class, () -> {
            new HashTableMap<String, Integer>(0);
        });
    }

    /**
     * Tests put, get, and containsKey with normal insertions.
     */
    @Test
    public void testPutGetContainsKey() {
        // create map and insert key-value pairs
        HashTableMap<String, Integer> map = new HashTableMap<String, Integer>();
        map.put("A", 1);
        map.put("B", 2);

        // verify keys are stored
        assertTrue(map.containsKey("A"));
        assertTrue(map.containsKey("B"));
        assertFalse(map.containsKey("C"));

        // verify values can be retrieved
        assertEquals(1, map.get("A"));
        assertEquals(2, map.get("B"));
        assertEquals(2, map.getSize());
    }

    /**
     * Tests duplicate insertion and null key exceptions.
     */
    @Test
    public void testDuplicateAndNullKeyBehavior() {
        // create map and insert a key once
        HashTableMap<String, Integer> map = new HashTableMap<String, Integer>();
        map.put("A", 1);

        // duplicate insert should throw IllegalArgumentException
        assertThrows(IllegalArgumentException.class, () -> {
            map.put("A", 2);
        });

        // null key operations should throw NullPointerException
        assertThrows(NullPointerException.class, () -> {
            map.put(null, 1);
        });
        assertThrows(NullPointerException.class, () -> {
            map.containsKey(null);
        });
        assertThrows(NullPointerException.class, () -> {
            map.get(null);
        });
        assertThrows(NullPointerException.class, () -> {
            map.remove(null);
        });
    }

    /**
     * Tests collision handling using chaining.
     */
    @Test
    public void testCollisionHandling() {
        // these keys collide when capacity is 4
        HashTableMap<Integer, String> map = new HashTableMap<Integer, String>(4);
        map.put(1, "one");
        map.put(5, "five");
        map.put(9, "nine");

        // verify all colliding keys remain accessible
        assertEquals("one", map.get(1));
        assertEquals("five", map.get(5));
        assertEquals("nine", map.get(9));
        assertEquals(3, map.getSize());
    }

    /**
     * Tests resize behavior and verifies getKeys after rehashing.
     */
    @Test
    public void testResizeAndGetKeys() {
        // create small map so resize happens quickly
        HashTableMap<Integer, String> map = new HashTableMap<Integer, String>(4);
        map.put(1, "one");
        map.put(2, "two");

        // third insertion reaches load factor threshold and triggers resize
        map.put(3, "three");
        assertEquals(8, map.getCapacity());

        // verify all values still exist after rehashing
        assertEquals("one", map.get(1));
        assertEquals("two", map.get(2));
        assertEquals("three", map.get(3));

        // verify getKeys includes all inserted keys
        List<Integer> keys = map.getKeys();
        assertEquals(3, keys.size());
        assertTrue(keys.contains(1));
        assertTrue(keys.contains(2));
        assertTrue(keys.contains(3));
    }

    /**
     * Tests remove, clear, and missing key exceptions.
     */
    @Test
    public void testRemoveClearAndMissingKeys() {
        // create map and add entries
        HashTableMap<String, Integer> map = new HashTableMap<String, Integer>();
        map.put("X", 24);
        map.put("Y", 25);

        // remove existing key and verify result
        assertEquals(24, map.remove("X"));
        assertFalse(map.containsKey("X"));
        assertEquals(1, map.getSize());

        // missing keys should throw NoSuchElementException
        assertThrows(NoSuchElementException.class, () -> {
            map.get("missing");
        });
        assertThrows(NoSuchElementException.class, () -> {
            map.remove("missing");
        });

        // clear should remove all entries but keep capacity
        int capacityBeforeClear = map.getCapacity();
        map.clear();
        assertEquals(0, map.getSize());
        assertEquals(capacityBeforeClear, map.getCapacity());
        assertEquals(0, map.getKeys().size());
    }
}
