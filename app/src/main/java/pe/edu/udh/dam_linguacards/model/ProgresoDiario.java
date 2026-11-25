package pe.edu.udh.dam_linguacards.model;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;
import java.io.Serializable;

/**
 * Entidad Room 'progreso_diario'
 * Registra el avance diario de repasos del estudiante para la meta diaria.
 */
@Entity(
    tableName = "progreso_diario",
    foreignKeys = @ForeignKey(
        entity = Usuario.class,
        parentColumns = "id",
        childColumns = "usuario_id",
        onDelete = ForeignKey.CASCADE
    ),
    indices = {@Index(value = {"usuario_id", "fecha"}, unique = true)}
)
public class ProgresoDiario implements Serializable {

    @PrimaryKey(autoGenerate = true)
    private long id;

    @ColumnInfo(name = "usuario_id")
    private long usuarioId;

    @ColumnInfo(name = "fecha")
    private String fecha;

    @ColumnInfo(name = "repasos")
    private int repasos;

    @ColumnInfo(name = "aciertos")
    private int aciertos;

    @ColumnInfo(name = "errores")
    private int errores;

    @ColumnInfo(name = "meta_cumplida")
    private boolean metaCumplida;

    public ProgresoDiario(long usuarioId, String fecha, int repasos, int aciertos, int errores, boolean metaCumplida) {
        this.usuarioId = usuarioId;
        this.fecha = fecha;
        this.repasos = repasos;
        this.aciertos = aciertos;
        this.errores = errores;
        this.metaCumplida = metaCumplida;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public long getUsuarioId() { return usuarioId; }
    public void setUsuarioId(long usuarioId) { this.usuarioId = usuarioId; }
    public String getFecha() { return fecha; }
    public void setFecha(String fecha) { this.fecha = fecha; }
    public int getRepasos() { return repasos; }
    public void setRepasos(int repasos) { this.repasos = repasos; }
    public int getAciertos() { return aciertos; }
    public void setAciertos(int aciertos) { this.aciertos = aciertos; }
    public int getErrores() { return errores; }
    public void setErrores(int errores) { this.errores = errores; }
    public boolean isMetaCumplida() { return metaCumplida; }
    public void setMetaCumplida(boolean metaCumplida) { this.metaCumplida = metaCumplida; }
}
