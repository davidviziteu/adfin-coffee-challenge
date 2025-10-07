package coffeeAddons;

import java.util.List;

public class AddonAdapter {
    public static String toName(AddonSelection addonSelection, List<CoffeeAddon> addonList) {
        CoffeeAddon addon = addonList.get(addonSelection.addonIndex());
        if (addonSelection.addonSubtypeIndex() == -1)
            return addon.getName();
        else
            return addon.getName() + " " + addon.getSubTypes().get(addonSelection.addonSubtypeIndex());
    }

    public static float toPrice(AddonSelection addonSelection, List<CoffeeAddon> addonList) {
        return addonList.get(addonSelection.addonIndex()).getPrice();
    }
}
