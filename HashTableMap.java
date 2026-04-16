import java.util.LinkedList;
import java.util.List;
import java.util.NoSuchElementException;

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

    // Required table field
    protected LinkedList<Pair>[] table = null;

    // Tracks the number of key-value pairs stored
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

        for (int i = 0; i < oldTable.length; i++) {
            if (oldTable[i] != null) {
                for (Pair pair : oldTable[i]) {
                    put(pair.key, pair.value);
                }
            }
        }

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

        // Resize before insertion if adding one more element would make
        // the load factor greater than or equal to 75%
        if ((size + 1.0) / table.length >= 0.75) {
            resize();
        }

        int index = getIndex(key);

        if (table[index] == null) {
            table[index] = new LinkedList<Pair>();
        }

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

        for (int i = 0; i < table.length; i++) {
            if (table[i] != null) {
                for (Pair pair : table[i]) {
                    keys.add(pair.key);
                }
            }
        }

        return keys;
    }
}
