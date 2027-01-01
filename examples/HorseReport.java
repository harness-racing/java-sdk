import com.harnessracingapi.HarnessRacing;
import com.harnessracingapi.Row;
import java.util.Map;

/** A horse's record, its best distances and its latest starts. Needs the Analyst plan. */
public class HorseReport {
    public static void main(String[] args) {
        HarnessRacing harness = new HarnessRacing();
        String id = args.length > 0 ? args[0] : "hr_hs_94ah7z3h";
        Row horse = harness.horses.get(id).data();
        System.out.printf("%s: %s starts, %s wins%n%n", horse.text("name"), horse.text("starts"), horse.text("wins"));
        for (Row d : harness.horses.distances(id).rows()) {
            System.out.printf("%-18s %4s starts  %3s wins  %5s%%  %s%n", d.text("band"), d.text("starts"), d.text("wins"), d.text("win_rate"), d.has("avg_km") ? d.text("avg_km") : "");
        }
        System.out.println("\nLatest starts");
        for (Row s : harness.horses.starts(id, Map.of("limit", 10)).rows()) {
            System.out.printf("%s  %-18s %s m  %2s  %s%n", s.text("race.date"), s.text("race.racecourse.name"), s.text("race.distance_m"), s.has("place") ? s.text("place") : "-", s.has("km_time") ? s.text("km_time") : "");
        }
    }
}
