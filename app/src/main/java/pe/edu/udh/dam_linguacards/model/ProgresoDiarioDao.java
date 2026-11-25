package pe.edu.udh.dam_linguacards.model;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;
import java.util.List;

/**
 * Data Access Object (DAO) para 'progreso_diario'.
 */
@Dao
public interface ProgresoDiarioDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insertarOActualizar(ProgresoDiario progreso);

    @Update
    void actualizar(ProgresoDiario progreso);

    @Query("SELECT * FROM progreso_diario WHERE usuario_id = :usuarioId AND fecha = :fecha LIMIT 1")
    ProgresoDiario obtenerPorFecha(long usuarioId, String fecha);

    @Query("SELECT * FROM progreso_diario WHERE usuario_id = :usuarioId ORDER BY fecha DESC LIMIT 7")
    List<ProgresoDiario> obtenerUltimos7Dias(long usuarioId);

    @Query("SELECT SUM(repasos) FROM progreso_diario WHERE usuario_id = :usuarioId")
    int totalRepasosUsuario(long usuarioId);
}
