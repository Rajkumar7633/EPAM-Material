package org.example.StudentRepository;

import org.example.studentEntity.Order;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OrderRepository extends JpaRepository<Order, Long> {

    List<Order> findByProductName(String productName);
}
