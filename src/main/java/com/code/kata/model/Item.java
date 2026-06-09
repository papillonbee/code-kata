package com.code.kata.model;


import java.math.BigDecimal;

/**
 * Item
 *
 * @author papan.yongmalwong
 * @version Item.java v1.0 2026-04-02
 */
public class Item {

    private int productId;

    private String productName;

    private BigDecimal productPrice;

    public Item(int productId, String productName, BigDecimal productPrice) {
        this.productId = productId;
        this.productName = productName;
        this.productPrice = productPrice;
    }

    public int getProductId() {
        return productId;
    }

    public String getProductName() {
        return productName;
    }

    public BigDecimal getProductPrice() {
        return productPrice;
    }
}
