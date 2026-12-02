package frgp.utn.edu.ar;

import java.math.BigDecimal;
import java.util.List;

public class PedidoResponse {

    private Integer idPedido;
    private String fechaPedido;
    private String fechaEntrega;
    private BigDecimal precioTotal;
    private Integer metodoEntrega;
    private Integer metodoPago;
    private Integer estadoPago;
    private Integer estadoPedido;
    private Integer idUsuario;
    private String nombreUsuario;
    private Integer idComercio;
    private String nombreComercio;
    private List<PedidoItemResponse> items;

    public Integer getIdPedido() {
        return idPedido;
    }

    public String getFechaPedido() {
        return fechaPedido;
    }

    public String getFechaEntrega() {
        return fechaEntrega;
    }

    public BigDecimal getPrecioTotal() {
        return precioTotal;
    }

    public Integer getMetodoEntrega() {
        return metodoEntrega;
    }

    public Integer getMetodoPago() {
        return metodoPago;
    }

    public Integer getEstadoPago() {
        return estadoPago;
    }

    public Integer getEstadoPedido() {
        return estadoPedido;
    }

    public Integer getIdUsuario() {
        return idUsuario;
    }

    public String getNombreUsuario() {
        return nombreUsuario;
    }

    public Integer getIdComercio() {
        return idComercio;
    }

    public String getNombreComercio() {
        return nombreComercio;
    }

    public List<PedidoItemResponse> getItems() {
        return items;
    }
}