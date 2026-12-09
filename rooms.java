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