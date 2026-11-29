import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class HelloWorld {
    private static final Logger LOGGER = LogManager.getLogger(HelloWorld.class);

    static String getMessage() {
        return "Hello, World! Subbu";
    }

    public static void main(String[] args) {
        LOGGER.info(getMessage());
    }
}
