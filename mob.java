import java.util.concurrent.ThreadLocalRandom;

public class mob implements Runnable {
    private final String name;          
    private final long intervalMs;      
    private final mud game;             
    private volatile rooms currentRoom; 
    private volatile boolean running = true; 

    
    public mob(String name, rooms startRoom, long intervalMs, mud game) {
        this.name = name;
        this.currentRoom = startRoom;
        this.intervalMs = intervalMs;
        this.game = game;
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

   
    public void stop() {
        running = false;
    }

   
    @Override
    public void run() {
        while (running) {
            try {
                
                Thread.sleep(intervalMs + ThreadLocalRandom.current().nextInt(500));
            } catch (InterruptedException e) {
                
                Thread.currentThread().interrupt();
                break;
            }
            if (running) {
                game.moveMob(this, false);
            }
        }
    }
}

/*

LEX MOBS CODE

import java.util.List;
import java.util.Random;
import java.util.concurrent.ThreadLocalRandom;

public class MOB implements Runnable {
	private final String name;
	private final long intervalMs;
	private final MUD game;
	private Rooms currentRoom;
	private volatile boolean running = true;
	private final Random random = new Random();
	private final String imagePath;
	
	public MOB(String name, Rooms startRoom, MUD game, long intervalMs, String imagePath) {
		this.name = name;
		this.currentRoom = startRoom;
		this.game = game;
		this.intervalMs = intervalMs;
		this.imagePath = imagePath;
	}
	
	public String getName() {
		return name;
	}
	
	public String getImage() {
		return imagePath;
	}
	
	public synchronized Rooms getCurrentMRoom() {
		return currentRoom;
	}
	
	public void setCurrentRoom(Rooms room) {
		this.currentRoom = room;
	}
	
	public void stop() {
		running = false;
	}
	
	@Override
	public void run() {
		while (running) {
			try {
				Thread.sleep(intervalMs + ThreadLocalRandom.current().nextInt(500));
			} catch (InterruptedException e) {
				Thread.currentThread().interrupt();
				break;
			}
			if (running) {
				game.moveMob(this, false);
			}
		}
	}
}
*/
