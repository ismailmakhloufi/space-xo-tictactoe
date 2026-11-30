package com.example.myapplication;

import java.util.List;
import java.util.Map;

public class GeoMap {
    public final String name;
    public final String answerHint;
    public final List<String> rowCriteria;
    public final List<String> colCriteria;
    public final List<Integer> rowImages;
    public final List<Integer> colImages;
    // Key encoded as "row,col"
    public final Map<String, List<String>> correctAnswers;

    public GeoMap(String name, String answerHint,
                  List<String> rowCriteria, List<String> colCriteria,
                  List<Integer> rowImages, List<Integer> colImages,
                  Map<String, List<String>> correctAnswers) {
        this.name = name;
        this.answerHint = answerHint;
        this.rowCriteria = rowCriteria;
        this.colCriteria = colCriteria;
        this.rowImages = rowImages;
        this.colImages = colImages;
        this.correctAnswers = correctAnswers;
    }
}
