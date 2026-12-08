package com.mgonzalz.feedback1.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.mgonzalz.feedback1.R;
import com.mgonzalz.feedback1.db.ProductsSqliteManager;
import com.mgonzalz.feedback1.models.Product;

public class ProductDetailActivity extends AppCompatActivity {

    // Declaración de los atributos del formulario
    private ImageView ivProduct;

    private TextView tvProductName;
    private TextView tvProductCategory;
    private TextView tvProductQuantity;
    private TextView tvProductPrice;
    private TextView tvProductTotal;

    private CheckBox cbPurchased;

    private Button btnEditProduct;
    private Button btnDeleteProduct;

    private ProductsSqliteManager db;
    private Product product;
    private int productId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
                    setContentView(R.layout.activity_product_detail);
                    View main = findViewById(R.id.main);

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

        // Carga del producto
        db = ProductsSqliteManager.getDbManager(this);
        productId = getIntent().getIntExtra("productId", 0); // Recuperamos el id del producto de la actividad anterior
        initializeViews();

        btnDeleteProduct.setOnClickListener(v -> deleteProduct()); // Asociar evento al botón de eliminar
        btnEditProduct.setOnClickListener(v -> editProduct());
    }

    // Configuración de las vistas
    private void initializeViews() {

        ivProduct = findViewById(R.id.ivProduct);

        tvProductName = findViewById(R.id.tvProductName);
        tvProductCategory = findViewById(R.id.tvProductCategory);
        tvProductQuantity = findViewById(R.id.tvProductQuantity);
        tvProductPrice = findViewById(R.id.tvProductPrice);
        tvProductTotal = findViewById(R.id.tvProductTotal);

        cbPurchased = findViewById(R.id.cbPurchased);

        btnEditProduct = findViewById(R.id.btnEditProduct);
        btnDeleteProduct = findViewById(R.id.btnDeleteProduct);
    }

    // Carga del producto
    private void loadProduct() {
        product = db.getProduct(productId);

        tvProductName.setText(product.getName());
        tvProductCategory.setText(product.getCategory());
        tvProductQuantity.setText("Cantidad: " + product.getQuantity());
        tvProductPrice.setText("Precio unitario: " + String.format("%.2f", product.getPrice()) + " €");
        tvProductTotal.setText("Precio total: " + String.format("%.2f", product.getTotalPrice()) + " €");

        int imageId = getResources().getIdentifier(product.getImage(), "drawable", getPackageName());
        ivProduct.setImageResource(imageId);

        // Botón editable
        cbPurchased.setOnCheckedChangeListener(null);
        cbPurchased.setChecked(product.isPurchased());
        cbPurchased.setOnCheckedChangeListener((buttonView, isChecked) -> {
            product.setPurchased(isChecked);
            db.updateProduct(product);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadProduct();
    }

    // Eliminar producto debe de hacer saltar un dialogo de pregunta para ver si está seguro de que se quiere eliminar
    private void deleteProduct() {

        new AlertDialog.Builder(this)
                .setTitle("Eliminar producto")
                .setMessage("¿Estás seguro de que deseas eliminar "
                        + product.getName() + "?")

                .setPositiveButton("Eliminar", (dialog, which) -> {

                    db.deleteProduct(productId);

                    Toast.makeText(this, "Producto eliminado",
                            Toast.LENGTH_SHORT).show();

                    finish();
                })

                .setNegativeButton("Cancelar", null)

                .show();
    }

    private void editProduct() {
        Intent intent = new Intent(
                this,
                ProductFormActivity.class
        );
        intent.putExtra("productId", productId);
        startActivity(intent);
    }

    // Gestión del menu
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_product_detail, menu);
        return true;
    }
    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_edit_product) {
            editProduct();
            return true;
        }
        if (id == R.id.action_delete_product) {
            deleteProduct();
            return true;
        }
        if (id == R.id.action_back) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}