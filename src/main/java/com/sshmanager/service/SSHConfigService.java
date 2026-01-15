package com.sshmanager.service;

import com.sshmanager.model.SSHHost;

import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.regex.*;

/**
 * Service class for SSH config file operations.
 */
public class SSHConfigService {
    
    private final Path configPath;
    
    public SSHConfigService() {
        this.configPath = Path.of(System.getProperty("user.home"), ".ssh", "config");
    }
    
    public SSHConfigService(Path configPath) {
        this.configPath = configPath;
    }
    
    /**
     * Parse the SSH config file and return all hosts.
     */
    public List<SSHHost> getAllHosts() {
        List<SSHHost> hosts = new ArrayList<>();
        
        if (!Files.exists(configPath)) {
            return hosts;
        }
        
        try {
            List<String> lines = Files.readAllLines(configPath);
            SSHHost currentHost = null;
            
            for (String line : lines) {
                line = line.trim();
                
                // Skip empty lines and comments
                if (line.isEmpty() || line.startsWith("#")) {
                    continue;
                }
                
                // Check for Host directive
                if (line.toLowerCase().startsWith("host ")) {
                    // Save previous host
                    if (currentHost != null) {
                        hosts.add(currentHost);
                    }
                    
                    String hostName = line.substring(5).trim();
                    // Skip wildcard hosts
                    if (!hostName.equals("*")) {
                        currentHost = new SSHHost(hostName);
                    } else {
                        currentHost = null;
                    }
                } else if (currentHost != null) {
                    // Parse host options
                    parseHostOption(currentHost, line);
                }
            }
            
            // Don't forget the last host
            if (currentHost != null) {
                hosts.add(currentHost);
            }
            
        } catch (IOException e) {
            e.printStackTrace();
        }
        
        return hosts;
    }
    
    /**
     * Parse a single host option line.
     */
    private void parseHostOption(SSHHost host, String line) {
        // Split on first whitespace
        String[] parts = line.split("\\s+", 2);
        if (parts.length < 2) return;
        
        String key = parts[0].toLowerCase();
        String value = parts[1].trim();
        
        switch (key) {
            case "hostname":
                host.setHostName(value);
                break;
            case "user":
                host.setUser(value);
                break;
            case "port":
                try {
                    host.setPort(Integer.parseInt(value));
                } catch (NumberFormatException e) {
                    host.setPort(22);
                }
                break;
            case "identityfile":
                // Expand ~ to user home
                if (value.startsWith("~")) {
                    value = System.getProperty("user.home") + value.substring(1);
                }
                host.setIdentityFile(value);
                break;
            case "proxyjump":
                host.setProxyJump(value);
                break;
            default:
                host.addExtraOption(parts[0], value);
        }
    }
    
    /**
     * Add a new host to the config file.
     */
    public boolean addHost(SSHHost host) {
        try {
            // Ensure .ssh directory exists
            if (!Files.exists(configPath.getParent())) {
                Files.createDirectories(configPath.getParent());
                System.out.println("Created .ssh directory: " + configPath.getParent());
            }
            
            // Create config file if it doesn't exist
            if (!Files.exists(configPath)) {
                Files.createFile(configPath);
                System.out.println("Created config file: " + configPath);
            }
            
            StringBuilder config = new StringBuilder();
            
            // Add a newline separator if file is not empty
            if (Files.size(configPath) > 0) {
                config.append("\n");
            }
            
            config.append("Host ").append(host.getName()).append("\n");
            
            if (host.getHostName() != null && !host.getHostName().isEmpty()) {
                config.append("    HostName ").append(host.getHostName()).append("\n");
            }
            
            if (host.getUser() != null && !host.getUser().isEmpty()) {
                config.append("    User ").append(host.getUser()).append("\n");
            }
            
            if (host.getPort() != 22) {
                config.append("    Port ").append(host.getPort()).append("\n");
            }
            
            if (host.getIdentityFile() != null && !host.getIdentityFile().isEmpty()) {
                config.append("    IdentityFile ").append(host.getIdentityFile()).append("\n");
            }
            
            if (host.getProxyJump() != null && !host.getProxyJump().isEmpty()) {
                config.append("    ProxyJump ").append(host.getProxyJump()).append("\n");
            }
            
            // Add extra options
            for (Map.Entry<String, String> entry : host.getExtraOptions().entrySet()) {
                config.append("    ").append(entry.getKey()).append(" ").append(entry.getValue()).append("\n");
            }
            
            Files.writeString(configPath, config.toString(), 
                StandardOpenOption.CREATE, StandardOpenOption.APPEND);
            
            System.out.println("Added host '" + host.getName() + "' to config file");
            return true;
            
        } catch (IOException e) {
            System.err.println("Error adding host: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
    /**
     * Delete a host from the config file.
     */
    public boolean deleteHost(String hostName) {
        try {
            if (!Files.exists(configPath)) {
                return false;
            }
            
            List<String> lines = Files.readAllLines(configPath);
            List<String> newLines = new ArrayList<>();
            boolean inTargetHost = false;
            
            for (String line : lines) {
                String trimmed = line.trim().toLowerCase();
                
                if (trimmed.startsWith("host ")) {
                    String currentHostName = line.trim().substring(5).trim();
                    if (currentHostName.equalsIgnoreCase(hostName)) {
                        inTargetHost = true;
                        continue;
                    } else {
                        inTargetHost = false;
                    }
                }
                
                if (!inTargetHost) {
                    newLines.add(line);
                }
            }
            
            // Remove trailing empty lines from deleted host
            while (!newLines.isEmpty() && newLines.get(newLines.size() - 1).trim().isEmpty()) {
                newLines.remove(newLines.size() - 1);
            }
            
            Files.writeString(configPath, String.join("\n", newLines) + "\n");
            return true;
            
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    /**
     * Update an existing host in the config file.
     */
    public boolean updateHost(String originalName, SSHHost host) {
        // Simple approach: delete and re-add
        if (deleteHost(originalName)) {
            return addHost(host);
        }
        return false;
    }
    
    /**
     * Check if config file exists, create if not.
     */
    public void ensureConfigExists() {
        try {
            if (!Files.exists(configPath.getParent())) {
                Files.createDirectories(configPath.getParent());
            }
            
            if (!Files.exists(configPath)) {
                Files.createFile(configPath);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    
    public Path getConfigPath() {
        return configPath;
    }
}
