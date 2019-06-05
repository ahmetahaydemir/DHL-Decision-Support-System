/**
 * @(#)Crypt.java
 *
 *
 * @ST
 * @version 1.00 2019/3/10
 */
import javax.crypto.BadPaddingException;
import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Arrays;
import java.util.Base64;
import java.util.Random;
import java.util.Date;

public class Crypt {

	private byte[] key;

	private final String ALGORITHM = "AES", PADDING = "AES/ECB/PKCS5Padding";

	private SecretKeySpec secretKey;

	public Crypt() {
		uptKeySec();
	}

	public Crypt(byte[] key) {
		this.key = key;
	}

	public Crypt(String keyStr) {
		key = keyStr.getBytes(StandardCharsets.UTF_8);
	}

	public Crypt(long time) {
		uptKeySec(time);
	}

	public void uptKey(byte[] key) {
		this.key = key;
	}

	public void uptKeySec() {
		uptKeySec(System.currentTimeMillis());
	}

	public void uptKeySec(long time) {
		String alph = "ABCDEFGHIJKLMNOPQRSTUVWXYZ", newKey = "", stD = "";
		Random r = new Random(395466);
		for(int i = 0; i<5; i++) newKey += alph.charAt(r.nextInt(alph.length()));
		r = new Random(204651);
		for(int i = 0; i<5; i++) newKey += alph.charAt(r.nextInt(alph.length()));
		alph = "1234567890/ :";
		r = new Random(1698812);
		for(int i = 0; i<6; i++) stD += alph.charAt(r.nextInt(alph.length()));
		r = new Random(1848546);
		for(int i = 0; i<6; i++) stD += alph.charAt(r.nextInt(alph.length()));
		r = new Random(8114358);
		for(int i = 0; i<7; i++) stD += alph.charAt(r.nextInt(alph.length()));
		newKey += "," + tools.hrsBetween(tools.convDateEcrypt(stD), new Date(time));
		key = newKey.getBytes(StandardCharsets.UTF_8); //length of 15
		try {
			MessageDigest sha =MessageDigest.getInstance("SHA-1");
			key = sha.digest(key);
			key = Arrays.copyOf(key, 16);
			secretKey = new SecretKeySpec(key, ALGORITHM);
		} catch (NoSuchAlgorithmException e) {
			e.printStackTrace();
		}
	}

	public byte[] encrypt(byte[] text) {
		try {
			Cipher cipher = Cipher.getInstance(PADDING);
			cipher.init(Cipher.ENCRYPT_MODE, secretKey);
			return Base64.getEncoder().encode(cipher.doFinal(text));
			//return cipher.doFinal(text);
		} catch(Exception e) {
			LG.writeError("Error in cipher, " + e.toString());
			e.printStackTrace();
		}
		return null;
	}

	public byte[] encrypt(String text) {
		//no specific encoding
		//return encrypt(text.getBytes(StandardCharsets.UTF_8));
		return encrypt(text.getBytes());
	}

	public String encryptToString(String text) {
		return new String(encrypt(text));
	}

	public byte[] decrypt(byte[] text) {
		try {
			Cipher cipher = Cipher.getInstance(PADDING);
			cipher.init(Cipher.DECRYPT_MODE, secretKey);
			try {
				byte[] ret = cipher.doFinal(Base64.getDecoder().decode(new String(text)));
				return ret;
			} catch(BadPaddingException e) {
				System.out.println("Could not decrypt");
				return new byte[0];
			} catch(IllegalArgumentException e) {
				System.out.println("Could not decrypt, Base64 issues");
				return new byte[0];
			}
		} catch(Exception e) {
			LG.writeError("Error in cipher, " + e.toString());
			e.printStackTrace();
		}
		return null;
	}

	public byte[] decrypt(String text) {
		//no specific encoding
		//return decrypt(text.getBytes(StandardCharsets.UTF_8));
		return decrypt(text.getBytes());
	}

	public String decryptToString(byte[] text) {
		return new String(decrypt(text));
	}

	public String decryptToString(String text) {
		return new String(decrypt(text));
	}

	public String byteArrToString(byte[] arr) {
		return new String(arr);
	}
}