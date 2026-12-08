
package a;

import java.util.*;
import java.nio.file.Files;
import java.nio.file.Path;


public class Main {

	static Scanner input = new Scanner(System.in);

	static class Candidate {
		String algorithm;
		String key;
		String plaintext;

		Candidate(String algorithm, String key, String plaintext) {
			this.algorithm = algorithm;
			this.key = key;
			this.plaintext = plaintext;
		}
	}

	public static void main(String[] args) {

		boolean running = true;

		while (running) {

			System.out.println("\n==============================================");
			System.out.println(" SECURE COMMUNICATION AND CRYPTANALYSIS SYSTEM");
			System.out.println("==============================================");

			System.out.println("1. Classical Encryption Algorithms");
			System.out.println("2. Multi-Layer Encryption and Decryption");
			System.out.println("3. File Handling and Key Management");
			System.out.println("4. One-Time Pad (OTP)");
			System.out.println("5. Kasiski Examination");
			System.out.println("6. AI-Assisted Cryptanalysis");
			System.out.println("7. Automatic Cryptanalysis and Algorithm Identification");
			System.out.println("8. Exit");

			System.out.print("\nSelect Option: ");

			int choice = readInt();

			try {
				switch (choice) {

				case 1:
					classicalMenu();
					break;

				case 2:
					multiLayerMenu();
					break;

				case 3:
					fileMenu();
					break;

				case 4:
					otpMenu();
					break;

				case 5:
					runKasiski();
					break;

				case 6:
					runAIAnalysis();
					break;

				case 7:
					runAutomaticCryptanalysis();
					break;

				case 8:
					running = false;
					System.out.println("Program terminated.");
					break;

				default:
					System.out.println("Invalid choice!");
				}

			} catch (Exception e) {
				System.out.println("\nOperation failed: " + e.getMessage());
			}
		}

		input.close();
	}

	public static int readInt() {

		while (true) {
			try {
				return Integer.parseInt(input.nextLine().trim());
			} catch (NumberFormatException e) {
				System.out.print("Enter a valid number: ");
			}
		}
	}

	public static String readText() {

		while (true) {

			System.out.println("\n1. Enter text from console");
			System.out.println("2. Read text from file");
			System.out.print("Choose input method: ");

			int choice = readInt();

			if (choice == 1) {

				System.out.println("Enter text (write END on a separate line when finished):");

				StringBuilder text = new StringBuilder();
				String line;

				while (true) {

					line = input.nextLine();

					if (line.equalsIgnoreCase("END")) {
						break;
					}

					if (text.length() > 0) {
						text.append(System.lineSeparator());
					}

					text.append(line);
				}

				return text.toString();
			}

			if (choice == 2) {
				return readFromFile();
			}

			System.out.println("Invalid choice!");
		}
	}

	public static String readFromFile() {
		return FileManagement.readFile(input);
	}

	public static void writeToFile(String text) {
		FileManagement.writeFile(input, text);
	}

	public static void displayAndSave(String text) {

		System.out.println("\n========== RESULT ==========");
		System.out.println(text);

		System.out.println("\n1. Display only");
		System.out.println("2. Save result to file");
		System.out.print("Choose: ");

		int choice = readInt();

		if (choice == 2) {
			writeToFile(text);
		} else if (choice != 1) {
			System.out.println("Invalid choice!");
		}
	}

	public static String readKeyFromFile() {
		return FileManagement.readFile(input).trim();
	}

	public static String getKey() {

		System.out.println("\n1. Enter key manually");
		System.out.println("2. Read key from file");
		System.out.print("Choose: ");

		int choice = readInt();

		if (choice == 1) {
			System.out.print("Enter key: ");
			return input.nextLine().trim();
		}

		if (choice == 2) {
			return readKeyFromFile();
		}

		throw new IllegalArgumentException("Invalid key input method!");
	}

	public static void saveKey(String key) {

		System.out.println("\n1. Do not save key");
		System.out.println("2. Save key in separate file");
		System.out.print("Choose: ");

		int choice = readInt();

		if (choice == 2) {
			writeToFile(key);
		}
	}

