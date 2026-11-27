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
