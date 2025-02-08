package com.feng.demo.api;

import com.feng.demo.model.User;

import java.util.List;

public interface UserService {
    List<User> getUserByName(String name);
}
