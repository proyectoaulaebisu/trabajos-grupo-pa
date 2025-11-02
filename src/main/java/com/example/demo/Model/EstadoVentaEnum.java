package com.example.demo.Model;

public enum EstadoVentaEnum {
    PENDIENTE,       // Recibido, esperando confirmación/procesamiento
    CONFIRMADO,      // Admin ha confirmado y está preparando el envío
    ENVIADO,         // El paquete ha salido del almacén
    ENTREGADO,       // El cliente ha recibido el pedido
    CANCELADO,       // El pedido fue cancelado (por cliente o admin)
    DEVUELTO         // El pedido fue devuelto (post-entrega)
}