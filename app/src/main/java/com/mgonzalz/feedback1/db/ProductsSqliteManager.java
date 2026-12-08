package com.mgonzalz.feedback1.db;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.mgonzalz.feedback1.models.Product;

import java.util.ArrayList;
import java.util.List;

public class ProductsSqliteManager extends SQLiteOpenHelper {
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

    // Definir las consultas SQL de la BBDD
    private interface SQLQueries {
        String CREATE_TABLE_PRODUCTS =
                "CREATE TABLE " + TABLE_PRODUCTS + " (" +
                        COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        COLUMN_NAME + " TEXT NOT NULL, " +
                        COLUMN_CATEGORY + " TEXT NOT NULL, " +
                        COLUMN_IMAGE + " TEXT, " +
                        COLUMN_PURCHASED + " INTEGER NOT NULL DEFAULT 0, " +
                        COLUMN_PRICE + " REAL NOT NULL, " +
                        COLUMN_QUANTITY + " INTEGER NOT NULL)";

        String SELECT_PRODUCTS =
                "SELECT * FROM " + TABLE_PRODUCTS;
    }

    /* Cuando una actividad necesita trabajar con la base de datos, llama a este método para obtener un gestor
    En caso de que ya existe devuelve el mismo gestor. Sino crea uno.
    */
    public static ProductsSqliteManager getDbManager(Context context) {
        if (dbManager == null) {
            dbManager = new ProductsSqliteManager(
                    context.getApplicationContext()
            );
        }
        return dbManager;
    }

    // Constructor de la clase (equiv. __init__ en Python) prepara al gestor
    private ProductsSqliteManager(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    // Crear la tabla de productos
    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(SQLQueries.CREATE_TABLE_PRODUCTS);
    }

    // Actualizar la tabla de productos
    @Override
    public void onUpgrade(SQLiteDatabase db,
                          int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_PRODUCTS);
        onCreate(db);
    }

    // Añadir un producto a la base de datos
    public void addProduct(Product product) {
        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues(); // Diccionario de valores dónde clave es el nombre de la columna y valor el valor a guardar

        values.put(COLUMN_NAME, product.getName());
        values.put(COLUMN_CATEGORY, product.getCategory());
        values.put(COLUMN_IMAGE, product.getImage());
        values.put(COLUMN_PURCHASED, product.isPurchased() ? 1 : 0);
        values.put(COLUMN_PRICE, product.getPrice());
        values.put(COLUMN_QUANTITY, product.getQuantity());

        long id = db.insertOrThrow(TABLE_PRODUCTS, null, values);

        product.setId((int) id);
    }

    // Obtener todos los productos de la base de datos
    public List<Product> getAllProducts() {
        List<Product> productsList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(SQLQueries.SELECT_PRODUCTS, null); // Ejecutamos la consulta SQL

        if (cursor.moveToFirst()) { // Recorremos el cursor para obtener todos los productos
            do {
                Product product = new Product(
                        cursor.getInt(0),
                        cursor.getString(1),
                        cursor.getString(2),
                        cursor.getString(3),
                        cursor.getInt(4) == 1,
                        cursor.getDouble(5),
                        cursor.getInt(6)
                );
                productsList.add(product);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return productsList;
    }

    // Obtener un producto de la base de datos
    public Product getProduct(int id) {
        Product product = null;
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_PRODUCTS, null, COLUMN_ID + "=?", new String[]{String.valueOf(id)}, null, null, null);

        if (cursor.moveToFirst()) {
            product = new Product(
                    cursor.getInt(0),
                    cursor.getString(1),
                    cursor.getString(2),
                    cursor.getString(3),
                    cursor.getInt(4) == 1,
                    cursor.getDouble(5),
                    cursor.getInt(6)
            );
        }

        cursor.close();
        return product;
    }

    // Modificar un producto de la base de datos
    public int updateProduct(Product product) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();

        values.put(COLUMN_NAME, product.getName());
        values.put(COLUMN_CATEGORY, product.getCategory());
        values.put(COLUMN_IMAGE, product.getImage());
        values.put(COLUMN_PURCHASED, product.isPurchased() ? 1 : 0);
        values.put(COLUMN_PRICE, product.getPrice());
        values.put(COLUMN_QUANTITY, product.getQuantity());

        return db.update(TABLE_PRODUCTS, values, COLUMN_ID + "=?", new String[]{String.valueOf(product.getId())});
    }

    // Eliminar un producto de la base de datos
    public void deleteProduct(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_PRODUCTS, COLUMN_ID + "=?", new String[]{String.valueOf(id)});
    }
}
