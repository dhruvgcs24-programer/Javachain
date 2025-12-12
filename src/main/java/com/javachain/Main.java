package com.javachain;

import com.javachain.core.Blockchain;
import com.javachain.model.Certificate;
import com.javachain.model.Block;

import java.util.List;
import java.util.Scanner;

public class Main {
    private static Blockchain chain = new Blockchain();
    private static Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {
        System.out.println("Welcome to JavaChain - Simple Certificate Registry");
        boolean running = true;
        while (running) {
            printMenu();
            String choice = sc.nextLine().trim();
            switch (choice) {
                case "1": addCertificate(); break;
                case "2": viewAll(); break;
                case "3": verifyCert(); break;
                case "4": validateChain(); break;
                case "5": running = false; break;
                default:
                    System.out.println("Invalid choice");
            }
        }
        System.out.println("Exiting. Goodbye!");
    }

    private static void printMenu() {
        System.out.println("\nSelect:");
        System.out.println("1. Add new certificate (Issuer)");
        System.out.println("2. View all certificates");
        System.out.println("3. Verify certificate by ID");
        System.out.println("4. Validate blockchain integrity");
        System.out.println("5. Exit");
        System.out.print("> ");
    }

    private static void addCertificate() {
        System.out.print("Student name: "); String s = sc.nextLine().trim();
        System.out.print("Course name: "); String c = sc.nextLine().trim();
        System.out.print("Institute name: "); String i = sc.nextLine().trim();
        System.out.print("Grade: "); String g = sc.nextLine().trim();
        System.out.print("Issue date (YYYY-MM-DD): "); String d = sc.nextLine().trim();

        Certificate cert = new Certificate(s, c, i, g, d);
        Block b = chain.addBlock(cert);
        System.out.println("\nCertificate issued!");
        System.out.println("Certificate ID: " + cert.getCertificateId());
        System.out.println("Block hash: " + b.getHash());
    }

    private static void viewAll() {
        List<Block> all = chain.getChain();
        System.out.println("\nAll certificates:");
        for (int i = 0; i < all.size(); i++) {
            Block b = all.get(i);
            System.out.println("\n--- Block #" + i + " ---");
            System.out.println("Hash: " + b.getHash());
            System.out.println("Previous: " + b.getPreviousHash());
            System.out.println("Issued: " + b.getData().toString());
        }
    }

    private static void verifyCert() {
        System.out.print("Enter Certificate ID: ");
        String id = sc.nextLine().trim();
        Block b = chain.findByCertId(id);
        if (b == null) {
            System.out.println("Certificate not found.");
            return;
        }
        System.out.println("\nFound Certificate:");
        System.out.println(b.getData().toString());
        System.out.println("Block hash: " + b.getHash());
        System.out.println("Chain valid: " + (chain.isChainValid() ? "YES" : "NO"));
    }

    private static void validateChain() {
        System.out.println("Blockchain valid: " + (chain.isChainValid() ? "YES" : "NO"));
    }
}
