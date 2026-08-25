package JavaProcessesAndThreads;

import com.sun.source.tree.Tree;

import java.util.*;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.concurrent.ConcurrentSkipListSet;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;

record Person(String firstName, String lastName, int age) {

    private final static String[] firsts =
            {"Able", "Bob", "Charlie", "Donna", "Eve", "Fred"};
    private final static String[] lasts =
            {"Norton", "OHara", "Petersen", "Quincy", "Richardson", "Smith"};

    private final static Random random = new Random();

    public Person() {
        this(firsts[random.nextInt(firsts.length)],
                lasts[random.nextInt(lasts.length)],
                random.nextInt(18, 100));
    }

    @Override
    public String toString() {
        return "%s, %s (%d)".formatted(lastName, firstName, age);
    }
}

public class ParallelStreamsJava {

    public static void main(String[] args) {

        var persons = Stream.generate(Person::new)
                .limit(10)
                .sorted(Comparator.comparing(Person::lastName))
                .toArray();

        for (var person : persons) {
            System.out.println(person);
        }
        System.out.println("-----------------------------");

        Arrays.stream(persons)
                .limit(10)
                .parallel()
//                .sorted(Comparator.comparing(Person::lastName))
//              when we use sorted() and parallel() the sorted call doesn't apply
//              => we need to use forEachOrdered()
                .forEachOrdered(System.out::println);

        System.out.println("-----------------------------");

        int sum = IntStream.range(1, 101)
                .parallel()
                .reduce(0, Integer::sum);

        System.out.println("The sum of the numbers is: " + sum);

        String humptyDumpty = """
                Humpty Dumpty sat on a wall.
                Humpty Dumpty had a great fall.
                All the king's horses and all the king's men
                couldn't put Humpty together again.
                """;

        System.out.println("-----------------------------");
        var words = new Scanner(humptyDumpty).tokens().toList();
        words.forEach(System.out::println);
        System.out.println("-----------------------------");

        var backTogetherAgain = words
                .parallelStream()
                //^isn't thread safe
                .collect(Collectors.joining(" "));

        System.out.println(backTogetherAgain);

        Map<String, Long> lastNameCounts =
                Stream.generate(Person::new)
                        .limit(10000)
                        .parallel()
                        .collect(Collectors.groupingBy(
                                Person::lastName,
                                Collectors.counting()
                        ));

        lastNameCounts.entrySet().forEach(System.out::println);

        long total = 0;
        for (long count : lastNameCounts.values()) {
            total += count;
        }
        System.out.println("Total = " + total);

        System.out.println(lastNameCounts.getClass().getName());
        //HashMap (^ what is printed from ^) isn't thread safe
        //---> Lacks synchronization
        //---> No guarantees of memory consistency while iterating

        System.out.println("-----------------------------");

        Map<String, Long> lastNameCounts2 =
                Stream.generate(Person::new)
                        .limit(10000)
                        .parallel()
                        .collect(Collectors.groupingByConcurrent(
                                Person::lastName,
                                Collectors.counting()
                        ));

        lastNameCounts2.entrySet().forEach(System.out::println);

        long total2 = 0;
        for (long count : lastNameCounts2.values()) {
            total2 += count;
        }
        System.out.println("Total = " + total2);

        System.out.println(lastNameCounts2.getClass().getName());

//        var lastCounts = new TreeMap<String, Long>();
//        Stream.generate(Person::new)
//                .limit(10000)
//                .parallel()
//                .forEach((person -> lastCounts.merge(person.lastName(),
//                        1L, Long::sum)));
        //^unreliable because it can randomly throw an exception

        //var lastCounts = new ConcurrentSkipListMap<String, Long>();
        //^works the same as⌄
        var lastCounts = Collections.synchronizedMap(new TreeMap<String, Long>());
        Stream.generate(Person::new)
                .limit(10000)
                .parallel()
                .forEach((person -> lastCounts.merge(person.lastName(),
                        1L, Long::sum)));

        System.out.println(lastCounts);

        long total3 = 0;
        for (long count : lastCounts.values()) {
            total3 += count;
        }
        System.out.println("Total = " + total3);

        System.out.println(lastCounts.getClass().getName());
    }

    static void notmain(String[] args) {
        int numbersLength = 100_000_000;
        long[] numbers = new Random().longs(numbersLength,
                1, numbersLength).toArray();

        long delta = 0;
        int iterations = 25;

        for (int i = 0; i < iterations; i++) {
            long start = System.nanoTime();
            double averageSerial = Arrays.stream(numbers).average().orElseThrow();
            long elapsedSerial = System.nanoTime() - start;

            start = System.nanoTime();
            double averageParallel = Arrays.stream(numbers).parallel().average().orElseThrow();
            long elapsedParallel = System.nanoTime() - start;
            delta += (elapsedSerial - elapsedParallel);
        }

        System.out.printf("Parallel is [%d] nanos or [%.2f] ms faster on average %n",
                delta / iterations, delta / 1000000.0 / iterations);
    }
}
