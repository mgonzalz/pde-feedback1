package com.mgonzalz.feedback1.activities;

import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.mgonzalz.feedback1.R;
import com.mgonzalz.feedback1.db.ProductsSqliteManager;
import com.mgonzalz.feedback1.models.Product;

public class ProductFormActivity extends AppCompatActivity {

    // Declaración de los atributos del formulario
    private EditText etName;
    private EditText etQuantity;
    private EditText etPrice;

    private Spinner spCategory;
    private ImageView ivProduct;
    private Button btnSaveProduct;

    private ProductsSqliteManager db;

    private String selectedImage;

    // Para editar un producto (se hace desde Detalle)
    private int productId;
    private Product editingProduct;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_product_form);

        // Añadir padding
        View main = findViewById(R.id.main);
        int paddingLeft = main.getPaddingLeft();
        int paddingTop = main.getPaddingTop();
        int paddingRight = main.getPaddingRight();
        int paddingBottom = main.getPaddingBottom();

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(paddingLeft + systemBars.left, paddingTop + systemBars.top, paddingRight + systemBars.right, paddingBottom + systemBars.bottom);
            return insets;
        });
        db = ProductsSqliteManager.getDbManager(this); // Conexión a la base de datos

        initializeViews(); // Configuración de las vistas
        initializeSpinner(); // Configuración del desplegable

        productId = getIntent().getIntExtra("productId", 0); // Si recibimos un identficados de la actividad anterior, significa que estamos editando un producto
        if (productId != 0) {
            loadEditingProduct();
        } else {
            updateImage(spCategory.getSelectedItem().toString());
        }

        btnSaveProduct.setOnClickListener(v -> saveProduct()); // Configuración del botón de guardar
    }

    private void initializeViews() {
        etName = findViewById(R.id.etName);
        etQuantity = findViewById(R.id.etQuantity);
        etPrice = findViewById(R.id.etPrice);

        spCategory = findViewById(R.id.spCategory);
        ivProduct = findViewById(R.id.ivProduct);
        btnSaveProduct = findViewById(R.id.btnSaveProduct);
    }

    // Configuración del desplegable (Spinner)
    private void initializeSpinner() {
        String[] categories = {"Fruta", "Lácteos", "Panadería"};

        ArrayAdapter<String> categoryAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item, // Diseño del desplegable cerrado
                categories
        );
        categoryAdapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item // Diseño del desplegable abierto
        );

        spCategory.setAdapter(categoryAdapter);

        // Asignación de imágenes dependiendo de la categoría seleccionada (de manera dinámica)
        spCategory.setOnItemSelectedListener(
                new AdapterView.OnItemSelectedListener() {
                    @Override
                    public void onItemSelected(AdapterView<?> parent,
                                               View view, int position, long id) {
                        String category = parent.getItemAtPosition(position)
                                .toString();
                        updateImage(category); // Actualizamos la imagen
                    }
                    @Override
                    public void onNothingSelected(AdapterView<?> parent) {
                    }
                });
    }
    private void updateImage(String category) {

        switch (category) {
            case "Fruta":
                selectedImage = "ic_apple";
                break;
            case "Lácteos":
                selectedImage = "ic_milk";
                break;
            case "Panadería":
                selectedImage = "ic_bread";
                break;
            default:
                selectedImage = "ic_apple";
                break;
        }
        int imageId = getResources().getIdentifier(
                selectedImage,
                "drawable",
                getPackageName()
        );
        ivProduct.setImageResource(imageId);
    }

    // Configuración del botón de guardar
    private void saveProduct() {

        String name = etName.getText().toString().trim();
        String category = spCategory.getSelectedItem().toString();
        String quantityText = etQuantity.getText().toString();
        String priceText = etPrice.getText().toString();

        // Comprobar campos vacíos
        if (name.isEmpty() || quantityText.isEmpty()
                || priceText.isEmpty()) {
            Toast.makeText(this, "Completa todos los campos",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        int quantity;
        double price;

        // Convertir los textos en números
        try {
            quantity = Integer.parseInt(quantityText);
            price = Double.parseDouble(priceText.replace(",", "."));

        } catch (NumberFormatException e) { // Si no se puede convertir a número
            Toast.makeText(this, "Introduce valores válidos",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        // Validar los valores, no negativos
        if (quantity <= 0 || price < 0
                || Double.isNaN(price) || Double.isInfinite(price)) {
            Toast.makeText(this, "Cantidad o precio no válidos",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        // Creación del producto
        if (editingProduct == null) {
            // Crear producto, ya que no existe
            Product product = new Product(0, name, category, selectedImage, false, price, quantity);
            db.addProduct(product);
        } else {
            // Como existe, es edición
            editingProduct.setName(name);
            editingProduct.setCategory(category);
            editingProduct.setImage(selectedImage);
            editingProduct.setPrice(price);
            editingProduct.setQuantity(quantity);
            db.updateProduct(editingProduct);
        }

        Toast.makeText(this, "Producto guardado",
                Toast.LENGTH_SHORT).show();
        finish();
    }

    private void loadEditingProduct() {

        editingProduct = db.getProduct(productId);

        etName.setText(editingProduct.getName());
        etQuantity.setText(
                String.valueOf(editingProduct.getQuantity())
        );
        etPrice.setText(
                String.valueOf(editingProduct.getPrice())
        );

        for (int i = 0; i < spCategory.getCount(); i++) {
            if (spCategory.getItemAtPosition(i).toString()
                    .equals(editingProduct.getCategory())) {

                spCategory.setSelection(i);
                break;
            }
        }

        updateImage(spCategory.getSelectedItem().toString());
        btnSaveProduct.setText("Guardar cambios");
    }

    // Gestión del menu
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_product_form, menu);
        return true;
    }
    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_save_product) {
            saveProduct();
            return true;
        }
        if (id == R.id.action_cancel) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}