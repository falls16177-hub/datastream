import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class Main extends JFrame {
    private final JTextArea originalArea = new JTextArea();
    private final JTextArea filteredArea = new JTextArea();
    private final JTextField searchField = new JTextField();
    private final JButton loadButton = new JButton("Load...");
    private final JButton searchButton = new JButton("Search");
    private final JButton quitButton = new JButton("Quit");

    private Path loadedPath = null;

    public Main() {
        super("DataStreams - Lab 09");
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        JPanel top = new JPanel(new GridBagLayout());
        top.setBorder(new EmptyBorder(8, 8, 0, 8));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 4, 4, 4);
        gbc.gridy = 0;

        gbc.gridx = 0; gbc.weightx = 0; gbc.fill = GridBagConstraints.NONE;
        top.add(new JLabel("Search:"), gbc);

        gbc.gridx = 1; gbc.weightx = 1; gbc.fill = GridBagConstraints.HORIZONTAL;
        top.add(searchField, gbc);

        gbc.gridx = 2; gbc.weightx = 0; gbc.fill = GridBagConstraints.NONE;
        top.add(loadButton, gbc);

        gbc.gridx = 3;
        top.add(searchButton, gbc);

        gbc.gridx = 4;
        top.add(quitButton, gbc);

        add(top, BorderLayout.NORTH);

        originalArea.setEditable(false);
        filteredArea.setEditable(false);
        originalArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        filteredArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));

        JScrollPane left = new JScrollPane(originalArea);
        left.setBorder(BorderFactory.createTitledBorder("Original File"));
        JScrollPane right = new JScrollPane(filteredArea);
        right.setBorder(BorderFactory.createTitledBorder("Filtered Results"));

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, left, right);
        split.setResizeWeight(0.5);
        split.setBorder(new EmptyBorder(0, 8, 8, 8));
        add(split, BorderLayout.CENTER);

        searchButton.setEnabled(false);

        loadButton.addActionListener(this::onLoad);
        searchButton.addActionListener(this::onSearch);
        quitButton.addActionListener(e -> System.exit(0));

        setSize(900, 600);
        setLocationRelativeTo(null);
    }

    private void onLoad(ActionEvent e) {
        JFileChooser chooser = new JFileChooser();
        int result = chooser.showOpenDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            loadedPath = chooser.getSelectedFile().toPath();
            setTitle("DataStreams - " + loadedPath.getFileName());
            loadFileToLeftArea(loadedPath);
            filteredArea.setText("");
            searchButton.setEnabled(true);
        }
    }

    private void loadFileToLeftArea(Path path) {
        try {
            List<String> allLines = Files.readAllLines(path, StandardCharsets.UTF_8);
            originalArea.setText(String.join(System.lineSeparator(), allLines));
            originalArea.setCaretPosition(0);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this,
                    "Failed to read file:\n" + ex.getMessage(),
                    "Read Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void onSearch(ActionEvent e) {
        if (loadedPath == null) {
            JOptionPane.showMessageDialog(this, "Please load a file first.", "No File", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String query = searchField.getText();
        if (query == null) query = "";
        final String needle = query;

        try (Stream<String> lines = Files.lines(loadedPath, StandardCharsets.UTF_8)) {
            List<String> matches = lines
                    .filter(Objects::nonNull)
                    .filter(s -> s.contains(needle))
                    .collect(Collectors.toList());

            filteredArea.setText(String.join(System.lineSeparator(), matches));
            filteredArea.setCaretPosition(0);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this,
                    "Failed to search file:\n" + ex.getMessage(),
                    "Search Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Main().setVisible(true));
    }
}
