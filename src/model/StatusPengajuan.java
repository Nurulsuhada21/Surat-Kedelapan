package model;

public enum StatusPengajuan {

    DIAJUKAN("Diajukan"), DIPROSES("Diproses"), SELESAI("Selesai");

    private final String teks;

    StatusPengajuan(String teks) {
        this.teks = teks;
    }

    /** Teks yang disimpan di kolom Status. */
    public String teks() {
        return teks;
    }

    /** DIAJUKAN boleh menjadi DIPROSES; DIPROSES boleh menjadi SELESAI. */
    public boolean bolehMenjadi(StatusPengajuan baru) {
        if (this == DIAJUKAN) {
            return baru == DIPROSES;
        }
        if (this == DIPROSES) {
            return baru == SELESAI;
        }
        return false;
    }

    /** Pengajuan aktif: belum selesai. */
    public boolean aktif() {
        return this != SELESAI;
    }

    /** Menerjemahkan teks dari basis data; huruf besar-kecil tidak dibedakan. */
    public static StatusPengajuan dari(String teks) {
        String t = teks == null ? "" : teks.trim();
        for (StatusPengajuan s : values()) {
            if (s.teks.equalsIgnoreCase(t)) {
                return s;
            }
        }
        throw new IllegalArgumentException("status '" + teks + "' tidak dikenal");
    }
}