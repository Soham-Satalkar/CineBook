
-- Enable PostgreSQL cryptographic functions.
CREATE EXTENSION IF NOT EXISTS pgcrypto;


-- Encrypt a string using AES-256-CBC and authenticate it using HMAC-SHA256.
CREATE OR REPLACE FUNCTION encrypt_value(
    p_plain_text TEXT
)
RETURNS TEXT
LANGUAGE plpgsql
AS $$
DECLARE
v_aes_key BYTEA;
    v_hmac_key BYTEA;
    v_iv BYTEA;
    v_ciphertext BYTEA;
    v_payload BYTEA;
    v_mac BYTEA;
BEGIN
    v_aes_key := decode('YOUR_AES_KEY_BASE64', 'base64');
    v_hmac_key := decode('YOUR_HMAC_KEY_BASE64', 'base64');

    IF p_plain_text IS NULL OR p_plain_text = '' THEN
        RETURN p_plain_text;
END IF;

    IF octet_length(v_aes_key) <> 32
       OR octet_length(v_hmac_key) <> 32 THEN
        RAISE EXCEPTION 'AES and HMAC keys must be 32 bytes';
END IF;

    v_iv := decode('000102030405060708090a0b0c0d0e0f', 'hex');

    v_ciphertext := encrypt_iv(
        convert_to(p_plain_text, 'UTF8'),
        v_aes_key,
        v_iv,
        'aes-cbc/pad:pkcs'
    );

    v_payload := v_iv || v_ciphertext;
    v_mac := hmac(v_payload, v_hmac_key, 'sha256');

RETURN 'v3:' ||
       replace(encode(v_payload || v_mac, 'base64'), E'\n', '');
END;
$$;


-- Verify HMAC and decrypt an encrypted string.
CREATE OR REPLACE FUNCTION decrypt_value(
    p_encrypted_text TEXT
)
RETURNS TEXT
LANGUAGE plpgsql
AS $$
DECLARE
v_aes_key BYTEA;
    v_hmac_key BYTEA;
    v_data BYTEA;
    v_payload BYTEA;
    v_iv BYTEA;
    v_ciphertext BYTEA;
    v_received_mac BYTEA;
    v_calculated_mac BYTEA;
    v_plaintext BYTEA;
BEGIN
    v_aes_key := decode('YOUR_AES_KEY_BASE64', 'base64');
    v_hmac_key := decode('YOUR_HMAC_KEY_BASE64', 'base64');

    IF p_encrypted_text IS NULL OR p_encrypted_text = '' THEN
        RETURN p_encrypted_text;
END IF;

    IF octet_length(v_aes_key) <> 32
       OR octet_length(v_hmac_key) <> 32 THEN
        RAISE EXCEPTION 'AES and HMAC keys must be 32 bytes';
END IF;

    IF left(p_encrypted_text, 3) <> 'v3:' THEN
        RAISE EXCEPTION 'Unsupported encrypted data version';
END IF;

    v_data := decode(substring(p_encrypted_text FROM 4), 'base64');

    IF octet_length(v_data) < 64
       OR (octet_length(v_data) - 48) % 16 <> 0 THEN
        RAISE EXCEPTION 'Invalid encrypted data';
END IF;

    v_payload := substring(v_data FROM 1 FOR octet_length(v_data) - 32);
    v_received_mac := substring(v_data FROM octet_length(v_data) - 31 FOR 32);
    v_calculated_mac := hmac(v_payload, v_hmac_key, 'sha256');

    IF v_received_mac <> v_calculated_mac THEN
        RAISE EXCEPTION 'Encrypted data authentication failed';
END IF;

    v_iv := substring(v_payload FROM 1 FOR 16);
    v_ciphertext := substring(v_payload FROM 17);

    v_plaintext := decrypt_iv(
        v_ciphertext,
        v_aes_key,
        v_iv,
        'aes-cbc/pad:pkcs'
    );

RETURN convert_from(v_plaintext, 'UTF8');
END;
$$;
