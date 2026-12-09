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