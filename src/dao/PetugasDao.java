package dao;

import exception.DataAccessException;
import model.Petugas;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

public class PetugasDao extends BaseDao<Petugas> {

    @Override
    protected String namaTabel() {
        return "petugas";
    }

    @Override
    protected String kolomId() {
        return "petugas_id";
    }

    @Override
    protected String[] kolomData() {
        return new String[]{
                "nama",
                "jenis_kelamin",
                "telepon",
                "alamat"
        };
    }

    @Override
    protected void isiParameter(
            PreparedStatement ps, Petugas p
    ) throws SQLException {

        ps.setString(1, p.getNama());
        ps.setString(2, p.getJenisKelamin());
        ps.setString(3, p.getTelepon());
        ps.setString(4, p.getAlamat());
    }

    @Override
    protected Petugas dariBaris(ResultSet r)
            throws SQLException {

        Petugas p = new Petugas(
                r.getString("nama"),
                r.getString("jenis_kelamin"),
                r.getString("telepon"),
                r.getString("alamat")
        );

        p.setId(r.getInt(kolomId())); // Bisa juga langsung memanggil kolomId() agar lebih konsisten

        return p;
    }

    // Mencari berdasarkan nama
    public List<Petugas> cariNama(String nama)
            throws DataAccessException {

        return cariDengan("nama", nama);
    }

    // Mencari berdasarkan telepon
    public Petugas cariTelepon(String telepon)
            throws DataAccessException {

        List<Petugas> hasil =
                cariDengan("telepon", telepon);

        return hasil.isEmpty() ? null : hasil.get(0);
    }

    // Mencari berdasarkan alamat
    public List<Petugas> cariAlamat(String alamat)
            throws DataAccessException {

        return cariDengan("alamat", alamat);
    }
}
