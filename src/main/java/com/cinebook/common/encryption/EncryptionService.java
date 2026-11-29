package com.cinebook.common.encryption;

public interface EncryptionService {

    String encrypt(String plainText);

    String decrypt(String encryptedText);
}
