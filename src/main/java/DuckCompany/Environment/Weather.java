package DuckCompany.Environment;

public class Weather {

    private Wind wind;

    public Weather (Wind wind) {
        this.wind = wind;
    }

    public Wind getWind() {
        return wind;
    }

    public void setWind(Wind wind) {
        this.wind = wind;
    }

}
