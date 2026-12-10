public class item {
    public final String name;
    private final String imagePath;
    private final int healthBonus;    // how much carrying this adds to health
    private final int defenseBonus;   // how much carrying this adds to defense

    public item(String name, String imagePath) {
        this(name, imagePath, 0, 0);
    }

    public item(String name, String imagePath, int healthBonus, int defenseBonus) {
        this.name = name;
        this.imagePath = imagePath;
        this.healthBonus = healthBonus;
        this.defenseBonus = defenseBonus;
    }

    public String getName() { return name; }
    public String getImagePath() { return imagePath; }
    public int getHealthBonus() { return healthBonus; }
    public int getDefenseBonus() { return defenseBonus; }
}

/*

LEX CODE

public class Items {
	
	public final String name;
	public final String imagePath;
	
	public Items(String name, String imagePath) {
		this.name = name;
		this.imagePath = imagePath;
	}
	
	public String getName() {
		return name;
	}
	
	public String getImagePath() {
		return imagePath;
	}
	
	@Override
	public String toString() {
		return name;
	}
}
*/