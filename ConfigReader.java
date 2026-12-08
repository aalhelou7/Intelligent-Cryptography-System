
package a;

import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashSet;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonParseException;

public class ConfigReader {

	public static class AlgorithmConfig {

		String name;
		JsonElement key;

		public AlgorithmConfig(String name, JsonElement key) {
			this.name = name;
			this.key = key;
		}

		public String getName() {
			return name;
		}

		public JsonElement getKey() {
			return key;
		}
	}

	public static ArrayList<AlgorithmConfig> readConfig(String fileName) throws IOException {

		if (fileName == null || fileName.trim().isEmpty()) {
			throw new IllegalArgumentException("Configuration file path cannot be empty!");
		}

		File file = new File(fileName);

		if (!file.exists() || !file.isFile()) {
			throw new IOException("Configuration file does not exist!");
		}

		if (!file.canRead()) {
			throw new IOException("Configuration file is not readable!");
		}

		ArrayList<AlgorithmConfig> algorithms = new ArrayList<>();

		try (FileReader reader = new FileReader(file)) {

			JsonElement element = JsonParser.parseReader(reader);

			if (element == null || !element.isJsonObject()) {
				throw new IllegalArgumentException("Invalid JSON root object!");
			}

			JsonObject object = element.getAsJsonObject();

			if (!object.has("algorithms") || !object.get("algorithms").isJsonArray()) {

				throw new IllegalArgumentException("Algorithms array not found!");
			}

			JsonArray array = object.getAsJsonArray("algorithms");

			if (array.size() == 0) {
				throw new IllegalArgumentException("Algorithm sequence cannot be empty!");
			}

			for (int i = 0; i < array.size(); i++) {

				if (!array.get(i).isJsonObject()) {
					throw new IllegalArgumentException("Invalid algorithm object at position " + (i + 1));
				}

				JsonObject algorithm = array.get(i).getAsJsonObject();

				if (!algorithm.has("name") || !algorithm.has("key")) {
					throw new IllegalArgumentException("Missing name or key at position " + (i + 1));
				}

				JsonElement nameElement = algorithm.get("name");
				JsonElement key = algorithm.get("key");

				if (!nameElement.isJsonPrimitive() || !nameElement.getAsJsonPrimitive().isString()) {

					throw new IllegalArgumentException("Algorithm name must be a string!");
				}

				if (key == null || key.isJsonNull()) {
					throw new IllegalArgumentException("Algorithm key cannot be null!");
				}

				String name = nameElement.getAsString().trim();

				if (name.isEmpty()) {
					throw new IllegalArgumentException("Algorithm name cannot be empty!");
				}

				validateAlgorithm(name, key);

				algorithms.add(new AlgorithmConfig(name, key));
			}

		} catch (JsonParseException e) {

			throw new IllegalArgumentException("Invalid JSON format: " + e.getMessage());

		} catch (SecurityException e) {

			throw new IOException("Permission denied while reading configuration file!");
		}

		return algorithms;
	}

	private static void validateAlgorithm(String name, JsonElement key) {

		switch (name) {

		case "Shift":

			if (!isInteger(key)) {
				throw new IllegalArgumentException("Shift key must be an integer!");
			}

			break;

		case "RailFence":

			if (!isInteger(key) || key.getAsInt() < 2) {
				throw new IllegalArgumentException("RailFence key must be an integer greater than or equal to 2!");
			}

			break;

		case "Vigenere":

		case "Columnar":

			if (!key.isJsonPrimitive() || !key.getAsJsonPrimitive().isString()) {

				throw new IllegalArgumentException(name + " key must be a string!");
			}

			String textKey = key.getAsString();

			if (!textKey.matches("[a-zA-Z]+")) {
				throw new IllegalArgumentException(name + " key must contain English letters only!");
			}

			if (name.equals("Columnar")) {

				for (int i = 0; i < textKey.length(); i++) {

					char ch = Character.toUpperCase(textKey.charAt(i));

					for (int j = i + 1; j < textKey.length(); j++) {

						char ch2 = Character.toUpperCase(textKey.charAt(j));

						if (ch == ch2) {
							throw new IllegalArgumentException("Columnar key cannot contain repeated letters!");
						}
					}
				}

			}

			break;

		case "Hill":

			if (!key.isJsonArray()) {
				throw new IllegalArgumentException("Hill key must be a 3x3 matrix!");
			}

			JsonArray rows = key.getAsJsonArray();

			if (rows.size() != 3) {
				throw new IllegalArgumentException("Hill key must contain exactly 3 rows!");
			}

			int[][] matrix = new int[3][3];

			for (int i = 0; i < 3; i++) {

				if (!rows.get(i).isJsonArray()) {
					throw new IllegalArgumentException("Invalid Hill matrix row!");
				}

				JsonArray columns = rows.get(i).getAsJsonArray();

				if (columns.size() != 3) {
					throw new IllegalArgumentException("Each Hill row must contain 3 values!");
				}

				for (int j = 0; j < 3; j++) {

					if (!isInteger(columns.get(j))) {
						throw new IllegalArgumentException("Hill matrix values must be integers!");
					}

					matrix[i][j] = columns.get(j).getAsInt();
				}
			}

			if (!HillCipher.isValidKey(matrix)) {
				throw new IllegalArgumentException("Hill key is not invertible modulo 26!");
			}

			break;

		default:

			throw new IllegalArgumentException("Unknown Algorithm: " + name);
		}
	}

	private static boolean isInteger(JsonElement element) {

		if (element == null || !element.isJsonPrimitive() || !element.getAsJsonPrimitive().isNumber()) {
			return false;
		}

		try {

			double value = element.getAsDouble();

			return Double.isFinite(value) && value == Math.floor(value) && value >= Integer.MIN_VALUE
					&& value <= Integer.MAX_VALUE;

		} catch (Exception e) {

			return false;
		}
	}
}
