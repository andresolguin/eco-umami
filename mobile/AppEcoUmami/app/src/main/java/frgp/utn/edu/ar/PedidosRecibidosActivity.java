package frgp.utn.edu.ar;

import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class PedidosRecibidosActivity extends AppCompatActivity {

    private LinearLayout contenedorPedidos;
    private TextView txtMensajePedidos;
    private Button btnVolverMenu;
    private PedidoApi api;
    private List<PedidoResponse> pedidos = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pedidosrecibidos);

        contenedorPedidos = findViewById(R.id.contenedorPedidos);
        txtMensajePedidos = findViewById(R.id.txtMensajePedidos);
        btnVolverMenu = findViewById(R.id.btnVolverMenu);

        btnVolverMenu.setOnClickListener(v -> {
            Intent intent = new Intent(
                    PedidosRecibidosActivity.this,
                    MenuNegocioActivity.class
            );
            startActivity(intent);
            finish();
        });

        api = ApiClient.getClient().create(PedidoApi.class);

        cargarPedidos();
    }

    private void cargarPedidos() {

        int idUsuario = getSharedPreferences(
                "EcoUmamiPrefs", MODE_PRIVATE
        ).getInt("idUsuario", -1);

        if (idUsuario == -1) {
            txtMensajePedidos.setText("No se pudo identificar al comercio.");
            return;
        }

        txtMensajePedidos.setText("Cargando pedidos...");
        contenedorPedidos.removeAllViews();

        api.obtenerPedidosPorComercio(idUsuario).enqueue(
                new Callback<List<PedidoResponse>>() {

                    @Override
                    public void onResponse(
                            Call<List<PedidoResponse>> call,
                            Response<List<PedidoResponse>> response) {

                        if (!response.isSuccessful() || response.body() == null) {
                            txtMensajePedidos.setText(
                                    "No se pudieron cargar los pedidos."
                            );
                            return;
                        }

                        pedidos.clear();
                        pedidos.addAll(response.body());

                        contenedorPedidos.removeAllViews();

                        if (pedidos.isEmpty()) {
                            txtMensajePedidos.setText(
                                    "Todavía no recibiste pedidos."
                            );
                            return;
                        }

                        txtMensajePedidos.setText(
                                "Tenés " + pedidos.size() + " pedido(s) recibido(s)."
                        );

                        for (PedidoResponse pedido : pedidos) {
                            agregarTarjetaPedido(pedido);
                        }
                    }

                    @Override
                    public void onFailure(
                            Call<List<PedidoResponse>> call,
                            Throwable t) {

                        txtMensajePedidos.setText(
                                "Error de conexión con el servidor.\n" +
                                        "Verificá tu conexión e intentá nuevamente."
                        );
                    }
                }
        );
    }

    private void agregarTarjetaPedido(PedidoResponse pedido) {

        CardView tarjeta = new CardView(this);
        LinearLayout.LayoutParams parametrosTarjeta =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );
        parametrosTarjeta.setMargins(0, 0, 0, 20);

        tarjeta.setLayoutParams(parametrosTarjeta);
        tarjeta.setRadius(18);
        tarjeta.setCardElevation(4);
        tarjeta.setCardBackgroundColor(Color.WHITE);

        LinearLayout contenido = new LinearLayout(this);
        contenido.setOrientation(LinearLayout.VERTICAL);
        contenido.setPadding(24, 20, 24, 20);

        TextView titulo = new TextView(this);
        titulo.setText("Pedido #" + pedido.getIdPedido());
        titulo.setTextSize(19);
        titulo.setTextColor(Color.rgb(46, 125, 50));
        titulo.setTypeface(null, Typeface.BOLD);
        contenido.addView(titulo);

        TextView cliente = new TextView(this);
        cliente.setText("Cliente: " +
                (pedido.getNombreUsuario() != null ? pedido.getNombreUsuario() : "-"));
        cliente.setTextSize(14);
        cliente.setTextColor(Color.DKGRAY);
        cliente.setPadding(0, 8, 0, 4);
        contenido.addView(cliente);

        TextView estado = new TextView(this);
        estado.setText("Estado: " + formatearEstadoPedido(pedido.getEstadoPedido()));
        estado.setTextSize(14);
        estado.setTextColor(Color.DKGRAY);
        estado.setPadding(0, 0, 0, 4);
        contenido.addView(estado);

        TextView fecha = new TextView(this);
        fecha.setText("Fecha: " + formatearFecha(pedido.getFechaPedido()));
        fecha.setTextSize(14);
        fecha.setTextColor(Color.GRAY);
        fecha.setPadding(0, 0, 0, 10);
        contenido.addView(fecha);

        if (pedido.getItems() != null && !pedido.getItems().isEmpty()) {
            TextView lblItems = new TextView(this);
            lblItems.setText("Productos:");
            lblItems.setTextSize(14);
            lblItems.setTextColor(Color.rgb(34, 34, 34));
            lblItems.setTypeface(null, Typeface.BOLD);
            lblItems.setPadding(0, 0, 0, 4);
            contenido.addView(lblItems);

            for (PedidoItemResponse item : pedido.getItems()) {
                TextView itemView = new TextView(this);
                itemView.setText(
                        "• " + item.getCantidad() + "x " + item.getNombreProducto() +
                                " ($" + item.getSubtotal() + ")"
                );
                itemView.setTextSize(14);
                itemView.setTextColor(Color.DKGRAY);
                itemView.setPadding(6, 2, 0, 2);
                contenido.addView(itemView);
            }
        }

        TextView total = new TextView(this);
        total.setText("Total: $" + pedido.getPrecioTotal());
        total.setTextSize(17);
        total.setTextColor(Color.rgb(46, 125, 50));
        total.setTypeface(null, Typeface.BOLD);
        total.setPadding(0, 10, 0, 0);
        contenido.addView(total);

        tarjeta.addView(contenido);
        contenedorPedidos.addView(tarjeta);
    }

    private String formatearEstadoPedido(Integer estado) {
        if (estado == null) return "Desconocido";
        switch (estado) {
            case 1:
                return "Generado";
            case 2:
                return "Listo para retirar";
            case 3:
                return "Entregado";
            default:
                return "Estado " + estado;
        }
    }

    private String formatearFecha(String fechaIso) {
        if (fechaIso == null || fechaIso.isEmpty()) return "-";
        return fechaIso.replace("T", " ").substring(0, Math.min(fechaIso.length(), 16));
    }
}