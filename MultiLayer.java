
package a;

import java.io.IOException;
import java.util.ArrayList;

public class MultiLayer {

	public static String encrypt(String text) throws IOException {

		if (text == null || text.trim().isEmpty()) {
			throw new IllegalArgumentException("Plaintext cannot be empty!");
		}

		ArrayList<ConfigReader.AlgorithmConfig> list = ConfigReader.readConfig("encryption_decryption_config.json");

		for (int i = 0; i < list.size(); i++) {

			ConfigReader.AlgorithmConfig a = list.get(i);

			String name = a.getName();
			String result;

			switch (name) {

			case "Shift": {

				int key = a.getKey().getAsInt();

				result = ShiftCipher.encrypt(text, key);
				break;
			}

			case "RailFence": {

				int rails = a.getKey().getAsInt();

				if (rails > text.length()) {
					throw new IllegalArgumentException("RailFence key cannot be greater than message length!");
				}

				result = RailFence.Encrypt(text, rails);
				break;
			}

			case "Vigenere": {

				String key = a.getKey().getAsString();

				result = Vigenere.encrypt(text, key);
				break;
			}

			case "Hill": {

				int[][] key = getHillKey(a);

				if (!HillCipher.isValidKey(key)) {
					throw new IllegalArgumentException("Invalid Hill Key!");
				}

				result = HillCipher.encrypt(text, key);
				break;
			}

			case "Columnar": {

				String key = a.getKey().getAsString();

				result = Columnar.Encrypt(text, key);
				break;
			}

			default:

				throw new IllegalArgumentException("Unknown Algorithm: " + name);
			}

			text = result;
		}

		return text;
	}

	public static String decrypt(String text) throws IOException {

		if (text == null || text.trim().isEmpty()) {
			throw new IllegalArgumentException("Ciphertext cannot be empty!");
		}

		ArrayList<ConfigReader.AlgorithmConfig> list = ConfigReader.readConfig("encryption_decryption_config.json");

		for (int i = list.size() - 1; i >= 0; i--) {

			ConfigReader.AlgorithmConfig a = list.get(i);

			String name = a.getName();
			String result;

			switch (name) {

			case "Shift": {

				int key = a.getKey().getAsInt();

				result = ShiftCipher.decrypt(text, key);
				break;
			}

			case "RailFence": {

				int rails = a.getKey().getAsInt();

				if (rails > text.length()) {
					throw new IllegalArgumentException("RailFence key cannot be greater than ciphertext length!");
				}

				result = RailFence.Decrypt(text, rails);
				break;
			}

			case "Vigenere": {

				String key = a.getKey().getAsString();

				result = Vigenere.decrypt(text, key);
				break;
			}

			case "Hill": {

				int[][] key = getHillKey(a);

				if (!HillCipher.isValidKey(key)) {
					throw new IllegalArgumentException("Invalid Hill Key!");
				}

				result = HillCipher.decrypt(text, key);
				break;
			}

			case "Columnar": {

				String key = a.getKey().getAsString();

				result = Columnar.Decrypt(text, key);
				break;
			}

			default:

				throw new IllegalArgumentException("Unknown Algorithm: " + name);
			}

			text = result;
		}

		return text;
	}

	private static int[][] getHillKey(ConfigReader.AlgorithmConfig algorithm) {

		int[][] key = new int[3][3];

		for (int r = 0; r < 3; r++) {

			for (int c = 0; c < 3; c++) {

				key[r][c] = algorithm.getKey().getAsJsonArray().get(r).getAsJsonArray().get(c).getAsInt();
			}
		}

		return key;
	}
}
