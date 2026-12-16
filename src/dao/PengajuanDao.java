package dao;

import db.Koneksi;
import exception.AppException;
import exception.DataAccessException;
import exception.PengajuanGandaException;
import exception.ValidationException;
import model.Jenis_surat;
import model.Mahasiswa;
import model.Pengajuan;
import model.StatusPengajuan;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLDataException;
import java.sql.SQLException;
import java.sql.Types;
import java.util.List;

public class PengajuanDao extends BaseDao<Pengajuan> {

    private final MahasiswaDao mahasiswaDao = new MahasiswaDao();
    private final JenisSuratDao jenisSuratDao = new JenisSuratDao();

    @Override
    protected String namaTabel() {
        return "pengajuan";
    }

    @Override
    protected String kolomId() {
        return "Pengajuan_id";
    }

    // "keterangan" sengaja TIDAK dimasukkan di sini: kolom itu hanya diisi
    // oleh method tolak(), supaya simpan() dan ubah() tidak menimpanya.
    @Override
    protected String[] kolomData() {
        return new String[]{"Mahasiswa_id", "JenisSurat_id", "TanggalAjukan",
                "Status", "TanggalSelesai", "Petugas_id"};
    }

    @Override
    protected void isiParameter(PreparedStatement ps, Pengajuan p)
            throws SQLException {
        ps.setInt(1, p.getMahasiswa_id());
        ps.setInt(2, p.getJenisSurat_id());
        ps.setDate(3, java.sql.Date.valueOf(p.getTanggalAjukan()));
        ps.setString(4, p.getStatus());
        if (p.getTanggalSelesai() == null
                || p.getTanggalSelesai().trim().isEmpty()) {
            ps.setNull(5, Types.DATE);
        } else {
            ps.setDate(5, java.sql.Date.valueOf(p.getTanggalSelesai()));
        }
        ps.setInt(6, p.getPetugas_id());
    }

    @Override
    protected Pengajuan dariBaris(ResultSet r) throws SQLException {
        java.sql.Date ajukan = r.getDate("TanggalAjukan");
        java.sql.Date selesai = r.getDate("TanggalSelesai");
        Pengajuan p = new Pengajuan(
                r.getInt("Mahasiswa_id"),
                r.getInt("JenisSurat_id"),
                ajukan == null ? null : ajukan.toString(),
                statusDari(r.getString("Status")).teks(),
                selesai == null ? null : selesai.toString(),
                r.getInt("Petugas_id"));
        p.setId(r.getInt("Pengajuan_id"));
        p.setKeterangan(r.getString("keterangan"));
        return p;
    }

    /** Teks dari basis data bisa saja bukan nama status yang sah. */
    private StatusPengajuan statusDari(String teks) throws SQLException {
        try {
            return StatusPengajuan.dari(teks);
        } catch (IllegalArgumentException e) {
            throw new SQLDataException("status '" + teks + "' tidak dikenal", e);
        }
    }

    public List<Pengajuan> cariMahasiswa(int mahasiswaId) throws DataAccessException {
        return cariDengan("Mahasiswa_id", mahasiswaId);
    }

    public List<Pengajuan> cariStatus(String status) throws DataAccessException {
        return cariDengan("Status", status);
    }

    @Override
    public void simpan(Pengajuan p) throws AppException {
        p.validasi();
        try (Connection c = Koneksi.buka()) {
            c.setAutoCommit(false);                 // transaksi dimulai
            try {
                // Baris mahasiswa dikunci sampai commit atau rollback. Petugas
                // lain yang mengajukan untuk mahasiswa yang sama menunggu di sini.
                Mahasiswa mhs = mahasiswaDao.kunci(c, p.getMahasiswa_id());
                if (mhs == null) {
                    throw new ValidationException("mahasiswa", "tidak ditemukan");
                }
                periksaAturan(p, mhs);
                sisipkan(c, p);
                c.commit();                         // tersimpan, kunci dilepas
            } catch (AppException | SQLException e) {
                c.rollback();                       // dibatalkan, kunci dilepas
                throw e;
            }
        } catch (SQLException e) {
            throw new DataAccessException("gagal menyimpan data pengajuan", e);
        }
    }

    /** Aturan tema: satu mahasiswa, satu pengajuan aktif per jenis surat. */
    private void periksaAturan(Pengajuan p, Mahasiswa mhs) throws AppException {
        Jenis_surat surat = jenisSuratDao.cariId(p.getJenisSurat_id());
        if (surat == null) {
            throw new ValidationException("jenis surat", "tidak ditemukan");
        }
        for (Pengajuan lama : cariMahasiswa(p.getMahasiswa_id())) {
            if (lama.getJenisSurat_id() == p.getJenisSurat_id()
                    && StatusPengajuan.dari(lama.getStatus()).aktif()) {
                throw new PengajuanGandaException(mhs.getNama(), surat.getNama());
            }
        }
    }

    public void ubahStatus(Pengajuan dariLayar, StatusPengajuan baru)
            throws AppException {
        Pengajuan terkini = cariId(dariLayar.getId());
        if (terkini == null) {
            throw new ValidationException("pengajuan", "tidak ditemukan");
        }
        terkini.ubahStatus(baru);
        if (baru == StatusPengajuan.SELESAI) {
            terkini.setTanggalSelesai(java.time.LocalDate.now().toString());
        }
        ubah(terkini);
    }

    /** Menolak pengajuan: status menjadi Ditolak dan alasan wajib diisi. */
    public void tolak(Pengajuan dariLayar, String alasan) throws AppException {
        if (alasan == null || alasan.trim().isEmpty()) {
            throw new ValidationException("keterangan", "wajib diisi bila ditolak");
        }
        Pengajuan terkini = cariId(dariLayar.getId());
        if (terkini == null) {
            throw new ValidationException("pengajuan", "tidak ditemukan");
        }
        // Memeriksa alur status; melempar exception bila tidak boleh ditolak
        // (misalnya sudah Selesai). Belum menyimpan apa pun ke basis data.
        terkini.ubahStatus(StatusPengajuan.DITOLAK);

        String sql = "UPDATE pengajuan SET Status = ?, TanggalSelesai = NULL, "
                + "keterangan = ? WHERE Pengajuan_id = ?";
        try (Connection c = Koneksi.buka();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, StatusPengajuan.DITOLAK.teks());
            ps.setString(2, alasan.trim());
            ps.setInt(3, terkini.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("gagal menolak pengajuan", e);
        }
    }
}