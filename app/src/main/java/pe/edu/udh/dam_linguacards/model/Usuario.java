package pe.edu.udh.dam_linguacards.model;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.Index;
import androidx.room.PrimaryKey;
import java.io.Serializable;

/**
 * Entidad Room 'usuarios'
 * Representa al estudiante registrado en la base de datos local SQLite.
 */
@Entity(
    tableName = "usuarios",
    indices = {@Index(value = {"correo"}, unique = true)}
)
public class Usuario implements Serializable {

    @PrimaryKey(autoGenerate = true)
    private long id;

    @ColumnInfo(name = "nombre")
    private String nombre;

    @ColumnInfo(name = "correo")
    private String correo;

    @ColumnInfo(name = "clave_hash")
    private String claveHash;

    @ColumnInfo(name = "sal")
    private String sal;

    @ColumnInfo(name = "fecha_registro")
    private long fechaRegistro;

    public Usuario(String nombre, String correo, String claveHash, String sal, long fechaRegistro) {
        this.nombre = nombre;
        this.correo = correo;
        this.claveHash = claveHash;
        this.sal = sal;
        this.fechaRegistro = fechaRegistro;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getCorreo() { return correo; }
    public void setCorreo(String correo) { this.correo = correo; }
    public String getClaveHash() { return claveHash; }
    public void setClaveHash(String claveHash) { this.claveHash = claveHash; }
    public String getSal() { return sal; }
    public void setSal(String sal) { this.sal = sal; }
    public long getFechaRegistro() { return fechaRegistro; }
    public void setFechaRegistro(long fechaRegistro) { this.fechaRegistro = fechaRegistro; }
}
