import java.io.*;
import java.util.*;
import java.util.stream.*;

/*
 * ============================================================
 *  HASHMAP — THE COMPLETE PRACTICAL GUIDE (runnable)
 * ------------------------------------------------------------
 *  Compile:  javac HashMapGuide.java
 *  Run:      java HashMapGuide
 *
 *  Every method below prints what it does, so run it and read
 *  the output next to the code. Sections:
 *    1. CREATE      6. LOOP
 *    2. INSERT      7. COMPARE
 *    3. SEARCH      8. DUPLICATE / COPY
 *    4. UPDATE      9. CONVERT (map -> other forms)
 *    5. DELETE     10. INPUT (BufferedReader + Scanner)
 * ============================================================
 */
public class HashMapGuide {

    public static void main(String[] args) throws IOException {
        create();
        insert();
        search();
        update();
        delete();
        loop();
        compare();
        duplicate();
        convert();
        inputExamples();   // uses BufferedReader on sample text so it runs without typing
    }

    // ============================================================
    // 1. CREATE — several ways, each with a different super-power
    // ============================================================
    static void create() {
        System.out.println("\n=== 1. CREATE ===");

        // The everyday one. Keys unordered.
        Map<String, Integer> map = new HashMap<>();

        // Pre-size it if you know roughly how many entries (avoids resizing). Optional.
        Map<String, Integer> sized = new HashMap<>(64);

        // Keeps INSERTION order when you print/iterate.
        Map<String, Integer> ordered = new LinkedHashMap<>();

        // Keeps keys SORTED (natural order). Operations are O(log n), not O(1).
        Map<String, Integer> sorted = new TreeMap<>();

        // Immutable, quick literal (Java 9+). Cannot put/remove afterwards.
        Map<String, Integer> fixed = Map.of("a", 1, "b", 2);

        System.out.println("empty HashMap:  " + map);
        System.out.println("Map.of literal: " + fixed);
        System.out.println("(sized/ordered/sorted created: "
                + (sized != null && ordered != null && sorted != null) + ")");
    }

    // ============================================================
    // 2. INSERT — put, putIfAbsent, merge, computeIfAbsent
    // ============================================================
    static void insert() {
        System.out.println("\n=== 2. INSERT ===");
        Map<String, Integer> ages = new HashMap<>();

        ages.put("Alice", 30);            // add a new pair
        ages.put("Bob", 25);
        ages.put("Alice", 31);            // SAME key -> overwrites (now 31)
        System.out.println("after puts:        " + ages);

        ages.putIfAbsent("Bob", 99);      // Bob exists -> ignored
        ages.putIfAbsent("Carol", 40);    // Carol is new  -> added
        System.out.println("after putIfAbsent: " + ages);

        // FREQUENCY MAP — the single most useful map pattern in DSA.
        // merge(key, 1, sum): if key missing use 1, else add 1 to current value.
        Map<Character, Integer> freq = new HashMap<>();
        for (char c : "banana".toCharArray()) {
            freq.merge(c, 1, Integer::sum);
            // classic equivalent:  freq.put(c, freq.getOrDefault(c, 0) + 1);
        }
        System.out.println("freq of 'banana':  " + freq);   // {b=1, a=3, n=2}

        // MAP OF LISTS — group values under a key without null checks.
        // computeIfAbsent creates the list the first time, then you .add to it.
        Map<Integer, List<String>> byLen = new HashMap<>();
        for (String w : new String[]{"hi", "yo", "cat", "dog", "a"}) {
            byLen.computeIfAbsent(w.length(), k -> new ArrayList<>()).add(w);
        }
        System.out.println("grouped by length: " + byLen); // {1=[a], 2=[hi, yo], 3=[cat, dog]}
    }

    // ============================================================
    // 3. SEARCH — get, getOrDefault, containsKey, containsValue
    // ============================================================
    static void search() {
        System.out.println("\n=== 3. SEARCH ===");
        Map<String, Integer> ages = new HashMap<>(Map.of("Alice", 31, "Bob", 25));

        System.out.println("get(Alice):            " + ages.get("Alice"));   // 31
        System.out.println("get(Zoe) (missing):    " + ages.get("Zoe"));     // null  <-- watch out
        System.out.println("getOrDefault(Zoe,0):   " + ages.getOrDefault("Zoe", 0)); // 0, safe
        System.out.println("containsKey(Bob):      " + ages.containsKey("Bob"));     // true
        System.out.println("containsValue(25):     " + ages.containsValue(25));      // true (O(n), rare)

        // The Two Sum move: "have I seen the number I need?"
        // if (seen.containsKey(need)) return ...
    }

