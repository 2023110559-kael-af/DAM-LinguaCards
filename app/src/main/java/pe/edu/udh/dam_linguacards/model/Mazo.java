package pe.edu.udh.dam_linguacards.model;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Ignore;
import androidx.room.Index;
import androidx.room.PrimaryKey;
import java.io.Serializable;

/**
 * Entidad Room 'mazos'
 * Coleccion de tarjetas de vocabulario organizadas por idioma.
 */
@Entity(
    tableName = "mazos",
    foreignKeys = @ForeignKey(
        entity = Usuario.class,
        parentColumns = "id",
        childColumns = "usuario_id",
        onDelete = ForeignKey.CASCADE
    ),
    indices = {@Index("usuario_id")}
)
public class Mazo implements Serializable {

    @PrimaryKey(autoGenerate = true)
    private long id;

    @ColumnInfo(name = "usuario_id")
    private long usuarioId;

    @ColumnInfo(name = "nombre")
    private String nombre;

    @ColumnInfo(name = "idioma_origen")
    private String idiomaOrigen;

    @ColumnInfo(name = "idioma_destino")
    private String idiomaDestino;

    @ColumnInfo(name = "predefinido")
    private boolean predefinido;

    @Ignore
    private int cantidadTarjetas;

    public Mazo(long usuarioId, String nombre, String idiomaOrigen, String idiomaDestino, boolean predefinido) {
        this.usuarioId = usuarioId;
        this.nombre = nombre;
        this.idiomaOrigen = idiomaOrigen;
        this.idiomaDestino = idiomaDestino;
        this.predefinido = predefinido;
    }

    @Ignore
    public Mazo(long id, String nombre, String idiomaOrigen, String idiomaDestino, int cantidadTarjetas) {
        this.id = id;
        this.nombre = nombre;
        this.idiomaOrigen = idiomaOrigen;
        this.idiomaDestino = idiomaDestino;
        this.cantidadTarjetas = cantidadTarjetas;
        this.usuarioId = 1;
        this.predefinido = true;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public long getUsuarioId() { return usuarioId; }
    public void setUsuarioId(long usuarioId) { this.usuarioId = usuarioId; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getIdiomaOrigen() { return idiomaOrigen; }
    public void setIdiomaOrigen(String idiomaOrigen) { this.idiomaOrigen = idiomaOrigen; }
    public String getIdiomaDestino() { return idiomaDestino; }
    public void setIdiomaDestino(String idiomaDestino) { this.idiomaDestino = idiomaDestino; }
    public boolean isPredefinido() { return predefinido; }
    public void setPredefinido(boolean predefinido) { this.predefinido = predefinido; }
    public int getCantidadTarjetas() { return cantidadTarjetas; }
    public void setCantidadTarjetas(int cantidadTarjetas) { this.cantidadTarjetas = cantidadTarjetas; }
}
