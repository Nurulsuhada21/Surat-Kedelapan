package exception;

import java.util.logging.Level;

public class AppException extends RuntimeException {
    public AppException(String pesan) {
        super(pesan);
    }

    public AppException(String pesan, Throwable penyebab) {
        super(pesan, penyebab);
    }

    /// Pesan yang aman///
    public String pesanPengguna() {
        return getMessage();
    }
    public Level tingkatCatatan() {return Level.SEVERE;
    }

}