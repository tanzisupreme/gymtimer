package redline.model;

import redline.util.Format;

/** Un esercizio dell'allenamento. */
public final class Exercise {
    public String name;
    public int sets;
    public int reps;
    public int workSec;  // 0 = nessun timer per l'esercizio
    public int restSec;  // 0 = nessun recupero

    public Exercise(String name, int sets, int reps, int workSec, int restSec) {
        this.name = name;
        this.sets = sets;
        this.reps = reps;
        this.workSec = workSec;
        this.restSec = restSec;
    }

    public Exercise copy() {
        return new Exercise(name, sets, reps, workSec, restSec);
    }

    /** Riga di riepilogo mostrata nell'editor. */
    public String details() {
        StringBuilder sb = new StringBuilder();
        sb.append(sets).append(" serie");
        if (reps > 0) sb.append(" \u00D7 ").append(reps).append(" rip.");
        if (workSec > 0) sb.append("  \u00B7  timer ").append(Format.human(workSec));
        sb.append("  \u00B7  ").append(restSec > 0 ? "recupero " + Format.human(restSec) : "nessun recupero");
        return sb.toString();
    }
}
