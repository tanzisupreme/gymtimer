package redline.app;

import redline.model.Exercise;
import redline.model.Preset;
import redline.storage.Storage;

import java.util.ArrayList;
import java.util.List;

/** Stato dell'applicazione (nessuna grafica): preset salvati e allenamento corrente. */
public final class WorkoutState {
    private final List<Preset> presets = Storage.load();
    private final List<Exercise> current = new ArrayList<>();
    private String currentPresetName;
    private List<Exercise> savedSnapshot;

    public List<Preset> presets() {
        return presets;
    }

    public List<Exercise> current() {
        return current;
    }

    /** Nome del preset caricato/salvato, oppure null se l'allenamento e' nuovo. */
    public String currentPresetName() {
        return currentPresetName;
    }

    /** Indica se l'allenamento corrente differisce dall'ultimo preset caricato o salvato. */
    public boolean hasUnsavedChanges() {
        if (currentPresetName == null) return !current.isEmpty();
        if (savedSnapshot == null || savedSnapshot.size() != current.size()) return true;
        for (int i = 0; i < current.size(); i++) {
            Exercise a = current.get(i);
            Exercise b = savedSnapshot.get(i);
            if (!a.name.equals(b.name) || a.sets != b.sets || a.reps != b.reps
                    || a.workSec != b.workSec || a.restSec != b.restSec) return true;
        }
        return false;
    }

    public boolean isCurrentPreset(String name) {
        return currentPresetName != null && currentPresetName.equalsIgnoreCase(name);
    }

    public int totalSets() {
        int n = 0;
        for (Exercise e : current) n += e.sets;
        return n;
    }

    public List<Exercise> copyOfCurrent() {
        List<Exercise> copy = new ArrayList<>();
        for (Exercise e : current) copy.add(e.copy());
        return copy;
    }

    public int findPreset(String name) {
        for (int i = 0; i < presets.size(); i++) {
            if (presets.get(i).name.equalsIgnoreCase(name)) return i;
        }
        return -1;
    }

    /** Salva l'allenamento corrente come preset (sovrascrive se esiste). Ritorna false se il file non e' scrivibile. */
    public boolean saveCurrentAs(String name) {
        Preset p = new Preset(name);
        for (Exercise e : current) p.exercises.add(e.copy());
        int existing = findPreset(name);
        List<Preset> updated = new ArrayList<>(presets);
        if (existing >= 0) updated.set(existing, p);
        else updated.add(p);
        if (!Storage.save(updated)) return false;
        presets.clear();
        presets.addAll(updated);
        currentPresetName = name;
        savedSnapshot = copyExercises(current);
        return true;
    }

    public void loadPreset(Preset p) {
        current.clear();
        for (Exercise e : p.exercises) current.add(e.copy());
        currentPresetName = p.name;
        savedSnapshot = copyExercises(current);
    }

    public boolean deletePreset(Preset p) {
        List<Preset> updated = new ArrayList<>(presets);
        updated.remove(p);
        if (!Storage.save(updated)) return false;
        presets.clear();
        presets.addAll(updated);
        boolean wasCurrent = isCurrentPreset(p.name);
        if (wasCurrent) {
            currentPresetName = null;
            savedSnapshot = null;
        }
        return true;
    }

    public void clearCurrent() {
        current.clear();
        currentPresetName = null;
        savedSnapshot = null;
    }

    private static List<Exercise> copyExercises(List<Exercise> exercises) {
        List<Exercise> copy = new ArrayList<>();
        for (Exercise e : exercises) copy.add(e.copy());
        return copy;
    }
}
