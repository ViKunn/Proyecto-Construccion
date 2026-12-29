package g5.backend.cafeteria.reporte;

import g5.backend.cafeteria.auth.SesionUsuario;
import g5.backend.cafeteria.auth.TipoUsuario;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** Reportes de ventas para el personal de cafetería y el administrador. */
@RestController
@RequestMapping("/api/reportes")
public class ReporteControlador {

   private final ReporteServicio servicio;
   private final SesionUsuario sesion;

   public ReporteControlador(ReporteServicio servicio, SesionUsuario sesion) {
      this.servicio = servicio;
      this.sesion = sesion;
   }

   /** ?fecha=AAAA-MM-DD (por defecto, hoy). */
   @GetMapping("/diario")
   public ResumenDiario diario(@RequestParam(value = "fecha", required = false) String fecha,
         HttpServletRequest request) {
      sesion.exigir(request, TipoUsuario.TRABAJADOR, TipoUsuario.ADMINISTRADOR);
      return servicio.resumenDiario(fecha);
   }

   /** ?desde=AAAA-MM-DD&hasta=AAAA-MM-DD (máximo 31 días). */
   @GetMapping("/ventas")
   public ReporteVentas ventas(@RequestParam(value = "desde", required = false) String desde,
         @RequestParam(value = "hasta", required = false) String hasta,
         HttpServletRequest request) {
      sesion.exigir(request, TipoUsuario.TRABAJADOR, TipoUsuario.ADMINISTRADOR);
      return servicio.ventas(desde, hasta);
   }
}
