import com.harnessracingapi.HarnessRacing;
import com.harnessracingapi.Row;
import java.util.Map;

/** Does the starting position matter? The share of wins from each one, as bars. Needs the Analyst plan. */
public class DrawBias {
    public static void main(String[] args) {
        HarnessRacing harness = new HarnessRacing();
        String id = args.length > 0 ? args[0] : "hr_tk_rgvaf8vv";
        System.out.println(harness.racecourses.get(id).data().text("name") + ", races from an autostart\n");
        for (Row d : harness.racecourses.drawBias(id, Map.of("start", "autostart")).rows()) {
            double share = d.has("win_share") ? d.decimal("win_share") : 0;
            System.out.printf("%3s  %-45s %.1f%% of %s%n", d.text("post"), "#".repeat((int) Math.round(share * 3)), share, d.text("starts"));
        }
    }
}
