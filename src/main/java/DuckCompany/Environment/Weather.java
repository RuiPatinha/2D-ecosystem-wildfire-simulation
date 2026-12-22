package DuckCompany.Environment;

import java.util.Random;

public class Weather {

    private static final double EVENT_CHANCE = 1.0 / 400; // for each tick without an event

    private Wind wind;
    private Event event = Event.NONE;
    private int eventTicksLeft;

    public Weather(Wind wind) {
        this.wind = wind;
    }

    public void update(Random random) {
        if (event != Event.NONE) {
            eventTicksLeft--;
            if (eventTicksLeft <= 0) {
                event = Event.NONE;
            }
        } else if (random.nextDouble() < EVENT_CHANCE) {
            Event[] events = Event.values();
            start(events[random.nextInt(1, events.length)]);
        }
    }

    public void start(Event event) {
        this.event = event;
        this.eventTicksLeft = event.getTicks();
    }

    public Event getEvent() {
        return event;
    }

    public Wind getWind() {
        return wind;
    }

    public void setWind(Wind wind) {
        this.wind = wind;
    }
}
