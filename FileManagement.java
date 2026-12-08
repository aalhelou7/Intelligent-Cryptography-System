
package a;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.PrintWriter;
import java.util.Scanner;

public class FileManagement {

	public static String readFile(Scanner read) {

		while (true) {

			System.out.print("Enter file path: ");
			String fileName = read.nextLine().trim();

			if (fileName.isEmpty()) {
				System.out.println("Error: File path cannot be empty!");
				continue;
			}

			try {

				File file = new File(fileName);

				if (!file.exists()) {
					System.out.println("Error: File does not exist!");
					continue;
				}

				if (!file.isFile()) {
					System.out.println("Error: Path is not a file!");
					continue;
				}

				if (!file.canRead()) {
					System.out.println("Error: File is not readable!");
					continue;
				}

				StringBuilder text = new StringBuilder();

				try (Scanner sc = new Scanner(file)) {

					while (sc.hasNextLine()) {
						text.append(sc.nextLine());

						if (sc.hasNextLine()) {
							text.append("\n");
						}
					}
				}

				return text.toString();

			} catch (SecurityException e) {

				System.out.println("Error: Permission denied!");

			} catch (Exception e) {

				System.out.println("Cannot read file: " + e.getMessage());
			}
		}
	}

	public static void writeFile(Scanner read, String text) {

		if (text == null) {
			System.out.println("Error: Cannot save null content.");
			return;
		}

		while (true) {

			System.out.print("Enter destination path: ");
			String fileName = read.nextLine().trim();

			if (fileName.isEmpty()) {
				System.out.println("Error: Destination path cannot be empty!");
				continue;
			}

			try {

				File file = new File(fileName);

				try (PrintWriter pw = new PrintWriter(file)) {
					pw.print(text);
				}

				System.out.println("File saved successfully!");
				return;

			} catch (FileNotFoundException e) {

				System.out.println("Error: Invalid destination path!");

			} catch (SecurityException e) {

				System.out.println("Error: Permission denied!");

			} catch (Exception e) {

				System.out.println("Cannot save file: " + e.getMessage());
			}
		}
	}
}
