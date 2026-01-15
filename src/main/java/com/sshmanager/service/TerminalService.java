package com.sshmanager.service;

import com.sshmanager.model.SSHHost;

import java.io.*;
import java.nio.file.*;
import java.util.*;

/**
 * Service class for launching terminal and SSH connections.
 */
public class TerminalService {
    
    public enum TerminalType {
        WINDOWS_TERMINAL("Windows Terminal", "wt.exe"),
        POWERSHELL("PowerShell", "powershell.exe"),
        CMD("Command Prompt", "cmd.exe"),
        PUTTY("PuTTY", "putty.exe");
        
        private final String displayName;
        private final String executable;
        
        TerminalType(String displayName, String executable) {
            this.displayName = displayName;
            this.executable = executable;
        }
        
        public String getDisplayName() {
            return displayName;
        }
        
        public String getExecutable() {
            return executable;
        }
        
        @Override
        public String toString() {
            return displayName;
        }
    }
    
    private TerminalType preferredTerminal;
    
    public TerminalService() {
        // Detect available terminal
        this.preferredTerminal = detectDefaultTerminal();
    }
    
    /**
     * Detect the default terminal available on the system.
     */
    private TerminalType detectDefaultTerminal() {
        // Check for Windows Terminal first
        if (isExecutableAvailable("wt.exe")) {
            return TerminalType.WINDOWS_TERMINAL;
        }
        
        // PowerShell is always available on Windows
        return TerminalType.POWERSHELL;
    }
    
    /**
     * Check if an executable is available in PATH.
     */
    private boolean isExecutableAvailable(String executable) {
        try {
            ProcessBuilder pb = new ProcessBuilder("where", executable);
            pb.redirectErrorStream(true);
            Process process = pb.start();
            int exitCode = process.waitFor();
            return exitCode == 0;
        } catch (Exception e) {
            return false;
        }
    }
    
    /**
     * Get list of available terminals on this system.
     */
    public List<TerminalType> getAvailableTerminals() {
        List<TerminalType> available = new ArrayList<>();
        
        if (isExecutableAvailable("wt.exe")) {
            available.add(TerminalType.WINDOWS_TERMINAL);
        }
        
        available.add(TerminalType.POWERSHELL);
        available.add(TerminalType.CMD);
        
        if (isExecutableAvailable("putty.exe")) {
            available.add(TerminalType.PUTTY);
        }
        
        return available;
    }
    
    /**
     * Connect to an SSH host using the preferred terminal.
     */
    public boolean connect(SSHHost host) {
        return connect(host, preferredTerminal);
    }
    
    /**
     * Connect to an SSH host using a specific terminal.
     */
    public boolean connect(SSHHost host, TerminalType terminal) {
        try {
            List<String> command = buildCommand(host, terminal);
            ProcessBuilder pb = new ProcessBuilder(command);
            pb.start();
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
    
    /**
     * Connect using a custom SSH command.
     */
    public boolean connectWithCommand(String sshCommand, TerminalType terminal) {
        try {
            List<String> command = buildCommandForSSH(sshCommand, terminal);
            ProcessBuilder pb = new ProcessBuilder(command);
            pb.start();
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
    
    /**
     * Build the command to launch terminal with SSH.
     */
    private List<String> buildCommand(SSHHost host, TerminalType terminal) {
        // Use buildSSHCommand() to include identity file and all options
        String sshCommand = host.buildSSHCommand();
        System.out.println("Executing SSH command: " + sshCommand);
        return buildCommandForSSH(sshCommand, terminal);
    }
    
    /**
     * Build the command for a given SSH command string.
     */
    private List<String> buildCommandForSSH(String sshCommand, TerminalType terminal) {
        List<String> command = new ArrayList<>();
        
        System.out.println("Building command for terminal: " + terminal + ", SSH: " + sshCommand);
        
        switch (terminal) {
            case WINDOWS_TERMINAL:
                command.add("wt.exe");
                command.add("-w");
                command.add("0");
                command.add("new-tab");
                command.add("--title");
                command.add("SSH");
                command.add("powershell.exe");
                command.add("-NoExit");
                command.add("-Command");
                command.add(sshCommand);
                break;
                
            case POWERSHELL:
                // Start new PowerShell window
                command.add("cmd.exe");
                command.add("/c");
                command.add("start");
                command.add("powershell.exe");
                command.add("-NoExit");
                command.add("-Command");
                command.add(sshCommand);
                break;
                
            case CMD:
                // Start new CMD window
                command.add("cmd.exe");
                command.add("/c");
                command.add("start");
                command.add("cmd.exe");
                command.add("/k");
                command.add(sshCommand);
                break;
                
            case PUTTY:
                // PuTTY has different syntax
                command.add("putty.exe");
                command.add("-ssh");
                // Parse the ssh command to extract user@host
                String target = sshCommand.replace("ssh ", "");
                command.add(target);
                break;
        }
        
        System.out.println("Final command: " + String.join(" ", command));
        return command;
    }
    
    /**
     * Open a terminal without SSH connection.
     */
    public boolean openTerminal() {
        return openTerminal(preferredTerminal);
    }
    
    /**
     * Open a terminal without SSH connection using specific terminal type.
     */
    public boolean openTerminal(TerminalType terminal) {
        try {
            List<String> command = new ArrayList<>();
            
            switch (terminal) {
                case WINDOWS_TERMINAL:
                    command.add("wt.exe");
                    break;
                case POWERSHELL:
                    command.add("powershell.exe");
                    break;
                case CMD:
                    command.add("cmd.exe");
                    break;
                default:
                    command.add("powershell.exe");
            }
            
            ProcessBuilder pb = new ProcessBuilder(command);
            pb.start();
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
    
    /**
     * Get the SSH command preview for a host.
     */
    public String getCommandPreview(SSHHost host) {
        return host.buildSSHCommand();
    }
    
    // Getters and Setters
    public TerminalType getPreferredTerminal() {
        return preferredTerminal;
    }
    
    public void setPreferredTerminal(TerminalType preferredTerminal) {
        this.preferredTerminal = preferredTerminal;
    }
}
