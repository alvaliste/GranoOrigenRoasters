package cl.duoc.granoorigenroasters.repository;

import cl.duoc.granoorigenroasters.dao.LoteTuesteDAO;
import cl.duoc.granoorigenroasters.dao.LoteTuesteDAOImpl;
import cl.duoc.granoorigenroasters.dao.MaestroTostadorDAO;
import cl.duoc.granoorigenroasters.dao.MaestroTostadorDAOImpl;
import cl.duoc.granoorigenroasters.model.LoteTueste;
import cl.duoc.granoorigenroasters.model.MaestroTostador;

import java.sql.SQLException;
import java.util.ArrayList;

public class LoteTuesteRepository {
    private final LoteTuesteDAO loteDAO;
    private final MaestroTostadorDAO tostadorDAO;

    public LoteTuesteRepository() {
        this.loteDAO = new LoteTuesteDAOImpl();
        this.tostadorDAO = new MaestroTostadorDAOImpl();
    }

    // Lotes
    public boolean agregarLote(LoteTueste lote) throws SQLException {
        return loteDAO.insertar(lote);
    }

    public boolean modificarLote(LoteTueste lote) throws SQLException {
        return loteDAO.actualizar(lote);
    }

    public boolean eliminarLote(String codigoLote) throws SQLException {
        return loteDAO.eliminar(codigoLote);
    }

    public ArrayList<LoteTueste> obtenerLotes() throws SQLException {
        return loteDAO.listar();
    }

    public ArrayList<LoteTueste> obtenerLotes(String tipo) throws SQLException {
        return loteDAO.listar(tipo);
    }

    public LoteTueste obtenerLote(String codigoLote) throws SQLException {
        return loteDAO.buscarPorCodigo(codigoLote);
    }

    // Maestros tostadores
    public boolean agregarTostador(MaestroTostador tostador) throws SQLException {
        return tostadorDAO.insertar(tostador);
    }

    public ArrayList<MaestroTostador> obtenerTostadores() throws SQLException {
        return tostadorDAO.listar();
    }

    public MaestroTostador obtenerTostador(String codigoTostador) throws SQLException {
        return tostadorDAO.buscarPorCodigo(codigoTostador);
    }
}
