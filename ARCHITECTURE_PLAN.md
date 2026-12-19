# Huffman Coding Lab — Architecture Plan

This plan is based on the files currently in this folder: `HuffmanApp.java`, `HuffmanCodec.java`, `HuffmanCodecTest.java`, the launch scripts, and `README.md`. The folder is not a Git checkout, so the diagram cites local file/line evidence rather than a Git revision.

Interactive diagram: `.archify/architecture-huffman-lab-20261219-050122/huffman-architecture.html`

## Current architecture

- Presentation: `HuffmanApp` is a Java Swing window. It owns text areas, the symbol table, status/report labels, and the Build table / Encode / Decode actions.
- Domain logic: `HuffmanCodec` counts Unicode code points, builds deterministic Huffman codes, encodes and decodes text, and calculates the payload-bit cost report.
- Tests: `HuffmanCodecTest` is a standalone test runner covering deterministic output, Unicode round-trip, the one-symbol case, empty input, and invalid/incomplete streams.
- Runtime: `run.bat` and `run.sh` compile the app and launch `HuffmanApp`; Java 17+ and Swing are the only stated runtime requirements.
- Data: all state is in memory. The app displays a textual bitstream; it does not write a packed compressed file or persist a code table.

## Recommended target boundaries

Keep this as a small desktop application; a service, database, or network layer is not justified by the current scope.

1. UI layer — keep Swing widgets and user feedback in `HuffmanApp`. For larger inputs, run codec work in `SwingWorker` so the event-dispatch thread remains responsive.
2. Codec layer — keep frequency counting, deterministic tree construction, code generation, and validation independent of Swing. If the UI grows, return an immutable result object containing the symbol table and cost report rather than letting presentation code assemble domain state.
3. Optional archive layer — add only if the assignment requires real file compression. Separate bit packing and archive framing from the text codec. Define a versioned format with enough metadata to rebuild the codebook, original symbol count, packed payload, and padding/termination rules. Reject unsupported versions, truncated headers, invalid trees, and malformed payloads.
4. Test layer — keep algorithm tests independent of the UI. Add archive round-trip and malformed-input tests if the archive layer is introduced.
5. Build/run layer — use a standard Java build layout and a repeatable test command when the project grows. Keep generated `.class` files out of source control and retain simple launch scripts only if they remain useful for the course workflow.

## Implementation phases

### Phase 1 — Stabilize the current teaching app

- Preserve the existing separation between Swing UI and `HuffmanCodec`.
- Add explicit tests for empty input, one-symbol input, supplementary Unicode, deterministic tie handling, unknown symbols, invalid bits, and incomplete code paths.
- Keep the cost report wording explicit: it compares encoded payload bits with an 8-bit-per-code-point baseline and is not a real storage-size estimate.

Acceptance: the test command passes, encode/decode round-trips the supported cases, and the UI's displayed metrics match the codec result.

### Phase 2 — Add real file compression only if required

- Introduce an archive writer/reader and bit-level I/O as separate units; do not put file-format logic in `HuffmanApp`.
- Specify a versioned header and codebook representation before implementing the binary format.
- Include original symbol count and exact padding/termination semantics so decoding does not depend on guesswork.
- Report total archive size separately from payload-only bits.

Acceptance: files round-trip across empty, single-symbol, Unicode, and mixed-frequency inputs; corrupt, truncated, or unsupported archives fail with clear errors.

### Phase 3 — Improve responsiveness and delivery

- Move expensive encode/decode work off Swing's event-dispatch thread for large inputs; keep UI updates on the EDT and surface progress/errors.
- Adopt Maven or Gradle only when repeatable builds, dependency management, or packaging justify it.
- Package a runnable JAR if the app needs to be shared beyond the development folder.

Acceptance: a large input does not freeze the window, tests run through one documented command, and a clean checkout can be built and launched with documented steps.

## Main design risks

- The current bitstream is a Java `String`, so it uses substantially more memory than packed bits.
- The cost report excludes codebook/header overhead and byte padding; do not present it as actual compressed-file size.
- Codec actions currently run directly from Swing listeners, so large inputs can block the UI.
- A binary format needs an explicit version and unambiguous tree/codebook and padding rules before implementation.

## Out of scope for the current version

No database, network service, user accounts, cloud storage, or production deployment topology is proposed. The existing project is a local teaching/demo application.
