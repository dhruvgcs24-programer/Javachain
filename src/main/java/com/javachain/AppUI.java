package com.javachain;

import com.javachain.core.Blockchain;
import com.javachain.model.Block;
import com.javachain.model.Certificate;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

public class AppUI extends Application {
    // Initializes the blockchain and loads existing data from blockchain.json
    private Blockchain chain = new Blockchain();
    private TextArea logArea = new TextArea();

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("JavaChain - Certificate Registry & Verifier");

        TabPane tabPane = new TabPane();

        // Create the three functional areas of the UI
        Tab issueTab = new Tab("Issue Certificate", createIssuePanel());
        Tab viewTab = new Tab("Blockchain Explorer", createViewPanel());
        Tab searchTab = new Tab("Verify Certificate", createSearchPanel());

        // Disable closing tabs for a cleaner UI
        issueTab.setClosable(false);
        viewTab.setClosable(false);
        searchTab.setClosable(false);

        tabPane.getTabs().addAll(issueTab, viewTab, searchTab);

        // Layout container with a log area at the bottom for system feedback
        VBox mainLayout = new VBox(10, tabPane, new Label("System Activity Log:"), logArea);
        mainLayout.setPadding(new Insets(15));
        logArea.setEditable(false);
        logArea.setPrefHeight(120);
        logArea.setStyle("-fx-font-family: 'Courier New'; -fx-font-size: 12px;");

        Scene scene = new Scene(mainLayout, 700, 750);
        primaryStage.setScene(scene);
        primaryStage.show();
        
        logArea.appendText("System initialized. " + (chain.getChain().size()) + " blocks loaded.\n");
    }

    /**
     * Panel 1: Form to create a new Certificate and mine a Block
     */
    private VBox createIssuePanel() {
        VBox panel = new VBox(12);
        panel.setPadding(new Insets(20));
        panel.setAlignment(Pos.TOP_LEFT);

        TextField nameField = new TextField(); nameField.setPromptText("Student Full Name");
        TextField courseField = new TextField(); courseField.setPromptText("Course Name");
        TextField instField = new TextField(); instField.setPromptText("Issuing Institute");
        TextField gradeField = new TextField(); gradeField.setPromptText("Grade (e.g., A, Distinction)");
        DatePicker datePicker = new DatePicker();
        datePicker.setPromptText("Issue Date");

        Button btnAdd = new Button("Add to Blockchain");
        btnAdd.setPrefWidth(200);
        btnAdd.setStyle("-fx-background-color: #2e7d32; -fx-text-fill: white; -fx-font-weight: bold;");

        btnAdd.setOnAction(e -> {
            if(nameField.getText().isEmpty() || courseField.getText().isEmpty()) {
                logArea.appendText("Error: Student and Course names are required.\n");
                return;
            }
            
            // Create data object
            Certificate cert = new Certificate(
                nameField.getText(), 
                courseField.getText(), 
                instField.getText(), 
                gradeField.getText(), 
                datePicker.getValue() != null ? datePicker.getValue().toString() : "N/A"
            );
            
            // Add to chain and save to disk
            Block b = chain.addBlock(cert);
            
            logArea.appendText("NEW BLOCK ADDED\nID: " + cert.getCertificateId() + "\nHash: " + b.getHash() + "\n---\n");
            
            // Clear inputs
            nameField.clear(); courseField.clear(); instField.clear(); gradeField.clear();
        });

        panel.getChildren().addAll(
            new Label("Register New Achievement"),
            new Separator(),
            new Label("Student Name:"), nameField,
            new Label("Course:"), courseField,
            new Label("Institute:"), instField,
            new Label("Grade:"), gradeField,
            new Label("Date:"), datePicker,
            btnAdd
        );
        return panel;
    }

    /**
     * Panel 2: List of all blocks in the system
     */
    private VBox createViewPanel() {
        VBox panel = new VBox(10);
        panel.setPadding(new Insets(20));

        ListView<String> blockList = new ListView<>();
        Button btnRefresh = new Button("Update Explorer");
        Button btnValidate = new Button("Run Integrity Audit");

        btnRefresh.setOnAction(e -> {
            blockList.getItems().clear();
            for (Block b : chain.getChain()) {
                blockList.getItems().add("Block Timestamp: " + b.getTimestamp() + 
                                         "\nCert ID: " + b.getData().getCertificateId() + 
                                         "\nHash: " + b.getHash());
            }
        });

        btnValidate.setOnAction(e -> {
            // Verifies hashes and previousHash links
            boolean isValid = chain.isChainValid(); 
            Alert alert = new Alert(isValid ? Alert.AlertType.INFORMATION : Alert.AlertType.ERROR);
            alert.setTitle("Security Audit");
            alert.setHeaderText(isValid ? "Blockchain Secured" : "Security Breach!");
            alert.setContentText(isValid ? "All hashes match. The ledger is immutable." : "Chain validation failed! Data has been altered.");
            alert.showAndWait();
        });

        panel.getChildren().addAll(new Label("Blockchain Ledger:"), blockList, btnRefresh, btnValidate);
        return panel;
    }

    /**
     * Panel 3: Search for a specific certificate and verify its status
     */
    private VBox createSearchPanel() {
        VBox panel = new VBox(15);
        panel.setPadding(new Insets(20));

        TextField searchField = new TextField();
        searchField.setPromptText("Paste Certificate ID here (e.g. CERT-...)");

        Button btnSearch = new Button("Verify Certificate");
        btnSearch.setStyle("-fx-background-color: #1565c0; -fx-text-fill: white;");

        TextArea resultDisplay = new TextArea();
        resultDisplay.setEditable(false);
        resultDisplay.setPrefHeight(300);

        btnSearch.setOnAction(e -> {
            String id = searchField.getText().trim();
            // Finds the specific block containing this ID
            Block b = chain.findByCertId(id); 

            if (b != null) {
                // Checks if the whole chain is still valid
                boolean chainValid = chain.isChainValid();
                String status = chainValid ? "✅ AUTHENTICATED" : "❌ DATA CORRUPTED";
                
                resultDisplay.setText("VERIFICATION RESULT: " + status + "\n" +
                                     "======================================\n" +
                                     b.getData().toString() + "\n" +
                                     "======================================\n" +
                                     "Block Hash: " + b.getHash() + "\n" +
                                     "Prev Hash: " + b.getPreviousHash());
            } else {
                resultDisplay.setText("No record found for ID: " + id);
            }
        });

        panel.getChildren().addAll(
            new Label("Enter Certificate ID for Verification:"), 
            searchField, btnSearch, 
            new Label("Details:"), resultDisplay
        );
        return panel;
    }
}
