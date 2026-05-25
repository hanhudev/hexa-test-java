package com.hexatest.core.application.usecases.users;

import com.hexatest.core.application.ports.input.IGetUsersUseCase;
import com.hexatest.core.application.ports.output.UserRepository;
import com.hexatest.core.domain.users.User;
import java.util.List;

public class GetUsersUseCase implements IGetUsersUseCase {

    private final UserRepository userRepository;

    public GetUsersUseCase(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public List<User> execute() {
        return userRepository.findAll();
    }
}
