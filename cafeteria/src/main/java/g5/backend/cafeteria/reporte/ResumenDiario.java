package g5.backend.cafeteria.reporte;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/** RN-NEG-17. */
public record ResumenDiario(LocalDate fecha, int pedidosEntregados, BigDecimal totalVendido,
      int pedidosCancelados, int pedidosNoRetirados, List<ProductoVendido> masVendidos) {

   public record ProductoVendido(String nombre, long unidades) {
   }
}
