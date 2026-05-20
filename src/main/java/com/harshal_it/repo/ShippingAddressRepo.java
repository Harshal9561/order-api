package com.harshal_it.repo;

import com.harshal_it.entity.ShippingEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ShippingAddressRepo extends JpaRepository<ShippingEntity,Long> {
}
