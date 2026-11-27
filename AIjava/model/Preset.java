package redline.model;

import java.util.ArrayList;
import java.util.List;

/** Un allenamento salvato: nome + lista di esercizi. */
public final class Preset {
    public String name;
    public final List<Exercise> exercises = new ArrayList<>();

    public Preset(String name) {
        this.name = name;
    }

    @Override
    public String toString() {
        return name;
    }
}
