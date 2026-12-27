package com.prajwal.apextrader.repository;

import com.prajwal.apextrader.model.Order;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderRepository extends JpaRepository<Order, Long> {
}
