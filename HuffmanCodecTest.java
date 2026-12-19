import java.util.Map;

public class HuffmanCodecTest {
    public static void main(String[] args) {
        countsAndCodesAreDeterministic();
        textRoundTripsThroughEncoderAndDecoder();
        singleSymbolUsesOneBitPerSymbol();
        emptyInputHasZeroCost();
        decoderRejectsInvalidBitsAndIncompletePaths();
        System.out.println("All HuffmanCodec tests passed.");
    }

    private static void countsAndCodesAreDeterministic() {
        HuffmanCodec codec = new HuffmanCodec("BANANA");
        Map<Integer, Integer> counts = codec.getFrequencies();
        check(counts.get((int) 'A') == 3, "A should occur 3 times");
        check(counts.get((int) 'N') == 2, "N should occur 2 times");
        check(counts.get((int) 'B') == 1, "B should occur once");
        check(codec.getCodes().equals(new HuffmanCodec("BANANA").getCodes()), "codes must be deterministic");
        check(codec.getSortedSymbols().get(0).codePoint() == 'A', "frequency list should sort by descending count");
    }

    private static void textRoundTripsThroughEncoderAndDecoder() {
        String text = "The quick brown fox 🦊";
        HuffmanCodec codec = new HuffmanCodec(text);
        String bits = codec.encode(text);
        check(codec.decode(bits).equals(text), "decoded text should match original, including Unicode");
        check(codec.getCostReport().compressedBits() == bits.length(), "reported cost should match bitstream length");
    }

    private static void singleSymbolUsesOneBitPerSymbol() {
        HuffmanCodec codec = new HuffmanCodec("zzzz");
        check(codec.getCodes().get((int) 'z').equals("0"), "single-symbol code should be 0");
        check(codec.encode("zzzz").equals("0000"), "single-symbol encoding should emit one bit per symbol");
        check(codec.decode("0000").equals("zzzz"), "single-symbol stream should decode");
    }

    private static void emptyInputHasZeroCost() {
        HuffmanCodec codec = new HuffmanCodec("");
        check(codec.encode("").isEmpty(), "empty input should encode to empty output");
        check(codec.decode("").isEmpty(), "empty stream should decode to empty output");
        check(codec.getCostReport().compressedBits() == 0, "empty input should have zero compressed cost");
    }

    private static void decoderRejectsInvalidBitsAndIncompletePaths() {
        HuffmanCodec codec = new HuffmanCodec("aaabbc");
        expectIllegalArgument(() -> codec.decode("0102"));
        expectIllegalArgument(() -> codec.decode("1"));
        expectIllegalArgument(() -> codec.encode("x"));
    }

    private static void expectIllegalArgument(Runnable action) {
        try {
            action.run();
            throw new AssertionError("Expected IllegalArgumentException");
        } catch (IllegalArgumentException expected) {
            // Expected validation failure.
        }
    }

    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}
