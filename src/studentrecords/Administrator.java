package studentrecords;

import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.sql.SQLException;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

final class Administrator {
    private static final SecureRandom RANDOM = new SecureRandom();
    private final StudentStore store;

    Administrator(StudentStore store) {
        this.store = store;
    }

    boolean isConfigured() throws SQLException {
        return store.adminSecret() != null;
    }

    boolean configure(char[] password) throws SQLException, GeneralSecurityException {
        if (password.length < 8 || password.length > 128) {
            throw new IllegalArgumentException("Use a password of 8 to 128 characters.");
        }
        byte[] salt = new byte[16];
        RANDOM.nextBytes(salt);
        return store.createAdmin(new StudentStore.AdminSecret(salt, hash(password, salt)));
    }

    boolean authenticate(String username, char[] password) throws SQLException, GeneralSecurityException {
        if (password.length == 0 || password.length > 128) {
            return false;
        }
        StudentStore.AdminSecret secret = store.adminSecret();
        return secret != null && MessageDigest.isEqual(secret.hash(), hash(password, secret.salt()))
                && "admin".equals(username.strip());
    }

    private static byte[] hash(char[] password, byte[] salt) throws GeneralSecurityException {
        PBEKeySpec spec = new PBEKeySpec(password, salt, 600_000, 256);
        try {
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
        } finally {
            spec.clearPassword();
        }
    }
}
