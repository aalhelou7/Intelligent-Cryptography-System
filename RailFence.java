
package a;

public class RailFence {

	private static void validate(String text, int rails) {

		if (text == null || text.isEmpty()) {
			throw new IllegalArgumentException("Message cannot be empty!");
		}

		if (rails < 2) {
			throw new IllegalArgumentException("Number of rails must be at least 2!");
		}

		if (rails > text.length()) {
			throw new IllegalArgumentException("Number of rails cannot exceed message length!");
		}
	}

	public static String Encrypt(String text, int rails) {

		validate(text, rails);

		char[][] arr = new char[rails][text.length()];

		boolean down = true;
		int row = 0;

		for (int col = 0; col < text.length(); col++) {

			arr[row][col] = text.charAt(col);

			if (row == 0) {
				down = true;
			} else if (row == rails - 1) {
				down = false;
			}

			row += down ? 1 : -1;
		}

		StringBuilder result = new StringBuilder();

		for (int i = 0; i < rails; i++) {

			for (int j = 0; j < text.length(); j++) {

				if (arr[i][j] != '\0') {
					result.append(arr[i][j]);
				}
			}
		}

		return result.toString();
	}

	public static String Decrypt(String cipher, int rails) {

		validate(cipher, rails);

		char[][] arr = new char[rails][cipher.length()];

		boolean down = true;
		int row = 0;

		for (int col = 0; col < cipher.length(); col++) {

			arr[row][col] = '*';

			if (row == 0) {
				down = true;
			} else if (row == rails - 1) {
				down = false;
			}

			row += down ? 1 : -1;
		}

				int index = 0;

		for (int i = 0; i < rails; i++) {

			for (int j = 0; j < cipher.length(); j++) {

				if (arr[i][j] == '*') {
					arr[i][j] = cipher.charAt(index++);
				}
			}
		}

				StringBuilder result = new StringBuilder();

		row = 0;
		down = true;

		for (int col = 0; col < cipher.length(); col++) {

			result.append(arr[row][col]);

			if (row == 0) {
				down = true;
			} else if (row == rails - 1) {
				down = false;
			}

			row += down ? 1 : -1;
		}

		return result.toString();
	}
}
