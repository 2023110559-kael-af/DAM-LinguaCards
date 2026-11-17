package pe.edu.udh.dam_linguacards.model;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Ignore;
import androidx.room.Index;
import androidx.room.PrimaryKey;
import java.io.Serializable;

/**
 * Entidad Room 'tarjetas'
 * Representa una tarjeta de vocabulario con palabra, traduccion y ejemplo.
 */
@Entity(
    tableName = "tarjetas",
    foreignKeys = @ForeignKey(
        entity = Mazo.class,
        parentColumns = "id",
        childColumns = "mazo_id",
        onDelete = ForeignKey.CASCADE
    ),
    indices = {
        @Index("mazo_id"),
        @Index(value = {"mazo_id", "palabra"}, unique = true)
    }
)
public class Tarjeta implements Serializable {

    @PrimaryKey(autoGenerate = true)
    private long id;

    @ColumnInfo(name = "mazo_id")
    private long mazoId;

    @ColumnInfo(name = "palabra")
    private String palabra;

    @ColumnInfo(name = "traduccion")
    private String traduccion;

    @ColumnInfo(name = "ejemplo")
    private String ejemplo;

    public Tarjeta(long mazoId, String palabra, String traduccion, String ejemplo) {
        this.mazoId = mazoId;
        this.palabra = palabra;
        this.traduccion = traduccion;
        this.ejemplo = ejemplo;
    }

    @Ignore
    public Tarjeta(long id, long mazoId, String palabra, String traduccion, String ejemplo) {
        this.id = id;
        this.mazoId = mazoId;
        this.palabra = palabra;
        this.traduccion = traduccion;
        this.ejemplo = ejemplo;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public long getMazoId() { return mazoId; }
    public void setMazoId(long mazoId) { this.mazoId = mazoId; }
    public String getPalabra() { return palabra; }
    public void setPalabra(String palabra) { this.palabra = palabra; }
    public String getTraduccion() { return traduccion; }
    public void setTraduccion(String traduccion) { this.traduccion = traduccion; }
    public String getEjemplo() { return ejemplo; }
    public void setEjemplo(String ejemplo) { this.ejemplo = ejemplo; }
}
