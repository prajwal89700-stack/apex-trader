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

        assertEquals(0, book.matchOrders().size());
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

        assertEquals(2, book.matchOrders().size());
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

        assertEquals(2, book.matchOrders().size());
        assertNull(book.getBestBuyPrice());
        assertNull(book.getBestSellPrice());
    }

    @Test
    public void fifoMatchesOlderOrderFirstAtSamePrice() {
        OrderBook book = new OrderBook();
        Order buy1 = new Order();
        buy1.setSide("BUY");
        buy1.setPrice(new BigDecimal("520.00"));
        buy1.setQuantity(3);
        buy1.setStatus("OPEN");
        Order buy2 = new Order();
        buy2.setSide("BUY");
        buy2.setPrice(new BigDecimal("520.00"));
        buy2.setQuantity(3);
        buy2.setStatus("OPEN");
        Order sell = new Order();
        sell.setSide("SELL");
        sell.setPrice(new BigDecimal("520.00"));
        sell.setQuantity(4);
        sell.setStatus("OPEN");
        book.addOrder(buy1);
        book.addOrder(buy2);
        book.addOrder(sell);

        assertEquals(3, book.matchOrders().size());
        assertEquals(0, buy1.getQuantity());
        assertEquals("FILLED", buy1.getStatus());
        assertEquals(2, buy2.getQuantity());
        assertEquals("PARTIAL", buy2.getStatus());
        assertEquals(0, sell.getQuantity());
        assertEquals("FILLED", sell.getStatus());

    }
}