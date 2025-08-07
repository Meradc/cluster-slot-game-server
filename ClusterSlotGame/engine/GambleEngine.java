package engine;

import java.util.Random;

public class GambleEngine {
    private final Random random = new Random();

    public boolean gamble() {
        return random.nextBoolean();
    }
}
