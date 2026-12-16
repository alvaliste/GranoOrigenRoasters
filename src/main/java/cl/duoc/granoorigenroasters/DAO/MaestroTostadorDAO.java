package cl.duoc.granoorigenroasters.DAO;

import cl.duoc.granoorigen.model.MaestroTostador;

import java.sql.SQLException;
import java.util.ArrayList;

/** Contrato de acceso a datos de los maestros tostadores. */
public interface MaestroTostadorDAO {
    boolean insertar(MaestroTostador tostador) throws SQLException;

    ArrayList<MaestroTostador> listar() throws SQLException;

    MaestroTostador buscarPorCodigo(String codigoTostador) throws SQLException;
}
