
package a;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;

public class AutomaticCryptanalysis {

	static class Candidate {
		String algorithm;
		String key;
		String plaintext;
		double localScore;

		Candidate(String algorithm, String key, String plaintext) {
			this.algorithm = algorithm;
			this.key = key;
			this.plaintext = plaintext;
			this.localScore = calculateEnglishScore(plaintext);
		}
	}

	static class RankedCandidate {
		Candidate candidate;
		int aiScore;

		RankedCandidate(Candidate candidate, int aiScore) {
			this.candidate = candidate;
			this.aiScore = aiScore;
		}
	}

	private static final ArrayList<Candidate> candidates = new ArrayList<>();
	private static final ArrayList<String> seenCandidates = new ArrayList<>();
	private static final int MAX_PER_ALGORITHM = 20;

	private static final int HILL_MIN = 0;
	private static final int HILL_MAX = 2;

	private static final double[] ENGLISH_FREQ = { 0.08167, 0.01492, 0.02782, 0.04253, 0.12702, 0.02228, 0.02015,
			0.06094, 0.06966, 0.00153, 0.00772, 0.04025, 0.02406, 0.06749, 0.07507, 0.01929, 0.00095, 0.05987, 0.06327,
			0.09056, 0.02758, 0.00978, 0.02360, 0.00150, 0.01974, 0.00074 };

	private static final String[] COMMON_WORDS = { "THE", "AND", "THAT", "HAVE", "FOR", "NOT", "WITH", "YOU", "THIS",
			"BUT", "HIS", "FROM", "THEY", "SAY", "HER", "SHE", "WILL", "ONE", "ALL", "WOULD", "THERE", "THEIR", "WHAT",
			"ABOUT", "WHICH", "WHEN", "MAKE", "CAN", "LIKE", "TIME", "JUST", "KNOW", "TAKE", "PEOPLE", "INTO", "YEAR",
			"YOUR", "GOOD", "SOME", "COULD", "THEM", "SEE", "OTHER", "THAN", "THEN", "NOW", "LOOK", "ONLY", "COME",
			"ITS", "OVER", "THINK", "ALSO", "BACK", "AFTER", "USE", "TWO", "HOW", "OUR", "WORK", "FIRST", "WELL", "WAY",
			"EVEN", "NEW" };

	public static String analyze(String ciphertext) {

		candidates.clear();
		seenCandidates.clear();

		if (ciphertext == null || ciphertext.trim().isEmpty()) {
			return "Error: Ciphertext cannot be empty.";
		}

		ciphertext = ciphertext.trim();

		try {

			generateShiftCandidates(ciphertext);
			generateRailFenceCandidates(ciphertext);
			generateVigenereCandidates(ciphertext);
			generateColumnarCandidates(ciphertext);
			generateHillCandidates(ciphertext);

			if (candidates.isEmpty()) {
				return "No valid candidates were generated.";
			}

			ArrayList<Candidate> selected = selectCandidates();

			if (selected.isEmpty()) {
				return "No candidates passed the initial analysis.";
			}

			ArrayList<String> plaintexts = new ArrayList<>();

			for (Candidate c : selected) {
				plaintexts.add(c.plaintext);
			}

			ArrayList<API.ScoreResult> scores = null;

			try {
				scores = API.evaluate(plaintexts);
			} catch (Exception e) {
				System.out.println("AI evaluation unavailable: " + e.getMessage());
			}

			if (scores == null || scores.isEmpty()) {
				return buildLocalResult(selected);
			}

			return buildAIResult(scores, selected);

		} catch (Exception e) {
			return "Automatic cryptanalysis failed: " + e.getMessage();
		}
	}

	private static void generateShiftCandidates(String text) {

		for (int key = 1; key <= 25; key++) {

			try {

				String plaintext = ShiftCipher.decrypt(text, key);

				addCandidate("Shift Cipher", String.valueOf(key), plaintext);

			} catch (Exception e) {

			}
		}
	}

