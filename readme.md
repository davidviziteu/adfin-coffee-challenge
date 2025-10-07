# Coffee Machine System

## Developer Notes

My primary objective was to design the code for maximum extensibility. For this reason, I avoided creating enums for coffee names or addon names/subtypes, instead keeping them as strings. Only the coffee preparation steps were implemented using enums, as I believe that coffee machines have relatively fixed preparation processes, whereas coffee recipes and step sequences can vary significantly.

I designed the system assuming that end users would interact with a display screen showing available options and input their orders using numeric selections. Running the CoffeeMachineExample class will first display this interface to the console. While a prettier user interface could be developed, I consider this beyond the current scope of the project.

Given the relatively small size of this codebase, there may be some redundant code and design patterns present - I intentionally included these to demonstrate my understanding of various design principles and patterns. Generally, in a project I follow the existing codebase's style. Right now I only used coding style I remembered from the interview with Silviu (example: private constructors, public static functions to instantiate Coffess, Addons for coffies).

TL;DR:

## Features

- Multiple coffee types with customizable preparation steps
- Flexible addon system with subtype support
- Incompatibility rule management
- Concurrent order processing
- Statistics tracking

## Architecture

- **Coffee**: Core coffee entity with preparation steps
- **CoffeeAddon**: Flexible addon system with subtypes
- **IncompatibilityManager**: Rule-based validation system
- **CoffeeMachine**: Main processing engine with thread pool
- **Stats**: Concurrent statistics tracking

## Design Decisions

- Used strings instead of enums for coffee/addon names for maximum extensibility
- Enums only for preparation steps (GRIND_BEANS, BREW_SHOT, etc.)
- Singleton pattern for managers and validators

## Usage

```java
java CoffeeMachineExample
```

## Testing

The CoffeeMachineExample class demonstrates:

- Incompatibility rule validation
- Addon limit enforcement
- Order processing flow

## Future Improvements

- Builder pattern for Order/Coffee/CoffeeAddon/etc classes
- Strategy pattern to "make" the coffee
- Lombok integration
- (minor) Per-subtype pricing
- (minor) Comprehensive logging
- (minor) Specific exception handling

In spite of the above list, such issues will not surface when I will be working in a larger codebase.
