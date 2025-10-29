package com.cwc.dictionary.controller;


import com.cwc.dictionary.dto.WordResponse;
import com.cwc.dictionary.service.DictionaryService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/dictionary")
@RequiredArgsConstructor
public class DictionaryController {

    private final DictionaryService dictionaryService;

    /**
     * GET /api/dictionary/define?word=abandon
     * Accepts the word via query param and returns a structured definition object.
     */
    @GetMapping("/define")
    public WordResponse define(@RequestParam String word) {
        return dictionaryService.define(word);
    }
}
