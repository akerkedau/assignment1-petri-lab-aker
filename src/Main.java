public class Main {
    public static void main(String[] args) {
        // validation demo: every value here is invalid and gets replaced
        Microbe invalid = new Microbe("", "E.coli", 500, -3);
        System.out.println("Invalid input -> " + invalid);
        System.out.println();

        PetriDish dish = new PetriDish("Dish A", 12);

        dish.add(new Microbe("Akerke", "E.coli", 70, 1.0));
        dish.add(new Microbe("Bob", "E.coli", 90, 1.0));
        dish.add(new Microbe("Tiny", "E.coli", 40, 0.5));
        dish.add(new Microbe("Yeasty", "S.cerevisiae", 60, 2.0));
        dish.add(new Microbe("Giant", "S.cerevisiae", 45, 5.0));
        dish.add(new Microbe("Spore", "B.subtilis"));

        dish.printReport();
        System.out.println();

        int ticks = 10;
        for (int t = 1; t <= ticks; t++) {
            // feed for the first ticks, then stop: big microbes starve first
            if (t <= 4) {
                dish.feedAll(15);
                System.out.println("Fed everyone 15");
            }
            int born = dish.tick();
            System.out.println("Tick " + dish.getTickNumber() + ": " + born + " daughter(s) added");
            dish.printReport();

            int removed = dish.removeDead();
            if (removed > 0) {
                System.out.println("Removed " + removed + " dead microbe(s)");
            }
            System.out.println();
        }

        System.out.println(dish);
        System.out.println("Strongest: " + dish.strongest());
        System.out.printf("Average energy: %.1f%n", dish.averageEnergy());
    }
}
