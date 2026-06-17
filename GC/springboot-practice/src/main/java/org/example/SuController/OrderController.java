package org.example.SuController;


import org.example.StuService.OrderService;
import org.example.studentEntity.Order;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/orders")
public class OrderController {


    @Autowired
    private OrderService orderService;
    @PostMapping
    public Order saveOrder(@RequestBody Order order){
        return orderService.saveOrder(order);
    }

    public List<Order> getByProductName(@PathVariable String name){
        return orderService.findByProductName(name);
    }


}
