package com.cwc.dictionary.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;


@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class WordResponse {
    private String word;                 // normalized lower-case
    private String definition;           // concise, learner-friendly
    private String partOfSpeech;         // "noun", "verb", ...
    private List<String> synonyms;
    private List<String> antonyms;
    private List<String> collocations;   // "make a decision", "strong tea"
    private List<String> phrases;        // idioms/phrasal verbs using the word
    private Map<String,String> morphology; // e.g., {"plural":"mice","past":"went"}
    private List<String> examples;       // 3–5 examples, last one can be cloze
}

