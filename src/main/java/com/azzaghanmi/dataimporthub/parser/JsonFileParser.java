package com.azzaghanmi.dataimporthub.parser;

import com.azzaghanmi.dataimporthub.domain.FileFormat;
import com.azzaghanmi.dataimporthub.domain.ImportContext;
import com.azzaghanmi.dataimporthub.domain.ImportSource;
import com.azzaghanmi.dataimporthub.domain.JsonSource;
import com.azzaghanmi.dataimporthub.domain.ParseOutcome;
import com.azzaghanmi.dataimporthub.domain.ParseOutcome.ParsedRow;
import com.azzaghanmi.dataimporthub.domain.ParseOutcome.RejectedRow;
import org.springframework.stereotype.Component;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import java.util.ArrayList;
import java.util.List;

/**
 * Reads a JSON file that contains an array of objects.
 * Uses Jackson 3 (the JSON library shipped with Spring Boot 4).
 */
@Component
public class JsonFileParser implements FileParser {

    private static final System.Logger LOG = System.getLogger(JsonFileParser.class.getName());

    private final JsonMapper mapper = JsonMapper.builder().build();

    @Override
    public FileFormat supportedFormat() {
        return FileFormat.JSON;
    }

    @Override
    public List<ParseOutcome> parse(ImportSource source) {
        if (!(source instanceof JsonSource(String fileName, String content))) {
            throw new IllegalArgumentException("JsonFileParser can only read JSON sources");
        }
        LOG.log(System.Logger.Level.INFO, () -> ImportContext.label() + " parsing JSON file " + fileName);

        if (content.isBlank()) {
            return List.of();
        }

        JsonNode root;
        try {
            root = mapper.readTree(content);
        } catch (JacksonException e) {
            return List.of(new RejectedRow(1, "invalid JSON: " + e.getOriginalMessage()));
        }

        if (!root.isArray()) {
            return List.of(new RejectedRow(1, "the file must contain an array of objects"));
        }

        List<ParseOutcome> outcomes = new ArrayList<>();
        int index = 0;
        for (JsonNode element : root) {
            index++;
            if (element.isObject() && !element.isEmpty()) {
                outcomes.add(new ParsedRow(index, element.toString()));
            } else {
                outcomes.add(new RejectedRow(index, "element is not a non-empty JSON object"));
            }
        }
        return outcomes;
    }
}
