package com.code.kata.service;


import com.code.kata.model.Cart;
import com.code.kata.model.Item;

import java.math.BigDecimal;
import java.util.List;

/**
 * ShoppingCartService
 *
 * @author papan.yongmalwong
 * @version ShoppingCartService.java v1.0 2026-04-02
 */
public interface ShoppingCartService {

    Cart createCart(int customerId);

    boolean addItem(int cartId, int productId, String productName, BigDecimal productPrice);

    List<Item> getCartItems(int cartId);

    BigDecimal getTotal(int cartId);
}
