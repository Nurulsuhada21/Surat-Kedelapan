package gui;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import util.Catatan;

public class MenuUtama extends BaseForm {

    public MenuUtama() {
        super("Pengajuan Surat Keterangan - Menu Utama", 420, 340);
    }

    @Override
    protected void susunKomponen() {
        JButton btnMahasiswa = new JButton("Mahasiswa");
        JButton btnJenisSurat = new JButton("Jenis Surat");
        JButton btnPetugas = new JButton("Petugas");
        JButton btnPengajuan = new JButton("Pengajuan");
        JButton btnKeluar = new JButton("Keluar");

        btnMahasiswa.addActionListener(e -> new FormMahasiswa().setVisible(true));
        btnJenisSurat.addActionListener(e -> new FormJenisSurat().setVisible(true));
        btnPetugas.addActionListener(e -> new FormPetugas().setVisible(true));
        btnPengajuan.addActionListener(e -> new FormPengajuan().setVisible(true));
        btnKeluar.addActionListener(e -> dispose());

        JPanel isi = new JPanel(new GridLayout(5, 1, 8, 8));
        isi.setBorder(BorderFactory.createEmptyBorder(12, 85, 18, 85));
        isi.add(btnMahasiswa);
        isi.add(btnJenisSurat);
        isi.add(btnPetugas);
        isi.add(btnPengajuan);
        isi.add(btnKeluar);

        JLabel judul = new JLabel("Kedelapan - Pengajuan Surat Keterangan", JLabel.CENTER);
        judul.setBorder(BorderFactory.createEmptyBorder(12, 0, 0, 0));
        setLayout(new BorderLayout());
        add(judul, BorderLayout.NORTH);
        add(isi, BorderLayout.CENTER);
    }

    public static void main(String[] args) {
        Catatan.pasangJaringTerakhir();
        Catatan.log().info("Pengajuan surat Keterangan dimulai");
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                new MenuUtama().setVisible(true);
            }
        });
    }
}