package com.example.Backend_hackthon.Controller;

import com.example.Backend_hackthon.Entity.Users;
import com.example.Backend_hackthon.UserRepo.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/GreenScore")
@CrossOrigin(origins = "http://localhost:3000")
public class UserController {

    @Autowired
    private UserRepository userRepository;

    // -------------------- LOGIN --------------------
    @PostMapping("/login")
    public ResponseEntity<Map<String, String>> performLogin(@RequestBody Users request) {
        String email = request.getEmail();
        String password = request.getPassword();

        Optional<Users> userOpt = userRepository.findByEmail(email);

        if (userOpt.isEmpty()) {
            return ResponseEntity.status(404).body(Map.of("message", "User does not exist"));
        }

        Users user = userOpt.get();

        if (!user.getPassword().equals(password)) {
            return ResponseEntity.status(401).body(Map.of("message", "Incorrect password"));
        }

        return ResponseEntity.status(200).body(Map.of("message", "Login successful"));
    }

    // -------------------- REGISTER --------------------
    @PostMapping("/register")
    public ResponseEntity<Map<String, String>> registerUser(@RequestBody Users request) {

        // Check if user with the given email already exists
        boolean userExists = userRepository.findByEmail(request.getEmail()).isPresent();
        if (userExists) {
            return ResponseEntity
                    .status(409)
                    .body(Map.of("message", "❌ User already exists with this email"));
        }

        // Create new user
        Users newUser = new Users();
        newUser.setName(request.getName());
        newUser.setEmail(request.getEmail());
        newUser.setPassword(request.getPassword()); // Plain-text password
        newUser.setScore(0);

        // Save user to DB
        userRepository.save(newUser);

        // Return success response
        return ResponseEntity
                .status(201)
                .body(Map.of("message", "✅ User registered successfully"));
    }


    // -------------------- GET USER BY ID --------------------
    @GetMapping("/Users/{id}")
    public ResponseEntity<Map<String, Object>> getUserById(@PathVariable Long id) {
        Optional<Users> userOpt = userRepository.findById(id);

        if (userOpt.isEmpty()) {
            return ResponseEntity.status(404).body(Map.of("message", "User not found"));
        }

        Users user = userOpt.get();

        Map<String, Object> response = Map.of(
                "id", user.getId(),
                "name", user.getName(),
                "email", user.getEmail(),
                "score", user.getScore()
        );

        return ResponseEntity.status(200).body(response);
    }

    // -------------------- ALL USERS --------------------
    @GetMapping("/allUsers")
    public ResponseEntity<List<Users>> getAllUsers() {
        List<Users> users = userRepository.findAll();
        return ResponseEntity.ok(users);
    }

    // -------------------- TOP SCORE USERS --------------------
    @GetMapping("/topScore")
    public ResponseEntity<List<Map<String, Object>>> getTopUsers() {

        List<Users> users = userRepository.findTop10ByOrderByScoreDesc();
        List<Map<String, Object>> response = new ArrayList<>();

        for (Users user : users) {
            Map<String, Object> map = new HashMap<>();
            map.put("id", user.getId());
            map.put("name", user.getName());
            map.put("email", user.getEmail());
            map.put("score", user.getScore());
            response.add(map);
        }

        return ResponseEntity.ok(response);
    }

    // -------------------- CALCULATE ECO POINTS --------------------
    private int calculateEcoPoints(String text) {

        Map<String, Integer> ECO_KEYWORDS = Map.ofEntries(
                Map.entry("tree", 20), Map.entry("trees", 20),
                Map.entry("planted", 20), Map.entry("planting", 20),

                Map.entry("recycle", 15), Map.entry("recycled", 15),
                Map.entry("recycling", 15), Map.entry("reuse", 10),

                Map.entry("bicycle", 10), Map.entry("cycle", 10),
                Map.entry("cycling", 10),

                Map.entry("public transport", 10),
                Map.entry("bus", 8), Map.entry("train", 8), Map.entry("metro", 8),

                Map.entry("save water", 12),
                Map.entry("water saving", 12), Map.entry("water", 5),

                Map.entry("solar", 25), Map.entry("solar energy", 25),
                Map.entry("solar panel", 25),

                Map.entry("cleaning", 15), Map.entry("cleaned", 15),
                Map.entry("clean", 10),

                Map.entry("eco", 10), Map.entry("eco friendly", 15),
                Map.entry("environment", 10), Map.entry("environmental", 10),
                Map.entry("green", 10),

                Map.entry("compost", 12), Map.entry("composting", 12),

                Map.entry("organic", 10), Map.entry("biodegradable", 15),
                Map.entry("renewable", 15),

                Map.entry("energy saving", 20),
                Map.entry("electric vehicle", 25), Map.entry("ev", 20),

                Map.entry("plant", 15),
                Map.entry("gardening", 10), Map.entry("garden", 10),

                Map.entry("no plastic", 20),
                Map.entry("avoid plastic", 18),
                Map.entry("plastic free", 20),

                Map.entry("paper bag", 10), Map.entry("cloth bag", 10),

                Map.entry("carpool", 12),
                Map.entry("community cleaning", 20),
                Map.entry("lake cleaning", 25),
                Map.entry("tree plantation", 30),

                Map.entry("rainwater harvesting", 30),
                Map.entry("wildlife protection", 20),
                Map.entry("energy conservation", 20)
        );

        int total = 0;

        for (var entry : ECO_KEYWORDS.entrySet()) {
            if (text.contains(entry.getKey())) {
                total += entry.getValue();
            }
        }

        return total;
    }

    // -------------------- CALCULATE SCORE --------------------
    @PostMapping("/calculateScore/{id}")
    public ResponseEntity<Map<String, Object>> calculateScore(
            @PathVariable Long id,
            @RequestBody Map<String, String> requestBody) {

        Optional<Users> optionalUser = userRepository.findById(id);

        if (optionalUser.isEmpty()) {
            return ResponseEntity.status(404).body(Map.of("message", "User not found"));
        }

        Users user = optionalUser.get();
        String input = requestBody.get("text").toLowerCase();

        long previousScore = user.getScore();
        long newScore = calculateEcoPoints(input);

        long finalScore = (previousScore + newScore) / 2;

        user.setScore(finalScore);
        userRepository.save(user);

        Map<String, Object> response = new HashMap<>();
        response.put("previousScore", previousScore);
        response.put("newScore", newScore);
        response.put("finalScore", finalScore);

        return ResponseEntity.ok(response);
    }
}
