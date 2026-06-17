package org.example.StreamQuestion;

import javax.swing.text.html.Option;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;

public class MediumHard {

    // ---------- Domain models ----------
    record Employee(String name, String department, double salary, String city) {}

    record Transaction(String id, BigDecimal amount, String type, LocalDate date) {}

    record Product(String name, double price, String category) {}

    record Person(String name, int age, String city) {}

    record Interval(int start, int end) {}

    record Edge(String from, String to, int weight) {}

    record LogEntry(LocalDateTime timestamp, String level, String message) {}

    // ---------- Sample data ----------
    static List<Employee> sampleEmployees() {
        return List.of(
                new Employee("Ava", "Engineering", 132000, "Austin"),
                new Employee("Noah", "Engineering", 127000, "Seattle"),
                new Employee("Mia", "Finance", 118500, "Austin"),
                new Employee("Liam", "Finance", 121500, "Boston"),
                new Employee("Zoe", "HR", 89000, "Seattle"),
                new Employee("Ethan", "Engineering", 141000, "Boston"),
                new Employee("Ivy", "HR", 92000, "Austin")
        );
    }

    static List<Transaction> sampleTransactions() {
        return List.of(
                new Transaction("T1", new BigDecimal("120.50"), "SALE", LocalDate.of(2026, 1, 4)),
                new Transaction("T2", new BigDecimal("85.10"), "REFUND", LocalDate.of(2026, 1, 7)),
                new Transaction("T3", new BigDecimal("400.00"), "SALE", LocalDate.of(2026, 2, 11)),
                new Transaction("T4", new BigDecimal("200.00"), "SALE", LocalDate.of(2026, 2, 15)),
                new Transaction("T5", new BigDecimal("35.75"), "REFUND", LocalDate.of(2026, 3, 2)),
                new Transaction("T6", new BigDecimal("999.99"), "SALE", LocalDate.of(2026, 3, 9))
        );
    }

    static List<Product> sampleProducts() {
        return List.of(
                new Product("Keyboard", 99.99, "Accessories"),
                new Product("Mouse", 49.49, "Accessories"),
                new Product("Laptop", 1499.00, "Computers"),
                new Product("Monitor", 299.00, "Displays"),
                new Product("Dock", 199.00, "Accessories")
        );
    }

    static List<Person> samplePeople() {
        return List.of(
                new Person("Ava", 30, "Austin"),
                new Person("Noah", 35, "Seattle"),
                new Person("Mia", 29, "Austin"),
                new Person("Liam", 41, "Boston"),
                new Person("Zoe", 26, "Seattle")
        );
    }

    static List<String> sampleWords() {
        return List.of("stream", "collector", "reduce", "pipeline", "lambda", "stream", "collector");
    }

    static List<Integer> sampleNumbers() {
        return List.of(3, 7, 2, 9, 7, 5, 12, 3, 18, 1, 9, 4);
    }

    static List<List<Integer>> sampleNestedNumbers() {
        return List.of(
                List.of(1, 2, 3),
                List.of(3, 4, 5),
                List.of(5, 6, 7)
        );
    }

    static Map<String, List<Integer>> sampleMapOfLists() {
        Map<String, List<Integer>> data = new LinkedHashMap<>();
        data.put("alpha", List.of(2, 5, 8));
        data.put("beta", List.of(1, 3, 5, 7));
        data.put("gamma", List.of(10, 20));
        return data;
    }

    static List<Interval> sampleIntervals() {
        return List.of(
                new Interval(1, 5),
                new Interval(3, 8),
                new Interval(10, 12),
                new Interval(11, 15),
                new Interval(16, 20)
        );
    }

    static List<Edge> sampleEdges() {
        return List.of(
                new Edge("A", "B", 4),
                new Edge("A", "C", 7),
                new Edge("B", "D", 2),
                new Edge("C", "D", 3),
                new Edge("D", "E", 1)
        );
    }

    static List<LogEntry> sampleLogs() {
        return List.of(
                new LogEntry(LocalDateTime.of(2026, 5, 21, 9, 15), "INFO", "Startup complete"),
                new LogEntry(LocalDateTime.of(2026, 5, 21, 9, 45), "ERROR", "DB timeout"),
                new LogEntry(LocalDateTime.of(2026, 5, 21, 10, 2), "WARN", "High memory usage"),
                new LogEntry(LocalDateTime.of(2026, 5, 21, 10, 30), "ERROR", "Cache miss storm"),
                new LogEntry(LocalDateTime.of(2026, 5, 21, 10, 55), "ERROR", "Payment API failed")
        );
    }

