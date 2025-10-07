package coffeeAddons;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import validation.AddonValidator;

public class CoffeeAddon {

    private Float price;
    private String name;
    private List<String> subTypes;
    private int maxPerCoffee;
    private static final AddonValidator validator;

    static {
        validator = AddonValidator.getInstance();
    }

    private CoffeeAddon() {
    }

    public static CoffeeAddon fromSerializedData(String name, Float price, List<String> subTypes, int maxPerCoffee)
            throws Exception {
        // am pastrat coding style de la interviu

        CoffeeAddon inst = new CoffeeAddon();
        inst.price = price;
        inst.name = name;
        inst.subTypes = subTypes;
        inst.maxPerCoffee = maxPerCoffee;

        validator.validate(inst);
        return inst;
    }

    public static CoffeeAddon fromSerializedData(String name, Float price) throws Exception {
        return fromSerializedData(name, price, new ArrayList<String>(), Integer.MAX_VALUE);
    }

    public Float getPrice() {
        return price;
    }

    public int getMaxPerCoffee() {
        return maxPerCoffee;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass())
            return false;
        CoffeeAddon cAddon = (CoffeeAddon) o;

        return name.equals(cAddon.name) &&
                price.equals(cAddon.price) &&
                subTypes.toString().equals(cAddon.subTypes.toString());
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, price, subTypes.toString());
    }

    public String getName() {
        return String.copyValueOf(name.toCharArray());
    }

    public List<String> getSubTypes() {
        return List.copyOf(subTypes);
    }
}
