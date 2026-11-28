# Event Stream Analyzer

A command-line tool that reads a text file of IoT/smart-building events, sorts each line into a record type, and writes summary reports as JSON. Built for the CMPE 202 individual project.

## Requirements

- Java 17 or newer
- Maven 3.8 or newer

## Build and test

```
mvn clean package
```

This compiles the code, runs the JUnit 5 tests and creates `target/analyzer.jar`. To run only the tests, use `mvn test`.

## Run

```
java -jar target/analyzer.jar --file samples/events.txt --outdir results/
```

| Option | Required | Description |
|---|---|---|
| `--file <path>` | Yes | Input file to read |
| `--outdir <dir>` | No | Where to write the reports (default: current directory). Created if missing |

If `--file` is missing or the file doesn't exist, the program prints an error and exits with code 1. An I/O failure while reading or writing exits with code 2.

## Input format

Each line is a list of space-separated `key=value` pairs. Values that contain spaces are wrapped in double quotes, e.g. `msg="Heartbeat OK"`. A line is classified as:

| Type | Required keys |
|---|---|
| Sensor reading | `sensor`, and `reading` as a valid number |
| Device event | `device`, and `severity` as one of `CRITICAL`, `ERROR`, `WARN`, `INFO` |
| Access record | `user`, `door`, `result` as `GRANTED` or `DENIED`, and `duration_ms` as a whole number |

Extra keys are ignored. Lines that are corrupted, are missing keys or have invalid values are skipped. If a line fits more than one type, the first match in the order above is used.

## Output

The program always writes three files to the output directory: `sensors.json`, `devices.json` and `access.json`. A file contains `{}` when there were no records of that type. JSON is pretty-printed with 2-space indentation.

## Calculation rules

- **Standard deviation:** population standard deviation (divide by N).
- **Median:** the middle value, or the average of the two middle values when N is even.
- **Rounding:** sensor values are rounded to 1 decimal place using round half up (23.25 becomes 23.3). Whole numbers are written without a decimal point (`40`, not `40.0`).
- **Percentiles:** nearest-rank method. For a sorted list of N values, the p-th percentile is the value at index `ceil(p / 100 * N) - 1` (0-indexed). Because of this, the 50th percentile can differ from the median for even N.
- **Most frequent severity:** if two severities have the same count, the higher one wins (CRITICAL > ERROR > WARN > INFO).
- **Flagged users:** users with 3 or more `DENIED` attempts on the same door. Attempts on different doors are counted separately.

## Design

The code uses the Strategy and Factory patterns. The design document, including the UML class diagram and an explanation of both patterns, is in `docs/design.pdf`.