    // ---------- Tiny runner ----------
    public static void main(String[] args) {
        System.out.println("Medium-hard Java Streams Practice");
        System.out.println("Employees: " + sampleEmployees().size());
        System.out.println("Transactions: " + sampleTransactions().size());
        System.out.println("Numbers: " + sampleNumbers());
        System.out.println("Words: " + sampleWords());

        // Small demo so this file is immediately runnable.
        List<String> topTwoDepartments = sampleEmployees().stream()
                .map(Employee::department)
                .distinct()
                .sorted(Comparator.naturalOrder())
                .limit(2)
                .toList();
        System.out.println("Demo (first 2 departments): " + topTwoDepartments);

        // Print Q1 output directly.
        System.out.println("Q1 result: " + question1());
        System.out.println("Q2 result: " + question2());
        System.out.println("Q3 result: " + question3());
        System.out.println("Q4 result: " + question4());
        System.out.println("Q5 result: " + question5());
        System.out.println("Q6 result: " + question6());
        System.out.println("Q7 result: " + question7());
        System.out.println("Q8 result: " + question8());
        System.out.println("Q9 result: " + question9());
        System.out.println("Q10 result: "+ question10());
        System.out.println("Q11 result: "+ question11());

        System.out.println("Total questions: 200");
    }


    // =====================================================================
    // Questions 1-200 (Just the question prompts)
    // Use the sample data above unless a question asks for custom data.
    // =====================================================================

    // STREAMS (1-60)
    // Q1: From sampleWords(), return words with length >= 7 sorted by descending length then alphabetical order.

    static List<String> question1() {
        return sampleWords().stream()
                .filter(word -> word.length() >= 7)
                .sorted(Comparator.comparingInt(String::length).reversed().thenComparing(Comparator.naturalOrder()))
                .toList();
    }

        // Q2: From sampleNumbers(), find the 3rd largest distinct integer using streams only.
    static Integer question2(){
        return sampleNumbers().stream()
                .distinct()
                .sorted(Comparator.reverseOrder())
                .skip(2)
                .findFirst().orElse(null);
    }

        // Q3: From sampleEmployees(), compute average salary per department as Map<String, Double>.
    static Map<String,Double> question3(){
        return  sampleEmployees().stream().collect(Collectors.groupingBy(Employee::department,Collectors.averagingDouble(Employee::salary)));
    }
        // Q4: From sampleWords(), build a case-insensitive frequency map.

    static Map<String, Long> question4(){
        return sampleWords().stream().map(String::toLowerCase).collect(Collectors.groupingBy(s -> s , Collectors.counting()));
    }
        // Q5: From sampleNestedNumbers(), flatten and return sorted distinct integers.
    static List<Integer> question5() {
        return sampleNestedNumbers().stream().flatMap(List::stream).sorted().distinct().collect(Collectors.toList());
    }
        // Q6: Find the longest palindrome in a provided List<String>.
       static List<String> LongestPla = List.of("madam", "racecar", "apple", "banana", "level");
       static String question6() {

           return LongestPla.stream()
                   .filter(a -> a.equals(new StringBuilder(a).reverse().toString())).max(Comparator.comparingInt(String::length)).orElse(" ");
       }


        // Q7: From sampleTransactions(), compute total amount per type where total > 300.
    static Map<String , BigDecimal> question7(){
           return sampleTransactions().stream().collect(Collectors.groupingBy(Transaction::type,
                   Collectors.reducing(BigDecimal.ZERO,
                           Transaction::amount,
                           BigDecimal::add
                   )
           ))
                   .entrySet().stream()
                   .filter(e -> e.getValue().compareTo(new BigDecimal("300")) > 0)
                   .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
    }
        // Q8: Partition sampleNumbers() into primes and non-primes.

    static Map<Boolean, List<Integer>> question8(){
           return sampleNumbers().stream().collect(Collectors.partitioningBy(MediumHard::isPrime));
    }
    static boolean isPrime(int n){
           if(n < 2) return  false;
           return IntStream.rangeClosed(2, (int) Math.sqrt(n)).noneMatch(i -> n % i ==0);
    }

        // Q9: Group sampleWords() by first character and count each group.

    static Map<Character, Long> question9(){
           return sampleWords().stream().collect(Collectors.groupingBy(
                   w -> w.charAt(0),
                   Collectors.counting()
           ));
    }
        // Q10: From List<Optional<String>>, collect only present values.
    static List<String> question10(){
           List<Optional<String>> data = List.of(
                   Optional.of("Java"),
                   Optional.empty(),
                   Optional.of("Spring Boot"),
                   Optional.empty(),
                   Optional.of("Streams")
           );
           return data.stream().filter(Optional::isPresent).map(Optional::get).toList();
    }
        // Q11: Generate Fibonacci stream and return first 20 values divisible by 3.
    static List<Integer> question11(){
           return Stream.iterate(
                   new int[]{0,1},
                   arr -> new int[]{arr[1], arr[0] + arr[1]}
           )
                   .map(arr -> arr[0])
                   .filter(num -> num % 3 ==0).limit(20).toList();
    }

