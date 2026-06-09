package com.code.kata.service;


import com.code.kata.model.Cart;
import com.code.kata.model.Item;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * ShoppingCartServiceImpl
 *
 * @author papan.yongmalwong
 * @version ShoppingCartServiceImpl.java v1.0 2026-04-02
 */
public class ShoppingCartServiceImpl implements ShoppingCartService {

    private static final Logger LOGGER = LoggerFactory.getLogger(ShoppingCartServiceImpl.class);

    private ConcurrentMap<Integer /* cartId */, Cart> carts = new ConcurrentHashMap<>();

    private AtomicInteger cartIdSeqGenerator = new AtomicInteger(1);

    @Override
    public Cart createCart(int customerId) {

        // optimistic lock

        int cartId = cartIdSeqGenerator.getAndIncrement();
        return carts.computeIfAbsent(cartId, id -> new Cart(id, customerId));
    }

    @Override
    public boolean addItem(int cartId, int productId, String productName, BigDecimal productPrice) {

        Cart cart = carts.get(cartId);
        if (cart == null) {
            LOGGER.warn("cart[cartId={}] not found", cartId);
            return false;
        }

        Item item = new Item(productId, productName, productPrice);
        LOGGER.warn("cart[cartId={}] found, adding item: {} {} {}", cartId, productId, productName, productPrice);
        cart.getItems().add(item);
        return true;
    }

    @Override
    public List<Item> getCartItems(int cartId) {
        Cart cart = carts.get(cartId);
        if (cart == null) {
            LOGGER.error("cart[cartId={}] not created yet, cannot get cart items", cartId);
            throw new IllegalStateException("cart not created yet");
        }

        return cart.getItems();
    }

    @Override
    public BigDecimal getTotal(int cartId) {
        Cart cart = carts.get(cartId);
        if (cart == null) {
            LOGGER.error("cart[cartId={}] not created yet, cannot get total", cartId);
            throw new IllegalStateException("cart not created yet");
        }
        return cart.getItems().stream().map(Item::getProductPrice).reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
