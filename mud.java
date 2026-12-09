import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class mud {

    public interface MobListener {
        void mobEvent(String message);
    }

    player player = new player("Legend");
    rooms RedRoom;
    rooms GlowRoom;
    rooms InfiniteRoom;
    rooms Entrance;

    private volatile boolean finished = false;
    private final List<mob> mobs = new ArrayList<mob>();
    private ExecutorService service;
    private final List<MobListener> listeners = new CopyOnWriteArrayList<MobListener>();
    private final Random random = new Random();

    public static void main(String[] args) {
        mud game = new mud();
        game.setupWorld();
        new MUDGUI(game).setVisible(true);
        game.startMobs();
    }

    public void setupWorld() {
        item sword = new item("sword", "images/sword.png");
        item bracelet = new item("bracelet", "images/bracelet.png");
        item ring = new item("ring", "images/ring.png");

        Entrance = new rooms("Entrance", "You are in the entranceway of the maze, enter if you dare!", "images/room.png");
        RedRoom = new rooms("Start Room", "A plain stone room with doors to the east, west, and south.", "images/redroom.png");
        GlowRoom = new rooms("Left Room", "A dusty room with cobwebs in every corner.", "images/glowroom.png");
        InfiniteRoom = new rooms("Right Room", "A bright room with a window facing the sea.", "images/infiniteroom.png");
        RedRoom.addItem(sword);
        GlowRoom.addItem(bracelet);
        InfiniteRoom.addItem(ring);
        Entrance.addExit("north", RedRoom);
        RedRoom.addExit("south", Entrance);
        RedRoom.addExit("east", GlowRoom);
        RedRoom.addExit("west", InfiniteRoom);
        InfiniteRoom.addExit("east", RedRoom);
        GlowRoom.addExit("west", RedRoom);

        player.setCurrentRoom(Entrance);

        addMob(new mob("Goblin", GlowRoom, 3000, this));
        addMob(new mob("Ghost", InfiniteRoom, 4500, this));
    }

    private void addMob(mob m) {
        mobs.add(m);
        m.getCurrentRoom().addMob(m);
    }

    public void startMobs() {
        service = Executors.newFixedThreadPool(mobs.size(), r -> {
            Thread t = new Thread(r);
            t.setDaemon(true);
            return t;
        });
        for (mob m : mobs) {
            service.execute(m);
        }
    }

    public void shutdown() {
        for (mob m : mobs) {
            m.stop();
        }
        if (service != null) {
            service.shutdownNow();
        }
    }

    public void addListener(MobListener listener) {
        listeners.add(listener);
    }

    private void fireEvent(String message) {
        for (MobListener l : listeners) {
            l.mobEvent(message);
        }
    }

    public synchronized void moveMob(mob m, boolean fled) {
        rooms from = m.getCurrentRoom();
        List<String> exits = from.getExitNames();
        if (exits.isEmpty()) {
            return;
        }
        String direction = exits.get(random.nextInt(exits.size()));
        rooms to = from.getExit(direction);

        from.removeMob(m);
        to.addMob(m);
        m.setCurrentRoom(to);

        rooms playerRoom = player.getCurrentRoom();
        if (from == playerRoom || to == playerRoom) {
            String message = null;
            if (!fled) {
                if (from == playerRoom) {
                    message = "The " + m.getName() + " wanders out to the " + direction + ".";
                } else {
                    message = "A " + m.getName() + " wanders in!";
                }
            }
            fireEvent(message);
        }
    }

    private boolean isDirection(String command) {
        return command.equals("north") || command.equals("south")
                || command.equals("east") || command.equals("west");
    }

    public rooms getCurrentRoom() {
        return player.getCurrentRoom();
    }

    public synchronized String processCommand(String input) {
        String[] parts = input.trim().split("\\s+", 2);
        String command = parts[0].toLowerCase();
        String itemName = parts.length > 1 ? parts[1] : "";

        if (command.equals("exit")) {
            finished = true;
            shutdown();
            return "Goodbye!";
        }
        else if (isDirection(command)) {
            rooms next = player.getCurrentRoom().getExit(command);
            if (next == null) {
                return "You can't go that way.";
            }
            player.setCurrentRoom(next);
            String message = "You move " + command + ".";
            for (mob m : next.getMobs()) {
                message += " You see a " + m.getName() + " here!";
            }
            return message;
        }
        else if (command.equals("get")) {
            if (itemName.isEmpty()) {
                return "Get what?";
            }
            rooms here = player.getCurrentRoom();
            mob target = here.findMob(itemName);
            if (target != null) {
                moveMob(target, true);
                return "The " + target.getName() + " runs away!";
            } else if (here.hasItem(itemName)) {
                item found = here.findItem(itemName);
                here.removeItem(found);
                player.getInventory().addItem(found);
                return "You pick up the " + found.name + ".";
            } else {
                return "There's no " + itemName + " in the room.";
            }
        }
        else if (command.equals("drop")) {
            if (itemName.isEmpty()) {
                return "Drop what?";
            } else if (player.getInventory().hasItem(itemName)) {
                item found = player.getInventory().findItem(itemName);
                player.getInventory().removeItem(found);
                player.getCurrentRoom().addItem(found);
                return "You drop the " + found.name + ".";
            } else {
                return "You don't have a " + itemName + ".";
            }
            
        }
        else if (command.equals("inventory")) {
            return "Check the Inventory panel.";
        }
        return "Unknown command. Try north, south, east, west, get <item or mob>, drop <item>, or exit.";
        //defense and health bars
    }
    public java.util.List<item> getInventory() {
        return player.getInventory().getItems();
    }

    public int getHealth() {
        return player.getHealth();
    }

    public int getDefense() {
        return player.getDefense();
    }

    public boolean isFinished() {
        return finished;
    }
}