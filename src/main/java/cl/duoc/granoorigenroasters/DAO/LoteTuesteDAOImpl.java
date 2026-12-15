package cl.duoc.granoorigenroasters.DAO;

import cl.duoc.granoorigenroasters.model.LoteTueste;
import cl.duoc.granoorigenroasters.model.MaestroTostador;
import cl.duoc.granoorigenroasters.model.TuesteEspresso;
import cl.duoc.granoorigenroasters.model.TuesteFiltro;
import cl.duoc.granoorigenroasters.utils.Conexion;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;

public class LoteTuesteDAOImpl implements LoteTuesteDAO {

    private static final String SELECT_BASE = "SELECT l.*, t.nombre_completo, t.certificacion_qgrader\n" +
                                              "FROM lote_tueste l\n" +
                                              "INNER JOIN maestro_tostador t ON l.codigo_tostador = t.codigo_tostador\n";

    @Override
    public boolean insertar(LoteTueste l) throws SQLException {
        String sql = "INSERT INTO lote_tueste(codigo_lote,variedad_grano,peso_verde_kg,estado,codigo_tostador,fecha_consumo_preferente,\n" +
                     "                        tipo,nivel_acidez,perfil_tueste,notas_florales,porcentaje_robusta,tiempo_desarrollo_seg,descafeinado_natural)\n" +
                     "VALUES(?,?,?,?,?,?,?,?,?,?,?,?,?)\n";
        try (Connection con = new Conexion().abrirConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, l.getCodigoLote());
            ps.setString(2, l.getVariedadGrano());
            ps.setDouble(3, l.getPesoVerdeKg());
            ps.setString(4, l.getEstado());
            ps.setString(5, l.getTostador().getCodigoTostador());
            ps.setDate(6, Date.valueOf(l.getFechaConsumoPreferente()));
            asignarTipoYEspecificos(ps, l, 7);
            return ps.executeUpdate() == 1;
        }
    }

    @Override
    public boolean actualizar(LoteTueste l) throws SQLException {
        String sql = "UPDATE lote_tueste\n" +
                     "SET variedad_grano=?, peso_verde_kg=?, estado=?, codigo_tostador=?, fecha_consumo_preferente=?,\n" +
                     "    tipo=?, nivel_acidez=?, perfil_tueste=?, notas_florales=?, porcentaje_robusta=?, tiempo_desarrollo_seg=?, descafeinado_natural=?\n" +
                     "WHERE codigo_lote=?\n";
        try (Connection con = new Conexion().abrirConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, l.getVariedadGrano());
            ps.setDouble(2, l.getPesoVerdeKg());
            ps.setString(3, l.getEstado());
            ps.setString(4, l.getTostador().getCodigoTostador());
            ps.setDate(5, Date.valueOf(l.getFechaConsumoPreferente()));
            asignarTipoYEspecificos(ps, l, 6);
            ps.setString(13, l.getCodigoLote());
            return ps.executeUpdate() == 1;
        }
    }

    @Override
    public boolean eliminar(String codigoLote) throws SQLException {
        String sql = "DELETE FROM lote_tueste WHERE codigo_lote=?";
        try (Connection con = new Conexion().abrirConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, codigoLote);
            return ps.executeUpdate() == 1;
        }
    }

    @Override
    public ArrayList<LoteTueste> listar() throws SQLException {
        return consultarLista(SELECT_BASE + " ORDER BY l.codigo_lote", null);
    }

    @Override
    public ArrayList<LoteTueste> listar(String tipo) throws SQLException {
        return consultarLista(SELECT_BASE + " WHERE l.tipo=? ORDER BY l.codigo_lote", tipo);
    }

    @Override
    public LoteTueste buscarPorCodigo(String codigoLote) throws SQLException {
        String sql = SELECT_BASE + " WHERE l.codigo_lote=?";
        try (Connection con = new Conexion().abrirConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, codigoLote);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapear(rs, crearTostador(rs));
                }
            }
        }
        return null;
    }


    private ArrayList<LoteTueste> consultarLista(String sql, String tipo) throws SQLException {
        ArrayList<LoteTueste> lotes = new ArrayList<>();
        HashMap<String, MaestroTostador> tostadores = new HashMap<>();
        try (Connection con = new Conexion().abrirConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            if (tipo != null) {
                ps.setString(1, tipo);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String codigoTostador = rs.getString("codigo_tostador");
                    MaestroTostador t = tostadores.get(codigoTostador);
                    if (t == null) {
                        t = crearTostador(rs);
                        tostadores.put(codigoTostador, t);
                    }
                    lotes.add(mapear(rs, t));
                }
            }
        }
        return lotes;
    }

    private MaestroTostador crearTostador(ResultSet rs) throws SQLException {
        return new MaestroTostador(rs.getString("codigo_tostador"),
                rs.getString("nombre_completo"),
                rs.getBoolean("certificacion_qgrader"));
    }

    private LoteTueste mapear(ResultSet rs, MaestroTostador t) throws SQLException {
        String codigo = rs.getString("codigo_lote");
        String variedad = rs.getString("variedad_grano");
        double peso = rs.getDouble("peso_verde_kg");
        LocalDate fecha = rs.getDate("fecha_consumo_preferente").toLocalDate();

        LoteTueste l;
        if (rs.getString("tipo").equals("FILTRO")) {
            l = new TuesteFiltro(codigo, variedad, peso, t, fecha,
                    rs.getInt("nivel_acidez"), rs.getString("perfil_tueste"), rs.getBoolean("notas_florales"));
        } else {
            l = new TuesteEspresso(codigo, variedad, peso, t, fecha,
                    rs.getInt("porcentaje_robusta"), rs.getInt("tiempo_desarrollo_seg"), rs.getBoolean("descafeinado_natural"));
        }
        l.setEstado(rs.getString("estado"));
        t.agregarLote(l);
        return l;
    }

    private void asignarTipoYEspecificos(PreparedStatement ps, LoteTueste l, int i) throws SQLException {
        if (l instanceof TuesteFiltro tf) {
            ps.setString(i, "FILTRO");
            ps.setInt(i + 1, tf.getNivelAcidez());
            ps.setString(i + 2, tf.getPerfilTueste());
            ps.setBoolean(i + 3, tf.isNotasFlorales());
            ps.setNull(i + 4, Types.INTEGER);
            ps.setNull(i + 5, Types.INTEGER);
            ps.setNull(i + 6, Types.BOOLEAN);
        } else if (l instanceof TuesteEspresso te) {
            ps.setString(i, "ESPRESSO");
            ps.setNull(i + 1, Types.INTEGER);
            ps.setNull(i + 2, Types.VARCHAR);
            ps.setNull(i + 3, Types.BOOLEAN);
            ps.setInt(i + 4, te.getPorcentajeRobusta());
            ps.setInt(i + 5, te.getTiempoDesarrolloSeg());
            ps.setBoolean(i + 6, te.isDescafeinadoNatural());
        }
    }
}
