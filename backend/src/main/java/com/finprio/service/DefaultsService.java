package com.finprio.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import java.io.InputStream;
import java.util.Collections;
import java.util.List;
import java.util.Map;

@Service
public class DefaultsService {

    private final ObjectMapper objectMapper;
    private List<Map<String, Object>> defaultCategories = Collections.emptyList();
    private List<Map<String, Object>> defaultFixedExpenses = Collections.emptyList();
    private List<Map<String, Object>> defaultFixedIncomes = Collections.emptyList();

    public DefaultsService(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @PostConstruct
    public void loadDefaults() {
        defaultCategories = readJsonList("defaults/DefaultCategoeies.json");
        defaultFixedExpenses = readJsonList("defaults/DefaultFixedExpenses.json");
        defaultFixedIncomes = readJsonList("defaults/FixedIncome.json");
    }

    private List<Map<String, Object>> readJsonList(String path) {
        try {
            ClassPathResource resource = new ClassPathResource(path);
            try (InputStream is = resource.getInputStream()) {
                return objectMapper.readValue(is, new TypeReference<List<Map<String, Object>>>() {});
            }
        } catch (Exception ex) {
            throw new IllegalStateException("Failed to load default JSON resource: " + path, ex);
        }
    }

    public List<Map<String, Object>> getDefaultCategories() {
        return defaultCategories;
    }

    public List<Map<String, Object>> getDefaultFixedExpenses() {
        return defaultFixedExpenses;
    }

    public List<Map<String, Object>> getDefaultFixedIncomes() {
        return defaultFixedIncomes;
    }
}
