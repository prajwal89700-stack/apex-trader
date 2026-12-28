package com.prajwal.apextrader.engine;

import com.prajwal.apextrader.model.Order;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.LinkedList;
import java.util.Queue;
import java.util.TreeMap;

public class OrderBook {
    private final TreeMap<BigDecimal, Queue<Order>> buyOrders = new TreeMap<>(Collections.reverseOrder());
    private final TreeMap<BigDecimal, Queue<Order>> sellOrders = new TreeMap<>();

    public void addOrder(Order order) {
        if ("BUY".equalsIgnoreCase(order.getSide())) {
            buyOrders.computeIfAbsent(order.getPrice(), k -> new LinkedList<>()).add(order);
        } else if ("SELL".equalsIgnoreCase(order.getSide())) {
            sellOrders.computeIfAbsent(order.getPrice(), k -> new LinkedList<>()).add(order);
        }
    }

    public BigDecimal getBestBuyPrice() {
        if (buyOrders.isEmpty()) {
            return null;
        }
        return buyOrders.firstKey();
    }
    public BigDecimal getBestSellPrice() {
        if(sellOrders.isEmpty()) {
            return null;
        }
        return sellOrders.firstKey();
    }
}
