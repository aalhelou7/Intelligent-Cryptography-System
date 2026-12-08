
package a;

public class Columnar {

	private static void validate(String text, String key) {

		if (text == null || text.isEmpty()) {
			throw new IllegalArgumentException("Message cannot be empty!");
		}

		if (key == null || key.trim().isEmpty()) {
			throw new IllegalArgumentException("Columnar key cannot be empty!");
		}

		if (!key.matches("[a-zA-Z]+")) {
			throw new IllegalArgumentException("Columnar key must contain English letters only!");
		}

		for (int i = 0; i < key.length(); i++) {

			char ch = Character.toUpperCase(key.charAt(i));

			for (int j = i + 1; j < key.length(); j++) {

				char ch2 = Character.toUpperCase(key.charAt(j));

				if (ch == ch2) {
					throw new IllegalArgumentException("Columnar key cannot contain repeated letters!");
				}
			}
		}
	}

	public static String Encrypt(String text, String key) {

		validate(text, key);

		text = text.toUpperCase().replace(" ", "");
		key = key.toUpperCase();

		int cols = key.length();
		int rows = (int) Math.ceil((double) text.length() / cols);

		char[][] matrix = new char[rows][cols];

		int index = 0;

		for (int i = 0; i < rows; i++) {

			for (int j = 0; j < cols; j++) {

				if (index < text.length()) {
					matrix[i][j] = text.charAt(index++);
				} else {
					matrix[i][j] = 'X';
				}
			}
		}

		StringBuilder result = new StringBuilder();

		for (char c = 'A'; c <= 'Z'; c++) {

			for (int j = 0; j < cols; j++) {

				if (key.charAt(j) == c) {

					for (int i = 0; i < rows; i++) {
						result.append(matrix[i][j]);
					}
				}
			}
		}

		return result.toString();
	}

	public static String Decrypt(String text, String key) {

		validate(text, key);

		text = text.toUpperCase();
		key = key.toUpperCase();

		int cols = key.length();

		if (text.length() % cols != 0) {
			throw new IllegalArgumentException("Invalid Columnar ciphertext length!");
		}

		int rows = text.length() / cols;

		char[][] matrix = new char[rows][cols];

		int index = 0;

		for (char c = 'A'; c <= 'Z'; c++) {

			for (int j = 0; j < cols; j++) {

				if (key.charAt(j) == c) {

					for (int i = 0; i < rows; i++) {

						matrix[i][j] = text.charAt(index++);
					}
				}
			}
		}

		StringBuilder result = new StringBuilder();

		for (int i = 0; i < rows; i++) {

			for (int j = 0; j < cols; j++) {
				result.append(matrix[i][j]);
			}
		}

		while (result.length() > 0 && result.charAt(result.length() - 1) == 'X') {

			result.deleteCharAt(result.length() - 1);
		}

		return result.toString();
	}
}
