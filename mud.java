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

/*
LEX MUD/GAME CODE

import java.util.List;
import java.util.Random;
import java.util.Scanner;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.ArrayList;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.awt.Image;
import java.awt.event.ActionEvent;

import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.DefaultListModel;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

public class MUD {
	
	
	public interface mobListener {
		void mobEvent(String message);
	}
	
	Player player = new Player("Bob");
	
	private volatile boolean finished = false;
	private final List<MOB> mobs = new ArrayList<MOB>();
	private ExecutorService mobEx;
	private final List<mobListener> listeners = new CopyOnWriteArrayList<mobListener>();
	private final Random random = new Random();
	
	public void setUpWorld() {
		Items sword = new Items("sword", "images/sword.png");
		Items bracelet = new Items("bracelet", "images/bracelet.png");
		Items ring = new Items("ring", "images/ring.png");
		Items toy = new Items("toy", "images/toy.png");
		Items coin = new Items ("coin", "images/coin.png");
		Items gem = new Items("gem", "images/bluegem.png");
		
		Rooms startRoom = new Rooms("Entrance", "YOU HAVE ARE IN THE ENTRANCE, CHOOSE YOUR FATE", "images/room.png");
		Rooms roomLeft = new Rooms("Glow Room", "YOU HAVE ENTERED THE GLOW ROOM.", "images/room1.png");
		Rooms roomRight = new Rooms("Hall Room","YOU HAVE ENTERED THE RED ROOM.", "images/room2.png");
		Rooms roomFlower = new Rooms("Flower Room", "YOU HAVE ENTERED THE FLOWER ROOM.", "images/flowerroom.png");
		Rooms roomDark = new Rooms("Dark Room", "YOU HAVE ENTERED THE DARK ROOM.", "images/darkroom.png");
		Rooms roomBoss = new Rooms("Boss Room", "YOU HAVE ENTERED THE BOSS ROOM.", "images/bossroom.png");
		Rooms roomRed = new Rooms("Red Room", "YOU HAVE ENTERED THE RED ROOM.", "images/room3.png");
		Rooms roomChoice = new Rooms("Final Room?", "YOU HAVE ENTERED THE ROOM OF CHOICES. WHICH IS THE EXIT?", "images/choiceroom.png");
		
		/*startRoom.addItem(sword);
		roomLeft.addItem(bracelet);
		roomRight.addItem(ring);
		roomFlower.addItem(toy);
		roomDark.addItem(coin);
		roomDark.addItem(gem);
		
		startRoom.addExit("east", roomRight);
		startRoom.addExit("west", roomLeft);
		
		roomLeft.addExit("east", startRoom);
		roomLeft.addExit("west", roomDark);
		
		roomRight.addExit("west", startRoom);
		roomRight.addExit("north", roomFlower);
		
		roomFlower.addExit("south", roomRight);
		roomFlower.addExit("east", roomRed);
		
		roomDark.addExit("east", roomLeft);
		roomDark.addExit("north", roomBoss);
		
		roomBoss.addExit("south", roomDark);
		roomBoss.addExit("north", roomChoice);
		
		roomRed.addExit("west", roomFlower);
		
		roomChoice.addExit("east", startRoom);
		roomChoice.addExit("west", startRoom);
		roomChoice.addExit("south", roomBoss);
		
		player.setCurrentRoom(startRoom);
		
		addMob(new MOB("Gooey", roomDark, this, 3500, "images/bluemob.png"));
		addMob(new MOB("Mucky", roomLeft,this, 5000, "images/muckmob.png"));
		}
	}
	
	public synchronized String processCommand(String input) {
		if (input == null || input.trim().isEmpty()) {
			return "Please enter a command";
		}
		String[] words = input.trim().split("\\s+", 2);
		String verb = words[0].toLowerCase();
		String argument = words.length > 1 ? words[1] : "";
		
		switch (verb) {
			case "grab":
				return argument.isEmpty() ? "Grab what?" : grab(argument);
			case "drop":
				return argument.isEmpty() ? "Drop what?" : drop(argument);
			case "attack":
				return argument.isEmpty() ? "Attack what?" : attack(argument);
			case "north":
			case "south":
			case "east":
			case "west":
				return move(verb);
			case "exit":
				finished = true;
				shutdown();
				return "Goodbye!";
			default:
				return "I don't understand \"" + input.trim() + "\". " + "Try: north, south, east, west, get <item>, drop <item>, exit.";
		}
	}
	
	private String move(String direction) {
		Rooms next = player.getCurrentRoom().getExit(direction);
		if (next == null) {
			return "You can't go that way";
		}
		player.setCurrentRoom(next);
		return "You walk " + direction;
	}
	
	private String grab(String itemName) {
		Items item = player.getCurrentRoom().removeItem(itemName);
		if (item == null) {
			return "There is no " + itemName;
		}
		player.getInventory().addItem(item);
		return "You grabbed the " + item.getName();
	}
	
	private String drop(String itemName) {
		for (Items item : player.getInventory().getItems()) {
			if (item.getName().equalsIgnoreCase(itemName)) {
				player.getInventory().removeItem(item);
				player.getCurrentRoom().addItem(item);
				return "You dropped the " + item.getName();
			}
		}
		return "You aren't carrying the " + itemName;
	}
	
	private String attack(String mobName) {
		Rooms here = player.getCurrentRoom();
		MOB target = here.findMob(mobName);
		for (MOB mob : mobs) {
			if (mob.getName().equalsIgnoreCase(mobName) && mob.getCurrentMRoom() == here) {
				moveMob(target, true);
				return mob.getName() + "runs away!";
			}
		}
		return mobName + "is not here.";
	}
	
	public boolean isFinished() {
		return finished;
	}
	
	private void addMob(MOB m) {
		mobs.add(m);
		m.getCurrentMRoom().addMob(m);
	}
	
	public synchronized List<MOB> getMobsInCurrentRoom() {
		List<MOB> here = new ArrayList<>();
		for (MOB mob : mobs) {
			if (mob.getCurrentMRoom() == player.getCurrentRoom()) {
				here.add(mob);
			}
		}
		return here;
	}
	
	public void startMobs() {
		mobEx = Executors.newFixedThreadPool(mobs.size(), r -> {
			Thread t = new Thread(r);
			t.setDaemon(true);
			return t;
		});
		for (MOB m : mobs) {
			mobEx.execute(m);
		}
	}
	
	public void shutdown() {
		for (MOB m : mobs) {
			m.stop();
		}
		if (mobEx != null) {
			mobEx.shutdownNow();
		}
	}
	
	public void addListener(mobListener l) {
		listeners.add(l);
	}
	
	private void fireEvent(String message) {
		for (mobListener l : listeners) {
			l.mobEvent(message);
		}
	}

	public synchronized void moveMob(MOB m, boolean fled) {
		Rooms from = m.getCurrentMRoom();
		List<String> exits = from.getExitNames();
		if (exits.isEmpty()) {
			return;
		}
		String direction = exits.get(random.nextInt(exits.size()));
		Rooms to = from.getExit(direction);
		
		from.removeMob(m);
		to.addMob(m);
		m.setCurrentRoom(to);
	}
*/