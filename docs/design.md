# Event Stream Analyzer: Design Document

CMPE 202 Individual Project

## 1. Problem Statement

Smart buildings produce event logs from sensors, devices and door access systems. These logs arrive as plain text, one event per line, written as space-separated `key=value` pairs. A single file mixes different kinds of events, and some lines are corrupted or incomplete.

This project is a Java command-line tool that reads such a file, works out whether each line is a sensor reading, a device event or an access record, and writes one JSON summary report per type. Lines that don't match any type are skipped, and all three reports are always written, even when empty.

Besides producing correct results, the main design goal is that new record types, input formats and output formats can be added without rewriting existing logic. For this reason, parsing, classification, aggregation and output are kept as separate responsibilities.

## 2. Design Patterns

The design uses two patterns, **Strategy** and **Factory**. Both are labeled in the class diagram (`class-diagram.png`).

### 2.1 Strategy

**Where it is used.** Each step that could change is defined by an interface, and each version of that step is its own class:

| Interface | Implementations | What it varies |
|---|---|---|
| `LineParser` | `KeyValueLineParser` | How a line of input is read |
| `Classifier` | `SensorClassifier`, `DeviceClassifier`, `AccessClassifier` | How a record type is recognized and validated |
| `Aggregator` | `SensorAggregator`, `DeviceAggregator`, `AccessAggregator` | How a record type is summarized |
| `ReportWriter` | `JsonReportWriter` | How a report is written out |

`Main` is the context. It only works with the interfaces: it parses each line, asks the classifiers in order whether they match, and passes the line to the aggregator paired with the first match. At the end, every writer writes every aggregator's result.

**Why it beats the simpler alternative.** The simpler option is one long if/else chain in `Main` that checks the keys of each line and updates totals inline. That works for three types, but every new type or format means editing the same method, and the validation, math and output for all types end up mixed together. With Strategy, each type's rules live in their own small class that can be tested on its own, and the existing classes don't change when a new one is added.

### 2.2 Factory

**Where it is used.** `AnalyzerFactory` is the one place that chooses the concrete classes. Its static methods return the parser, the list of writers, and an ordered map that pairs each classifier with its aggregator. The map's order decides which type wins when a line could match more than one. It is written as a simple factory, a single class with static creation methods, since the program only needs one set of objects.

**Why it beats the simpler alternative.** Creating the objects with `new` directly in `Main` would be a few lines shorter, but then `Main` would depend on every concrete class and would need editing for each new type or format. With the factory, `Main` only knows the interfaces, and registering a new class is a single line in `AnalyzerFactory`.

### 2.3 Why only two patterns

Chain of Responsibility (for classification) and Template Method (for shared aggregator code) were also considered. They would have added base classes and extra layers without making the extensions in Section 4 any easier, so the design keeps only the two patterns it needs.

## 3. Consequences

### 3.1 Strategy

**Benefits**

- Each record type, input format and output format is a small class with one job, so it is easy to read and test on its own.
- New behavior is added by writing new classes. Existing classifiers, aggregators and writers do not change.
- `Main` stays short because it only loops over interfaces, with no if/else chain over record types.

**Trade-offs**

- There are more classes and interfaces than in a single-method solution, so a reader has to look at several files (or the class diagram) to follow one line through the program.
- Records are passed as `Map<String, String>` instead of typed classes. This keeps the code small, but key names are plain strings that the compiler can't check, and values such as `reading` are parsed again in the aggregator after the classifier has validated them.
- Classifier order matters. If a line could match two types, the first classifier in the pipeline wins, so the order has to be kept in mind when adding a type.

### 3.2 Factory

**Benefits**

- All the decisions about which concrete classes to use are in one small class, so it is easy to see how the program is put together.
- `Main` depends only on the interfaces, which keeps it unchanged when classes are added.
- The classifier order is set in one visible place.

**Trade-offs**

- The factory itself has to be edited for every new class, so the design is not fully closed to modification. The change is limited to one registration line.
- Because the methods are static, the factory can't be swapped out at runtime or replaced with a test version. This is fine for a single command-line tool, but a larger system might use an instance-based factory instead.

## 4. Extensibility

Each extension below adds new classes and one line in `AnalyzerFactory`. `Main`, the existing classifiers and aggregators, `Stats` and `JsonReportWriter` stay unchanged.

**(a) New record type: Network Logs** (`bytes_in`, `bytes_out`, `interface`)

- Add `NetworkLogClassifier implements Classifier`. Its `matches` method checks that `interface` is present and that `bytes_in` and `bytes_out` are valid whole numbers.
- Add `NetworkLogAggregator implements Aggregator`. Its `name()` returns `"network"`, `add` collects the byte counts per interface, and `result` builds the summary.
- Register the pair in `AnalyzerFactory.createPipeline()`. Since the writers loop over every aggregator, `network.json` is written automatically.

**(b) New input format: JSON Lines**

- Add `JsonLinesParser implements LineParser`. It reads each line as a JSON object (for example with Gson) and returns its fields as a `Map<String, String>`, or an empty result if the line is not valid JSON.
- Return it from `AnalyzerFactory.createParser()`. The classifiers and aggregators work on the same map of fields, so they don't need any changes. If both formats need to be supported at once, `createParser()` can pick the parser based on a command-line option or the file extension.

**(c) New output format: CSV in addition to JSON**

- Add `CsvReportWriter implements ReportWriter`. Its `write` method turns each report's map into rows and saves it as `name.csv`.
- Add it to the list in `AnalyzerFactory.createWriters()`. `Main` already calls every writer for every report, so each run produces both the JSON and the CSV files.
