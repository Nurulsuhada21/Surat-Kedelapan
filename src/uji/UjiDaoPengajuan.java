package uji;

import exception.AppException;
import dao.PengajuanDao;
import model.Pengajuan;
import model.StatusPengajuan;

import java.util.List;

public class UjiDaoPengajuan {

    public static void main(String[] args) {
        PengajuanDao dao = new PengajuanDao();

        int mahasiswaId = 1;
        int jenisSuratId = 1;

        try {
            // 1. Cari pengajuan lama yang masih aktif
            List<Pengajuan> data = dao.cariMahasiswa(mahasiswaId);
            Pengajuan pengajuanAktif = null;

            for (Pengajuan p : data) {
                boolean aktif =
                        "Diajukan".equalsIgnoreCase(p.getStatus())
                                || "Diproses".equalsIgnoreCase(p.getStatus());

                if (p.getJenisSurat_id() == jenisSuratId && aktif) {
                    pengajuanAktif = p;
                    break;
                }
            }

            if (pengajuanAktif == null) {
                System.out.println("Tidak ditemukan pengajuan aktif untuk pengujian.");
                return;
            }

            // 2. Catat jumlah data sebelum percobaan ditolak
            int jumlahSebelum = dao.cariMahasiswa(mahasiswaId).size();

            // 3. Coba mengajukan jenis surat yang sama
            try {
                dao.simpan(new Pengajuan(
                        mahasiswaId, jenisSuratId,
                        "2026-12-05", "Diajukan", "", 1
                ));

                System.out.println("[penolakan] GAGAL - pengajuan seharusnya ditolak");
            } catch (AppException e) {
                System.out.println("[penolakan] " + e.pesanPengguna());
            }

            // 4. Periksa jumlah data setelah percobaan ditolak
            int jumlahSesudah = dao.cariMahasiswa(mahasiswaId).size();

            System.out.println("[data      ] sebelum = " + jumlahSebelum);
            System.out.println("[data      ] sesudah = " + jumlahSesudah);
            System.out.println("[data      ] tidak bertambah? "
                    + (jumlahSebelum == jumlahSesudah));

            // 5. Ubah pengajuan lama menjadi Selesai (lewat ubahStatus)
            if ("Diajukan".equalsIgnoreCase(pengajuanAktif.getStatus())) {
                dao.ubahStatus(pengajuanAktif, StatusPengajuan.DIPROSES);
            }
            dao.ubahStatus(pengajuanAktif, StatusPengajuan.SELESAI);
            System.out.println("[ubah      ] pengajuan lama menjadi Selesai");

            // 6. Coba mengajukan kembali jenis surat yang sama
            Pengajuan pengajuanBaru = new Pengajuan(
                    mahasiswaId, jenisSuratId,
                    "2026-12-05", "Diajukan", "", 1
            );

            dao.simpan(pengajuanBaru);

            System.out.println("[pengajuan ] diterima kembali, id = "
                    + pengajuanBaru.getId());

        } catch (AppException e) {
            System.out.println(e.pesanPengguna());
        }
    }
}