        // Q12: From List<String> file paths, count unique file extensions.
        static long question12() {

            List<String> paths = List.of(
                    "src/Main.java",
                    "index.html",
                    "style.css",
                    "app.js",
                    "notes.txt",
                    "Demo.java",
                    "readme.md",
                    "config.yml",
                    "test.js"
            );

            return paths.stream()
                    .map(path -> path.substring(path.lastIndexOf(".") + 1))
                    .distinct()
                    .count();
        }
        // Q13: Compute running cumulative sum from sampleNumbers().
//    static  List<Integer> question13() {
//
//    }
//        // Q14: Build cartesian product from two integer lists using flatMap.

        // Q15: Group strings by length and join values per length with commas.
        // Q16: From sampleEmployees(), find department with highest average salary.
        // Q17: From integer stream, compute longest consecutive sequence length.
        // Q18: From transaction dates, group by month and count entries.
        // Q19: Generate first 50 triangular numbers with Stream.iterate.
        // Q20: From word list, return all anagram groups of size >= 2.
        // Q21: Find all pairs in sampleNumbers() summing to a target.
        // Q22: From samplePeople(), produce Map<city, sorted list of names>.
        // Q23: Remove duplicates preserving order without distinct().
        // Q24: Build pipeline: filter transactions by date range, group by type, sum amount.
        // Q25: Implement Sieve of Eratosthenes up to N with streams.
        // Q26: From sampleLogs(), find hour with highest ERROR count.
        // Q27: From sampleProducts(), find most expensive product per category.
        // Q28: From List<String> numeric text, parse safely and sum valid numbers.
        // Q29: Flatten Map<String, Map<String, Integer>> into Map<String, Integer>.
        // Q30: Split a list into chunks of size N using streams.
        // Q31: From sampleEmployees(), list employees above company average salary.
        // Q32: Find string with highest number of distinct characters.
        // Q33: Build Map<Integer, List<Integer>> of value to index positions.
        // Q34: Implement sliding window max of size K using stream-friendly approach.
        // Q35: Merge two sorted lists without calling sort().
        // Q36: Get top 3 scorers per category from List<Record>.
        // Q37: Group file paths by directory and count files.
        // Q38: Implement run-length encoding from character stream.
        // Q39: From sampleIntervals(), detect all overlapping interval pairs.
        // Q40: Build trie-like nested map from list of words.
        // Q41: Find max product of any two numbers in sampleNumbers().
        // Q42: Merge List<Map<String,Integer>> by summing duplicate keys.
        // Q43: Find median gap between consecutive timestamps.
        // Q44: Sort strings by vowel count then lexicographically.
        // Q45: Transpose a 2D integer matrix represented as List<List<Integer>>.
        // Q46: Group tasks by priority and sum total duration.
        // Q47: Determine if a subarray sum equals K.
        // Q48: Build parent->children map from List<Relation>.
        // Q49: For stock ticks, compute max intraday gain per ticker.
        // Q50: Build all suffixes of words and collect into sorted set.
        // Q51: Find k-th smallest distinct number without full sort.
        // Q52: Compute Jaccard similarity for all word-set pairs.
        // Q53: From sampleEdges(), iteratively find all nodes reachable from source.
        // Q54: Implement Java 8-style takeWhile and dropWhile utilities.
        // Q55: Safely extract nested nullable fields using Optional + streams.
        // Q56: Find equilibrium index where left sum equals right sum.
        // Q57: Generate perfect numbers below 10000 with IntStream.
        // Q58: Find customers purchasing in 3+ consecutive months.
        // Q59: Build inverted index (word -> positions) from text stream.
        // Q60: Find max overlap count among sampleIntervals().

