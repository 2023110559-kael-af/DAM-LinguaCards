package pe.edu.udh.dam_linguacards.model;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;
import java.util.List;

/**
 * Data Access Object (DAO) para la entidad Mazo.
 * Gestiona el almacenamiento local de mazos de estudio.
 */
@Dao
public interface MazoDao {

    @Insert
    long insertar(Mazo mazo);

    @Insert
    long[] insertarTodos(List<Mazo> mazos);

    @Update
    void actualizar(Mazo mazo);

    @Delete
    void eliminar(Mazo mazo);

    @Query("DELETE FROM mazos WHERE id = :id")
    void eliminarPorId(long id);

    @Query("SELECT * FROM mazos WHERE usuario_id = :usuarioId ORDER BY id ASC")
    List<Mazo> obtenerPorUsuario(long usuarioId);

    @Query("SELECT * FROM mazos ORDER BY id ASC")
    List<Mazo> listarTodos();

    @Query("SELECT * FROM mazos WHERE id = :id LIMIT 1")
    Mazo obtenerPorId(long id);

    @Query("SELECT COUNT(*) FROM mazos WHERE usuario_id = :usuarioId")
    int contarPorUsuario(long usuarioId);
}
