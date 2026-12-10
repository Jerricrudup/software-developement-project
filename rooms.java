import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class rooms {
    private String name;
    private String description;
    private String imagePath;
    private List<item> items;
    private List<mob> mobs;
    private Map<String, rooms> exits;

    public rooms(String name, String description, String imagePath) {
        this.name = name;
        this.description = description;
        this.imagePath = imagePath;
        this.items = new ArrayList<item>();
        this.mobs = new ArrayList<mob>();
        this.exits = new LinkedHashMap<String, rooms>();
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public String getImagePath() {
        return imagePath;
    }

    public synchronized void addExit(String direction, rooms room) {
        exits.put(direction, room);
    }

    public synchronized rooms getExit(String direction) {
        return exits.get(direction);
    }

    public synchronized List<String> getExitNames() {
        return new ArrayList<String>(exits.keySet());
    }

    public synchronized void addItem(item i) {
        items.add(i);
    }

    public synchronized void removeItem(item i) {
        items.remove(i);
    }

    public synchronized List<item> getItems() {
        return new ArrayList<item>(items);
    }

    public synchronized item findItem(String itemName) {
        for (item i : items) {
            if (i.name.equalsIgnoreCase(itemName)) {
                return i;
            }
        }
        return null;
    }

    public synchronized boolean hasItem(String itemName) {
        return findItem(itemName) != null;
    }

    public synchronized void addMob(mob m) {
        mobs.add(m);
    }

    public synchronized void removeMob(mob m) {
        mobs.remove(m);
    }

    public synchronized List<mob> getMobs() {
        return new ArrayList<mob>(mobs);
    }

    public synchronized mob findMob(String mobName) {
        for (mob m : mobs) {
            if (m.getName().equalsIgnoreCase(mobName)) {
                return m;
            }
        }
        return null;
    }
}
/*

LEX ROOM CODE

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;

public class Rooms {
	
	private final String description;
	private final String name;
	private final List<Items> items = new ArrayList<Items>();
	private final Map<String, Rooms> exits = new LinkedHashMap<>();
	private final String imagePath;
	private final List<MOB> mobs = new ArrayList<MOB>();
	
	public Rooms(String name, String description, String imagePath) {
		this.description = description;
		this.name = name;
		this.imagePath = imagePath;
	}
	
	public String getName() {
		return name;
	}
	
	public String getDescription() {
		return description;
	}
	
	public synchronized void addExit (String direction, Rooms room) {
		exits.put(direction, room);
	}
	
	public synchronized Rooms getExit (String direction) {
		return exits.get(direction);
	}
	
	public synchronized List<String> getExitNames() {
		return new ArrayList<>(exits.keySet());
	}
	
	public String getImagePath() {
		return imagePath;
	}
	
	public synchronized void addItem (Items i) {
		items.add(i);
	}
	
	public synchronized void addMob(MOB m) {
		mobs.add(m);
	}
	
	public synchronized void removeMob(MOB m) {
		mobs.remove(m);
	}
	
	public synchronized List<MOB> getMobs() {
		return new ArrayList<MOB>(mobs);
	}
	
	public synchronized MOB findMob(String mobName) {
		for (MOB m : mobs) {
			if (m.getName().equalsIgnoreCase(mobName)) {
				return m;
			}
		}
		return null;
	}
	
	//changed v
	public synchronized Items removeItem (String itemName) {
		for (Items item : items) {
			if (item.getName().equalsIgnoreCase(itemName)) {
				items.remove(item);
				return item;
			}
		}
		return null;
	}
	
	//changed v
	public List<Items> getItems() {
		return Collections.unmodifiableList(items);
	}
	
	public boolean hasItem(String itemName) {
		for (Items i : items) {
			if (i.name.equals(itemName)) {
				return true;
			}
		}
		return false;
	}
	
	public Items findItem(String itemName) {
		for (Items i : items) {
			if (i.name.equals(itemName)) {
				return i;
			}
		}
		return null;
	}
	
	public void show() {
		System.out.println(name);
		System.out.print("Exits: ");
		for (String direction: exits.keySet()) {
			System.out.print(direction + " ");
		}
		System.out.println();
		System.out.print("Items: ");
		for (Items i: items) {
			System.out.print(i.name + " ");
		}
		System.out.println();
	}
	
}
*/