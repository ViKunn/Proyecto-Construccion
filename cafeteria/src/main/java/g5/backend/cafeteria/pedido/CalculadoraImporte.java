package g5.backend.cafeteria.pedido;

import g5.backend.cafeteria.cliente.TipoCliente;
import g5.backend.cafeteria.producto.TipoProducto;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import org.springframework.stereotype.Component;

/**
 * Calcula el desglose para el resumen previo a la confirmación (PN-01, pasos 4 y 5).
 * El importe oficial de un pedido lo calcula la BD (trg_detalle_recalcular_total):
 * si cambia una regla de descuento, hay que actualizar ambos sitios.
 */
@Component
public class CalculadoraImporte {

   private static final BigDecimal MINIMO_ESTUDIANTE = new BigDecimal("5.00");
   private static final BigDecimal PORCENTAJE_ESTUDIANTE = new BigDecimal("0.10");
   private static final BigDecimal PORCENTAJE_COMBO = new BigDecimal("0.05");

   public record Linea(BigDecimal precioUnitario, int cantidad, TipoProducto tipo) {
   }

   public record Importes(BigDecimal subtotal, BigDecimal descuento, BigDecimal importeTotal,
         TipoDescuento tipoDescuento) {
   }

   public Importes calcular(TipoCliente cliente, List<Linea> lineas) {
      BigDecimal subtotal = lineas.stream()
            .map(l -> l.precioUnitario().multiply(BigDecimal.valueOf(l.cantidad())))
            .reduce(BigDecimal.ZERO, BigDecimal::add)
            .setScale(2, RoundingMode.HALF_UP);

      BigDecimal descuento = BigDecimal.ZERO.setScale(2);
      TipoDescuento tipo = null;

      boolean combo = lineas.stream().anyMatch(l -> l.tipo() == TipoProducto.ALIMENTO)
            && lineas.stream().anyMatch(l -> l.tipo() == TipoProducto.BEBIDA);
      if (combo) {
         descuento = porcentaje(subtotal, PORCENTAJE_COMBO);
         tipo = TipoDescuento.COMBO;
      }
      // No se acumulan: el de estudiante reemplaza al de combo si es mayor o igual
      if (cliente == TipoCliente.ESTUDIANTE && subtotal.compareTo(MINIMO_ESTUDIANTE) >= 0) {
         BigDecimal estudiante = porcentaje(subtotal, PORCENTAJE_ESTUDIANTE);
         if (estudiante.compareTo(descuento) >= 0) {
            descuento = estudiante;
            tipo = TipoDescuento.ESTUDIANTE;
         }
      }
      if (descuento.signum() == 0) {
         tipo = null;
      }
      return new Importes(subtotal, descuento, subtotal.subtract(descuento), tipo);
   }

   private static BigDecimal porcentaje(BigDecimal base, BigDecimal tasa) {
      return base.multiply(tasa).setScale(2, RoundingMode.HALF_UP);
   }
}
