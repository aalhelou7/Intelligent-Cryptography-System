
package a;

public class Vigenere {

	private static void validateKey(String key) {

		if (key == null || key.trim().isEmpty()) {
			throw new IllegalArgumentException("Vigenere key cannot be empty!");
		}

		if (!key.matches("[a-zA-Z]+")) {
			throw new IllegalArgumentException("Vigenere key must contain English letters only!");
		}
	}

	public static String encrypt(String text, String key) {

		if (text == null || text.trim().isEmpty()) {
			throw new IllegalArgumentException("Plaintext cannot be empty!");
		}

		validateKey(key);

		text = text.toUpperCase().replaceAll("[^A-Z]", "");
		key = key.toUpperCase();

		if (text.isEmpty()) {
			throw new IllegalArgumentException("Plaintext must contain English letters!");
		}

		StringBuilder result = new StringBuilder();

		for (int i = 0; i < text.length(); i++) {

			int p = text.charAt(i) - 'A';
			int k = key.charAt(i % key.length()) - 'A';

			result.append((char) ((p + k) % 26 + 'A'));
		}

		return result.toString();
	}

	public static String decrypt(String text, String key) {

		if (text == null || text.trim().isEmpty()) {
			throw new IllegalArgumentException("Ciphertext cannot be empty!");
		}

		validateKey(key);

		text = text.toUpperCase();
		key = key.toUpperCase();

		if (!text.matches("[A-Z]+")) {
			throw new IllegalArgumentException("Ciphertext must contain English letters only!");
		}

		StringBuilder result = new StringBuilder();

		for (int i = 0; i < text.length(); i++) {

			int c = text.charAt(i) - 'A';
			int k = key.charAt(i % key.length()) - 'A';

			result.append((char) ((c - k + 26) % 26 + 'A'));
		}

		return result.toString();
	}
}
