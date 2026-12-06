package week7.test;

import week7.content.BackgroundLibrary;
import week7.content.ContentLibrary;
import week7.content.EventLibrary;
import week7.content.LocationLibrary;
import week7.content.ScheduleLibrary;
import week7.content.TaskLibrary;
import week7.engine.GameEngine;
import week7.model.Attributes;
import week7.model.EventDefinition;
import week7.model.GameState;
import week7.model.Location;
import week7.model.ScheduleEntry;
import week7.model.TravelResult;
import week7.ui.AssetLoader;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.ArrayList;

/**
 * CampusSystemsTest checks the new map data and travel integration.
 *
 * These tests are deliberately simple loops and assertions so students can
 * read exactly why each case should pass.
 */
public class CampusSystemsTest {

    private static int passed;
    private static int failed;

    public static void main(String[] args) {
        // The fallback drawing test uses a BufferedImage only; forcing headless
        // mode lets this non-window test run on CI and remote build machines.
        System.setProperty("java.awt.headless", "true");
        testLocationData();
        testWalkPointsOutsideBuildings();
        testHubRoutesStayClear();
        testTravelConsumesTimeOnce();
        testScheduledEventInterruptsTravel();
        testOptionalImages();
        System.out.println("Campus checks: " + passed + " passed, " + failed + " failed");
        if (failed > 0) {
            System.exit(1);
        }
    }

    private static void testLocationData() {
        ArrayList<Location> locations = LocationLibrary.all();
        check("seven campus locations", locations.size() == 7,
                "expected 7, found " + locations.size());

        boolean idsUnique = true;
        boolean insideMap = true;
        for (int i = 0; i < locations.size(); i++) {
            Location location = locations.get(i);
            if (location.getBounds().x < 0 || location.getBounds().y < 0
                    || location.getBounds().x + location.getBounds().width
                    > LocationLibrary.MAP_WIDTH
                    || location.getBounds().y + location.getBounds().height
                    > LocationLibrary.MAP_HEIGHT) {
                insideMap = false;
            }
            for (int j = i + 1; j < locations.size(); j++) {
                if (location.getId().equals(locations.get(j).getId())) {
                    idsUnique = false;
                }
            }
        }
        check("location IDs are unique", idsUnique, "no duplicate IDs allowed");
        check("buildings fit inside map", insideMap, "all rectangles must use map coordinates");
    }

    /**
     * Outdoor Commons is an open lawn, so its walk point may be inside its own
     * region. Every closed building's entrance must be outside every footprint.
     */
    private static void testWalkPointsOutsideBuildings() {
        ArrayList<Location> locations = LocationLibrary.all();
        boolean clear = true;
        String detail = "all building entrances are outside other footprints";
        for (int i = 0; i < locations.size(); i++) {
            Location walker = locations.get(i);
            for (int j = 0; j < locations.size(); j++) {
                Location building = locations.get(j);
                if (building.getId().equals("outdoor")) {
                    continue;
                }
                if (building.contains(walker.getWalkX(), walker.getWalkY())) {
                    clear = false;
                    detail = walker.getName() + " entrance overlaps "
                            + building.getName();
                }
            }
        }
        check("entrances stay off buildings", clear, detail);
    }

    private static void testTravelConsumesTimeOnce() {
        ArrayList<EventDefinition> events = nonRandomEvents();
        GameEngine engine = new GameEngine(
                BackgroundLibrary.all(),
                ContentLibrary.toEventMap(events),
                events,
                new ArrayList<ScheduleEntry>(),
                ContentLibrary.toTaskMap(TaskLibrary.all()));
        Attributes attributes = new Attributes();
        engine.startNewGame(attributes, "none");
        settleToFree(engine);
        int before = engine.getState().time;
        TravelResult result = engine.travel(8);
        int after = engine.getState().time;
        check("travel advances engine clock", after == before + 8,
                "expected +8 minutes, actual +" + (after - before));
        check("travel reports arrival", result.hasArrived() && result.getUsedMinutes() == 8,
                "result should report the same eight minutes");
    }

