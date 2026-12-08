
package a;

public class HillCipher {

	public static int[] textToVector(String block) {

		if (block == null || block.length() != 3) {
			throw new IllegalArgumentException("Hill block must contain exactly 3 letters!");
		}

		int[] v = new int[3];
		for (int i = 0; i < 3; i++) {
			char ch = Character.toLowerCase(block.charAt(i));
			if (ch < 'a' || ch > 'z') {
				throw new IllegalArgumentException("Hill cipher accepts English letters only!");
			}

			v[i] = ch - 'a';
		}

		return v;
	}

	public static String vectorTotext(int[] vector) {
		if (vector == null || vector.length != 3) {
			throw new IllegalArgumentException("Invalid vector!");
		}
		StringBuilder text = new StringBuilder();
		for (int i = 0; i < 3; i++) {

			int value = ((vector[i] % 26) + 26) % 26;
			text.append((char) (value + 'a'));
		}
		return text.toString();
		
	}

	public static int[] multiply(int[][] A, int[] B) {

		if (A == null || A.length != 3 || B == null || B.length != 3) {
			throw new IllegalArgumentException("Invalid matrix or vector!");
		}

		int[] res = new int[3];
		for (int i = 0; i < 3; i++) {

			if (A[i] == null || A[i].length != 3) {
				throw new IllegalArgumentException("Hill key must be a 3x3 matrix!");
			}
			res[i] = 0;
			for (int j = 0; j < 3; j++) {
				res[i] += A[i][j] * B[j];
			}

			res[i] = ((res[i] % 26) + 26) % 26;
		}

		return res;
	}

	public static String encrypt(String text, int[][] key) {
		validateKey(key);
		if (text == null || text.trim().isEmpty()) {
			throw new IllegalArgumentException("Plaintext cannot be empty!");
		}

		text = text.toLowerCase();

		if (!text.matches("[a-z]+")) {
			throw new IllegalArgumentException("Hill cipher accepts English letters only!");
		}

		while (text.length() % 3 != 0) {
			text += "x";
		}

		StringBuilder result = new StringBuilder();

		for (int i = 0; i < text.length(); i += 3) {
			String block = text.substring(i, i + 3);
			int[] v = textToVector(block);
			int[] c = multiply(key, v);

			result.append(vectorTotext(c));
		}

		return result.toString().toUpperCase();
	}

	public static int det(int[][] m) {

		validateMatrix(m);

		int a = m[0][0];
		int b = m[0][1];
		int c = m[0][2];

		int d = m[1][0];
		int e = m[1][1];
		int f = m[1][2];

		int g = m[2][0];
		int h = m[2][1];
		int i = m[2][2];

		int determinant = a * (e * i - f * h) - b * (d * i - f * g) + c * (d * h - e * g);

		return ((determinant % 26) + 26) % 26;
	}

	public static int gcd(int a, int b) {

		if (b == 0) {
			return Math.abs(a);
		}

		return gcd(b, a % b);
	}

	public static int modInverse(int a) {

		a = ((a % 26) + 26) % 26;

		if (gcd(a, 26) != 1) {
			return -1;
		}

		for (int i = 1; i < 26; i++) {

			if ((a * i) % 26 == 1) {
				return i;
			}
		}

		return -1;
	}

	public static boolean isValidKey(int[][] key) {

		try {

			validateMatrix(key);

			int determinant = det(key);
			int inverse = modInverse(determinant);

			return inverse != -1;

		} catch (Exception e) {

			return false;
		}
	}

	private static void validateMatrix(int[][] matrix) {

		if (matrix == null || matrix.length != 3) {
			throw new IllegalArgumentException("Hill key must be a 3x3 matrix!");
		}

		for (int i = 0; i < 3; i++) {

			if (matrix[i] == null || matrix[i].length != 3) {
				throw new IllegalArgumentException("Hill key must be a 3x3 matrix!");
			}
		}
	}

	private static void validateKey(int[][] key) {

		if (!isValidKey(key)) {
			throw new IllegalArgumentException("Invalid Hill Key!");
		}
	}

	public static int[][] inverse(int[][] m) {

		validateMatrix(m);

		int determinant = det(m);
		int invDet = modInverse(determinant);

		if (invDet == -1) {
			return null;
		}

		int a = m[0][0];
		int b = m[0][1];
		int c = m[0][2];

		int d = m[1][0];
		int e = m[1][1];
		int f = m[1][2];

		int g = m[2][0];
		int h = m[2][1];
		int i = m[2][2];

		int[][] adj = new int[3][3];

		adj[0][0] = e * i - f * h;
		adj[0][1] = -(d * i - f * g);
		adj[0][2] = d * h - e * g;

		adj[1][0] = -(b * i - c * h);
		adj[1][1] = a * i - c * g;
		adj[1][2] = -(a * h - b * g);

		adj[2][0] = b * f - c * e;
		adj[2][1] = -(a * f - c * d);
		adj[2][2] = a * e - b * d;

		int[][] inv = new int[3][3];

		for (int row = 0; row < 3; row++) {

			for (int col = 0; col < 3; col++) {

				int value = adj[row][col] * invDet;

				inv[row][col] = ((value % 26) + 26) % 26;
			}
		}

		return inv;
	}

	public static String decrypt(String cipher, int[][] key) {

		validateKey(key);

		if (cipher == null || cipher.trim().isEmpty()) {
			throw new IllegalArgumentException("Ciphertext cannot be empty!");
		}

		cipher = cipher.toLowerCase();

		if (!cipher.matches("[a-z]+")) {
			throw new IllegalArgumentException("Hill ciphertext must contain English letters only!");
		}

		if (cipher.length() % 3 != 0) {
			throw new IllegalArgumentException("Hill ciphertext length must be divisible by 3!");
		}

		int[][] inv = inverse(key);

		if (inv == null) {
			throw new IllegalArgumentException("Invalid Hill Key!");
		}

		StringBuilder result = new StringBuilder();

		for (int i = 0; i < cipher.length(); i += 3) {

			String block = cipher.substring(i, i + 3);

			int[] v = textToVector(block);
			int[] p = multiply(inv, v);

			result.append(vectorTotext(p));
		}

		return result.toString();
	}
}