	private static void generateRailFenceCandidates(String text) {

		int maxRails = text.length() - 1;

		for (int rails = 2; rails <= maxRails; rails++) {

			try {

				String plaintext = RailFence.Decrypt(text, rails);

				addCandidate("Rail Fence", String.valueOf(rails), plaintext);

			} catch (Exception e) {
			}
		}
	}

	private static void generateVigenereCandidates(String text) {

		String clean = text.toUpperCase().replaceAll("[^A-Z]", "");

		if (clean.length() < 3) {
			return;
		}

		int maxLength = Math.min(10, clean.length() / 2);

		for (int keyLength = 1; keyLength <= maxLength; keyLength++) {

			StringBuilder key = new StringBuilder();

			for (int column = 0; column < keyLength; column++) {

				int[] frequencies = new int[26];

				for (int i = column; i < clean.length(); i += keyLength) {
					frequencies[clean.charAt(i) - 'A']++;
				}

				int bestShift = findBestCaesarShift(frequencies);

				key.append((char) ('A' + bestShift));
			}

			try {

				String plaintext = Vigenere.decrypt(text, key.toString());

				addCandidate("Vigenere", key.toString(), plaintext);

			} catch (Exception e) {
			}
		}
	}

	private static int findBestCaesarShift(int[] frequencies) {

		int total = 0;

		for (int count : frequencies) {
			total += count;
		}

		if (total == 0) {
			return 0;
		}

		double bestScore = Double.MAX_VALUE;
		int bestShift = 0;

		for (int shift = 0; shift < 26; shift++) {

			double chiSquare = 0;

			for (int letter = 0; letter < 26; letter++) {

				int encryptedIndex = (letter + shift) % 26;

				double expected = ENGLISH_FREQ[letter] * total;
				double observed = frequencies[encryptedIndex];

				if (expected > 0) {

					double difference = observed - expected;

					chiSquare += (difference * difference) / expected;
				}
			}

			if (chiSquare < bestScore) {
				bestScore = chiSquare;
				bestShift = shift;
			}
		}

		return bestShift;
	}

	private static void generateColumnarCandidates(String text) {

		String alphabet = "ABCDEFG";

		for (int length = 2; length <= 7; length++) {

			String keyAlphabet = alphabet.substring(0, length);

			generateColumnarPermutations(text, keyAlphabet, new StringBuilder(), new boolean[length]);
		}
	}

	private static void generateColumnarPermutations(String text, String alphabet, StringBuilder key, boolean[] used) {

		if (key.length() == alphabet.length()) {

			try {

				String plaintext = Columnar.Decrypt(text, key.toString());

				addCandidate("Columnar", key.toString(), plaintext);

			} catch (Exception e) {
			}

			return;
		}

		for (int i = 0; i < alphabet.length(); i++) {

			if (!used[i]) {

				used[i] = true;
				key.append(alphabet.charAt(i));

				generateColumnarPermutations(text, alphabet, key, used);

				key.deleteCharAt(key.length() - 1);
				used[i] = false;
			}
		}
	}

	private static void generateHillCandidates(String text) {

		int[][] matrix = new int[3][3];

		generateHillMatrices(text, matrix, 0);
	}

	private static void generateHillMatrices(String text, int[][] matrix, int position) {

		if (position == 9) {

			try {

				if (HillCipher.isValidKey(matrix)) {

					String plaintext = HillCipher.decrypt(text, matrix);

					addCandidate("Hill 3x3", matrixToString(matrix), plaintext);
				}

			} catch (Exception e) {
			}

			return;
		}

		int row = position / 3;
		int column = position % 3;

		for (int value = HILL_MIN; value <= HILL_MAX; value++) {

			matrix[row][column] = value;

			generateHillMatrices(text, matrix, position + 1);
		}
	}

