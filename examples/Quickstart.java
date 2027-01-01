import com.harnessracingapi.HarnessRacing;
import com.harnessracingapi.Row;
import java.util.Map;

/** Yesterday's winners, racecourse by racecourse. Works on the free key. */
public class Quickstart {
    public static void main(String[] args) {
        HarnessRacing harness = new HarnessRacing();
        String last = "";
        for (Row race : harness.results.yesterday(Map.of("country", args.length > 0 ? args[0] : "SE")).items()) {
            String name = race.text("racecourse.name");
            if (!last.equals(name)) System.out.println("\n" + name);
            last = name;
            for (Row r : race.rows("runners")) {
                if ("1".equals(r.text("place"))) System.out.printf("  %2s  %-28s %s%n", race.text("number"), r.text("horse.name"), r.has("km_time") ? r.text("km_time") : "");
            }
        }
        if (last.isEmpty()) System.out.println("No races were finished yesterday.");
    }
}
