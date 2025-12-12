package com.javachain.core;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.javachain.model.Block;
import com.javachain.model.Certificate;

import java.io.*;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

public class Blockchain {
    private List<Block> chain = new ArrayList<>();
    private static final String PERSIST_FILE = "blockchain.json";
    private Gson gson = new Gson();

    public Blockchain() {
        // Try load from disk; if not present, create genesis block
        if (!loadFromDisk()) {
            createGenesis();
        }
    }

    private void createGenesis() {
        Certificate genesisCert = new Certificate("GENESIS", "JavaChain", "System", "NA", "1970-01-01");
        Block genesis = new Block(genesisCert, "0");
        chain.add(genesis);
        saveToDisk();
    }

    public synchronized Block addBlock(Certificate cert) {
        String prevHash = chain.get(chain.size()-1).getHash();
        Block b = new Block(cert, prevHash);
        chain.add(b);
        saveToDisk();
        return b;
    }

    public List<Block> getChain() {
        return chain;
    }

    public Block findByCertId(String certId) {
        for (Block b : chain) {
            if (b.getData().getCertificateId().equals(certId)) return b;
        }
        return null;
    }

    public boolean isChainValid() {
        for (int i = 1; i < chain.size(); i++) {
            Block current = chain.get(i);
            Block previous = chain.get(i-1);

            if (!current.getHash().equals(current.calculateHash())) {
                return false;
            }
            if (!current.getPreviousHash().equals(previous.getHash())) {
                return false;
            }
        }
        return true;
    }

    private boolean saveToDisk() {
        try (Writer writer = new FileWriter(PERSIST_FILE)) {
            gson.toJson(chain, writer);
            return true;
        } catch (IOException e) {
            System.err.println("Failed to save chain: " + e.getMessage());
            return false;
        }
    }

    private boolean loadFromDisk() {
        File f = new File(PERSIST_FILE);
        if (!f.exists()) return false;
        try (Reader reader = new FileReader(f)) {
            Type listType = new TypeToken<ArrayList<Block>>(){}.getType();
            List<Block> loaded = gson.fromJson(reader, listType);
            if (loaded != null && !loaded.isEmpty()) {
                this.chain = loaded;
                return true;
            }
        } catch (Exception e) {
            System.err.println("Failed to load chain: " + e.getMessage());
        }
        return false;
    }
}
