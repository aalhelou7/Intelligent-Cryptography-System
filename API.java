
package a;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class API {

	private static final String BASE_URL = "https://generativelanguage.googleapis.com/v1beta/models/";
	private static final String GEMINI = "gemini-2.5-flash";
	private static final String KEY = "";

	public static class ScoreResult {

		private int number;
		private int score;

		public ScoreResult(int number, int score) {
			this.number = number;
			this.score = score;
		}

		public int getNumber() {
			return number;
		}

		public int getScore() {
			return score;
		}
	}

	
	public static ArrayList<ScoreResult> evaluate(ArrayList<String> plaintexts) throws Exception {

		ArrayList<ScoreResult> results = new ArrayList<>();

		if (plaintexts == null || plaintexts.isEmpty()) {
			throw new IllegalArgumentException("No candidates found!");
		}

		if (KEY == null || KEY.trim().isEmpty()) {
			throw new IllegalStateException("Gemini API key is missing. Set GEMINI_API_KEY first.");
		}

		StringBuilder prompt = new StringBuilder();

		prompt.append("You are evaluating possible decrypted English messages.\n");

		prompt.append("Evaluate each candidate based on English readability, " + "grammar, and meaningful language.\n");

		prompt.append("Give every candidate an integer score from 0 to 100.\n");

		prompt.append("100 means highly readable natural English.\n");

		prompt.append("0 means completely unreadable text.\n");

		prompt.append("Do not assume that every candidate is English.\n");

		prompt.append("Return ONLY one line for every candidate in this exact format:\n");

		prompt.append("1:95\n");
		prompt.append("2:10\n");

		prompt.append("Do not change candidate numbers. Do not omit candidates.\n\n");

		for (int i = 0; i < plaintexts.size(); i++) {

			String plain = plaintexts.get(i);

			if (plain == null) {
				plain = "";
			}

			prompt.append(i + 1).append(": ").append(plain.replace("\n", " ")).append("\n");
		}

		String body = "{\"contents\":[{\"parts\":[{\"text\":" + quoted(prompt.toString()) + "}]}]}";

		HttpClient client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(20)).build();

		HttpRequest request = HttpRequest.newBuilder().uri(URI.create(BASE_URL + GEMINI + ":generateContent"))
				.timeout(Duration.ofSeconds(60)).header("Content-Type", "application/json")
				.header("x-goog-api-key", KEY).POST(HttpRequest.BodyPublishers.ofString(body)).build();

		HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

		if (response.statusCode() != 200) {
			throw new RuntimeException("Gemini Error: " + response.statusCode() + "\n" + response.body());
		}

		String reply = extractText(response.body());

		if (reply.isEmpty()) {
			throw new RuntimeException("Gemini returned an empty response.");
		}

		
		int[] scores = new int[plaintexts.size() + 1];
		boolean[] received = new boolean[plaintexts.size() + 1];

		Pattern pattern = Pattern.compile(
		        "(?m)^\\s*(\\d+)\\s*:\\s*(\\d{1,3})\\s*$"
		);

		Matcher matcher = pattern.matcher(reply);

		int count = 0;

		while (matcher.find()) {

		    try {

		        int number = Integer.parseInt(matcher.group(1));
		        int score = Integer.parseInt(matcher.group(2));

		        if (number >= 1 && number <= plaintexts.size()) {

		            if (!received[number]) {
		                count++;
		            }

		            score = Math.max(0, Math.min(100, score));

		            scores[number] = score;
		            received[number] = true;
		        }

		    } catch (NumberFormatException e) {
		    }
		}

		if (count != plaintexts.size()) {

		    throw new RuntimeException(
		            "Gemini returned incomplete scores. Received "
		            + count + " out of " + plaintexts.size()
		            + " candidates.\nResponse:\n" + reply
		    );
		}

		for (int i = 1; i <= plaintexts.size(); i++) {
		    results.add(new ScoreResult(i, scores[i]));
		}

		return results;
	}


	public static String analyze(ArrayList<String> plaintexts) throws Exception {

		ArrayList<ScoreResult> scores = evaluate(plaintexts);

		sortScores(scores);

		StringBuilder result = new StringBuilder();

		result.append("========== AI ANALYSIS RESULTS ==========\n\n");

		for (ScoreResult score : scores) {

			int index = score.getNumber() - 1;

			result.append("Rank: ").append(scores.indexOf(score) + 1).append("\n");

			result.append("Candidate: ").append(score.getNumber()).append("\n");

			result.append("Plaintext: ").append(plaintexts.get(index)).append("\n");

			result.append("Readability: ").append(score.getScore()).append("/100\n");

			result.append("----------------------------------\n");
		}

		if (!scores.isEmpty()) {

			ScoreResult best = scores.get(0);

			result.append("\n========== BEST CANDIDATE ==========\n");

			result.append("Plaintext: ").append(plaintexts.get(best.getNumber() - 1)).append("\n");

			result.append("Readability: ").append(best.getScore()).append("/100\n");
		}

		return result.toString();
	}

	private static void sortScores(ArrayList<ScoreResult> scores) {

		for (int i = 0; i < scores.size() - 1; i++) {

			for (int j = i + 1; j < scores.size(); j++) {

				if (scores.get(j).getScore() > scores.get(i).getScore()) {

					ScoreResult temp = scores.get(i);

					scores.set(i, scores.get(j));
					scores.set(j, temp);
				}
			}
		}
	}

	
	private static String quoted(String text) {

		StringBuilder result = new StringBuilder("\"");

		for (int i = 0; i < text.length(); i++) {

			char c = text.charAt(i);

			switch (c) {

			case '"':
				result.append("\\\"");
				break;

			case '\\':
				result.append("\\\\");
				break;

			case '\n':
				result.append("\\n");
				break;

			case '\r':
				result.append("\\r");
				break;

			case '\t':
				result.append("\\t");
				break;

			default:

				if (c < 32) {
					result.append(String.format("\\u%04x", (int) c));
				} else {
					result.append(c);
				}
			}
		}

		result.append("\"");

		return result.toString();
	}

	
	private static String extractText(String json) {

		String marker = "\"text\":";

		int index = json.lastIndexOf(marker);

		if (index == -1) {
			return "";
		}

		int start = index + marker.length();

		while (start < json.length() && Character.isWhitespace(json.charAt(start))) {
			start++;
		}

		if (start >= json.length() || json.charAt(start) != '"') {
			return "";
		}

		StringBuilder result = new StringBuilder();

		for (int i = start + 1; i < json.length(); i++) {

			char c = json.charAt(i);

			if (c == '"') {
				break;
			}

			if (c == '\\' && i + 1 < json.length()) {

				char next = json.charAt(++i);

				switch (next) {

				case 'n':
					result.append('\n');
					break;

				case 'r':
					result.append('\r');
					break;

				case 't':
					result.append('\t');
					break;

				case '"':
					result.append('"');
					break;

				case '\\':
					result.append('\\');
					break;

				case 'u':

					if (i + 4 < json.length()) {

						String hex = json.substring(i + 1, i + 5);

						try {
							result.append((char) Integer.parseInt(hex, 16));
							i += 4;
						} catch (NumberFormatException e) {
							return "";
						}
					}

					break;

				default:
					result.append(next);
				}

			} else {
				result.append(c);
			}
		}

		return result.toString().trim();
	}
}
