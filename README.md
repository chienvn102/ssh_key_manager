# SSH Key Manager

A desktop application for managing SSH keys and host configurations on Windows, built with Java and JavaFX.

![SSH Key Manager](https://img.shields.io/badge/Platform-Windows-blue) ![Java](https://img.shields.io/badge/Java-17%2B-orange) ![JavaFX](https://img.shields.io/badge/JavaFX-21-green)

## ✨ Features

- 🔑 **SSH Key Management**
  - List all SSH keys from `~/.ssh/` directory
  - View key details (type, fingerprint, passphrase status)
  - Generate new keys (ED25519, RSA, ECDSA)
  - Copy public key to clipboard
  - Delete key pairs

- 🖥️ **SSH Host Configuration**
  - Parse and manage `~/.ssh/config` file
  - Add, edit, and delete host configurations
  - Support for HostName, User, Port, IdentityFile, ProxyJump

- ⚡ **Quick Terminal Connect**
  - Double-click to connect instantly
  - Support multiple terminals: Windows Terminal, PowerShell, CMD
  - SSH command preview

## 📥 Download

**[Download Latest Release (EXE)](https://github.com/chienvn102/ssh_key_manager/releases/latest)**

No Java installation required - the installer includes bundled JRE.

## 🚀 Quick Start

### Option 1: Download EXE (Recommended)
1. Go to [Releases](https://github.com/chienvn102/ssh_key_manager/releases)
2. Download `SSH-Key-Manager-1.0.0.exe`
3. Run the installer
4. Launch from Start Menu or Desktop shortcut

### Option 2: Build from Source

#### Requirements
- Java JDK 17+
- Maven 3.9+
- Windows 10/11

#### Build & Run
```powershell
# Clone the repository
git clone https://github.com/chienvn102/ssh_key_manager.git
cd ssh_key_manager

# Run with Maven
mvn clean javafx:run
```

#### Build EXE Installer
```powershell
# Install WiX Toolset (required for EXE packaging)
choco install wixtoolset -y

# Build runtime image
mvn clean compile javafx:jlink

# Create EXE installer
jpackage --type exe --name "SSH-Key-Manager" --app-version 1.0.0 --vendor "SSH Manager" --dest target/dist --runtime-image target/ssh-key-manager --module com.sshmanager/com.sshmanager.App --win-dir-chooser --win-menu --win-shortcut
```

## 📁 Project Structure

```
ssh_key_manager/
├── pom.xml                              # Maven configuration
├── src/main/java/com/sshmanager/
│   ├── App.java                         # Main entry point
│   ├── controller/
│   │   └── MainController.java          # UI controller
│   ├── model/
│   │   ├── SSHKey.java                  # Key model
│   │   └── SSHHost.java                 # Host model
│   └── service/
│       ├── SSHKeyService.java           # Key operations
│       ├── SSHConfigService.java        # Config parsing
│       └── TerminalService.java         # Terminal launching
├── src/main/resources/
│   ├── fxml/main.fxml                   # UI layout
│   └── styles/dark-theme.css            # Dark theme styling
└── README.md
```

## 🎨 Screenshots

*Dark theme with modern UI design*

## 📄 License

MIT License - feel free to use and modify.

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch
3. Commit your changes
4. Push to the branch
5. Open a Pull Request

---

Made with ❤️ using Java & JavaFX
