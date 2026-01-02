# Animal Simulation Ecosystem (Java Implementation)

A Java program simulating an ecosystem with different animal types (Lions, Zebras, Boars) interacting on a field with growing grass, implementing carnivore, herbivore, and omnivore behaviors.

## Project Overview

This simulation models a predator-prey ecosystem where animals interact based on their biological characteristics. Animals are arranged in a circular formation and can eat based on their dietary classification. The system tracks energy levels, grass consumption, hunting behaviors, and survival over multiple days.

## System Architecture

### Class Diagram Overview

```
AnimalSimulation (Main class)
│
├── Simulation (Core simulation logic)
├── Field (Manages grass growth)
├── Animal (Abstract base class)
│   ├── Lion (Carnivore)
│   ├── Zebra (Herbivore)
│   └── Boar (Omnivore)
├── InvalidInputException (Custom exception)
└── Constants (Static ranges for validation)
```

### Animal Types and Characteristics

| Animal    | Type      | Sound   | Diet                               | Initial State | Maximum Values                      |
| --------- | --------- | ------- | ---------------------------------- | ------------- | ----------------------------------- |
| **Lion**  | Carnivore | "Roar"  | Other animals (non-Lion)           | Energy: 100%  | Weight: 200, Speed: 60, Energy: 100 |
| **Zebra** | Herbivore | "Ihoho" | Grass only                         | Energy: 100%  | Weight: 200, Speed: 60, Energy: 100 |
| **Boar**  | Omnivore  | "Oink"  | Grass and other animals (non-Boar) | Energy: 100%  | Weight: 200, Speed: 60, Energy: 100 |

## Simulation Rules

### Daily Cycle

1. **Energy Decrease**: All animals lose 1% energy at the end of each day
2. **Grass Growth**: Field grass doubles daily (capped at 100 units)
3. **Eating Order**: Animals eat in the order they were read from input
4. **Dead Animals**: Animals with ≤0% energy are removed and cannot be eaten

### Eating Behaviors

**Herbivores (Zebra):**

- Can only eat grass
- Grass consumption: Must be ≥10% of animal's weight
- Energy gain: +10% of weight (capped at 100%)

**Carnivores (Lion):**

- Can only eat other animals (non-Lions)
- Hunting conditions: Prey speed < hunter speed OR prey energy < hunter energy
- Energy gain: +prey's weight (capped at 100%)
- Prey outcome: Energy set to 0% (dies)

**Omnivores (Boar):**

- Can eat both grass and animals (prefers grass first)
- Grass consumption: Same as herbivores
- Hunting conditions: Same as carnivores (cannot hunt other Boars)

### Constraints and Limits

**Global Ranges:**

- Weight: 5-200 units
- Speed: 5-60 units
- Energy: 0-100%
- Grass: 0-100 units
- Simulation days: 1-30
- Number of animals: 1-20

**Circular Arrangement:**

- Animals form a circle, each facing the next animal
- Can only eat the animal immediately in front (next in list)
- After last animal, wraps around to first animal

## Input/Output Specifications

### Input Format (`input.txt`)

```
[Number of simulation days: 1-30]
[Initial grass amount: 0-100]
[Number of animals: 1-20]
[Animal 1: Type Weight Speed Energy]
[Animal 2: Type Weight Speed Energy]
...
```

Example:

```
2
50
3
Lion 100.0 30.0 80.0
Zebra 90.0 50.0 70.0
Boar 80.0 40.0 60.0
```

### Output Format

The program outputs to console with:

1. **Exception messages** (if any occur during simulation)
2. **Animal sounds** from surviving animals (in input order)

Example:

```
Cannibalism is not allowed
The prey is too strong or too fast to attack
Roar
Ihoho
Oink
```

## Error Handling

### Fatal Exceptions (Stop Execution)

1. `The grass is out of bounds` - Grass amount outside 0-100 range
2. `Invalid number of animal parameters` - Animal line doesn't have exactly 4 parameters
3. `Invalid inputs` - Invalid day count, animal count, or animal type
4. `The weight is out of bounds` - Weight outside 5-200 range
5. `The speed is out of bounds` - Speed outside 5-60 range
6. `The energy is out of bounds` - Energy outside 0-100 range

### Simulation Exceptions (Continue Execution)

1. `Self-hunting is not allowed` - Animal tries to eat itself
2. `Cannibalism is not allowed` - Animal tries to eat same species
3. `The prey is too strong or too fast to attack` - Hunting conditions not met

## Code Structure

### Key Classes

**`AnimalSimulation` (Main class):**

- Entry point for the program
- Handles top-level exceptions

**`Simulation` (Core logic):**

- Reads input file and validates parameters
- Manages daily simulation cycles
- Coordinates animal interactions and field updates

**`Field`:**

- Tracks grass amount
- Implements grass growth (doubling daily, capped at 100)
- Handles grass consumption by herbivores/omnivores

**`Animal` (Abstract class):**

- Defines common properties (weight, speed, energy)
- Declares abstract methods for eating and making sounds
- Provides energy management and death checking

**Concrete Animal Classes:**

- `Lion`: Implements carnivore hunting behavior
- `Zebra`: Implements herbivore grass consumption
- `Boar`: Implements omnivore behavior (grass + hunting)

**`InvalidInputException`:**

- Custom runtime exception for input validation errors

## Design Patterns and Principles

1. **Inheritance Hierarchy**: Abstract `Animal` class with concrete implementations
2. **Polymorphism**: Different `eat()` behaviors based on animal type
3. **Encapsulation**: Field and animal state managed internally
4. **Exception Handling**: Custom exceptions for simulation errors
5. **Separation of Concerns**: Simulation logic separated from animal behaviors

## Limitations and Assumptions

1. **Fixed Arrangement**: Animals always eat the next animal in the circular list
2. **No Weight Changes**: Animal weights remain constant throughout simulation
3. **Simple Energy Model**: Linear energy decrease and gain
4. **Binary Outcomes**: Hunting either succeeds completely or fails
5. **No Reproduction**: Population only decreases through predation
6. **Deterministic Behavior**: Same input always produces same output
