import java.util.ArrayList;
import java.util.List;

public class inventory {
    private List<item> items;

    public inventory() {
        this.items = new ArrayList<item>();
    }

    public synchronized void addItem(item i) {
        items.add(i);
    }

    public synchronized void removeItem(item i) {
        items.remove(i);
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

    public synchronized List<item> getItems() {
        return new ArrayList<item>(items);
    }
    public synchronized int totalHealthBonus() {
        int total = 0;
        for (item i : items) {
            total += i.getHealthBonus();
        }
        return total;
    }

    public synchronized int totalDefenseBonus() {
        int total = 0;
        for (item i : items) {
            total += i.getDefenseBonus();
        }
        return total;
    }
}