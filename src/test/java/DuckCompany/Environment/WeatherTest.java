package DuckCompany.Environment;

import org.junit.jupiter.api.Test;

import java.util.EnumSet;
import java.util.Random;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class WeatherTest {

    private final Random random = new Random(42);

    @Test
    void anEventEndsAfterItsTime() {
        Weather weather = new Weather(Wind.NONE);
        weather.start(Event.DROUGHT);

        for (int i = 1; i < Event.DROUGHT.getTicks(); i++) {
            weather.update(random);
            assertEquals(Event.DROUGHT, weather.getEvent());
        }
        weather.update(random);
        assertEquals(Event.NONE, weather.getEvent());
    }

    @Test
    void everyEventHappensSoonerOrLaterButMostOfTheTimeIsNormal() {
        Weather weather = new Weather(Wind.NONE);
        Set<Event> seen = EnumSet.noneOf(Event.class);
        int normal = 0;
        for (int i = 0; i < 20_000; i++) {
            weather.update(random);
            seen.add(weather.getEvent());
            if (weather.getEvent() == Event.NONE) normal++;
        }
        assertEquals(EnumSet.allOf(Event.class), seen);
        assertTrue(normal > 15_000, "normal ticks: " + normal);
    }
}
