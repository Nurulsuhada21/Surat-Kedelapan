package model;

import exception.StatusTidakSahException;
import exception.ValidationException;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;

/** MODUL TRANSAKSI: PENGAJUAN. PEMILIK NURUL SUHADA */
public class Pengajuan extends BaseEntity {

    private int Mahasiswa_id;
    private int JenisSurat_id;
    private String TanggalAjukan;
    private String Status;
    private String TanggalSelesai;
    private int Petugas_id;
    private String keterangan;   // alasan penolakan; hanya terisi bila Ditolak

    public Pengajuan() {
    }

    public Pengajuan(int Mahasiswa_id, int JenisSurat_id, String TanggalAjukan,
                     String Status, String TanggalSelesai, int Petugas_id) {
        this.Mahasiswa_id = Mahasiswa_id;
        this.JenisSurat_id = JenisSurat_id;
        this.TanggalAjukan = TanggalAjukan;
        this.Status = Status;
        this.TanggalSelesai = TanggalSelesai;
        this.Petugas_id = Petugas_id;
    }

    public int getMahasiswa_id() { return Mahasiswa_id; }
    public void setMahasiswa_id(int Mahasiswa_id) { this.Mahasiswa_id = Mahasiswa_id; }

    public int getJenisSurat_id() { return JenisSurat_id; }
    public void setJenisSurat_id(int JenisSurat_id) { this.JenisSurat_id = JenisSurat_id; }

    public String getTanggalAjukan() { return TanggalAjukan; }
    public void setTanggalAjukan(String TanggalAjukan) { this.TanggalAjukan = TanggalAjukan; }

    public String getStatus() { return Status; }
    // tidak ada setStatus: status hanya berubah lewat ubahStatus()

    public String getTanggalSelesai() { return TanggalSelesai; }
    public void setTanggalSelesai(String TanggalSelesai) { this.TanggalSelesai = TanggalSelesai; }

    public int getPetugas_id() { return Petugas_id; }
    public void setPetugas_id(int Petugas_id) { this.Petugas_id = Petugas_id; }

    public String getKeterangan() { return keterangan; }
    public void setKeterangan(String keterangan) { this.keterangan = keterangan; }

    /** Satu-satunya pintu untuk mengubah status. */
    public void ubahStatus(StatusPengajuan baru) throws StatusTidakSahException {
        String tujuan = baru == null ? "kosong" : baru.teks();
        StatusPengajuan sekarang;
        try {
            sekarang = StatusPengajuan.dari(Status);
        } catch (IllegalArgumentException e) {
            throw new StatusTidakSahException(String.valueOf(Status), tujuan);
        }
        if (baru == null || !sekarang.bolehMenjadi(baru)) {
            throw new StatusTidakSahException(sekarang.teks(), tujuan);
        }
        Status = baru.teks();
    }

    @Override
    public void validasi() throws ValidationException {
        if (Mahasiswa_id == 0) {
            throw new ValidationException("Mahasiswa_id", "tidak boleh 0");
        }
        if (JenisSurat_id == 0) {
            throw new ValidationException("Jenis Surat_id", "tidak boleh 0");
        }
        if (TanggalAjukan == null || TanggalAjukan.trim().isEmpty()) {
            throw new ValidationException("tanggal ajukan", "tidak boleh kosong");
        }
        if (Status == null || Status.trim().isEmpty()) {
            throw new ValidationException("Status", "tidak boleh kosong");
        }
        if (Petugas_id == 0) {
            throw new ValidationException("Petugas_id", "tidak boleh 0");
        }

        // ---------- aturan tema 8: Pengajuan Surat Keterangan ----------
        StatusPengajuan status;
        try {
            status = StatusPengajuan.dari(Status);
        } catch (IllegalArgumentException e) {
            throw new ValidationException("Status",
                    "hanya boleh Diajukan, Diproses, Selesai, atau Ditolak");
        }

        LocalDate ajukan = ke_tanggal(TanggalAjukan, "tanggal ajukan");
        boolean adaSelesai = TanggalSelesai != null && !TanggalSelesai.trim().isEmpty();

        // tanggal_selesai hanya boleh diisi bila status Selesai
        if (adaSelesai && status != StatusPengajuan.SELESAI) {
            throw new ValidationException("tanggal selesai",
                    "hanya boleh diisi bila status Selesai");
        }
        // dan tidak boleh mendahului tanggal_ajukan
        if (adaSelesai) {
            LocalDate selesai = ke_tanggal(TanggalSelesai, "tanggal selesai");
            if (selesai.isBefore(ajukan)) {
                throw new ValidationException("tanggal selesai",
                        "tidak boleh mendahului tanggal ajukan");
            }
        }
        // pengajuan Ditolak wajib punya keterangan alasan
        if (status == StatusPengajuan.DITOLAK
                && (keterangan == null || keterangan.trim().isEmpty())) {
            throw new ValidationException("keterangan",
                    "wajib diisi bila status Ditolak");
        }
    }

    /** Mengubah teks yyyy-MM-dd menjadi tanggal; format salah menjadi ValidationException. */
    private LocalDate ke_tanggal(String teks, String namaField) throws ValidationException {
        try {
            return LocalDate.parse(teks.trim());
        } catch (DateTimeParseException e) {
            throw new ValidationException(namaField, "formatnya harus yyyy-MM-dd");
        }
    }

    @Override
    public String label() {
        return "pengajuan surat-" + Mahasiswa_id + "(" + Status + ")";
    }
}