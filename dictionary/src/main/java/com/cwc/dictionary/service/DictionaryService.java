package com.cwc.dictionary.service;


import com.cwc.dictionary.dto.WordResponse;
import com.cwc.dictionary.entity.WordEntry;
import com.cwc.dictionary.repository.WordEntryRepository;
import com.cwc.dictionary.util.Utilites;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.openai.OpenAiChatOptions;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

/**
 * DictionaryService
 * - Normalizes the input word.
 * - Calls OpenAI via Spring AI (1.0.3 style: Prompt + OpenAiChatOptions).
 * - Expects STRICT JSON and maps it into WordResponse.
 *
 * NOTE:
 *  - DB cache logic is intentionally omitted here (add your repo as needed).
 *  - Keep temperature low for consistent, JSON-friendly output.
 */
@Service
@RequiredArgsConstructor
public class DictionaryService {

    private final ChatClient chatClient;                 // injected via @Bean or auto-config
    private final WordEntryRepository repository;         // for DB caching (not implemented here)
    private final ObjectMapper objectMapper = new ObjectMapper(); // Jackson mapper

    /**
     * Public entrypoint used by the controller.
     * @param rawWord user-supplied word (any casing/spacing)
     * @return structured WordResponse
     */
    public WordResponse define(String rawWord) {
        String word = normalize(rawWord);

        // TODO: cache-first: check DB by `word` and return if fresh.
        if(repository.findByWord(word).isPresent()) {
            // fetch from DB and map to WordResponse
            Optional<WordEntry> wordEntry = repository.findByWord(word);
            // return mapped WordResponse
            System.out.println("###############              Fetching from DB for word: " + word+" #######################################");
            return Utilites.wordEntryToWordResponse(wordEntry.get());
        }

        // Call model for fresh data.
        WordEntry ai = fetchFromOpenAI(word);
        System.out.println("###############              Fetching from Open AI for word: " + word+" #######################################");

        // TODO: upsert into DB here.
        repository.save(ai);

        return Utilites.wordEntryToWordResponse(ai);
    }

    /** Normalize input: trim + lowercase for canonical lookups. */
    private String normalize(String s) {
        return s == null ? "" : s.trim().toLowerCase(Locale.ROOT);
    }

    /**
     * Calls OpenAI (gpt-4o) and requests STRICT JSON that maps to WordResponse:
     *   fields: word, definition, partOfSpeech, synonyms, antonyms,
     *           collocations, phrases, morphology, frequency, examples
     */
    private WordEntry fetchFromOpenAI(String word) {
        // --- System message: define the contract and style. ---
        String system = """
            You are a concise English dictionary engine for learners.
            Return STRICT JSON ONLY (no markdown, no comments, no backticks).
            The JSON MUST have exactly these fields (and nothing else):
            - word: string (lowercase)
            - definition: prove the word meaning / definition: string (simple, learner-friendly, 2–4 sentences)
            - partOfSpeech: string (e.g., "noun", "verb", "adjective")
            - synonyms: array of unique strings (3–7 items, short single words)
            - antonyms: array of unique strings (0–5 items, short single words)
            - collocations: array of short natural pairings/phrases (2–6 items), e.g., "make a decision"
            - phrases: array for idioms/phrasal verbs containing the word (0–5 items)
            - morphology: object of short key→value inflected forms (e.g., {"plural":"mice"} or {"past":"went"})
            - examples: array of 3–5 short sentences.
            Keep all strings short and clean. Respond with JSON only.
            """;

        // --- User message: provide the target word and extra constraints. ---
        String user = """
            word: "%s"
            Requirements:
            - Keep the definition concrete and simple.
            - Prefer everyday synonyms; avoid obscure terms.
            - Provide natural, short examples.
            - Do not include markdown. Return JSON only.
            """.formatted(word);

        // --- Build messages list (Spring AI 1.0.3 style). ---
        List<Message> messages = List.of(
                new SystemMessage(system),
                new UserMessage(user)
        );

        // --- Per-call options (model, temperature, tokens). ---
        OpenAiChatOptions options = OpenAiChatOptions.builder()
                .model("gpt-4o")
                .temperature(0.2)
                .maxTokens(700)
                .build();

        // --- Create Prompt and call the model. ---
        Prompt prompt = new Prompt(messages, options);
        String raw = chatClient
                .prompt(prompt)
                .call()
                .content();

        // --- Safety: if the model wrapped JSON in ``` fences, strip them. ---
        String json = stripMarkdownFence(raw);

        // --- Map JSON -> WordResponse, enforcing sane defaults. ---
        try {
            WordResponse wr = objectMapper.readValue(json, WordResponse.class);

            // Ensure invariants: normalized word and non-null collections/maps.
            return WordEntry.builder()
                    .word(nonEmptyOr(word, toLowerOrNull(wr.getWord())))
                    .definition(defaultString(wr.getDefinition()))
                    .partOfSpeech(defaultString(wr.getPartOfSpeech()))
                    .synonyms(defaultList(wr.getSynonyms()))
                    .antonyms(defaultList(wr.getAntonyms()))
                    .collocations(defaultList(wr.getCollocations()))
                    .phrases(defaultList(wr.getPhrases()))
                    .morphology(defaultMap(wr.getMorphology()))
                    .examples(defaultList(wr.getExamples()))
                    .build();

        } catch (Exception e) {
            // In production: log the raw content and consider a fallback response.
            throw new IllegalStateException("Failed to parse model JSON for word: " + word, e);
        }
    }

    // ---------- helpers ----------

    /** Remove surrounding ``` or ```json fences if present. */
    private String stripMarkdownFence(String s) {
        if (s == null) return "";
        String t = s.trim();
        if (t.startsWith("```")) {
            int nl = t.indexOf('\n');
            if (nl > 0) {
                t = t.substring(nl + 1);
            }
        }
        if (t.endsWith("```")) {
            int last = t.lastIndexOf("```");
            if (last >= 0) {
                t = t.substring(0, last).trim();
            }
        }
        return t.trim();
    }

    private String defaultString(String s)
    {
        return s == null ? "" : s;
    }
    private List<String> defaultList(List<String> v)
    {
        return v == null ? List.of() : v;
    }
    private Map<String,String> defaultMap(Map<String,String> v)
    {
        return v == null ? Map.of() : v;
    }

    private String toLowerOrNull(String s)
    {
        return (s == null) ? null : s.toLowerCase(Locale.ROOT);
    }

    private String nonEmptyOr(String fallback, String candidate)
    {
        return (candidate == null || candidate.isBlank()) ? fallback : candidate;
    }
}
