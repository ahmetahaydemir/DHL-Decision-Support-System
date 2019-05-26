/**
 * @(#)Crypt.java
 *
 *
 * @ST
 * @version 1.00 2019/3/10
 */
import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.util.Random;
import java.util.Date;

public class Crypt {

	private byte[] key;

	private final String ALGORITHM = "AES";
	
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
    	key = newKey.getBytes(StandardCharsets.UTF_8);
    }

    public byte[] encrypt(byte[] text) {
    	try {
    		SecretKeySpec secretKey = new SecretKeySpec(key, ALGORITHM);
    		Cipher cipher = Cipher.getInstance(ALGORITHM);
    		cipher.init(Cipher.ENCRYPT_MODE, secretKey);
    		return cipher.doFinal(text);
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

    public byte[] decrypt(byte[] text) {
    	try {
    		SecretKeySpec secretKey = new SecretKeySpec(key, ALGORITHM);
	        Cipher cipher = Cipher.getInstance(ALGORITHM);
	        cipher.init(Cipher.DECRYPT_MODE, secretKey);
	        return cipher.doFinal(key);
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