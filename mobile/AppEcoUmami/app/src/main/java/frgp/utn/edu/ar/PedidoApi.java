package frgp.utn.edu.ar;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Path;

public interface PedidoApi {

    @GET("api/pedidos/comercio/{idComercio}")
    Call<List<PedidoResponse>> obtenerPedidosPorComercio(
            @Path("idComercio") Integer idComercio
    );
}