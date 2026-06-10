# Log File Analyzer Project

A Java-based application designed to parse, validate, and compute statistics from log files in JSON format. The project demonstrates clean code principles, modular design, and robust unit testing.

## 1. Instructions for Running

### Prerequisites
* **Java 21** or higher
* **Maven** (3.6+)


## 2. Design Decisions

* **Modular Architecture:** The system is strictly divided into four logical layers to ensure high maintainability and testability:
    * **Parser:** Decouples the raw input format from the internal data model. It handles JSON validation and error reporting.
    * **Processor:** Orchestrates the workflow, managing resource streams and data flow between components.
    * **Calculator:** Contains pure, stateless business logic for statistical computations, making it easy to unit test.
    * **Reporter:** Abstracts the output logic, focusing solely on user-friendly data presentation.

* **Streaming Processing:** Instead of loading the entire log file into memory, the application processes data line-by-line using a streaming approach (via `BufferedReader` or `Scanner`). This ensures a constant memory footprint allowing the system to handle multi-gigabyte files efficiently on standard hardware.

* **Decoupling via Interfaces:** By utilizing interfaces like `EventParser` and `StatisticsReporter`, the architecture adheres to the **Dependency Inversion Principle**. This design allows for seamless extensions, such as switching from a JSON parser to a CSV parser or from a console reporter to a database/file-based reporter without modifying the core logic.

* **Strict Localization:** I implemented a fixed `Locale.US` for all numeric formatting. This decision prevents "brittle" output and ensures consistent report generation (using `.` as a decimal separator) regardless of the host machine's regional settings (e.g., Bulgarian or German locales).

## 3. Tradeoffs Considered

* **Double vs. BigDecimal:** * **Tradeoff:** For this implementation, `double` was chosen for purchase amounts to prioritize performance and simplicity of calculation. 
    * **Reasoning:** Given the scope of a log analyzer, `double` provides sufficient precision for general statistics. However, for high-precision financial systems , `BigDecimal` is the industry standard to avoid the well-known binary floating-point rounding issues.

* **Manual JSON Parsing with JsonNode:** * **Tradeoff:** Instead of using automated mapping to POJOs, I opted for manual parsing using `JsonNode`.
    * **Reasoning:** Manual validation provides much more granular control over error reporting. It allows the system to remain resilient to unexpected or partially malformed JSON structures, providing specific feedback (e.g., "Missing field: eventId") instead of a generic "Deserialization failed" error. This is crucial for debugging large, production-level log files.

## 4. Implemented Design Patterns

To ensure the system is extensible and follows the **SOLID** principles, several design patterns were utilized:

* **Dependency Injection (DI):**
    * **Implementation:** Dependencies like the `EventParser` and `StatisticsReporter` are "injected" into the `LogFileProcessor` via its constructor.
    * **Benefit:** This promotes loose coupling and makes the system highly testable, as we can easily pass "mock" objects during unit testing.

* **Factory Logic (Simple Factory):**
    * **Implementation:** Within the `JsonEventParser`, the logic for creating different types of `Event` objects based on the `action` field acts as a simple factory.
    * **Benefit:** Centralizes the object creation logic and keeps the parsing process organized.

