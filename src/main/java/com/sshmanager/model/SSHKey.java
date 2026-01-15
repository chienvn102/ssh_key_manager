package com.sshmanager.model;

import java.nio.file.Path;
import java.time.LocalDateTime;

/**
 * Model class representing an SSH key pair.
 */
public class SSHKey {
    private String name;
    private Path privateKeyPath;
    private Path publicKeyPath;
    private String type; // RSA, ED25519, ECDSA, etc.
    private int keySize;
    private String fingerprint;
    private LocalDateTime createdAt;
    private boolean hasPassphrase;
    private String publicKeyContent;

    public SSHKey() {}

    public SSHKey(String name, Path privateKeyPath) {
        this.name = name;
        this.privateKeyPath = privateKeyPath;
        this.publicKeyPath = Path.of(privateKeyPath.toString() + ".pub");
    }

    // Getters and Setters
    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Path getPrivateKeyPath() {
        return privateKeyPath;
    }

    public void setPrivateKeyPath(Path privateKeyPath) {
        this.privateKeyPath = privateKeyPath;
    }

    public Path getPublicKeyPath() {
        return publicKeyPath;
    }

    public void setPublicKeyPath(Path publicKeyPath) {
        this.publicKeyPath = publicKeyPath;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public int getKeySize() {
        return keySize;
    }

    public void setKeySize(int keySize) {
        this.keySize = keySize;
    }

    public String getFingerprint() {
        return fingerprint;
    }

    public void setFingerprint(String fingerprint) {
        this.fingerprint = fingerprint;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public boolean hasPassphrase() {
        return hasPassphrase;
    }

    public void setHasPassphrase(boolean hasPassphrase) {
        this.hasPassphrase = hasPassphrase;
    }

    public String getPublicKeyContent() {
        return publicKeyContent;
    }

    public void setPublicKeyContent(String publicKeyContent) {
        this.publicKeyContent = publicKeyContent;
    }

    public boolean hasPublicKey() {
        return publicKeyPath != null && publicKeyPath.toFile().exists();
    }

    @Override
    public String toString() {
        return name;
    }
}
