'use client'

import { Card } from '@/components/ui/card'
import { Tabs, TabsContent, TabsList, TabsTrigger } from '@/components/ui/tabs'
import { Alert, AlertDescription } from '@/components/ui/alert'
import { ArrowLeft, AlertTriangle, Bug, Lightbulb, CheckCircle } from 'lucide-react'
import Link from 'next/link'

export default function EdgeCases() {
  return (
    <div className="min-h-screen bg-background">
      <nav className="sticky top-0 z-50 bg-background/95 backdrop-blur border-b border-border">
        <div className="max-w-7xl mx-auto px-4 py-4">
          <Link href="/" className="flex items-center gap-2 text-primary hover:opacity-80">
            <ArrowLeft className="w-5 h-5" />
            Back to Home
          </Link>
        </div>
      </nav>

      <div className="max-w-7xl mx-auto px-4 py-12">
        <h1 className="text-5xl font-bold mb-4">Java Edge Cases & Debugging</h1>
        <p className="text-xl text-muted-foreground mb-12">Real-world gotchas, pitfalls, and how to solve them</p>

        <Tabs defaultValue="memory" className="w-full">
          <TabsList className="grid w-full grid-cols-4 mb-8">
            <TabsTrigger value="memory">Memory Issues</TabsTrigger>
            <TabsTrigger value="concurrency">Concurrency</TabsTrigger>
            <TabsTrigger value="types">Type Edge Cases</TabsTrigger>
            <TabsTrigger value="debugging">Debugging Tips</TabsTrigger>
          </TabsList>

          {/* MEMORY ISSUES */}
          <TabsContent value="memory" className="space-y-6">
            <Card className="p-8 border-border">
              <h2 className="text-3xl font-bold mb-6">Memory Issues & Leaks</h2>
              
              <div className="space-y-8">
                <div className="border-b border-border pb-8">
                  <h3 className="text-2xl font-bold mb-4 text-destructive">Issue: Memory Leak in Event Listeners</h3>
                  
                  <div className="space-y-4">
                    <div className="bg-card border border-border p-4 rounded">
                      <h4 className="font-semibold text-sm mb-3">The Problem</h4>
                      <code className="text-xs bg-muted p-3 block rounded font-mono overflow-auto">
{`public class Window {
  private List<Listener> listeners = new ArrayList<>();
  
  public void addListener(Listener l) {
    listeners.add(l);  // ← Added but never removed!
  }
  
  // No removeListener() method!
}

// Usage in application:
class MyClass {
  public MyClass(Window window) {
    window.addListener(new Listener() {
      public void onEvent() {
        System.out.println("Event: " + MyClass.this);
      }
    });
  }
}

Timeline:
1. Create Window w = new Window()
2. Create 1000 MyClass instances
3. Each adds anonymous listener to window
4. Each listener holds reference to outer MyClass
5. Close all MyClass instances
6. Listeners in window still reference them!
7. MyClass objects never garbage collected
8. Memory leak: 1000 objects permanently in memory

Result: window.listeners.size() = 1000
        All 1000 MyClass objects in heap permanently!`}
                      </code>
                    </div>

                    <div className="bg-card border border-border p-4 rounded">
                      <h4 className="font-semibold text-sm mb-3 text-green-600">The Solution</h4>
                      <code className="text-xs bg-muted p-3 block rounded font-mono overflow-auto">
{`public class Window {
  private List<Listener> listeners = new ArrayList<>();
  
  public void addListener(Listener l) {
    listeners.add(l);
  }
  
  public void removeListener(Listener l) {  // ← Add this!
    listeners.remove(l);
  }
  
  // Or use weak references:
  private List<WeakReference<Listener>> weakListeners = 
    new ArrayList<>();
}

// Better: Use event bus with weak subscribers
EventBus.subscribe(MyClass.class, event -> { ... });
// Automatically removes when MyClass is garbage collected`}
                      </code>
                    </div>
                  </div>
                </div>

                <div className="border-b border-border pb-8">
                  <h3 className="text-2xl font-bold mb-4 text-destructive">Issue: Circular References with Parent-Child</h3>
                  
                  <div className="space-y-4">
                    <div className="bg-card border border-border p-4 rounded">
                      <code className="text-xs bg-muted p-3 block rounded font-mono overflow-auto">
{`class Node {
  Node parent;
  List<Node> children;
  
  public Node(Node parent) {
    this.parent = parent;
    this.children = new ArrayList<>();
    if (parent != null) {
      parent.children.add(this);  // ← Back reference!
    }
  }
}

Tree:
    Root (null parent)
    /    \\
  Child1  Child2
  
When you delete:
Node root = createTree();
root = null;  // Try to delete

Does it get collected?
YES, because GC uses reachability, not reference counting.
All nodes unreachable → collected together.

But if you keep reference to deep child:
Node root = createTree();
Node deepChild = root.children.get(0).children.get(0);
root = null;  // Root deleted

deepChild still references:
  deepChild → parent → parent → root
  
So entire tree stays in memory!

Solution: When deleting, explicitly cut references:
deepChild.parent = null;
List<Node> toDelete = new ArrayList<>(root.children);
for (Node child : toDelete) {
  child.parent = null;  // Cut back reference
}
root.children.clear();
root = null;`}
                      </code>
                    </div>
                  </div>
                </div>

                <div>
                  <h3 className="text-2xl font-bold mb-4 text-destructive">Issue: String Pool Explosion</h3>
                  
                  <div className="space-y-4">
                    <Alert className="border-destructive/50 bg-destructive/10">
                      <AlertTriangle className="h-4 w-4" />
                      <AlertDescription>
                        <strong>Problem:</strong> Calling intern() on many unique strings fills String Pool in Metaspace, causing OutOfMemoryError
                      </AlertDescription>
                    </Alert>

                    <div className="bg-card border border-border p-4 rounded">
                      <code className="text-xs bg-muted p-3 block rounded font-mono overflow-auto">
{`// BAD: Don't do this!
for (int i = 0; i < 1000000; i++) {
  String unique = "String_" + i;
  unique.intern();  // ← Adds to pool!
}

Result: 1M strings in String Pool
        Pool fills Metaspace (off-heap native memory)
        → OutOfMemoryError: Metaspace

String pool is permanent (not GC'd by normal GC)!

Diagnostic:
jmap -permgen <PID>  // Check Metaspace

Solution:
1. Don't intern dynamically generated strings
2. Only intern hardcoded literals compiler creates
3. Use regular String objects in collections
4. If caching needed, use bounded WeakHashMap:

Map<String, String> cache = new WeakHashMap<>(capacity);
String s1 = cache.get(key);  // GC can collect if needed`}
                      </code>
                    </div>
                  </div>
                </div>
              </div>
            </Card>
          </TabsContent>

          {/* CONCURRENCY */}
          <TabsContent value="concurrency" className="space-y-6">
            <Card className="p-8 border-border">
              <h2 className="text-3xl font-bold mb-6">Concurrency Edge Cases</h2>
              
              <div className="space-y-8">
                <div className="border-b border-border pb-8">
                  <h3 className="text-2xl font-bold mb-4 text-destructive">Issue: Double-Checked Locking</h3>
                  
                  <div className="space-y-4">
                    <div className="bg-card border border-border p-4 rounded">
                      <h4 className="font-semibold text-sm mb-3">The Broken Pattern</h4>
                      <code className="text-xs bg-muted p-3 block rounded font-mono overflow-auto">
{`// BROKEN: Don't do this!
class Singleton {
  private static Singleton instance;
  
  public static Singleton getInstance() {
    if (instance == null) {  // ← Check 1
      synchronized(Singleton.class) {
        if (instance == null) {  // ← Check 2
          instance = new Singleton();
        }
      }
    }
    return instance;
  }
}

Why it's broken:
1. Thread A: passes first check (instance == null)
2. Thread B: passes first check (instance == null)
3. Thread A: acquires lock, creates instance
4. Thread A: releases lock
5. Thread B: acquires lock, creates ANOTHER instance!
6. Result: Two instances exist!

Also: Instruction reordering can cause partially initialized object
      Thread C might see non-null instance but uninitialized fields!`}
                      </code>
                    </div>

                    <div className="bg-card border border-border p-4 rounded">
                      <h4 className="font-semibold text-sm mb-3 text-green-600">The Fix</h4>
                      <code className="text-xs bg-muted p-3 block rounded font-mono overflow-auto">
{`// CORRECT: Eager initialization
class Singleton {
  private static final Singleton INSTANCE = new Singleton();
  
  public static Singleton getInstance() {
    return INSTANCE;
  }
}

// OR: Bill Pugh Singleton (lazy + thread-safe)
class Singleton {
  private Singleton() {}
  
  private static class LazyHolder {
    static final Singleton INSTANCE = new Singleton();
  }
  
  public static Singleton getInstance() {
    return LazyHolder.INSTANCE;
  }
}

// OR: volatile + double-check (Java 5+)
class Singleton {
  private static volatile Singleton instance;
  
  public static Singleton getInstance() {
    if (instance == null) {
      synchronized(Singleton.class) {
        if (instance == null) {
          instance = new Singleton();  // volatile ensures visibility
        }
      }
    }
    return instance;
  }
}`}
                      </code>
                    </div>
                  </div>
                </div>

                <div className="border-b border-border pb-8">
                  <h3 className="text-2xl font-bold mb-4 text-destructive">Issue: ConcurrentModificationException</h3>
                  
                  <div className="space-y-4">
                    <div className="bg-card border border-border p-4 rounded">
                      <h4 className="font-semibold text-sm mb-3">The Problem</h4>
                      <code className="text-xs bg-muted p-3 block rounded font-mono overflow-auto">
{`List<String> list = new ArrayList<>();
list.add("A");
list.add("B");
list.add("C");

// WRONG:
for (String item : list) {
  if (item.equals("B")) {
    list.remove(item);  // ← ConcurrentModificationException!
  }
}

Why: Iterator is modifying underlying list while iterating
     Iterator thinks structure changed, throws exception

// CORRECT:
// Option 1: Iterator's remove
Iterator<String> it = list.iterator();
while (it.hasNext()) {
  String item = it.next();
  if (item.equals("B")) {
    it.remove();  // ← Safe!
  }
}

// Option 2: removeIf
list.removeIf(item -> item.equals("B"));

// Option 3: Create copy for iteration
for (String item : new ArrayList<>(list)) {
  if (item.equals("B")) {
    list.remove(item);  // Safe (iterating copy)
  }
}`}
                      </code>
                    </div>
                  </div>
                </div>

                <div>
                  <h3 className="text-2xl font-bold mb-4 text-destructive">Issue: Visibility Problems (Memory Barriers)</h3>
                  
                  <div className="space-y-4">
                    <div className="bg-card border border-border p-4 rounded">
                      <code className="text-xs bg-muted p-3 block rounded font-mono overflow-auto">
{`class Visibility {
  private static int x = 0;
  private static int y = 0;
  
  public static void main(String[] args) throws Exception {
    Thread t1 = new Thread(() -> {
      x = 1;
      y = 2;
    });
    
    Thread t2 = new Thread(() -> {
      System.out.println(y + ", " + x);
    });
    
    t1.start();
    t2.start();
  }
}

Possible outputs (due to caching/reordering):
0, 0  // Neither assignment visible
2, 0  // y visible, x not
2, 1  // Both visible
0, 1  // x visible, y not (reordered!)

CPU caches each variable separately!

Solution: Use volatile
private static volatile int x = 0;
private static volatile int y = 0;

Now:
- volatile variable reads before execute
- volatile variable writes after execute
- Creates memory barrier
- Guarantees visibility
- Prevents reordering`}
                      </code>
                    </div>
                  </div>
                </div>
              </div>
            </Card>
          </TabsContent>

          {/* TYPE EDGE CASES */}
          <TabsContent value="types" className="space-y-6">
            <Card className="p-8 border-border">
              <h2 className="text-3xl font-bold mb-6">Type System Edge Cases</h2>
              
              <div className="space-y-8">
                <div className="border-b border-border pb-8">
                  <h3 className="text-2xl font-bold mb-4 text-destructive">Issue: Integer Division Trap</h3>
                  
                  <div className="space-y-4">
                    <div className="bg-card border border-border p-4 rounded">
                      <code className="text-xs bg-muted p-3 block rounded font-mono overflow-auto">
{`// WRONG: Integer division
int percentage = (5 / 100) * 100;
// Step 1: 5 / 100 = 0 (integer division, no remainder)
// Step 2: 0 * 100 = 0
// Result: 0 (WRONG!)

// CORRECT:
double percentage = (5.0 / 100) * 100;  // 5.0
int percentage = (5 * 100) / 100;  // Multiply first
int percentage = Math.round(5 * 100.0 / 100);

// Another classic:
int result = 1 / 2;  // 0 (int division)
double result = 1 / 2.0;  // 0.5 (double division)
double result = 1.0 / 2.0;  // 0.5`}
                      </code>
                    </div>
                  </div>
                </div>

                <div className="border-b border-border pb-8">
                  <h3 className="text-2xl font-bold mb-4 text-destructive">Issue: == vs equals()</h3>
                  
                  <div className="space-y-4">
                    <div className="bg-card border border-border p-4 rounded">
                      <code className="text-xs bg-muted p-3 block rounded font-mono overflow-auto">
{`// WRONG:
Integer a = 128;
Integer b = 128;
System.out.println(a == b);  // false! (cached only -128..127)

Integer c = 100;
Integer d = 100;
System.out.println(c == d);  // true (both cached)

// CORRECT:
System.out.println(a.equals(b));  // true

// Strings:
String s1 = new String("Hello");
String s2 = new String("Hello");
System.out.println(s1 == s2);  // false (different objects)
System.out.println(s1.equals(s2));  // true (same content)

// Arrays:
int[] arr1 = {1, 2, 3};
int[] arr2 = {1, 2, 3};
System.out.println(arr1 == arr2);  // false (different objects)
System.out.println(Arrays.equals(arr1, arr2));  // true`}
                      </code>
                    </div>
                  </div>
                </div>

                <div>
                  <h3 className="text-2xl font-bold mb-4 text-destructive">Issue: Null Reference Exceptions</h3>
                  
                  <div className="space-y-4">
                    <div className="bg-card border border-border p-4 rounded">
                      <h4 className="font-semibold text-sm mb-3">Common NPE Patterns</h4>
                      <code className="text-xs bg-muted p-3 block rounded font-mono overflow-auto">
{`// Pattern 1: Method return value
String name = getName();  // Could return null
int len = name.length();  // ← NPE if null

// Pattern 2: Array access
Object[] arr = getArray();  // Could be null
arr[0].toString();  // ← NPE if arr is null

// Pattern 3: Chain calls
User user = getUser();  // Could be null
String email = user.getProfile().getEmail();  // NPE at any step

// Solutions:
// Option 1: Check before use
if (name != null) {
  int len = name.length();
}

// Option 2: Use Optional (Java 8+)
Optional.ofNullable(getName())
  .map(String::length)
  .ifPresent(System.out::println);

// Option 3: Use Objects utility
import java.util.Objects;
String name = Objects.requireNonNull(getName(), "Name required");

// Option 4: Safe navigation (use defensively)
String email = user != null && user.getProfile() != null
  ? user.getProfile().getEmail()
  : null;`}
                      </code>
                    </div>
                  </div>
                </div>
              </div>
            </Card>
          </TabsContent>

          {/* DEBUGGING TIPS */}
          <TabsContent value="debugging" className="space-y-6">
            <Card className="p-8 border-border">
              <h2 className="text-3xl font-bold mb-6">Debugging Tips & Tools</h2>
              
              <div className="space-y-6">
                <div>
                  <h3 className="text-2xl font-bold mb-4 text-primary">JVM Command-Line Debugging</h3>
                  <div className="bg-card border border-border p-4 rounded">
                    <code className="text-xs bg-muted p-3 block rounded font-mono overflow-auto">
{`# Memory issues:
jstat -gc -h10 <PID> 1000  # Live GC stats every 1s
jstat -gccause <PID> 1000  # What triggered GC?
jmap -heap <PID>           # Heap summary
jmap -histo <PID> | head   # Top objects by size

# Memory leak detection:
jmap -dump:live,format=b,file=heap.bin <PID>
jhat heap.bin  # Analyze heap dump

# Thread issues:
jstack <PID>  # Thread dumps (deadlock detection!)
jcmd <PID> Thread.print

# Performance profiling:
jfr start -name myrecording jdk.SocketWrite:enabled=true <PID>
jfr dump -name myrecording -output recording.jfr <PID>

# Detailed logging:
java -XX:+PrintGCDetails -XX:+PrintGCDateStamps \\
     -Xloggc:gc.log MyApp

# Exception breakpoint in IDE:
1. Eclipse/IntelliJ: Run → View Breakpoints
2. Right-click → Add Java Exception Breakpoint
3. Type exception name
4. Suspend when thrown
5. Debug, catches all throws of that exception`}
                    </code>
                  </div>
                </div>

                <div>
                  <h3 className="text-2xl font-bold mb-4 text-primary">Finding Memory Leaks</h3>
                  <div className="bg-card border border-border p-4 rounded">
                    <code className="text-xs bg-muted p-3 block rounded font-mono overflow-auto">
{`# Step 1: Identify leak exists
jstat -gc <PID> 1000
# Watch Old Gen (OC, OU columns)
# If OU keeps growing → likely leak

# Step 2: Capture heap dump
jmap -dump:live,format=b,file=heap.bin <PID>

# Step 3: Analyze with tools
# Option A: JProfiler (commercial, best UI)
# Option B: YourKit (commercial)
# Option C: Eclipse MAT (free, open-source)
# Option D: JHat (built-in, basic)

jhat heap.bin
# Accessible at http://localhost:7000

# Step 4: In analysis tool:
1. Find largest objects (by total memory)
2. Analyze reference chain (what holds references?)
3. Find unexpected retention paths
4. Example: "LinkedList still holding 1M objects?"
   → Someone forgot to clear() it

# Common retention patterns to search:
- ThreadLocal (thread-specific storage)
- Static collections (HashMap, List)
- Listener/Observer lists
- Caches without eviction`}
                    </code>
                  </div>
                </div>

                <div>
                  <h3 className="text-2xl font-bold mb-4 text-primary">GC Tuning for Problems</h3>
                  <div className="space-y-3">
                    <div className="bg-card border border-border p-4 rounded">
                      <h4 className="font-semibold text-sm mb-2 text-destructive">Problem: Full GC happening too frequently</h4>
                      <code className="text-xs bg-muted p-2 block rounded font-mono">
{`# Diagnose:
jstat -gccause <PID> 1000
# Look for "Full GC (Ergonomics)" or "Full GC (System)"

# Solutions:
1. Increase heap: java -Xmx8g (was 4g)
2. Increase old gen ratio: -XX:NewRatio=3
3. Check for memory leaks: jmap -histo

# Monitor fix:
jstat -gc <PID> 1000  # Should see fewer full GCs`}
                      </code>
                    </div>

                    <div className="bg-card border border-border p-4 rounded">
                      <h4 className="font-semibold text-sm mb-2 text-destructive">Problem: GC pause time too high (&gt;100ms)</h4>
                      <code className="text-xs bg-muted p-2 block rounded font-mono">
{`# Diagnose:
java -XX:+PrintGCDetails -Xloggc:gc.log MyApp
# grep -E "GC|pause" gc.log

# Solutions:
1. Switch to low-pause GC:
   java -XX:+UseG1GC  (Java 7+)
   java -XX:+UseZGC   (Java 11+, experimental)

2. Reduce pause time threshold:
   -XX:MaxGCPauseMillis=50  (G1GC tries to keep pauses &lt; 50ms)

3. Reduce old gen size (fewer objects to collect):
   -XX:NewRatio=1 (1:1 young:old instead of 1:2)`}
                      </code>
                    </div>
                  </div>
                </div>
              </div>
            </Card>
          </TabsContent>
        </Tabs>

        <div className="mt-12">
          <Link href="/" className="inline-flex items-center gap-2 text-primary hover:opacity-80">
            <ArrowLeft className="w-5 h-5" />
            Back to Home
          </Link>
        </div>
      </div>
    </div>
  )
}
