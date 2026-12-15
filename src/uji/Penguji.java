package uji;
import exception.AppException;
import util.Catatan;
public class Penguji {

    public interface Langkah {
        void jalankan() throws Exception;
    }

    private int nomor;
    private int gagal;

    public void harusDitolak(
            String nama,
            Class<? extends Exception> jenis,
            Langkah langkah) {

        try {
            langkah.jalankan();

            catat(false, nama, "tidak ditolak");

        } catch (Exception e) {

            if (jenis.isInstance(e)) {

                catat(true, nama,
                        e.getClass().getSimpleName());

            } else {

                catat(false, nama,
                        "ditolak oleh "
                                + e.getClass().getSimpleName()
                                + ", bukan "
                                + jenis.getSimpleName());
            }
        }
    }

    public void harusBerhasil(
            String nama, Langkah langkah) {

        try {

            langkah.jalankan();

            catat(true, nama, "berhasil");

        } catch (Exception e) {

            catat(false, nama,
                    "gagal: "
                            + e.getClass().getSimpleName());
        }
    }

    public void periksa(
            String nama,
            boolean kondisi,
            String keadaan) {

        catat(kondisi, nama, keadaan);
    }

    private void catat(
            boolean lulus,
            String nama,
            String keterangan) {

        nomor++;

        if (!lulus) {
            gagal++;
        }

        System.out.printf(
                "%2d. %s %s -> %s%n",
                nomor,
                lulus ? "LULUS" : "GAGAL",
                nama,
                keterangan
        );
    }

    public boolean ringkasan() {

        System.out.println();

        System.out.println(
                "Lulus " + (nomor - gagal)
                        + " dari " + nomor + " kasus."
        );

        return gagal == 0;
    }
}