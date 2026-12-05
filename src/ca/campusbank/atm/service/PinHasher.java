/* Jude Anandaraj
2026/12/01
PinHasher class */

package ca.campusbank.atm.service;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class PinHasher {
	// Convert the PIN into a SHA-256 hash.
	public static String hashPin(String pin) {
		try {
			MessageDigest md = MessageDigest.getInstance("SHA-256");
			byte[] bytes = md.digest(pin.getBytes());
			String hash = "";
			for (byte b : bytes) {
				hash = hash + String.format("%02x", b);
			}
			return hash;
		} catch (NoSuchAlgorithmException e) {
			throw new RuntimeException("SHA-256 not available.");
		}
	}
}
