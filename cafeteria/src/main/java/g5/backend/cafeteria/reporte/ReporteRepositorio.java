package g5.backend.cafeteria.reporte;

import g5.backend.cafeteria.cliente.TipoCliente;
import g5.backend.cafeteria.producto.TipoProducto;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

/** Consultas de ventas sobre los pedidos registrados en el intervalo [inicio, fin). */
@Repository
public class ReporteRepositorio {

   public record Conteos(int entregados, BigDecimal totalVendido, int cancelados, int noRetirados) {
   }

   private static final String RANGO = "p.fecha_registro >= ? and p.fecha_registro < ?";

   private final JdbcTemplate jdbc;

   public ReporteRepositorio(JdbcTemplate jdbc) {
      this.jdbc = jdbc;
   }

   public Conteos contar(OffsetDateTime inicio, OffsetDateTime fin) {
      return jdbc.queryForObject(
            "select count(*) filter (where p.estado = 'entregado') as entregados, "
                  + "coalesce(sum(p.importe_total) filter (where p.estado = 'entregado'), 0.00) as total, "
                  + "count(*) filter (where p.estado = 'cancelado') as cancelados, "
                  + "count(*) filter (where p.estado = 'no_retirado') as no_retirados "
                  + "from pedido p where " + RANGO,
            (rs, n) -> new Conteos(rs.getInt("entregados"), rs.getBigDecimal("total"),
                  rs.getInt("cancelados"), rs.getInt("no_retirados")),
            inicio, fin);
   }

   /** Unidades por producto en pedidos entregados, sin ordenar. */
   public List<ResumenDiario.ProductoVendido> unidadesPorProducto(OffsetDateTime inicio, OffsetDateTime fin) {
      return jdbc.query(
            "select pr.nombre, sum(d.cantidad) as unidades from pedido p "
                  + "join detalle_pedido d on d.id_pedido = p.id_pedido "
                  + "join producto pr on pr.codigo_producto = d.codigo_producto "
                  + "where p.estado = 'entregado' and " + RANGO
                  + " group by pr.codigo_producto, pr.nombre",
            (rs, n) -> new ResumenDiario.ProductoVendido(rs.getString("nombre"), rs.getLong("unidades")),
            inicio, fin);
   }

   public List<ReporteVentas.PorCategoria> porCategoria(OffsetDateTime inicio, OffsetDateTime fin) {
      return jdbc.query(
            "select pr.tipo_producto::text as categoria, sum(d.cantidad) as unidades, "
                  + "sum(d.cantidad * d.precio_unitario) as importe from pedido p "
                  + "join detalle_pedido d on d.id_pedido = p.id_pedido "
                  + "join producto pr on pr.codigo_producto = d.codigo_producto "
                  + "where p.estado = 'entregado' and " + RANGO
                  + " group by pr.tipo_producto",
            (rs, n) -> new ReporteVentas.PorCategoria(TipoProducto.desdeTexto(rs.getString("categoria")),
                  rs.getLong("unidades"), rs.getBigDecimal("importe")),
            inicio, fin);
   }

   public List<ReporteVentas.PorTipoCliente> porTipoCliente(OffsetDateTime inicio, OffsetDateTime fin) {
      return jdbc.query(
            "select c.tipo_cliente::text as tipo, count(*) as pedidos, sum(p.subtotal) as subtotal, "
                  + "sum(p.descuento) as descuento, sum(p.importe_total) as importe from pedido p "
                  + "join cliente c on c.codigo_cliente = p.codigo_cliente "
                  + "where p.estado = 'entregado' and " + RANGO
                  + " group by c.tipo_cliente",
            (rs, n) -> new ReporteVentas.PorTipoCliente(TipoCliente.desdeTexto(rs.getString("tipo")),
                  rs.getInt("pedidos"), rs.getBigDecimal("subtotal"),
                  rs.getBigDecimal("descuento"), rs.getBigDecimal("importe")),
            inicio, fin);
   }
}
