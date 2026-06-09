package com.code.kata.model;


import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Cart
 *
 * @author papan.yongmalwong
 * @version Cart.java v1.0 2026-04-02
 */
public class Cart {

    private int cartId;

    private int customerId;

    private List<Item> items;

    public Cart(int cartId, int customerId) {
        this.cartId = cartId;
        this.customerId = customerId;
        this.items = new CopyOnWriteArrayList<>();
    }

    public int getCartId() {
        return cartId;
    }

    public int getCustomerId() {
        return customerId;
    }

    public List<Item> getItems() {
        return items;
    }
}
