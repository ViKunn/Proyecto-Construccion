package g5.backend.cafeteria.reporte;

import g5.backend.cafeteria.cliente.TipoCliente;
import g5.backend.cafeteria.core.ValidacionException;
import g5.backend.cafeteria.producto.TipoProducto;
import java.math.BigDecimal;
import java.text.Collator;
import java.time.Clock;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

/** Resumen diario (RU-13) y reporte de ventas por período (RU-09). */
@Service
public class ReporteServicio {

   private static final int MAX_DIAS = 31;
   private static final int TOP_PRODUCTOS = 3;
   private static final BigDecimal CERO = new BigDecimal("0.00");

   private final ReporteRepositorio repositorio;
   private final ZoneId zona;
   private final Clock reloj;

   @Autowired
   public ReporteServicio(ReporteRepositorio repositorio,
         @Value("${app.zona-horaria:America/Guayaquil}") String zona) {
      this(repositorio, ZoneId.of(zona), Clock.systemUTC());
   }

   /** Permite fijar "hoy" en las pruebas. */
   ReporteServicio(ReporteRepositorio repositorio, ZoneId zona, Clock reloj) {
      this.repositorio = repositorio;
      this.zona = zona;
      this.reloj = reloj;
   }

   /** Sin fecha se informa el día actual. */
   @Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
   public ResumenDiario resumenDiario(String fechaTexto) {
      LocalDate fecha = fechaTexto == null || fechaTexto.isBlank()
            ? hoy()
            : convertirFecha("fecha", fechaTexto);
      rechazarFutura("fecha", fecha);
      OffsetDateTime inicio = inicioDelDia(fecha);
      OffsetDateTime fin = inicioDelDia(fecha.plusDays(1));

      ReporteRepositorio.Conteos c = repositorio.contar(inicio, fin);

      Collator alfabetico = Collator.getInstance(Locale.forLanguageTag("es-EC"));
      Comparator<ResumenDiario.ProductoVendido> orden = Comparator
            .comparingLong(ResumenDiario.ProductoVendido::unidades).reversed()
            .thenComparing(ResumenDiario.ProductoVendido::nombre, alfabetico::compare);
      List<ResumenDiario.ProductoVendido> top = repositorio.unidadesPorProducto(inicio, fin).stream()
            .sorted(orden)
            .limit(TOP_PRODUCTOS)
            .toList();

      return new ResumenDiario(fecha, c.entregados(), c.totalVendido(), c.cancelados(), c.noRetirados(), top);
   }

   @Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
   public ReporteVentas ventas(String desdeTexto, String hastaTexto) {
      LocalDate desde = convertirFecha("desde", desdeTexto);
      LocalDate hasta = convertirFecha("hasta", hastaTexto);
      // RN-NEG-18
      if (desde.isAfter(hasta)) {
         throw new ValidacionException(Map.of("desde",
               "La fecha inicial no puede ser posterior a la final"));
      }
      if (ChronoUnit.DAYS.between(desde, hasta) + 1 > MAX_DIAS) {
         throw new ValidacionException(Map.of("hasta",
               "El período no puede superar " + MAX_DIAS + " días"));
      }
      rechazarFutura("hasta", hasta);
      OffsetDateTime inicio = inicioDelDia(desde);
      OffsetDateTime fin = inicioDelDia(hasta.plusDays(1));

      // Siempre se muestran las dos categorías y los dos tipos, aunque estén en cero
      List<ReporteVentas.PorCategoria> ventasCategoria = repositorio.porCategoria(inicio, fin);
      List<ReporteVentas.PorCategoria> categorias = Arrays.stream(TipoProducto.values())
            .map(t -> ventasCategoria.stream().filter(v -> v.categoria() == t).findFirst()
                  .orElse(new ReporteVentas.PorCategoria(t, 0, CERO)))
            .toList();
      List<ReporteVentas.PorTipoCliente> ventasTipo = repositorio.porTipoCliente(inicio, fin);
      List<ReporteVentas.PorTipoCliente> tipos = Arrays.stream(TipoCliente.values())
            .map(t -> ventasTipo.stream().filter(v -> v.tipoCliente() == t).findFirst()
                  .orElse(new ReporteVentas.PorTipoCliente(t, 0, CERO, CERO, CERO)))
            .toList();

      ReporteVentas.Totales totales = new ReporteVentas.Totales(
            tipos.stream().mapToInt(ReporteVentas.PorTipoCliente::pedidos).sum(),
            categorias.stream().mapToLong(ReporteVentas.PorCategoria::unidades).sum(),
            sumar(tipos.stream().map(ReporteVentas.PorTipoCliente::subtotal).toList()),
            sumar(tipos.stream().map(ReporteVentas.PorTipoCliente::descuento).toList()),
            sumar(tipos.stream().map(ReporteVentas.PorTipoCliente::importeTotal).toList()));

      return new ReporteVentas(desde, hasta, categorias, tipos, totales);
   }

   private LocalDate hoy() {
      return LocalDate.now(reloj.withZone(zona));
   }

   private void rechazarFutura(String campo, LocalDate fecha) {
      if (fecha.isAfter(hoy())) {
         throw new ValidacionException(Map.of(campo, "La fecha no puede ser posterior a la actual"));
      }
   }

   private OffsetDateTime inicioDelDia(LocalDate fecha) {
      return fecha.atStartOfDay(zona).toOffsetDateTime();
   }

   private static BigDecimal sumar(List<BigDecimal> montos) {
      return montos.stream().reduce(CERO, BigDecimal::add);
   }

   private static LocalDate convertirFecha(String campo, String texto) {
      if (texto == null || texto.isBlank()) {
         throw new ValidacionException(Map.of(campo, "La fecha es obligatoria"));
      }
      try {
         return LocalDate.parse(texto.trim());
      } catch (DateTimeParseException e) {
         throw new ValidacionException(Map.of(campo, "Use el formato AAAA-MM-DD"));
      }
   }
}