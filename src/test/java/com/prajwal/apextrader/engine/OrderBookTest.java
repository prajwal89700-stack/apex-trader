package com.prajwal.apextrader.engine;

import com.prajwal.apextrader.model.Order;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class OrderBookTest {
    @Test
    public void noMatchWhenBuyLowerThanSell() {
        OrderBook book = new OrderBook();
        Order buy = new Order();
        buy.setSide("BUY");
        buy.setPrice(new BigDecimal("500.00"));
        buy.setQuantity(3);
        buy.setStatus("OPEN");
        Order sell = new Order();
        sell.setSide("SELL");
        sell.setPrice(new BigDecimal("510.00"));
        sell.setQuantity(5);
        sell.setStatus("OPEN");
        book.addOrder(buy);
        book.addOrder(sell);

        assertEquals(0, book.matchOrders());
        assertEquals("OPEN", buy.getStatus());
        assertEquals("OPEN", sell.getStatus());
    }

    @Test
    public void partialFillUpdatesQuantityAndStatus() {
        OrderBook book = new OrderBook();
        Order buy = new Order();
        buy.setSide("BUY");
        buy.setPrice(new BigDecimal("520.00"));
        buy.setQuantity(3);
        buy.setStatus("OPEN");
        Order sell = new Order();
        sell.setSide("SELL");
        sell.setPrice(new BigDecimal("510.00"));
        sell.setQuantity(5);
        sell.setStatus("OPEN");
        book.addOrder(buy);
        book.addOrder(sell);

        assertEquals(3, book.matchOrders());
        assertEquals(0, buy.getQuantity());
        assertEquals("FILLED", buy.getStatus());
        assertEquals(2, sell.getQuantity());
        assertEquals("PARTIAL", sell.getStatus());
    }

    @Test
    public void exactMatchRemovesEmptyPriceBuckets() {
        OrderBook book = new OrderBook();
        Order buy = new Order();
        buy.setSide("BUY");
        buy.setPrice(new BigDecimal("520.00"));
        buy.setQuantity(5);
        buy.setStatus("OPEN");
        Order sell = new Order();
        sell.setSide("SELL");
        sell.setPrice(new BigDecimal("520.00"));
        sell.setQuantity(5);
        sell.setStatus("OPEN");
        book.addOrder(buy);
        book.addOrder(sell);

        assertEquals(5, book.matchOrders());
        assertNull(book.getBestBuyPrice());
        assertNull(book.getBestSellPrice());
    }

}