    // ============================================================
    // 4. UPDATE — overwrite, replace, merge, compute
    // ============================================================
    static void update() {
        System.out.println("\n=== 4. UPDATE ===");
        Map<String, Integer> score = new HashMap<>(Map.of("x", 10, "y", 20));

        score.put("x", 15);                       // plain overwrite
        score.replace("y", 25);                   // only updates if key EXISTS
        score.replace("z", 99);                   // z missing -> does nothing
        score.merge("x", 5, Integer::sum);        // x = 15 + 5 = 20
        score.compute("y", (k, v) -> v * 2);      // y = 25 * 2 = 50
        System.out.println("after updates: " + score); // {x=20, y=50}
    }

    // ============================================================
    // 5. DELETE — remove, conditional remove, removeIf, clear
    // ============================================================
    static void delete() {
        System.out.println("\n=== 5. DELETE ===");
        Map<String, Integer> m = new HashMap<>(Map.of("a", 1, "b", 2, "c", 3, "d", 4));

        m.remove("a");                 // remove by key
        m.remove("b", 99);             // remove ONLY if b maps to 99 -> no (b is 2)
        m.remove("c", 3);              // remove ONLY if c maps to 3  -> yes
        System.out.println("after removes:   " + m); // {b=2, d=4}

        // Remove every entry matching a condition (safe way to delete while iterating).
        m.entrySet().removeIf(e -> e.getValue() % 2 == 0); // drop even values
        System.out.println("after removeIf:  " + m); // {} (both were even)

        m.put("keep", 1);
        m.clear();                     // wipe everything
        System.out.println("after clear:     " + m + "  isEmpty=" + m.isEmpty());
    }

