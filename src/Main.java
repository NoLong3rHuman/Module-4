import java.util.List;

public class Main {

    public static void main(String[] args) {
        try {


            List<WeatherData> data = WeatherData.WeatherParser.parse("weatherdata.csv");

            int month = 8;
            double threshold = 30.0;

            String report = WeatherData.WeatherParser.buildReport(data, month, threshold);

            System.out.println();
            System.out.println(report);

        } catch (Exception e) {
            System.out.println("Error reading weather data.");
            e.printStackTrace();
        }
    }
}