package com.sshmanager.controller;

import com.sshmanager.model.SSHHost;
import com.sshmanager.model.SSHKey;
import com.sshmanager.service.SSHConfigService;
import com.sshmanager.service.SSHKeyService;
import com.sshmanager.service.TerminalService;

import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.input.Clipboard;
import javafx.scene.input.ClipboardContent;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.SVGPath;
import javafx.stage.Modality;
import javafx.stage.DirectoryChooser;
import javafx.stage.FileChooser;

import java.io.File;
import java.net.URL;
import java.nio.file.*;
import java.time.format.DateTimeFormatter;
import java.util.Optional;
import java.util.ResourceBundle;

/**
 * Main controller for the SSH Key Manager application.
 * Optimized with professional UI/UX patterns.
 */
public class MainController implements Initializable {

    // SVG Path icons (professional, no emojis)
    private static final String ICON_KEY = "M12.65 10C11.83 7.67 9.61 6 7 6c-3.31 0-6 2.69-6 6s2.69 6 6 6c2.61 0 4.83-1.67 5.65-4H17v4h4v-4h2v-4H12.65zM7 14c-1.1 0-2-.9-2-2s.9-2 2-2 2 .9 2 2-.9 2-2 2z";
    private static final String ICON_SERVER = "M20 13H4c-.55 0-1 .45-1 1v6c0 .55.45 1 1 1h16c.55 0 1-.45 1-1v-6c0-.55-.45-1-1-1zM7 19c-1.1 0-2-.9-2-2s.9-2 2-2 2 .9 2 2-.9 2-2 2zM20 3H4c-.55 0-1 .45-1 1v6c0 .55.45 1 1 1h16c.55 0 1-.45 1-1V4c0-.55-.45-1-1-1zM7 9c-1.1 0-2-.9-2-2s.9-2 2-2 2 .9 2 2-.9 2-2 2z";
    private static final String ICON_COPY = "M16 1H4c-1.1 0-2 .9-2 2v14h2V3h12V1zm3 4H8c-1.1 0-2 .9-2 2v14c0 1.1.9 2 2 2h11c1.1 0 2-.9 2-2V7c0-1.1-.9-2-2-2zm0 16H8V7h11v14z";
    private static final String ICON_DELETE = "M6 19c0 1.1.9 2 2 2h8c1.1 0 2-.9 2-2V7H6v12zM19 4h-3.5l-1-1h-5l-1 1H5v2h14V4z";
    private static final String ICON_CONNECT = "M11 21h-1l1-7H7.5c-.88 0-.33-.75-.31-.78C8.48 10.94 10.42 7.54 13.01 3h1l-1 7h3.51c.4 0 .62.19.4.66C12.97 17.55 11 21 11 21z";
    private static final String ICON_EDIT = "M3 17.25V21h3.75L17.81 9.94l-3.75-3.75L3 17.25zM20.71 7.04c.39-.39.39-1.02 0-1.41l-2.34-2.34c-.39-.39-1.02-.39-1.41 0l-1.83 1.83 3.75 3.75 1.83-1.83z";
    private static final String ICON_ADD = "M19 13h-6v6h-2v-6H5v-2h6V5h2v6h6v2z";
    private static final String ICON_REFRESH = "M17.65 6.35C16.2 4.9 14.21 4 12 4c-4.42 0-7.99 3.58-7.99 8s3.57 8 7.99 8c3.73 0 6.84-2.55 7.73-6h-2.08c-.82 2.33-3.04 4-5.65 4-3.31 0-6-2.69-6-6s2.69-6 6-6c1.66 0 3.14.69 4.22 1.78L13 11h7V4l-2.35 2.35z";
    private static final String ICON_SETTINGS = "M19.14 12.94c.04-.31.06-.63.06-.94 0-.31-.02-.63-.06-.94l2.03-1.58c.18-.14.23-.41.12-.61l-1.92-3.32c-.12-.22-.37-.29-.59-.22l-2.39.96c-.5-.38-1.03-.7-1.62-.94l-.36-2.54c-.04-.24-.24-.41-.48-.41h-3.84c-.24 0-.43.17-.47.41l-.36 2.54c-.59.24-1.13.57-1.62.94l-2.39-.96c-.22-.08-.47 0-.59.22L2.74 8.87c-.12.21-.08.47.12.61l2.03 1.58c-.04.31-.06.63-.06.94s.02.63.06.94l-2.03 1.58c-.18.14-.23.41-.12.61l1.92 3.32c.12.22.37.29.59.22l2.39-.96c.5.38 1.03.7 1.62.94l.36 2.54c.05.24.24.41.48.41h3.84c.24 0 .44-.17.47-.41l.36-2.54c.59-.24 1.13-.56 1.62-.94l2.39.96c.22.08.47 0 .59-.22l1.92-3.32c.12-.22.07-.47-.12-.61l-2.01-1.58zM12 15.6c-1.98 0-3.6-1.62-3.6-3.6s1.62-3.6 3.6-3.6 3.6 1.62 3.6 3.6-1.62 3.6-3.6 3.6z";
    private static final String ICON_LOCK = "M18 8h-1V6c0-2.76-2.24-5-5-5S7 3.24 7 6v2H6c-1.1 0-2 .9-2 2v10c0 1.1.9 2 2 2h12c1.1 0 2-.9 2-2V10c0-1.1-.9-2-2-2zm-6 9c-1.1 0-2-.9-2-2s.9-2 2-2 2 .9 2 2-.9 2-2 2zm3.1-9H8.9V6c0-1.71 1.39-3.1 3.1-3.1 1.71 0 3.1 1.39 3.1 3.1v2z";
    
