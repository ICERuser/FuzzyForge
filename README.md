# FuzzyForge

**FuzzyForge** is a Java desktop application for designing, simulating, exporting, and deploying fuzzy inference systems (FIS). It provides a Swing-based editor for Mamdani and Takagi-Sugeno systems, plus tools for control-surface visualization, JSON/FCL export, hardware configuration, serial telemetry, and FreeRTOS Arduino code generation.

[![Java](https://img.shields.io/badge/Java-17-orange.svg)](https://www.oracle.com/java/technologies/javase/jdk17-archive-downloads.html)
[![Maven](https://img.shields.io/badge/Maven-3+-red.svg)](https://maven.apache.org/)
[![License](https://img.shields.io/badge/license-Unspecified-lightgrey.svg)](../../)

## Highlights

- Mamdani and Takagi-Sugeno fuzzy inference
- Triangular, trapezoidal, Gaussian, and singleton membership functions
- AND/OR rule connectives, rule weights, implication, aggregation, and defuzzification
- Interactive membership-function and rule editors
- Two-input control-surface visualization
- Closed-loop plant simulation
- JSON project save/load
- FCL export for interoperability
- Hardware and RTOS configuration
- Serial telemetry and setpoint commands
- Generated Arduino `.ino` sketches for FreeRTOS targets
- Floating-point or fixed-point generated firmware
- Optional lookup tables for membership-function evaluation

## Included Features

### FIS Editor

Create input and output variables, define membership functions, and build rules in a tabbed desktop interface.

### Inference Engines

FuzzyForge supports:

- **Mamdani inference**
  - Min or product implication
  - Max or sum aggregation
  - Multiple defuzzification methods
- **Takagi-Sugeno inference**
  - Zero-order consequents
  - First-order linear consequents

### Simulation

Run crisp inputs through the inference engine and visualize the resulting control surface for a pair of input variables.

### Deployment

Generate a self-contained FreeRTOS Arduino sketch containing:

- Periodic control tasks
- Serial telemetry tasks
- Sample and PWM pin configuration
- Membership-function evaluation
- Rule tables
- Mamdani or Takagi-Sugeno inference
- Fixed-point or floating-point arithmetic

Generated sketches can target AVR/Arduino or ESP32 hardware, depending on the selected project settings.

## Requirements

- JDK 17 or newer
- Apache Maven 3.x
- A graphical desktop environment for the Swing UI

For generated embedded firmware:

- Arduino IDE or `arduino-cli`
- An appropriate Arduino/ESP32 board configuration
- `Arduino_FreeRTOS` for AVR targets
- ESP32 or native FreeRTOS support for ESP32 targets

## Getting Started

### Clone the repository

```bash
git clone https://github.com/ICERuser/FuzzyForge.git
cd FuzzyForge
```

### Build

```bash
mvn clean package
```

The Maven build creates a runnable shaded JAR in `target/`.

### Run

```bash
java -jar target/fuzzyforge-1.0.0.jar
```

You can also launch the main class directly:

```bash
mvn compile exec:java -Dexec.mainClass=com.fuzzyforge.ui.MainFrame
```

## Usage

1. Open FuzzyForge.
2. Use the **Inputs** and **Outputs** tabs to define variables and membership functions.
3. Open **Rules** to create fuzzy rules.
4. Select the inference and defuzzification settings in the toolbar.
5. Use **Surface** to inspect a two-input control surface.
6. Use **Simulator** to test a closed-loop or open-loop model.
7. Configure embedded hardware in **Hardware**.
8. Preview generated C++ code in **Code**.
9. Save the project as JSON or export it as FCL from the **File** menu.

The application starts with an example two-input, one-output system involving `error` and `d_error` so the interface is populated immediately.

## Project Structure

```text
src/main/java/com/fuzzyforge/
├── codegen/       # Arduino and FreeRTOS code generation
├── engine/        # Fuzzy inference implementation
├── model/         # FIS variables, rules, membership functions, and project state
├── serial/        # Serial telemetry client/listener abstractions
├── sim/           # Plant and closed-loop simulation models
└── ui/            # Swing desktop interface and exporters
pom.xml            # Maven build configuration and dependencies
```

## Maven Configuration

The project uses:

- Java 17 source and target compatibility
- JUnit Jupiter for tests
- jSerialComm for serial I/O
- Gson for JSON project persistence
- Maven Shade Plugin to package dependencies
- Maven Surefire Plugin for test execution

## Testing

Run the test suite with:

```bash
mvn test
```

The repository includes engine and code-generation test classes under the Java source tree.

## JSON and FCL

FuzzyForge can save and reload complete project state, including:

- Variables and membership functions
- Rules and weights
- Inference settings
- Defuzzification settings
- Hardware configuration

It can also export the project to FCL, a common fuzzy-control-language format.

## Generated FreeRTOS Firmware

Generated firmware uses two FreeRTOS tasks:

- **TaskFuzzyControl** — samples inputs, performs inference, and updates actuators
- **TaskSerialTelemetry** — receives commands and streams telemetry frames

A typical telemetry frame is formatted as:

```text
$timestamp,setpoint,input1,...,output*checksum
```

Supported command format:

```text
SP=<value>
```

`SP=<value>` updates the runtime setpoint safely through a mutex-protected shared value.

## Contributing

Contributions are welcome.

1. Fork the repository.
2. Create a feature branch.
3. Make your changes and add tests where appropriate.
4. Run `mvn test`.
5. Open a pull request.

## License

No license has been specified for this repository. All rights remain with the repository owner until a license is added.

## Repository

- [FuzzyForge on GitHub](https://github.com/ICERuser/FuzzyForge)
- Owner: [ICERuser](https://github.com/ICERuser)