    /**
     * Sample every plaza-to-building segment. Outdoor Commons is an open lawn,
     * so only enclosed building rectangles are checked.
     */
    private static void testHubRoutesStayClear() {
        ArrayList<Location> locations = LocationLibrary.all();
        boolean clear = true;
        String detail = "all two-leg routes stay on open paths";
        for (int i = 0; i < locations.size(); i++) {
            Location target = locations.get(i);
            for (int step = 0; step <= 30; step++) {
                double ratio = step / 30.0;
                int x = (int) Math.round(LocationLibrary.HUB_X
                        + (target.getWalkX() - LocationLibrary.HUB_X) * ratio);
                int y = (int) Math.round(LocationLibrary.HUB_Y
                        + (target.getWalkY() - LocationLibrary.HUB_Y) * ratio);
                for (int j = 0; j < locations.size(); j++) {
                    Location building = locations.get(j);
                    if (building.getId().equals("outdoor")) {
                        continue;
                    }
                    if (building.contains(x, y)) {
                        clear = false;
                        detail = target.getName() + " route enters "
                                + building.getName();
                    }
                }
            }
        }
        check("routes avoid building footprints", clear, detail);
    }

    private static void testScheduledEventInterruptsTravel() {
        ArrayList<EventDefinition> events = nonRandomEvents();
        ArrayList<ScheduleEntry> schedules = new ArrayList<ScheduleEntry>();
        schedules.add(new ScheduleEntry("S_TEST", "Test appointment",
                ScheduleEntry.APPOINTMENT, 1, 490, 550, "E_ACTION_REST", true));
        GameEngine engine = new GameEngine(
                new ArrayList<week7.model.Background>(),
                ContentLibrary.toEventMap(events),
                events,
                schedules,
                ContentLibrary.toTaskMap(TaskLibrary.all()));
        engine.startNewGame(new Attributes(), "none");
        GameState state = engine.getState();
        check("custom schedule starts at 08:00", state.time == 480,
                "test engine should start at 08:00, actual "
                        + GameEngine.getClockText(state.minuteOfDay()));

        TravelResult result = engine.travel(20);
        check("schedule truncates travel", result.wasInterrupted()
                        && result.getUsedMinutes() == 10 && state.time == 490,
                "20-minute walk should stop at 09:00, used " + result.getUsedMinutes());
        check("schedule opens after travel", engine.getPhase() == GameEngine.PHASE_OPTION
                        && "Test appointment".equals(engine.getEventTitle()),
                "the timetable must be applied after an interrupted walk");
    }

    private static void testOptionalImages() {
        BufferedImage map = AssetLoader.load("map/campus.png");
        check("campus illustration loads", map != null,
                map == null ? "map file was not found"
                        : map.getWidth() + "x" + map.getHeight());

        BufferedImage missing = AssetLoader.load("locations/not-a-real-image.png");
        check("missing image returns null", missing == null,
                "loader must not throw when optional art is absent");

        boolean fallbackDrawn = false;
        try {
            BufferedImage image = new BufferedImage(200, 100, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g = image.createGraphics();
            AssetLoader.drawFallback(g, 0, 0, 200, 100, "Library");
            g.dispose();
            fallbackDrawn = true;
        } catch (Exception ignored) {
            fallbackDrawn = false;
        }
        check("missing image has a drawing fallback", fallbackDrawn,
                "the game can still draw a labelled panel");
    }

    private static void settleToFree(GameEngine engine) {
        int guard = 0;
        while (engine.getPhase() != GameEngine.PHASE_FREE && guard < 100) {
            guard++;
            if (engine.getPhase() == GameEngine.PHASE_OPTION) {
                engine.selectOption(0);
            } else if (engine.getPhase() == GameEngine.PHASE_RESULT) {
                engine.continueAfterResult();
            } else {
                break;
            }
        }
    }

    /** Remove random events so the travel tests do not depend on chance. */
    private static ArrayList<EventDefinition> nonRandomEvents() {
        ArrayList<EventDefinition> all = EventLibrary.all();
        ArrayList<EventDefinition> result = new ArrayList<EventDefinition>();
        for (int i = 0; i < all.size(); i++) {
            if (all.get(i).getTriggerType() != EventDefinition.RANDOM) {
                result.add(all.get(i));
            }
        }
        return result;
    }

    private static void check(String name, boolean ok, String detail) {
        if (ok) {
            passed++;
            System.out.println("[PASS] " + name + " — " + detail);
        } else {
            failed++;
            System.out.println("[FAIL] " + name + " — " + detail);
        }
    }
}
