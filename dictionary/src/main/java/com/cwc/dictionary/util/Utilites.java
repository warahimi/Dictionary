package com.cwc.dictionary.util;

import com.cwc.dictionary.dto.WordResponse;
import com.cwc.dictionary.entity.WordEntry;

import java.util.List;
import java.util.Map;

public class Utilites {
    public static WordResponse wordEntryToWordResponse(WordEntry wordEntry)
    {
//        private String word;                 // normalized lower-case
//        private String definition;           // concise, learner-friendly
//        private String partOfSpeech;         // "noun", "verb", ...
//        private List<String> synonyms;
//        private List<String> antonyms;
//        private List<String> collocations;   // "make a decision", "strong tea"
//        private List<String> phrases;        // idioms/phrasal verbs using the word
//        private Map<String,String> morphology; // e.g., {"plural":"mice","past":"went"}
//        private List<String> examples;
        return WordResponse.builder()
                .word(wordEntry.getWord())
                .definition(wordEntry.getDefinition())
                .partOfSpeech(wordEntry.getPartOfSpeech())
                .synonyms(wordEntry.getSynonyms())
                .antonyms(wordEntry.getAntonyms())
                .collocations(wordEntry.getCollocations())
                .phrases(wordEntry.getPhrases())
                .morphology(wordEntry.getMorphology())
                .examples(wordEntry.getExamples())
                .build();
    }
}
