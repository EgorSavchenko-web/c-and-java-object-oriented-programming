import java.util.Scanner;
import java.util.HashMap;
 
/**
 * The main class for managing a smart home system.
 * Allows users to control various smart devices via a command-line interface.
 * Devices include lights, cameras, and heaters, each with specific functionalities.
 */
public class SmartHomeManagementSystem {
 
    /**
     * A map to store smart devices with their IDs as keys.
     */
    private static HashMap<Integer, SmartDevices> devices = new HashMap<>();
    private static int id;
 
    /**
     * The main method initializes the smart devices and processes user commands.
     *
     * @param args command-line arguments (not used in this program)
     */
    public static void main(String[] args) {
 
        // Initialize devices: Lights (ID 0-3), Cameras (ID 4-5), Heaters (ID 6-9)
        for (int i = 0; i < 4; i++) devices.put(i, new Light(i));
        for (int i = 4; i < 6; i++) devices.put(i, new Camera(i));
        for (int i = 6; i < 10; i++) devices.put(i, new Heater(i));
 
        Scanner scanner = new Scanner(System.in);
 
        while (true) {
            // Read user command
            String command = scanner.nextLine();
 
            // Exit condition
            if (command.equals("end")) break;
 
            // Split the command into parts
            String[] parts = command.split(" ");
 
            // Process device-specific commands
            switch (parts[0]) {
                case "DisplayAllStatus":
                    for (SmartDevices device : devices.values()) {System.out.println(device.displayStatus());}
                    break;
                case "TurnOn":
                    if (checkCommand(parts, 3)){devices.get(id).turnOn();}
                    break;
                case "TurnOff":
                    if (checkCommand(parts, 3)) {devices.get(id).turnOff();}
                    break;
                case "StartCharging":
                    if (checkCommand(parts, 3)) {devices.get(id).startCharging();}
                    break;
                case "StopCharging":
                    if (checkCommand(parts, 3)) {devices.get(id).stopCharging();}
                    break;
                case "SetTemperature":
                    if (checkCommand(parts, 4)){
                        int temp;
                        try {
                            temp = Integer.parseInt(parts[3]);
                        } catch (IllegalArgumentException e) {
                            temp = 0;
                        }
                        devices.get(id).setTemperature(temp);}
                    break;
                case "SetBrightness":
                    if (checkCommand(parts, 4)) {
 
                        try {
                            SmartDevice.BrightnessLevel.valueOf(parts[3]);
                            devices.get(id).setBrightness(SmartDevice.BrightnessLevel.valueOf(parts[3]));
                        } catch (IllegalArgumentException e) {
                            System.out.println("The brightness can only be one of \"LOW\", \"MEDIUM\", or \"HIGH\"");
                        }
                    }
                    break;
                case "SetColor":
                    if (checkCommand(parts, 4)) {
                        try {
                            devices.get(id).setColor(SmartDevice.LightColor.valueOf(parts[3]));
                        } catch (IllegalArgumentException e) {
                            System.out.println("The light color can only be \"YELLOW\" or \"WHITE\"");
                        }
                    }
                    break;
                case "SetAngle":
                    if (checkCommand(parts, 4)) {
                        int angle;
                        try {
                            angle = Integer.parseInt(parts[3]);
                        } catch (IllegalArgumentException e) {
                            angle = 90;
                        }
                        devices.get(id).setAngle(angle);
                    }
                    break;
                case "StartRecording":
                    if (checkCommand(parts, 3)) {devices.get(id).startRecording();}
                    break;
                case "StopRecording":
                    if (checkCommand(parts, 3)) {devices.get(id).stopRecording();}
                    break;
                default:
                    System.out.println("Invalid command");
                    break;
            }
        }
 
        scanner.close();
    }
 
