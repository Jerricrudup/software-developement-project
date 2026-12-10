public class player {
    private final String name;
    private volatile rooms currentRoom;
    private final inventory inventory;

    public player(String name) {
        this.name = name;
        this.inventory = new inventory();
    }

    public String getName() {
        return name;
    }

    public rooms getCurrentRoom() {
        return currentRoom;
    }

    public void setCurrentRoom(rooms room) {
        this.currentRoom = room;
    }

    public inventory getInventory() {
        return inventory;
    }
   // Starting values for the bars
private static final int BASE_HEALTH = 50;
private static final int BASE_DEFENSE = 20;

public int getHealth() {
    return Math.max(0, Math.min(100, BASE_HEALTH + inventory.totalHealthBonus()));
}

// keep between 0-100
public int getDefense() {
    return Math.max(0, Math.min(100, BASE_DEFENSE + inventory.totalDefenseBonus()));
}
}


/*

LEX CODE

public class Player {
	
	private String name;
	private Rooms currentroom;
	private Inventory inventory;
	
	public Player(String name) {
		this.name = name;
		this.inventory = new Inventory();
	}
	
	public Rooms getCurrentRoom() {
		return currentroom;
	}
	
	public void setCurrentRoom (Rooms room) {
		this.currentroom = room;
	}
	
	public Inventory getInventory() {
		return inventory;
	}
	
}
*/