package il.ac.tau.cs.software1.inventory;

/*
 * A simple array-based Inventory (Question 6).
 */
public class NaiveInventory implements Inventory {

	private static final int INITIAL_CAPACITY = 100;
	private Collectible [] collectibles;
	private int actually_stored;

	// TODO: add the fields:
	//       - an array of Collectibles (it may be larger than the number of items actually stored)
	//       - an int that counts how many items are actually stored

	public NaiveInventory() {
		collectibles = new Collectible[INITIAL_CAPACITY];
		actually_stored = 0;
	}

	@Override
	public void collect(Collectible collectible) {
		if(actually_stored<collectibles.length){
			collectibles[actually_stored] = collectible;
		}
		else{
			Collectible [] new_collectibles = new Collectible[collectibles.length*2];
			for(int i =0 ; i<collectibles.length ; i++){
				new_collectibles[i] = collectibles[i];
			}
			new_collectibles[collectibles.length] = collectible;
			collectibles = new_collectibles;
		}
		actually_stored++;

	}

	@Override
	public float getTotalWeight() {
		float total_weight = 0;
		for(int i=0; i< actually_stored; i++){
			total_weight += collectibles[i].getWeight();
		}
		return total_weight;
	}

	@Override
	public int getCurrentCount() {
		return actually_stored;
		
	}

	// Returns the array of Collectibles that is stored in the field of this class
	public Collectible[] getCollArr() {
		return collectibles;
	
	}
}
