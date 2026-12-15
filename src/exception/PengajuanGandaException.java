package exception;

public class PengajuanGandaException
        extends AturanBisnisException {

    public PengajuanGandaException(
            String namaMahasiswa, String JenisSurat) {

        super(namaMahasiswa
                + " masih memiliki pengajuan "
                + JenisSurat
                + " yang belum selesai");
    }
}