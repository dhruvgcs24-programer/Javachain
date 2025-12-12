package com.javachain.model;


public class Block {
    private String hash;
    private String previousHash;
    private long timestamp;
    private Certificate data;
    private int nonce; // reserved for PoW if needed later

    public Block() {}

    public Block(Certificate data, String previousHash) {
        this.data = data;
        this.previousHash = previousHash;
        this.timestamp = System.currentTimeMillis();
        this.nonce = 0;
        this.hash = calculateHash();
    }

    public String calculateHash() {
        String input = previousHash + Long.toString(timestamp) + Integer.toString(nonce) + data.toDataString();
        return com.javachain.util.HashUtil.sha256(input);
    }

    // getters and setters
    public String getHash() { return hash; }
    public void setHash(String hash) { this.hash = hash; }
    public String getPreviousHash() { return previousHash; }
    public Certificate getData() { return data; }
    public long getTimestamp() { return timestamp; }
    public void setPreviousHash(String previousHash) { this.previousHash = previousHash; }
    public void setData(Certificate data) { this.data = data; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }
    public int getNonce() { return nonce; }
    public void setNonce(int nonce) { this.nonce = nonce; }
}
