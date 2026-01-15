package com.sshmanager.model;

import java.util.HashMap;
import java.util.Map;

/**
 * Model class representing an SSH host configuration.
 */
public class SSHHost {
    private String name;           // Host alias
    private String hostName;       // Actual hostname or IP
    private String user;           // Username
    private int port = 22;         // Port (default 22)
    private String identityFile;   // Path to private key
    private String proxyJump;      // ProxyJump host
    private Map<String, String> extraOptions;

    public SSHHost() {
        this.extraOptions = new HashMap<>();
    }

    public SSHHost(String name) {
        this.name = name;
        this.extraOptions = new HashMap<>();
    }

    // Getters and Setters
    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getHostName() {
        return hostName;
    }

    public void setHostName(String hostName) {
        this.hostName = hostName;
    }

    public String getUser() {
        return user;
    }

    public void setUser(String user) {
        this.user = user;
    }

    public int getPort() {
        return port;
    }

    public void setPort(int port) {
        this.port = port;
    }

    public String getIdentityFile() {
        return identityFile;
    }

    public void setIdentityFile(String identityFile) {
        this.identityFile = identityFile;
    }

    public String getProxyJump() {
        return proxyJump;
    }

    public void setProxyJump(String proxyJump) {
        this.proxyJump = proxyJump;
    }

    public Map<String, String> getExtraOptions() {
        return extraOptions;
    }

    public void setExtraOptions(Map<String, String> extraOptions) {
        this.extraOptions = extraOptions;
    }

    public void addExtraOption(String key, String value) {
        this.extraOptions.put(key, value);
    }

    /**
     * Build the SSH command for this host.
     */
    public String buildSSHCommand() {
        StringBuilder cmd = new StringBuilder("ssh ");
        
        if (user != null && !user.isEmpty()) {
            cmd.append(user).append("@");
        }
        
        if (hostName != null && !hostName.isEmpty()) {
            cmd.append(hostName);
        } else {
            cmd.append(name);
        }
        
        if (port != 22) {
            cmd.append(" -p ").append(port);
        }
        
        if (identityFile != null && !identityFile.isEmpty()) {
            cmd.append(" -i \"").append(identityFile).append("\"");
        }
        
        return cmd.toString();
    }

    /**
     * Build simple SSH command using host alias (relies on config file).
     */
    public String buildSimpleSSHCommand() {
        return "ssh " + name;
    }

    @Override
    public String toString() {
        return name;
    }
}