	public static void classicalMenu() {

		System.out.println("\n========== CLASSICAL CIPHERS ==========");
		System.out.println("1. Shift Cipher");
		System.out.println("2. Hill Cipher");
		System.out.println("3. Vigenere Cipher");
		System.out.println("4. Rail Fence Cipher");
		System.out.println("5. Columnar Transposition Cipher");
		System.out.println("6. Back");

		System.out.print("Select Algorithm: ");
		int algorithm = readInt();

		if (algorithm == 6) {
			return;
		}

		System.out.println("\n1. Encrypt");
		System.out.println("2. Decrypt");
		System.out.print("Select Operation: ");

		int operation = readInt();

		if (operation != 1 && operation != 2) {
			System.out.println("Invalid operation!");
			return;
		}

		String text = readText();

		if (text.trim().isEmpty()) {
			System.out.println("Text cannot be empty!");
			return;
		}

		String result = "";

		switch (algorithm) {

		case 1: {

			String keyText = getKey();

			if (!keyText.matches("-?\\d+")) {
				System.out.println("Shift key must be an integer!");
				return;
			}

			int key = Integer.parseInt(keyText);

			result = operation == 1 ? ShiftCipher.encrypt(text, key) : ShiftCipher.decrypt(text, key);

			if (operation == 1) {
				saveKey(String.valueOf(key));
			}

			break;
		}

		case 2: {

			int[][] key = new int[3][3];

			System.out.println("Enter Hill Key Matrix (3x3):");

			if (operation == 2) {

				String keyText = getKey();
				String[] values = keyText.trim().split("\\s+");

				if (values.length != 9) {
					System.out.println("Hill key must contain 9 numbers!");
					return;
				}

				int index = 0;

				for (int i = 0; i < 3; i++) {
					for (int j = 0; j < 3; j++) {
						key[i][j] = Integer.parseInt(values[index++]);
					}
				}

			} else {

				for (int i = 0; i < 3; i++) {
					for (int j = 0; j < 3; j++) {
						System.out.print("[" + i + "][" + j + "]: ");
						key[i][j] = readInt();
					}
				}
			}

			if (!HillCipher.isValidKey(key)) {
				System.out.println("Invalid Hill Key!");
				return;
			}

			String keyText = key[0][0] + " " + key[0][1] + " " + key[0][2] + " " + key[1][0] + " " + key[1][1] + " "
					+ key[1][2] + " " + key[2][0] + " " + key[2][1] + " " + key[2][2];

			if (operation == 1) {

				result = HillCipher.encrypt(text, key);
				saveKey(keyText);

			} else {

				String clean = text.replaceAll("[^a-zA-Z]", "");

				if (clean.length() % 3 != 0) {
					System.out.println("Hill ciphertext length must be divisible by 3!");
					return;
				}

				result = HillCipher.decrypt(clean, key);
			}

			break;
		}

		case 3: {

			String key = getKey();

			if (!key.matches("[a-zA-Z]+")) {
				System.out.println("Invalid Vigenere key!");
				return;
			}

			result = operation == 1 ? Vigenere.encrypt(text, key)
					: Vigenere.decrypt(text.toUpperCase().replaceAll("[^A-Z]", ""), key.toUpperCase());

			if (operation == 1) {
				saveKey(key);
			}

			break;
		}

		case 4: {

			String keyText = getKey();

			if (!keyText.matches("\\d+")) {
				System.out.println("Rails must be an integer!");
				return;
			}

			int rails = Integer.parseInt(keyText);

			if (rails < 2 || rails > text.length()) {
				System.out.println("Invalid number of rails!");
				return;
			}

			result = operation == 1 ? RailFence.Encrypt(text, rails) : RailFence.Decrypt(text, rails);

			if (operation == 1) {
				saveKey(String.valueOf(rails));
			}

			break;
		}

		case 5: {

			String key = getKey();

			if (!key.matches("[a-zA-Z]+")) {
				System.out.println("Invalid Columnar key!");
				return;
			}

			result = operation == 1 ? Columnar.Encrypt(text, key) : Columnar.Decrypt(text, key);

			if (operation == 1) {
				saveKey(key);
			}

			break;
		}

		default:
			System.out.println("Invalid algorithm!");
			return;
		}

		displayAndSave(result);
	}

