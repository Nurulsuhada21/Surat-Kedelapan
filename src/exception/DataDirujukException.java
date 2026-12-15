package exception;

public class DataDirujukException
        extends AturanBisnisException {

    public DataDirujukException(
            String namaTabel, Throwable penyebab) {

        super("data " + namaTabel
                        + " ini masih dipakai data lain, "
                        + "jadi tidak dapat dihapus",
                penyebab);
    }
}