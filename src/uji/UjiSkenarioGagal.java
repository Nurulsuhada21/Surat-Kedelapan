package uji;

import dao.PengajuanDao;
import dao.MahasiswaDao;
import dao.JenisSuratDao;
import dao.PetugasDao;

import exception.AppException;
import exception.PengajuanGandaException;
import exception.StatusTidakSahException;
import exception.ValidationException;
import exception.DataDirujukException;

import model.Pengajuan;
import model.StatusPengajuan;
import model.Mahasiswa;
import model.Jenis_surat;
import model.Petugas;

import util.Catatan;

import java.util.ArrayList;
import java.util.List;
import java.util.Arrays;
import java.util.concurrent.CountDownLatch;

public class UjiSkenarioGagal {

    // DAO masing-masing modul
    private static final PengajuanDao DAO_PENGAJUAN =
            new PengajuanDao();

    private static final MahasiswaDao DAO_MAHASISWA =
            new MahasiswaDao();

    private static final JenisSuratDao DAO_JENIS_SURAT =
            new JenisSuratDao();

    private static final PetugasDao DAO_PETUGAS =
            new PetugasDao();

    // Data pengujian
    private static final int MAHASISWA = 1;
    private static final int JENIS_SURAT_A = 1;
    private static final int JENIS_SURAT_B = 2;
    private static final int PETUGAS = 1;

    private static final String TANGGAL = "2026-12-12";

    public static void main(String[] args)
            throws InterruptedException {

        Penguji uji = new Penguji();

        // ==========================================
        // PENGUJIAN MODUL PENGAJUAN
        // Nurul Suhada
        // ==========================================

        System.out.println("\n====================================");
        System.out.println("PENGUJIAN MODUL PENGAJUAN");
        System.out.println("====================================");

        try {

            ujiIsianPengajuan(uji);
            ujiAturanPengajuan(uji);
            ujiBersamaan(uji);

        } catch (AppException e) {

            uji.periksa(
                    "Skenario Pengajuan berjalan sampai selesai",
                    false,
                    e.pesanPengguna()
            );

            Catatan.kesalahan(e);
        }

        // ==========================================
        // PENGUJIAN MODUL MAHASISWA
        // Mayanda Febri Yanti
        // ==========================================

        System.out.println("\n====================================");
        System.out.println("PENGUJIAN MODUL MAHASISWA");
        System.out.println("====================================");

        try {

            ujiIsianMahasiswa(uji);
            ujiPenolakanMahasiswa(uji);

        } catch (AppException e) {

            uji.periksa(
                    "Skenario Mahasiswa berjalan sampai selesai",
                    false,
                    e.pesanPengguna()
            );

            Catatan.kesalahan(e);
        }

        // ==========================================
        // PENGUJIAN MODUL JENIS SURAT
        // Nabila Meilia Ishlahul Jannah
        // ==========================================

        System.out.println("\n====================================");
        System.out.println("PENGUJIAN MODUL JENIS SURAT");
        System.out.println("====================================");

        try {

            ujiJenisSurat(uji);

        } catch (AppException e) {

            uji.periksa(
                    "Skenario Jenis Surat berjalan sampai selesai",
                    false,
                    e.pesanPengguna()
            );

            Catatan.kesalahan(e);
        }

        // ==========================================
        // PENGUJIAN MODUL PETUGAS
        // Mulhim
        // ==========================================

        System.out.println("\n====================================");
        System.out.println("PENGUJIAN MODUL PETUGAS");
        System.out.println("====================================");

        try {

            ujiValidasiPetugas(uji);
            ujiDaoPetugas(uji);

        } catch (AppException e) {

            uji.periksa(
                    "Skenario Petugas berjalan sampai selesai",
                    false,
                    e.pesanPengguna()
            );

            Catatan.kesalahan(e);
        }

        // ==========================================
        // RINGKASAN SELURUH PENGUJIAN
        // ==========================================

        System.out.println("\n====================================");
        System.out.println("RINGKASAN SELURUH PENGUJIAN");
        System.out.println("====================================");

        uji.ringkasan();
    }


    // ==========================================
    // 1. MODUL PENGAJUAN
    // ==========================================

    private static void ujiIsianPengajuan(Penguji uji) {

        // Kasus 1: Isian pengajuan sah
        uji.harusBerhasil(
                "Pengajuan yang isiannya sah",
                () -> baru(MAHASISWA, JENIS_SURAT_A).validasi()
        );

        // Kasus 2: Tanggal kosong
        uji.harusDitolak(
                "Tanggal ajukan kosong",
                ValidationException.class,
                () -> new Pengajuan(
                        MAHASISWA,
                        JENIS_SURAT_A,
                        " ",
                        StatusPengajuan.DIAJUKAN.teks(),
                        null,
                        PETUGAS
                ).validasi()
        );

        // Kasus 3: Mahasiswa belum dipilih
        uji.harusDitolak(
                "Mahasiswa belum dipilih",
                ValidationException.class,
                () -> baru(0, JENIS_SURAT_A).validasi()
        );

        // Kasus 4: Status kosong
        uji.harusDitolak(
                "Status diubah menjadi kosong",
                StatusTidakSahException.class,
                () -> baru(
                        MAHASISWA,
                        JENIS_SURAT_A
                ).ubahStatus(null)
        );
    }