	public static void multiLayerMenu() {

		System.out.println("\n========== MULTI-LAYER ENCRYPTION ==========");
		System.out.println("1. Encrypt");
		System.out.println("2. Decrypt");
		System.out.println("3. Back");

		System.out.print("Select Option: ");
		int choice = readInt();

		if (choice == 3) {
			return;
		}

		if (choice != 1 && choice != 2) {
			System.out.println("Invalid choice!");
			return;
		}

		String text = readText();

		if (text.trim().isEmpty()) {
			System.out.println("Text cannot be empty!");
			return;
		}

		try {

			String result;

			if (choice == 1) {
				result = MultiLayer.encrypt(text);
			} else {
				result = MultiLayer.decrypt(text);
			}

			displayAndSave(result);

		} catch (Exception e) {
			System.out.println("Multi-layer error: " + e.getMessage());
		}
	}

	public static void fileMenu() {

		boolean back = false;

		while (!back) {

			System.out.println("\n========== FILE HANDLING ==========");
			System.out.println("1. Read Plaintext File");
			System.out.println("2. Read Ciphertext File");
			System.out.println("3. Save Plaintext File");
			System.out.println("4. Save Ciphertext File");
			System.out.println("5. Save Encryption Key");
			System.out.println("6. Read Encryption Key");
			System.out.println("7. Back");

			System.out.print("Select Option: ");
			int choice = readInt();

			switch (choice) {

			case 1:
			case 2: {
				String text = readFromFile();
				System.out.println("\nFile Content:");
				System.out.println(text);
				break;
			}

			case 3:
			case 4: {
				System.out.print("Enter text to save: ");
				String text = input.nextLine();

				if (text.trim().isEmpty()) {
					System.out.println("Text cannot be empty!");
					break;
				}

				writeToFile(text);
				break;
			}

			case 5: {
				System.out.print("Enter encryption key: ");
				String key = input.nextLine();

				if (key.trim().isEmpty()) {
					System.out.println("Key cannot be empty!");
					break;
				}

				writeToFile(key);
				break;
			}

			case 6: {
				String key = readKeyFromFile();
				System.out.println("Key: " + key);
				break;
			}

			case 7:
				back = true;
				break;

			default:
				System.out.println("Invalid choice!");
			}
		}
	}

	public static void otpMenu() {

		System.out.println("\n========== ONE-TIME PAD ==========");
		System.out.println("1. Generate Key and Encrypt");
		System.out.println("2. Decrypt Using Key File");
		System.out.println("3. Demonstrate Incorrect Key");
		System.out.println("4. Back");
		System.out.print("Select Option: ");

		int choice = readInt();

		try {

			if (choice == 1) {

				String text = readText();

				if (text.isEmpty()) {
					System.out.println("Text cannot be empty!");
					return;
				}

				byte[] key = OTP.generateKey(text.getBytes(java.nio.charset.StandardCharsets.UTF_8).length, input);

				System.out.println("\nGenerated Key:");
				System.out.println(OTP.bytesToHex(key));

				System.out.println("\nSave OTP key in a separate file:");
				OTP.saveKey(key, input);

				String cipher = OTP.encrypt(text, key, input);

				System.out.println("\nCiphertext:");
				System.out.println(cipher);

				displayAndSave(cipher);

			} else if (choice == 2) {

				System.out.println("Enter ciphertext file path:");
				String cipher = FileManagement.readFile(input).trim();

				System.out.println("Enter OTP key file path:");
				byte[] key = OTP.readKey(input);

				String plain = OTP.decrypt(cipher, key);

				System.out.println("\nDecrypted Plaintext:");
				System.out.println(plain);

				displayAndSave(plain);

			} else if (choice == 3) {

				System.out.println("Enter ciphertext file path:");
				String cipher = FileManagement.readFile(input).trim();

				System.out.println("Enter OTP key file path:");
				byte[] key = OTP.readKey(input);

				if (key.length == 0) {
					System.out.println("Invalid key!");
					return;
				}

				byte[] wrongKey = key.clone();

				for (int i = 0; i < wrongKey.length; i++) {
					wrongKey[i] = (byte) (wrongKey[i] ^ 0xFF);
				}

				String plain = OTP.decrypt(cipher, wrongKey);

				System.out.println("Decrypted with wrong key: " + plain);

				System.out.println("\nResult using incorrect key:");
				System.out.println(plain);

			} else if (choice == 4) {

				return;

			} else {

				System.out.println("Invalid choice!");
			}

		} catch (Exception e) {

			System.out.println("OTP error: " + e.getMessage());
		}
	}

