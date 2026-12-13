
package com.ah.week14.lotto;

import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class LottoGenerator {

    // SecureRandom generates secure random numbers
    private static final SecureRandom secureRandom = new SecureRandom();

    // Generate unique lottery numbers
    public static List<Integer> generateNumbers(
            int minimum,
            int maximum,
            int quantity) {

        List<Integer> numbers = new ArrayList<>();

        // Create a list containing every available number
        for (int i = minimum; i <= maximum; i++) {
            numbers.add(i);
        }

        // Shuffle the numbers securely using SecureRandom
        for (int i = numbers.size() - 1; i > 0; i--) {

            int j = secureRandom.nextInt(i + 1);

            Collections.swap(numbers, i, j);
        }

        // Select the requested quantity
        List<Integer> results = new ArrayList<>(
                numbers.subList(0, quantity));

        // Sort results into ascending order
        Collections.sort(results);

        return results;
    }

    // Format lottery numbers as comma-separated text
    public static String formatNumbers(List<Integer> numbers) {

        StringBuilder result = new StringBuilder();

        for (int i = 0; i < numbers.size(); i++) {

            result.append(numbers.get(i));

            if (i < numbers.size() - 1) {
                result.append(", ");
            }
        }

        return result.toString();
    }
}
