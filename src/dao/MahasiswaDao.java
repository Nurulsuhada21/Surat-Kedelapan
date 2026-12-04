package dao;

import exception.DataAccessException;
import model.Mahasiswa;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

public class MahasiswaDao extends BaseDao<Mahasiswa> {

    @Override
    protected String namaTabel() {
        return "mahasiswa";
    }

    @Override
    protected String[] kolomData() {
        return new String[]{"nim", "nama", "kelas"};
    }

    @Override
    protected void isiParameter(PreparedStatement ps, Mahasiswa p)
            throws SQLException{
        // urutan harus sama dengan di kolomData()
        ps.setString(1, p.getNim());
        ps.setString(2, p.getNama());
        ps.setString(3, p.getKelas());
    }

    @Override
    protected Mahasiswa dariBaris(ResultSet r) throws SQLException {
        Mahasiswa p = new Mahasiswa();
        p.setId(r.getInt("mahasiswa_id"));
        p.setNim(r.getString("nim"));
        p.setNama(r.getString("nama"));
        p.setKelas(r.getString("kelas"));
        return p;
    }

    @Override
    protected String kolomId() {
        return "mahasiswa_id";
    }

    public Mahasiswa cariNim(String nim) throws DataAccessException {
        List<Mahasiswa> hasil = cariDengan("nim", nim);
        return hasil.isEmpty() ? null : hasil.get(0);
    }

    // ---------- pencarian khas modul mahasiswa ----------
    public List<Mahasiswa> cariNama(String nama) throws DataAccessException {
        return cariDengan("nama", nama);
    }
    public List<Mahasiswa> cariKelas(String kelas) throws DataAccessException {
        return cariDengan("kelas", kelas);
    }
}
