package com.mgonzalz.feedback1;

import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.CheckBox;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.mgonzalz.feedback1.models.Product;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    // Definimos un ArrayList de productos
    private ArrayList<Product> products = new ArrayList<>();

    // Componente gráfico dónde se mostrará la lista de productos
    private ListView lvProducts;

    // Definimos un adaptador para la lista de productos para la vista
    private ArrayAdapter<Product> adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        // Recuperamos vistas del layout
        View main = findViewById(R.id.main);
        View btnAddProduct = findViewById(R.id.btnAddProduct);
        lvProducts = findViewById(R.id.lvProducts);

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

        initializeAdapter(); // Método para inicializar el adaptador

        // Añadir evento al botón de manera dinámica
        btnAddProduct.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Creación de un producto de prueba
                Product product = new Product(1, "Manzanas", "Fruta", "ic_apple", false, 0.50, 4);
                products.add(product);
                adapter.notifyDataSetChanged(); // Notifica al adaptador de cambio de datos para que refresque la vista
                Toast.makeText(MainActivity.this, product.getName() + ": " + String.format("%.2f", product.getTotalPrice()) + " €", Toast.LENGTH_SHORT).show();
            }
        });
    }

    // Conexión de la lista de productos con interfaz gráfica
    private void initializeAdapter() {
        // Creación del adaptador con el diseño personalizado
        adapter = new ArrayAdapter<Product>(this, R.layout.item_product, R.id.tvProductName, products) {
            // Sobreescritura del método getView para personalizar la vista
            @NonNull
            @Override
            public View getView(int position, View convertView, ViewGroup parent) {

                View view = super.getView(position, convertView, parent);
                Product product = getItem(position);

                TextView name = view.findViewById(R.id.tvProductName);
                TextView info = view.findViewById(R.id.tvProductInfo);
                TextView price = view.findViewById(R.id.tvProductPrice);
                ImageView image = view.findViewById(R.id.ivProduct);
                CheckBox purchased = view.findViewById(R.id.cbPurchased);

                // Mostrar textos
                name.setText(product.getName());

                info.setText(product.getCategory() + " · Cantidad: "
                        + product.getQuantity());

                price.setText(String.format("%.2f €", product.getTotalPrice()));

                // Mostrar imagen
                int imageId = getResources().getIdentifier(
                        product.getImage(),
                        "drawable",
                        getPackageName()
                );

                image.setImageResource(imageId);

                // Configurar CheckBox
                purchased.setOnCheckedChangeListener(null);
                purchased.setChecked(product.isPurchased());

                purchased.setOnCheckedChangeListener((buttonView, isChecked) -> {
                    product.setPurchased(isChecked);
                });

                return view;
            }
        };

        lvProducts.setAdapter(adapter);
    }
}