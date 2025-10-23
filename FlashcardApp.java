import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.util.*;

public class FlashcardApp extends JFrame {
    private java.util.List<Flashcard> flashcards = new ArrayList<>();
    private int currentIndex = 0;
    private boolean showingAnswer = false;
    private JLabel cardLabel = new JLabel("", SwingConstants.CENTER);
    private static final String FILE_NAME = "flashcards.txt";

    public FlashcardApp() {
        setTitle("🧠 Flashcard Learning App");
        setSize(400, 300);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        cardLabel.setFont(new Font("SansSerif", Font.BOLD, 18));
        add(cardLabel, BorderLayout.CENTER);

        JPanel bottom = new JPanel();
        JButton prevBtn = new JButton("← Prev");
        JButton flipBtn = new JButton("Flip");
        JButton nextBtn = new JButton("Next →");
        JButton addBtn = new JButton("Add Card");
        bottom.add(prevBtn);
        bottom.add(flipBtn);
        bottom.add(nextBtn);
        bottom.add(addBtn);
        add(bottom, BorderLayout.SOUTH);

        loadFlashcards();
        showCard();

        flipBtn.addActionListener(e -> {
            if (flashcards.isEmpty()) return;
            showingAnswer = !showingAnswer;
            showCard();
        });

        nextBtn.addActionListener(e -> {
            if (flashcards.isEmpty()) return;
            currentIndex = (currentIndex + 1) % flashcards.size();
            showingAnswer = false;
            showCard();
        });

        prevBtn.addActionListener(e -> {
            if (flashcards.isEmpty()) return;
            currentIndex = (currentIndex - 1 + flashcards.size()) % flashcards.size();
            showingAnswer = false;
            showCard();
        });

        addBtn.addActionListener(e -> {
            String q = JOptionPane.showInputDialog(this, "Enter question:");
            if (q == null || q.trim().isEmpty()) return;
            String a = JOptionPane.showInputDialog(this, "Enter answer:");
            if (a == null || a.trim().isEmpty()) return;
            flashcards.add(new Flashcard(q, a));
            currentIndex = flashcards.size() - 1;
            showingAnswer = false;
            showCard();
            saveFlashcards();
        });

        setVisible(true);
    }

    private void showCard() {
        if (flashcards.isEmpty()) {
            cardLabel.setText("No flashcards yet! Add one.");
            return;
        }
        Flashcard card = flashcards.get(currentIndex);
        cardLabel.setText("<html><div style='width:300px;text-align:center;'>" +
                (showingAnswer ? card.answer : card.question) + "</div></html>");
    }

    private void loadFlashcards() {
        try (BufferedReader br = new BufferedReader(new FileReader(FILE_NAME))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split("::");
                if (parts.length == 2) flashcards.add(new Flashcard(parts[0], parts[1]));
            }
        } catch (IOException ignored) {}
    }

    private void saveFlashcards() {
        try (PrintWriter pw = new PrintWriter(new FileWriter(FILE_NAME))) {
            for (Flashcard c : flashcards)
                pw.println(c.question + "::" + c.answer);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    static class Flashcard {
        String question, answer;
        Flashcard(String q, String a) { question = q; answer = a; }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(FlashcardApp::new);
    }
}
