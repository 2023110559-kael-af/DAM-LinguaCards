package pe.edu.udh.dam_linguacards.model;

import android.content.Context;
import androidx.annotation.NonNull;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.room.migration.Migration;
import androidx.sqlite.db.SupportSQLiteDatabase;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * AppDatabase (Singleton)
 * Base de datos SQLite gestionada por Room (version 2, exportSchema = false).
 * Provee acceso a todos los DAOs y un ExecutorService para operaciones en segundo plano.
 */
@Database(
    entities = {
        Usuario.class,
        Mazo.class,
        Tarjeta.class,
        ConfiguracionEstudio.class,
        ProgresoDiario.class
    },
    version = 2,
    exportSchema = false
)
public abstract class AppDatabase extends RoomDatabase {

    private static final String DATABASE_NAME = "linguacards_db";
    private static volatile AppDatabase INSTANCIA;

    public static final Migration MIGRATION_1_2 = new Migration(1, 2) {
        @Override
        public void migrate(@NonNull SupportSQLiteDatabase db) {
            db.execSQL("CREATE TABLE IF NOT EXISTS `progreso_diario` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `usuario_id` INTEGER NOT NULL, `fecha` TEXT, `repasos` INTEGER NOT NULL, `aciertos` INTEGER NOT NULL, `errores` INTEGER NOT NULL, `meta_cumplida` INTEGER NOT NULL, FOREIGN KEY(`usuario_id`) REFERENCES `usuarios`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )");
            db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_progreso_diario_usuario_id_fecha` ON `progreso_diario` (`usuario_id`, `fecha`)");
        }
    };

    private static final int NUMERO_DE_HILOS = 4;
    public static final ExecutorService databaseWriteExecutor =
            Executors.newFixedThreadPool(NUMERO_DE_HILOS);

    public abstract UsuarioDao usuarioDao();
    public abstract MazoDao mazoDao();
    public abstract TarjetaDao tarjetaDao();
    public abstract ConfiguracionEstudioDao configuracionEstudioDao();
    public abstract ProgresoDiarioDao progresoDiarioDao();

    public static AppDatabase getInstance(final Context context) {
        if (INSTANCIA == null) {
            synchronized (AppDatabase.class) {
                if (INSTANCIA == null) {
                    INSTANCIA = Room.databaseBuilder(
                            context.getApplicationContext(),
                            AppDatabase.class,
                            DATABASE_NAME
                    )
                    .addMigrations(MIGRATION_1_2)
                    .fallbackToDestructiveMigration()
                    .addCallback(new Callback() {
                        @Override
                        public void onCreate(@NonNull SupportSQLiteDatabase db) {
                            super.onCreate(db);
                            databaseWriteExecutor.execute(() -> {
                                precargarDatosIniciales(getInstance(context));
                            });
                        }

                        @Override
                        public void onDestructiveMigration(@NonNull SupportSQLiteDatabase db) {
                            super.onDestructiveMigration(db);
                            databaseWriteExecutor.execute(() -> {
                                precargarDatosIniciales(getInstance(context));
                            });
                        }
                    })
                    .build();
                }
            }
        }
        return INSTANCIA;
    }

    private static void precargarDatosIniciales(AppDatabase db) {
        String sal = PasswordUtil.generarSal();
        String hash = PasswordUtil.hashear("12345678", sal);
        Usuario usuarioDemo = new Usuario("Estudiante UDH", "demo@udh.edu.pe", hash, sal, System.currentTimeMillis());
        long usuarioId = db.usuarioDao().insertar(usuarioDemo);

        ConfiguracionEstudio config = new ConfiguracionEstudio(usuarioId, "Intermedio", 20);
        db.configuracionEstudioDao().insertar(config);

        Mazo mazo1 = new Mazo(usuarioId, "Ingles Basico - Saludos", "es", "en", true);
        Mazo mazo2 = new Mazo(usuarioId, "Ingles - Phrasal Verbs", "es", "en", true);
        Mazo mazo3 = new Mazo(usuarioId, "Frances - Expresiones Clave", "es", "fr", true);
        Mazo mazo4 = new Mazo(usuarioId, "Aleman - Vocabulario Tech", "es", "de", true);
        Mazo mazo5 = new Mazo(usuarioId, "Italiano - Gastronomia", "es", "it", true);

        long idMazo1 = db.mazoDao().insertar(mazo1);
        long idMazo2 = db.mazoDao().insertar(mazo2);
        long idMazo3 = db.mazoDao().insertar(mazo3);
        db.mazoDao().insertar(mazo4);
        db.mazoDao().insertar(mazo5);

        db.tarjetaDao().insertar(new Tarjeta(idMazo1, "Hello", "Hola", "Hello, how are you?"));
        db.tarjetaDao().insertar(new Tarjeta(idMazo1, "Good morning", "Buenos dias", "Good morning teacher"));
        db.tarjetaDao().insertar(new Tarjeta(idMazo1, "Goodbye", "Adios", "Goodbye see you tomorrow"));

        db.tarjetaDao().insertar(new Tarjeta(idMazo2, "Water", "Agua", "I drink water in DAM classes"));
        db.tarjetaDao().insertar(new Tarjeta(idMazo2, "Book", "Libro", "I am reading a book"));
        db.tarjetaDao().insertar(new Tarjeta(idMazo2, "House", "Casa", "My house is very nice"));
        db.tarjetaDao().insertar(new Tarjeta(idMazo2, "Give up", "Rendirse", "Never give up on your goals"));
        db.tarjetaDao().insertar(new Tarjeta(idMazo2, "Look for", "Buscar", "I am looking for my phone"));

        db.tarjetaDao().insertar(new Tarjeta(idMazo3, "Bonjour", "Buenos dias", "Bonjour tout le monde"));
        db.tarjetaDao().insertar(new Tarjeta(idMazo3, "Merci", "Gracias", "Merci beaucoup"));
    }
}
