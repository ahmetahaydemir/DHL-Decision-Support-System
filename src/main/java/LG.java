/**
 * @(#)LG.java
 *
 *
 * @ST
 * @version 1.00 2019/2/8
 */
 import java.io.BufferedWriter;
 import java.io.FileWriter;

public class LG {

	static String errorDir = "DataCSV/errors/error.txt";
	static String warningDir = "DataCSV/errors/warning.txt";
	static String notifDir = "DataCSV/errors/notification.txt";

	public static void writeToFile(String a, String fname) {
		try(BufferedWriter bw = new BufferedWriter(new FileWriter(System.getProperty("user.dir")+"/"+fname, true))) {
			bw.write(a + "\n");
		} catch(Exception e) {
			e.printStackTrace();
		}
	}
	
	public static void writeToConsole(String a) {
		System.out.println(a);
	}

	public static void writeError(String a) {
		writeToFile(a + "\n", errorDir);
	}

	public static void writeWarning(String a) {
		writeToFile(a, warningDir);
	}

	public static void writeNotification(String a) {
		writeToFile(a, notifDir);
	}
}
