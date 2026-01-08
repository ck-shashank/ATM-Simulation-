package DemoATM;

public class ValidationUtil {

    public static boolean isValidName(String name) {
        return name != null && name.matches("[a-zA-Z ]+");
    }

    public static boolean isDigitsOnly(String input) {
        return input != null && input.matches("\\d+");
    }

    public static boolean isValidAmount(double amount) {
        return amount > 0;
    }

    public static boolean isMultipleOf100(double amount) {
        return amount % 100 == 0;
    }

	public static boolean isMultipleOf50(double amt) {
		// TODO Auto-generated method stub
		return amt % 50==0;
	}
}
