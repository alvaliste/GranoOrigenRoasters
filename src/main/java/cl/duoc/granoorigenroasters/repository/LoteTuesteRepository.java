package cl.duoc.granoorigen.repository;

import cl.duoc.granoorigen.model.LoteTueste;
import cl.duoc.granoorigen.model.MaestroTostador;
import cl.duoc.granoorigen.model.TuesteEspresso;
import cl.duoc.granoorigen.model.TuesteFiltro;
import cl.duoc.granoorigen.utils.Conexion;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;

public class LoteTuesteRepository {
    private Connection coneLocal;

    public LoteTuesteRepository() {
    }

    //CRUD:
    public boolean agregarLote(LoteTueste l) throws SQLException {
        boolean resp = false;
        try {
            coneLocal = new Conexion().getCone();
            String sql = """
                         INSERT INTO lote_tueste(codigo_lote,variedad_grano,peso_verde_kg,estado,codigo_tostador,fecha_consumo_preferente,tipo,nivel_acidez,perfil_tueste,notas_florales,porcentaje_robusta,tiempo_desarrollo_seg,descafeinado_natural)
                         VALUES(?,?,?,?,?,?,?,?,?,?,?,?,?)
                         """;
            PreparedStatement ps = coneLocal.prepareStatement(sql);
            ps.setString(1, l.getCodigoLote() );
            ps.setString(2, l.getVariedadGrano() );
            ps.setDouble(3, l.getPesoVerdeKg() );
            ps.setString(4, l.getEstado() );
            ps.setString(5, l.getTostador().getCodigoTostador() );
            ps.setDate(6, Date.valueOf(l.getFechaConsumoPreferente()) );
            if(l instanceof TuesteFiltro tf){
                ps.setString(7, "FILTRO");
                ps.setInt(8, tf.getNivelAcidez() );
                ps.setString(9, tf.getPerfilTueste() );
                ps.setBoolean(10, tf.isNotasFlorales() );
                ps.setNull(11, Types.INTEGER);
                ps.setNull(12, Types.INTEGER);
                ps.setNull(13, Types.BOOLEAN);
            }else if(l instanceof TuesteEspresso te){
                ps.setString(7, "ESPRESSO");
                ps.setNull(8, Types.INTEGER);
                ps.setNull(9, Types.VARCHAR);
                ps.setNull(10, Types.BOOLEAN);
                ps.setInt(11, te.getPorcentajeRobusta() );
                ps.setInt(12, te.getTiempoDesarrolloSeg() );
                ps.setBoolean(13, te.isDescafeinadoNatural() );
            }
            int i = ps.executeUpdate();
            if(i==1){
                resp = true;
            }
        }catch (Exception ex){
            System.err.println( ex.getMessage() );
        }finally {
            coneLocal.close();
        }
        return resp;
    }

    public boolean modificarLote(LoteTueste l) throws SQLException {
        boolean resp = false;
        try {
            coneLocal = new Conexion().getCone();
            String sql = """
                         UPDATE lote_tueste
                         SET variedad_grano=?, peso_verde_kg=?, estado=?, codigo_tostador=?, fecha_consumo_preferente=?, tipo=?, nivel_acidez=?, perfil_tueste=?, notas_florales=?, porcentaje_robusta=?, tiempo_desarrollo_seg=?, descafeinado_natural=?
                         WHERE codigo_lote=?
                         """;
            PreparedStatement ps = coneLocal.prepareStatement(sql);
            ps.setString(1, l.getVariedadGrano() );
            ps.setDouble(2, l.getPesoVerdeKg() );
            ps.setString(3, l.getEstado() );
            ps.setString(4, l.getTostador().getCodigoTostador() );
            ps.setDate(5, Date.valueOf(l.getFechaConsumoPreferente()) );
            if(l instanceof TuesteFiltro tf){
                ps.setString(6, "FILTRO");
                ps.setInt(7, tf.getNivelAcidez() );
                ps.setString(8, tf.getPerfilTueste() );
                ps.setBoolean(9, tf.isNotasFlorales() );
                ps.setNull(10, Types.INTEGER);
                ps.setNull(11, Types.INTEGER);
                ps.setNull(12, Types.BOOLEAN);
            }else if(l instanceof TuesteEspresso te){
                ps.setString(6, "ESPRESSO");
                ps.setNull(7, Types.INTEGER);
                ps.setNull(8, Types.VARCHAR);
                ps.setNull(9, Types.BOOLEAN);
                ps.setInt(10, te.getPorcentajeRobusta() );
                ps.setInt(11, te.getTiempoDesarrolloSeg() );
                ps.setBoolean(12, te.isDescafeinadoNatural() );
            }
            ps.setString(13, l.getCodigoLote() );
            int i = ps.executeUpdate();
            if(i==1){
                resp = true;
            }
        }catch (Exception ex){
            System.err.println( ex.getMessage() );
        }finally {
            coneLocal.close();
        }
        return resp;
    }

