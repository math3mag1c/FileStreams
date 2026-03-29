import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.nio.file.Path;

public class RandProductSearch extends JFrame {
    private JTextArea displayTextArea;
    private JTextField searchTextField;
    private JButton searchButton;
    private Path loadedFilePath;

    private static final int ID_CHARS = 6;
    private static final int NAME_CHARS = 35;
    private static final int DESC_CHARS = 75;

    private static final int RECORD_SIZE = (ID_CHARS * 2) + (NAME_CHARS * 2) + (DESC_CHARS * 2) + 8;

    public RandProductSearch() {
        setTitle("Product Search - Random Access");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(700, 500);
        setLayout(new BorderLayout());

        displayTextArea = new JTextArea();
        displayTextArea.setEditable(false);
        displayTextArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        add(new JScrollPane(displayTextArea), BorderLayout.CENTER);

        JPanel controlPanel = new JPanel();
        searchTextField = new JTextField(15);
        JButton loadButton = new JButton("Select Product File");
        searchButton = new JButton("Search");
        searchButton.setEnabled(false);
        JButton quitButton = new JButton("Quit");

        controlPanel.add(new JLabel("Search Name:"));
        controlPanel.add(searchTextField);
        controlPanel.add(loadButton);
        controlPanel.add(searchButton);
        controlPanel.add(quitButton);
        add(controlPanel, BorderLayout.SOUTH);

        loadButton.addActionListener(e -> loadFile());
        searchButton.addActionListener(e -> performSearch());
        quitButton.addActionListener(e -> System.exit(0));
    }

    private void loadFile() {
        JFileChooser chooser = new JFileChooser(new File(System.getProperty("user.dir")));
        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            loadedFilePath = chooser.getSelectedFile().toPath();
            searchButton.setEnabled(true);
            displayTextArea.setText("File Loaded: " + loadedFilePath.getFileName() + "\nReady to search.");
        }
    }

    private void performSearch() {
        String query = searchTextField.getText().trim().toLowerCase();
        if (query.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Enter a search term.");
            return;
        }

        displayTextArea.setText(String.format("%-10s %-35s %-15s %s\n", "ID", "Name", "Cost", "Description"));
        displayTextArea.append("-".repeat(80) + "\n");

        try (RandomAccessFile raf = new RandomAccessFile(loadedFilePath.toFile(), "r")) {
            long numRecords = raf.length() / RECORD_SIZE;
            boolean found = false;

            for (int i = 0; i < numRecords; i++) {
                raf.seek(i * RECORD_SIZE);

                String id = readFixedString(raf, ID_CHARS);

                String name = readFixedString(raf, NAME_CHARS);

                String desc = readFixedString(raf, DESC_CHARS);

                double cost = raf.readDouble();

                if (name.toLowerCase().contains(query)) {
                    displayTextArea.append(String.format("%-10s %-35s $%-14.2f %s\n", id, name, cost, desc));
                    found = true;
                }
            }
            if (!found) displayTextArea.append("No matches found.");
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }

    private String readFixedString(RandomAccessFile raf, int numChars) throws IOException {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < numChars; i++) {
            sb.append(raf.readChar());
        }
        return sb.toString().trim();
    }

    public static void main(String[] args) {
        RandProductSearch frame = new RandProductSearch();

        Toolkit tk = Toolkit.getDefaultToolkit();

        Dimension screenSize = tk.getScreenSize();
        int screenWidth = screenSize.width;
        int screenHeight = screenSize.height;

        int frameWidth = (int) (screenWidth * 0.35);
        int frameHeight = (int) (screenHeight * 0.2);

        frame.setSize(frameWidth, frameHeight);

        frame.setVisible(true);
        frame.setLocationRelativeTo(null);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    }
}