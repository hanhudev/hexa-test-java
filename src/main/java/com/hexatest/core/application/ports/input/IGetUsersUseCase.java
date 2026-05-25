package com.hexatest.core.application.ports.input;

import com.hexatest.core.domain.users.User;
import java.util.List;

public interface IGetUsersUseCase {
    List<User> execute();
}
