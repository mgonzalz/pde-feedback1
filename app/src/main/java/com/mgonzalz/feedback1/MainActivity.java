package com.mgonzalz.feedback1;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.CheckBox;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.mgonzalz.feedback1.activities.ProductDetailActivity;
import com.mgonzalz.feedback1.activities.ProductFormActivity;
import com.mgonzalz.feedback1.db.ProductsSqliteManager;
import com.mgonzalz.feedback1.models.Product;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    // Definimos un ArrayList de productos
    private ArrayList<Product> products = new ArrayList<>();

    // Componente gráfico dónde se mostrará la lista de productos.
    private ListView lvProducts;
    // Estos otros atributos tienen que cambiar automáticamente.
    private TextView tvProgress;
    private TextView tvTotal;
    private ProgressBar pbShopping;

    // Definimos un adaptador para la lista de productos para la vista
    private ArrayAdapter<Product> adapter;

    // Definimos el gestor de la base de datos
    private ProductsSqliteManager db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        // Recuperamos vistas del layout
        View main = findViewById(R.id.main);
        View btnAddProduct = findViewById(R.id.btnAddProduct);
        lvProducts = findViewById(R.id.lvProducts);
        tvProgress = findViewById(R.id.tvProgress);
        tvTotal = findViewById(R.id.tvTotal);
        pbShopping = findViewById(R.id.pbShopping);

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

        db = ProductsSqliteManager.getDbManager(this);
        initializeAdapter(); // Método para inicializar el adaptador

        // Oyente cuando se pulsa un elemento de la lista
        lvProducts.setOnItemClickListener((parent, view, position, id) -> {
            Product product = adapter.getItem(position);

            Intent intent = new Intent(
                    MainActivity.this,
                    ProductDetailActivity.class
            );

            intent.putExtra("productId", product.getId()); // Pasamos el id del producto a la actividad de detalle
            startActivity(intent);
        });

        updateSummary(); // Método para actualizar el resumen de la compra.

        // Añadir evento al botón de manera dinámica
        btnAddProduct.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Intent permite solicitar una acción a Android, como abrir otra Activity
                Intent intent = new Intent(MainActivity.this, ProductFormActivity.class);
                startActivity(intent);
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

                info.setText(product.getCategory() + " · Cantidad: " + product.getQuantity());

                price.setText(String.format("%.2f €", product.getTotalPrice()));

                // Mostrar imagen
                int imageId = getResources().getIdentifier(product.getImage(), "drawable", getPackageName());

                image.setImageResource(imageId);

                // Configurar CheckBox
                purchased.setOnCheckedChangeListener(null);
                purchased.setChecked(product.isPurchased());

                purchased.setOnCheckedChangeListener((buttonView, isChecked) -> {
                    product.setPurchased(isChecked);
                    db.updateProduct(product);
                    updateSummary(); // Actualizar el resumen de la compra porque debe de actualizarse la barra y el contador ya que se ha comprado algo
                });
                return view;
            }
        };

        lvProducts.setAdapter(adapter);
    }

    // Función para modificar el resumen de la compra
    private void updateSummary() {

        int purchasedCount = 0;
        double totalPrice = 0;

        for (Product product : products) { // Recorremos la lista
            totalPrice += product.getTotalPrice(); // Sumamos el precio total de todos los productos
            if (product.isPurchased()) {
                purchasedCount++; // Sumamos el producto que ha sido comprado (checkbox marcado)
            }
        }

        tvProgress.setText(purchasedCount + " de " + products.size() + " productos comprados");
        tvTotal.setText("Total estimado: " + String.format("%.2f", totalPrice) + " €");

        int progress = 0;

        if (!products.isEmpty()) {
            progress = purchasedCount * 100 / products.size();
        }

        pbShopping.setProgress(progress);
    }

    // Función para cargar los productos de la base de datos
    private void loadProducts() {
        products.clear();
        products.addAll(db.getAllProducts());
        adapter.notifyDataSetChanged();
        updateSummary();
    }

    // Se ejecuta cuando la Activity vuelve a estar en primer plano y preparada para interactuar con el usuario
    @Override
    protected void onResume() {
        super.onResume();
        loadProducts();
    }

    // Función para mostrar el menú de opciones
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }

    private void openProductForm() {
        Intent intent = new Intent( // Abrir actividad de edición de producto
                this,
                ProductFormActivity.class
        );
        startActivity(intent);
    }

    private void showAboutDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Acerca de")
                .setMessage(
                        "MiCompra\n\n" +
                                "Versión: 1.0\n" +
                                "Autora: María González\n\n" +
                                "Programación dirigida por eventos"
                )
                .setPositiveButton("Aceptar", null)
                .show();
    }

    // Función para gestionar las opciones seleccionadas
    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_add_product) {
            openProductForm();
            return true;
        }
        if (id == R.id.action_about) {
            showAboutDialog();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}