	public static void runKasiski() {

		System.out.println("\n========== KASISKI EXAMINATION ==========");

		String ciphertext = readText();

		if (ciphertext.trim().isEmpty()) {
			System.out.println("Ciphertext cannot be empty!");
			return;
		}

		String result = Kasiski.analyze(ciphertext);

		displayAndSave(result);
	}

	public static ArrayList<Candidate> generateCandidates(String ciphertext) {

		ArrayList<Candidate> candidates = new ArrayList<>();

		String clean = ciphertext.toUpperCase().replaceAll("[^A-Z]", "");

		if (clean.isEmpty()) {
			return candidates;
		}

		for (int key = 1; key <= 25; key++) {

			try {
				String plain = ShiftCipher.decrypt(ciphertext, key);

				candidates.add(new Candidate("Shift Cipher", String.valueOf(key), plain));

			} catch (Exception e) {
			}
		}

		for (int key = 2; key <= Math.min(10, clean.length() - 1); key++) {

			try {
				String plain = RailFence.Decrypt(ciphertext, key);

				candidates.add(new Candidate("Rail Fence", String.valueOf(key), plain));

			} catch (Exception e) {
			}
		}

		String[] vigenereKeys = { "E", "T", "A", "O", "KEY", "ABC", "THE", "HELLO", "SECRET" };

		for (String key : vigenereKeys) {

			try {
				String plain = Vigenere.decrypt(clean, key);

				candidates.add(new Candidate("Vigenere", key, plain));

			} catch (Exception e) {
			}
		}

		String[] columnarKeys = { "AB", "ABC", "ABCD", "ABCDE", "CAB", "ZEBRA" };

		for (String key : columnarKeys) {

			try {
				String plain = Columnar.Decrypt(clean, key);

				candidates.add(new Candidate("Columnar Transposition", key, plain));

			} catch (Exception e) {
			}
		}

		int[][][] hillKeys = { { { 6, 24, 1 }, { 13, 16, 10 }, { 20, 17, 15 } },
				{ { 1, 0, 0 }, { 0, 1, 0 }, { 0, 0, 1 } }, { { 3, 3, 2 }, { 2, 5, 1 }, { 1, 2, 3 } } };

		if (clean.length() % 3 == 0) {

			for (int[][] key : hillKeys) {

				try {

					if (HillCipher.isValidKey(key)) {

						String plain = HillCipher.decrypt(clean, key);

						String keyText = key[0][0] + " " + key[0][1] + " " + key[0][2] + " " + key[1][0] + " "
								+ key[1][1] + " " + key[1][2] + " " + key[2][0] + " " + key[2][1] + " " + key[2][2];

						candidates.add(new Candidate("Hill Cipher", keyText, plain));
					}

				} catch (Exception e) {
				}
			}
		}

		return candidates;
	}

	public static void runAIAnalysis() {

		System.out.println("\n========== AI-ASSISTED CRYPTANALYSIS ==========");

		String ciphertext = readText();

		if (ciphertext.trim().isEmpty()) {
			System.out.println("Ciphertext cannot be empty!");
			return;
		}

		try {

			ArrayList<Candidate> candidates = generateCandidates(ciphertext);

			if (candidates.isEmpty()) {
				System.out.println("No candidates generated!");
				return;
			}

			ArrayList<String> plaintexts = new ArrayList<>();

			for (Candidate c : candidates) {
				plaintexts.add(c.plaintext);
			}

			String result = API.analyze(plaintexts);

			displayAndSave(result);

		} catch (Exception e) {
			System.out.println("AI analysis failed: " + e.getMessage());
		}
	}

	public static void runAutomaticCryptanalysis() {

		System.out.println("\n========== AUTOMATIC CRYPTANALYSIS ==========");

		String ciphertext = readText();

		if (ciphertext.trim().isEmpty()) {
			System.out.println("Ciphertext cannot be empty!");
			return;
		}

		try {

			String result = AutomaticCryptanalysis.analyze(ciphertext);

			displayAndSave(result);

		} catch (Exception e) {

			System.out.println("Automatic cryptanalysis failed: " + e.getMessage());

		}
	}

}
