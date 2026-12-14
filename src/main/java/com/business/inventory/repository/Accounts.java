package com.business.inventory.repository;

import org.springframework.data.repository.Repository;
import com.business.inventory.entity.User;
import java.util.Optional;

public interface Accounts extends Repository<User,Long> {
    Optional<User> findByUsername(String username);
}
