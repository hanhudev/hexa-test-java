package com.hexatest.adapters.output.repositories;

import com.hexatest.core.application.ports.output.UserRepository;
import com.hexatest.core.domain.users.User;
import java.util.ArrayList;
import java.util.List;

public class InMemoryUserRepository implements UserRepository {

    private final List<User> users = new ArrayList<>(List.of(
        new User("1", "Hans"),
        new User("2", "Juan")
    ));

    @Override
    public List<User> findAll() {
        return new ArrayList<>(users);
    }

    @Override
    public void create(User user) {
        users.add(user);
    }
}
