package com.harshal_it.repo;

import com.harshal_it.entity.CustomerEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CustomerRepo extends JpaRepository<CustomerEntity,Long> {
   public CustomerEntity findByEmail(String email);
}
