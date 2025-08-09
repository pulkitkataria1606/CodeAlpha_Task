import java.util.*;
import java.util.stream.Collectors;

public class SimpleNLP {
    // basic tokenization: letters and numbers, lowercased, remove common stopwords
    private static final Set<String> STOPWORDS = new HashSet<>(Arrays.asList(
        "the","is","at","which","on","a","an","and","or","of","to","in","for","what","how","when","where"
    ));

    public static Set<String> tokenizeToSet(String text) {
        if (text == null) return Collections.emptySet();
        String[] tokens = text.toLowerCase().replaceAll("[^a-z0-9\\s]", " ").split("\\s+");
        return Arrays.stream(tokens)
                .filter(s -> s.length() > 0 && !STOPWORDS.contains(s))
                .collect(Collectors.toSet());
    }

    public static double jaccardSimilarity(Set<String> s1, Set<String> s2) {
        if (s1.isEmpty() || s2.isEmpty()) return 0.0;
        Set<String> inter = new HashSet<>(s1);
        inter.retainAll(s2);
        Set<String> union = new HashSet<>(s1);
        union.addAll(s2);
        return (double) inter.size() / union.size();
    }
}
