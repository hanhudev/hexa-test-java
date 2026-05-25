package com.hexatest.core.application.ports.output;

import com.hexatest.core.domain.users.User;
import java.util.List;

public interface UserRepository {
    List<User> findAll();
    void create(User user);
}