    public boolean eliminarLote(String codigo_lote) throws SQLException {
        boolean resp = false;
        try {
            coneLocal = new Conexion().getCone();
            String sql = """
                         DELETE FROM lote_tueste
                         WHERE codigo_lote=?
                         """;
            PreparedStatement ps = coneLocal.prepareStatement(sql);
            ps.setString(1, codigo_lote );
            int i = ps.executeUpdate();
            if(i==1){
                resp = true;
            }
        }catch (Exception ex){
            System.err.println( ex.getMessage() );
        }finally {
            coneLocal.close();
        }
        return resp;
    }

    public ArrayList<LoteTueste> obtenerLotes() throws SQLException {
        ArrayList<LoteTueste> lotes = new ArrayList<>();
        try {
            coneLocal = new Conexion().getCone();
            String sql = "SELECT * FROM lote_tueste l INNER JOIN maestro_tostador t ON l.codigo_tostador=t.codigo_tostador";
            PreparedStatement ps = coneLocal.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            while( rs.next() ){
                LoteTueste l;
                String codigo_lote = rs.getString(1);
                String variedad_grano = rs.getString(2);
                double peso_verde_kg = rs.getDouble(3);
                String estado = rs.getString(4);
                LocalDate fecha_consumo = rs.getDate(6).toLocalDate();
                MaestroTostador t = new MaestroTostador(rs.getString(14),rs.getString(15),rs.getBoolean(16));

                String tipo = rs.getString(7);
                if(tipo.equals("FILTRO")){
                    int nivel_acidez = rs.getInt(8);
                    String perfil_tueste = rs.getString(9);
                    boolean notas_florales = rs.getBoolean(10);
                    l = new TuesteFiltro(codigo_lote,variedad_grano,peso_verde_kg,t,fecha_consumo,nivel_acidez,perfil_tueste,notas_florales);
                }else{
                    int porcentaje_robusta = rs.getInt(11);
                    int tiempo_desarrollo_seg = rs.getInt(12);
                    boolean descafeinado_natural = rs.getBoolean(13);
                    l = new TuesteEspresso(codigo_lote,variedad_grano,peso_verde_kg,t,fecha_consumo,porcentaje_robusta,tiempo_desarrollo_seg,descafeinado_natural);
                }
                l.setEstado(estado);
                t.agregarLote(l);
                lotes.add(l);
            }
        }catch (Exception ex){
            System.err.println( ex.getMessage() );
        }finally {
            coneLocal.close();
        }
        return lotes;
    }

