package order;

import coffeeAddons.AddonSelection;

import java.util.List;

//initially I imported UUID but I realized that I can do something else to increase readability
class UUID {
    static int counter = 1;
    static String prefix = "COFFEE_ORDER_";

    static String generateUUID() {
        return prefix + counter++;
    }
}

public record CoffeeOrder(String id, int coffeeIndex, List<AddonSelection> addonSelections) {
    public CoffeeOrder(int coffeeIndex, List<AddonSelection> addonSelections) {
        this(UUID.generateUUID(), coffeeIndex, List.copyOf(addonSelections));
    }
}