    static boolean checkCommand(String[] parts, int args){
 
        // Validate number of fields
        if (parts.length != args){
            System.out.println("Invalid command");
            return false;
        }
 
        // Validate device`s name
        if (!parts[1].equals("Light") && !parts[1].equals("Camera") && !parts[1].equals("Heater")){
            System.out.println("Invalid command");
            return false;
        }
 
        // Validate int
        try {
            id = Integer.parseInt(parts[2]);
        }
        catch (NumberFormatException e) {
            System.out.println("Invalid command");
            return false;
        }
 
        // Validate device ID range
        if (!devices.containsKey(id)) {
            System.out.println("The smart device was not found");
            return false;
        }
 
        // Verify id to device name
        if (!devices.get(id).checkStatusAccess(parts[1])) {
            System.out.println("The smart device was not found");
            return false;
        }
        return true;
    }
}
/**
 * Interface representing a smart device with common functionalities.
 * Each smart device can implement these methods based on its unique behavior.
 */
interface SmartDevices {
 
    /**
     * Turns the smart device on.
     */
    void turnOn();
 
    /**
     * Turns the smart device off.
     */
    void turnOff();
 
    /**
     * Starts charging the smart device, if applicable.
     */
    void startCharging();
 
    /**
     * Stops charging the smart device, if applicable.
     */
    void stopCharging();
 
    /**
     * Sets the temperature of the smart device, if applicable.
     *
     * @param temperature the desired temperature
     */
    void setTemperature(int temperature);
 
    /**
     * Sets the brightness level of the smart device, if applicable.
     *
     * @param brightnessLevel the desired brightness level
     */
    void setBrightness(SmartDevice.BrightnessLevel brightnessLevel);
 
    /**
     * Sets the color of the light on the smart device, if applicable.
     *
     * @param lightColor the desired light color
     */
    void setColor(SmartDevice.LightColor lightColor);
 
    /**
     * Sets the angle of the smart device, if applicable.
     *
     * @param angle the desired angle
     */
    void setAngle(int angle);
 
    /**
     * Starts recording with the smart device, if applicable.
     */
    void startRecording();
 
    /**
     * Stops recording with the smart device, if applicable.
     */
    void stopRecording();
 
    /**
     * Checks whether the current user has access to the device based on its name.
     *
     * @param name the name to check
     * @return true if the user has access, false otherwise
     */
    boolean checkStatusAccess(String name);
 
    /**
     * Displays the current status of the smart device.
     *
     * @return a string representation of the device's status
     */
    String displayStatus();
 
    /**
     * Checks if the device is currently turned on.
     *
     * @return true if the device is on, false otherwise
     */
    public boolean isOn();
}
 
/**
 * Represents a generic smart device with common attributes and behaviors.
 * Implements the {@link SmartDevices} interface to provide functionality for various device types.
 */
class SmartDevice {
 
    /**
     * Enumeration representing the status of the smart device.
     */
    public enum Status {ON, OFF}
 
    /**
     * Enumeration representing the brightness levels for lights.
     */
    public enum BrightnessLevel {HIGH, MEDIUM, LOW}
 
    /**
     * Enumeration representing the available light colors.
     */
    public enum LightColor {WHITE, YELLOW}
 
    private Status status; // Current status of the device
    private int id; // Unique ID of the device
    String name; // Name of the device type
 
    /**
     * Constructs a new SmartDevice with the given initial status.
     *
     * @param status the initial status of the device
     */
    public SmartDevice(Status status) {
        this.name = getClass().getSimpleName();
        this.status = status;
    }
 
    /**
     * Retrieves the device's unique ID.
     *
     * @return the device ID
     */
    public int getDeviceId() {
        return id;
    }
 
    /**
     * Sets the device's unique ID.
     *
     * @param id the new device ID
     */
    public void setDeviceId(int id) {
        this.id = id;
    }
 
    /**
     * Retrieves the current status of the device.
     *
     * @return the device's status
     */
    public Status getStatus() {
        return status;
    }
 
    /**
     * Sets the current status of the device.
     *
     * @param status the new status of the device
     */
    public void setStatus(Status status) {
        this.status = status;
    }
 
    public void turnOn() {
        if (!isOn()) {
            this.status = Status.ON;
            System.out.println(name + " " + getDeviceId() + " is on");
        } else {
            System.out.println(name + " " + getDeviceId() + " is already on");
        }
    }
 
