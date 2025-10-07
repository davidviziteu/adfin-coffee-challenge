package incompatibilityRules;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import coffee.Coffee;
import coffeeAddons.CoffeeAddon;
import enums.CoffeePrepSteps;

public class IncompatibilityManager {
    private static Map<CoffeePrepSteps, Set<String>> STEP_TO_ADDON_RULES;
    private static IncompatibilityManager instance;

    private IncompatibilityManager() {
        STEP_TO_ADDON_RULES = new HashMap<>();
    }

    public static IncompatibilityManager getInstance() {
        if (instance == null) {
            instance = new IncompatibilityManager();
        }
        return instance;
    }

    public void addRule(CoffeePrepSteps step, String incompatibleAddon) {
        if (STEP_TO_ADDON_RULES.containsKey(step)) {
            STEP_TO_ADDON_RULES.get(step).add(incompatibleAddon);
        } else {
            STEP_TO_ADDON_RULES.put(step, Set.of(incompatibleAddon));
        }
    }

    public void addRule(String addonName, CoffeePrepSteps incompatibleStep) {
        this.addRule(incompatibleStep, addonName);
    }

    public boolean canAdd(Coffee existingCoffee, CoffeeAddon newAddon) {
        for (CoffeePrepSteps step : existingCoffee.getSteps()) {
            if (STEP_TO_ADDON_RULES.containsKey(step) && STEP_TO_ADDON_RULES.get(step).contains(newAddon.getName())) {
                return false;
            }
        }

        return true;
    }
}
