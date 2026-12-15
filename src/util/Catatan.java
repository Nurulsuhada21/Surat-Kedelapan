package util;

import exception.AppException;

import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.logging.FileHandler;
import java.util.logging.Formatter;
import java.util.logging.Level;
import java.util.logging.LogRecord;
import java.util.logging.Logger;

/**
 * Mencatat kesalahan aplikasi Pengajuan Surat.
 * Pemilik: Koordinator Mutu.
 */
public final class Catatan {

    public static final String BERKAS = "pengajuansurat.log";

    private static final Logger LOG =
            Logger.getLogger("pengajuansurat");

    static {
        LOG.setUseParentHandlers(false);

        try {
            FileHandler berkas =
                    new FileHandler(BERKAS, true);

            berkas.setEncoding("UTF-8");
            berkas.setFormatter(new SatuBaris());

            LOG.addHandler(berkas);

        } catch (IOException e) {
            System.err.println(
                    "Berkas log tidak dapat dibuka: "
                            + e.getMessage());
        }
    }

    private Catatan() {
    }

    public static Logger log() {
        return LOG;
    }

    // Mencatat kesalahan aplikasi
    public static void kesalahan(AppException e) {

        Level tingkat = e.tingkatCatatan();

        String ringkas =
                e.getClass().getSimpleName()
                        + ": " + e.getMessage();

        if (tingkat.intValue()
                >= Level.WARNING.intValue()) {

            LOG.log(tingkat, ringkas, e);

        } else {

            LOG.log(tingkat, ringkas);
        }
    }

    // Menangkap exception yang tidak tertangani
    public static void pasangJaringTerakhir() {

        Thread.setDefaultUncaughtExceptionHandler(
                (thread, e) ->
                        LOG.log(
                                Level.SEVERE,
                                "tidak tertangkap di "
                                        + thread.getName(),
                                e
                        )
        );
    }

    // Mengatur format catatan log
    private static class SatuBaris extends Formatter {

        private final SimpleDateFormat waktu =
                new SimpleDateFormat(
                        "yyyy-MM-dd HH:mm:ss");

        @Override
        public String format(LogRecord r) {

            StringBuilder sb = new StringBuilder();

            sb.append(waktu.format(
                            new Date(r.getMillis())))
                    .append(' ')
                    .append(r.getLevel())
                    .append(' ')
                    .append(r.getMessage())
                    .append(System.lineSeparator());

            if (r.getThrown() != null) {

                StringWriter runutan =
                        new StringWriter();

                r.getThrown().printStackTrace(
                        new PrintWriter(runutan));

                sb.append(runutan);
            }

            return sb.toString();
        }
    }
}