    public void turnOff() {
        if (isOn()) {
            this.status = Status.OFF;
            System.out.println(name + " " + id + " is off");
        } else {
            System.out.println(name + " " + id + " is already off");
        }
    }
 
    public void setBrightness(BrightnessLevel brightnessLevel) {
        if (isOn()) {
            System.out.println(name + " " + getDeviceId() + " is not a light");
        } else {
            System.out.println("You can't change the status of the " + name + " " + getDeviceId() + " while it is off");
        }
    }
 
    public void setColor(LightColor lightColor) {
        if (isOn()) {
            System.out.println(name + " " + getDeviceId() + " is not a light");
        }
    }
 
    public void setTemperature(int temperature) {
        if (isOn()) {
            System.out.println(name + " " + getDeviceId() + " is not a heater");
        } else {
            System.out.println("You can't change the status of the " + name + " " + getDeviceId() + " while it is off");
        }
    }
 
    public void setAngle(int angle) {
        if (isOn()) {
            System.out.println(name + " " + getDeviceId() + " is not a camera");
        } else {
            System.out.println("You can't change the status of the " + name + " " + getDeviceId() + " while it is off");
        }
    }
 
    public void startRecording() {
        if (isOn()) {
            System.out.println(name + " " + getDeviceId() + " is not a camera");
        } else {
            System.out.println("You can't change the status of the " + name + " " + getDeviceId() + " while it is off");
        }
    }
 
    public void stopRecording() {
        if (isOn()) {
            System.out.println(name + " " + getDeviceId() + " is not a camera");
        } else {
            System.out.println("You can't change the status of the " + name + " " + getDeviceId() + " while it is off");
        }
    }
 
    public boolean checkStatusAccess(String name) {
        return this.name.equals(name);
    }
 
    public String displayStatus() {
        return "Device " + getDeviceId() + " is currently " + status;
    }
 
    public boolean isOn() {
        return (status == Status.ON);
    }
}
/**
 * Represents a smart light device with specific functionalities.
 * Extends the {@link SmartDevice} class and implements the {@link SmartDevices} interface.
 * A light device supports functionalities like setting brightness, changing color, and charging.
 */
class Light extends SmartDevice implements SmartDevices {
 
    /**
     * Indicates whether the light is currently charging.
     */
    private boolean charging;
 
    /**
     * Represents the brightness level of the light.
     */
    private BrightnessLevel brightnessLevel;
 
    /**
     * Represents the color of the light.
     */
    private LightColor lightColor;
 
    /**
     * Constructs a new Light device with a specified ID.
     * Initializes the device with default brightness, color, and charging state.
     *
     * @param id the unique identifier for this light device
     */
    public Light(int id) {
        super(Status.ON);
        super.setDeviceId(id);
        this.brightnessLevel = BrightnessLevel.LOW;
        this.lightColor = LightColor.YELLOW;
        this.charging = false;
    }
 
    /**
     * Starts charging the light if it is not already charging.
     * Displays the charging status of the device.
     */
    public void startCharging() {
        if (!this.charging) {
            this.charging = true;
            System.out.println(name + " " + getDeviceId() + " is charging");
        } else {
            System.out.println(name + " " + getDeviceId() + " is already charging");
        }
    }
 
    /**
     * Stops charging the light if it is currently charging.
     * Displays the updated charging status of the device.
     */
    public void stopCharging() {
        if (this.charging) {
            this.charging = false;
            System.out.println(name + " " + getDeviceId() + " stopped charging");
        } else {
            System.out.println(name + " " + getDeviceId() + " is not charging");
        }
    }
 
    /**
     * Sets the brightness level of the light.
     * Displays the updated brightness level if the device is turned on.
     *
     * @param brightnessLevel the desired brightness level
     */
    @Override
    public void setBrightness(BrightnessLevel brightnessLevel) {
        if (super.isOn()) {
            this.brightnessLevel = brightnessLevel;
            System.out.println(name + " " + getDeviceId() + " brightness level is set to " + brightnessLevel);
        } else {
            System.out.println("You can't change the status of the " + name + " " + getDeviceId() + " while it is off");
        }
    }
 
