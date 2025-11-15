package com.example.Backend_hackthon.Controller;


import com.example.Backend_hackthon.Entity.Users;
import com.example.Backend_hackthon.UserRepo.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/GreenScore")
public class UserController {

    @Autowired
    private UserRepository userRepository;


//Perfroming Login
    @PostMapping("/login")
    public ResponseEntity<Map<String, String>> performLogin(@RequestBody Users request) {
        String email = request.getEmail();
        String password = request.getPassword();

        Optional<Users> userOpt = userRepository.findByEmail(email);

        if (userOpt.isEmpty()) {
            // User not found → 404
            return ResponseEntity
                    .status(404)
                    .body(Map.of("message", "User does not exist"));
        }

        Users user = userOpt.get();

        if (!user.getPassword().equals(password)) {
            // Wrong password → 401
            return ResponseEntity
                    .status(401)
                    .body(Map.of("message", "Incorrect password"));
        }
        return ResponseEntity
                .status(200)
                .body(Map.of("message", "Login successful"));
    }


//    Performing Registartion

    @PostMapping("/register")
    public ResponseEntity<Map<String, String>> registerUser(@RequestBody Users request) {

        if(userRepository.findByEmail(request.getEmail()).isPresent()) {
            return ResponseEntity
                    .status(409)
                    .body(Map.of("message", "User already exists with this email"));
        }

        Users newUser = new Users();
        newUser.setName(request.getName());
        newUser.setEmail(request.getEmail());
        newUser.setPassword(request.getPassword());

        userRepository.save(newUser);

        return ResponseEntity
                .status(201)  // Created
                .body(Map.of("message", "User registered successfully"));
    }


//    Getting user By Id
    @GetMapping("/Users/{id}")
    public ResponseEntity<Map<String, Object>> getUserById(@PathVariable Long id) {
        Optional<Users> userOpt = userRepository.findById(id);

        if (userOpt.isEmpty()) {
            // User not found → 404
            return ResponseEntity
                    .status(404)
                    .body(Map.of("message", "User not found"));
        }

        Users user = userOpt.get();

        // Prepare response without password
        Map<String, Object> response = Map.of(
                "id", user.getId(),
                "name", user.getName(),
                "email", user.getEmail()
        );

        return ResponseEntity
                .status(200)  // Found
                .body(response);
    }


    @GetMapping("/allUsers")
    public ResponseEntity<List<Users>> getAllUsers() {
        List<Users> users = userRepository.findAll();
        return ResponseEntity.ok(users);
    }


//    Top users Score Display
    @GetMapping("/" +
            "")
    public ResponseEntity<List<Map<String, Object>>> getTopUsers() {
        List<Users> users = userRepository.findTop10ByOrderByScoreDesc();

        // Create response list without using stream
        List<Map<String, Object>> response = new ArrayList<>();

        for (Users user : users) {
            Map<String, Object> userMap = new HashMap<>();
            userMap.put("id", user.getId());
            userMap.put("name", user.getName());
            userMap.put("email", user.getEmail());
            userMap.put("score", user.getScore());

            response.add(userMap);
        }

        return ResponseEntity.status(200).body(response);
    }


}
