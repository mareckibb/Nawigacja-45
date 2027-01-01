package pl.marecki.nawigacja45;

import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.Base64;

import javax.crypto.Cipher;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.PBEKeySpec;
import javax.crypto.spec.SecretKeySpec;

/**
 * Szyfrowanie pliku kopii zapasowej haslem uzytkownika:
 * klucz AES-256 wyprowadzany z hasla przez PBKDF2-HMAC-SHA256
 * (210 tys. iteracji, losowa sol), dane szyfrowane AES-GCM
 * (losowy IV, uwierzytelnianie — bledne haslo albo uszkodzony
 * plik daje blad odszyfrowania, nie smieci).
 * Czysta Java (bez Androida), zeby dalo sie testowac na JVM.
 */
public final class BackupCrypto {
    public static final int ITERATIONS = 210000;
    private static final int SALT_BYTES = 16;
    private static final int IV_BYTES = 12;
    private static final int KEY_BITS = 256;

    private BackupCrypto() { }

    public static final class Encrypted {
        public final String saltB64;
        public final String ivB64;
        public final String dataB64;
        public final int iterations;

        Encrypted(String saltB64, String ivB64, String dataB64, int iterations) {
            this.saltB64 = saltB64;
            this.ivB64 = ivB64;
            this.dataB64 = dataB64;
            this.iterations = iterations;
        }
    }

    private static SecretKeySpec keyFromPassword(char[] password, byte[] salt,
            int iterations) throws Exception {
        SecretKeyFactory f = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
        PBEKeySpec spec = new PBEKeySpec(password, salt, iterations, KEY_BITS);
        try {
            return new SecretKeySpec(f.generateSecret(spec).getEncoded(), "AES");
        } finally {
            spec.clearPassword();
        }
    }

    public static Encrypted encrypt(String plainJson, char[] password) throws Exception {
        SecureRandom rnd = new SecureRandom();
        byte[] salt = new byte[SALT_BYTES];
        byte[] iv = new byte[IV_BYTES];
        rnd.nextBytes(salt);
        rnd.nextBytes(iv);
        Cipher c = Cipher.getInstance("AES/GCM/NoPadding");
        c.init(Cipher.ENCRYPT_MODE, keyFromPassword(password, salt, ITERATIONS),
                new GCMParameterSpec(128, iv));
        byte[] ct = c.doFinal(plainJson.getBytes(StandardCharsets.UTF_8));
        Base64.Encoder enc = Base64.getEncoder();
        return new Encrypted(enc.encodeToString(salt), enc.encodeToString(iv),
                enc.encodeToString(ct), ITERATIONS);
    }

    /** Rzuca wyjatek przy blednym hasle albo uszkodzonym pliku. */
    public static String decrypt(String saltB64, String ivB64, String dataB64,
            int iterations, char[] password) throws Exception {
        Base64.Decoder dec = Base64.getDecoder();
        byte[] salt = dec.decode(saltB64);
        byte[] iv = dec.decode(ivB64);
        byte[] ct = dec.decode(dataB64);
        Cipher c = Cipher.getInstance("AES/GCM/NoPadding");
        c.init(Cipher.DECRYPT_MODE, keyFromPassword(password, salt, iterations),
                new GCMParameterSpec(128, iv));
        return new String(c.doFinal(ct), StandardCharsets.UTF_8);
    }
}