    private static void ujiAturanPengajuan(Penguji uji)
            throws AppException {

        kosongkan(MAHASISWA, JENIS_SURAT_A);
        kosongkan(MAHASISWA, JENIS_SURAT_B);

        Pengajuan pertama =
                baru(MAHASISWA, JENIS_SURAT_A);

        // Kasus 5: Pengajuan pertama berhasil
        uji.harusBerhasil(
                "Mahasiswa mengajukan jenis surat A",
                () -> DAO_PENGAJUAN.simpan(pertama)
        );

        // Kasus 6: Pengajuan ganda ditolak
        uji.harusDitolak(
                "Mahasiswa yang sama mengajukan jenis surat A lagi",
                PengajuanGandaException.class,
                () -> DAO_PENGAJUAN.simpan(
                        baru(MAHASISWA, JENIS_SURAT_A)
                )
        );

        // Kasus 7: Jenis surat berbeda diperbolehkan
        uji.harusBerhasil(
                "Mahasiswa yang sama mengajukan jenis surat B",
                () -> DAO_PENGAJUAN.simpan(
                        baru(MAHASISWA, JENIS_SURAT_B)
                )
        );

        // Kasus 8: Memastikan tidak ada data tambahan
        List<Pengajuan> a =
                baris(MAHASISWA, JENIS_SURAT_A);

        boolean tepatSatu =
                a.size() == 1 &&
                        a.get(0).getId() == pertama.getId();

        uji.periksa(
                "Penolakan tidak menambah baris",
                tepatSatu,
                "Baris jenis A: " + a.size()
                        + ", ID pertama: " + pertama.getId()
        );
    }


    private static void ujiBersamaan(Penguji uji)
            throws AppException, InterruptedException {

        kosongkan(MAHASISWA, JENIS_SURAT_A);

        String[] hasil = simpanBersamaan(
                baru(MAHASISWA, JENIS_SURAT_A),
                baru(MAHASISWA, JENIS_SURAT_A)
        );

        int tersimpan = 0;
        int ditolakGanda = 0;

        for (String h : hasil) {

            if ("tersimpan".equals(h)) {
                tersimpan++;
            }

            if ("PengajuanGandaException".equals(h)) {
                ditolakGanda++;
            }
        }

        int jumlahBaris =
                baris(MAHASISWA, JENIS_SURAT_A).size();

        // Kasus 9: Penyimpanan bersamaan
        uji.periksa(
                "Dua proses menyimpan jenis surat yang sama",
                tersimpan == 1 &&
                        ditolakGanda == 1 &&
                        jumlahBaris == 1,

                tersimpan + " tersimpan, "
                        + ditolakGanda + " ditolak karena ganda, "
                        + "Baris jenis A: " + jumlahBaris
                        + ", hasil: " + Arrays.toString(hasil)
        );
    }


    private static String[] simpanBersamaan(
            Pengajuan... daftar)
            throws InterruptedException {

        CountDownLatch aba = new CountDownLatch(1);

        String[] hasil = new String[daftar.length];

        Thread[] petugas = new Thread[daftar.length];

        for (int i = 0; i < daftar.length; i++) {

            final int k = i;

            petugas[i] = new Thread(() -> {

                try {

                    aba.await();

                    DAO_PENGAJUAN.simpan(daftar[k]);

                    hasil[k] = "tersimpan";

                } catch (Exception e) {

                    hasil[k] =
                            e.getClass().getSimpleName();
                }
            });

            petugas[i].start();
        }

        aba.countDown();

        for (Thread t : petugas) {
            t.join();
        }

        return hasil;
    }


    // ==========================================
    // 2. MODUL MAHASISWA
    // ==========================================

    private static void ujiIsianMahasiswa(Penguji uji) {

        // Kasus 10: Isian mahasiswa sah
        uji.harusBerhasil(
                "Mahasiswa yang isiannya sah",
                () -> new Mahasiswa(
                        "6304250002",
                        "Dewi",
                        "RPL 1C"
                ).validasi()
        );

        // Kasus 11: NIM 9 angka
        uji.harusDitolak(
                "NIM 9 angka",
                ValidationException.class,
                () -> new Mahasiswa(
                        "630425000",
                        "Dewi",
                        "RPL 1C"
                ).validasi()
        );

        // Kasus 12: Nama kosong
        uji.harusDitolak(
                "Nama mahasiswa kosong",
                ValidationException.class,
                () -> new Mahasiswa(
                        "6304250002",
                        " ",
                        "RPL 1C"
                ).validasi()
        );

        // Kasus 13: Kelas kosong
        uji.harusDitolak(
                "Kelas mahasiswa kosong",
                ValidationException.class,
                () -> new Mahasiswa(
                        "6304250002",
                        "Dewi",
                        " "
                ).validasi()
        );
    }


