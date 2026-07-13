package com.personal.game_review.repositories;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import static org.junit.jupiter.api.Assertions.assertEquals;

@DataJpaTest
public class UserRepositoryTest {

    @Autowired
    private ProfileRepository userRepository;

//    @Test
//    public void findAll_whenUsersExist_returnsAllUsers() {
//        userRepository.save(new User(null, "German", "1234"));
//        userRepository.save(new User(null, "German2", "1234"));
//
//        List<User> result = userRepository.findAll();
//
//        assertEquals(2, result.size());
//    }
}
