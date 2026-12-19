package digitalnotesapp;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.filechooser.FileNameExtensionFilter;
public class DigitalNotesApp extends JFrame {
    private JTextField titleField;
    private JTextArea noteArea;
    private JLabel statusLabel;
    private JLabel countLabel;
    private File currentFile = null;
    public DigitalNotesApp() {
        setTitle("Digital Notes Application");
        setSize(720, 520);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));
        JPanel topPanel = new JPanel(new BorderLayout(10, 10));
        topPanel.setBorder(new EmptyBorder(12, 12, 5, 12));
        JPanel titlePanel = new JPanel(new BorderLayout(8, 0));
        JLabel titleLabel = new JLabel("Note Title:");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        titleField = new JTextField("Untitled Note");
        titleField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        titlePanel.add(titleLabel, BorderLayout.WEST);
        titlePanel.add(titleField, BorderLayout.CENTER);
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        JButton newBtn = new JButton("New Note");
        JButton openBtn = new JButton("Open / Retrieve");
        JButton saveBtn = new JButton("Save Note");
        JButton clearBtn = new JButton("Clear");
        Font btnFont = new Font("Segoe UI", Font.BOLD, 12);
        newBtn.setFont(btnFont);
        openBtn.setFont(btnFont);
        saveBtn.setFont(btnFont);
        clearBtn.setFont(btnFont);
        buttonPanel.add(newBtn);
        buttonPanel.add(openBtn);
        buttonPanel.add(saveBtn);
        buttonPanel.add(clearBtn);
        topPanel.add(titlePanel, BorderLayout.CENTER);
        topPanel.add(buttonPanel, BorderLayout.EAST);
        noteArea = new JTextArea();
        noteArea.setFont(new Font("Consolas", Font.PLAIN, 15));
        noteArea.setLineWrap(true);
        noteArea.setWrapStyleWord(true);
        noteArea.setMargin(new Insets(10, 10, 10, 10));
        JScrollPane scrollPane = new JScrollPane(noteArea);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Write your notes below"));
        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.setBorder(new EmptyBorder(0, 12, 0, 12));
        centerPanel.add(scrollPane, BorderLayout.CENTER);
        JPanel statusPanel = new JPanel(new BorderLayout());
        statusPanel.setBorder(new EmptyBorder(5, 14, 10, 14));
        statusLabel = new JLabel("Ready");
        countLabel = new JLabel("Words: 0 | Characters: 0");
        statusLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        countLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        statusPanel.add(statusLabel, BorderLayout.WEST);
        statusPanel.add(countLabel, BorderLayout.EAST);
        add(topPanel, BorderLayout.NORTH);
        add(centerPanel, BorderLayout.CENTER);
        add(statusPanel, BorderLayout.SOUTH);
        newBtn.addActionListener(e -> createNewNote());
        saveBtn.addActionListener(e -> saveNote());
        openBtn.addActionListener(e -> openNote());
        clearBtn.addActionListener(e -> {
            noteArea.setText("");
            statusLabel.setText("Text area cleared.");
        });
        noteArea.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { updateCounts(); }
            public void removeUpdate(DocumentEvent e) { updateCounts(); }
            public void changedUpdate(DocumentEvent e) { updateCounts(); }
        });
    }
    private void createNewNote() {
        currentFile = null;
        titleField.setText("Untitled Note");
        noteArea.setText("");
        setTitle("Digital Notes Application");
        statusLabel.setText("Started a new note.");
    }
    private void saveNote() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Save Note");
        fileChooser.setFileFilter(new FileNameExtensionFilter("Text Files (*.txt)", "txt"));
        String suggestedName = titleField.getText().trim();
        if (suggestedName.isEmpty()) {
            suggestedName = "Untitled Note";
        }
        if (!suggestedName.toLowerCase().endsWith(".txt")) {
            suggestedName += ".txt";
        }
        fileChooser.setSelectedFile(new File(suggestedName));
        int userSelection = fileChooser.showSaveDialog(this);
        if (userSelection == JFileChooser.APPROVE_OPTION) {
            File fileToSave = fileChooser.getSelectedFile();
            if (!fileToSave.getName().toLowerCase().endsWith(".txt")) {
                fileToSave = new File(fileToSave.getAbsolutePath() + ".txt");
            }
            try (BufferedWriter writer = new BufferedWriter(new FileWriter(fileToSave))) {
                writer.write("TITLE: " + titleField.getText().trim());
                writer.newLine();
                writer.write("----------------------------------------");
                writer.newLine();
                writer.write(noteArea.getText());
                currentFile = fileToSave;
                setTitle("Digital Notes Application - " + fileToSave.getName());
                statusLabel.setText("Saved successfully to: " + fileToSave.getAbsolutePath());
                JOptionPane.showMessageDialog(this, "Note saved successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this, "Error saving file: " + ex.getMessage(), "File Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    private void openNote() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Open / Retrieve Note");
        fileChooser.setFileFilter(new FileNameExtensionFilter("Text Files (*.txt)", "txt"));
        int userSelection = fileChooser.showOpenDialog(this);
        if (userSelection == JFileChooser.APPROVE_OPTION) {
            File fileToOpen = fileChooser.getSelectedFile();
            try (BufferedReader reader = new BufferedReader(new FileReader(fileToOpen))) {
                String firstLine = reader.readLine();
                StringBuilder content = new StringBuilder();
                if (firstLine != null && firstLine.startsWith("TITLE: ")) {
                    titleField.setText(firstLine.substring(7));
                    reader.readLine();
                } else {
                    titleField.setText(fileToOpen.getName().replaceFirst("[.][^.]+$", ""));
                    if (firstLine != null) {
                        content.append(firstLine).append("\n");
                    }
                }
                String line;
                while ((line = reader.readLine()) != null) {
                    content.append(line).append("\n");
                }
                noteArea.setText(content.toString());
                currentFile = fileToOpen;
                setTitle("Digital Notes Application - " + fileToOpen.getName());
                statusLabel.setText("Loaded: " + fileToOpen.getAbsolutePath());
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this, "Error reading file: " + ex.getMessage(), "File Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    private void updateCounts() {
        String text = noteArea.getText();
        int charCount = text.length();
        String trimmed = text.trim();
        int wordCount = trimmed.isEmpty() ? 0 : trimmed.split("\\s+").length;
        countLabel.setText("Words: " + wordCount + " | Characters: " + charCount);
    }
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
        }

        SwingUtilities.invokeLater(() -> {
            new DigitalNotesApp().setVisible(true);
        });
    }
}