package uji;

import dao.PengajuanDao;
import exception.AppException;
import exception.PengajuanGandaException;
import model.Pengajuan;
import model.StatusPengajuan;

import java.util.ArrayList;
import java.util.List;

/** Membuktikan aturan pengajuan ganda: menolak, menerima kembali, tanpa baris tersisa. */
public class UjiAturanPengajuan {

    private static final int ID_MAHASISWA = 2;
    private static final int SURAT_A = 3;
    private static final int SURAT_B = 1;
    private static final int ID_PETUGAS = 1;

    private static final PengajuanDao DAO = new PengajuanDao();
    private static final List<Pengajuan> DIBUAT = new ArrayList<Pengajuan>();

    public static void main(String[] args) {
        try {
            System.out.println("[sebelum] pengajuan milik mahasiswa " + ID_MAHASISWA
                    + ": " + DAO.cariMahasiswa(ID_MAHASISWA).size());

            Pengajuan pertama = ajukan(SURAT_A);   // tersimpan
            ajukan(SURAT_A);                        // ditolak: ganda
            ajukan(SURAT_B);                        // tersimpan: jenis lain

            DAO.ubahStatus(pertama, StatusPengajuan.DIPROSES);   // keadaan berubah
            DAO.ubahStatus(pertama, StatusPengajuan.SELESAI);
            System.out.println("[status ] pengajuan pertama menjadi Selesai");

            ajukan(SURAT_A);                        // diterima kembali
            System.out.println("[akhir  ] pengajuan uji aktif: " + hitungAktif());
        } catch (AppException e) {
            System.out.println(e.pesanPengguna());
        } finally {
            bersihkan();
            try {
                System.out.println("[sesudah] pengajuan milik mahasiswa " + ID_MAHASISWA
                        + ": " + DAO.cariMahasiswa(ID_MAHASISWA).size());
            } catch (AppException e) {
                System.out.println(e.pesanPengguna());
            }
        }
    }

    private static Pengajuan ajukan(int idSurat) throws AppException {
        Pengajuan baru = new Pengajuan(ID_MAHASISWA, idSurat,
                java.time.LocalDate.now().toString(), "Diajukan", null, ID_PETUGAS);
        try {
            DAO.simpan(baru);
            DIBUAT.add(baru);
            System.out.println("[ajukan ] jenis surat " + idSurat + " tersimpan");
        } catch (PengajuanGandaException e) {
            System.out.println("[ganda  ] " + e.pesanPengguna());
        }
        return baru;
    }

    private static int hitungAktif() throws AppException {
        int n = 0;
        for (Pengajuan p : DAO.cariMahasiswa(ID_MAHASISWA)) {
            if ("Diajukan".equalsIgnoreCase(p.getStatus())
                    || "Diproses".equalsIgnoreCase(p.getStatus())) {
                n++;
            }
        }
        return n;
    }

    private static void bersihkan() {
        try {
            for (Pengajuan p : DIBUAT) {
                DAO.hapus(p.getId());
            }
            System.out.println("[bersih ] " + DIBUAT.size() + " pengajuan uji dihapus");
            DIBUAT.clear();
        } catch (AppException e) {
            System.out.println("Pembersihan gagal: " + e.pesanPengguna());
        }
    }
}