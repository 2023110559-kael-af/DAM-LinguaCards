package pe.edu.udh.dam_linguacards.model;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;
import java.util.List;

/**
 * Data Access Object (DAO) para la entidad Tarjeta.
 * Operaciones CRUD de tarjetas de vocabulario.
 */
@Dao
public interface TarjetaDao {

    @Insert
    long insertar(Tarjeta tarjeta);

    @Insert
    long[] insertarTodas(List<Tarjeta> tarjetas);

    @Update
    void actualizar(Tarjeta tarjeta);

    @Delete
    void eliminar(Tarjeta tarjeta);

    @Query("SELECT * FROM tarjetas WHERE id = :id LIMIT 1")
    Tarjeta obtenerPorId(long id);

    @Query("SELECT * FROM tarjetas WHERE mazo_id = :mazoId ORDER BY id ASC")
    List<Tarjeta> obtenerPorMazo(long mazoId);

    @Query("SELECT COUNT(*) FROM tarjetas WHERE mazo_id = :mazoId")
    int contarPorMazo(long mazoId);

    @Query("SELECT COUNT(*) FROM tarjetas WHERE mazo_id = :mazoId AND LOWER(TRIM(palabra)) = LOWER(TRIM(:palabra)) AND id != :tarjetaId")
    int contarDuplicados(long mazoId, String palabra, long tarjetaId);
}
