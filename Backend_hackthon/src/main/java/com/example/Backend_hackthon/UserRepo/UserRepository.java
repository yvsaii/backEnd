package com.example.Backend_hackthon.UserRepo;

import com.example.Backend_hackthon.Entity.Users;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<Users, Long> {

    Optional<Users> findByEmail(String email);

    Optional<Users> findByScore(Long Score);

    Optional<Users> findByPassword(String password);

    List<Users> findTop10ByOrderByScoreDesc();
}
