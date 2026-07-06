package com.myanatomy.sandboxpro.controller;

import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.io.InputStream;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/colleges")
@CrossOrigin(origins = "*")
public class CollegeController {

    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * Get list of all states
     */
    @GetMapping("/states")
    public ResponseEntity<List<String>> getStates() {
        List<String> states = Arrays.asList(
            "Andaman and Nicobar Islands",
            "Andhra Pradesh",
            "Arunachal Pradesh",
            "Assam",
            "Bihar",
            "Chandigarh",
            "Chhattisgarh",
            "Dadra and Nagar Haveli",
            "Daman and Diu",
            "Delhi",
            "Goa",
            "Gujarat",
            "Haryana",
            "Himachal Pradesh",
            "Jammu and Kashmir",
            "Jharkhand",
            "Karnataka",
            "Kerala",
            "Madhya Pradesh",
            "Maharashtra",
            "Manipur",
            "Meghalaya",
            "Mizoram",
            "Nagaland",
            "Odisha",
            "Puducherry",
            "Punjab",
            "Rajasthan",
            "Sikkim",
            "Tamil Nadu",
            "Telangana",
            "Tripura",
            "Uttar Pradesh",
            "Uttarakhand",
            "West Bengal"
        );
        return ResponseEntity.ok(states);
    }

    /**
     * Get colleges by state
     */
    @GetMapping("/by-state/{state}")
    public ResponseEntity<List<Map<String, String>>> getCollegesByState(@PathVariable String state) {
        try {
            String fileName = convertStateToFileName(state);
            String resourcePath = "static/datasets/data/states/" + fileName + ".json";
            
            Resource resource = new ClassPathResource(resourcePath);
            
            if (!resource.exists()) {
                return ResponseEntity.ok(Collections.emptyList());
            }
            
            InputStream inputStream = resource.getInputStream();
            JsonNode jsonNode = objectMapper.readTree(inputStream);
            
            List<Map<String, String>> colleges = new ArrayList<>();
            
            if (jsonNode.isArray()) {
                for (JsonNode node : jsonNode) {
                    Map<String, String> college = new HashMap<>();
                    college.put("id", node.path("aicte_id").asText());
                    college.put("name", node.path("institute_name").asText());
                    college.put("district", node.path("district").asText());
                    college.put("type", node.path("institution_type").asText());
                    college.put("address", node.path("address").asText());
                    colleges.add(college);
                }
            }
            
            // Sort by name
            colleges.sort(Comparator.comparing(c -> c.get("name")));
            
            return ResponseEntity.ok(colleges);
            
        } catch (IOException e) {
            e.printStackTrace();
            return ResponseEntity.ok(Collections.emptyList());
        }
    }

    /**
     * Search colleges across all states
     */
    @GetMapping("/search")
    public ResponseEntity<List<Map<String, String>>> searchColleges(
            @RequestParam String query,
            @RequestParam(required = false) String state) {
        
        try {
            List<Map<String, String>> allColleges = new ArrayList<>();
            
            if (state != null && !state.isEmpty()) {
                // Search in specific state
                ResponseEntity<List<Map<String, String>>> response = getCollegesByState(state);
                allColleges = response.getBody();
            } else {
                // Search across all states
                ResponseEntity<List<Map<String, String>>> response = getAllColleges();
                allColleges = response.getBody();
            }
            
            // Filter by search query
            if (allColleges == null) {
                allColleges = new ArrayList<>();
            }
            
            String searchQuery = query.toLowerCase().trim();
            List<Map<String, String>> filteredColleges = allColleges.stream()
                .filter(college -> college.get("name").toLowerCase().contains(searchQuery))
                .limit(50) // Limit results to 50 for performance
                .collect(Collectors.toList());
            
            return ResponseEntity.ok(filteredColleges);
            
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.ok(Collections.emptyList());
        }
    }

    /**
     * Get all colleges from institutions.json
     */
    @GetMapping("/all")
    public ResponseEntity<List<Map<String, String>>> getAllColleges() {
        try {
            String resourcePath = "static/datasets/data/institutions.json";
            Resource resource = new ClassPathResource(resourcePath);
            
            if (!resource.exists()) {
                return ResponseEntity.ok(Collections.emptyList());
            }
            
            InputStream inputStream = resource.getInputStream();
            JsonNode jsonNode = objectMapper.readTree(inputStream);
            
            List<Map<String, String>> colleges = new ArrayList<>();
            
            if (jsonNode.isArray()) {
                for (JsonNode node : jsonNode) {
                    Map<String, String> college = new HashMap<>();
                    college.put("id", node.path("aicte_id").asText());
                    college.put("name", node.path("institute_name").asText());
                    college.put("district", node.path("district").asText());
                    college.put("type", node.path("institution_type").asText());
                    college.put("address", node.path("address").asText());
                    colleges.add(college);
                }
            }
            
            // Sort by name
            colleges.sort(Comparator.comparing(c -> c.get("name")));
            
            return ResponseEntity.ok(colleges);
            
        } catch (IOException e) {
            e.printStackTrace();
            return ResponseEntity.ok(Collections.emptyList());
        }
    }

    /**
     * Convert state name to file name format
     */
    private String convertStateToFileName(String state) {
        return state.toLowerCase()
                .replace(" ", "-")
                .replace("&", "and");
    }
}
