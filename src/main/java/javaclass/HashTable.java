package javaclass;

import java.io.Serializable;

public class HashTable<K, V> implements Serializable{

	//-------------------------------------------------------------
	// DO NOT EDIT ANYTHING FOR THIS SECTION EXCEPT TO ADD JAVADOCS
	//-------------------------------------------------------------

	/**
	 * Represents a key-value pair stored in the hash table.
	 */
	private static class TableEntry<K,V> implements Serializable{
		private K key;
		private V value;
	
		public TableEntry(K key, V value) {
			this.key = key;
			this.value = value;
		}
	
		public K getKey() {
			return key;
		}
	
		public V getValue() {
			return value;
		}
	
		public String toString() {
			return key.toString()+":"+value.toString();
		}
	}

	private TableEntry<K,V>[] table;

	//-------------------------------------------------------------
	// END OF PROVIDED "DO NOT EDIT" SECTION 
	//-------------------------------------------------------------

	// ADD MORE PRIVATE MEMBERS HERE IF NEEDED!

	/** Sentinel object placed at a slot when an entry is removed. */
	@SuppressWarnings("unchecked")
	private static final TableEntry TOMBSTONE = new TableEntry<>(null, null);

	/** Number of live (non-tombstone) entries in the table. */
	private int size = 0;

	/**
	 * Creates a hash table with the given initial storage capacity.
	 * @param size initial capacity (assumed >= 2)
	 */
	@SuppressWarnings("unchecked")
	public HashTable(int size) {
		table = (TableEntry<K,V>[]) new TableEntry[size];
	}
	
	/**
	 * Returns the current capacity (length) of the internal storage array.
	 * O(1)
	 * @return storage array length
	 */
	public int getCapacity() {
		return table.length;
	}
	
	/**
	 * Returns the number of live key-value entries in the table.
	 * O(1)
	 * @return number of entries
	 */
	public int size() {
		return size;
	}
	
	/**
	 * Inserts or updates a key-value pair in the table using linear probing.
	 * Returns false without modifying the table if either key or val is null.
	 * If the key already exists its value is updated in place.
	 * Rehashes to twice the current capacity before inserting when the table
	 * is at or above 80% full.
	 * Worst case O(n), average case O(1).
	 *
	 * @param key the key to insert or update
	 * @param val the value to associate with the key
	 * @return true if the table was updated, false if key or val is null
	 */
	public boolean put(K key, V val) {
		if (key == null || val == null) return false;

		// Rehash before inserting if at/above 80% load
		if ((size * 100) / table.length >= 50) {
			rehash(table.length * 2);
		}

		int index = (key.hashCode() & 0x7FFFFFFF) % table.length;
		int firstTombstone = -1;

		for (int i = 0; i < table.length; i++) {
			int loc = (index + i) % table.length;

			// Record the first tombstone we see so we can reuse this slot
			if (isTombstone(loc)) {
				if (firstTombstone == -1) firstTombstone = loc;
				continue;
			}

			if (table[loc] == null) {
				// Empty slot — insert here (or at the earlier tombstone if we saw one)
				int target = (firstTombstone != -1) ? firstTombstone : loc;
				table[target] = new TableEntry<>(key, val);
				size++;
				return true;
			}

			// Duplicate guard. Key already present — update value in place
			if (table[loc].getKey().equals(key)) {
				table[loc].value = val;
				return true;
			}
		}

		// Table is full (should not happen after rehashing above)
		return false;
	}

	/**
	 * Returns the value associated with the given key, or null if not found.
	 * The probe stops at a null slot (end of chain) but continues past tombstones.
	 * Worst case O(n), average case O(1).
	 *
	 * @param key the key to look up
	 * @return the associated value, or null
	 */
	public V get(K key) {
		if (key == null) return null;

		int index = (key.hashCode() & 0x7FFFFFFF) % table.length;

		for (int i = 0; i < table.length; i++) {
			int loc = (index + i) % table.length;

			if (table[loc] == null) return null; // End of probe chain

			//if isTombstone == false  return
			//if isTombstone == true   next loop iteration
			if (!isTombstone(loc) && table[loc].getKey().equals(key)) {
				return table[loc].getValue();
			}
		}
		return null;
	}
	
	/**
	 * Returns true if the slot at the given index holds a tombstone marker.
	 * O(1)
	 *
	 * @param loc index in the storage array
	 * @return true if the slot is a tombstone
	 */
	public boolean isTombstone(int loc) {
		return table[loc] == TOMBSTONE;
	}

	/**
	 * Rehashes all live entries into a new storage array of the given size.
	 * Returns false (and leaves the table unchanged) if newSize is smaller
	 * than the current number of live entries.
	 *
	 * @param size the desired new capacity
	 * @return true if rehash succeeded, false if the new size is too small
	 */
	@SuppressWarnings("unchecked")
	public boolean rehash(int size) {
		if (size < this.size) return false;

		TableEntry<K,V>[] old = table;
		table = (TableEntry<K,V>[]) new TableEntry[size];
		this.size = 0;

		for (int i = 0; i < old.length; i++) {
			if (old[i] != null && old[i] != TOMBSTONE) {
				put(old[i].getKey(), old[i].getValue());
			}
		}
		return true;
	}
	
