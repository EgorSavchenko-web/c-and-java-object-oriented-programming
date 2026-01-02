# Smart Home Management System (Java Implementation)

A Java program implementing a smart home system that manages various smart devices including lights, cameras, and heaters through a command-line interface.

## Project Overview

This system simulates a smart home environment where users can control and monitor different types of smart devices. Each device has specific states, capabilities, and constraints that must be respected during operations.

## System Architecture

### Device Types & Initial Configuration

| Device Type | IDs | Initial State | Initial Settings                              |
| ----------- | --- | ------------- | --------------------------------------------- |
| **Lights**  | 0-3 | ON            | Brightness: LOW, Color: YELLOW, Charging: OFF |
| **Cameras** | 4-5 | ON            | Angle: 45°, Recording: OFF, Charging: OFF     |
| **Heaters** | 6-9 | ON            | Temperature: 20°C                             |

### Class Hierarchy

```
SmartHomeManagementSystem (Main class)
│
├── SmartDevices (Interface)
│   ├── SmartDevice (Abstract class)
│   │   ├── Light (Concrete class)
│   │   ├── Camera (Concrete class)
│   │   └── Heater (Concrete class)
```

### Key Classes

1. **SmartHomeManagementSystem**: Main class that handles command parsing and device management
2. **SmartDevices**: Interface defining common device operations
3. **SmartDevice**: Abstract base class with shared attributes and default behaviors
4. **Light**: Manages brightness, color, and charging for lights
5. **Camera**: Manages angle, recording, and charging for cameras
6. **Heater**: Manages temperature settings for heaters

## Features

### Supported Commands

| Command                             | Description                 | Parameters                               |
| ----------------------------------- | --------------------------- | ---------------------------------------- |
| `DisplayAllStatus`                  | Shows status of all devices | None                                     |
| `TurnOn {name} {id}`                | Turns device ON             | Device name, Device ID                   |
| `TurnOff {name} {id}`               | Turns device OFF            | Device name, Device ID                   |
| `StartCharging {name} {id}`         | Starts charging device      | Device name, Device ID                   |
| `StopCharging {name} {id}`          | Stops charging device       | Device name, Device ID                   |
| `SetTemperature {name} {id} {temp}` | Sets heater temperature     | Device name, Device ID, Temperature      |
| `SetBrightness {name} {id} {level}` | Sets light brightness       | Device name, Device ID, Brightness level |
| `SetColor {name} {id} {color}`      | Sets light color            | Device name, Device ID, Color            |
| `SetAngle {name} {id} {angle}`      | Sets camera angle           | Device name, Device ID, Angle            |
| `StartRecording {name} {id}`        | Starts camera recording     | Device name, Device ID                   |
| `StopRecording {name} {id}`         | Stops camera recording      | Device name, Device ID                   |
| `end`                               | Terminates program          | None                                     |

### Device Capabilities

**Lights:**

- States: ON/OFF
- When ON: Can set brightness (LOW, MEDIUM, HIGH) and color (YELLOW, WHITE)
- Chargeable: Yes
- Changing attributes while OFF: Only charging status

**Cameras:**

- States: ON/OFF
- When ON: Can set angle (-60° to +60°) and start/stop recording
- Chargeable: Yes
- Changing attributes while OFF: Only charging status

**Heaters:**

- States: ON/OFF
- When ON: Can set temperature (15°C to 30°C)
- Chargeable: No
- Changing attributes while OFF: Not allowed

### Input Format

Enter commands one per line:

```
DisplayAllStatus
TurnOn Light 2
SetBrightness Light 2 MEDIUM
SetColor Light 2 WHITE
end
```

### Output Format

The system provides feedback for each command:

```
Light 0 is ON, the color is YELLOW, the charging status is false, and the brightness level is LOW.
Light 1 is ON, the color is YELLOW, the charging status is false, and the brightness level is LOW.
...
Light 2 is on
Light 2 brightness level is set to MEDIUM
Light 2 color is set to WHITE
```

## Validation Rules

### Input Validation

1. **Command Structure**: Commands must have the correct number of arguments
2. **Device Names**: Must be exactly "Light", "Camera", or "Heater"
3. **Device IDs**: Must be valid integers within the correct range for each device type
4. **Parameter Types**: Temperature and angle must be integers; brightness and color must match enum values

### State-based Restrictions

1. **Device ON/OFF**: Can only change most attributes when device is ON
2. **Device-specific Operations**: Commands can only be applied to appropriate device types
3. **Range Validation**: Temperature (15-30°C), Angle (-60 to +60°)
4. **Enum Values**: Brightness (LOW, MEDIUM, HIGH), Color (YELLOW, WHITE)

### State Transition Checks

- Cannot turn ON a device that is already ON
- Cannot turn OFF a device that is already OFF
- Cannot start charging a device already charging
- Cannot stop charging a device not charging
- Cannot start recording if already recording
- Cannot stop recording if not recording

## Error Messages

The system provides specific error messages for various invalid operations:

| Error Condition                | Error Message                                                                |
| ------------------------------ | ---------------------------------------------------------------------------- |
| Invalid command structure      | `Invalid command`                                                            |
| Device not found               | `The smart device was not found`                                             |
| Charging non-chargeable device | `{deviceName} {deviceId} is not chargeable`                                  |
| Invalid brightness level       | `The brightness can only be one of "LOW", "MEDIUM", or "HIGH"`               |
| Invalid light color            | `The light color can only be "YELLOW" or "WHITE"`                            |
| Operation on wrong device type | `{deviceName} {deviceId} is not a {light/camera/heater}`                     |
| Operation on OFF device        | `You can't change the status of the {deviceName} {deviceId} while it is off` |
| Out of range values            | `{deviceName} {deviceId} {attribute} should be in the range [min, max]`      |
| Already in state               | `{deviceName} {deviceId} is already {on/off/charging/recording}`             |

## Success Messages

| Successful Operation | Success Message                                                   |
| -------------------- | ----------------------------------------------------------------- |
| TurnOn               | `{deviceName} {deviceId} is on`                                   |
| TurnOff              | `{deviceName} {deviceId} is off`                                  |
| StartCharging        | `{deviceName} {deviceId} is charging`                             |
| StopCharging         | `{deviceName} {deviceId} stopped charging`                        |
| SetTemperature       | `{deviceName} {deviceId} temperature is set to {temperature}`     |
| SetBrightness        | `{deviceName} {deviceId} brightness level is set to {brightness}` |
| SetColor             | `{deviceName} {deviceId} color is set to {color}`                 |
| SetAngle             | `{deviceName} {deviceId} angle is set to {angle}`                 |
| StartRecording       | `{deviceName} {deviceId} started recording`                       |
| StopRecording        | `{deviceName} {deviceId} stops recording`                         |

## Design Patterns

1. **Interface Segregation**: `SmartDevices` interface defines device capabilities
2. **Abstract Base Class**: `SmartDevice` provides common implementation
3. **Polymorphism**: Device-specific behavior through method overriding
4. **Command Pattern**: Each command maps to a specific method call
5. **State Pattern**: Device behavior changes based on ON/OFF state

## Limitations

1. **Fixed Device Configuration**: Pre-configured with 4 lights, 2 cameras, and 4 heaters
2. **In-Memory Storage**: No persistence between program executions
3. **Command-line Only**: No GUI or network interface
4. **Limited Device Types**: Only supports lights, cameras, and heaters
5. **No Undo/Redo**: No support for reversing operations