    // ============================================================
    // 6. LOOP — five ways; entrySet is the one to default to
    // ============================================================
    static void loop() {
        System.out.println("\n=== 6. LOOP ===");
        Map<String, Integer> m = new LinkedHashMap<>(); // ordered so output is stable
        m.put("a", 1); m.put("b", 2); m.put("c", 3);

        System.out.print("entrySet (key+value): ");
        for (Map.Entry<String, Integer> e : m.entrySet())
            System.out.print(e.getKey() + "=" + e.getValue() + " ");
        System.out.println();

        System.out.print("keySet (keys only):   ");
        for (String k : m.keySet()) System.out.print(k + " ");
        System.out.println();

        System.out.print("values (values only): ");
        for (int v : m.values()) System.out.print(v + " ");
        System.out.println();

        System.out.print("forEach lambda:       ");
        m.forEach((k, v) -> System.out.print(k + "=" + v + " "));
        System.out.println();

        // Iterator — the ONLY safe way to remove while looping (no lambda).
        System.out.print("iterator + remove b:  ");
        Iterator<Map.Entry<String, Integer>> it = m.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<String, Integer> e = it.next();
            if (e.getKey().equals("b")) it.remove();  // safe
        }
        System.out.println(m);
    }

    // ============================================================
    // 7. COMPARE — equality, the Integer == trap, whole-map equals
    // ============================================================
    static void compare() {
        System.out.println("\n=== 7. COMPARE ===");
        Map<String, Integer> m = new HashMap<>(Map.of("big", 1000, "small", 5));

        // (a) Compare a value: use .equals() or unbox to int, NOT ==.
        Integer v = m.get("big");                 // returns Integer (object)
        System.out.println("v == 1000  : " + (v == 1000));          // true (auto-unboxed here)
        Integer other = 1000;
        System.out.println("v == other : " + (v == other));         // FALSE! two Integer objects
        System.out.println("v.equals   : " + v.equals(other));      // true  <-- correct way
        System.out.println("v.intValue : " + (v.intValue() == other.intValue())); // true
        // WHY: Integer caches -128..127, so small values may pass ==, large ones won't.
        // RULE: comparing Integer values -> always .equals() or compare as int.

        // (b) Compare two whole maps: .equals() checks same keys AND same values.
        Map<String, Integer> a = new HashMap<>(Map.of("x", 1, "y", 2));
        Map<String, Integer> b = new LinkedHashMap<>(Map.of("y", 2, "x", 1));
        System.out.println("a.equals(b): " + a.equals(b)); // true — order doesn't matter

        // (c) Compare keys for SORTING later: covered in CONVERT (sort by key/value).

        // (d) Custom object as a key? You MUST override equals() + hashCode(),
        //     else two "equal" objects hash to different buckets. (Point/Pair classes below.)
        Map<Point, String> pts = new HashMap<>();
        pts.put(new Point(1, 2), "A");
        System.out.println("custom-key get: " + pts.get(new Point(1, 2))); // "A" only because we overrode both
    }

    // ============================================================
    // 8. DUPLICATE / COPY — shallow copy is usually what you want
    // ============================================================
    static void duplicate() {
        System.out.println("\n=== 8. DUPLICATE / COPY ===");
        Map<String, Integer> original = new HashMap<>(Map.of("a", 1, "b", 2));

        // Copy #1: constructor — cleanest.
        Map<String, Integer> copy1 = new HashMap<>(original);

        // Copy #2: putAll into an existing map (merges into it).
        Map<String, Integer> copy2 = new HashMap<>();
        copy2.putAll(original);

        copy1.put("c", 3); // changing the copy does NOT touch the original
        System.out.println("original: " + original); // {a=1, b=2}
        System.out.println("copy1:    " + copy1);     // {a=1, b=2, c=3}
        System.out.println("copy2:    " + copy2);     // {a=1, b=2}

        // NOTE: this is a SHALLOW copy. Keys/values are shared references.
        // For Integer/String that's fine (immutable). If values were mutable
        // objects (e.g. List), both maps point to the SAME list — edit one, both change.
    }

    // ============================================================
    // 9. CONVERT — map -> list / set / array / sorted / stream
    // ============================================================
    static void convert() {
        System.out.println("\n=== 9. CONVERT ===");
        Map<String, Integer> m = new HashMap<>(Map.of("apple", 3, "pear", 1, "kiwi", 2));

        // Keys / values / entries into Lists
        List<String> keys = new ArrayList<>(m.keySet());
        List<Integer> vals = new ArrayList<>(m.values());
        List<Map.Entry<String, Integer>> entries = new ArrayList<>(m.entrySet());
        System.out.println("keys list:   " + keys);
        System.out.println("values list: " + vals);

        // Keys as a Set (already a set) or an array
        Set<String> keySet = m.keySet();
        String[] keyArr = m.keySet().toArray(new String[0]);
        System.out.println("keys array:  " + Arrays.toString(keyArr));

        // Sort by KEY: dump into a TreeMap (auto-sorted by key)
        Map<String, Integer> byKey = new TreeMap<>(m);
        System.out.println("sorted by key:   " + byKey);

        // Sort by VALUE: sort the entry list with a comparator
        entries.sort(Map.Entry.comparingByValue());                 // ascending
        System.out.println("sorted by value: " + entries);
        entries.sort(Map.Entry.<String, Integer>comparingByValue().reversed()); // descending
        System.out.println("sorted by value desc: " + entries);

        // Stream style (same result, functional): top entry by value
        String top = m.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse(null);
        System.out.println("key with max value: " + top); // apple
    }

    // ============================================================
    // 10. INPUT — build a map from stdin (BufferedReader + Scanner)
    // ------------------------------------------------------------
    //   Below we DEMO BufferedReader on a fixed string so it runs
    //   without you typing. The real System.in versions are shown
    //   in comments — copy those into a real problem.
    // ============================================================
    static void inputExamples() throws IOException {
        System.out.println("\n=== 10. INPUT ===");

        // ---- BufferedReader (your preferred, and the FAST one) ----
        // REAL version reading from the console:
        //   BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
        //   int n = Integer.parseInt(br.readLine().trim());     // first line: count
        //   String[] tok = br.readLine().trim().split("\\s+");  // second line: the numbers
        //
        // DEMO version (same parsing, but fed a String so main() runs):
        String sample = "5\n4 8 4 2 8\n";
        BufferedReader br = new BufferedReader(new StringReader(sample));

        int n = Integer.parseInt(br.readLine().trim());
        String[] tok = br.readLine().trim().split("\\s+");

        Map<Integer, Integer> freq = new HashMap<>();
        for (int i = 0; i < n; i++) {
            int x = Integer.parseInt(tok[i]);   // parse each token to int
            freq.merge(x, 1, Integer::sum);     // count it
        }
        System.out.println("BufferedReader -> freq map: " + freq); // {2=1, 4=2, 8=2}

        // Reading a single int, or many tokens across lines, with a StreamTokenizer
        // (fastest for huge numeric input — good to know for tight OA limits):
        //   StreamTokenizer st = new StreamTokenizer(br);
        //   st.nextToken(); int value = (int) st.nval;

        // ---- Scanner (simpler to write, slower — fine for small input) ----
        // REAL version:
        //   Scanner sc = new Scanner(System.in);
        //   int count = sc.nextInt();
        //   Map<Integer,Integer> f = new HashMap<>();
        //   for (int i = 0; i < count; i++) f.merge(sc.nextInt(), 1, Integer::sum);
        //
        // DEMO on the same sample string:
        Scanner sc = new Scanner("3\n7 7 9");
        int count = sc.nextInt();
        Map<Integer, Integer> f = new HashMap<>();
        for (int i = 0; i < count; i++) f.merge(sc.nextInt(), 1, Integer::sum);
        System.out.println("Scanner        -> freq map: " + f); // {7=2, 9=1}
        sc.close();

        System.out.println("\nRule of thumb: BufferedReader/StreamTokenizer for big input, "
                + "Scanner for quick-and-simple.");
    }
}

/* ------------------------------------------------------------
 * Custom key example: to use YOUR object as a HashMap key,
 * override BOTH equals() and hashCode(). Otherwise lookups fail.
 * ------------------------------------------------------------ */
class Point {
    final int x, y;
    Point(int x, int y) { this.x = x; this.y = y; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Point)) return false;
        Point p = (Point) o;
        return x == p.x && y == p.y;
    }

    @Override
    public int hashCode() {
        return Objects.hash(x, y);   // combine fields into one hash
    }
}