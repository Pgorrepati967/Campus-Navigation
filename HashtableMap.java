import java.util.LinkedList;
import java.util.NoSuchElementException;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * This class implements a hash table with separate chaining. It maps keys to values, where each key
 * maps to exactly one value.
 */
public class HashtableMap<KeyType, ValueType> implements MapADT<KeyType, ValueType> {

  // Inner class to store key-value pairs.
  protected class Pair {
    public KeyType key;
    public ValueType value;

    // Constructor to initialize the Pair with a key and value
    public Pair(KeyType key, ValueType value) {
      this.key = key;
      this.value = value;
    }
  }

  private LinkedList<Pair>[] table; // Array of LinkedLists for separate chaining (each bucket)
  private int size; // Number of key-value pairs in the table
  private int capacity; // Capacity of the hash table

  // Constructor with a specified capacity
  @SuppressWarnings("unchecked")
  public HashtableMap(int capacity) {
    if (capacity <= 0) {
      throw new IllegalArgumentException("Capacity must be greater than 0.");
    }
    this.capacity = capacity; // Set the capacity
    this.size = 0; // Initialize size to 0
    this.table = (LinkedList<Pair>[]) new LinkedList[capacity]; // Create the array of LinkedLists
    for (int i = 0; i < capacity; i++) {
      table[i] = new LinkedList<>(); // Initialize each bucket as an empty LinkedList
    }
  }

  // Constructor with default capacity of 64
  @SuppressWarnings("unchecked")
  public HashtableMap() {
    this.capacity = 64; // Set default capacity
    this.size = 0; // Initialize size to 0
    this.table = (LinkedList<Pair>[]) new LinkedList[64]; // Create the array of LinkedLists
    for (int i = 0; i < capacity; i++) {
      table[i] = new LinkedList<>(); // Initialize each bucket as an empty LinkedList
    }
  }

  /**
   * Adds a new key,value pair/mapping to this collection.
   * 
   * @param key   the key of the key,value pair
   * @param value the value that key maps to
   * @throws IllegalArgumentException if key already maps to a value
   * @throws NullPointerException     if key is null
   */
  @Override
  public void put(KeyType key, ValueType value) {
    if (key == null) {
      throw new NullPointerException("Key cannot be null."); // Ensure the key is not null
    }

    int index = Math.abs(key.hashCode()) % capacity; // Calculate the index using hash code
    LinkedList<Pair> bucket = table[index]; // Get the corresponding bucket (LinkedList)

    // Check if the key already exists in the bucket
    for (Pair pair : bucket) {
      if (pair.key.equals(key)) {
        throw new IllegalArgumentException("Duplicate key: " + key); // Throw exception if key
                                                                     // exists
      }
    }

    // Add new key-value pair to the bucket
    bucket.add(new Pair(key, value));
    size++; // Increment the size
    // Resize the table if the load factor exceeds 80%
    if (size >= capacity * 0.8) {
      resize(); // Resize the table if necessary
    }
  }

  // Helper method to resize the table when the load factor is exceeded
  private void resize() {
    capacity *= 2; // Double the capacity
    @SuppressWarnings("unchecked")
    LinkedList<Pair>[] newTable = (LinkedList<Pair>[]) new LinkedList[capacity]; // Create a new
                                                                                 // table

    // Initialize the new table
    for (int i = 0; i < capacity; i++) {
      newTable[i] = new LinkedList<>(); // Initialize each new bucket as an empty LinkedList
    }

    // Rehash all key-value pairs into the new table
    for (int i = 0; i < table.length; i++) {
      for (Pair pair : table[i]) {
        int newIndex = Math.abs(pair.key.hashCode()) % capacity; // Recalculate index in new table
        newTable[newIndex].add(pair); // Add pair to the appropriate bucket
      }
    }

    table = newTable; // Update table reference to the new table
  }

  /**
   * Retrieves the specific value that a key maps to.
   * 
   * @param key the key to look up
   * @return the value that key maps to
   * @throws NoSuchElementException when key is not stored in this collection
   */
  @Override
  public ValueType get(KeyType key) {
    int index = Math.abs(key.hashCode()) % capacity; // Calculate the index using hash code
    LinkedList<Pair> bucket = table[index]; // Get the corresponding bucket

    // Search for the key in the linked list
    for (Pair pair : bucket) {
      if (pair.key.equals(key)) {
        return pair.value; // Return the value if key is found
      }
    }

    throw new NoSuchElementException("Key not found: " + key); // Throw exception if key not found
  }

