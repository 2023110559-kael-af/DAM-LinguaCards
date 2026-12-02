package pe.edu.udh.dam_linguacards.model;

import android.content.Context;
import android.media.AudioAttributes;
import android.speech.tts.TextToSpeech;
import android.util.Log;
import java.util.Locale;

/**
 * Encapsula el motor TextToSpeech (TTS) de Android para reproducir la pronunciacion
 * de las palabras en el idioma de destino del mazo.
 */
public class AudioHelper {

    private static final String TAG = "AudioHelper";

    public interface OnTtsInicializadoListener {
        void onInicializado(boolean exito);
    }

    private TextToSpeech textToSpeech;
    private boolean inicializado = false;

    public AudioHelper(Context context, OnTtsInicializadoListener listener) {
        textToSpeech = new TextToSpeech(context.getApplicationContext(), status -> {
            if (status == TextToSpeech.SUCCESS) {
                inicializado = true;
                AudioAttributes attrs = new AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .build();
                textToSpeech.setAudioAttributes(attrs);
                Log.d(TAG, "TextToSpeech inicializado correctamente.");
                if (listener != null) {
                    listener.onInicializado(true);
                }
            } else {
                inicializado = false;
                Log.e(TAG, "Error al inicializar TextToSpeech. Estado: " + status);
                if (listener != null) {
                    listener.onInicializado(false);
                }
            }
        });
    }

    public boolean idiomaDisponible(String codigoIso) {
        if (!inicializado || textToSpeech == null || codigoIso == null) {
            return false;
        }
        Locale locale = obtenerLocale(codigoIso);
        int resultado = textToSpeech.isLanguageAvailable(locale);
        return resultado == TextToSpeech.LANG_AVAILABLE ||
               resultado == TextToSpeech.LANG_COUNTRY_AVAILABLE ||
               resultado == TextToSpeech.LANG_COUNTRY_VAR_AVAILABLE;
    }

    public void hablar(String texto, String codigoIso, float velocidad) {
        if (!inicializado || textToSpeech == null || texto == null || texto.trim().isEmpty()) {
            return;
        }
        Locale locale = obtenerLocale(codigoIso);
        int langStatus = textToSpeech.setLanguage(locale);
        if (langStatus == TextToSpeech.LANG_MISSING_DATA || langStatus == TextToSpeech.LANG_NOT_SUPPORTED) {
            int fallback = textToSpeech.setLanguage(Locale.US);
            if (fallback == TextToSpeech.LANG_MISSING_DATA || fallback == TextToSpeech.LANG_NOT_SUPPORTED) {
                textToSpeech.setLanguage(Locale.getDefault());
            }
        }
        textToSpeech.setSpeechRate(velocidad);
        textToSpeech.speak(texto, TextToSpeech.QUEUE_FLUSH, null, "LINGUA_TTS_" + System.currentTimeMillis());
    }

    public void detener() {
        if (textToSpeech != null) {
            textToSpeech.stop();
        }
    }

    public void liberar() {
        if (textToSpeech != null) {
            try {
                textToSpeech.stop();
                textToSpeech.shutdown();
            } catch (Exception e) {
                Log.e(TAG, "Error al liberar TextToSpeech: " + e.getMessage());
            } finally {
                textToSpeech = null;
                inicializado = false;
            }
        }
    }

    public boolean estaInicializado() {
        return inicializado;
    }

    private Locale obtenerLocale(String codigoIso) {
        if (codigoIso == null || codigoIso.trim().isEmpty()) {
            return Locale.getDefault();
        }
        String limpio = codigoIso.trim().toLowerCase();
        if ("en".equals(limpio)) {
            return Locale.US;
        } else if ("es".equals(limpio)) {
            return Locale.forLanguageTag("es-ES");
        } else if ("fr".equals(limpio)) {
            return Locale.FRENCH;
        } else if ("de".equals(limpio)) {
            return Locale.GERMAN;
        } else if ("it".equals(limpio)) {
            return Locale.ITALIAN;
        }
        return Locale.forLanguageTag(limpio);
    }
}