        // COLLECTIONS WITH STREAMS (61-110)
        // Q61: Convert sampleMapOfLists() into Map<String, IntSummaryStatistics>.
        // Q62: From TreeMap<Integer,String>, collect entries between two keys.
        // Q63: Reverse entry order of LinkedHashMap using streams.
        // Q64: Find intersection of Set<Set<Integer>> using reduce.
        // Q65: Drain PriorityQueue into ordered list via stream pipeline.
        // Q66: Swap Map<String,Integer> to Map<Integer,List<String>> handling duplicates.
        // Q67: Process Deque operations and collect FIFO results.
        // Q68: From NavigableMap<String,Integer>, select entries where key length == value.
        // Q69: From ConcurrentHashMap<String,List<Integer>>, compute per-key average safely.
        // Q70: Aggregate List<Map.Entry<String,Integer>> by key into LinkedHashMap sums.
        // Q71: Filter list by BitSet-enabled indices.
        // Q72: Invert Map<String,List<String>> into Map<String,List<String>> (value->keys).
        // Q73: From EnumMap<Level,Long>, find max-count enum.
        // Q74: Compare two maps and return keys with differing values in both maps.
        // Q75: Find elements appearing in exactly N sub-collections.
        // Q76: Flatten nested map keys into dot notation paths.
        // Q77: Merge List<TreeSet<Integer>> into one sorted TreeSet via streams.
        // Q78: Partition map entries into two maps by value predicate.
        // Q79: From List<Map<String,String>>, find keys present in every map.
        // Q80: From multimap (Map<K,Collection<V>>), list keys with >5 values.
        // Q81: Implement top-K selection using stream + bounded heap strategy.
        // Q82: Normalize map values so total equals 1.0.
        // Q83: Collect stream results into WeakHashMap and explain GC behavior.
        // Q84: Emulate SQL GROUP BY + HAVING on list of map rows.
        // Q85: Find element closest to target in SortedSet.
        // Q86: From sampleMapOfLists(), produce per-key min/max/count stats map.
        // Q87: Zip two lists into a map and handle size mismatch safely.
        // Q88: Implement SELECT/WHERE/ORDER BY-style pipeline over collection rows.
        // Q89: From Map<LocalDate,List<Transaction>>, find date with max volume.
        // Q90: Compute symmetric difference across list of sets.
        // Q91: Return top N map entries by value as LinkedHashMap.
        // Q92: From heterogeneous list, filter by type and transform per type.
        // Q93: Extract bounded range from NavigableSet and map results.
        // Q94: Build TreeMap<String,TreeSet<Integer>> reverse index from Map<Integer,String>.
        // Q95: From Queue<Optional<String>>, collect present values only.
        // Q96: Flatten List<Optional<Map<String,List<Integer>>>> to List<Integer>.
        // Q97: Regroup map with composite key by first key component.
        // Q98: Find mode across collection of collections.
        // Q99: Detect cycles in key->value string mapping chains.
        // Q100: Demonstrate IdentityHashMap behavior differences in stream grouping.
        // Q101: Pivot row-oriented records to column-oriented map.
        // Q102: Compare parallel stream behavior on CopyOnWriteArrayList vs ArrayList.
        // Q103: Compute transitive closure from adjacency map.
        // Q104: Build frequency-sorted element list (highest frequency first).
        // Q105: Extract every Nth element from LinkedHashSet.
        // Q106: Merge two TreeMaps with custom conflict resolver.
        // Q107: Group strings by first char then second char using nested maps.
        // Q108: Compute range (max-min) in one pass.
        // Q109: Convert Map<String,Long> to value-sorted LinkedHashMap.
        // Q110: Drain non-blocking queue content into list without blocking.

