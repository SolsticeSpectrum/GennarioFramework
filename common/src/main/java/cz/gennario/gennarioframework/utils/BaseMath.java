package cz.gennario.gennarioframework.utils;

import java.util.Random;

public class BaseMath {

    private static final Random rand = new Random();


    /**
     * > Generate a random integer between min and max, inclusive
     *
     * @param min The minimum number that can be generated.
     * @param max The maximum number that can be generated.
     * @return A random integer between min and max.
     */
    public static int randomInt(int min, int max) {
        return rand.nextInt((max - min) + 1) + min;
    }


    /**
     * Returns a random boolean value.
     *
     * @return A random boolean value.
     */
    public static boolean randomBool() {
        return rand.nextBoolean();
    }


    /**
     * It returns a random float between 0 and 1.
     *
     * @return A random float between 0 and 1.
     */
    public static float randomFloat() {
        Random rnd = new Random();
        return rnd.nextFloat();
    }


    /**
     * It converts seconds to minutes and seconds.
     *
     * @param sec The number of seconds to convert to minutes.
     * @return The method returns a string that is the time in minutes and seconds.
     */
    public static String secToMin(int sec) {
        if (sec == 0) return "00:00";
        String s1 = Integer.toString(sec / 60);
        String s2 = Integer.toString(sec - (sec / 60) * 60);
        if (s1.length() == 1) s1 = "0" + s1;
        if (s2.length() == 1) s2 = "0" + s2;
        return s1 + ":" + s2;
    }

}
