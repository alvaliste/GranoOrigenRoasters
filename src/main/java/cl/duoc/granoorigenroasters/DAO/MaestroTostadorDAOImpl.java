package cl.duoc.granoorigenroasters.DAO;

import cl.duoc.granoorigenroasters.model.MaestroTostador;
import cl.duoc.granoorigenroasters.utils.Conexion;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

public class MaestroTostadorDAOImpl implements MaestroTostadorDAO {

    @Override
    public boolean insertar(MaestroTostador t) throws SQLException {
        String sql = "INSERT INTO maestro_tostador(codigo_tostador,nombre_completo,certificacion_qgrader) VALUES(?,?,?)";
        try (Connection con = new Conexion().abrirConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, t.getCodigoTostador());
            ps.setString(2, t.getNombreCompleto());
            ps.setBoolean(3, t.isCertificacionQGrader());
            return ps.executeUpdate() == 1;
        }
    }

    @Override
    public ArrayList<MaestroTostador> listar() throws SQLException {
        ArrayList<MaestroTostador> tostadores = new ArrayList<>();
        String sql = "SELECT codigo_tostador, nombre_completo, certificacion_qgrader FROM maestro_tostador ORDER BY codigo_tostador";
        try (Connection con = new Conexion().abrirConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                tostadores.add(new MaestroTostador(rs.getString(1), rs.getString(2), rs.getBoolean(3)));
            }
        }
        return tostadores;
    }

    @Override
    public MaestroTostador buscarPorCodigo(String codigoTostador) throws SQLException {
        String sql = "SELECT codigo_tostador, nombre_completo, certificacion_qgrader FROM maestro_tostador WHERE codigo_tostador=?";
        try (Connection con = new Conexion().abrirConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, codigoTostador);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new MaestroTostador(rs.getString(1), rs.getString(2), rs.getBoolean(3));
                }
            }
        }
        return null;
    }
}