  /**
   * Removes the mapping for a key from this collection.
   * 
   * @param key the key whose mapping to remove
   * @return the value that the removed key mapped to
   * @throws NoSuchElementException when key is not stored in this collection
   */
  @Override
  public ValueType remove(KeyType key) {
    int index = Math.abs(key.hashCode()) % capacity; // Calculate the index using hash code
    LinkedList<Pair> bucket = table[index]; // Get the corresponding bucket

    // Search for the key and remove the pair from the bucket
    for (Pair pair : bucket) {
      if (pair.key.equals(key)) {
        bucket.remove(pair); // Remove the pair
        size--; // Decrease the size
        return pair.value; // Return the removed value
      }
    }

    throw new NoSuchElementException("Key not found: " + key); // Throw exception if key not found
  }

  /**
   * Retrieves the number of keys stored in this collection.
   * 
   * @return the number of keys stored in this collection
   */
  @Override
  public int getSize() {
    return size; // Return the current size
  }

  /**
   * Removes all key,value pairs from this collection.
   */
  @Override
  public void clear() {
    for (int i = 0; i < capacity; i++) {
      table[i].clear(); // Clear each bucket
    }
    size = 0; // Reset size to 0
  }

  /**
   * Retrieves this collection's capacity.
   * 
   * @return the size of the underlying array for this collection
   */
  @Override
  public int getCapacity() {
    return capacity; // Return the current capacity
  }

  /**
   * Checks whether a key maps to a value in this collection.
   * 
   * @param key the key to check
   * @return true if the key maps to a value, and false if the key doesn't map to a value
   */
  @Override
  public boolean containsKey(KeyType key) {
    if (key == null) {
      throw new NullPointerException("Key cannot be null."); // Ensure key is not null
    }

    int index = Math.abs(key.hashCode()) % capacity; // Calculate the index using hash code
    LinkedList<Pair> bucket = table[index]; // Get the corresponding bucket

    // Search for the key in the linked list
    for (Pair pair : bucket) {
      if (pair.key.equals(key)) {
        return true; // Return true if key is found
      }
    }

    return false; // Return false if key is not found
  }
  /**
   * Returns a LinkedList containing all the keys currently in the hash table.
   *
   * @return LinkedList of keys in the table
   */
  @Override
  public LinkedList<KeyType> getKeys() {
  LinkedList<KeyType> keys = new LinkedList<>();

  // Iterate over each bucket in the table
  for (int i = 0; i < capacity; i++) {
    // Traverse the chain (LinkedList<Pair>) at this bucket
    for (Pair pair : table[i]) {
      keys.add(pair.key);
    }
  }

  return keys;
  }
  /**
   * Test inserting a single key-value pair and retrieving it using get(). This test ensures that
   * put() and get() work for simple use cases.
   */
  @Test
  public void testPutAndGetSinglePair() {
    // Create a new hashtable map with an initial capacity of 64
    HashtableMap<String, Integer> map = new HashtableMap<>(64);
    
    // Insert a key-value pair ("apple", 5)
    map.put("apple", 5);
    
    // Retrieve the value associated with the key "apple" and verify it's 5
    assertEquals(5, map.get("apple"), 
        "Get should return the value associated with the key 'apple'");
}

  /**
   * Test inserting two key-value pairs with the same key. This should throw an
   * IllegalArgumentException on the second insert.
   */
  @Test
  public void testPutDuplicateKeyThrowsException() {
    // Create a new hashtable map with an initial capacity of 64
    HashtableMap<String, Integer> map = new HashtableMap<>(64);
    
    // Insert a key-value pair ("banana", 1)
    map.put("banana", 1);
    
    // Try inserting the same key "banana" with a different value 2,
    // and expect it to throw an IllegalArgumentException
    assertThrows(IllegalArgumentException.class, () -> map.put("banana", 2),
        "Inserting duplicate key should throw IllegalArgumentException");
}

  /**
   * Test removing a key and then checking that it no longer exists.
   */
  @Test
  public void testRemoveKeyAndCheckContainsKey() {
    // Create a new hashtable map with an initial capacity of 64
    HashtableMap<String, Integer> map = new HashtableMap<>(64);
    
    // Insert a key-value pair ("cherry", 10)
    map.put("cherry", 10);
    
    // Remove the key "cherry" from the map
    map.remove("cherry");
    
    // Check if the map contains the key "cherry", and verify it returns false
    assertFalse(map.containsKey("cherry"), "After removing, containsKey should return false");
}

