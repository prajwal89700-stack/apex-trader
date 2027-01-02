package com.prajwal.apextrader.service;


import com.prajwal.apextrader.engine.OrderBook;
import com.prajwal.apextrader.model.Order;
import com.prajwal.apextrader.repository.OrderRepository;
import com.prajwal.apextrader.repository.TradeRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class OrderServiceTest {
    @Mock private OrderRepository orderRepository;
    @Mock private OrderBook orderBook;
    @Mock private TradeRepository tradeRepository;

    @InjectMocks
    private OrderService orderService;

    @Test
    public void cancelOrder_openOrder_setsCancelledAndRemovesFromBook() {
        Order order = new Order();
        order.setId(1L);
        order.setStatus("OPEN");
        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));
        when(orderRepository.save(order)).thenReturn(order);

        Order result = orderService.cancelOrder(1L);

        assertEquals("CANCELLED", result.getStatus());
        verify(orderBook).removeOrder(order);
        verify(orderRepository).save(order);
    }
    @Test
    public void cancelOrder_filledOrder_throwsConflict() {
        Order order = new Order();
        order.setId(2L);
        order.setStatus("FILLED");
        when(orderRepository.findById(2L)).thenReturn(Optional.of(order));

        ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> orderService.cancelOrder(2L));
        assertEquals(HttpStatus.CONFLICT, ex.getStatusCode());
        verify(orderBook, never()).removeOrder(any());
    }
    @Test
    public void cancelOrder_missingOrder_throwsNotFound() {
        when(orderRepository.findById(99L)).thenReturn(Optional.empty());
        ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> orderService.cancelOrder(99L));
        assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
    }
}
