package model;

public enum StatusPengajuan {

    DIAJUKAN("Diajukan"), DIPROSES("Diproses"),
    SELESAI("Selesai"), DITOLAK("Ditolak");

    private final String teks;

    StatusPengajuan(String teks) {
        this.teks = teks;
    }

    public String teks() {
        return teks;
    }

    /** DIAJUKAN -> DIPROSES/DITOLAK; DIPROSES -> SELESAI/DITOLAK. */
    public boolean bolehMenjadi(StatusPengajuan baru) {
        if (this == DIAJUKAN) {
            return baru == DIPROSES || baru == DITOLAK;
        }
        if (this == DIPROSES) {
            return baru == SELESAI || baru == DITOLAK;
        }
        return false;
    }

    /** Aktif = Diajukan atau Diproses saja. */
    public boolean aktif() {
        return this == DIAJUKAN || this == DIPROSES;
    }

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