    /**
     * Sets the color of the light.
     * Displays the updated color if the device is turned on.
     *
     * @param lightColor the desired light color
     */
    @Override
    public void setColor(LightColor lightColor) {
        if (super.isOn()) {
            this.lightColor = lightColor;
            System.out.println(name + " " + getDeviceId() + " color is set to " + lightColor);
        } else {
            System.out.println("You can't change the status of the " + name + " " + getDeviceId() + " while it is off");
        }
    }
 
    /**
     * Checks if the specified name matches the name of this device.
     *
     * @param name the name to verify
     * @return true if the name matches, false otherwise
     */
    @Override
    public boolean checkStatusAccess(String name) {
        return super.checkStatusAccess(name);
    }
 
    /**
     * Displays the current status of the light device, including its on/off state,
     * color, brightness level, and charging status.
     *
     * @return a string representation of the device's status
     */
    @Override
    public String displayStatus() {
        return name + " " + getDeviceId() + " is " + super.getStatus() +
                ", the color is " + lightColor +
                ", the charging status is " + charging + ", and the brightness level is " +
                brightnessLevel + ".";
    }
}
/**
 * Represents a smart camera device with specific functionalities.
 * Extends the {@link SmartDevice} class and implements the {@link SmartDevices} interface.
 * A camera device supports functionalities such as charging, angle adjustment, and recording.
 */
class Camera extends SmartDevice implements SmartDevices {
 
    /**
     * Indicates whether the camera is currently charging.
     */
    private boolean charging;
 
    /**
     * Indicates whether the camera is currently recording.
     */
    private boolean recording;
 
    /**
     * The current angle of the camera.
     */
    private int angle;
 
    /**
     * The maximum allowable angle for the camera.
     */
    protected static final int MAX_CAMERA_ANGLE = 60;
 
    /**
     * The minimum allowable angle for the camera.
     */
    protected static final int MIN_CAMERA_ANGLE = -60;
 
    /**
     * Constructs a new Camera device with a specified ID.
     * Initializes the device with default angle, recording, and charging states.
     *
     * @param id the unique identifier for this camera device
     */
    public Camera(int id) {
        super(Status.ON);
        super.setDeviceId(id);
        this.angle = 45;
        this.recording = false;
        this.charging = false;
    }
 
    /**
     * Starts charging the camera if it is not already charging.
     * Displays the charging status of the device.
     */
    public void startCharging() {
        if (!this.charging) {
            this.charging = true;
            System.out.println(name + " " + getDeviceId() + " is charging");
        } else {
            System.out.println(name + " " + getDeviceId() + " is already charging");
        }
    }
 
    /**
     * Stops charging the camera if it is currently charging.
     * Displays the updated charging status of the device.
     */
    public void stopCharging() {
        if (this.charging) {
            this.charging = false;
            System.out.println(name + " " + getDeviceId() + " stopped charging");
        } else {
            System.out.println(name + " " + getDeviceId() + " is not charging");
        }
    }
 
    /**
     * Sets the angle of the camera within the allowable range.
     * Displays the updated angle if the device is turned on.
     *
     * @param angle the desired angle for the camera, must be between {@code MIN_CAMERA_ANGLE} and {@code MAX_CAMERA_ANGLE}
     */
    @Override
    public void setAngle(int angle) {
        if (super.isOn()) {
            if (angle >= MIN_CAMERA_ANGLE && angle <= MAX_CAMERA_ANGLE) {
                this.angle = angle;
                System.out.println(name + " " + getDeviceId() + " angle is set to " + angle);
            } else {
                System.out.println(name + " " + getDeviceId() + " angle should be in the range [" + MIN_CAMERA_ANGLE + ", " + MAX_CAMERA_ANGLE + "]");
            }
        } else {
            System.out.println("You can't change the status of the Camera " + getDeviceId() + " while it is off");
        }
    }
 
    /**
     * Starts recording for the camera if it is not already recording.
     * Displays the recording status of the device.
     */
    @Override
    public void startRecording() {
        if (super.isOn()) {
            if (!this.recording) {
                this.recording = true;
                System.out.println(name + " " + getDeviceId() + " started recording");
            } else {
                System.out.println(name + " " + getDeviceId() + " is already recording");
            }
        } else {
            System.out.println("You can't change the status of the Camera " + getDeviceId() + " while it is off");
        }
    }
 
