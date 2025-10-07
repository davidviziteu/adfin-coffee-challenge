package coffee;

import enums.CoffeePrepSteps;
import validation.CoffeeValidator;
import validation.ValidationException;

import java.util.List;
import java.util.Objects;

public class Coffee {
    private String name;
    private Float price;
    private List<CoffeePrepSteps> steps;
    private static CoffeeValidator validator;

    static {
        validator = CoffeeValidator.getInstance();
    }

    private Coffee(String name, Float price, List<CoffeePrepSteps> steps) {
        this.name = name;
        this.price = price;
        this.steps = steps;
    }

    public static Coffee fromSerializedData(String name, Float price, List<CoffeePrepSteps> steps)
            throws ValidationException {

        Coffee inst = new Coffee(name, price, steps);
        validator.validate(inst);

        return inst;
    }

    public List<CoffeePrepSteps> getSteps() {
        return List.copyOf(steps); // to avoid external changes
    }

    public String getName() {
        return String.copyValueOf(name.toCharArray());
    }

    public Float getPrice() {
        return price;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass())
            return false;
        Coffee coffee = (Coffee) o;

        return name.equals(coffee.name) &&
                price.equals(coffee.price) &&
                steps.equals(coffee.steps);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, price, steps.toString());
    }

    public Coffee clone() {
        return new Coffee(name, price, steps);
    }
}
