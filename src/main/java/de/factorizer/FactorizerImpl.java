package de.factorizer;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Stream;
import java.util.ArrayList;

public class FactorizerImpl implements Factorizer {
    
    private static volatile FactorizerImpl instance = null;
    
    // Private constructor to prevent instantiation
    private FactorizerImpl() {
    }
    
    // Lazy singleton getter with double-checked locking
    public static FactorizerImpl getInstance() {
        if (instance == null) {
            synchronized (FactorizerImpl.class) {
                if (instance == null) {
                    instance = new FactorizerImpl();
                }
            }
        }
        return instance;
    }

    private final Map<String, String> numbers = Map.of("zehn", "10", "null", "0", "acht", "8",
        "sieben", "7", "sechs", "6", "fünf", "5", "vier", "4", "drei", "3", "zwei", "2", "eins", "1");

    private String writtenNumber(String arg) {
        return Optional.ofNullable(numbers.get(arg)).orElse(arg);
    }

    @Override
    public void run(String[] args) {
        Stream.of(args)
            .map(this::writtenNumber)
            .flatMap(arg -> {
                try {
                    return Stream.of(Long.parseLong(arg));
                } catch(NumberFormatException e) { return Stream.empty(); }
            })
            // .map(arg -> {
            //     try {
            //         return Optional.of(Long.parseLong(arg));
            //     // 
            //     } catch (NumberFormatException e) {
            //         var empty = Optional.<Long>empty();
            //         System.out.println(String.format(" - n=%s -> %s (not a number)", arg, empty));
            //         return empty;
            //     }
            // })
            // .filter(Optional::isPresent)
            // .map(opt -> opt.get())
            // .flatMap(Optional::stream)
            // 
            .map(n -> {
                var factors = factorize(n);
                boolean isPrime = factors.size() == 1 && factors.get(0) == n;
                return String.format(" - n=%d -> %s%s", n, factors, isPrime ? " (isPrime)" : "");
            })
            .forEach(System.out::println);  // print line
    }

    @Override
    public List<Long> factorize(Long n) {
        if(n < 0) {
            throw new IllegalArgumentException("Negative numbers are not supported");
        }
        List<Long> factors = new ArrayList<>();
        if (n <= 1) {
            return factors;
        }
        // Check for factor 2
        while (n % 2 == 0) {
            factors.add(2L);
            n /= 2;
        }
        // Check for odd factors
        for (long i = 3; i * i <= n; i += 2) {
            while (n % i == 0) {
                factors.add(i);
                n /= i;
            }
        }
        // If n is a prime number greater than 2
        if (n > 1) {
            factors.add(n);
        }
        return factors;
    }
}