    public LoteTueste obtenerLote(String codigo_lote) throws SQLException {
        LoteTueste l = null;
        try {
            coneLocal = new Conexion().getCone();
            String sql = "SELECT * FROM lote_tueste l INNER JOIN maestro_tostador t ON l.codigo_tostador=t.codigo_tostador WHERE l.codigo_lote=?";
            PreparedStatement ps = coneLocal.prepareStatement(sql);
            ps.setString(1, codigo_lote);
            ResultSet rs = ps.executeQuery();
            while( rs.next() ){
                String variedad_grano = rs.getString(2);
                double peso_verde_kg = rs.getDouble(3);
                String estado = rs.getString(4);
                LocalDate fecha_consumo = rs.getDate(6).toLocalDate();
                MaestroTostador t = new MaestroTostador(rs.getString(14),rs.getString(15),rs.getBoolean(16));

                String tipo = rs.getString(7);
                if(tipo.equals("FILTRO")){
                    int nivel_acidez = rs.getInt(8);
                    String perfil_tueste = rs.getString(9);
                    boolean notas_florales = rs.getBoolean(10);
                    l = new TuesteFiltro(codigo_lote,variedad_grano,peso_verde_kg,t,fecha_consumo,nivel_acidez,perfil_tueste,notas_florales);
                }else{
                    int porcentaje_robusta = rs.getInt(11);
                    int tiempo_desarrollo_seg = rs.getInt(12);
                    boolean descafeinado_natural = rs.getBoolean(13);
                    l = new TuesteEspresso(codigo_lote,variedad_grano,peso_verde_kg,t,fecha_consumo,porcentaje_robusta,tiempo_desarrollo_seg,descafeinado_natural);
                }
                l.setEstado(estado);
                t.agregarLote(l);
            }
        }catch (Exception ex){
            System.err.println( ex.getMessage() );
        }finally {
            coneLocal.close();
        }
        return l;
    }

    //Maestros tostadores (entidad relacionada):
    public boolean agregarTostador(MaestroTostador t) throws SQLException {
        boolean resp = false;
        try {
            coneLocal = new Conexion().getCone();
            String sql = """
                         INSERT INTO maestro_tostador(codigo_tostador,nombre_completo,certificacion_qgrader)
                         VALUES(?,?,?)
                         """;
            PreparedStatement ps = coneLocal.prepareStatement(sql);
            ps.setString(1, t.getCodigoTostador() );
            ps.setString(2, t.getNombreCompleto() );
            ps.setBoolean(3, t.isCertificacionQGrader() );
            int i = ps.executeUpdate();
            if(i==1){
                resp = true;
            }
        }catch (Exception ex){
            System.err.println( ex.getMessage() );
        }finally {
            coneLocal.close();
        }
        return resp;
    }

    public ArrayList<MaestroTostador> obtenerTostadores() throws SQLException {
        ArrayList<MaestroTostador> tostadores = new ArrayList<>();
        try {
            coneLocal = new Conexion().getCone();
            String sql = "SELECT * FROM maestro_tostador ORDER BY codigo_tostador";
            PreparedStatement ps = coneLocal.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            while( rs.next() ){
                String codigo_tostador = rs.getString(1);
                String nombre_completo = rs.getString(2);
                boolean certificacion_qgrader = rs.getBoolean(3);
                tostadores.add( new MaestroTostador(codigo_tostador,nombre_completo,certificacion_qgrader) );
            }
        }catch (Exception ex){
            System.err.println( ex.getMessage() );
        }finally {
            coneLocal.close();
        }
        return tostadores;
    }

    public MaestroTostador obtenerTostador(String codigo_tostador) throws SQLException {
        MaestroTostador t = null;
        try {
            coneLocal = new Conexion().getCone();
            String sql = "SELECT * FROM maestro_tostador WHERE codigo_tostador=?";
            PreparedStatement ps = coneLocal.prepareStatement(sql);
            ps.setString(1, codigo_tostador);
            ResultSet rs = ps.executeQuery();
            while( rs.next() ){
                String nombre_completo = rs.getString(2);
                boolean certificacion_qgrader = rs.getBoolean(3);
                t = new MaestroTostador(codigo_tostador,nombre_completo,certificacion_qgrader);
            }
        }catch (Exception ex){
            System.err.println( ex.getMessage() );
        }finally {
            coneLocal.close();
        }
        return t;
    }
}
