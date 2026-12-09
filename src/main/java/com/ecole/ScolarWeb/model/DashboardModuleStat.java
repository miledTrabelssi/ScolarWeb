package com.ecole.ScolarWeb.model;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class DashboardModuleStat {
    private final String code;
    private final String intitule;
    private final long nombreNotes;
    private final long nombreAdmis;

    public DashboardModuleStat(String code, String intitule, long nombreNotes, long nombreAdmis) {
        this.code = code;
        this.intitule = intitule;
        this.nombreNotes = nombreNotes;
        this.nombreAdmis = nombreAdmis;
    }

    public String getCode() { return code; }
    public String getIntitule() { return intitule; }
    public long getNombreNotes() { return nombreNotes; }
    public long getNombreAdmis() { return nombreAdmis; }
    public BigDecimal getTauxReussite() {
        if (nombreNotes == 0) return BigDecimal.ZERO.setScale(2);
        return BigDecimal.valueOf(nombreAdmis * 100)
                .divide(BigDecimal.valueOf(nombreNotes), 2, RoundingMode.HALF_UP);
    }
}
