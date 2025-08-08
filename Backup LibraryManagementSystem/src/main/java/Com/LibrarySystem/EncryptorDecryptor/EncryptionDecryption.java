package Com.LibrarySystem.EncryptorDecryptor;

public class EncryptionDecryption {
	private final String key;

	public EncryptionDecryption(String key) {
		if (key.length() != 15) {
			throw new IllegalArgumentException("Key must be 15 characters long.");
		}
		this.key = key;
	}

	public String encrypt(String data) {
		StringBuilder encrypted = new StringBuilder();
		for (int i = 0; i < data.length(); i++) {
			char c = data.charAt(i);
			c += key.charAt(i % key.length());
			encrypted.append(c);
		}
		return encrypted.toString();
	}

	public String decrypt(String data) {
		StringBuilder decrypted = new StringBuilder();
		for (int i = 0; i < data.length(); i++) {
			char c = data.charAt(i);
			c -= key.charAt(i % key.length());
			decrypted.append(c);
		}
		return decrypted.toString();
	}
}
