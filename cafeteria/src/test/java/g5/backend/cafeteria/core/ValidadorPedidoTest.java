package g5.backend.cafeteria.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import g5.backend.cafeteria.pedido.ItemPedido;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Pruebas unitarias de {@link ValidadorPedido}: RN-NEG-01 (al menos un producto y cantidades
 * enteras positivas), límites de cantidad y formato del código de retiro (RN-NEG-05).
 */
class ValidadorPedidoTest {

   private final ValidadorPedido validador = new ValidadorPedido();

   // ---------------------------- RN-NEG-01 ----------------------------

   @Test
   @DisplayName("RN-NEG-01: un pedido sin productos (null o lista vacía) no es válido")
   void pedidoSinProductos() {
      assertTrue(validador.errorItems(null).contains("al menos un producto"));
      assertTrue(validador.errorItems(List.of()).contains("al menos un producto"));
   }

   @Test
   @DisplayName("RN-NEG-01: la cantidad debe ser un entero positivo (0, negativo o null se rechazan)")
   void cantidadNoPositiva() {
      assertTrue(validador.errorItems(List.of(new ItemPedido(1L, 0))).contains("entero positivo"));
      assertTrue(validador.errorItems(List.of(new ItemPedido(1L, -3))).contains("entero positivo"));
      assertTrue(validador.errorItems(List.of(new ItemPedido(1L, null))).contains("entero positivo"));
   }

   @Test
   @DisplayName("Cada ítem debe tener un código de producto válido")
   void codigoProductoInvalido() {
      assertTrue(validador.errorItems(List.of(new ItemPedido(null, 1))).contains("código de producto"));
      assertTrue(validador.errorItems(List.of(new ItemPedido(0L, 1))).contains("código de producto"));
   }

   @Test
   @DisplayName("Un pedido con productos y cantidades positivas es válido")
   void pedidoValido() {
      assertNull(validador.errorItems(List.of(new ItemPedido(1L, 2), new ItemPedido(7L, 1))));
   }

   // ---------------------------- Límites (RN-NEG-01 v2.0) ----------------------------

   @Test
   @DisplayName("RN-NEG-01: máximo 10 unidades por producto")
   void limitePorProducto() {
      assertNull(validador.errorCantidad("Humita", 10));
      assertTrue(validador.errorCantidad("Humita", 11).contains("hasta 10"));
   }

   @Test
   @DisplayName("RN-NEG-01: máximo 20 unidades por pedido")
   void limitePorPedido() {
      assertNull(validador.errorTotalUnidades(20));
      assertTrue(validador.errorTotalUnidades(21).contains("20 unidades"));
   }

   // ---------------------------- Código de retiro ----------------------------

   @Test
   @DisplayName("El código de retiro se normaliza: sin espacios y en mayúsculas")
   void normalizaCodigo() {
      assertEquals("ABC234", validador.normalizarCodigoRetiro("  abc234 "));
      assertEquals("", validador.normalizarCodigoRetiro(null));
   }

   @Test
   @DisplayName("RN-NEG-05: el código tiene 6 caracteres del alfabeto sin I, O, 0 ni 1")
   void formatoCodigo() {
      assertTrue(validador.formatoCodigoRetiroValido("ABC234"));
      assertTrue(validador.formatoCodigoRetiroValido("ZZ9988"));
      assertFalse(validador.formatoCodigoRetiroValido("ABC23"));      // corto
      assertFalse(validador.formatoCodigoRetiroValido("ABC2345"));    // largo
      assertFalse(validador.formatoCodigoRetiroValido("ABCI23"));     // contiene I
      assertFalse(validador.formatoCodigoRetiroValido("ABC0O2"));     // contiene 0 y O
      assertFalse(validador.formatoCodigoRetiroValido("abc234"));     // sin normalizar
   }
}