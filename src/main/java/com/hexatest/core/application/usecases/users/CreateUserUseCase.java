package com.hexatest.core.application.usecases.users;

import com.hexatest.core.application.ports.input.ICreateUserUseCase;
import com.hexatest.core.application.ports.output.UserRepository;
import com.hexatest.core.domain.users.User;
import java.util.UUID;

public class CreateUserUseCase implements ICreateUserUseCase {

    private final UserRepository userRepository;

    public CreateUserUseCase(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public User execute(String name) {
        User user = new User(UUID.randomUUID().toString(), name);
        userRepository.create(user);
        return user;
    }
}
