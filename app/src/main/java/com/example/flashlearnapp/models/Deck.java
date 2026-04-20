package com.example.flashlearnapp.models;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;

public class Deck implements Serializable {
    public String name;
    public String thumbnailPath = null;
    public String colorHex = "#3498DB"; // Default Blue
    public ArrayList<Flashcard> cards = new ArrayList<>();
    public Deck(String name) { this.name = name; }
    public void shuffle() { Collections.shuffle(cards); }
}