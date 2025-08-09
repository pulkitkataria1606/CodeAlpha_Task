import java.io.*;
import java.util.*;

public class Chatbot {
    private Map<String, String> faqs = new LinkedHashMap<>();
    private String faqFile;

    // New state variables
    private boolean waitingForAnswer = false;
    private String pendingQuestion = null;

    public Chatbot(String faqFile) {
        this.faqFile = faqFile;
        loadFaqs();
    }

    private void loadFaqs() {
        File f = new File(faqFile);
        if (!f.exists()) {
            try { f.createNewFile(); } catch (IOException e) {}
            return;
        }
        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split("\\|", 2);
                if (parts.length == 2) {
                    faqs.put(parts[0].trim().toLowerCase(), parts[1].trim());
                }
            }
        } catch (IOException e) {
            System.err.println("Error loading faqs: " + e.getMessage());
        }
    }

    private void saveFaq(String question, String answer) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(faqFile, true))) {
            pw.println(question + "|" + answer);
            faqs.put(question.trim().toLowerCase(), answer.trim());
        } catch (IOException e) {
            System.err.println("Error saving faq: " + e.getMessage());
        }
    }

    public String respond(String userInput) {
        String input = userInput.trim();

        // Check if waiting for answer
        if (waitingForAnswer) {
            saveFaq(pendingQuestion, input);
            waitingForAnswer = false;
            pendingQuestion = null;
            return "Thanks — I've learned that!";
        }

        // Teaching request
        if (input.toLowerCase().startsWith("teach:")) {
            String q = input.substring(6).trim();
            if (q.isEmpty()) {
                return "Please provide a question after 'teach:'.";
            }
            waitingForAnswer = true;
            pendingQuestion = q;
            return "Got it. What should be the answer to: \"" + q + "\"?";
        }

        String lower = input.toLowerCase();
        if (lower.matches(".*\\b(hi|hello|hey)\\b.*")) return "Hello! How can I help you today?";
        if (lower.matches(".*\\b(thank|thanks)\\b.*")) return "You're welcome!";
        if (lower.matches(".*\\b(exit|bye|quit)\\b.*")) return "Goodbye!";

        // Match FAQs
        double bestScore = 0.0;
        String bestQ = null;
        Set<String> inputTokens = SimpleNLP.tokenizeToSet(lower);
        for (String q : faqs.keySet()) {
            double score = SimpleNLP.jaccardSimilarity(inputTokens, SimpleNLP.tokenizeToSet(q));
            if (score > bestScore) {
                bestScore = score;
                bestQ = q;
            }
        }

        if (bestScore >= 0.3 && bestQ != null) {
            return faqs.get(bestQ);
        }

        return "I don't know that yet. You can teach me by typing: teach:your question";
    }
}
