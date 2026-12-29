package g5.backend.cafeteria.reporte;

import g5.backend.cafeteria.cliente.TipoCliente;
import g5.backend.cafeteria.producto.TipoProducto;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/** RN-NEG-18. */
public record ReporteVentas(LocalDate desde, LocalDate hasta, List<PorCategoria> porCategoria,
      List<PorTipoCliente> porTipoCliente, Totales totales) {

   /** El importe es antes de descuentos. */
   public record PorCategoria(TipoProducto categoria, long unidades, BigDecimal importe) {
   }

   public record PorTipoCliente(TipoCliente tipoCliente, int pedidos, BigDecimal subtotal,
         BigDecimal descuento, BigDecimal importeTotal) {
   }

   public record Totales(int pedidos, long unidades, BigDecimal subtotal, BigDecimal descuento,
         BigDecimal importeTotal) {
   }
}
