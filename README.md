# Word embeddings: similarity & analogies

A Java console application that finds words similar in meaning to a word
expression. It uses a file of [GloVe](https://nlp.stanford.edu/projects/glove/)
word embeddings, where each word is represented by 50 numbers (a vector). You type
an expression such as `king - man + woman`, the app does the maths on the vectors,
and it returns the closest words, with `queen` being the classic result.

- Language: Java 25 (uses preview features)

## How it works

Each word maps to a 50-dimensional vector. Arithmetic on those vectors
(`+`, `-`, `*`, `/`) produces a new target vector, and the app then ranks every
known word by how close its vector is to that target, using a configurable
similarity metric.

## Features

- Load a word embeddings file. Each line is parsed on its own virtual
  thread, so large files load faster.
- Enter a word expression with the operators `+`, `-`, `*`, `/`. Input is
  validated first: empty input, wrong structure, or unknown operators are
  reported with a clear error message.
- Three similarity metrics, all sharing a common `SimilarityMetric`
  interface:
  - Cosine Similarity (default)
  - Dot Product
  - Euclidean Distance
- Configurable output. Set the output file path and the number of results
  to return (Top-N).
- Parallel search using virtual threads inside a `StructuredTaskScope`.
- The words from the original expression are excluded from the results.
- The output file records the original expression plus the date and time it
  was saved.
- A settings panel above the menu always shows the loaded file, output path,
  Top-N, and chosen metric.
- Coloured console output with a progress bar during loading.

## Requirements

- JDK 25 (the app relies on `StructuredTaskScope`, a Java 25 preview feature).
- A GloVe embeddings file with 50-dimensional vectors (e.g. `glove.6B.50d.txt`).
  This is not included in the repository. Download it from the
  [GloVe project page](https://nlp.stanford.edu/projects/glove/).

## Build & run

Compile from the project root:

```bash
javac --release 25 --enable-preview -d out $(find src -name "*.java")
```

Run:

```bash
java --enable-preview -cp out ie.atu.sw.Runner
```

> The `--enable-preview` flag is required because the application uses
> `StructuredTaskScope`, a Java 25 preview feature.

## Usage

The menu offers:

| Option | Action |
|--------|--------------------------------|
| 1 | Load embeddings file |
| 2 | Enter a word expression |
| 3 | Set the output file |
| 4 | Set Top-N (number of results) |
| 5 | Select similarity metric |
| Q | Quit |

Results are shown in the console and saved to the chosen text file.

### Example

```
Expression: king - man + woman
Top 3 (Cosine Similarity):
  1. queen
  2. monarch
  3. princess
```

## Design

UML class diagram showing how the components relate. The `Menu` drives the
application, `SimilaritySearch` ranks candidates, and the three metrics plug in
through the common `SimilarityMetric` interface.

![Class diagram of the Word Analogies application](design.png)

## Project structure

```
src/ie/atu/sw/
├── Runner.java             # Entry point
├── Menu.java               # Console menu and banner
├── EmbeddingLoader.java    # Loads the GloVe file (one virtual thread per line)
├── SimilaritySearch.java   # Parallel Top-N search (StructuredTaskScope)
├── WordAnalogy.java        # Parses and evaluates the word expression
├── VectorMaths.java        # Vector arithmetic helpers
├── SimilarityMetric.java   # Common interface for the three metrics
├── CosineSimilarity.java   # metric implementation
├── DotProduct.java         # metric implementation
├── EuclideanDistance.java  # metric implementation
├── MetricType.java         # Enum of selectable metrics
├── ScoreComparator.java    # Orders results by score
├── ResultsWriter.java      # Writes results + timestamp to file
└── ConsoleColour.java      # ANSI colour helper
```
