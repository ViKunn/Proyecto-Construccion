package g5.backend.cafeteria.pedido;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import g5.backend.cafeteria.cliente.TipoCliente;
import g5.backend.cafeteria.producto.TipoProducto;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** RN-NEG-11 y RN-NEG-12. */
class CalculadoraImporteTest {

   private final CalculadoraImporte calculadora = new CalculadoraImporte();

   private static CalculadoraImporte.Linea linea(String precio, TipoProducto tipo) {
      return new CalculadoraImporte.Linea(new BigDecimal(precio), 1, tipo);
   }

   @Test
   @DisplayName("Estudiante: sin descuento en 4,99 y 10 % desde 5,00")
   void fronteraEstudiante() {
      assertNull(calculadora.calcular(TipoCliente.ESTUDIANTE,
            List.of(linea("4.99", TipoProducto.BEBIDA))).tipoDescuento());
      assertEquals(new BigDecimal("0.50"), calculadora.calcular(TipoCliente.ESTUDIANTE,
            List.of(linea("5.00", TipoProducto.BEBIDA))).descuento());
   }

   @Test
   @DisplayName("Combo: 5 % con medio centavo hacia arriba")
   void comboRedondea() {
      var r = calculadora.calcular(TipoCliente.DOCENTE,
            List.of(linea("2.75", TipoProducto.ALIMENTO), linea("1.35", TipoProducto.BEBIDA)));

      assertEquals(new BigDecimal("0.21"), r.descuento());
      assertEquals(TipoDescuento.COMBO, r.tipoDescuento());
   }

   @Test
   @DisplayName("No se acumulan: se aplica solo el mayor")
   void noSeAcumulan() {
      var r = calculadora.calcular(TipoCliente.ESTUDIANTE,
            List.of(linea("4.00", TipoProducto.ALIMENTO), linea("2.00", TipoProducto.BEBIDA)));

      assertEquals(new BigDecimal("0.60"), r.descuento());
      assertEquals(new BigDecimal("5.40"), r.importeTotal());
      assertEquals(TipoDescuento.ESTUDIANTE, r.tipoDescuento());
   }
}
