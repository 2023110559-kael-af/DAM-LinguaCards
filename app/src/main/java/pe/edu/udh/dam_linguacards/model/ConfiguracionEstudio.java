package pe.edu.udh.dam_linguacards.model;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;
import java.io.Serializable;

/**
 * Entidad Room 'configuracion_estudio'
 * Almacena el nivel de dificultad actual y la meta diaria del estudiante.
 */
@Entity(
    tableName = "configuracion_estudio",
    foreignKeys = @ForeignKey(
        entity = Usuario.class,
        parentColumns = "id",
        childColumns = "usuario_id",
        onDelete = ForeignKey.CASCADE
    ),
    indices = {@Index("usuario_id")}
)
public class ConfiguracionEstudio implements Serializable {

    @PrimaryKey(autoGenerate = true)
    private long id;

    @ColumnInfo(name = "usuario_id")
    private long usuarioId;

    @ColumnInfo(name = "nivel")
    private String nivel;

    @ColumnInfo(name = "meta_diaria", defaultValue = "20")
    private int metaDiaria;

    public ConfiguracionEstudio(long usuarioId, String nivel, int metaDiaria) {
        this.usuarioId = usuarioId;
        this.nivel = nivel;
        this.metaDiaria = metaDiaria;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public long getUsuarioId() { return usuarioId; }
    public void setUsuarioId(long usuarioId) { this.usuarioId = usuarioId; }
    public String getNivel() { return nivel; }
    public void setNivel(String nivel) { this.nivel = nivel; }
    public int getMetaDiaria() { return metaDiaria; }
    public void setMetaDiaria(int metaDiaria) { this.metaDiaria = metaDiaria; }
}
