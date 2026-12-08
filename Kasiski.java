
package a;

import java.util.ArrayList;

public class Kasiski {

	public static String analyze(String ciphertext) {

		String text = ciphertext.toUpperCase().replaceAll("[^A-Z]", "");

		if (text.length() < 3) {
			return "Ciphertext is too short!";
		}

		ArrayList<String> sequences = new ArrayList<>();
		ArrayList<String> positions = new ArrayList<>();
		ArrayList<Integer> allDistances = new ArrayList<>();

		String result = "";

		result += "========== KASISKI EXAMINATION ==========\n";
		result += "\nRepeated Sequences:\n";

		for (int length = 3; length <= 5; length++) {

			for (int i = 0; i <= text.length() - length; i++) {

				String sequence = text.substring(i, i + length);

				int index = sequences.indexOf(sequence);

				if (index == -1) {

					int nextIndex = text.indexOf(sequence, i + 1);

					if (nextIndex != -1) {
						sequences.add(sequence);
						positions.add(String.valueOf(i));
					}

				} else {

					String oldPositions = positions.get(index);

					if (!oldPositions.contains("," + i)) {
						positions.set(index, oldPositions + "," + i);
					}
				}
			}
		}

		for (int i = 0; i < sequences.size(); i++) {

			String positionText = positions.get(i);
			String[] pos = positionText.split(",");

			if (pos.length > 1) {

				result += "\nSequence: " + sequences.get(i);
				result += "\nPositions: ";

				for (int j = 0; j < pos.length; j++) {
					result += (Integer.parseInt(pos[j]) + 1) + " ";
				}

				result += "\nDistances: ";

				for (int j = 0; j < pos.length; j++) {

					for (int k = j + 1; k < pos.length; k++) {

						int distance = Integer.parseInt(pos[k]) - Integer.parseInt(pos[j]);

						result += distance + " ";
						allDistances.add(distance);
					}
				}

				result += "\n";
			}
		}

		if (allDistances.isEmpty()) {
			return result + "\nNo repeated sequences found!";
		}

		int gcd = allDistances.get(0);

		for (int i = 1; i < allDistances.size(); i++) {
			gcd = GCD(gcd, allDistances.get(i));
		}

		result += "\nAll Distances: ";

		for (int i = 0; i < allDistances.size(); i++) {
			result += allDistances.get(i) + " ";
		}

		result += "\n\nGreatest Common Divisor (GCD): " + gcd;

		result += "\n\nPossible Key Lengths: ";

		boolean found = false;

		if (gcd > 1) {

			for (int i = 2; i <= gcd; i++) {

				if (gcd % i == 0) {
					result += i + " ";
					found = true;
				}
			}
		}

		if (!found) {
			result += "No possible key length found.";
		}

		result += "\n\nEstimated Key Length: " + gcd;

		return result;
	}

	public static int GCD(int a, int b) {

		if (b == 0) {
			return a;
		}

		return GCD(b, a % b);
	}
}