    private static void ujiPenolakanMahasiswa(Penguji uji)
            throws AppException {

        Mahasiswa mahasiswa =
                DAO_MAHASISWA.cariNim("6304250001");

        if (mahasiswa == null) {

            uji.periksa(
                    "Data awal mahasiswa tersedia",
                    false,
                    "Mahasiswa dengan NIM 6304250001 tidak ditemukan"
            );

            return;
        }

        if (DAO_PENGAJUAN.cariMahasiswa(
                mahasiswa.getId()).isEmpty()) {

            uji.periksa(
                    "Data rujukan mahasiswa tersedia",
                    false,
                    "Mahasiswa belum memiliki pengajuan"
            );

            return;
        }

        // Kasus 14: Hapus mahasiswa yang masih dirujuk
        uji.harusDitolak(
                "Hapus mahasiswa yang masih memiliki pengajuan",
                DataDirujukException.class,
                () -> DAO_MAHASISWA.hapus(mahasiswa.getId())
        );

        // Kasus 15: Memastikan mahasiswa masih ada
        boolean masihAda =
                DAO_MAHASISWA.cariNim("6304250001") != null;

        uji.periksa(
                "Mahasiswa masih ada sesudah ditolak",
                masihAda,
                masihAda
                        ? "Data mahasiswa ditemukan"
                        : "Data mahasiswa hilang"
        );
    }


    // ==========================================
    // 3. MODUL JENIS SURAT
    // ==========================================

    private static void ujiJenisSurat(Penguji uji)
            throws AppException {

        // Kasus 16: Isian jenis surat sah
        uji.harusBerhasil(
                "Isian jenis surat sah",
                () -> new Jenis_surat(
                        "SR001",
                        "Surat Aktif Kuliah",
                        "Fotokopi KTM",
                        "3"
                ).validasi()
        );

        // Kasus 17: Nama jenis surat kosong
        uji.harusDitolak(
                "Nama jenis surat kosong",
                ValidationException.class,
                () -> new Jenis_surat(
                        "SR001",
                        "",
                        "Fotokopi KTM",
                        "3"
                ).validasi()
        );

        // Kasus 18: Lama proses negatif
        uji.harusDitolak(
                "Lama proses bernilai negatif",
                ValidationException.class,
                () -> new Jenis_surat(
                        "SR001",
                        "Surat Aktif Kuliah",
                        "Fotokopi KTM",
                        "-3"
                ).validasi()
        );

        int id = JENIS_SURAT_A;

        Jenis_surat sebelum =
                DAO_JENIS_SURAT.cariId(id);

        if (sebelum == null) {

            uji.periksa(
                    "Data awal jenis surat tersedia",
                    false,
                    "Jenis surat tidak ditemukan"
            );

            return;
        }

        if (baris(MAHASISWA, id).isEmpty()) {

            uji.periksa(
                    "Data rujukan jenis surat tersedia",
                    false,
                    "Jenis surat belum digunakan oleh pengajuan uji"
            );

            return;
        }

        // Kasus 19: Hapus jenis surat yang dirujuk
        uji.harusDitolak(
                "Hapus jenis surat yang sudah digunakan",
                DataDirujukException.class,
                () -> {

                    try {

                        DAO_JENIS_SURAT.hapus(id);

                    } catch (AppException e) {

                        Catatan.kesalahan(e);

                        throw e;
                    }
                }
        );

        // Kasus 20: Memastikan jenis surat masih ada
        boolean masihAda =
                DAO_JENIS_SURAT.cariId(id) != null;

        uji.periksa(
                "Jenis surat masih ada sesudah ditolak",
                masihAda,
                masihAda
                        ? "Data jenis surat ditemukan"
                        : "Data jenis surat hilang"
        );
    }


    // ==========================================
    // 4. MODUL PETUGAS
    // ==========================================

