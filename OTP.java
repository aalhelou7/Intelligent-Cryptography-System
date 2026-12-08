
package a;

import java.security.SecureRandom;
import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStreamWriter;
import java.util.Scanner;

public class OTP {

	private static File usedKeysPath = null;

	private static File getUsedKeysPath(Scanner read) {

		if (usedKeysPath == null) {

			while (true) {

				System.out.print("Enter used OTP keys log file path: ");
				String fileName = read.nextLine().trim();

				if (fileName.isEmpty()) {
					System.out.println("File path cannot be empty!");
					continue;
				}

				try {

					usedKeysPath = new File(fileName);

					if (usedKeysPath.exists() && !usedKeysPath.isFile()) {
						System.out.println("Path is not a file!");
						usedKeysPath = null;
						continue;
					}

					if (usedKeysPath.exists() && !usedKeysPath.canRead()) {
						System.out.println("File is not readable!");
						usedKeysPath = null;
						continue;
					}

					return usedKeysPath;

				} catch (Exception e) {

					System.out.println("Invalid file path!");
					usedKeysPath = null;
				}
			}
		}

		return usedKeysPath;
	}

	private static String readUsedKeys(Scanner read) throws Exception {

		File file = getUsedKeysPath(read);

		if (!file.exists()) {
			return "";
		}

		StringBuilder text = new StringBuilder();

		try (Scanner sc = new Scanner(file)) {

			while (sc.hasNextLine()) {
				text.append(sc.nextLine()).append(System.lineSeparator());
			}
		}

		return text.toString();
	}

	public static byte[] generateKey(int length, Scanner read) throws Exception {

		if (length <= 0) {
			throw new IllegalArgumentException("Key length must be greater than zero!");
		}

		SecureRandom random = new SecureRandom();

		byte[] key = new byte[length];

		do {

			for (int i = 0; i < key.length; i++) {

				int value = random.nextInt(256);
				key[i] = (byte) value;
			}

		} while (isKeyUsed(key, read));

		return key;
	}

	public static boolean isKeyUsed(byte[] key, Scanner read) {

		if (key == null || key.length == 0) {
			throw new IllegalArgumentException("Invalid OTP key!");
		}

		try {

			String text = readUsedKeys(read);
			String encodedKey = bytesToHex(key);

			String[] lines = text.split("\\R");

			for (String line : lines) {

				if (line.trim().equalsIgnoreCase(encodedKey)) {
					return true;
				}
			}

			return false;

		} catch (Exception e) {

			throw new IllegalArgumentException("Cannot check used OTP keys: " + e.getMessage());
		}
	}

	public static void saveUsedKey(byte[] key, Scanner read) {

		if (key == null || key.length == 0) {
			throw new IllegalArgumentException("Invalid OTP key!");
		}

		try {

			File file = getUsedKeysPath(read);

			String encodedKey = bytesToHex(key);

			String existing = "";

			if (file.exists()) {
				existing = readUsedKeys(read);
			}

			if (isKeyUsed(key, read)) {
				throw new IllegalArgumentException("This OTP key was already used!");
			}

			String separator = "";

			if (!existing.isEmpty() && !existing.endsWith("\n") && !existing.endsWith("\r")) {

				separator = System.lineSeparator();
			}

			String line = separator + encodedKey + System.lineSeparator();

			try (OutputStreamWriter writer = new OutputStreamWriter(new FileOutputStream(file, true))) {

				writer.write(line);
			}

		} catch (Exception e) {

			throw new IllegalArgumentException("Cannot save used OTP key: " + e.getMessage());
		}
	}

	public static void saveKey(byte[] key, Scanner read) {

		if (key == null || key.length == 0) {
			throw new IllegalArgumentException("Invalid OTP key!");
		}

		FileManagement.writeFile(read, bytesToHex(key));
	}

	public static byte[] readKey(Scanner read) {

		String key = FileManagement.readFile(read).trim();

		if (key.isEmpty()) {
			throw new IllegalArgumentException("OTP key file is empty!");
		}

		return hexToBytes(key);
	}

	public static String encrypt(String text, byte[] key, Scanner read) throws Exception {

		if (text == null || text.isEmpty()) {
			throw new IllegalArgumentException("Message cannot be empty!");
		}

		if (key == null || key.length == 0) {
			throw new IllegalArgumentException("OTP key cannot be empty!");
		}

		byte[] message = text.getBytes();

		if (message.length != key.length) {
			throw new IllegalArgumentException("Key length must equal message byte length!");
		}

		if (isKeyUsed(key, read)) {
			throw new IllegalArgumentException("This OTP key was already used!");
		}

		byte[] cipher = new byte[message.length];

		for (int i = 0; i < message.length; i++) {
			cipher[i] = (byte) (message[i] ^ key[i]);
		}

		saveUsedKey(key, read);

		return bytesToHex(cipher);
	}

	public static String decrypt(String cipherText, byte[] key) {

		if (cipherText == null || cipherText.trim().isEmpty()) {
			throw new IllegalArgumentException("Ciphertext cannot be empty!");
		}

		if (key == null || key.length == 0) {
			throw new IllegalArgumentException("OTP key cannot be empty!");
		}

		byte[] cipher = hexToBytes(cipherText.trim());

		if (cipher.length != key.length) {
			throw new IllegalArgumentException("Invalid key length!");
		}

		byte[] plain = new byte[cipher.length];

		for (int i = 0; i < cipher.length; i++) {
			plain[i] = (byte) (cipher[i] ^ key[i]);
		}

		return new String(plain);
	}

	public static String bytesToHex(byte[] data) {

		if (data == null) {
			throw new IllegalArgumentException("Data cannot be null!");
		}

		StringBuilder result = new StringBuilder();

		for (byte b : data) {
			result.append(String.format("%02X", b & 0xff));
		}

		return result.toString();
	}

	public static byte[] hexToBytes(String text) {

		if (text == null || text.isEmpty()) {
			throw new IllegalArgumentException("Hexadecimal text is empty!");
		}

		text = text.trim();

		if (text.length() % 2 != 0) {
			throw new IllegalArgumentException("Invalid hexadecimal length!");
		}

		if (!text.matches("[0-9a-fA-F]+")) {
			throw new IllegalArgumentException("Invalid hexadecimal characters!");
		}

		byte[] result = new byte[text.length() / 2];

		for (int i = 0; i < text.length(); i += 2) {

			result[i / 2] = (byte) Integer.parseInt(text.substring(i, i + 2), 16);
		}

		return result;
	}
}
