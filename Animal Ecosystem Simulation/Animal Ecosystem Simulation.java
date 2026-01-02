import java.io.*;
import java.util.*;

/**
 * Main class to execute the animal simulation.
 * This class initializes the simulation by reading input from a file
 * and running the simulation for a specified number of days.
 */
public class AnimalSimulation {
    /**
     * The main method that serves as the entry point for the simulation.
     * It reads the input file and starts the simulation.
     *
     * @param args Command line arguments (not used).
     */
    public static void main(String[] args) {
        try {
            Simulation simulation = new Simulation("input.txt");
            simulation.run();
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
    }
}

/**
 * Handles the animal simulation logic, including the management of animals,
 * grass growth, and the simulation of daily activities.
 */
class Simulation {
    private final int days;
    private final Field grassAmount;
    private final List<Animal> animals;
    private static final String ERR = "Invalid inputs";

    /**
     * Constructs a Simulation object by reading the input from a specified file.
     *
     * @param inputFile The name of the input file containing simulation parameters.
     * @throws IOException If an error occurs while reading the input file.
     */
    public Simulation(String inputFile) throws IOException {
        try (BufferedReader br = new BufferedReader(new FileReader(inputFile))) {
            days = Integer.parseInt(br.readLine().trim());
            validateRange(days, 1, 30, ERR);

            double grass = Double.parseDouble(br.readLine().trim());
            validateRange(grass, 0, 100, "The grass is out of bounds");
            grassAmount = new Field(grass);

            int numberOfAnimals = Integer.parseInt(br.readLine().trim());
            validateRange(numberOfAnimals, 1, 20, ERR);

            animals = new ArrayList<>();
            for (int i = 0; i < numberOfAnimals; i++) {
                String[] params = br.readLine().trim().split(" ");
                if (params.length != 4) {
                    throw new InvalidInputException("Invalid number of animal parameters");
                }

                String type = params[0];
                double weight = Double.parseDouble(params[1]);
                double speed = Double.parseDouble(params[2]);
                double energy = Double.parseDouble(params[3]);

                validateRange(weight, Animal.MIN_WEIGHT, Animal.MAX_WEIGHT, "The weight is out of bounds.");
                validateRange(speed, Animal.MIN_SPEED, Animal.MAX_SPEED, "The speed is out of bounds.");
                validateRange(energy, Animal.MIN_ENERGY, Animal.MAX_ENERGY, "The energy is out of bounds.");

                animals.add(createAnimal(type, weight, speed, energy));
            }
        }
    }

    /**
     * Executes the simulation for the defined number of days.
     * Each day, the grass grows and animals perform their daily activities.
     */
    public void run() {
        for (int day = 1; day <= days; day++) {
            grassAmount.grow();
            simulateDay();
        }
        printResults();
    }

    /**
     * Creates an animal based on the specified type and parameters.
     *
     * @param type   The type of the animal (e.g., Lion, Zebra, Boar).
     * @param weight The weight of the animal.
     * @param speed  The speed of the animal.
     * @param energy The energy level of the animal.
     * @return An instance of the specified animal type.
     * @throws InvalidInputException If the animal type is invalid.
     */
    private Animal createAnimal(String type, double weight, double speed, double energy) {
        return switch (type) {
            case "Lion" -> new Lion(weight, speed, energy);
            case "Zebra" -> new Zebra(weight, speed, energy);
            case "Boar" -> new Boar(weight, speed, energy);
            default -> throw new InvalidInputException(ERR);
        };
    }

    /**
     * Simulates the activities of all animals for a single day.
     * Each animal eats and decreases its energy.
     */
    private void simulateDay() {
        for (int i = 0; i < animals.size(); i++) {
            clearBones();
            if (i <= animals.size() - 1) {
                animals.get(i).eat(grassAmount, animals);
                animals.get(i).decreaseEnergy();
            }
        }
    }

    /**
     * Removes dead animals from the list of animals.
     */
    private void clearBones() {
        for (int i = 0; i < animals.size(); i++) {
            if (animals.get(i).isDead()) {
                animals.remove(i);
                i -= 1;
            }
        }
    }

    /**
     * Prints the results of the simulation by displaying the sounds made by all living animals.
     * This method first clears any dead animals from the list and then iterates through the remaining
     * animals, printing the sound each animal makes.
     */
    private void printResults() {
        clearBones();
        for (Animal animal : animals) {
            System.out.println(animal.makeSound());
        }
    }

