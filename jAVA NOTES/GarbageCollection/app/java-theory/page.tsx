'use client'

import { Card } from '@/components/ui/card'
import { Tabs, TabsContent, TabsList, TabsTrigger } from '@/components/ui/tabs'
import { Alert, AlertDescription } from '@/components/ui/alert'
import { ArrowLeft, AlertTriangle, CheckCircle, Lightbulb } from 'lucide-react'
import Link from 'next/link'

export default function JavaTheory() {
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
        <h1 className="text-5xl font-bold mb-4">Java Fundamentals: Deep Theory</h1>
        <p className="text-xl text-muted-foreground mb-12">From basics to edge cases with complete explanations</p>

        <Tabs defaultValue="datatypes" className="w-full">
          <TabsList className="grid w-full grid-cols-5 mb-8">
            <TabsTrigger value="datatypes">Data Types</TabsTrigger>
            <TabsTrigger value="memory">Memory</TabsTrigger>
            <TabsTrigger value="strings">Strings</TabsTrigger>
            <TabsTrigger value="exceptions">Exceptions</TabsTrigger>
            <TabsTrigger value="advanced">Advanced</TabsTrigger>
          </TabsList>

          {/* DATA TYPES */}
          <TabsContent value="datatypes" className="space-y-6">
            <Card className="p-8 border-border">
              <h2 className="text-3xl font-bold mb-6">1. Primitive vs Reference Types</h2>
              
              <div className="space-y-6">
                <div>
                  <h3 className="text-xl font-semibold mb-3 text-primary">Core Theory</h3>
                  <div className="bg-primary/10 p-4 rounded-lg space-y-3">
                    <div>
                      <h4 className="font-semibold text-sm mb-2">Primitive Types (8 total)</h4>
                      <div className="grid grid-cols-2 gap-2 text-sm">
                        <div className="bg-card p-2 rounded border border-border">
                          <strong>Logical:</strong> boolean
                        </div>
                        <div className="bg-card p-2 rounded border border-border">
                          <strong>Character:</strong> char
                        </div>
                        <div className="bg-card p-2 rounded border border-border">
                          <strong>Integer:</strong> byte, short, int, long
                        </div>
                        <div className="bg-card p-2 rounded border border-border">
                          <strong>Floating:</strong> float, double
                        </div>
                      </div>
                      <p className="text-xs mt-3">Stored directly on STACK. Contain actual values.</p>
                    </div>
                  </div>
                </div>

                <div>
                  <h3 className="text-xl font-semibold mb-3 text-primary">Memory Storage Comparison</h3>
                  <div className="bg-card border border-border p-4 rounded">
                    <code className="text-xs bg-muted p-3 block rounded font-mono overflow-auto">
{`PRIMITIVE TYPE (int):
Stack Memory:  [variable name: x] [value: 42]
                                    ↑
                                Stored directly

REFERENCE TYPE (String):
Stack Memory:  [variable name: str] [address: 0x1A2B3C]
                                      ↓
Heap Memory:   [0x1A2B3C] "Hello" (actual data)


DECLARATION vs INSTANTIATION:
int x = 5;              // Primitive: full declaration
String s = null;        // Reference: only reference on stack
String s = new String("Hi");  // Now points to heap data


WHY IT MATTERS:
int a = 5;
int b = a;  // b = 5 (copy of VALUE)
b = 10;     // a still 5 (independent)

String s1 = "Hi";
String s2 = s1;  // s2 points to SAME object
s2.length();     // Both see same string
(But strings are immutable, so can't modify anyway!)`}
                    </code>
                  </div>
                </div>

                <div>
                  <h3 className="text-xl font-semibold mb-3 text-primary">Autoboxing & Unboxing (Java 5+)</h3>
                  <div className="space-y-3">
                    <div className="bg-card border border-border p-4 rounded">
                      <h4 className="font-semibold text-sm mb-2">What is it?</h4>
                      <p className="text-xs mb-3">Automatic conversion between primitive and wrapper classes</p>
                      <code className="text-xs bg-muted p-2 block rounded font-mono">
{`AUTOBOXING (primitive → object):
Integer obj = 5;  // Automatically: new Integer(5)

UNBOXING (object → primitive):
int x = obj;      // Automatically: obj.intValue()`}
                      </code>
                    </div>

                    <Alert className="border-destructive/50 bg-destructive/10">
                      <AlertTriangle className="h-4 w-4" />
                      <AlertDescription>
                        <strong>Edge Case: NullPointerException</strong>
                        <code className="text-xs bg-muted p-2 block rounded font-mono mt-2">
{`Integer obj = null;
int x = obj;  // ← NullPointerException!
              // obj.intValue() throws NPE`}
                        </code>
                      </AlertDescription>
                    </Alert>

                    <div className="bg-accent/10 p-4 rounded-lg">
                      <h4 className="font-semibold text-sm mb-2">Performance Cost</h4>
                      <p className="text-xs">Each autobox = object allocation on heap! Can be expensive in loops:</p>
                      <code className="text-xs bg-muted p-2 block rounded font-mono mt-2">
{`List<Integer> list = new ArrayList<>();
for (int i = 0; i < 1000000; i++) {
  list.add(i);  // ← 1M autobox operations!
                // Creates 1M Integer objects on heap
}

// Better: use primitive collection
IntList list = new IntArrayList();
for (int i = 0; i < 1000000; i++) {
  list.add(i);  // No allocation, just primitive int`}
                      </code>
                    </div>
                  </div>
                </div>

                <div>
                  <h3 className="text-xl font-semibold mb-3 text-primary">Type Casting</h3>
                  <div className="space-y-3">
                    <div className="bg-card border border-border p-4 rounded">
                      <h4 className="font-semibold text-sm mb-2">Implicit Casting (Widening)</h4>
                      <p className="text-xs mb-2">No data loss, happens automatically</p>
                      <code className="text-xs bg-muted p-2 block rounded font-mono">
{`int x = 5;
double d = x;  // Automatic: 5 → 5.0 (no loss)

// Direction (smaller capacity → larger capacity):
byte → short → int → long → float → double`}
                      </code>
                    </div>

                    <div className="bg-card border border-border p-4 rounded">
                      <h4 className="font-semibold text-sm mb-2">Explicit Casting (Narrowing)</h4>
                      <p className="text-xs mb-2">Potential data loss, must be explicit</p>
                      <code className="text-xs bg-muted p-2 block rounded font-mono">
{`double d = 5.9;
int x = (int) d;  // Required! Result: 5 (loses .9)

long big = 300L;
byte b = (byte) big;  // 300 → wraps to 44 (overflow!)
                      // 300 % 256 = 44`}
                      </code>
                    </div>

                    <Alert className="border-destructive/50 bg-destructive/10">
                      <AlertTriangle className="h-4 w-4" />
                      <AlertDescription>
                        <strong>Overflow Gotcha:</strong>
                        <code className="text-xs bg-muted p-2 block rounded font-mono mt-2">
{`int x = Integer.MAX_VALUE;  // 2147483647
x = x + 1;  // ← Wraps to Integer.MIN_VALUE (-2147483648)
            // No exception! Silent overflow!`}
                        </code>
                      </AlertDescription>
                    </Alert>
                  </div>
                </div>
              </div>
            </Card>
          </TabsContent>

          {/* MEMORY */}
          <TabsContent value="memory" className="space-y-6">
            <Card className="p-8 border-border">
              <h2 className="text-3xl font-bold mb-6">2. Stack vs Heap Memory</h2>
              
              <div className="space-y-6">
                <div>
                  <h3 className="text-xl font-semibold mb-3 text-primary">Fundamental Differences</h3>
                  <div className="overflow-x-auto">
                    <table className="w-full text-xs">
                      <thead>
                        <tr className="border-b border-border">
                          <th className="text-left py-2 px-2">Aspect</th>
                          <th className="text-left py-2 px-2">Stack</th>
                          <th className="text-left py-2 px-2">Heap</th>
                        </tr>
                      </thead>
                      <tbody>
                        <tr className="border-b border-border/50">
                          <td className="py-2 px-2"><strong>Storage</strong></td>
                          <td className="py-2 px-2">Primitives, references</td>
                          <td className="py-2 px-2">Objects (all data)</td>
                        </tr>
                        <tr className="border-b border-border/50">
                          <td className="py-2 px-2"><strong>Lifecycle</strong></td>
                          <td className="py-2 px-2">LIFO (scope-based)</td>
                          <td className="py-2 px-2">Until GC collects</td>
                        </tr>
                        <tr className="border-b border-border/50">
                          <td className="py-2 px-2"><strong>Thread Access</strong></td>
                          <td className="py-2 px-2">Per-thread (isolated)</td>
                          <td className="py-2 px-2">All threads (shared)</td>
                        </tr>
                        <tr className="border-b border-border/50">
                          <td className="py-2 px-2"><strong>Speed</strong></td>
                          <td className="py-2 px-2">Very fast (bump pointer)</td>
                          <td className="py-2 px-2">Slower (GC overhead)</td>
                        </tr>
                        <tr className="border-b border-border/50">
                          <td className="py-2 px-2"><strong>Size</strong></td>
                          <td className="py-2 px-2">~1MB per thread</td>
                          <td className="py-2 px-2">Gigabytes</td>
                        </tr>
                        <tr>
                          <td className="py-2 px-2"><strong>Overflow</strong></td>
                          <td className="py-2 px-2">StackOverflow</td>
                          <td className="py-2 px-2">OutOfMemory</td>
                        </tr>
                      </tbody>
                    </table>
                  </div>
                </div>

                <div>
                  <h3 className="text-xl font-semibold mb-3 text-primary">Visual Example</h3>
                  <div className="bg-card border border-border p-4 rounded">
                    <code className="text-xs bg-muted p-3 block rounded font-mono overflow-auto">
{`public class MemoryExample {
  public static void main(String[] args) {
    int age = 30;              // Stack
    String name = "John";      // name ref on Stack, data on Heap
    User user = new User("Alice", 25);  // user ref on Stack
  }
}

MEMORY LAYOUT:

STACK (Thread: main)          HEAP
┌──────────────────────┐      ┌────────────────────────┐
│ age: 30              │      │ String "John" @0x1000  │
│ name: 0x1000 ───────┼──→   │ (ref data)             │
│ user: 0x2000 ───────┼──→   │                        │
│                      │      │ User {                 │
│                      │      │   name: 0x3000         │
│                      │      │   age: 25              │
│                      │      │ } @0x2000              │
│                      │      │                        │
│                      │      │ String "Alice" @0x3000│
│                      │      │ (ref data)             │
└──────────────────────┘      └────────────────────────┘

KEY INSIGHT:
- Stack: ONLY references and primitives
- Heap: ONLY object data (what references point to)
- When method ends: Stack cleared (age, name, user gone!)
- Objects on Heap: Still exist until GC collects them`}
                    </code>
                  </div>
                </div>

                <div>
                  <h3 className="text-xl font-semibold mb-3 text-primary">Edge Case: Escape Analysis</h3>
                  <div className="bg-accent/10 p-4 rounded-lg">
                    <h4 className="font-semibold text-sm mb-3">Modern JVM Optimization</h4>
                    <p className="text-xs mb-3">JVM can sometimes allocate objects on STACK instead of heap if they don't escape!</p>
                    <code className="text-xs bg-muted p-3 block rounded font-mono">
{`// ESCAPE ANALYSIS:
public void method() {
  Point p = new Point(1, 2);  // Created here
  int result = p.x + p.y;     // Used only locally
  // p doesn't escape method → JVM may allocate on STACK!
  
  return result;
}

public Point getPoint() {
  Point p = new Point(1, 2);
  return p;  // p ESCAPES! (returned to caller)
            // Must allocate on HEAP
}`}
                    </code>
                  </div>
                </div>

                <div>
                  <h3 className="text-xl font-semibold mb-3 text-primary">StackOverflowError vs OutOfMemoryError</h3>
                  <div className="grid gap-3">
                    <div className="bg-card border border-border p-4 rounded">
                      <h4 className="font-semibold text-sm mb-2 text-destructive">StackOverflowError</h4>
                      <code className="text-xs bg-muted p-2 block rounded font-mono">
{`public void recursion() {
  recursion();  // No base case!
}

// Causes: Stack fills with return addresses
// Each call adds frame to stack
// After ~10,000 calls on typical JVM
// → StackOverflowError

Stack after N calls:
Frame N: method() at line 5
Frame N-1: method() at line 5
Frame N-2: method() at line 5
... (10,000 frames!)
[STACK FULL] StackOverflowError`}
                      </code>
                    </div>

                    <div className="bg-card border border-border p-4 rounded">
                      <h4 className="font-semibold text-sm mb-2 text-destructive">OutOfMemoryError: Java Heap Space</h4>
                      <code className="text-xs bg-muted p-2 block rounded font-mono">
{`List<byte[]> list = new ArrayList<>();
while (true) {
  list.add(new byte[1024 * 1024]);  // Add 1MB each iteration
  // Eventually heap fills
}

Causes: Too many objects created, GC can't keep up
- Memory leak
- Object pooling gone wrong
- Legitimate high memory usage

Result: → OutOfMemoryError: Java heap space`}
                      </code>
                    </div>
                  </div>
                </div>
              </div>
            </Card>
          </TabsContent>

          {/* STRINGS */}
          <TabsContent value="strings" className="space-y-6">
            <Card className="p-8 border-border">
              <h2 className="text-3xl font-bold mb-6">3. Strings: Immutability & Performance</h2>
              
              <div className="space-y-6">
                <div>
                  <h3 className="text-xl font-semibold mb-3 text-primary">String Immutability (Fundamental)</h3>
                  <div className="bg-primary/10 p-4 rounded-lg">
                    <p className="text-sm font-semibold mb-3">Once created, a String cannot be changed.</p>
                    <code className="text-xs bg-muted p-3 block rounded font-mono overflow-auto">
{`String s = "Hello";
s = s + " World";

WHAT HAPPENS:
1. Create "Hello" @0x1000
2. Create " World" @0x2000
3. Create "Hello World" @0x3000 (NEW STRING!)
4. s now points to @0x3000
5. @0x1000 "Hello" unreachable → GC collects

MEMORY COST:
String original = "Hello";           // @0x1000
String modified = original + "!";    // @0x2000 (new object!)

// Objects are NOT modified in-place
// A NEW string is always created`}
                    </code>
                  </div>
                </div>

                <div>
                  <h3 className="text-xl font-semibold mb-3 text-primary">String Pool (Special Feature)</h3>
                  <div className="space-y-3">
                    <Alert className="border-primary/50 bg-primary/10">
                      <Lightbulb className="h-4 w-4" />
                      <AlertDescription>
                        <strong>Optimization:</strong> Identical string literals share the same object in String Pool
                      </AlertDescription>
                    </Alert>

                    <div className="bg-card border border-border p-4 rounded">
                      <code className="text-xs bg-muted p-3 block rounded font-mono overflow-auto">
{`STRING POOL (Special Heap Region for String Interning):

Literal Strings (Pooled):
String s1 = "Hello";    // @0x1000 in pool
String s2 = "Hello";    // @0x1000 (SAME object!)
s1 == s2  // true (same reference)

Constructor Strings (NOT Pooled):
String s3 = new String("Hello");  // @0x2000
String s4 = new String("Hello");  // @0x3000 (DIFFERENT!)
s3 == s4  // false (different objects)
s3.equals(s4)  // true (same content)

Concatenation (NOT Pooled):
String s5 = "Hello" + " World";  // NOT in pool
String s6 = "Hello" + " World";  // NEW object each time
s5 == s6  // false

Using intern() (Manual Pooling):
String s7 = new String("Hello").intern();  // Put in pool
String s8 = "Hello";
s7 == s8  // true (both point to pooled object)

PERFORMANCE IMPLICATION:
- Pooled strings save memory if many duplicates
- intern() is expensive: O(pool size) operation
- Don't overuse intern() - creates contention on pool lock`}
                      </code>
                    </div>
                  </div>
                </div>

                <div>
                  <h3 className="text-xl font-semibold mb-3 text-primary">String vs StringBuilder vs StringBuffer</h3>
                  <div className="bg-card border border-border p-4 rounded">
                    <h4 className="font-semibold text-sm mb-3">The Problem</h4>
                    <code className="text-xs bg-muted p-3 block rounded font-mono overflow-auto">
{`// INEFFICIENT: String concatenation in loop
String result = "";
for (int i = 0; i < 10000; i++) {
  result += i;  // ← Creates 10,000 new String objects!
}

Timeline:
i=0: result = "" + "0" = "0" (@0x1000)
i=1: result = "0" + "1" = "01" (@0x2000) [0x1000 garbage]
i=2: result = "01" + "2" = "012" (@0x3000) [0x2000 garbage]
...
i=9999: result = "0123...9998" + "9999" = "0123...9999"
        Creates 10,000 intermediate strings!
        GC workload: MASSIVE

Time: O(n²) - each concat is O(n) copy
Space: O(n²) - 10,000 objects created`}
                    </code>

                    <div className="mt-4 space-y-3">
                      <div className="bg-accent/10 p-3 rounded">
                        <h5 className="font-semibold text-sm mb-2">Solution: StringBuilder (Mutable)</h5>
                        <code className="text-xs bg-muted p-2 block rounded font-mono">
{`StringBuilder sb = new StringBuilder();
for (int i = 0; i < 10000; i++) {
  sb.append(i);  // ← Single object, mutable!
}
String result = sb.toString();

Time: O(n) - append is amortized O(1)
Space: O(n) - single StringBuilder object`}
                        </code>
                      </div>

                      <div className="bg-card border border-border p-3 rounded">
                        <h5 className="font-semibold text-sm mb-2">StringBuffer (Synchronized, older)</h5>
                        <p className="text-xs mb-2">Same as StringBuilder but thread-safe (slower)</p>
                        <code className="text-xs bg-muted p-2 block rounded font-mono">
{`StringBuffer sb = new StringBuffer();  // Thread-safe
for (int i = 0; i < 10000; i++) {
  sb.append(i);  // synchronized!
}

Modern alternative:
- Use StringBuilder in single thread
- Use ConcurrentStringBuilder or StringBuilder with locks if needed`}
                        </code>
                      </div>
                    </div>
                  </div>
                </div>

                <div>
                  <h3 className="text-xl font-semibold mb-3 text-primary">hashCode() & equals()</h3>
                  <div className="space-y-3">
                    <Alert className="border-primary/50 bg-primary/10">
                      <Lightbulb className="h-4 w-4" />
                      <AlertDescription>
                        <strong>Contract:</strong> If two objects are equal (equals() returns true), they MUST have the same hashCode().
                      </AlertDescription>
                    </Alert>

                    <div className="bg-card border border-border p-4 rounded">
                      <h4 className="font-semibold text-sm mb-3">Why This Matters</h4>
                      <code className="text-xs bg-muted p-3 block rounded font-mono overflow-auto">
{`// BAD: Violates contract
class Person {
  String name;
  int age;
  
  @Override
  public boolean equals(Object o) {
    Person p = (Person) o;
    return name.equals(p.name) && age == p.age;
  }
  
  // MISSING hashCode()! Uses Object.hashCode() (random)
}

Set<Person> set = new HashSet<>();
Person p1 = new Person("John", 30);
Person p2 = new Person("John", 30);

set.add(p1);
set.add(p2);

p1.equals(p2)  // true - same content!
p1.hashCode() == p2.hashCode()  // WRONG! false (different objects)

set.size()  // 2 (should be 1!)
            // Both added because hashCode differs
            // Even though equals() says they're same

// In HashMap/HashSet lookup:
1. Compute hash
2. Go to bucket
3. Loop through objects in bucket, check equals()
4. p1 and p2 hash to different buckets
5. Both stored! Violates Set contract`}
                      </code>

                      <div className="mt-4 bg-green-500/10 p-3 rounded">
                        <h5 className="font-semibold text-sm mb-2">CORRECT Implementation</h5>
                        <code className="text-xs bg-muted p-2 block rounded font-mono">
{`@Override
public int hashCode() {
  return Objects.hash(name, age);  // Same computation
}

@Override
public boolean equals(Object o) {
  if (!(o instanceof Person)) return false;
  Person p = (Person) o;
  return name.equals(p.name) && age == p.age;
}

Now:
p1.hashCode() == p2.hashCode()  // true
p1.equals(p2)  // true
set.size()  // 1 (correct!)`}
                        </code>
                      </div>
                    </div>
                  </div>
                </div>
              </div>
            </Card>
          </TabsContent>

          {/* EXCEPTIONS */}
          <TabsContent value="exceptions" className="space-y-6">
            <Card className="p-8 border-border">
              <h2 className="text-3xl font-bold mb-6">4. Exception Handling & Control Flow</h2>
              
              <div className="space-y-6">
                <div>
                  <h3 className="text-xl font-semibold mb-3 text-primary">Exception Hierarchy</h3>
                  <div className="bg-card border border-border p-4 rounded">
                    <code className="text-xs bg-muted p-3 block rounded font-mono overflow-auto">
{`                     Throwable (root)
                    /           \\
              Exception       Error
              /       \\         (JVM)
    Checked  Unchecked
            /           \\
    IOException  RuntimeException
    SQLException /  |  \\  | \\
            NullPointerException
            ArrayIndexOutOfBoundsException
            ClassCastException
            ArithmeticException

CHECKED EXCEPTIONS (Must catch or declare):
- Must declare with throws
- Compiler checks at compile time
- Examples: IOException, SQLException, FileNotFoundException

UNCHECKED EXCEPTIONS (Can ignore):
- Don't need to declare
- Subclass of RuntimeException
- Examples: NullPointerException, ArrayIndexOutOfBoundsException`}
                    </code>
                  </div>
                </div>

                <div>
                  <h3 className="text-xl font-semibold mb-3 text-primary">Try-Catch-Finally Execution Order</h3>
                  <div className="bg-card border border-border p-4 rounded">
                    <code className="text-xs bg-muted p-3 block rounded font-mono overflow-auto">
{`CASE 1: Normal execution (no exception)
try {
  line1();   // Executes
  line2();   // Executes
  return 5;  // ← QUEUED
}
catch (Exception e) {
  // NOT executed
}
finally {
  cleanup();  // ← Executes BEFORE return!
}
// Then return 5

Execution order: try → finally → return

CASE 2: Exception thrown
try {
  throw new Exception();  // ← Exception here
  line2();  // NOT executed (skipped)
}
catch (Exception e) {
  handle();  // Executes
  return 10; // ← QUEUED
}
finally {
  cleanup();  // ← Executes BEFORE return!
}
// Then return 10

Execution order: catch → finally → return

CASE 3: Exception in finally (rare!)
try {
  return 5;
}
finally {
  return 10;  // ← Overrides!
}
// Returns 10 (finally's return overrides try's return!)

CASE 4: Exception in catch & finally
try {
  throw new IOException("First");
}
catch (IOException e) {
  throw new RuntimeException("Second");  // ← New exception
}
finally {
  // Executes even though exception thrown
}
// Throws RuntimeException("Second")
// IOException gets suppressed!`}
                    </code>
                  </div>
                </div>

                <div>
                  <h3 className="text-xl font-semibold mb-3 text-primary">Custom Exceptions</h3>
                  <div className="bg-card border border-border p-4 rounded">
                    <h4 className="font-semibold text-sm mb-3">When to Create Custom Exceptions</h4>
                    <code className="text-xs bg-muted p-3 block rounded font-mono overflow-auto">
{`// BAD: Using generic Exception
public void transfer(Account from, Account to, double amount) 
  throws Exception {
  if (from.getBalance() < amount) {
    throw new Exception("Insufficient funds");  // Generic!
  }
}

// GOOD: Custom exception for domain
public class InsufficientFundsException extends Exception {
  private double deficit;
  
  public InsufficientFundsException(
    String message, double deficit) {
    super(message);
    this.deficit = deficit;
  }
  
  public double getDeficit() { return deficit; }
}

public void transfer(Account from, Account to, double amount) 
  throws InsufficientFundsException {
  if (from.getBalance() < amount) {
    double deficit = amount - from.getBalance();
    throw new InsufficientFundsException(
      "Insufficient funds: $" + deficit + " short",
      deficit
    );
  }
}

// Usage:
try {
  transfer(acc1, acc2, 1000);
} catch (InsufficientFundsException e) {
  log.error("Insufficient funds, deficit: " + e.getDeficit());
}`}
                    </code>
                  </div>
                </div>

                <div>
                  <h3 className="text-xl font-semibold mb-3 text-primary">Try-with-Resources (Java 7+)</h3>
                  <div className="space-y-3">
                    <p className="text-sm">Automatically closes resources implementing AutoCloseable</p>
                    <div className="bg-card border border-border p-4 rounded">
                      <code className="text-xs bg-muted p-3 block rounded font-mono overflow-auto">
{`// OLD WAY: Manual closing
InputStream in = null;
try {
  in = new FileInputStream("file.txt");
  // use in
} finally {
  if (in != null) {
    in.close();  // Manual!
  }
}

// NEW WAY: Try-with-resources
try (InputStream in = new FileInputStream("file.txt")) {
  // use in
}  // in.close() called automatically!

// Multiple resources:
try (InputStream in = new FileInputStream("in.txt");
     OutputStream out = new FileOutputStream("out.txt")) {
  // use both
}  // Both closed automatically (reverse order)

BENEFITS:
1. Cleaner code
2. Prevents resource leaks
3. Handles exceptions properly
4. Suppressed exceptions tracked`}
                      </code>
                    </div>
                  </div>
                </div>
              </div>
            </Card>
          </TabsContent>

          {/* ADVANCED */}
          <TabsContent value="advanced" className="space-y-6">
            <Card className="p-8 border-border">
              <h2 className="text-3xl font-bold mb-6">5. Advanced Topics</h2>
              
              <div className="space-y-8">
                <div className="border-b border-border pb-8">
                  <h3 className="text-2xl font-bold mb-4 text-primary">Static Keyword (Variables, Methods, Blocks)</h3>
                  
                  <div className="space-y-4">
                    <div className="bg-card border border-border p-4 rounded">
                      <h4 className="font-semibold text-sm mb-3">Static Variables (Class Variables)</h4>
                      <code className="text-xs bg-muted p-3 block rounded font-mono overflow-auto">
{`public class Counter {
  private static int count = 0;  // Shared by ALL instances!
  
  public Counter() {
    count++;
  }
  
  public static int getCount() {
    return count;
  }
}

Counter c1 = new Counter();  // count = 1
Counter c2 = new Counter();  // count = 2
Counter c3 = new Counter();  // count = 3

Counter.getCount();  // 3 (ALL instances share same count)
c1 and c2 and c3 all see count = 3!

Memory Layout:
Heap: [c1 object] [c2 object] [c3 object]
      Metaspace: [Counter class]
                 └─ static count = 3 (shared!)

Lifetime: Created when class loads, destroyed when class unloaded
Usually: JVM startup to shutdown (process lifetime)`}
                      </code>
                    </div>

                    <div className="bg-card border border-border p-4 rounded">
                      <h4 className="font-semibold text-sm mb-3">Static Initialization Block</h4>
                      <code className="text-xs bg-muted p-3 block rounded font-mono overflow-auto">
{`public class Initialization {
  static int x = 1;
  static int y;
  
  static {  // ← Static initializer block
    y = 2;
    System.out.println("Static block 1");
  }
  
  static {  // Multiple static blocks (executed in order)
    x = 3;
    System.out.println("Static block 2");
  }
  
  public static void main(String[] args) {
    System.out.println("Main");
  }
}

EXECUTION ORDER:
1. Class loaded
2. Static variables initialized: x = 1, y = uninitialized
3. Static block 1 runs: y = 2, print "Static block 1"
4. Static block 2 runs: x = 3, print "Static block 2"
5. main() runs: print "Main"

OUTPUT:
Static block 1
Static block 2
Main

TIMING: Happens ONCE per class, at class load time
NOT repeated for each instance!`}
                      </code>
                    </div>

                    <div className="bg-card border border-border p-4 rounded">
                      <h4 className="font-semibold text-sm mb-3">Instance Initialization Block</h4>
                      <code className="text-xs bg-muted p-3 block rounded font-mono overflow-auto">
{`public class Instance {
  private String name;
  
  {  // Instance initializer (not static)
    System.out.println("Instance block");
    name = "initialized";
  }
  
  public Instance() {
    System.out.println("Constructor");
  }
}

Instance inst = new Instance();

EXECUTION ORDER:
1. Instance block runs: print "Instance block", name = "initialized"
2. Constructor runs: print "Constructor"

OUTPUT:
Instance block
Constructor

TIMING: Happens BEFORE each constructor!
Each new instance → instance block runs first`}
                      </code>
                    </div>

                    <Alert className="border-destructive/50 bg-destructive/10">
                      <AlertTriangle className="h-4 w-4" />
                      <AlertDescription>
                        <strong>Edge Case: Class Initialization at Runtime</strong>
                        <code className="text-xs bg-muted p-2 block rounded font-mono mt-2">
{`public class Database {
  private static Connection conn;
  
  static {
    try {
      Class.forName("org.mysql.Driver");  // Load driver
      conn = DriverManager.getConnection(...);
    } catch (Exception e) {
      throw new ExceptionInInitializerError(e);
    }
  }
}

// First reference to Database → static block runs!
Database.getConnection();  // ← Causes static block execution

Problem: If static block throws exception:
ExceptionInInitializerError wraps the real exception
Class initialization fails permanently!`}
                        </code>
                      </AlertDescription>
                    </Alert>
                  </div>
                </div>

                <div className="border-b border-border pb-8">
                  <h3 className="text-2xl font-bold mb-4 text-primary">final, finally, finalize()</h3>
                  
                  <div className="grid gap-4">
                    <div className="bg-card border border-border p-4 rounded">
                      <h4 className="font-semibold text-sm mb-3 text-primary">final Keyword</h4>
                      <code className="text-xs bg-muted p-3 block rounded font-mono">
{`// 1. Final variable (immutable)
final int x = 5;
x = 10;  // ← Compile error!

// 2. Final method (cannot override)
class Parent {
  final void method() { }
}
class Child extends Parent {
  void method() { }  // ← Compile error!
}

// 3. Final class (cannot extend)
final class Immutable { }
class Child extends Immutable { }  // ← Compile error!`}
                      </code>
                    </div>

                    <div className="bg-card border border-border p-4 rounded">
                      <h4 className="font-semibold text-sm mb-3 text-primary">finally Block (Exception Handling)</h4>
                      <p className="text-xs mb-2">Discussed in Exceptions section above</p>
                    </div>

                    <div className="bg-card border border-border p-4 rounded">
                      <h4 className="font-semibold text-sm mb-3 text-destructive">finalize() Method (Deprecated)</h4>
                      <code className="text-xs bg-muted p-3 block rounded font-mono">
{`// Called by GC before object collection
// DEPRECATED as of Java 9 (unpredictable, performance issues)
protected void finalize() throws Throwable {
  super.finalize();
  // cleanup code (don't use!)
}

PROBLEMS:
1. Not guaranteed to be called
2. Timing unpredictable
3. Slows down GC
4. Can resurface objects (finalize() can reference 'this')

BETTER: Use try-with-resources or explicit cleanup`}
                      </code>
                    </div>
                  </div>
                </div>

                <div>
                  <h3 className="text-2xl font-bold mb-4 text-primary">Annotations</h3>
                  
                  <div className="space-y-4">
                    <div className="bg-card border border-border p-4 rounded">
                      <h4 className="font-semibold text-sm mb-3">Built-in Annotations</h4>
                      <code className="text-xs bg-muted p-3 block rounded font-mono overflow-auto">
{`@Override  // Method overrides parent
@Deprecated  // Don't use, old API
@SuppressWarnings("unchecked")  // Suppress compiler warning

Example:
@Deprecated(since = "1.5", forRemoval = true)
public void oldMethod() { }

@SuppressWarnings("deprecation")
public void usesOldMethod() {
  oldMethod();  // No warning
}`}
                      </code>
                    </div>

                    <div className="bg-card border border-border p-4 rounded">
                      <h4 className="font-semibold text-sm mb-3">Creating Custom Annotations</h4>
                      <code className="text-xs bg-muted p-3 block rounded font-mono overflow-auto">
{`public @interface MyAnnotation {
  String value() default "";
  int timeout() default 5000;
}

// Usage:
@MyAnnotation(value = "test", timeout = 10000)
public void myMethod() { }

// Meta-annotations:
@Retention(RetentionPolicy.RUNTIME)  // Available at runtime
@Target(ElementType.METHOD)  // Only for methods
public @interface MyAnnotation { }`}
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
