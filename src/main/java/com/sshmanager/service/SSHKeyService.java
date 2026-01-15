package com.sshmanager.service;

import com.sshmanager.model.SSHKey;

import java.io.*;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.*;
import java.util.regex.*;

/**
 * Service class for SSH key operations.
 */
public class SSHKeyService {
    
    private final Path sshDirectory;
    
    public SSHKeyService() {
        this.sshDirectory = Path.of(System.getProperty("user.home"), ".ssh");
    }
    
    public SSHKeyService(Path sshDirectory) {
        this.sshDirectory = sshDirectory;
    }
    
    /**
     * Get all SSH keys from the .ssh directory.
     */
    public List<SSHKey> getAllKeys() {
        List<SSHKey> keys = new ArrayList<>();
        
        if (!Files.exists(sshDirectory)) {
            return keys;
        }
        
        try (DirectoryStream<Path> stream = Files.newDirectoryStream(sshDirectory)) {
            Set<String> processedKeys = new HashSet<>();
            
            for (Path file : stream) {
                if (Files.isRegularFile(file)) {
                    String fileName = file.getFileName().toString();
                    
                    // Skip public keys, config files, and known_hosts
                    if (fileName.endsWith(".pub") || 
                        fileName.equals("config") || 
                        fileName.equals("known_hosts") ||
                        fileName.equals("authorized_keys")) {
                        continue;
                    }
                    
                    // Check if this is a private key
                    if (isPrivateKey(file) && !processedKeys.contains(fileName)) {
                        SSHKey key = loadKey(file);
                        if (key != null) {
                            keys.add(key);
                            processedKeys.add(fileName);
                        }
                    }
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        
        return keys;
    }
    
    /**
     * Check if a file is a private SSH key.
     */
    private boolean isPrivateKey(Path file) {
        try {
            String content = Files.readString(file);
            return content.contains("PRIVATE KEY");
        } catch (IOException e) {
            return false;
        }
    }
    
    /**
     * Load SSH key details from file.
     */
    public SSHKey loadKey(Path privateKeyPath) {
        SSHKey key = new SSHKey();
        key.setName(privateKeyPath.getFileName().toString());
        key.setPrivateKeyPath(privateKeyPath);
        
        Path publicKeyPath = Path.of(privateKeyPath.toString() + ".pub");
        if (Files.exists(publicKeyPath)) {
            key.setPublicKeyPath(publicKeyPath);
            try {
                key.setPublicKeyContent(Files.readString(publicKeyPath).trim());
                parsePublicKey(key);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        
        // Get fingerprint
        key.setFingerprint(getFingerprint(privateKeyPath));
        
        // Get creation time
        try {
            key.setCreatedAt(LocalDateTime.ofInstant(
                Files.getLastModifiedTime(privateKeyPath).toInstant(),
                ZoneId.systemDefault()
            ));
        } catch (IOException e) {
            key.setCreatedAt(LocalDateTime.now());
        }
        
        // Check passphrase
        key.setHasPassphrase(hasPassphrase(privateKeyPath));
        
        return key;
    }
    
    /**
     * Parse public key to extract type and size.
     */
    private void parsePublicKey(SSHKey key) {
        String content = key.getPublicKeyContent();
        if (content == null || content.isEmpty()) return;
        
        String[] parts = content.split("\\s+");
        if (parts.length >= 1) {
            String keyType = parts[0];
            switch (keyType) {
                case "ssh-rsa":
                    key.setType("RSA");
                    break;
                case "ssh-ed25519":
                    key.setType("ED25519");
                    key.setKeySize(256);
                    break;
                case "ecdsa-sha2-nistp256":
                    key.setType("ECDSA");
                    key.setKeySize(256);
                    break;
                case "ecdsa-sha2-nistp384":
                    key.setType("ECDSA");
                    key.setKeySize(384);
                    break;
                case "ecdsa-sha2-nistp521":
                    key.setType("ECDSA");
                    key.setKeySize(521);
                    break;
                default:
                    key.setType(keyType);
            }
        }
    }
    
    /**
     * Get fingerprint of an SSH key.
     */
    public String getFingerprint(Path keyPath) {
        try {
            ProcessBuilder pb = new ProcessBuilder(
                "ssh-keygen", "-l", "-f", keyPath.toString()
            );
            pb.redirectErrorStream(true);
            Process process = pb.start();
            
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(process.getInputStream()))) {
                String line = reader.readLine();
                if (line != null) {
                    // Format: 256 SHA256:xxx... user@host (ED25519)
                    Pattern pattern = Pattern.compile("(\\d+)\\s+(SHA256:[^\\s]+)");
                    Matcher matcher = pattern.matcher(line);
                    if (matcher.find()) {
                        return matcher.group(2);
                    }
                }
            }
            process.waitFor();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return "N/A";
    }
    
    /**
     * Check if a private key has a passphrase.
     */
    public boolean hasPassphrase(Path privateKeyPath) {
        try {
            // Try to read the key without passphrase
            ProcessBuilder pb = new ProcessBuilder(
                "ssh-keygen", "-y", "-P", "", "-f", privateKeyPath.toString()
            );
            pb.redirectErrorStream(true);
            Process process = pb.start();
            
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(process.getInputStream()))) {
                String output = reader.readLine();
                int exitCode = process.waitFor();
                
                // If exit code is non-zero, the key has a passphrase
                return exitCode != 0;
            }
        } catch (Exception e) {
            return false;
        }
    }
    
    /**
     * Generate a new SSH key.
     */
    public boolean generateKey(String name, String type, int bits, String passphrase, String comment) {
        // Ensure .ssh directory exists
        try {
            if (!Files.exists(sshDirectory)) {
                Files.createDirectories(sshDirectory);
            }
        } catch (IOException e) {
            System.err.println("Failed to create .ssh directory: " + e.getMessage());
            return false;
        }
        
        Path keyPath = sshDirectory.resolve(name);
        
        // Check if key already exists
        if (Files.exists(keyPath)) {
            System.err.println("Key already exists: " + keyPath);
            return false;
        }
        
        try {
            List<String> command = new ArrayList<>();
            command.add("ssh-keygen");
            command.add("-t");
            command.add(type.toLowerCase());
            
            if (!type.equalsIgnoreCase("ed25519") && bits > 0) {
                command.add("-b");
                command.add(String.valueOf(bits));
            }
            
            command.add("-f");
            command.add(keyPath.toString());
            
            command.add("-N");
            command.add(passphrase != null ? passphrase : "");
            
            if (comment != null && !comment.isEmpty()) {
                command.add("-C");
                command.add(comment);
            }
            
            // Add quiet mode to avoid interactive prompts
            command.add("-q");
            
            System.out.println("Generating key with command: " + String.join(" ", command));
            
            ProcessBuilder pb = new ProcessBuilder(command);
            pb.redirectErrorStream(true);
            Process process = pb.start();
            
            // Read output for debugging
            StringBuilder output = new StringBuilder();
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(process.getInputStream()))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    output.append(line).append("\n");
                }
            }
            
            int exitCode = process.waitFor();
            
            if (exitCode != 0) {
                System.err.println("ssh-keygen failed with exit code: " + exitCode);
                System.err.println("Output: " + output.toString());
            } else {
                System.out.println("Key generated successfully at: " + keyPath);
            }
            
            return exitCode == 0;
            
        } catch (Exception e) {
            System.err.println("Error generating key: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
    /**
     * Delete an SSH key (both private and public).
     */
    public boolean deleteKey(SSHKey key) {
        try {
            boolean success = true;
            
            if (key.getPrivateKeyPath() != null) {
                success &= Files.deleteIfExists(key.getPrivateKeyPath());
            }
            
            if (key.getPublicKeyPath() != null) {
                success &= Files.deleteIfExists(key.getPublicKeyPath());
            }
            
            return success;
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    /**
     * Get the public key content for copying.
     */
    public String getPublicKeyContent(SSHKey key) {
        if (key.getPublicKeyContent() != null) {
            return key.getPublicKeyContent();
        }
        
        try {
            if (key.getPublicKeyPath() != null && Files.exists(key.getPublicKeyPath())) {
                return Files.readString(key.getPublicKeyPath()).trim();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        
        return null;
    }
    
    public Path getSshDirectory() {
        return sshDirectory;
    }
}
