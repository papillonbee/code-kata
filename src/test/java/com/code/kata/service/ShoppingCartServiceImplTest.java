package com.code.kata.service;


import com.code.kata.model.Cart;
import com.code.kata.model.Item;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;

import java.math.BigDecimal;
import java.util.List;

/**
 * ShoppingCartServiceImplTest
 *
 * @author papan.yongmalwong
 * @version ShoppingCartServiceImplTest.java v1.0 2026-04-02
 */
public class ShoppingCartServiceImplTest {

    private ShoppingCartService shoppingCartService;

    @Before
    public void beforeEach() {
        shoppingCartService = new ShoppingCartServiceImpl();
    }

    @Test
    public void createCartSuccess() {
        int customerId = 1;
        Cart cart1 = shoppingCartService.createCart(customerId);
        Cart cart2 = shoppingCartService.createCart(customerId);

        Assert.assertEquals(1, cart1.getCartId());
        Assert.assertEquals(2, cart2.getCartId());
    }

    @Test
    public void addItemToCartSuccess() {
        int customerId = 1;
        Cart cart = shoppingCartService.createCart(customerId);

        int productId = 100;
        String productName = "A";
        BigDecimal productPrice = new BigDecimal("1.23");

        boolean added = shoppingCartService.addItem(cart.getCartId(), productId, productName, productPrice);
        Assert.assertTrue(added);
    }

    @Test
    public void getCartItemsSuccess() {
        int customerId = 1;
        Cart cart = shoppingCartService.createCart(customerId);

        int productId = 100;
        String productName = "A";
        BigDecimal productPrice = new BigDecimal("1.23");

        boolean added = shoppingCartService.addItem(cart.getCartId(), productId, productName, productPrice);
        Assert.assertTrue(added);

        List<Item> items = shoppingCartService.getCartItems(cart.getCartId());
        Assert.assertNotNull(items);
        Assert.assertEquals(1, items.size());

        Item item = items.get(0);
        Assert.assertEquals(productId, item.getProductId());
    }

    @Test
    public void getTotalAmountSuccess() {
        int customerId = 1;
        Cart cart = shoppingCartService.createCart(customerId);

        int productId1 = 100;
        String productName1 = "A";
        BigDecimal productPrice1 = new BigDecimal("1.23");

        int productId2 = 101;
        String productName2 = "B";
        BigDecimal productPrice2 = new BigDecimal("4.56");

        shoppingCartService.addItem(cart.getCartId(), productId1, productName1, productPrice1);
        shoppingCartService.addItem(cart.getCartId(), productId2, productName2, productPrice2);

        BigDecimal totalAmount = shoppingCartService.getTotal(cart.getCartId());
        Assert.assertEquals(new BigDecimal("5.79"), totalAmount);
    }
}