    /**
     * Validates that a given value falls within a specified range.
     *
     * @param value        The value to validate.
     * @param min          The minimum acceptable value (inclusive).
     * @param max          The maximum acceptable value (inclusive).
     * @param errorMessage The error message to be used if the value is out of range.
     * @throws InvalidInputException If the value is less than the minimum or greater than the maximum.
     */
    private void validateRange(double value, double min, double max, String errorMessage) {
        if (value < min || value > max) {
            throw new InvalidInputException(errorMessage);
        }
    }
}

/**
 * Represents a field with grass, which can be consumed by animals.
 * The field has a certain amount of grass that can grow and be consumed.
 */
class Field {
    private double grass;

    /**
     * Constructs a Field object with a specified initial amount of grass.
     *
     * @param initialGrass The initial amount of grass in the field.
     */
    public Field(double initialGrass) {
        this.grass = initialGrass;
    }

    /**
     * Consumes a specified amount of grass from the field.
     *
     * @param amount The amount of grass to consume.
     * @return The actual amount of grass consumed, which may be less than the requested amount
     *         if there is not enough grass available.
     */
    public double consume(double amount) {
        if (grass >= amount) {
            grass -= amount;
            return amount;
        }
        return 0;
    }

    /**
     * Grows the grass in the field, doubling the amount of grass up to a maximum of 100.
     */
    public void grow() {
        grass = Math.min(grass * 2, 100);
    }

    /**
     * Gets the current amount of grass in the field.
     *
     * @return The current amount of grass.
     */
    public double getGrass() {
        return grass;
    }
}

/**
 * Abstract class representing a generic animal.
 * This class defines common properties and behaviors for all animals in the simulation.
 */
abstract class Animal {
    public static final double MIN_SPEED = 5;
    public static final double MAX_SPEED = 60;
    public static final double MIN_ENERGY = 0;
    public static final double MAX_ENERGY = 100;
    public static final double MIN_WEIGHT = 5;
    public static final double MAX_WEIGHT = 200;
    protected double weight;
    protected double speed;
    protected double energy;

    /**
     * Constructs an Animal object with specified weight, speed, and energy.
     *
     * @param weight The weight of the animal.
     * @param speed  The speed of the animal.
     * @param energy The energy level of the animal.
     */
    protected Animal(double weight, double speed, double energy) {
        this.weight = weight;
        this.speed = speed;
        this.energy = energy;
    }

    /**
     * Makes a sound specific to the type of animal.
     *
     * @return A string representing the sound made by the animal.
     */
    public abstract String makeSound();

    /**
     * Defines how the animal eats from the field and interacts with other animals.
     *
     * @param field   The field from which the animal can consume grass.
     * @param animals The list of animals present in the simulation.
     */
    public abstract void eat(Field field, List<Animal> animals);

    /**
     * Checks if the animal is dead based on its energy level.
     *
     * @return true if the animal's energy is less than or equal to zero; false otherwise.
     */
    public boolean isDead() {
        return energy <= 0;
    }

    /**
     * Decreases the energy of the animal by 1, ensuring it does not go below zero.
     */
    public void decreaseEnergy() {
        energy = Math.max(0, energy - 1);
    }
}

/**
 * Represents a Lion (carnivore) in the simulation.
 * Lions can hunt other animals and make a specific sound.
 */
class Lion extends Animal {
    /**
     * Constructs a Lion object with specified weight, speed, and energy.
     *
     * @param weight The weight of the lion.
     * @param speed  The speed of the lion.
     * @param energy The energy level of the lion.
     */
    public Lion(double weight, double speed, double energy) {
        super(weight, speed, energy);
    }

    /**
     * Makes a sound specific to the Lion.
     *
     * @return A string representing the sound made by the lion, which is "Roar".
     */
    public String makeSound() {
        return "Roar";
    }

