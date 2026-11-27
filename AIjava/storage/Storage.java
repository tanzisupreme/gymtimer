package redline.storage;

import redline.model.Exercise;
import redline.model.Preset;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;

/** Salvataggio e caricamento dei preset su file di testo nella cartella home dell'utente. */
public final class Storage {
    private static final Path FILE =
            Paths.get(System.getProperty("user.home"), ".redline_workout_presets.txt");

    private Storage() {}

    private static String enc(String s) {
        return URLEncoder.encode(s, StandardCharsets.UTF_8);
    }

    private static String dec(String s) {
        return URLDecoder.decode(s, StandardCharsets.UTF_8);
    }

    public static List<Preset> load() {
        List<Preset> result = new ArrayList<>();
        if (!Files.exists(FILE)) return result;
        try (BufferedReader r = Files.newBufferedReader(FILE, StandardCharsets.UTF_8)) {
            String line;
            Preset last = null;
            while ((line = r.readLine()) != null) {
                String[] p = line.split("\t", -1);
                try {
                    if (p[0].equals("P") && p.length >= 2) {
                        last = new Preset(dec(p[1]));
                        result.add(last);
                    } else if (p[0].equals("E") && p.length >= 6 && last != null) {
                        last.exercises.add(new Exercise(dec(p[1]),
                                Integer.parseInt(p[2]), Integer.parseInt(p[3]),
                                Integer.parseInt(p[4]), Integer.parseInt(p[5])));
                    }
                } catch (RuntimeException ignored) {
                    // riga corrotta: la saltiamo
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return result;
    }

    public static boolean save(List<Preset> presets) {
        try {
            Path tmp = Paths.get(FILE.toString() + ".tmp");
            try (BufferedWriter w = Files.newBufferedWriter(tmp, StandardCharsets.UTF_8)) {
                for (Preset p : presets) {
                    w.write("P\t" + enc(p.name));
                    w.newLine();
                    for (Exercise e : p.exercises) {
                        w.write("E\t" + enc(e.name) + "\t" + e.sets + "\t" + e.reps + "\t" + e.workSec + "\t" + e.restSec);
                        w.newLine();
                    }
                }
            }
            Files.move(tmp, FILE, StandardCopyOption.REPLACE_EXISTING);
            return true;
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }
}
