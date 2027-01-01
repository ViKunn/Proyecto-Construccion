package g5.backend.cafeteria.reporte;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import g5.backend.cafeteria.core.ValidacionException;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.OffsetDateTime;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** RN-NEG-17 y RN-NEG-18. */
class ReporteServicioTest {

   private final ReporteRepositorio repositorio = mock(ReporteRepositorio.class);
   private final ReporteServicio servicio = servicioEn("2027-02-15T12:00:00Z");

   private ReporteServicio servicioEn(String instante) {
      return new ReporteServicio(repositorio, ZoneId.of("America/Guayaquil"),
            Clock.fixed(Instant.parse(instante), ZoneOffset.UTC));
   }

   private static ResumenDiario.ProductoVendido vendido(String nombre, long unidades) {
      return new ResumenDiario.ProductoVendido(nombre, unidades);
   }

   @Test
   @DisplayName("Top 3 por unidades; empates en orden alfabético")
   void tresMasVendidos() {
      when(repositorio.contar(any(), any()))
            .thenReturn(new ReporteRepositorio.Conteos(4, new BigDecimal("12.00"), 1, 0));
      when(repositorio.unidadesPorProducto(any(), any())).thenReturn(List.of(
            vendido("Té", 2), vendido("Agua", 2), vendido("Ñoqui", 2), vendido("Café", 5)));

      ResumenDiario r = servicio.resumenDiario("2027-01-10");

      assertEquals(List.of("Café", "Agua", "Ñoqui"),
            r.masVendidos().stream().map(ResumenDiario.ProductoVendido::nombre).toList());
   }

   @Test
   @DisplayName("El día se delimita con la hora de Ecuador")
   void diaEnHoraLocal() {
      when(repositorio.contar(any(), any()))
            .thenReturn(new ReporteRepositorio.Conteos(0, BigDecimal.ZERO, 0, 0));

      servicio.resumenDiario("2027-01-10");

      verify(repositorio).contar(OffsetDateTime.parse("2027-01-10T00:00-05:00"),
            OffsetDateTime.parse("2027-01-11T00:00-05:00"));
   }

   @Test
   @DisplayName("Acepta 31 días y rechaza 32, fechas invertidas o mal escritas")
   void limitesDelPeriodo() {
      assertEquals(0, servicio.ventas("2027-01-01", "2027-01-31").totales().pedidos());
      assertThrows(ValidacionException.class, () -> servicio.ventas("2027-01-01", "2027-02-01"));
      assertThrows(ValidacionException.class, () -> servicio.ventas("2027-01-02", "2027-01-01"));
      assertThrows(ValidacionException.class, () -> servicio.ventas("01/01/2027", "2027-01-31"));
   }

   @Test
   @DisplayName("Acepta hoy y rechaza mañana según la hora de Ecuador")
   void noAdmiteFechasFuturas() {
      // 03:00 UTC del 11 de enero todavía es 10 de enero en Ecuador
      ReporteServicio s = servicioEn("2027-01-11T03:00:00Z");
      when(repositorio.contar(any(), any()))
            .thenReturn(new ReporteRepositorio.Conteos(0, BigDecimal.ZERO, 0, 0));

      assertEquals("2027-01-10", s.resumenDiario(null).fecha().toString());
      assertEquals("2027-01-10", s.ventas("2027-01-01", "2027-01-10").hasta().toString());
      assertThrows(ValidacionException.class, () -> s.resumenDiario("2027-01-11"));
      assertThrows(ValidacionException.class, () -> s.ventas("2027-01-01", "2027-01-11"));
   }
}
