import java.util.LinkedList;
import java.util.NoSuchElementException;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Hash table implementation using chaining with linked lists.
 */
public class HashTableMap<KeyType, ValueType> implements MapADT<KeyType, ValueType> {

    /**
     * Stores a key-value pair.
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

    // number of stored pairs
    private int size = 0;

    /**
     * Constructor with custom capacity.
     */
    @SuppressWarnings("unchecked")
    public HashTableMap(int capacity) {
        if (capacity < 1)
            throw new IllegalArgumentException();

        table = (LinkedList<Pair>[]) new LinkedList[capacity];
    }

    /**
     * Default constructor with capacity 8.
     */
    public HashTableMap() {
        this(8);
    }

    /**
     * Returns index for key.
     */
    private int hashIndex(KeyType key) {
        return Math.abs(key.hashCode()) % table.length;
    }

    /**
     * Doubles table size and rehashes entries.
     */
    @SuppressWarnings("unchecked")
    private void resize() {
        LinkedList<Pair>[] oldTable = table;
        table = (LinkedList<Pair>[]) new LinkedList[oldTable.length * 2];

        int oldSize = size;
        size = 0;

        for (int i = 0; i < oldTable.length; i++) {
            if (oldTable[i] != null) {
                for (Pair p : oldTable[i]) {
                    put(p.key, p.value);
                }
            }
        }

        size = oldSize;
    }

    /**
     * Inserts new key/value pair.
     */
    @Override
    public boolean put(KeyType key, ValueType value) {
        if (containsKey(key))
            return false;

        if ((size + 1.0) / table.length >= 0.75)
            resize();

        int index = hashIndex(key);

        if (table[index] == null)
            table[index] = new LinkedList<Pair>();

        table[index].add(new Pair(key, value));
        size++;
        return true;
    }

    /**
     * Returns true if key exists.
     */
    @Override
    public boolean containsKey(KeyType key) {
        int index = hashIndex(key);

        if (table[index] == null)
            return false;

        for (Pair p : table[index]) {
            if (p.key.equals(key))
                return true;
        }

        return false;
    }

    /**
     * Gets value for key.
     */
    @Override
    public ValueType get(KeyType key) {
        int index = hashIndex(key);

        if (table[index] != null) {
            for (Pair p : table[index]) {
                if (p.key.equals(key))
                    return p.value;
            }
        }

        throw new NoSuchElementException();
    }

    /**
     * Removes key and returns value.
     */
    @Override
    public ValueType remove(KeyType key) {
        int index = hashIndex(key);

        if (table[index] != null) {
            for (int i = 0; i < table[index].size(); i++) {
                Pair p = table[index].get(i);

                if (p.key.equals(key)) {
                    table[index].remove(i);
                    size--;
                    return p.value;
                }
            }
        }

        throw new NoSuchElementException();
    }

    /**
     * Clears table.
     */
    @Override
    public void clear() {
        for (int i = 0; i < table.length; i++) {
            table[i] = null;
        }
        size = 0;
    }

    /**
     * Returns number of entries.
     */
    @Override
    public int getSize() {
        return size;
    }

    /**
     * Returns table capacity.
     */
    @Override
    public int getCapacity() {
        return table.length;
    }

    /**
     * Tests put and get.
     */
    @Test
    public void testPutAndGet() {
        // create map
        HashTableMap<String, Integer> map = new HashTableMap<>();

        // insert value
        map.put("A", 1);

        // verify retrieval
        assertEquals(1, map.get("A"));
    }

    /**
     * Tests containsKey.
     */
    @Test
    public void testContainsKey() {
        // create map
        HashTableMap<String, Integer> map = new HashTableMap<>();

        // insert item
        map.put("B", 2);

        // verify key checks
        assertTrue(map.containsKey("B"));
        assertFalse(map.containsKey("X"));
    }

    /**
     * Tests remove method.
     */
    @Test
    public void testRemove() {
        // create map
        HashTableMap<String, Integer> map = new HashTableMap<>();

        // insert then remove
        map.put("C", 3);

        assertEquals(3, map.remove("C"));
        assertFalse(map.containsKey("C"));
    }

    /**
     * Tests clear method.
     */
    @Test
    public void testClear() {
        // create map
        HashTableMap<String, Integer> map = new HashTableMap<>();

        // insert then clear
        map.put("D", 4);
        map.clear();

        assertEquals(0, map.getSize());
    }

    /**
     * Tests resize and rehashing.
     */
    @Test
    public void testResize() {
        // small map to force resize
        HashTableMap<Integer, String> map = new HashTableMap<>(4);

        map.put(1, "one");
        map.put(2, "two");
        map.put(3, "three");

        // verify resized
        assertEquals(8, map.getCapacity());

        // verify data preserved
        assertEquals("one", map.get(1));
        assertEquals("two", map.get(2));
        assertEquals("three", map.get(3));
    }
}
