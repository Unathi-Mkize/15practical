import java.io.*;
import java.util.*;

public class Anagrams {

    public static String signature(String word) {
        char[] chars = word.toCharArray();
        Arrays.sort(chars);
        return new String(chars);
    }

    public static String cleanWord(String word) {
        return word.replaceAll("[^a-zA-Z']", "").toLowerCase();
    }

    public static void main(String[] args) {
        String inputFile = "ulysses.txt";
        System.out.println("Data file: " + inputFile);

        Map<String, Integer> wordFrequencies = new HashMap<>();

        try (BufferedReader reader = new BufferedReader(new FileReader(inputFile))) {
            String line;

            while ((line = reader.readLine()) != null) {
                String[] words = line.split("\\s+");

                for (String word : words) {
                    String cleanedWord = cleanWord(word);

                    if (!cleanedWord.isEmpty()) {
                        wordFrequencies.put(cleanedWord,
                                wordFrequencies.getOrDefault(cleanedWord, 0) + 1);
                    }
                }
            }
        } catch (IOException e) {
            System.err.println("Error reading file: " + e.getMessage());
            return;
        }

        Map<String, List<String>> anagramGroups = new HashMap<>();

        for (String word : wordFrequencies.keySet()) {
            String sig = signature(word);

            if (!anagramGroups.containsKey(sig)) {
                List<String> wordList = new ArrayList<>();
                wordList.add(word);
                anagramGroups.put(sig, wordList);
            } else {
                anagramGroups.get(sig).add(word);
            }
        }

        createAnagramOutput(anagramGroups);
        for (String sig : anagramGroups.keySet()) {
            List<String> group = anagramGroups.get(sig);
            if (group.size() > 1) {
                System.out.println(sig + ": " + group);
            }
        }
        generateLatexFile(anagramGroups);
    }

    public static void createAnagramOutput(Map<String, List<String>> anagramGroups) {
        List<String> allAnagramLines = new ArrayList<>();

        for (Map.Entry<String, List<String>> entry : anagramGroups.entrySet()) {
            List<String> wordList = entry.getValue();

            if (wordList.size() > 1) {
                Collections.sort(wordList);

                for (int i = 0; i < wordList.size(); i++) {
                    StringBuilder line = new StringBuilder();
                    for (int j = 0; j < wordList.size(); j++) {
                        if (j > 0) line.append(" ");
                        line.append(wordList.get((i + j) % wordList.size()));
                    }
                    allAnagramLines.add(line.toString());
                }
            }
        }

        Collections.sort(allAnagramLines);

        try (PrintWriter writer = new PrintWriter(new FileWriter("anagrams.txt"))) {
            for (String line : allAnagramLines) {
                writer.println(line + "\\\\");
            }
        } catch (IOException e) {
            System.err.println("Error writing anagrams.txt: " + e.getMessage());
        }
    }

    public static void generateLatexFile(Map<String, List<String>> anagramGroups) {
        new File("latex").mkdirs();

        List<String> allAnagramLines = new ArrayList<>();

        for (Map.Entry<String, List<String>> entry : anagramGroups.entrySet()) {
            List<String> wordList = entry.getValue();

            if (wordList.size() > 1) {
                Collections.sort(wordList);

                for (int i = 0; i < wordList.size(); i++) {
                    StringBuilder line = new StringBuilder();
                    for (int j = 0; j < wordList.size(); j++) {
                        if (j > 0) line.append(" ");
                        line.append(wordList.get((i + j) % wordList.size()));
                    }
                    allAnagramLines.add(line.toString());
                }
            }
        }

        Collections.sort(allAnagramLines);

        try (PrintWriter writer = new PrintWriter(new FileWriter("latex/theAnagrams.tex"))) {
            char currentLetter = '\0';

            for (String line : allAnagramLines) {
                if (line.length() > 0) {
                    char firstChar = line.charAt(0);

                    if (currentLetter == '\0' ||
                            Character.toLowerCase(firstChar) != Character.toLowerCase(currentLetter)) {
                        currentLetter = firstChar;
                        writer.println("\n\\vspace{14pt}");
                        writer.println("\\noindent\\textbf{\\Large " +
                                Character.toUpperCase(firstChar) + "}\\\\*[+12pt]");
                    }

                    writer.println(line + "\\\\");
                }
            }
        } catch (IOException e) {
            System.err.println("Error writing LaTeX file: " + e.getMessage());
        }
    }
}