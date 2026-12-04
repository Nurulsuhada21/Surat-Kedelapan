
package dao;

import exception.DataAccessException;
import model.Jenis_surat;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

public class JenisSuratDao extends BaseDao<Jenis_surat> {

    @Override
    protected String namaTabel() {
        return "jenis_surat";
    }

    @Override
    protected String kolomId() {
        return "jenisSurat_id";
    }

    @Override
    protected String[] kolomData() {
        return new String[]{
                "kode",
                "nama",
                "syarat",
                "lama_proses_hari"
        };
    }

    @Override
    protected void isiParameter(
            PreparedStatement ps, Jenis_surat p)
            throws SQLException {

        ps.setString(1, p.getKode());
        ps.setString(2, p.getNama());
        ps.setString(3, p.getSyarat());
        ps.setString(4, p.getLama_proses_hari());
    }

    @Override
    protected Jenis_surat dariBaris(ResultSet r)
            throws SQLException {

        Jenis_surat p = new Jenis_surat();

        p.setId(r.getInt("jenisSurat_id"));
        p.setKode(r.getString("kode"));
        p.setNama(r.getString("nama"));
        p.setSyarat(r.getString("syarat"));
        p.setLama_proses_hari(
                r.getString("lama_proses_hari"));

        return p;
    }


    // Pencarian berdasarkan kode

    public Jenis_surat cariKode(String kode)
            throws DataAccessException {

        List<Jenis_surat> hasil =
                cariDengan("kode", kode);

        return hasil.isEmpty() ? null : hasil.get(0);
    }


    // Pencarian berdasarkan nama

    public List<Jenis_surat> cariNama(String nama)
            throws DataAccessException {

        return cariDengan("nama", nama);
    }
}
