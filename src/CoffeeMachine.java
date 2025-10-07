import coffee.Coffee;
import coffee.CoffeeCup;
import coffeeAddons.AddonAdapter;
import coffeeAddons.CoffeeAddon;
import coffeeAddons.AddonSelection;
import order.CoffeeOrder;
import validation.AddonValidator;

import java.util.*;
import java.util.concurrent.*;

final class CoffeeMachine implements AutoCloseable {
    private final ExecutorService pool;
    private final Stats stats;
    private final List<Coffee> coffeeList;
    private final List<CoffeeAddon> coffeeAddonList;

    public CoffeeMachine(int workers, Stats stats, List<Coffee> coffeeList, List<CoffeeAddon> coffeeAddonList) {
        this.pool = Executors.newFixedThreadPool(workers);
        this.stats = stats;
        this.coffeeList = coffeeList;
        this.coffeeAddonList = coffeeAddonList;
    }

    public CompletableFuture<CoffeeCup> submit(CoffeeOrder order) {
        return CompletableFuture.supplyAsync(() -> process(order), pool);
    }

    public void listCoffees() {
        System.out.println("Coffees:");
        for (var i = 0; i < coffeeList.size(); i++) {
            Coffee c = coffeeList.get(i);
            System.out.println(i + ". " + c.getName() + " -- Price: $" + c.getPrice());
        }
    }

    public void listAddons() {
        System.out.println();
        System.out.println("Addons:");
        for (var i = 0; i < coffeeAddonList.size(); i++) {
            CoffeeAddon c = coffeeAddonList.get(i);
            System.out
                    .println(i + ". " + c.getName() + " -- Price: $" + c.getPrice()
                            + (c.getMaxPerCoffee() == Integer.MAX_VALUE ? ""
                                    : " -- Max per coffee: " + c.getMaxPerCoffee()));

            if (c.getSubTypes() != null && !c.getSubTypes().isEmpty()) {
                for (var j = 0; j < c.getSubTypes().size(); j++) {
                    System.out.println("  " + j + ". " + c.getSubTypes().get(j));
                }
                System.out.println();
            }
        }
    }

    public void printStats() {
        System.out.println(stats.toString());
    }

    private CoffeeCup process(CoffeeOrder order) {
        CoffeeCup emptyCup = new CoffeeCup(order.id() + " empty cup");
        StringBuilder coffeeCupLiquid = new StringBuilder(order.id().toString() + " ");
        try {
            Coffee c = coffeeList.get(order.coffeeIndex());
            coffeeCupLiquid.append(c.getName());

            AddonValidator.getInstance().validateAddonSelections(order, c, coffeeAddonList);

            for (AddonSelection as : order.addonSelections()) {
                coffeeCupLiquid.append(" & ").append(AddonAdapter.toName(as, coffeeAddonList));
            }

            stats.recordSuccess(c, order);
        } catch (Exception ex) {
            stats.recordFailure();
            System.out.println("Error for coffee order " + order.id() + ": " + ex.getMessage());
            return emptyCup;
        }

        return new CoffeeCup(coffeeCupLiquid.toString());
    }

    @Override
    public void close() {
        pool.shutdown();
    }
}