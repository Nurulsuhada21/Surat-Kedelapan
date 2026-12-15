package exception;

import java.util.logging.Level;

public class ValidationException extends AppException {
    private final String namaField;
    public ValidationException(String namaField, String pesan) {
        super(pesan);
        this.namaField = namaField;
    }
    public String getNamaField() {
        return namaField;
    }

    @Override
    public String pesanPengguna(){
        return "Isian" + namaField + "tidak sah: "+ getMessage();
    }
    @Override
    public Level tingkatCatatan() {
        return Level.FINE;
    }
}
