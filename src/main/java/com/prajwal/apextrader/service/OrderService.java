package com.prajwal.apextrader.service;

import com.prajwal.apextrader.engine.OrderBook;
import com.prajwal.apextrader.model.Order;
import com.prajwal.apextrader.repository.OrderRepository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class OrderService {
    private final OrderRepository orderRepository;
    private final OrderBook orderBook;

    public OrderService(OrderRepository orderRepository, OrderBook orderBook) {
        this.orderRepository = orderRepository;
        this.orderBook = orderBook;
    }

    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }

    public Optional<Order> getOrderById(Long id) {
        return orderRepository.findById(id);
    }

    public Order cancelOrder(Long id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found"));

        if (!"OPEN".equals(order.getStatus())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Only OPEN orders can be cancelled");
        }
        order.setStatus("CANCELLED");
        return orderRepository.save(order);
    }
    @Transactional
    public Order createOrder(Order order) {
        order.setStatus("OPEN");
        order.setCreatedAt(OffsetDateTime.now());
        Order saved = orderRepository.save(order);

        orderBook.addOrder(saved);
        List<Order> updatedOrders = orderBook.matchOrders();
        orderRepository.saveAll(updatedOrders);
        return saved;
    }
}