        // REDUCE (111-155)
        // Q111: Use reduce to compute longest common prefix of a string list.
        // Q112: Compute factorial with IntStream.reduce.
        // Q113: Concatenate list of lists using reduce.
        // Q114: Sum BigDecimal values using 3-arg reduce in parallel-safe way.
        // Q115: Compute GCD of numbers using reduce.
        // Q116: Merge stream of maps using reduce conflict resolution.
        // Q117: Reduce stream of matrices into cumulative multiplication.
        // Q118: Reduce list of comparators into one composite comparator.
        // Q119: Implement null-safe string join using reduce.
        // Q120: Find set intersection via reduce.
        // Q121: Reduce list of predicates into one AND predicate.
        // Q122: Reduce list of Function<T,T> into composed function.
        // Q123: Find max element via reduce and manual field comparison.
        // Q124: Compute dot product with reduce over paired values.
        // Q125: Flatten tree nodes into list via reduce-style traversal.
        // Q126: Show non-associative reduce bug in parallel stream and fix it.
        // Q127: Evaluate polynomial from coefficients using reduce (Horner's method).
        // Q128: Sum Optional<Integer> stream into Optional<Integer> via reduce.
        // Q129: Convert bit list to decimal using reduce.
        // Q130: Build HTML table rows using reduce.
        // Q131: Union stream of EnumSet via reduce.
        // Q132: Reduce path weights into shortest-path representation.
        // Q133: Emulate leftFold semantics and compare with Stream.reduce.
        // Q134: Merge two sorted arrays with reduce approach.
        // Q135: Produce running maximum sequence using reduce accumulation state.
        // Q136: Combine regex patterns into one alternation pattern via reduce.
        // Q137: Aggregate JSON-like maps into summary map with reduce.
        // Q138: Compute Hamming distance using reduce over index stream.
        // Q139: Build parallel-safe string accumulator with reduce.
        // Q140: Compute LCM across integers with reduce.
        // Q141: Build Map<Character,Integer> of first-char counts using 3-arg reduce.
        // Q142: Coalesce adjacent equals into (value,count) groups via reduce.
        // Q143: Build power set with reduce.
        // Q144: Reduce comparators into lexicographic chain.
        // Q145: Validate balanced parentheses via reduce state.
        // Q146: Implement FSM state transitions via reduce.
        // Q147: Demonstrate combiner identity violation and correct it.
        // Q148: Merge overlapping intervals (sorted input) using reduce.
        // Q149: Accumulate immutable aggregate state from event stream via reduce.
        // Q150: Compute weighted average with reduce.
        // Q151: Evaluate simple expression token stream via reduce.
        // Q152: Explain limits of reduce for first-N matching without short-circuit.
        // Q153: Combine stream of BiFunction<A,B,B> into one pipeline via reduce.
        // Q154: Deduplicate sorted stream via reduce without distinct().
        // Q155: Reduce histogram maps (Map<String,Long>) in parallel.

        // COLLECTORS (156-200)
        // Q156: Write custom Collector to compute median integer.
        // Q157: Write custom Collector to keep top N by comparator.
        // Q158: Use collectingAndThen to return unmodifiable list.
        // Q159: Write custom Collector for running average.
        // Q160: Use teeing to compute min and max in one pass.
        // Q161: Write custom Collector for fixed-size batching.
        // Q162: Use groupingBy + mapping to get department -> set of employee names.
        // Q163: Write custom Collector to build balanced BST from sorted input.
        // Q164: Use reducing downstream to find max-price product per category.
        // Q165: Write custom Collector for frequency histogram as TreeMap.
        // Q166: Use flatMapping downstream to flatten nested lists by group.
        // Q167: Write custom Collector to compute mode.
        // Q168: Write custom Collector implementing reservoir sampling (K items).
        // Q169: Use toUnmodifiableMap with duplicate-key merge logic.
        // Q170: Write custom Collector for one-pass standard deviation.
        // Q171: Use partitioningBy + downstream mapping for transformed partitions.
        // Q172: Write custom Collector generating escaped CSV line.
        // Q173: Use groupingBy + summarizingDouble for per-group statistics.
        // Q174: Write custom Collector returning duplicates as Set<T>.
        // Q175: Write custom Collector producing cumulative counts per key.
        // Q176: Use toMap merge function to keep max-valued entry per key.
        // Q177: Write custom Collector splitting stream into even-index/odd-index lists.
        // Q178: Use groupingBy + filtering to keep selective subgroup members.
        // Q179: Write custom Collector returning longest increasing subsequence.
        // Q180: Write custom Collector as ring buffer of last N items.
        // Q181: Group and count, then sort groups by count descending.
        // Q182: Write parallel-safe Collector with TreeMap combiner merge.
        // Q183: Write Collector returning Optional.empty() for empty stream else Optional(result).
        // Q184: Use collectingAndThen(toList(), reverse) pattern.
        // Q185: Write custom Collector for first-letter index map.
        // Q186: Write custom Collector computing percentile rank per element.
        // Q187: Use joining with prefix/suffix/delimiter for formatted output.
        // Q188: Write custom Collector producing DOT graph from edges.
        // Q189: Write validating Collector returning valid data + errors.
        // Q190: Demonstrate groupingByConcurrent and when it helps.
        // Q191: Write custom Collector for consecutive pairs: [a,b,c] -> [(a,b),(b,c)].
        // Q192: Write custom Collector that builds trie from words.
        // Q193: Use 3-level downstream grouping and summarization.
        // Q194: Implement Collector with CONCURRENT/UNORDERED characteristics and explain impact.
        // Q195: Write Collector deduplicating by key extractor (first wins).
        // Q196: Write Collector shuffling results deterministically by seed.
        // Q197: Build adjacency list from edge stream using toMap merge.
        // Q198: Write summary Collector with count/sum/min/max/avg/mode.
        // Q199: Compose groupingBy with nested custom Collector.
        // Q200: Implement map-reduce style Collector producing Map<K,V> aggregation.
}

