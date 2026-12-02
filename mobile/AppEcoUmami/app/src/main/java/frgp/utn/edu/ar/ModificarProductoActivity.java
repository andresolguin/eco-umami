package frgp.utn.edu.ar;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONObject;

import java.math.BigDecimal;
import java.util.Calendar;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ModificarProductoActivity extends AppCompatActivity {

    private EditText etCodigo, etNombre, etDescripcion, etPrecioOriginal,
            etPrecioReducido, etStock, etUnidadVenta, etFechaVencimiento;
    private Button btnGuardarCambios, btnCancelar;

    private Integer productoId;
    private Integer categoriaId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_modificarproducto);

        etCodigo = findViewById(R.id.etCodigo);
        etNombre = findViewById(R.id.etNombre);
        etDescripcion = findViewById(R.id.etDescripcion);
        etPrecioOriginal = findViewById(R.id.etPrecioOriginal);
        etPrecioReducido = findViewById(R.id.etPrecioReducido);
        etStock = findViewById(R.id.etStock);
        etUnidadVenta = findViewById(R.id.etUnidadVenta);
        etFechaVencimiento = findViewById(R.id.etFechaVencimiento);

        btnGuardarCambios = findViewById(R.id.btnGuardarCambios);
        btnCancelar = findViewById(R.id.btnCancelar);

        cargarDatosIniciales();

        etFechaVencimiento.setOnClickListener(v -> {
            Calendar calendar = Calendar.getInstance();

            new DatePickerDialog(
                    ModificarProductoActivity.this,
                    (view, y, m, d) -> {
                        String fecha = y + "-" +
                                String.format("%02d", m + 1) + "-" +
                                String.format("%02d", d);
                        etFechaVencimiento.setText(fecha);
                    },
                    calendar.get(Calendar.YEAR),
                    calendar.get(Calendar.MONTH),
                    calendar.get(Calendar.DAY_OF_MONTH)
            ).show();
        });

        btnCancelar.setOnClickListener(v -> finish());

        btnGuardarCambios.setOnClickListener(v -> guardarCambios());
    }

    private void cargarDatosIniciales() {
        Intent intent = getIntent();
        productoId = intent.getIntExtra("productoId", -1);
        categoriaId = intent.getIntExtra("categoriaId", 1);

        if (productoId == -1) {
            Toast.makeText(this, "No se pudo identificar el producto", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        etCodigo.setText(intent.getStringExtra("codigo"));
        etNombre.setText(intent.getStringExtra("nombre"));
        etDescripcion.setText(intent.getStringExtra("descripcion"));
        etPrecioOriginal.setText(intent.getStringExtra("precioOriginal"));
        etPrecioReducido.setText(intent.getStringExtra("precioReducido"));
        etFechaVencimiento.setText(intent.getStringExtra("fechaVencimiento"));
        etStock.setText(String.valueOf(intent.getIntExtra("stock", 0)));
        etUnidadVenta.setText(intent.getStringExtra("unidadVenta"));
    }

    private void guardarCambios() {
        try {
            SharedPreferences preferences =
                    getSharedPreferences("EcoUmamiPrefs", MODE_PRIVATE);
            int idUsuario = preferences.getInt("idUsuario", -1);

            if (idUsuario == -1) {
                Toast.makeText(this,
                        "Error: no se pudo identificar al vendedor",
                        Toast.LENGTH_LONG).show();
                return;
            }

            String codigoStr = etCodigo.getText().toString().trim();
            String nombreStr = etNombre.getText().toString().trim();
            String descripcionStr = etDescripcion.getText().toString().trim();
            String precioOrigStr = etPrecioOriginal.getText().toString().trim();
            String precioRedStr = etPrecioReducido.getText().toString().trim();
            String fechaStr = etFechaVencimiento.getText().toString().trim();
            String stockStr = etStock.getText().toString().trim();
            String unidadStr = etUnidadVenta.getText().toString().trim();

            if (codigoStr.isEmpty() || nombreStr.isEmpty() || precioOrigStr.isEmpty()
                    || precioRedStr.isEmpty() || fechaStr.isEmpty() || stockStr.isEmpty()
                    || unidadStr.isEmpty()) {
                Toast.makeText(this, "Completá todos los campos obligatorios", Toast.LENGTH_SHORT).show();
                return;
            }

            ProductoRequest request = new ProductoRequest();
            request.setCodigo(codigoStr);
            request.setNombre(nombreStr);
            request.setDescripcion(descripcionStr);
            request.setPrecioOriginal(new BigDecimal(precioOrigStr));
            request.setPrecioReducido(new BigDecimal(precioRedStr));
            request.setFechaVencimiento(fechaStr);
            request.setStock(Integer.parseInt(stockStr));
            request.setUnidadVenta(unidadStr);
            request.setCategoriaId(categoriaId);
            request.setVendedorId(idUsuario);

            btnGuardarCambios.setEnabled(false);

            ProductoApi api = ApiClient.getClient().create(ProductoApi.class);
            api.modificarProducto(productoId, request).enqueue(new Callback<ProductoResponse>() {
                @Override
                public void onResponse(Call<ProductoResponse> call, Response<ProductoResponse> response) {
                    btnGuardarCambios.setEnabled(true);

                    if (response.isSuccessful()) {
                        Toast.makeText(ModificarProductoActivity.this,
                                "Producto modificado correctamente",
                                Toast.LENGTH_SHORT).show();
                        finish();
                    } else {
                        String mensaje = "No se pudo modificar el producto";

                        if (response.errorBody() != null) {
                            try {
                                String cuerpo = response.errorBody().string();
                                JSONObject json = new JSONObject(cuerpo);
                                if (json.has("mensaje")) {
                                    mensaje = json.getString("mensaje");
                                }
                            } catch (Exception ignored) {
                            }
                        }

                        Toast.makeText(ModificarProductoActivity.this,
                                mensaje,
                                Toast.LENGTH_LONG).show();
                    }
                }

                @Override
                public void onFailure(Call<ProductoResponse> call, Throwable t) {
                    btnGuardarCambios.setEnabled(true);
                    Toast.makeText(ModificarProductoActivity.this,
                            "Error de conexión: " + t.getMessage(),
                            Toast.LENGTH_LONG).show();
                }
            });

        } catch (Exception e) {
            btnGuardarCambios.setEnabled(true);
            Toast.makeText(this, "Datos inválidos", Toast.LENGTH_SHORT).show();
        }
    }
}