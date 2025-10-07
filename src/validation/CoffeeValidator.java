package validation;

import coffee.Coffee;
import enums.CoffeePrepSteps;

import java.util.List;

public class CoffeeValidator implements IValidator<Coffee> {

    private static CoffeeValidator instance;

    private CoffeeValidator() {
    }

    public static CoffeeValidator getInstance() {
        if (instance == null) {
            synchronized (CoffeeValidator.class) {
                if (instance == null) {
                    instance = new CoffeeValidator();
                }
            }
        }
        return instance;
    }

    @Override
    public void validate(Coffee coffee) throws ValidationException {
        if (coffee == null) {
            throw new ValidationException("Coffee cannot be null");
        }

        validateBasicProperties(coffee);
        validateSteps(coffee);
    }

    private void validateBasicProperties(Coffee coffee) throws ValidationException {
        String name = coffee.getName();
        if (name == null || name.length() < 2) {
            throw new ValidationException("Coffee name must be at least 2 characters long");
        }

        Float price = coffee.getPrice();
        if (price == null || price < 0) {
            throw new ValidationException("Coffee price cannot be negative");
        }
    }

    private void validateSteps(Coffee coffee) throws ValidationException {
        List<CoffeePrepSteps> steps = coffee.getSteps();
        if (steps == null || steps.isEmpty()) {
            throw new ValidationException("Coffee must have at least one preparation step");
        }
        // we will assume that we will not get any duplicate steps or that any duplicate
        // steps have a meaning

    }
}
