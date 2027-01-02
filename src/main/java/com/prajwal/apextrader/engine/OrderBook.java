package com.prajwal.apextrader.engine;

import com.prajwal.apextrader.model.Order;
import com.prajwal.apextrader.model.Trade;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.*;

@Component
public class OrderBook {
    private final TreeMap<BigDecimal, Queue<Order>> buyOrders = new TreeMap<>(Collections.reverseOrder());
    private final TreeMap<BigDecimal, Queue<Order>> sellOrders = new TreeMap<>();

    public synchronized void addOrder(Order order) {
        if ("BUY".equalsIgnoreCase(order.getSide())) {
            buyOrders.computeIfAbsent(order.getPrice(), k -> new LinkedList<>()).add(order);
        } else if ("SELL".equalsIgnoreCase(order.getSide())) {
            sellOrders.computeIfAbsent(order.getPrice(), k -> new LinkedList<>()).add(order);
        }
    }


    public synchronized BigDecimal getBestBuyPrice() {
        if (buyOrders.isEmpty()) {
            return null;
        }
        return buyOrders.firstKey();
    }

    public synchronized BigDecimal getBestSellPrice() {
        if (sellOrders.isEmpty()) {
            return null;
        }
        return sellOrders.firstKey();
    }

    public List<Order> matchOrders() {
        return matchOrders(new ArrayList<>());
    }


    public synchronized List<Order> matchOrders(List<Trade> executedTrades) {

        Set<Order> updatedOrders = new LinkedHashSet<>();
        while (buyOrders.size() > 0 && sellOrders.size() > 0) {
            BigDecimal bestBuyPrice = getBestBuyPrice();
            BigDecimal bestSellPrice = getBestSellPrice();
            if (bestBuyPrice.compareTo(bestSellPrice) < 0) {
                break;
            }
            Queue<Order> buyQueue = buyOrders.get(bestBuyPrice);
            Queue<Order> sellQueue = sellOrders.get(bestSellPrice);
            Order buyOrder = buyQueue.peek();
            Order sellOrder = sellQueue.peek();
            int matchedQty = Math.min(buyOrder.getQuantity(), sellOrder.getQuantity());
            Trade trade = new Trade();
            trade.setBuyOrderId(buyOrder.getId());
            trade.setSellOrderId(sellOrder.getId());
            trade.setSymbol(buyOrder.getSymbol());
            trade.setPrice(sellOrder.getPrice());
            trade.setQuantity(matchedQty);
            trade.setExecutedAt(OffsetDateTime.now());
            executedTrades.add(trade);
            updatedOrders.add(buyOrder);
            updatedOrders.add(sellOrder);
            buyOrder.setQuantity(buyOrder.getQuantity() - matchedQty);
            sellOrder.setQuantity(sellOrder.getQuantity() - matchedQty);
            if (buyOrder.getQuantity() == 0) {
                buyOrder.setStatus("FILLED");
                buyQueue.poll();
            } else {
                buyOrder.setStatus("PARTIAL");
            }
            if (sellOrder.getQuantity() == 0) {
                sellOrder.setStatus("FILLED");
                sellQueue.poll();
            } else {
                sellOrder.setStatus("PARTIAL");
            }
            if (buyQueue.isEmpty()) {
                buyOrders.remove(bestBuyPrice);
            }
            if (sellQueue.isEmpty()) {
                sellOrders.remove(bestSellPrice);
            }
        }
        return new ArrayList<>(updatedOrders);
    }

    public synchronized boolean removeOrder(Order order) {
        TreeMap<BigDecimal, Queue<Order>> book = new TreeMap<>();
        if (order == null || order.getId() == null || order.getPrice() == null) {
            return false;
        }
        if ("BUY".equalsIgnoreCase(order.getSide())) {
            book = buyOrders;
        }
        if ("SELL".equalsIgnoreCase(order.getSide())) {
            book = sellOrders;
        }

        Queue<Order> queue = book.get(order.getPrice());
        if (queue == null) {
            return false;
        }

        boolean removed = queue.removeIf(o -> order.getId().equals(o.getId()));
        if (queue.isEmpty()) {
            book.remove(order.getPrice());
        }
        return removed;
    }
}
