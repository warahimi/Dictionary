package com.cwc.dictionary.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

@Entity
@Table(name = "word_entries", indexes = {
        @Index(name = "ux_word_unique", columnList = "word", unique = true)
})
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WordEntry {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 128)
    private String word; // normalized lower-case

    @Column(columnDefinition = "TEXT")
    private String definition;

    private String partOfSpeech;

    @ElementCollection
    @CollectionTable(name = "word_synonyms", joinColumns = @JoinColumn(name = "word_id"))
    @Column(name = "synonym")
    private List<String> synonyms;

    @ElementCollection
    @CollectionTable(name = "word_antonyms", joinColumns = @JoinColumn(name = "word_id"))
    @Column(name = "antonym")
    private List<String> antonyms;

    @ElementCollection
    @CollectionTable(name = "word_collocations", joinColumns = @JoinColumn(name = "word_id"))
    @Column(name = "collocation")
    private List<String> collocations;

    @ElementCollection
    @CollectionTable(name = "word_phrases", joinColumns = @JoinColumn(name = "word_id"))
    @Column(name = "phrase")
    private List<String> phrases;

    @ElementCollection
    @CollectionTable(name = "word_morphology", joinColumns = @JoinColumn(name = "word_id"))
    @MapKeyColumn(name = "form")
    @Column(name = "value")
    private Map<String, String> morphology;

    @ElementCollection
    @CollectionTable(name = "word_examples", joinColumns = @JoinColumn(name = "word_id"))
    @Column(name = "example", columnDefinition = "TEXT")
    private List<String> examples;
}

