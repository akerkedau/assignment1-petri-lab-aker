public class PetriTests {
    private static int passed = 0, failed = 0;

    private static void check(String name, boolean condition) {
        if (condition) { passed++; System.out.println("PASS " + name); }
        else { failed++; System.out.println("FAIL " + name); }
    }

    public static void main(String[] args) {
        normalCases();
        boundaryCases();
        invalidCases();

        System.out.println();
        System.out.println("passed: " + passed + ", failed: " + failed);
    }

    // ---------- normal cases ----------
    private static void normalCases() {
        System.out.println("== normal ==");

        Microbe m = new Microbe("Ann", "E.coli", 60, 2.0);
        check("constructor keeps valid values",
                m.getName().equals("Ann") && m.getSpecies().equals("E.coli")
                        && m.getEnergy() == 60 && m.getSize() == 2.0
                        && m.getGeneration() == 1 && m.isAlive());

        Microbe shortOne = new Microbe("Sam", "Yeast");
        check("short constructor gives energy 50 and size 1.0",
                shortOne.getEnergy() == 50 && shortOne.getSize() == 1.0);

        Microbe eater = new Microbe("E", "E.coli", 30, 1.0);
        check("eat adds food", eater.eat(20) && eater.getEnergy() == 50);

        check("metabolism of size 1.5 is 5", new Microbe("a", "b", 50, 1.5).metabolism() == 5);

        Microbe liver = new Microbe("L", "E.coli", 50, 2.0);
        liver.live();
        check("live burns metabolism", liver.getEnergy() == 44 && liver.isAlive());

        Microbe bob = new Microbe("Bob", "E.coli", 90, 1.0);
        Microbe d = bob.divide();
        check("divide: parent keeps half, daughter gets the same",
                bob.getEnergy() == 45 && d != null && d.getEnergy() == 45
                        && d.getName().equals("Bob-g2") && d.getGeneration() == 2
                        && d.getSpecies().equals("E.coli") && d.getSize() == 1.0);

        PetriDish dish = new PetriDish("D", 5);
        dish.add(new Microbe("a", "x", 40, 1.0));
        dish.add(new Microbe("b", "x", 70, 1.0));
        dish.add(new Microbe("c", "x", 70, 1.0));
        check("strongest takes the first one on a tie", dish.strongest() == dish.get(1));
        check("averageEnergy of living microbes", dish.averageEnergy() == 60.0);

        PetriDish growing = new PetriDish("G", 5);
        growing.add(new Microbe("p", "x", 90, 1.0));
        int born = growing.tick();
        check("tick adds a daughter", born == 1 && growing.getCount() == 2
                && growing.getTickNumber() == 1 && growing.get(0).getEnergy() == 43);
    }

    // ---------- boundary cases ----------
    private static void boundaryCases() {
        System.out.println("== boundary ==");

        Microbe zero = new Microbe("Z", "x", 0, 1.0);
        check("energy 0 is valid and the microbe stays alive", zero.getEnergy() == 0 && zero.isAlive());
        zero.live();
        check("energy 0 dies on its first live()", !zero.isAlive() && zero.getEnergy() == 0);

        Microbe full = new Microbe("F", "x", 95, 1.0);
        full.eat(10);
        check("energy is capped at 100", full.getEnergy() == 100);

        Microbe big = new Microbe("B", "x", 50, 1.0);
        check("eat(Integer.MAX_VALUE) does not overflow",
                big.eat(Integer.MAX_VALUE) && big.getEnergy() == 100);

        check("size 0.5 and 10.0 are accepted",
                new Microbe("a", "x", 50, 0.5).getSize() == 0.5
                        && new Microbe("a", "x", 50, 10.0).getSize() == 10.0);

        check("canDivide at 80 yes, at 79 no",
                new Microbe("a", "x", 80, 1.0).canDivide() && !new Microbe("a", "x", 79, 1.0).canDivide());

        Microbe odd = new Microbe("O", "x", 81, 1.0);
        Microbe oddDaughter = odd.divide();
        check("divide with 81 gives 40 and 40", odd.getEnergy() == 40 && oddDaughter.getEnergy() == 40);

        PetriDish one = new PetriDish("one", 1);
        check("dish of capacity 1 takes one and rejects the next",
                one.add(new Microbe("a", "x")) && !one.add(new Microbe("b", "x")) && one.getCount() == 1);

        PetriDish full2 = new PetriDish("full", 1);
        Microbe parent = new Microbe("p", "x", 90, 1.0);
        full2.add(parent);
        int added = full2.tick();
        check("full dish: daughter lost, parent still gave half", added == 0
                && full2.getCount() == 1 && parent.getEnergy() == 43);

        check("capacity 100 is accepted", new PetriDish("d", 100).getCapacity() == 100);

        PetriDish edges = new PetriDish("e", 3);
        edges.add(new Microbe("a", "x"));
        check("get(count) and get(-1) return null", edges.get(1) == null && edges.get(-1) == null);

        PetriDish dead = new PetriDish("dead", 5);
        Microbe gone = new Microbe("g", "x", 0, 1.0);
        gone.live();
        dead.add(gone);
        check("no living microbes: strongest null, average 0.0",
                dead.strongest() == null && dead.averageEnergy() == 0.0);
    }

    // ---------- invalid cases ----------
    private static void invalidCases() {
        System.out.println("== invalid ==");

        Microbe bad = new Microbe("", "   ", 500, -3);
        check("invalid constructor values are replaced",
                bad.getName().equals("microbe") && bad.getSpecies().equals("unknown")
                        && bad.getEnergy() == 50 && bad.getSize() == 1.0);

        Microbe nulls = new Microbe(null, null, -1, Double.NaN);
        check("null names and NaN size are replaced",
                nulls.getName().equals("microbe") && nulls.getSpecies().equals("unknown")
                        && nulls.getEnergy() == 50 && nulls.getSize() == 1.0);

        Microbe m = new Microbe("Keep", "x", 50, 2.0);
        check("setName(blank) and setName(null) change nothing",
                !m.setName("  ") && !m.setName(null) && m.getName().equals("Keep"));
        check("setSize(NaN) and out of range change nothing",
                !m.setSize(Double.NaN) && !m.setSize(0.49) && !m.setSize(10.01) && m.getSize() == 2.0);
        check("setName and setSize accept valid values",
                m.setName("New") && m.setSize(3.0) && m.getName().equals("New") && m.getSize() == 3.0);

        Microbe hungry = new Microbe("H", "x", 50, 1.0);
        check("eat(0) and eat(-5) are rejected",
                !hungry.eat(0) && !hungry.eat(-5) && hungry.getEnergy() == 50);

        Microbe corpse = new Microbe("C", "x", 0, 1.0);
        corpse.live();
        check("a dead microbe cannot eat or divide",
                !corpse.eat(50) && corpse.getEnergy() == 0 && corpse.divide() == null);

        Microbe weak = new Microbe("w", "x", 70, 1.0);
        check("divide below 80 returns null and keeps energy",
                weak.divide() == null && weak.getEnergy() == 70);

        PetriDish dish = new PetriDish("  ", 0);
        check("blank label and capacity 0 become dish and 10",
                dish.getLabel().equals("dish") && dish.getCapacity() == 10);
        check("capacity 101 becomes 10", new PetriDish("d", 101).getCapacity() == 10);
        check("add(null) is rejected", !dish.add(null) && dish.getCount() == 0);

        PetriDish mixed = new PetriDish("mixed", 5);
        Microbe a = new Microbe("a", "x", 50, 1.0);
        Microbe deadB = new Microbe("b", "x", 0, 1.0);
        Microbe c = new Microbe("c", "x", 50, 1.0);
        deadB.live();
        mixed.add(a);
        mixed.add(deadB);
        mixed.add(c);
        int removed = mixed.removeDead();
        check("removeDead moves living left, keeps order, no gaps",
                removed == 1 && mixed.getCount() == 2 && mixed.get(0) == a && mixed.get(1) == c
                        && mixed.get(2) == null);
    }
}
