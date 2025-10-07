package validation;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import coffee.Coffee;
import coffeeAddons.CoffeeAddon;
import incompatibilityRules.IncompatibilityManager;
import coffeeAddons.AddonSelection;
import order.CoffeeOrder;

public class AddonValidator implements IValidator<CoffeeAddon> {

    private static AddonValidator instance;

    private AddonValidator() {
    }

    public static AddonValidator getInstance() {
        if (instance == null) {
            synchronized (AddonValidator.class) {
                if (instance == null) {
                    instance = new AddonValidator();
                }
            }
        }
        return instance;
    }

    @Override
    public void validate(CoffeeAddon addon) throws ValidationException {
        if (addon == null) {
            throw new ValidationException("Addon cannot be null");
        }

        String name = addon.getName();
        if (name == null || name.length() < 2) {
            throw new ValidationException("Addon name must be at least 2 characters long");
        }

        Float price = addon.getPrice();
        if (price == null || price < 0) {
            throw new ValidationException("Addon price cannot be negative");
        }
    }

    private void validateSelections(CoffeeOrder order, List<CoffeeAddon> availableAddons) throws Exception {
        for (AddonSelection as : order.addonSelections()) {
            if(availableAddons.size() <= as.addonIndex())
                throw new Exception("Incorrect addon index " + as.addonIndex());
            if(as.addonSubtypeIndex() > -1){
                List<String> addonSubtypesList = availableAddons.get(as.addonIndex()).getSubTypes();
                if(Objects.isNull(addonSubtypesList) || addonSubtypesList.size() <= as.addonSubtypeIndex())
                    throw new Exception("Incorrect addon subtype index " + as.addonIndex());
            }
        }
    }

    private void validateAddonLimits(CoffeeOrder order, List<CoffeeAddon> availableAddons) throws Exception {
        Map<String, Integer> addonSubtypeCount = new HashMap<>();
        for (AddonSelection as : order.addonSelections()) {
            CoffeeAddon addon = availableAddons.get(as.addonIndex());
            int currentCount = addonSubtypeCount.getOrDefault(addon.getName(), 0);
            if (currentCount >= addon.getMaxPerCoffee()) {
                throw new Exception("Order " + order.id() + " Max per coffee reached for addon " + addon.getName());
            }

            addonSubtypeCount.put(addon.getName(), currentCount + 1);
        }
    }

    private void validateAddonIncompatibility(CoffeeOrder order, Coffee coffee,
                                              List<CoffeeAddon> availableAddons) throws Exception {
        IncompatibilityManager incompMgr = IncompatibilityManager.getInstance();
        for (AddonSelection as : order.addonSelections()) {
            CoffeeAddon addon = availableAddons.get(as.addonIndex());

            if (!incompMgr.canAdd(coffee, addon)){
                throw new Exception("Order " + order.id() + " Addon is incompatible with the coffee steps " + addon.getName());
            }
        }
    }

    public void validateAddonSelections(CoffeeOrder order, Coffee coffee,
                                        List<CoffeeAddon> availableAddons) throws Exception {

        this.validateSelections(order, availableAddons);
        this.validateAddonLimits(order, availableAddons);
        this.validateAddonIncompatibility(order, coffee, availableAddons);
    }

}
