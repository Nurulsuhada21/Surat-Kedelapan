package exception;

public class StatusTidakSahException extends AturanBisnisException {
    public StatusTidakSahException(String dari, String ke) {
        super("status " + dari + " tidak dapat diubah menjadi " + ke);
    }
}