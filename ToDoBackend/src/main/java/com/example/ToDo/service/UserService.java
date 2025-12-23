package com.example.ToDo.service;

import com.example.ToDo.models.Todo;
import com.example.ToDo.models.User;
import com.example.ToDo.repository.TodoRepository;
import com.example.ToDo.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserService {
    @Autowired
    private UserRepository userRepository;

    public User createUser(User user){
        return userRepository.save(user);
    }

    public  User getUserById(Long id){
        return userRepository.findById(id).orElseThrow(() -> new RuntimeException("No User foundedd"));
    }

    public List<User> getUsers() {
        return userRepository.findAll();
    }

    public User updateUser(User user) {
        return userRepository.save(user);
    }

    public void deleteUserById(Long id) {
        userRepository.delete(getUserById(id));
    }

}