	private static String matrixToString(int[][] matrix) {

		StringBuilder result = new StringBuilder();

		for (int i = 0; i < 3; i++) {

			for (int j = 0; j < 3; j++) {

				result.append(matrix[i][j]);

				if (j < 2) {
					result.append(" ");
				}
			}

			if (i < 2) {
				result.append(" / ");
			}
		}

		return result.toString();
	}

	private static void addCandidate(String algorithm, String key, String plaintext) {

		if (plaintext == null || plaintext.trim().isEmpty()) {
			return;
		}

		String clean = plaintext.replaceAll("[^A-Za-z]", "");

		if (clean.isEmpty()) {
			return;
		}

		String signature = algorithm + "|" + key + "|" + plaintext;

		if (seenCandidates.contains(signature)) {
			return;
		}

		seenCandidates.add(signature);

		candidates.add(new Candidate(algorithm, key, plaintext));
	}

	private static double calculateEnglishScore(String text) {

		if (text == null || text.isEmpty()) {
			return 0;
		}

		String upper = text.toUpperCase();

		int letters = 0;
		int vowels = 0;

		int[] frequencies = new int[26];

		for (int i = 0; i < upper.length(); i++) {

			char ch = upper.charAt(i);

			if (ch >= 'A' && ch <= 'Z') {

				letters++;
				frequencies[ch - 'A']++;

				if ("AEIOU".indexOf(ch) >= 0) {
					vowels++;
				}
			}
		}

		if (letters == 0) {
			return 0;
		}

		double chiSquare = 0;

		for (int i = 0; i < 26; i++) {

			double expected = ENGLISH_FREQ[i] * letters;
			double observed = frequencies[i];

			if (expected > 0) {

				double difference = observed - expected;

				chiSquare += (difference * difference) / expected;
			}
		}

		double score = 100.0 / (1.0 + chiSquare / letters);

		double vowelRatio = (double) vowels / letters;

		if (vowelRatio >= 0.25 && vowelRatio <= 0.45) {
			score += 10;
		} else {
			score -= 10;
		}

		String wordsText = upper.replaceAll("[^A-Z]", " ");
		String[] words = wordsText.split("\\s+");

		int commonWords = 0;

		for (String word : words) {

			for (String common : COMMON_WORDS) {

				if (word.equals(common)) {
					commonWords++;
					break;
				}
			}
		}

		score += Math.min(25, commonWords * 5);

		String clean = upper.replaceAll("[^A-Z]", "");

		String[] commonPairs = { "TH", "HE", "IN", "ER", "AN", "RE", "ON", "AT", "EN", "ND", "TI", "ES", "OR", "TE",
				"OF" };

		int pairCount = 0;

		for (int i = 0; i < clean.length() - 1; i++) {

			String pair = clean.substring(i, i + 2);

			for (String commonPair : commonPairs) {

				if (pair.equals(commonPair)) {
					pairCount++;
					break;
				}
			}
		}

		score += Math.min(15, pairCount);

		return Math.max(0, Math.min(100, score));
	}

	private static ArrayList<Candidate> selectCandidates() {

		ArrayList<Candidate> selected = new ArrayList<>();

		String[] algorithms = { "Shift Cipher", "Rail Fence", "Vigenere", "Columnar", "Hill 3x3" };

		for (String algorithm : algorithms) {

			ArrayList<Candidate> algorithmCandidates = new ArrayList<>();

			for (Candidate c : candidates) {

				if (c.algorithm.equals(algorithm)) {
					algorithmCandidates.add(c);
				}
			}

			Collections.sort(algorithmCandidates, new Comparator<Candidate>() {
				@Override
				public int compare(Candidate a, Candidate b) {
					return Double.compare(b.localScore, a.localScore);
				}
			});

			int limit = Math.min(MAX_PER_ALGORITHM, algorithmCandidates.size());

			for (int i = 0; i < limit; i++) {
				selected.add(algorithmCandidates.get(i));
			}
		}

		return selected;
	}

