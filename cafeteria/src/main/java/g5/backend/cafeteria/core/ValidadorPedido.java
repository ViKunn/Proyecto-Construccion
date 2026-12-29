package g5.backend.cafeteria.core;

import g5.backend.cafeteria.pedido.ItemPedido;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;
import org.springframework.stereotype.Component;

/**
 * Componente de validación para las órdenes y pedidos de clientes.
 * Aplica reglas de negocio sobre la estructura de ítems, cantidades permitidas,
 * límites técnicos para evitar desbordamientos numéricos y validación del formato del código de retiro.
 */

@Component
public class ValidadorPedido {

   public static final int MAX_CANTIDAD_POR_PRODUCTO = 10;
   public static final int MAX_UNIDADES_POR_PEDIDO = 20;
   public static final int MIN_MOTIVO = 10;
   public static final int MAX_MOTIVO = 150;

   // Alfabeto de generar_codigo_retiro(): sin I, O, 0 ni 1
   private static final Pattern CODIGO_RETIRO = Pattern.compile("^[A-HJ-NP-Z2-9]{6}$");

   // RN-NEG-01
   public String errorItems(List<ItemPedido> items) {
      if (items == null || items.isEmpty()) {
         return "El pedido debe incluir al menos un producto";
      }
      for (ItemPedido i : items) {
         if (i == null || i.codigoProducto() == null || i.codigoProducto() <= 0) {
            return "Cada ítem debe indicar un código de producto válido";
         }
         if (i.cantidad() == null || i.cantidad() <= 0) {
            return "La cantidad de cada producto debe ser un número entero positivo";
         }
      }
      return null;
   }

   // RN-NEG-01
   public String errorCantidad(String nombreProducto, long cantidadTotal) {
      if (cantidadTotal > MAX_CANTIDAD_POR_PRODUCTO) {
         return "Solo se permiten hasta " + MAX_CANTIDAD_POR_PRODUCTO + " unidades de '"
               + nombreProducto + "' por pedido";
      }
      return null;
   }

   // RN-NEG-01
   public String errorTotalUnidades(long unidades) {
      if (unidades > MAX_UNIDADES_POR_PEDIDO) {
         return "El pedido no puede superar " + MAX_UNIDADES_POR_PEDIDO + " unidades en total";
      }
      return null;
   }

   public String normalizarMotivo(String motivo) {
      return motivo == null ? "" : motivo.replaceAll("\\s+", " ").strip();
   }

   public String errorMotivo(String motivoNormalizado) {
      int largo = motivoNormalizado.codePointCount(0, motivoNormalizado.length());
      // RN-NEG-14
      if (largo < MIN_MOTIVO || largo > MAX_MOTIVO) {
         return "El motivo debe tener entre " + MIN_MOTIVO + " y " + MAX_MOTIVO + " caracteres";
      }
      return null;
   }

   public String normalizarCodigoRetiro(String codigo) {
      return codigo == null ? "" : codigo.trim().toUpperCase(Locale.ROOT);
   }

   public boolean formatoCodigoRetiroValido(String codigoNormalizado) {
      return CODIGO_RETIRO.matcher(codigoNormalizado).matches();
   }
}
