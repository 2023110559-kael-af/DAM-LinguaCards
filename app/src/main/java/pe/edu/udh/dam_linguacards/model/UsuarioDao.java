package pe.edu.udh.dam_linguacards.model;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

/**
 * Data Access Object (DAO) para la entidad Usuario.
 * Proporciona metodos para el registro, consulta y validacion de estudiantes.
 */
@Dao
public interface UsuarioDao {

    @Insert
    long insertar(Usuario usuario);

    @Update
    void actualizar(Usuario usuario);

    @Query("SELECT * FROM usuarios WHERE correo = :correo LIMIT 1")
    Usuario buscarPorCorreo(String correo);

    @Query("SELECT * FROM usuarios WHERE id = :id LIMIT 1")
    Usuario buscarPorId(long id);

    @Query("SELECT COUNT(*) FROM usuarios WHERE correo = :correo")
    int contarPorCorreo(String correo);
}
