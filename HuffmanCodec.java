import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.TreeMap;

/** Builds a deterministic Huffman code for Unicode code points. */
public final class HuffmanCodec {
    public record SymbolFrequency(int codePoint, int count, String symbol) { }

    public record CostReport(long symbolCount, long baselineBits, long compressedBits,
                             double averageBitsPerSymbol, double compressedPercent,
                             double spaceSavedPercent) { }

    private static final class Node {
        final int codePoint;
        final long frequency;
        final int minimumCodePoint;
        final long order;
        final Node left;
        final Node right;

        Node(int codePoint, long frequency, long order) {
            this.codePoint = codePoint;
            this.frequency = frequency;
            this.minimumCodePoint = codePoint;
            this.order = order;
            this.left = null;
            this.right = null;
        }

        Node(Node left, Node right, long order) {
            this.codePoint = -1;
            this.frequency = left.frequency + right.frequency;
            this.minimumCodePoint = Math.min(left.minimumCodePoint, right.minimumCodePoint);
            this.order = order;
            this.left = left;
            this.right = right;
        }

        boolean isLeaf() { return left == null && right == null; }
    }

    private final String sourceText;
    private final Map<Integer, Integer> frequencies;
    private final Map<Integer, String> codes;
    private final List<SymbolFrequency> sortedSymbols;
    private final Node root;
    private final long symbolCount;

    public HuffmanCodec(String text) {
        sourceText = text == null ? "" : text;
        int[] points = sourceText.codePoints().toArray();
        symbolCount = points.length;

        Map<Integer, Integer> counts = new TreeMap<>();
        for (int point : points) counts.merge(point, 1, Integer::sum);
        List<SymbolFrequency> rows = new ArrayList<>();
        counts.forEach((point, count) -> rows.add(new SymbolFrequency(point, count, new String(Character.toChars(point)))));
        rows.sort(Comparator.comparingInt(SymbolFrequency::count).reversed()
                .thenComparingInt(SymbolFrequency::codePoint));
        sortedSymbols = List.copyOf(rows);

        Map<Integer, Integer> orderedCounts = new LinkedHashMap<>();
        for (SymbolFrequency row : sortedSymbols) orderedCounts.put(row.codePoint(), row.count());
        frequencies = Collections.unmodifiableMap(orderedCounts);

        PriorityQueue<Node> queue = new PriorityQueue<>(Comparator
                .comparingLong((Node node) -> node.frequency)
                .thenComparingInt(node -> node.minimumCodePoint)
                .thenComparingLong(node -> node.order));
        long nextOrder = 0;
        for (Map.Entry<Integer, Integer> entry : counts.entrySet()) {
            queue.add(new Node(entry.getKey(), entry.getValue(), nextOrder++));
        }
        while (queue.size() > 1) {
            Node left = queue.remove();
            Node right = queue.remove();
            queue.add(new Node(left, right, nextOrder++));
        }
        root = queue.poll();

        Map<Integer, String> builtCodes = new TreeMap<>();
        if (root != null) buildCodes(root, "", builtCodes);
        codes = Collections.unmodifiableMap(new LinkedHashMap<>(builtCodes));
    }

    private static void buildCodes(Node node, String prefix, Map<Integer, String> result) {
        if (node.isLeaf()) {
            result.put(node.codePoint, prefix.isEmpty() ? "0" : prefix);
            return;
        }
        buildCodes(node.left, prefix + '0', result);
        buildCodes(node.right, prefix + '1', result);
    }

    public Map<Integer, Integer> getFrequencies() { return frequencies; }
    public Map<Integer, String> getCodes() { return codes; }
    public List<SymbolFrequency> getSortedSymbols() { return sortedSymbols; }
    public String getSourceText() { return sourceText; }

    public String encode(String text) {
        String value = text == null ? "" : text;
        StringBuilder bits = new StringBuilder();
        value.codePoints().forEach(point -> {
            String code = codes.get(point);
            if (code == null) {
                throw new IllegalArgumentException("Symbol is not in this Huffman table: "
                        + new String(Character.toChars(point)));
            }
            bits.append(code);
        });
        return bits.toString();
    }

    public String decode(String bits) {
        String value = bits == null ? "" : bits;
        if (value.isEmpty()) return "";
        if (root == null) throw new IllegalArgumentException("Cannot decode bits without a Huffman table.");

        StringBuilder decoded = new StringBuilder();
        if (root.isLeaf()) {
            for (int i = 0; i < value.length(); i++) {
                if (value.charAt(i) != '0') throw new IllegalArgumentException("Invalid bit for a single-symbol code at position " + (i + 1) + ".");
                decoded.appendCodePoint(root.codePoint);
            }
            return decoded.toString();
        }

        Node current = root;
        for (int i = 0; i < value.length(); i++) {
            char bit = value.charAt(i);
            if (bit == '0') current = current.left;
            else if (bit == '1') current = current.right;
            else throw new IllegalArgumentException("Only 0 and 1 are allowed (position " + (i + 1) + ").");

            if (current == null) throw new IllegalArgumentException("Bitstream does not match this Huffman table.");
            if (current.isLeaf()) {
                decoded.appendCodePoint(current.codePoint);
                current = root;
            }
        }
        if (current != root) throw new IllegalArgumentException("Bitstream ends in the middle of a Huffman code.");
        return decoded.toString();
    }

    public CostReport getCostReport() {
        long compressed = 0;
        for (SymbolFrequency row : sortedSymbols) {
            compressed += (long) row.count() * codes.get(row.codePoint()).length();
        }
        long baseline = symbolCount * 8L;
        double average = symbolCount == 0 ? 0.0 : (double) compressed / symbolCount;
        double percent = baseline == 0 ? 0.0 : (double) compressed * 100.0 / baseline;
        double saved = baseline == 0 ? 0.0 : 100.0 - percent;
        return new CostReport(symbolCount, baseline, compressed, average, percent, saved);
    }
}
