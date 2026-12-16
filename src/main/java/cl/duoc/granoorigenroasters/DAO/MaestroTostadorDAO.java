package cl.duoc.granoorigenroasters.DAO;

import cl.duoc.granoorigenroasters.model.MaestroTostador;

import java.sql.SQLException;
import java.util.ArrayList;

public interface MaestroTostadorDAO {
    boolean insertar(MaestroTostador tostador) throws SQLException;

    ArrayList<MaestroTostador> listar() throws SQLException;

    MaestroTostador buscarPorCodigo(String codigoTostador) throws SQLException;
}
