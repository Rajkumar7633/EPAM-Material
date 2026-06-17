package org.example.StuService;


import org.example.StudentRepository.OrderRepository;
import org.example.studentEntity.Order;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;

import java.util.List;

@Service
public class OrderService {

    @Autowired
    private  OrderRepository orderRepository;

    @PostMapping
    public Order saveOrder(Order order){
        return orderRepository.save(order);
    }

    public List<Order> findByProductName(String name) {
        return orderRepository.findByProductName(name);
    }




}