    // FXML injected components
    @FXML private ListView<SSHKey> keyListView;
    @FXML private ListView<SSHHost> hostListView;
    @FXML private VBox detailPane;
    @FXML private Label detailTitle;
    @FXML private VBox detailContent;
    @FXML private ComboBox<TerminalService.TerminalType> terminalComboBox;
    @FXML private Button refreshButton;
    @FXML private Button newKeyButton;
    @FXML private Button newHostButton;

    // Services
    private SSHKeyService keyService;
    private SSHConfigService configService;
    private TerminalService terminalService;

    // Data
    private ObservableList<SSHKey> keys;
    private ObservableList<SSHHost> hosts;

    // Currently selected items
    private SSHKey selectedKey;
    private SSHHost selectedHost;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        // Initialize services
        keyService = new SSHKeyService();
        configService = new SSHConfigService();
        terminalService = new TerminalService();

        // Initialize data lists
        keys = FXCollections.observableArrayList();
        hosts = FXCollections.observableArrayList();

        // Setup list views
        setupKeyListView();
        setupHostListView();

        // Setup terminal combo box
        setupTerminalComboBox();

        // Load data
        refreshData();

        // Clear detail pane initially
        showWelcomeMessage();
    }

    /**
     * Create an SVG icon with proper styling.
     */
    private Region createIcon(String svgPath, String colorClass) {
        SVGPath path = new SVGPath();
        path.setContent(svgPath);
        path.getStyleClass().add("svg-icon");
        path.getStyleClass().add(colorClass);
        
        Region region = new Region();
        region.setShape(path);
        region.setMinSize(16, 16);
        region.setMaxSize(16, 16);
        region.getStyleClass().add("icon-region");
        region.getStyleClass().add(colorClass);
        
        return region;
    }

    /**
     * Create a text-based icon (fallback).
     */
    private Label createTextIcon(String symbol, String colorClass) {
        Label icon = new Label(symbol);
        icon.getStyleClass().add("text-icon");
        icon.getStyleClass().add(colorClass);
        return icon;
    }

    /**
     * Setup the key list view with custom cell factory.
     */
    private void setupKeyListView() {
        keyListView.setItems(keys);
        keyListView.setCellFactory(lv -> new ListCell<SSHKey>() {
            @Override
            protected void updateItem(SSHKey key, boolean empty) {
                super.updateItem(key, empty);
                if (empty || key == null) {
                    setText(null);
                    setGraphic(null);
                } else {
                    HBox cell = new HBox(10);
                    cell.setAlignment(Pos.CENTER_LEFT);
                    cell.getStyleClass().add("list-cell-content");
                    
                    // Use circle icon with key symbol
                    StackPane iconContainer = new StackPane();
                    Circle circle = new Circle(14);
                    circle.getStyleClass().add("icon-circle-key");
                    Label iconLabel = new Label("K");
                    iconLabel.getStyleClass().add("icon-letter");
                    iconContainer.getChildren().addAll(circle, iconLabel);
                    
                    VBox textContainer = new VBox(2);
                    Label name = new Label(key.getName());
                    name.getStyleClass().add("list-item-name");
                    
                    Label typeLabel = new Label(key.getType() != null ? key.getType() : "Unknown");
                    typeLabel.getStyleClass().add("list-item-subtitle");
                    
                    textContainer.getChildren().addAll(name, typeLabel);
                    
                    Region spacer = new Region();
                    HBox.setHgrow(spacer, Priority.ALWAYS);
                    
                    // Status indicator
                    Circle statusDot = new Circle(4);
                    statusDot.getStyleClass().add(key.hasPassphrase() ? "status-protected" : "status-unprotected");
                    
                    cell.getChildren().addAll(iconContainer, textContainer, spacer, statusDot);
                    setGraphic(cell);
                }
            }
        });

        keyListView.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                hostListView.getSelectionModel().clearSelection();
                selectedKey = newVal;
                selectedHost = null;
                showKeyDetails(newVal);
            }
        });
    }

    /**
     * Setup the host list view with custom cell factory.
     */
    private void setupHostListView() {
        hostListView.setItems(hosts);
        hostListView.setCellFactory(lv -> new ListCell<SSHHost>() {
            @Override
            protected void updateItem(SSHHost host, boolean empty) {
                super.updateItem(host, empty);
                if (empty || host == null) {
                    setText(null);
                    setGraphic(null);
                } else {
                    HBox cell = new HBox(10);
                    cell.setAlignment(Pos.CENTER_LEFT);
                    cell.getStyleClass().add("list-cell-content");
                    
                    // Use circle icon with server symbol
                    StackPane iconContainer = new StackPane();
                    Circle circle = new Circle(14);
                    circle.getStyleClass().add("icon-circle-host");
                    Label iconLabel = new Label("S");
                    iconLabel.getStyleClass().add("icon-letter");
                    iconContainer.getChildren().addAll(circle, iconLabel);
                    
                    VBox textContainer = new VBox(2);
                    Label name = new Label(host.getName());
                    name.getStyleClass().add("list-item-name");
                    
                    String subtitle = host.getHostName() != null ? host.getHostName() : host.getName();
                    if (host.getUser() != null) {
                        subtitle = host.getUser() + "@" + subtitle;
                    }
                    Label subtitleLabel = new Label(subtitle);
                    subtitleLabel.getStyleClass().add("list-item-subtitle");
                    
                    textContainer.getChildren().addAll(name, subtitleLabel);
                    
                    cell.getChildren().addAll(iconContainer, textContainer);
                    setGraphic(cell);
                }
            }
        });

        hostListView.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                keyListView.getSelectionModel().clearSelection();
                selectedHost = newVal;
                selectedKey = null;
                showHostDetails(newVal);
            }
        });

        // Double-click to connect
        hostListView.setOnMouseClicked(event -> {
            if (event.getButton() == MouseButton.PRIMARY && event.getClickCount() == 2) {
                SSHHost host = hostListView.getSelectionModel().getSelectedItem();
                if (host != null) {
                    connectToHost(host);
                }
            }
        });
    }

    /**
     * Setup terminal type combo box.
     */
    private void setupTerminalComboBox() {
        terminalComboBox.setItems(FXCollections.observableArrayList(
            terminalService.getAvailableTerminals()
        ));
        terminalComboBox.setValue(terminalService.getPreferredTerminal());
        terminalComboBox.setOnAction(e -> {
            terminalService.setPreferredTerminal(terminalComboBox.getValue());
        });
    }

    /**
     * Refresh all data from disk.
     */
    @FXML
    public void refreshData() {
        keys.clear();
        hosts.clear();

        keys.addAll(keyService.getAllKeys());
        hosts.addAll(configService.getAllHosts());

        showWelcomeMessage();
    }

    /**
     * Show welcome message in detail pane.
     */
    private void showWelcomeMessage() {
        detailTitle.setText("SSH Key Manager");
        detailContent.getChildren().clear();

        VBox welcome = new VBox(20);
        welcome.setAlignment(Pos.CENTER);
        welcome.setPadding(new Insets(50));

        // Lock icon circle
        StackPane iconContainer = new StackPane();
        Circle circle = new Circle(40);
        circle.getStyleClass().add("welcome-icon-circle");
        Label iconLabel = new Label("SSH");
        iconLabel.getStyleClass().add("welcome-icon-text");
        iconContainer.getChildren().addAll(circle, iconLabel);

        Label text = new Label("Select a key or host from the sidebar");
        text.getStyleClass().add("welcome-text");

        Label hint = new Label("Double-click a host to connect instantly");
        hint.getStyleClass().add("hint-text");

        // Stats
        HBox stats = new HBox(30);
        stats.setAlignment(Pos.CENTER);
        stats.setPadding(new Insets(20, 0, 0, 0));
        
        VBox keysStat = createStatBox(String.valueOf(keys.size()), "Keys");
        VBox hostsStat = createStatBox(String.valueOf(hosts.size()), "Hosts");
        
        stats.getChildren().addAll(keysStat, hostsStat);

        welcome.getChildren().addAll(iconContainer, text, hint, stats);
        detailContent.getChildren().add(welcome);
    }

    /**
     * Create a stat box for dashboard display.
     */
    private VBox createStatBox(String value, String label) {
        VBox box = new VBox(5);
        box.setAlignment(Pos.CENTER);
        box.getStyleClass().add("stat-box");
        box.setPadding(new Insets(15, 25, 15, 25));
        
        Label valueLabel = new Label(value);
        valueLabel.getStyleClass().add("stat-value");
        
        Label labelNode = new Label(label);
        labelNode.getStyleClass().add("stat-label");
        
        box.getChildren().addAll(valueLabel, labelNode);
        return box;
    }

    /**
     * Show SSH key details.
     */
    private void showKeyDetails(SSHKey key) {
        detailTitle.setText("Key Details");
        detailContent.getChildren().clear();

        VBox container = new VBox(20);
        container.setPadding(new Insets(20));

        // Key info card
        VBox infoCard = new VBox(15);
        infoCard.getStyleClass().add("info-card");
        infoCard.setPadding(new Insets(20));

        // Header with icon
        HBox header = new HBox(15);
        header.setAlignment(Pos.CENTER_LEFT);
        
        StackPane iconContainer = new StackPane();
        Circle circle = new Circle(24);
        circle.getStyleClass().add("icon-circle-key-large");
        Label iconLabel = new Label("K");
        iconLabel.getStyleClass().add("icon-letter-large");
        iconContainer.getChildren().addAll(circle, iconLabel);
        
        VBox headerText = new VBox(3);
        Label nameLabel = new Label(key.getName());
        nameLabel.getStyleClass().add("card-title");
        Label typeLabel = new Label(key.getType() != null ? key.getType() : "Unknown");
        typeLabel.getStyleClass().add("card-subtitle");
        headerText.getChildren().addAll(nameLabel, typeLabel);
        
        header.getChildren().addAll(iconContainer, headerText);
        infoCard.getChildren().add(header);
        
        // Separator
        Separator sep = new Separator();
        sep.getStyleClass().add("card-separator");
        infoCard.getChildren().add(sep);

        // Details grid
        GridPane grid = new GridPane();
        grid.setHgap(20);
        grid.setVgap(12);

        int row = 0;
        
        if (key.getKeySize() > 0) {
            addDetailRow(grid, row++, "Size", key.getKeySize() + " bits");
        }
        
        addDetailRow(grid, row++, "Fingerprint", key.getFingerprint());
        
        if (key.getCreatedAt() != null) {
            addDetailRow(grid, row++, "Modified", 
                key.getCreatedAt().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")));
        }
        
        // Status badges
        HBox statusRow = new HBox(10);
        statusRow.setPadding(new Insets(10, 0, 0, 0));
        
        Label passLabel = new Label(key.hasPassphrase() ? "Protected" : "No passphrase");
        passLabel.getStyleClass().add(key.hasPassphrase() ? "badge-success" : "badge-warning");
        
        Label pubLabel = new Label(key.hasPublicKey() ? "Public key available" : "No public key");
        pubLabel.getStyleClass().add(key.hasPublicKey() ? "badge-info" : "badge-muted");
        
        statusRow.getChildren().addAll(passLabel, pubLabel);

        infoCard.getChildren().addAll(grid, statusRow);
        container.getChildren().add(infoCard);

        // Action buttons
        HBox buttons = new HBox(10);
        buttons.setPadding(new Insets(10, 0, 0, 0));

        Button copyButton = new Button("Copy Public Key");
        copyButton.getStyleClass().addAll("action-button", "primary-button");
        copyButton.setDisable(!key.hasPublicKey());
        copyButton.setOnAction(e -> copyPublicKey(key));

        Button deleteButton = new Button("Delete Key");
        deleteButton.getStyleClass().addAll("action-button", "danger-button");
        deleteButton.setOnAction(e -> deleteKey(key));

        buttons.getChildren().addAll(copyButton, deleteButton);
        container.getChildren().add(buttons);

        // Public key content (if available)
        if (key.hasPublicKey() && key.getPublicKeyContent() != null) {
            VBox pubKeySection = new VBox(10);
            pubKeySection.setPadding(new Insets(10, 0, 0, 0));

            Label pubKeyLabel = new Label("Public Key");
            pubKeyLabel.getStyleClass().add("section-label");

            TextArea pubKeyArea = new TextArea(key.getPublicKeyContent());
            pubKeyArea.setEditable(false);
            pubKeyArea.setWrapText(true);
            pubKeyArea.setPrefRowCount(3);
            pubKeyArea.getStyleClass().add("code-area");

            pubKeySection.getChildren().addAll(pubKeyLabel, pubKeyArea);
            container.getChildren().add(pubKeySection);
        }

        detailContent.getChildren().add(container);
    }

    /**
     * Show SSH host details.
     */
    private void showHostDetails(SSHHost host) {
        detailTitle.setText("Host Details");
        detailContent.getChildren().clear();

        VBox container = new VBox(20);
        container.setPadding(new Insets(20));

        // Host info card
        VBox infoCard = new VBox(15);
        infoCard.getStyleClass().add("info-card");
        infoCard.setPadding(new Insets(20));

        // Header with icon
        HBox header = new HBox(15);
        header.setAlignment(Pos.CENTER_LEFT);
        
        StackPane iconContainer = new StackPane();
        Circle circle = new Circle(24);
        circle.getStyleClass().add("icon-circle-host-large");
        Label iconLabel = new Label("S");
        iconLabel.getStyleClass().add("icon-letter-large");
        iconContainer.getChildren().addAll(circle, iconLabel);
        
        VBox headerText = new VBox(3);
        Label nameLabel = new Label(host.getName());
        nameLabel.getStyleClass().add("card-title");
        String subtitle = host.getHostName() != null ? host.getHostName() : host.getName();
        Label subtitleLabel = new Label(subtitle);
        subtitleLabel.getStyleClass().add("card-subtitle");
        headerText.getChildren().addAll(nameLabel, subtitleLabel);
        
        header.getChildren().addAll(iconContainer, headerText);
        infoCard.getChildren().add(header);
        
        // Separator
        Separator sep = new Separator();
        sep.getStyleClass().add("card-separator");
        infoCard.getChildren().add(sep);

        // Details grid
        GridPane grid = new GridPane();
        grid.setHgap(20);
        grid.setVgap(12);

        int row = 0;

        addDetailRow(grid, row++, "User", host.getUser() != null ? host.getUser() : "default");
        addDetailRow(grid, row++, "Port", String.valueOf(host.getPort()));
        
        if (host.getIdentityFile() != null) {
            addDetailRow(grid, row++, "Identity File", host.getIdentityFile());
        }
        
        if (host.getProxyJump() != null) {
            addDetailRow(grid, row++, "ProxyJump", host.getProxyJump());
        }

        infoCard.getChildren().add(grid);
        container.getChildren().add(infoCard);

        // SSH Command preview
        VBox cmdSection = new VBox(10);

        Label cmdLabel = new Label("SSH Command");
        cmdLabel.getStyleClass().add("section-label");

        TextField cmdField = new TextField(host.buildSSHCommand());
        cmdField.setEditable(false);
        cmdField.getStyleClass().add("code-field");

        cmdSection.getChildren().addAll(cmdLabel, cmdField);
        container.getChildren().add(cmdSection);

        // Action buttons
        HBox buttons = new HBox(10);
        buttons.setPadding(new Insets(10, 0, 0, 0));

        Button connectButton = new Button("Connect");
        connectButton.getStyleClass().addAll("action-button", "success-button");
        connectButton.setOnAction(e -> connectToHost(host));

        Button editButton = new Button("Edit");
        editButton.getStyleClass().add("action-button");
        editButton.setOnAction(e -> editHost(host));

        Button deleteButton = new Button("Delete");
        deleteButton.getStyleClass().addAll("action-button", "danger-button");
        deleteButton.setOnAction(e -> deleteHost(host));

        buttons.getChildren().addAll(connectButton, editButton, deleteButton);
        container.getChildren().add(buttons);

        detailContent.getChildren().add(container);
    }

    /**
     * Add a detail row to the grid.
     */
    private void addDetailRow(GridPane grid, int row, String label, String value) {
        Label labelNode = new Label(label);
        labelNode.getStyleClass().add("detail-label");

        Label valueNode = new Label(value);
        valueNode.getStyleClass().add("detail-value");
        valueNode.setWrapText(true);

        grid.add(labelNode, 0, row);
        grid.add(valueNode, 1, row);
    }

    /**
     * Copy public key to clipboard.
     */
    private void copyPublicKey(SSHKey key) {
        String content = keyService.getPublicKeyContent(key);
        if (content != null) {
            Clipboard clipboard = Clipboard.getSystemClipboard();
            ClipboardContent clipboardContent = new ClipboardContent();
            clipboardContent.putString(content);
            clipboard.setContent(clipboardContent);

            showToast("Public key copied to clipboard");
        }
    }

    /**
     * Delete an SSH key.
     */
    private void deleteKey(SSHKey key) {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Delete Key");
        confirm.setHeaderText("Delete " + key.getName() + "?");
        confirm.setContentText("This will permanently delete both private and public key files. This action cannot be undone.");

        Optional<ButtonType> result = confirm.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            if (keyService.deleteKey(key)) {
                refreshData();
                showToast("Key deleted successfully");
            } else {
                showError("Failed to delete key");
            }
        }
    }

    /**
     * Connect to an SSH host.
     */
    private void connectToHost(SSHHost host) {
        System.out.println("Connecting to host: " + host.getName() + " with terminal: " + terminalService.getPreferredTerminal());
        if (terminalService.connect(host)) {
            // Terminal opened successfully - no popup needed as the terminal is visible
            System.out.println("Terminal launched successfully");
        } else {
            showError("Failed to launch terminal. Please check if the terminal is installed.");
        }
    }

    /**
     * Show dialog to create a new SSH key.
     */
    @FXML
    public void showNewKeyDialog() {
        Dialog<SSHKey> dialog = new Dialog<>();
        dialog.setTitle("Generate New SSH Key");
        dialog.initModality(Modality.APPLICATION_MODAL);

        // Dialog content
        GridPane grid = new GridPane();
        grid.setHgap(15);
        grid.setVgap(15);
        grid.setPadding(new Insets(25));

        TextField nameField = new TextField();
        nameField.setPromptText("e.g., my_new_key");
        nameField.setPrefWidth(250);

        ComboBox<String> typeCombo = new ComboBox<>();
        typeCombo.getItems().addAll("ED25519", "RSA", "ECDSA");
        typeCombo.setValue("ED25519");
        typeCombo.setPrefWidth(250);

        ComboBox<Integer> bitsCombo = new ComboBox<>();
        bitsCombo.getItems().addAll(2048, 4096);
        bitsCombo.setValue(4096);
        bitsCombo.setDisable(true);
        bitsCombo.setPrefWidth(250);

        typeCombo.setOnAction(e -> {
            bitsCombo.setDisable(!typeCombo.getValue().equals("RSA"));
        });

        PasswordField passphraseField = new PasswordField();
        passphraseField.setPromptText("Optional passphrase");
        passphraseField.setPrefWidth(250);

        TextField commentField = new TextField();
        commentField.setPromptText("e.g., user@hostname");
        commentField.setPrefWidth(250);

        grid.add(new Label("Key Name:"), 0, 0);
        grid.add(nameField, 1, 0);
        grid.add(new Label("Type:"), 0, 1);
        grid.add(typeCombo, 1, 1);
        grid.add(new Label("Bits (RSA only):"), 0, 2);
        grid.add(bitsCombo, 1, 2);
        grid.add(new Label("Passphrase:"), 0, 3);
        grid.add(passphraseField, 1, 3);
        grid.add(new Label("Comment:"), 0, 4);
        grid.add(commentField, 1, 4);

        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        // Style the OK button
        Button okButton = (Button) dialog.getDialogPane().lookupButton(ButtonType.OK);
        okButton.setText("Generate");

        dialog.setResultConverter(buttonType -> {
            if (buttonType == ButtonType.OK) {
                String name = nameField.getText().trim();
                if (!name.isEmpty()) {
                    boolean success = keyService.generateKey(
                        name,
                        typeCombo.getValue(),
                        bitsCombo.getValue(),
                        passphraseField.getText(),
                        commentField.getText()
                    );
                    if (success) {
                        showToast("Key generated successfully");
                        refreshData();
                    } else {
                        showError("Failed to generate key");
                    }
                }
            }
            return null;
        });

        dialog.showAndWait();
    }

    /**
     * Show dialog to create a new SSH host.
     */
    @FXML
    public void showNewHostDialog() {
        showHostEditDialog(null);
    }

    /**
     * Edit an existing host.
     */
    private void editHost(SSHHost host) {
        showHostEditDialog(host);
    }

    /**
     * Show host edit/create dialog.
     */
    private void showHostEditDialog(SSHHost existingHost) {
        Dialog<SSHHost> dialog = new Dialog<>();
        dialog.setTitle(existingHost == null ? "Add New Host" : "Edit Host");
        dialog.initModality(Modality.APPLICATION_MODAL);

        GridPane grid = new GridPane();
        grid.setHgap(15);
        grid.setVgap(15);
        grid.setPadding(new Insets(25));

        TextField nameField = new TextField();
        nameField.setPromptText("e.g., my-server");
        nameField.setPrefWidth(250);

        TextField hostnameField = new TextField();
        hostnameField.setPromptText("e.g., 192.168.1.100");
        hostnameField.setPrefWidth(250);

        TextField userField = new TextField();
        userField.setPromptText("e.g., root");
        userField.setPrefWidth(250);

        Spinner<Integer> portSpinner = new Spinner<>(1, 65535, 22);
        portSpinner.setEditable(true);
        portSpinner.setPrefWidth(250);

        ComboBox<SSHKey> identityCombo = new ComboBox<>();
        identityCombo.getItems().add(null);
        identityCombo.getItems().addAll(keys);
        identityCombo.setPromptText("Select a key (optional)");
        identityCombo.setPrefWidth(250);

        // Pre-fill if editing
        if (existingHost != null) {
            nameField.setText(existingHost.getName());
            nameField.setDisable(true);
            hostnameField.setText(existingHost.getHostName());
            userField.setText(existingHost.getUser());
            portSpinner.getValueFactory().setValue(existingHost.getPort());
        }

        grid.add(new Label("Host Alias:"), 0, 0);
        grid.add(nameField, 1, 0);
        grid.add(new Label("Hostname/IP:"), 0, 1);
        grid.add(hostnameField, 1, 1);
        grid.add(new Label("User:"), 0, 2);
        grid.add(userField, 1, 2);
        grid.add(new Label("Port:"), 0, 3);
        grid.add(portSpinner, 1, 3);
        grid.add(new Label("Identity File:"), 0, 4);
        grid.add(identityCombo, 1, 4);

        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        Button okButton = (Button) dialog.getDialogPane().lookupButton(ButtonType.OK);
        okButton.setText(existingHost == null ? "Add Host" : "Save");

        dialog.setResultConverter(buttonType -> {
            if (buttonType == ButtonType.OK) {
                String name = nameField.getText().trim();
                if (!name.isEmpty()) {
                    SSHHost host = new SSHHost(name);
                    host.setHostName(hostnameField.getText().trim());
                    host.setUser(userField.getText().trim());
                    host.setPort(portSpinner.getValue());

                    SSHKey selectedKey = identityCombo.getValue();
                    if (selectedKey != null) {
                        host.setIdentityFile(selectedKey.getPrivateKeyPath().toString());
                    }

                    boolean success;
                    if (existingHost != null) {
                        success = configService.updateHost(existingHost.getName(), host);
                    } else {
                        success = configService.addHost(host);
                    }

                    if (success) {
                        showToast(existingHost == null ? "Host added" : "Host updated");
                        refreshData();
                    } else {
                        showError("Failed to save host");
                    }
                }
            }
            return null;
        });

        dialog.showAndWait();
    }

    /**
     * Delete an SSH host.
     */
    private void deleteHost(SSHHost host) {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Delete Host");
        confirm.setHeaderText("Delete " + host.getName() + "?");
        confirm.setContentText("This will remove the host from your SSH config.");

        Optional<ButtonType> result = confirm.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            if (configService.deleteHost(host.getName())) {
                refreshData();
                showToast("Host deleted");
            } else {
                showError("Failed to delete host");
            }
        }
    }

    /**
     * Show settings dialog.
     */
    @FXML
    public void showSettingsDialog() {
        Dialog<Void> dialog = new Dialog<>();
        dialog.setTitle("Settings");
        dialog.initModality(Modality.APPLICATION_MODAL);

        VBox content = new VBox(20);
        content.setPadding(new Insets(25));
        content.setPrefWidth(400);

        // SSH Directory
        VBox sshDirSection = new VBox(8);
        Label sshDirLabel = new Label("SSH Directory");
        sshDirLabel.getStyleClass().add("settings-label");
        
        HBox sshDirRow = new HBox(10);
        TextField sshDirField = new TextField(keyService.getSshDirectory().toString());
        sshDirField.setEditable(false);
        sshDirField.setPrefWidth(280);
        
        Button browseBtn = new Button("Browse");
        browseBtn.setOnAction(e -> {
            DirectoryChooser chooser = new DirectoryChooser();
            chooser.setTitle("Select SSH Directory");
            chooser.setInitialDirectory(keyService.getSshDirectory().toFile());
            File dir = chooser.showDialog(dialog.getOwner());
            if (dir != null) {
                sshDirField.setText(dir.getAbsolutePath());
            }
        });
        
        sshDirRow.getChildren().addAll(sshDirField, browseBtn);
        sshDirSection.getChildren().addAll(sshDirLabel, sshDirRow);

        // Terminal preference
        VBox terminalSection = new VBox(8);
        Label terminalLabel = new Label("Preferred Terminal");
        terminalLabel.getStyleClass().add("settings-label");
        
        ComboBox<TerminalService.TerminalType> terminalPref = new ComboBox<>();
        terminalPref.setItems(FXCollections.observableArrayList(terminalService.getAvailableTerminals()));
        terminalPref.setValue(terminalService.getPreferredTerminal());
        terminalPref.setPrefWidth(340);
        
        terminalSection.getChildren().addAll(terminalLabel, terminalPref);

        // About section
        VBox aboutSection = new VBox(8);
        aboutSection.setPadding(new Insets(20, 0, 0, 0));
        
        Separator sep = new Separator();
        
        Label aboutLabel = new Label("About");
        aboutLabel.getStyleClass().add("settings-label");
        
        Label versionLabel = new Label("SSH Key Manager v1.0.0");
        versionLabel.getStyleClass().add("settings-text");
        
        Label authorLabel = new Label("Built with JavaFX 21");
        authorLabel.getStyleClass().add("settings-text-muted");
        
        aboutSection.getChildren().addAll(sep, aboutLabel, versionLabel, authorLabel);

        content.getChildren().addAll(sshDirSection, terminalSection, aboutSection);

        dialog.getDialogPane().setContent(content);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        dialog.setResultConverter(buttonType -> {
            if (buttonType == ButtonType.OK) {
                terminalService.setPreferredTerminal(terminalPref.getValue());
                terminalComboBox.setValue(terminalPref.getValue());
            }
            return null;
        });

        dialog.showAndWait();
    }

    /**
     * Show a toast notification (non-blocking).
     */
    private void showToast(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("SSH Key Manager");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    /**
     * Show an error message.
     */
    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Error");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
