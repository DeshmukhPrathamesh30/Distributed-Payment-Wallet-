package com.psd.shardedsagaproject.Services;

import com.psd.shardedsagaproject.Entities.User;
import com.psd.shardedsagaproject.Repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;

    public User createUser(User user)
    {
        User newUser = userRepository.save(user);
        return newUser;
    }

    public User getUserById(Long Id)
    {
        return userRepository.findById(Id).orElseThrow(()-> new RuntimeException("User Not Found"));
    }

    public List<User> getUserByName(String name)
    {
        return userRepository.findByNameContainingIgnoreCase(name);
    }
}
