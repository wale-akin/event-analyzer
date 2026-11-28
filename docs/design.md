# Event Stream Analyzer: Design Document

CMPE 202 Individual Project

## 1. Problem Statement

Smart buildings record events from sensors, devices and door access systems. These events are saved as plain text, one event per line, in the form `key=value` with spaces between the pairs. Values that contain spaces are put in double quotes. One file can contain different kinds of events, and some lines may be broken or incomplete.

This project is a Java command-line tool that reads such a file and decides whether each line is a sensor reading, a device event or an access record. It then writes a JSON report that summarizes each type. Lines that do not match any type are skipped. All three reports are always written, even if they are empty.

The tool also needs to be easy to extend. It should be possible to add a new record type, input format or output format without rewriting code that already works. To make this possible, parsing, classification, aggregation and output are handled by separate parts of the program.

## 2. Design Patterns

The design uses two patterns: **Strategy** and **Factory**. Both are labeled in the class diagram (`class-diagram.png`).

### 2.1 Strategy

**Where it is used.** Strategy is used for the four steps of the program: reading a line, recognizing its type, summarizing it, and writing the report. Each step has an interface, and each version of that step is a class that implements it. This means one version can be replaced with another without changing how the program runs.

| Interface | Implementations | What it handles |
|---|---|---|
| `LineParser` | `KeyValueLineParser` | Reading a line of input |
| `Classifier` | `SensorClassifier`, `DeviceClassifier`, `AccessClassifier` | Recognizing and checking a record type |
| `Aggregator` | `SensorAggregator`, `DeviceAggregator`, `AccessAggregator` | Summarizing a record type |
| `ReportWriter` | `JsonReportWriter` | Writing a report |

`Main` is the context. It only uses the interfaces. For each line, it calls the parser, checks the classifiers in order, and sends the line to the aggregator that belongs to the first classifier that matches. At the end, each writer saves each aggregator's result.

**Why it is better than a simpler approach.** A simpler approach would be one long if/else chain in `Main` that checks each line's keys and updates the totals directly. This works for three types, but every new type or format would mean editing the same method. The checks, calculations and output for all types would also be mixed together. With Strategy, each type has its own small class that can be tested separately. Adding a new type does not change the existing classes. The only other change is one line in `AnalyzerFactory`.

### 2.2 Factory

**Where it is used.** `AnalyzerFactory` decides which classes the program uses. It has three static methods. They create the parser, the list of writers, and an ordered list of classifier and aggregator pairs. The order matters because if a line matches more than one type, the first match is used. The factory is kept simple, as one class with static methods, because the program only needs one set of objects.

**Why it is better than a simpler approach.** A simpler approach would be to create every object with `new` inside `Main`. This would save a few lines, but `Main` would then depend on every class and would need to change whenever a type or format is added. With the factory, `Main` only knows about the interfaces, and adding a new class takes one line in `AnalyzerFactory`.

### 2.3 Why only two patterns

Chain of Responsibility (for classification) and Template Method (for shared aggregator code) were also considered. They would have added base classes and extra layers, but they would not have made the extensions in Section 4 any easier. For this reason, the design only uses the two patterns it needs.

## 3. Consequences

### 3.1 Strategy

**Benefits**

- Each record type and format is a small class with one job, so it is easy to read and test.
- New behavior is added by writing new classes, not by changing existing ones.
- `Main` stays short because it works through the interfaces instead of an if/else chain.

**Trade-offs**

- There are more classes than in a single-method solution. To follow one line through the program, a reader has to look at several files or at the class diagram.
- Records are stored as `Map<String, String>` instead of separate record classes. This keeps the code small, but the compiler cannot check the key names. Some values, such as `reading`, are also converted to numbers twice: once in the classifier and once in the aggregator.
- The order of the classifiers matters. If a line matches two types, the first one wins, so the order has to be considered when a new type is added.

### 3.2 Factory

**Benefits**

- The choice of which classes to use is made in one small class, so it is easy to see how the program is put together.
- `Main` only depends on the interfaces, so it does not change when new classes are added.
- The classifier order is set in one place.

**Trade-offs**

- The factory still has to be edited for every new class, so not all existing code stays untouched. However, the change is only one line.
- Because the methods are static, it is harder to swap in a different factory, for example in a test, than it would be with a factory object. For a small command-line tool this is not a problem.

## 4. Extensibility

Each extension below adds new classes and one line in `AnalyzerFactory`. `Main`, the existing classifiers and aggregators, `Stats` and `JsonReportWriter` do not change.

**(a) New record type: Network Logs** (`bytes_in`, `bytes_out`, `interface`)

- Add `NetworkLogClassifier`, which implements `Classifier`. Its `matches` method checks that `interface` is present and that `bytes_in` and `bytes_out` are whole numbers.
- Add `NetworkLogAggregator`, which implements `Aggregator`. Its `name()` method returns `"network"`, `add` collects the byte counts for each interface, and `result` builds the summary.
- Add the pair to `AnalyzerFactory.createPipeline()`. `JsonReportWriter` names each file after the aggregator's `name()`, so the new report is saved as `network.json` without any other changes.

**(b) New input format: JSON Lines**

- Add `JsonLinesParser`, which implements `LineParser`. It reads each line as a JSON object, for example with Gson, and returns its fields as a `Map<String, String>`. If a line is not valid JSON, it returns an empty result.
- Return it from `AnalyzerFactory.createParser()`. The classifiers and aggregators use the same map of fields, so they do not change. If both formats need to be supported, `createParser()` can choose the parser based on a command-line option or the file extension.

**(c) New output format: CSV in addition to JSON**

- Add `CsvReportWriter`, which implements `ReportWriter`. Its `write` method turns each report into rows and saves it as a `.csv` file.
- Add it to the list in `AnalyzerFactory.createWriters()`. `Main` already sends every report to every writer, so each run produces both JSON and CSV files.