    private static void ujiValidasiPetugas(Penguji uji) {

        // Kasus 21: Isian petugas sah
        uji.harusBerhasil(
                "Petugas dengan isian lengkap",
                () -> new Petugas(
                        "Andi Pratama",
                        "Laki-laki",
                        "081234567890",
                        "Jl. Sudirman, Bengkalis"
                ).validasi()
        );

        // Kasus 22: Nama kosong
        uji.harusDitolak(
                "Nama petugas kosong",
                ValidationException.class,
                () -> new Petugas(
                        "",
                        "Laki-laki",
                        "081234567890",
                        "Jl. Sudirman"
                ).validasi()
        );

        // Kasus 23: Jenis kelamin kosong
        uji.harusDitolak(
                "Jenis kelamin kosong",
                ValidationException.class,
                () -> new Petugas(
                        "Andi Pratama",
                        "",
                        "081234567890",
                        "Jl. Sudirman"
                ).validasi()
        );

        // Kasus 24: Nomor telepon kosong
        uji.harusDitolak(
                "Nomor telepon kosong",
                ValidationException.class,
                () -> new Petugas(
                        "Andi Pratama",
                        "Laki-laki",
                        "",
                        "Jl. Sudirman"
                ).validasi()
        );

        // Kasus 25: Alamat kosong
        uji.harusDitolak(
                "Alamat kosong",
                ValidationException.class,
                () -> new Petugas(
                        "Andi Pratama",
                        "Laki-laki",
                        "081234567890",
                        ""
                ).validasi()
        );
    }


    private static void ujiDaoPetugas(Penguji uji)
            throws AppException {

        String teleponAwal = "081234567890";
        String teleponBaru = "082345678901";

        // Memastikan nomor telepon belum digunakan
        // agar tidak mengubah atau menghapus data lain
        if (DAO_PETUGAS.cariTelepon(teleponAwal) != null ||
                DAO_PETUGAS.cariTelepon(teleponBaru) != null) {

            uji.periksa(
                    "Nomor telepon untuk data uji tersedia",
                    false,
                    "Nomor telepon uji sudah digunakan"
            );

            return;
        }

        Petugas petugas = new Petugas(
                "Andi Pratama",
                "Laki-laki",
                teleponAwal,
                "Jl. Sudirman, Bengkalis"
        );

        // Kasus 26: Simpan petugas
        uji.harusBerhasil(
                "Menyimpan data petugas",
                () -> DAO_PETUGAS.simpan(petugas)
        );

        Petugas ditemukan =
                DAO_PETUGAS.cariTelepon(teleponAwal);

        // Memastikan data yang ditemukan adalah data uji
        boolean ditemukanBenar =
                ditemukan != null &&
                        petugas.getId() > 0 &&
                        ditemukan.getId() == petugas.getId();

        // Kasus 27: Cari petugas berdasarkan telepon
        uji.periksa(
                "Mencari petugas berdasarkan telepon",
                ditemukanBenar,
                ditemukan == null
                        ? "Data tidak ditemukan"
                        : ditemukan.getNama()
        );

        if (ditemukanBenar) {

            // Kasus 28: Mengubah data petugas
            uji.harusBerhasil(
                    "Mengubah data petugas",
                    () -> {

                        ditemukan.setTelepon(teleponBaru);

                        DAO_PETUGAS.ubah(ditemukan);
                    }
            );

            // Kasus 29: Memastikan telepon berhasil diubah
            Petugas sesudah =
                    DAO_PETUGAS.cariTelepon(teleponBaru);

            boolean berubah =
                    sesudah != null &&
                            sesudah.getId() == ditemukan.getId() &&
                            DAO_PETUGAS.cariTelepon(teleponAwal) == null;

            uji.periksa(
                    "Memeriksa perubahan telepon",
                    berubah,
                    berubah
                            ? "Telepon berhasil diperbarui"
                            : "Telepon gagal diperbarui"
            );

            // Kasus 30: Menghapus data petugas
            uji.harusBerhasil(
                    "Menghapus data petugas",
                    () -> DAO_PETUGAS.hapus(ditemukan.getId())
            );
        }
    }


    // ==========================================
    // METHOD PEMBANTU
    // ==========================================

    private static Pengajuan baru(
            int mahasiswaId,
            int jenisSuratId) {

        return new Pengajuan(
                mahasiswaId,
                jenisSuratId,
                TANGGAL,
                StatusPengajuan.DIAJUKAN.teks(),
                null,
                PETUGAS
        );
    }


    private static List<Pengajuan> baris(
            int mahasiswaId,
            int jenisSuratId)
            throws AppException {

        List<Pengajuan> hasil =
                new ArrayList<>();

        for (Pengajuan p :
                DAO_PENGAJUAN.cariMahasiswa(mahasiswaId)) {

            if (p.getJenisSurat_id() == jenisSuratId) {

                hasil.add(p);
            }
        }

        return hasil;
    }


    private static void kosongkan(
            int mahasiswaId,
            int jenisSuratId)
            throws AppException {

        for (Pengajuan lama :
                baris(mahasiswaId, jenisSuratId)) {

            DAO_PENGAJUAN.hapus(lama.getId());
        }
    }
}