  /**
   * Test clear() method to ensure all entries are removed.
   */
  @Test
  public void testClearRemovesAllEntries() {
    // Create a new hashtable map with an initial capacity of 64
    HashtableMap<String, Integer> map = new HashtableMap<>(64);
    
    // Insert two key-value pairs ("dog", 4) and ("elephant", 8)
    map.put("dog", 4);
    map.put("elephant", 8);
    
    // Call clear() to remove all entries from the map
    map.clear();
    
    // Verify that the size of the map is now 0 after clear()
    assertEquals(0, map.getSize(), "Size should be 0 after clear()");
    
    // Check that the map no longer contains the keys "dog" and "elephant"
    assertFalse(map.containsKey("dog"), "Map should not contain key 'dog' after clear()");
    assertFalse(map.containsKey("elephant"), "Map should not contain key 'elephant' after clear()");
}
  /**
   * Test inserting enough elements to verify that separate chaining handles collisions. (All keys
   * hash to the same index by using poor hash codes intentionally.)
   */
  @Test
  public void testCollisionHandlingWithChaining() {
    HashtableMap<Integer, String> map = new HashtableMap<>(2); // small table for forcing collisions
    map.put(0, "zero");
    map.put(2, "two"); // assuming hashCode % 2 = 0
    map.put(4, "four"); // same bucket as 0 and 2
    assertEquals("two", map.get(2),
        "Collision should not prevent retrieval of correct value for key 2");
    assertEquals("zero", map.get(0),
        "Collision should not prevent retrieval of correct value for key 0");
    assertEquals("four", map.get(4),
        "Collision should not prevent retrieval of correct value for key 4");
  }

  /**
   * Test behavior when the table reaches its capacity and resizes. This test will insert enough
   * elements to trigger a resize and check that the map still works correctly.
   */
  @Test
  public void testResizeWhenCapacityIsExceeded() {
    HashtableMap<Integer, String> map = new HashtableMap<>(4); // Small initial capacity to trigger
                                                               // resize

    // Insert 4 elements to fill up the table and trigger resize
    map.put(1, "one");
    map.put(2, "two");
    map.put(3, "three");
    map.put(4, "four");

    // The table should resize here and we expect that the map still works correctly after resizing
    assertEquals(4, map.getSize(), "Size should be 4 after inserting 4 elements.");
    assertEquals(8, map.getCapacity(), "Capacity should be 8 after resize.");
    assertEquals("one", map.get(1), "Get should return correct value for key 1.");
    assertEquals("two", map.get(2), "Get should return correct value for key 2.");
    assertEquals("three", map.get(3), "Get should return correct value for key 3.");
    assertEquals("four", map.get(4), "Get should return correct value for key 4.");
  }

  /**
   * Test performance when many elements are added to the map to ensure it scales correctly. This
   * test inserts a large number of elements and checks if the map still works efficiently.
   */
  @Test
  public void testPerformanceWithManyElements() {
    HashtableMap<Integer, String> map = new HashtableMap<>(16); // Start with a moderate capacity

    // Insert 10,000 elements into the map
    for (int i = 0; i < 10000; i++) {
      map.put(i, "Value" + i);
    }

    // Check that the size is correct
    assertEquals(10000, map.getSize(), "Size should be 10000 after inserting 10000 elements.");

    // Check if we can retrieve some values correctly
    assertEquals("Value9999", map.get(9999), "Get should return correct value for key 9999.");
    assertEquals("Value5000", map.get(5000), "Get should return correct value for key 5000.");
    assertEquals("Value100", map.get(100), "Get should return correct value for key 100.");
  }

  /**
   * Test the behavior of the map when it is empty and we perform certain operations.
   */
  @Test
  public void testEmptyMapOperations() {
    HashtableMap<String, Integer> map = new HashtableMap<>(64);

    // Check that the map is empty initially
    assertEquals(0, map.getSize(), "Size should be 0 for an empty map.");
    assertFalse(map.containsKey("apple"), "Map should not contain key 'apple' initially.");

    // Attempt to remove a non-existing key, should throw NoSuchElementException
    assertThrows(NoSuchElementException.class, () -> map.remove("banana"),
        "Removing a non-existing key should throw an exception.");
  }
}
