package exception;

import java.util.logging.Level;

public class AturanBisnisException extends AppException {

    public AturanBisnisException(String pesan) {
        super(pesan);
    }

    protected AturanBisnisException(
            String pesan, Throwable penyebab) {

        super(pesan, penyebab);
    }

    @Override
    public String pesanPengguna() {
        return "Ditolak: " + getMessage();
    }

    @Override
    public Level tingkatCatatan() {
        return Level.INFO;
    }
}