package com.harshal_it.repo;

import com.harshal_it.entity.OrderEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;


@Repository
public interface OrderRepo extends JpaRepository<OrderEntity,Long> {
   public OrderEntity findByOrderTrackingNo(String orderTackingNo);

    public List<OrderEntity> findByCustomerEmail(String customerEmail);
}