    /**
     * Stops recording for the camera if it is currently recording.
     * Displays the updated recording status of the device.
     */
    @Override
    public void stopRecording() {
        if (super.isOn()) {
            if (this.recording) {
                this.recording = false;
                System.out.println(name + " " + getDeviceId() + " stops recording");
            } else {
                System.out.println(name + " " + getDeviceId() + " is not recording");
            }
        } else {
            System.out.println("You can't change the status of the Camera " + getDeviceId() + " while it is off");
        }
    }
 
    /**
     * Checks if the specified name matches the name of this device.
     *
     * @param name the name to verify
     * @return {@code true} if the name matches, {@code false} otherwise
     */
    @Override
    public boolean checkStatusAccess(String name) {
        return super.checkStatusAccess(name);
    }
 
    /**
     * Displays the current status of the camera device, including its on/off state,
     * angle, charging status, and recording status.
     *
     * @return a string representation of the device's status
     */
    @Override
    public String displayStatus() {
        return name + " " + getDeviceId() + " is " + super.getStatus() +
                ", the angle is " + angle +
                ", the charging status is " + (charging ? "true" : "false") +
                ", and the recording status is " + (recording ? "true" : "false") + ".";
    }
}
/**
 * Represents a smart heater device with specific functionalities.
 * The Heater extends {@link SmartDevice} and implements the {@link SmartDevices} interface.
 * It includes temperature control functionality with defined limits.
 */
class Heater extends SmartDevice implements SmartDevices {
 
    /**
     * Current temperature of the heater.
     */
    private int temperature;
 
    /**
     * Maximum allowable temperature for the heater.
     */
    protected static final int MAX_HEATER_TEMP = 30;
 
    /**
     * Minimum allowable temperature for the heater.
     */
    protected static final int MIN_HEATER_TEMP = 15;
 
    /**
     * Constructs a Heater object with a specified device ID.
     * Initializes the device with the status ON and a default temperature of 20.
     *
     * @param id the unique identifier of the heater.
     */
    public Heater(int id) {
        super(Status.ON);
        super.setDeviceId(id);
        this.temperature = 20;
    }
 
    /**
     * Displays a message indicating the heater is not chargeable.
     */
    public void startCharging() {
        System.out.println(name + " " + getDeviceId() + " is not chargeable");
    }
 
    /**
     * Displays a message indicating the heater is not chargeable.
     */
    public void stopCharging() {
        System.out.println(name + " " + getDeviceId() + " is not chargeable");
    }
 
    /**
     * Sets the temperature of the heater if it is turned on and within allowable limits.
     *
     * @param temperature the desired temperature to set.
     *                    Must be in the range of {@link #MIN_HEATER_TEMP} to {@link #MAX_HEATER_TEMP}.
     */
    @Override
    public void setTemperature(int temperature) {
        if (super.isOn()) {
            if (temperature >= MIN_HEATER_TEMP && temperature <= MAX_HEATER_TEMP) {
                this.temperature = temperature;
                System.out.println(name + " " + getDeviceId() + " temperature is set to " + temperature);
            } else {
                System.out.println(name + " " + getDeviceId() + " temperature should be in the range [15, 30]");
            }
        } else {
            System.out.println("You can't change the status of the Heater " + getDeviceId() + " while it is off");
        }
    }
 
    /**
     * Checks if the user has access to the status of the heater.
     *
     * @param name the name of the user attempting to access the heater's status.
     * @return {@code true} if the user has access; {@code false} otherwise.
     */
    @Override
    public boolean checkStatusAccess(String name) {
        return super.checkStatusAccess(name);
    }
 
    /**
     * Displays the current status of the heater, including its power state and temperature.
     *
     * @return a string representation of the heater's status.
     */
    @Override
    public String displayStatus() {
        return "Heater " + getDeviceId() + " is " + (super.getStatus()) +
               " and the temperature is " + temperature + ".";
    }
}