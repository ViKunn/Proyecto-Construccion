package g5.backend.cafeteria.cliente;

import com.fasterxml.jackson.annotation.JsonValue;

/** Refleja el tipo 'tipo_cliente_enum' de PostgreSQL (SC-04). */
public enum TipoCliente {
   ESTUDIANTE("estudiante"),
   DOCENTE("docente");

   private final String valorBd;

   TipoCliente(String valorBd) {
      this.valorBd = valorBd;
   }

   @JsonValue
   public String valorBd() {
      return valorBd;
   }

   /** Devuelve null si el texto no corresponde a un tipo válido. */
   public static TipoCliente desdeTexto(String valor) {
      if (valor == null) {
         return null;
      }
      for (TipoCliente t : values()) {
         if (t.valorBd.equalsIgnoreCase(valor.trim())) {
            return t;
         }
      }
      return null;
   }
}
