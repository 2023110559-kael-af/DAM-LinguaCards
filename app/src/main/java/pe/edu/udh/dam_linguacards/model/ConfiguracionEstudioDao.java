package pe.edu.udh.dam_linguacards.model;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

/**
 * Data Access Object (DAO) para la entidad ConfiguracionEstudio.
 */
@Dao
public interface ConfiguracionEstudioDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insertar(ConfiguracionEstudio configuracion);

    @Update
    void actualizar(ConfiguracionEstudio configuracion);

    @Query("SELECT * FROM configuracion_estudio WHERE usuario_id = :usuarioId LIMIT 1")
    ConfiguracionEstudio obtenerPorUsuarioId(long usuarioId);

    @Query("UPDATE configuracion_estudio SET nivel = :nuevoNivel WHERE usuario_id = :usuarioId")
    void actualizarNivel(long usuarioId, String nuevoNivel);

    @Query("UPDATE configuracion_estudio SET meta_diaria = :nuevaMeta WHERE usuario_id = :usuarioId")
    void actualizarMetaDiaria(long usuarioId, int nuevaMeta);
}
