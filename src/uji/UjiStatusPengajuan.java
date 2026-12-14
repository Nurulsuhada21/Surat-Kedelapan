package uji;

import  exception.StatusTidakSahException;
import model.Pengajuan;
import model.StatusPengajuan;

/** Menguji aturan status tanpa basis data sama sekali. */
public class UjiStatusPengajuan {

    public static void main(String[] args) {
        System.out.println("Perpindahan status (baris = dari, kolom = menjadi)");
        System.out.printf("%-10s", "");
        for (StatusPengajuan ke : StatusPengajuan.values()) {
            System.out.printf("%-10s", ke);
        }
        System.out.println();
        for (StatusPengajuan dari : StatusPengajuan.values()) {
            System.out.printf("%-10s", dari);
            for (StatusPengajuan ke : StatusPengajuan.values()) {
                System.out.printf("%-10s", dari.bolehMenjadi(ke) ? "boleh" : "-");
            }
            System.out.println();
        }
        System.out.println();

        Pengajuan p = new Pengajuan(2, 3, "2026-12-06", "Diajukan", null, 1);
        System.out.println("[baru   ] status " + p.getStatus());
        coba(p, StatusPengajuan.DIPROSES);
        coba(p, StatusPengajuan.DIAJUKAN);
        coba(p, StatusPengajuan.SELESAI);
        coba(p, StatusPengajuan.DIPROSES);
        System.out.println("[akhir  ] status " + p.getStatus());
    }

    private static void coba(Pengajuan p, StatusPengajuan baru) {
        try {
            p.ubahStatus(baru);
            System.out.println("[ubah   ] menjadi " + p.getStatus());
        } catch (StatusTidakSahException e) {
            System.out.println("[ditolak] " + e.pesanPengguna());
        }
    }
}