	private static String buildAIResult(ArrayList<API.ScoreResult> scores, ArrayList<Candidate> selectedCandidates) {

		ArrayList<RankedCandidate> ranked = new ArrayList<>();

		for (API.ScoreResult scoreResult : scores) {

			if (scoreResult == null) {
				continue;
			}

			int index = scoreResult.getNumber() - 1;
			int aiScore = scoreResult.getScore();

			if (index < 0 || index >= selectedCandidates.size()) {
				continue;
			}

			if (aiScore < 0 || aiScore > 100) {
				continue;
			}

			Candidate candidate = selectedCandidates.get(index);

			ranked.add(new RankedCandidate(candidate, aiScore));
		}

		if (ranked.isEmpty()) {
			return buildLocalResult(selectedCandidates);
		}

		Collections.sort(ranked, new Comparator<RankedCandidate>() {
			@Override
			public int compare(RankedCandidate a, RankedCandidate b) {

				int comparison = Integer.compare(b.aiScore, a.aiScore);

				if (comparison == 0) {
					return Double.compare(b.candidate.localScore, a.candidate.localScore);
				}

				return comparison;
			}
		});

		StringBuilder result = new StringBuilder();

		result.append("\n========== AUTOMATIC CRYPTANALYSIS ==========\n");

		result.append("Total generated candidates: ").append(candidates.size()).append("\n");

		result.append("Candidates sent to AI: ").append(selectedCandidates.size()).append("\n");

		result.append("Candidates evaluated by AI: ").append(ranked.size()).append("\n\n");

		int displayCount = Math.min(10, ranked.size());

		for (int i = 0; i < displayCount; i++) {

			RankedCandidate item = ranked.get(i);
			Candidate c = item.candidate;

			result.append("Rank: ").append(i + 1).append("\n");
			result.append("Algorithm: ").append(c.algorithm).append("\n");
			result.append("Possible Key: ").append(c.key).append("\n");
			result.append("Plaintext: ").append(c.plaintext).append("\n");

			result.append("AI Readability: ").append(item.aiScore).append("/100\n");

			result.append("Local Score: ").append(String.format("%.2f", c.localScore)).append("/100\n");

			result.append("---------------------------------------------\n");
		}

		RankedCandidate best = ranked.get(0);

		result.append("\n========== MOST LIKELY RESULT ==========\n");

		result.append("Algorithm: ").append(best.candidate.algorithm).append("\n");

		result.append("Possible Key: ").append(best.candidate.key).append("\n");

		result.append("Best Plaintext: ").append(best.candidate.plaintext).append("\n");

		result.append("Readability Score: ").append(best.aiScore).append("/100\n");

		result.append("\nNote: The result is an AI-based estimate, not a mathematical guarantee.");

		return result.toString();
	}

	private static String buildLocalResult(ArrayList<Candidate> selected) {

		if (selected.isEmpty()) {
			return "No valid candidates were generated.";
		}

		Collections.sort(selected, new Comparator<Candidate>() {
			@Override
			public int compare(Candidate a, Candidate b) {
				return Double.compare(b.localScore, a.localScore);
			}
		});

		Candidate best = selected.get(0);

		StringBuilder result = new StringBuilder();

		result.append("\n========== LOCAL CRYPTANALYSIS ==========\n");

		result.append("AI evaluation was unavailable.\n");
		result.append("Best candidate based on local analysis:\n\n");

		result.append("Algorithm: ").append(best.algorithm).append("\n");
		result.append("Possible Key: ").append(best.key).append("\n");
		result.append("Plaintext: ").append(best.plaintext).append("\n");

		result.append("Local Score: ").append(String.format("%.2f", best.localScore)).append("/100\n");

		result.append("\nThis result is not guaranteed to be correct.");

		return result.toString();
	}
}
