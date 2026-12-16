/**
 * A single microbe: it eats, burns energy, divides and dies.
 * Every field is private and every value is checked before it is stored.
 */
public class Microbe {
    private String name;
    private final String species;
    private int energy;          // always 0..100
    private double size;        // always 0.5..10.0
    private int generation;
    private boolean alive;

    public Microbe(String name, String species, int energy, double size) {
        if (name == null || name.isBlank()) {
            this.name = "microbe";
        } else {
            this.name = name;
        }

        if (species == null || species.isBlank()) {
            this.species = "unknown";
        } else {
            this.species = species;
        }

        if (energy >= 0 && energy <= 100) {
            this.energy = energy;
        } else {
            this.energy = 50;
        }

        if (size >= 0.5 && size <= 10.0) {
            this.size = size;
        } else {
            this.size = 1.0;
        }

        this.generation = 1;
        this.alive = true;
    }

    public Microbe(String name, String species) {
        this(name, species, 50, 1.0);
    }

    // ---------- getters ----------

    public String getName() {
        return name;
    }

    public String getSpecies() {
        return species;
    }

    public int getEnergy() {
        return energy;
    }

    public double getSize() {
        return size;
    }

    public int getGeneration() {
        return generation;
    }

    public boolean isAlive() {
        return alive;
    }

    // ---------- setters (only name and size) ----------

    public boolean setName(String name) {
        if (name == null || name.isBlank()) {
            return false;
        }
        this.name = name;
        return true;
    }

    public boolean setSize(double size) {
        if (!(size >= 0.5 && size <= 10.0)) {   // also rejects NaN
            return false;
        }
        this.size = size;
        return true;
    }

    // ---------- behaviour ----------

    public boolean eat(int food) {
        if (!alive || food <= 0) {
            return false;
        }
        // compare with the free space, so a huge food cannot overflow energy + food
        if (food >= 100 - energy) {
            energy = 100;
        } else {
            energy += food;
        }
        return true;
    }

    public int metabolism() {
        return (int) Math.ceil(size * 3);
    }

    public void live() {
        if (!alive) {
            return;
        }
        energy -= metabolism();
        if (energy <= 0) {
            energy = 0;
            alive = false;
        }
    }

    public boolean canDivide() {
        return alive && energy >= 80;
    }

    public Microbe divide() {
        if (!canDivide()) {
            return null;
        }
        energy = energy / 2;
        Microbe daughter = new Microbe(name + "-g" + (generation + 1), species, energy, size);
        daughter.generation = generation + 1;   // same class, so the private field is reachable
        return daughter;
    }

    @Override
    public String toString() {
        return String.format("%s %s gen %d | energy %d | size %.1f | %s",
                name, species, generation, energy, size, alive ? "alive" : "dead");
    }
}
