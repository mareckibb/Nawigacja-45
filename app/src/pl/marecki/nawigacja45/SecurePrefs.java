package pl.marecki.nawigacja45;

import android.content.Context;
import android.content.SharedPreferences;
import android.security.keystore.KeyGenParameterSpec;
import android.security.keystore.KeyProperties;
import android.util.Base64;

import java.nio.charset.StandardCharsets;
import java.security.KeyStore;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;

/**
 * Szyfrowane ustawienia i dane programu (zapisane trasy, ulubione,
 * ostatnie cele, ustawienia): kazda wartosc jest szyfrowana AES-GCM
 * kluczem z Android Keystore (klucz nigdy nie opuszcza bezpiecznego
 * magazynu telefonu). Plik "panel_secure" trzyma tylko szyfrogramy.
 * Przy pierwszym starcie dane jawne ze starego pliku "panel" sa
 * przenoszone (szyfrowane) i kasowane z pliku jawnego.
 */
public final class SecurePrefs implements SharedPreferences {
    private static SecurePrefs instance;
    private final SharedPreferences raw;
    private SecretKey key;

    private SecurePrefs(Context ctx) {
        raw = ctx.getSharedPreferences("panel_secure", Context.MODE_PRIVATE);
        migrate(ctx);
    }

    public static synchronized SecurePrefs get(Context ctx) {
        if (instance == null) instance = new SecurePrefs(ctx.getApplicationContext());
        return instance;
    }

    private void migrate(Context ctx) {
        try {
            SharedPreferences old = ctx.getSharedPreferences("panel", Context.MODE_PRIVATE);
            Map<String, ?> all = old.getAll();
            if (all == null || all.isEmpty()) return;
            Editor e = edit();
            for (Map.Entry<String, ?> en : all.entrySet()) {
                if (raw.contains(en.getKey())) continue;
                Object v = en.getValue();
                if (v instanceof Boolean) e.putBoolean(en.getKey(), (Boolean) v);
                else if (v instanceof String) e.putString(en.getKey(), (String) v);
                else if (v instanceof Integer) e.putInt(en.getKey(), (Integer) v);
                else if (v instanceof Long) e.putLong(en.getKey(), (Long) v);
                else if (v instanceof Float) e.putFloat(en.getKey(), (Float) v);
            }
            if (e.commit()) old.edit().clear().commit();
        } catch (Exception ignored) { }
    }

    private SecretKey key() throws Exception {
        if (key != null) return key;
        KeyStore ks = KeyStore.getInstance("AndroidKeyStore");
        ks.load(null);
        if (ks.containsAlias("nawigacja45_data")) {
            key = ((KeyStore.SecretKeyEntry) ks.getEntry("nawigacja45_data", null))
                    .getSecretKey();
        } else {
            KeyGenerator kg = KeyGenerator.getInstance(
                    KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore");
            kg.init(new KeyGenParameterSpec.Builder("nawigacja45_data",
                    KeyProperties.PURPOSE_ENCRYPT | KeyProperties.PURPOSE_DECRYPT)
                    .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                    .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                    .setKeySize(256)
                    .build());
            key = kg.generateKey();
        }
        return key;
    }

    private String encrypt(String type, String plain) {
        try {
            Cipher c = Cipher.getInstance("AES/GCM/NoPadding");
            c.init(Cipher.ENCRYPT_MODE, key());
            byte[] iv = c.getIV();
            byte[] ct = c.doFinal((type + ":" + plain).getBytes(StandardCharsets.UTF_8));
            return "v1:" + Base64.encodeToString(iv, Base64.NO_WRAP)
                    + ":" + Base64.encodeToString(ct, Base64.NO_WRAP);
        } catch (Exception e) {
            return null;
        }
    }

    /** Zwraca "typ:wartosc" albo null. */
    private String decrypt(String stored) {
        try {
            if (stored == null || !stored.startsWith("v1:")) return null;
            String[] parts = stored.split(":", 3);
            Cipher c = Cipher.getInstance("AES/GCM/NoPadding");
            c.init(Cipher.DECRYPT_MODE, key(),
                    new GCMParameterSpec(128, Base64.decode(parts[1], Base64.NO_WRAP)));
            return new String(c.doFinal(Base64.decode(parts[2], Base64.NO_WRAP)),
                    StandardCharsets.UTF_8);
        } catch (Exception e) {
            return null;
        }
    }

    private String read(String k) {
        String d = decrypt(raw.getString(k, null));
        if (d == null) return null;
        int i = d.indexOf(':');
        return i < 0 ? null : d.substring(i + 1);
    }

    @Override public Map<String, ?> getAll() {
        Map<String, Object> out = new HashMap<>();
        for (String k : raw.getAll().keySet()) {
            String v = read(k);
            if (v != null) out.put(k, v);
        }
        return out;
    }
    @Override public String getString(String k, String def) {
        String v = read(k);
        return v == null ? def : v;
    }
    @Override public Set<String> getStringSet(String k, Set<String> def) { return def; }
    @Override public int getInt(String k, int def) {
        try { String v = read(k); return v == null ? def : Integer.parseInt(v); }
        catch (Exception e) { return def; }
    }
    @Override public long getLong(String k, long def) {
        try { String v = read(k); return v == null ? def : Long.parseLong(v); }
        catch (Exception e) { return def; }
    }
    @Override public float getFloat(String k, float def) {
        try { String v = read(k); return v == null ? def : Float.parseFloat(v); }
        catch (Exception e) { return def; }
    }
    @Override public boolean getBoolean(String k, boolean def) {
        String v = read(k);
        return v == null ? def : Boolean.parseBoolean(v);
    }
    @Override public boolean contains(String k) { return raw.contains(k); }
    @Override public void registerOnSharedPreferenceChangeListener(
            OnSharedPreferenceChangeListener l) { }
    @Override public void unregisterOnSharedPreferenceChangeListener(
            OnSharedPreferenceChangeListener l) { }

    @Override public Editor edit() {
        final SharedPreferences.Editor re = raw.edit();
        final Set<String> pending = new HashSet<>();
        return new Editor() {
            private Editor put(String k, String type, String v) {
                String enc = encrypt(type, v);
                if (enc != null) { re.putString(k, enc); pending.add(k); }
                return this;
            }
            @Override public Editor putString(String k, String v) {
                return v == null ? remove(k) : put(k, "s", v);
            }
            @Override public Editor putStringSet(String k, Set<String> v) { return this; }
            @Override public Editor putInt(String k, int v) { return put(k, "i", "" + v); }
            @Override public Editor putLong(String k, long v) { return put(k, "l", "" + v); }
            @Override public Editor putFloat(String k, float v) { return put(k, "f", "" + v); }
            @Override public Editor putBoolean(String k, boolean v) {
                return put(k, "b", "" + v);
            }
            @Override public Editor remove(String k) { re.remove(k); return this; }
            @Override public Editor clear() { re.clear(); return this; }
            @Override public boolean commit() { return re.commit(); }
            @Override public void apply() { re.apply(); }
        };
    }
}
