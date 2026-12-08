package com.mgonzalz.feedback1;

import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.mgonzalz.feedback1.models.Product;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    // Definimos un ArrayList de productos
    private ArrayList<Product> products = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        // Recuperamos vistas del layout
        View main = findViewById(R.id.main);
        View btnAddProduct = findViewById(R.id.btnAddProduct);

        // Recuperamos el padding definido en el XML
        int paddingLeft = main.getPaddingLeft();
        int paddingTop = main.getPaddingTop();
        int paddingRight = main.getPaddingRight();
        int paddingBottom = main.getPaddingBottom();

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(paddingLeft + systemBars.left, paddingTop + systemBars.top, paddingRight + systemBars.right, paddingBottom + systemBars.bottom);
            return insets;
        });

        // Añadir evento al botón de manera dinámica
        btnAddProduct.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Creación de un producto de prueba
                Product product = new Product(1, "Manzanas", "Fruta", "ic_apple", false, 0.50, 4);
                products.add(product);
                Toast.makeText(MainActivity.this, product.getName() + ": " + String.format("%.2f", product.getTotalPrice()) + " €", Toast.LENGTH_SHORT).show();
            }
        });
    }
}