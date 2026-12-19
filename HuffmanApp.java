import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.table.DefaultTableModel;

/** Swing desktop interface for building and using Huffman codes. */
public final class HuffmanApp extends JFrame {
    private final JTextArea sourceArea = new JTextArea();
    private final JTextArea encodedArea = new JTextArea();
    private final JTextArea bitsArea = new JTextArea();
    private final JTextArea decodedArea = new JTextArea();
    private final DefaultTableModel tableModel = new DefaultTableModel(
            new Object[]{"Symbol", "Code point", "Count", "Huffman code"}, 0) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };
    private final JTable frequencyTable = new JTable(tableModel);
    private final JLabel reportLabel = new JLabel("Enter text, then click Build table or Encode.");
    private final JLabel statusLabel = new JLabel("Ready");
    private HuffmanCodec codec;

    private HuffmanApp() {
        super("Huffman Coding Lab");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(900, 700));
        setSize(1120, 820);
        setLocationRelativeTo(null);

        sourceArea.setLineWrap(true);
        sourceArea.setWrapStyleWord(true);
        sourceArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 14));
        encodedArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        bitsArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        decodedArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        decodedArea.setLineWrap(true);
        decodedArea.setWrapStyleWord(true);
        frequencyTable.setFillsViewportHeight(true);
        frequencyTable.setAutoCreateRowSorter(false);
        frequencyTable.setRowHeight(23);

        JPanel header = new JPanel(new BorderLayout(12, 0));
        header.setBorder(BorderFactory.createEmptyBorder(14, 16, 10, 16));
        JLabel title = new JLabel("Huffman Coding Lab");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 22f));
        JLabel subtitle = new JLabel("Count · sort · encode · decode · measure cost");
        subtitle.setForeground(new Color(90, 100, 115));
        JPanel titles = new JPanel(new GridLayout(2, 1));
        titles.add(title);
        titles.add(subtitle);
        header.add(titles, BorderLayout.WEST);

        JButton buildButton = new JButton("Build table");
        JButton encodeButton = new JButton("Encode text");
        JButton decodeButton = new JButton("Decode bits");
        JPanel actions = new JPanel();
        actions.add(buildButton);
        actions.add(encodeButton);
        actions.add(decodeButton);
        header.add(actions, BorderLayout.EAST);

        JPanel sourcePanel = titledPanel("1. Source text", new JScrollPane(sourceArea));
        sourcePanel.setPreferredSize(new Dimension(600, 180));

        JPanel tablePanel = titledPanel("2. Symbols (frequency: high to low)", new JScrollPane(frequencyTable));
        JPanel encodedPanel = titledPanel("3. Encoded bitstream", new JScrollPane(encodedArea));
        encodedArea.setEditable(false);
        JSplitPane workSplit = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, tablePanel, encodedPanel);
        workSplit.setResizeWeight(0.48);
        workSplit.setBorder(null);

        JPanel decodeTop = new JPanel(new GridLayout(1, 2, 10, 0));
        decodeTop.add(titledPanel("Paste or edit 0/1 bits", new JScrollPane(bitsArea)));
        decodeTop.add(titledPanel("Decoded text", new JScrollPane(decodedArea)));
        decodedArea.setEditable(false);
        JPanel decodePanel = titledPanel("4. Decoder", decodeTop);
        decodePanel.setPreferredSize(new Dimension(600, 190));

        JPanel reportPanel = new JPanel(new BorderLayout());
        reportPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder("Cost report"),
                BorderFactory.createEmptyBorder(4, 8, 8, 8)));
        reportLabel.setVerticalAlignment(SwingConstants.TOP);
        reportPanel.add(reportLabel, BorderLayout.CENTER);

        JSplitPane lowerSplit = new JSplitPane(JSplitPane.VERTICAL_SPLIT, workSplit, decodePanel);
        lowerSplit.setResizeWeight(0.56);
        lowerSplit.setBorder(null);
        JPanel center = new JPanel(new BorderLayout(8, 8));
        center.setBorder(BorderFactory.createEmptyBorder(0, 14, 8, 14));
        center.add(sourcePanel, BorderLayout.NORTH);
        center.add(lowerSplit, BorderLayout.CENTER);
        center.add(reportPanel, BorderLayout.SOUTH);

        JPanel footer = new JPanel(new BorderLayout());
        footer.setBorder(BorderFactory.createEmptyBorder(6, 16, 8, 16));
        statusLabel.setForeground(new Color(70, 80, 95));
        footer.add(statusLabel, BorderLayout.WEST);
        JLabel note = new JLabel("Cost compares code bits with an 8-bit-per-symbol baseline; table overhead excluded.");
        note.setForeground(new Color(100, 105, 115));
        footer.add(note, BorderLayout.EAST);

        add(header, BorderLayout.NORTH);
        add(center, BorderLayout.CENTER);
        add(footer, BorderLayout.SOUTH);

        buildButton.addActionListener(event -> buildTable());
        encodeButton.addActionListener(event -> encodeText());
        decodeButton.addActionListener(event -> decodeBits());
    }

    private static JPanel titledPanel(String title, java.awt.Component content) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder(title),
                BorderFactory.createEmptyBorder(4, 6, 6, 6)));
        panel.add(content, BorderLayout.CENTER);
        return panel;
    }

    private void buildTable() {
        codec = new HuffmanCodec(sourceArea.getText());
        tableModel.setRowCount(0);
        for (HuffmanCodec.SymbolFrequency row : codec.getSortedSymbols()) {
            tableModel.addRow(new Object[]{displaySymbol(row.codePoint()),
                    String.format(Locale.ROOT, "U+%04X", row.codePoint()), row.count(), codec.getCodes().get(row.codePoint())});
        }
        updateReport();
        statusLabel.setText("Built Huffman table for " + codec.getCostReport().symbolCount() + " symbols.");
    }

    private void encodeText() {
        try {
            buildTable();
            String bits = codec.encode(sourceArea.getText());
            encodedArea.setText(bits);
            bitsArea.setText(bits);
            statusLabel.setText("Encoded " + codec.getCostReport().symbolCount() + " symbols into " + bits.length() + " bits.");
        } catch (IllegalArgumentException exception) {
            showError(exception.getMessage());
        }
    }

    private void decodeBits() {
        try {
            if (codec == null) buildTable();
            decodedArea.setText(codec.decode(bitsArea.getText().replaceAll("\\s+", "")));
            statusLabel.setText("Decoded bitstream successfully.");
        } catch (IllegalArgumentException exception) {
            showError(exception.getMessage());
        }
    }

    private void updateReport() {
        HuffmanCodec.CostReport cost = codec.getCostReport();
        reportLabel.setText(String.format(Locale.ROOT,
                "<html>Symbols: %d &nbsp; | &nbsp; 8-bit baseline: %d bits &nbsp; | &nbsp; Huffman data: %d bits"
                        + "<br>Average: %.3f bits/symbol &nbsp; | &nbsp; Compressed size: %.2f%% of baseline"
                        + " &nbsp; | &nbsp; Space saved: %.2f%%</html>",
                cost.symbolCount(), cost.baselineBits(), cost.compressedBits(), cost.averageBitsPerSymbol(),
                cost.compressedPercent(), cost.spaceSavedPercent()));
    }

    private void showError(String message) {
        statusLabel.setText("Could not complete operation.");
        JOptionPane.showMessageDialog(this, message, "Huffman coding error", JOptionPane.ERROR_MESSAGE);
    }

    private static String displaySymbol(int codePoint) {
        return switch (codePoint) {
            case ' ' -> "[space]";
            case '\n' -> "[newline]";
            case '\r' -> "[carriage return]";
            case '\t' -> "[tab]";
            default -> Character.isISOControl(codePoint) ? "[control]" : new String(Character.toChars(codePoint));
        };
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); }
            catch (Exception ignored) { }
            new HuffmanApp().setVisible(true);
        });
    }
}
