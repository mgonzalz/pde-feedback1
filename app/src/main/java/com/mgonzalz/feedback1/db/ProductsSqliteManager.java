package com.mgonzalz.feedback1.db;

public class ProductsSqliteManager {
    private static ProductsSqliteManager dbManager; // Singleton para la conexión a la base de datos desde cualquier parte del código

    private static final String DB_NAME = "products.db";
    private static final int DB_VERSION = 1;
    private static final String TABLE_PRODUCTS = "products";

    private static final String COLUMN_ID = "id";
    private static final String COLUMN_NAME = "name";
    private static final String COLUMN_CATEGORY = "category";
    private static final String COLUMN_IMAGE = "image";
    private static final String COLUMN_PURCHASED = "purchased";
    private static final String COLUMN_PRICE = "price";
    private static final String COLUMN_QUANTITY = "quantity";
}
