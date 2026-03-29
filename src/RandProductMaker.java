import javax.swing.*;
import java.awt.*;
import java.io.IOException;
import java.io.RandomAccessFile;

public class RandProductMaker extends JFrame {
    private JTextField idField, nameField, descField, costField, countField;
    private int recordCount = 0;
    private final String fileName = "ProductData.dat";

    public RandProductMaker() {
        setTitle("Random Product Maker");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new GridLayout(6, 2, 10, 10));

        add(new JLabel("Product ID (Maximum of 6 chars):"));
        idField = new JTextField();
        add(idField);

        add(new JLabel("Product Name (Maximum of 35 chars):"));
        nameField = new JTextField();
        add(nameField);

        add(new JLabel("Description (Maximum of 75 chars):"));
        descField = new JTextField();
        add(descField);

        add(new JLabel("Cost:"));
        costField = new JTextField();
        add(costField);

        add(new JLabel("Record Count:"));
        countField = new JTextField("0");
        countField.setEditable(false);
        add(countField);

        JButton addButton = new JButton("Add Product");
        JButton quitButton = new JButton("Quit");

        add(addButton);
        add(quitButton);

        // Action Listeners
        addButton.addActionListener(e -> addRecord());
        quitButton.addActionListener(e -> System.exit(0));

        Toolkit tk = Toolkit.getDefaultToolkit();

        Dimension screenSize = tk.getScreenSize();
        int screenWidth = screenSize.width;
        int screenHeight = screenSize.height;

        int frameWidth = (int) (screenWidth * 0.25);
        int frameHeight = (int) (screenHeight * 0.2);

        this.setSize(frameWidth, frameHeight);

        this.setVisible(true);
        this.setLocationRelativeTo(null);
        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    }

    private void addRecord() {
        if (idField.getText().isEmpty() || nameField.getText().isEmpty() ||
                descField.getText().isEmpty() || costField.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, "All fields must be filled!");
            return;
        }

        try (RandomAccessFile raf = new RandomAccessFile(fileName, "rw")) {
            raf.seek(raf.length());

            raf.writeChars(Product.padString(idField.getText(), 6));
            raf.writeChars(Product.padString(nameField.getText(), 35));
            raf.writeChars(Product.padString(descField.getText(), 75));
            raf.writeDouble(Double.parseDouble(costField.getText()));

            recordCount++;
            countField.setText(String.valueOf(recordCount));

            idField.setText("");
            nameField.setText("");
            descField.setText("");
            costField.setText("");

            JOptionPane.showMessageDialog(this, "Record added successfully!");

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Invalid Cost format.");
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "File Error: " + ex.getMessage());
        }
    }

    public static void main(String[] args) {
        new RandProductMaker();



    }
}