    /**
     * Defines how the lion eats from the field and interacts with other animals.
     * The lion attempts to hunt another animal from the list of animals.
     * If the lion tries to hunt itself or another lion, it will print a message
     * indicating that self-hunting or cannibalism is not allowed.
     * If the prey is too strong or too fast, it will print a message indicating
     * that the prey cannot be attacked. If successful, the lion gains energy
     * equal to the weight of the prey.
     *
     * @param field   The field from which the lion can consume grass.
     * @param animals The list of animals present in the simulation.
     */
    public void eat(Field field, List<Animal> animals) {
        if (animals.size() == 1) {
            System.out.println("Self-hunting is not allowed");
            return;
        }
        for (int i = 0; i < animals.size(); i++) {
            Animal prey = animals.get(i);
            if (this == prey) {
                if (i == animals.size() - 1) {
                    prey = animals.get(0); // Assuming getFirst() is meant to get the first animal
                } else {
                    prey = animals.get(i + 1);
                }
                if (prey instanceof Lion) {
                    System.out.println("Cannibalism is not allowed");
                } else if (prey.speed >= this.speed && prey.energy >= this.energy) {
                    System.out.println("The prey is too strong or too fast to attack");
                } else {
                    this.energy = Math.min(100, this.energy + prey.weight);
                    prey.energy = 0;
                }
                return;
            }
        }
    }
}

/**
 * Represents a Zebra (herbivore) in the simulation.
 * Zebras can eat grass and make a specific sound.
 */
class Zebra extends Animal {
    /**
     * Constructs a Zebra object with specified weight, speed, and energy.
     *
     * @param weight The weight of the zebra.
     * @param speed  The speed of the zebra.
     * @param energy The energy level of the zebra.
     */
    public Zebra(double weight, double speed, double energy) {
        super(weight, speed, energy);
    }

    /**
     * Makes a sound specific to the Zebra.
     *
     * @return A string representing the sound made by the zebra, which is "Ihoho".
     */
    @Override
    public String makeSound() {
        return "Ihoho";
    }

    /**
     * Defines how the zebra eats from the field.
     * The zebra consumes a portion of grass from the field based on its weight,
     * and if successful, it gains energy.
     *
     * @param field   The field from which the zebra can consume grass.
     * @param animals The list of animals present in the simulation (not used in this method).
     */
    @Override
    public void eat(Field field, List<Animal> animals) {
        double grassConsumed = field.consume(this.weight * 0.1);
        if (grassConsumed > 0) {
            this.energy = Math.min(100, this.energy + this.weight * 0.1);
        }
    }
}

/**
 * Represents a Boar (omnivore) in the simulation.
 * Boars can eat grass and hunt other animals, and they make a specific sound.
 */
class Boar extends Animal {
    /**
     * Constructs a Boar object with specified weight, speed, and energy.
     *
     * @param weight The weight of the boar.
     * @param speed  The speed of the boar.
     * @param energy The energy level of the boar.
     */
    public Boar(double weight, double speed, double energy) {
        super(weight, speed, energy);
    }

    /**
     * Makes a sound specific to the Boar.
     *
     * @return A string representing the sound made by the boar, which is "Oink".
     */
    @Override
    public String makeSound() {
        return "Oink";
    }

    /**
     * Defines how the boar eats from the field and interacts with other animals.
     * The boar consumes a portion of grass from the field based on its weight,
     * and if successful, it gains energy. The boar can also attempt to hunt another animal.
     * If the boar tries to hunt itself or another boar, it will print a message
     * indicating that self-hunting or cannibalism is not allowed. If the prey is too strong
     * or too fast, it will print a message indicating that the prey cannot be attacked.
     * If successful, the boar gains energy equal to the weight of the prey.
     *
     * @param field   The field from which the boar can consume grass.
     * @param animals The list of animals present in the simulation.
     */
    @Override
    public void eat(Field field, List<Animal> animals) {
        double grassConsumed = field.consume(this.weight * 0.1);
        if (grassConsumed > 0) {
            this.energy = Math.min(100, this.energy + this.weight * 0.1);
        }

        if (animals.size() == 1) {
            System.out.println("Self-hunting is not allowed");
            return;
        }
        for (int i = 0; i < animals.size(); i++) {
            Animal prey = animals.get(i);
            if (this == prey) {
                if (i == animals.size() - 1) {
                    prey = animals.get(0); // Assuming getFirst() is meant to get the first animal
                } else {
                    prey = animals.get(i + 1);
                }
                if (prey instanceof Boar) {
                    System.out.println("Cannibalism is not allowed");
                } else if (prey.speed >= this.speed && prey.energy >= this.energy) {
                    System.out.println("The prey is too strong or too fast to attack");
                } else {
                    this.energy = Math.min(100, this.energy + prey.weight);
                    prey.energy = 0;
                }
                return;
            }
        }
    }
}

/**
 * Custom exception for invalid inputs.
 * This exception is thrown when an invalid input is encountered during the simulation.
 */
class InvalidInputException extends RuntimeException {
    /**
     * Constructs a new InvalidInputException with the specified detail message.
     *
     * @param message The detail message.
     */
    public InvalidInputException(String message) {
        super(message);
    }
}