import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
/**
 * Represents a single weather record parsed from the CSV dataset.
 *
 * Each record contains the date, temperature, humidity, and precipitation
 * for one day of weather data.
 *
 * ### Example
 * ```java
 * WeatherData day = new WeatherData(
 *     LocalDate.parse("2023-08-01"),
 *     32.5,
 *     65,
 *     0.0
 * );
 * ```
 *
 * @param date the date of the weather record
 * @param temperature the temperature recorded on that day
 * @param humidity the humidity percentage
 * @param precipitation the precipitation level (rainfall)
 */
public record WeatherData(
        LocalDate date,
        double temperature,
        int humidity,
        double precipitation
)
{
    /**
     * Parses weather data from a CSV file and converts each row into a WeatherData record.
     *
     * The method reads the file line by line using a stream, skips the header row,
     * splits each row by commas, and converts the values into the appropriate data types.
     *
     * ### Example
     * ```java
     * List<WeatherData> data = WeatherParser.parse("weatherdata.csv");
     * ```
     *
     * @param fileName the path to the CSV file containing weather data
     * @return a list of WeatherData records
     * @throws IOException if the file cannot be read
     */
    public interface WeatherParser  {
        static List<WeatherData> parse(String fileName) throws IOException {
            Path path = Path.of(fileName);

            return Files.lines(path)
                    .skip(1)
                    .map(line -> line.split(","))
                    .map(parts -> new WeatherData(
                            LocalDate.parse(parts[0]),
                            Double.parseDouble(parts[1]),
                            Integer.parseInt(parts[2]),
                            Double.parseDouble(parts[3])
                    ))
                    .toList();
        }
        /**
         * Calculates the average temperature for a given month.
         *
         * The method streams the weather data, filters records that match the
         * specified month, extracts temperature values, and computes the average.
         *
         * ### Example
         * ```java
         * double avg = averageTemperature(data, 8);
         * ```
         *
         * @param data list of weather records
         * @param month the month number (1–12)
         * @return the average temperature for the selected month
         */
        static double averageTemperature(List<WeatherData> data, int month) {

            return data.stream()
                    .filter(d -> d.date().getMonthValue() == month)
                    .mapToDouble(d -> d.temperature())
                    .average()
                    .orElse(0);

        }
        /**
         * Counts the number of rainy days in the dataset.
         *
         * A rainy day is defined as any day where precipitation is greater than zero.
         *
         * ### Example
         * ```java
         * long rainyDays = rainyDay(data);
         * ```
         *
         * @param data list of weather records
         * @return the number of days with precipitation greater than zero
         */
        static long rainyDays(List<WeatherData> data) {
            return data.stream()
                    .filter(d -> d.precipitation() > 0)
                    .count();
        }/**
         * Finds all weather records where the temperature exceeds a given threshold.
         *
         * The method uses a stream to filter weather records whose temperature
         * is greater than the specified threshold.
         *
         * ### Example
         * ```java
         * List<WeatherData> hotDays = daysAboveThreshold(data, 30.0);
         * ```
         *
         * @param data list of weather records
         * @param threshold the temperature threshold
         * @return a list of WeatherData records where temperature is above the threshold
         */
        static List<WeatherData> daysAboveThreshold(List<WeatherData> data, double threshold) {
            return data.stream()
                    .filter(d -> d.temperature() > threshold)
                    .toList();

        }
        /**
         * Categorizes a temperature into a weather label using an enhanced switch expression.
         *
         * Temperatures are grouped into ranges by dividing the integer temperature by 10.
         * The switch expression then assigns categories such as Hot, Warm, or Cold.
         *
         * ### Example
         * ```java
         * String category = weatherCategory(32.5);
         * ```
         *
         * @param temperature the temperature value to categorize
         * @return a string representing the weather category
         */
        static String weatherCategory(double temperature) {

            return switch( (int)temperature / 10 ) {

                case 3,4 -> "Hot";

                case 2 -> "Warm";

                default -> "Cold";

            };

        }
        /**
         * Generates a formatted weather analysis report using a text block.
         *
         * The report summarizes the average temperature for a given month,
         * the number of rainy days, the number of days above a temperature
         * threshold, and the category of the average temperature.
         *
         * ### Example
         * ```java
         * String report = buildReport(data, 8, 30.0);
         * System.out.println(report);
         * ```
         *
         * @param data list of weather records
         * @param month the month number used for calculating averages
         * @param threshold temperature threshold used to identify hot days
         * @return a formatted multi-line weather report
         */
        static String buildReport(List<WeatherData> data, int month, double threshold) {
            double avgTemp = averageTemperature(data, month);
            long rainyDays = rainyDays(data);
            List<WeatherData> hotDays = daysAboveThreshold(data, threshold);
            String category = weatherCategory(avgTemp);

            return """
            Weather Report
            --------------
            Month: %d
            Average Temperature: %.2f
            Rainy Days: %d
            Days Above Threshold: %d
            Average Temp Category: %s
            """.formatted(month, avgTemp, rainyDays, hotDays.size(), category);
        }
    }
}
