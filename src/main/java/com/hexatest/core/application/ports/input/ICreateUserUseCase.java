package com.hexatest.core.application.ports.input;

import com.hexatest.core.domain.users.User;

public interface ICreateUserUseCase {
    User execute(String name);
}
