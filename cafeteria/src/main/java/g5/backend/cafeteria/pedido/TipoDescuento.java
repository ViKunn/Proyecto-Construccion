package g5.backend.cafeteria.pedido;

import com.fasterxml.jackson.annotation.JsonValue;

/** Refleja el tipo 'tipo_descuento_enum' de PostgreSQL (RN-NEG-11). */
public enum TipoDescuento {
   ESTUDIANTE("estudiante"),
   COMBO("combo");

   private final String valorBd;

   TipoDescuento(String valorBd) {
      this.valorBd = valorBd;
   }

   @JsonValue
   public String valorBd() {
      return valorBd;
   }

   /** Devuelve null si el pedido no tuvo descuento. */
   public static TipoDescuento desdeTexto(String valor) {
      for (TipoDescuento t : values()) {
         if (t.valorBd.equalsIgnoreCase(valor)) {
            return t;
         }
      }
      return null;
   }
}
