import enums.CoffeePrepSteps;
import incompatibilityRules.IncompatibilityManager;
import coffeeAddons.AddonSelection;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

import coffee.Coffee;
import coffee.CoffeeCup;
import coffeeAddons.CoffeeAddon;
import order.CoffeeOrder;

public class CoffeeMachineExample {
    public static void main(String[] args) throws Exception {
        List<Coffee> coffees = null;
        List<CoffeeAddon> addons = null;
        Stats stats = null;
        IncompatibilityManager incompatibilityManager = null;
        try {

            coffees = List.of(
                    Coffee.fromSerializedData("espresso", 1.0f,
                            List.of(CoffeePrepSteps.GRIND_BEANS, CoffeePrepSteps.BREW_SHOT)),
                    Coffee.fromSerializedData("double espresso", 1.5f,
                            List.of(CoffeePrepSteps.GRIND_BEANS, CoffeePrepSteps.BREW_DOUBLE_SHOT)),
                    Coffee.fromSerializedData("americano", 1.2f,
                            List.of(CoffeePrepSteps.BREW_ESPRESSO, CoffeePrepSteps.ADD_HOT_WATER)),
                    Coffee.fromSerializedData("latte", 2.0f,
                            List.of(CoffeePrepSteps.BREW_ESPRESSO, CoffeePrepSteps.STEAM_MILK, CoffeePrepSteps.MIX)),
                    Coffee.fromSerializedData("cappuccino", 2.2f,
                            List.of(CoffeePrepSteps.BREW_ESPRESSO, CoffeePrepSteps.STEAM_MILK,
                                    CoffeePrepSteps.ADD_MILK_FOAM)));

            addons = List.of(
                    CoffeeAddon.fromSerializedData("milk", 0.5f, List.of("regular", "soy", "almond"), 1),
                    CoffeeAddon.fromSerializedData("sugar", 0.25f),
                    CoffeeAddon.fromSerializedData("whipped cream", 1.0f),
                    CoffeeAddon.fromSerializedData("syrup", 0.5f, List.of("vanilla", "caramel", "hazelnut"), 2));

            stats = new Stats(coffees, addons);

            incompatibilityManager = IncompatibilityManager.getInstance();
            incompatibilityManager.addRule(CoffeePrepSteps.STEAM_MILK, "whipped cream");

        } catch (Exception e) {
            // out of mem exceptions...
            System.out.println("Error loading coffees and addons");
            System.exit(1);
        }

        try (CoffeeMachine machine = new CoffeeMachine(4, stats, coffees, addons)) {
            machine.listCoffees();
            machine.listAddons();

            CompletableFuture<CoffeeCup> f1 = machine.submit(new CoffeeOrder(0, List.of(new AddonSelection(0, 0))));
            CompletableFuture<CoffeeCup> f2 = machine.submit(new CoffeeOrder(1, List.of(new AddonSelection(1, -1))));
            CompletableFuture<CoffeeCup> f3 = machine.submit(new CoffeeOrder(2,
                    List.of(new AddonSelection(3, 1), new AddonSelection(3, 2), new AddonSelection(1, -1))));
            CompletableFuture<CoffeeCup> f4 = machine.submit(new CoffeeOrder(3, List.of(new AddonSelection(3, 0))));
            CompletableFuture<CoffeeCup> f5 = machine.submit(new CoffeeOrder(3, List.of(new AddonSelection(2, -1))));
            CompletableFuture<CoffeeCup> f6 = machine
                    .submit(new CoffeeOrder(1, List.of(new AddonSelection(0, 0), new AddonSelection(0, 1))));

            CoffeeCup cc1 = f1.get(3, TimeUnit.SECONDS);
            CoffeeCup cc2 = f2.get(3, TimeUnit.SECONDS);
            CoffeeCup cc3 = f3.get(3, TimeUnit.SECONDS);
            CoffeeCup cc4 = f4.get(3, TimeUnit.SECONDS);
            CoffeeCup cc5 = f5.get(3, TimeUnit.SECONDS);
            CoffeeCup cc6 = f6.get(3, TimeUnit.SECONDS);

            System.out.println();

            System.out.println(cc1.description());
            System.out.println(cc2.description());
            System.out.println(cc3.description());
            System.out.println(cc4.description());
            System.out.println(cc5.description());
            System.out.println(cc6.description());

            System.out.println();

            machine.printStats();
        }
    }
}
