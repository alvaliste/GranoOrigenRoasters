package cl.duoc.granoorigenroasters.DAO;

import cl.duoc.granoorigenroasters.model.LoteTueste;

import java.sql.SQLException;
import java.util.ArrayList;

public interface LoteTuesteDAO {
    boolean insertar(LoteTueste lote) throws SQLException;

    boolean actualizar(LoteTueste lote) throws SQLException;

    boolean eliminar(String codigoLote) throws SQLException;

    ArrayList<LoteTueste> listar() throws SQLException;

    ArrayList<LoteTueste> listar(String tipo) throws SQLException;

    LoteTueste buscarPorCodigo(String codigoLote) throws SQLException;
}
