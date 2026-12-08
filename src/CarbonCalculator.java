public class CarbonCalculator {

    // Illustrative emission factors (kg CO2e)
    private static final double ELECTRICITY_FACTOR = 0.716;
    private static final double PETROL_FACTOR = 2.31;
    private static final double BUS_FACTOR = 0.08;

    public static double calculateElectricity(double units) {
        return units * ELECTRICITY_FACTOR;
    }

    public static double calculatePetrol(double litres) {
        return litres * PETROL_FACTOR;
    }

    public static double calculateTransport(double distance) {
        return distance * BUS_FACTOR;
    }

    public static double calculateFood(String diet) {
        switch (diet.toLowerCase()) {
            case "vegetarian":
                return 60;
            case "mixed":
                return 120;
            case "non-vegetarian":
                return 180;
            default:
                return 60;
        }
    }

    public static double calculateTotal(
            double electricity,
            double petrol,
            double transport,
            String diet) {

        return calculateElectricity(electricity)
                + calculatePetrol(petrol)
                + calculateTransport(transport)
                + calculateFood(diet);
    }
}