package com.example.flashlearnapp.models;
import java.io.Serializable;

public class Flashcard implements Serializable {
    public String question, answer, imagePath;
    public Flashcard(String q, String a, String imgPath) {
        this.question = q;
        this.answer = a;
        this.imagePath = imgPath;
    }
}