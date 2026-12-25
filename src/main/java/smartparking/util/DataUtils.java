
package smartparking.util;

import java.util.List;
import java.util.function.Predicate;

public class DataUtils {

    // Méthode générique pour filtrer une liste
    public static <T> List<T> filtrer(
            List<T> elements,
            Predicate<T> condition) {

        return elements.stream()
                .filter(condition)
                .toList();
    }
}