	/**
	 * Removes the entry with the given key and returns its value.
	 * Leaves a tombstone at the removed slot so that probe chains remain intact.
	 * Returns null if the key is not in the table.
	 * Worst case O(n), average case O(1).
	 *
	 * @param key the key to remove
	 * @return the value that was removed, or null if the key was not found
	 */
	@SuppressWarnings("unchecked")
	public V remove(K key) {
		if (key == null) return null;

		int index = (key.hashCode() & 0x7FFFFFFF) % table.length;

		for (int i = 0; i < table.length; i++) {
			int loc = (index + i) % table.length;

			if (table[loc] == null) return null; // End of probe chain

			//if isTombstone(loc) == false and key match insert tombstone
			if (!isTombstone(loc) && table[loc].getKey().equals(key)) {
				V val = table[loc].getValue();
				table[loc] = TOMBSTONE;
				this.size--;
				return val;
			}
		}
		return null;
	}

	//-------------------------------------------------------------
	// PROVIDED METHODS BELOW 
	// DO NOT EDIT ANYTHING FOR THIS SECTION EXCEPT TO ADD JAVADOCS
	//-------------------------------------------------------------
	
	/**
	 * Returns a string of all live key:value pairs, one per line.
	 */
	public String toString() {
		StringBuilder s = new StringBuilder();
		for(int i = 0; i < table.length; i++) {
			if(table[i] != null && !isTombstone(i)) {
				s.append(table[i] + "\n");
			}
		}
		return s.toString().trim();
	}
	
	/**
	 * Returns a debug string showing every slot, including nulls and tombstones.
	 */
	public String toStringDebug() {
		StringBuilder s = new StringBuilder();
		for(int i = 0; i < table.length; i++) {
			if(!isTombstone(i)) {
				s.append("[" + i + "]: " + table[i] + "\n");
			}
			else {
				s.append("[" + i + "]: tombstone\n");
			}
			
		}
		return s.toString().trim();
	}
	
	//-------------------------------------------------------------
	// END OF PROVIDED METHODS SECTION 
	//-------------------------------------------------------------

	//-------------------------------------------------------------
	// TESTING CODE   
	//-------------------------------------------------------------
	
	public static void main(String[] args) {
		//main method for testing, edit as much as you want
		HashTable<String,Integer> ht1 = new HashTable<>(10);
		HashTable<Integer,Character> ht2 = new HashTable<>(5);
		
		//initialize
		if(ht1.getCapacity() == 10 && ht2.getCapacity() == 5 && ht1.size() == 0 && ht2.size() == 0) {
			System.out.println("Yay 1");
		}
		
		//put
		ht1.put("a",1); //"a".hashCode = 97
		ht1.put("b",1); //"b".hashCode = 98
		ht1.put("b",2); //update
		ht1.put("b",3);
		
		if(ht1.toString().equals("a:1\nb:3") 
			&& ht1.toStringDebug().equals("[0]: null\n[1]: null\n[2]: null\n[3]: null\n[4]: null\n[5]: null\n[6]: null\n[7]: a:1\n[8]: b:3\n[9]: null")) {
			System.out.println("Yay 2");
		}
		
		if(!ht1.put(null,0) && ht1.getCapacity() == 10 && ht1.size() == 2 && ht1.get("a")==1 && ht1.get("b")==3) {
			System.out.println("Yay 3");
		}
		
		//put with collision
		ht2.put(12,'A');
		ht2.put(22,'B');
		ht2.put(37,'C');
		ht2.put(47,'D');


		//FAILS: ht2.getCapacity() = 5
		if(ht2.getCapacity() == 10 && ht2.size() == 4 && ht2.get(1)==null
			&& ht2.get(12)=='A' && ht2.get(22)=='B' && ht2.get(37)=='C'
			&& ht2.get(47)=='D') {
			System.out.println("Yay 4");
		}


		//FAILS: load factor too low , need 50%
		if(ht2.toString().equals("12:A\n22:B\n47:D\n37:C") &&
			ht2.toStringDebug().equals("[0]: null\n[1]: null\n[2]: 12:A\n[3]: 22:B\n[4]: null\n[5]: null\n[6]: null\n[7]: 47:D\n[8]: 37:C\n[9]: null")) {

			System.out.println("Yay 5");
		}
		
		//remove
		HashTable<String,Integer> ht3 = new HashTable<>(2);
		ht3.put("apple",1);  //hashCode: 93029210

		if(ht3.remove("apple") == 1 && ht3.remove("banana") == null && ht3.toString().equals("") 
			&& ht3.toStringDebug().equals("[0]: tombstone\n[1]: null")) {
			ht3.put("B",1);
			if(ht3.toString().equals("B:1") && ht3.toStringDebug().equals("[0]: B:1\n[1]: null")) {
				System.out.println("Yay 6");
			}
		}

		//FAILS: ht2.getCapacity() = 5
		//rehash
		if(!ht2.rehash(2) && ht2.size() == 4 && ht2.getCapacity() == 10) {
			System.out.println("Yay 7");
		}
		
		if(ht2.rehash(7) && ht2.size() == 4 && ht2.getCapacity() == 7) {
			System.out.println("Yay 8");
		}
		
		if(ht2.toString().equals("22:B\n37:C\n12:A\n47:D") 
			&& ht2.toStringDebug().equals("[0]: null\n[1]: 22:B\n[2]: 37:C\n[3]: null\n[4]: null\n[5]: 12:A\n[6]: 47:D")) {
			System.out.println("Yay 9");
		}
	}
}