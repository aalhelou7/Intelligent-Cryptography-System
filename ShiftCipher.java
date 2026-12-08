
package a;

public class ShiftCipher {

	public static String encrypt(String plaintext, int key) {
		if (plaintext == null || plaintext.isEmpty()) {
			throw new IllegalArgumentException("Plaintext cannot be empty!");
		}
		if (key < 1 || key > 25) {
	        throw new IllegalArgumentException("Invalid key! Key must be between 1 and 25.");
	    }
		StringBuilder ciphertext = new StringBuilder();
		key = ((key % 26) + 26) % 26;
		for (int i = 0; i < plaintext.length(); i++) {
			char ch = plaintext.charAt(i);

			if (ch >= 'A' && ch <= 'Z') {
				ch = (char) ((ch - 'A' + key) % 26 + 'A');
				} else if (ch >= 'a' && ch <= 'z') {
					ch = (char) ((ch - 'a' + key) % 26 + 'a');
					}
			ciphertext.append(ch);
		}
		return ciphertext.toString();
	}
	public static String decrypt(String ciphertext, int key) {
		if (ciphertext == null || ciphertext.isEmpty()) {
			throw new IllegalArgumentException("Ciphertext cannot be empty!");
			}
		if (key < 1 || key > 25) {
	        throw new IllegalArgumentException("Invalid key! Key must be between 1 and 25.");
	    }
		StringBuilder plaintext = new StringBuilder();
		key = ((key % 26) + 26) % 26;
		
		for (int i = 0; i < ciphertext.length(); i++) {
			char ch = ciphertext.charAt(i);
			if (ch >= 'A' && ch <= 'Z') {
				ch = (char) ((ch - 'A' - key + 26) % 26 + 'A');
				} else if (ch >= 'a' && ch <= 'z') {
					ch = (char) ((ch - 'a' - key + 26) % 26 + 'a');
			}
			plaintext.append(ch);
		}
		return plaintext.toString();
	}
}
