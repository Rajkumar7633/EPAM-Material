'use client'

import { Card } from '@/components/ui/card'
import { Badge } from '@/components/ui/badge'
import { Tabs, TabsContent, TabsList, TabsTrigger } from '@/components/ui/tabs'
import Link from 'next/link'
import { ArrowLeft, BookOpen } from 'lucide-react'

export default function Fundamentals() {
  const topics = [
    {
      id: 'data-types',
      title: 'Data Types & Variables',
      shortDesc: 'Primitives, References, Type Casting',
      content: `
        # Primitive Data Types
        
        Java has 8 primitive types:
        - byte, short, int, long (integers)
        - float, double (floating point)
        - boolean (true/false)
        - char (single character)
        
        ## Example:
        \`\`\`java
        int age = 25;
        double salary = 50000.50;
        boolean isActive = true;
        char grade = 'A';
        \`\`\`
        
        # Reference Data Types
        
        Objects, Arrays, Strings:
        - All non-primitives
        - Stored in heap
        - Reference points to object location
        
        ## Example:
        \`\`\`java
        String name = "Alice";
        int[] numbers = {1, 2, 3};
        List<String> list = new ArrayList<>();
        \`\`\`
      `
    },
    {
      id: 'control-flow',
      title: 'Control Structures',
      shortDesc: 'if-else, switch, loops',
      content: `
        # Conditional Statements
        
        ## if-else:
        \`\`\`java
        if (age >= 18) {
            System.out.println("Adult");
        } else if (age >= 13) {
            System.out.println("Teen");
        } else {
            System.out.println("Child");
        }
        \`\`\`
        
        ## switch:
        \`\`\`java
        switch (dayOfWeek) {
            case 1: System.out.println("Monday"); break;
            case 2: System.out.println("Tuesday"); break;
            default: System.out.println("Other day");
        }
        \`\`\`
        
        # Loops
        
        ## for loop:
        \`\`\`java
        for (int i = 0; i < 10; i++) {
            System.out.println(i);
        }
        \`\`\`
        
        ## while loop:
        \`\`\`java
        while (count > 0) {
            System.out.println(count);
            count--;
        }
        \`\`\`
        
        ## Enhanced for:
        \`\`\`java
        for (String name : names) {
            System.out.println(name);
        }
        \`\`\`
      `
    },
    {
      id: 'arrays',
      title: 'Arrays & Collections',
      shortDesc: 'Arrays, ArrayList, Maps',
      content: `
        # Single-Dimensional Arrays
        
        \`\`\`java
        // Declaration and initialization
        int[] numbers = new int[5];
        int[] arr = {1, 2, 3, 4, 5};
        String[] names = {"Alice", "Bob", "Charlie"};
        
        // Accessing elements
        int first = arr[0];
        arr[2] = 10;
        
        // Length
        int size = arr.length;
        \`\`\`
        
        # Multi-Dimensional Arrays
        
        \`\`\`java
        // 2D Array
        int[][] matrix = new int[3][4];
        int[][] grid = {
            {1, 2, 3},
            {4, 5, 6},
            {7, 8, 9}
        };
        
        // Accessing
        int value = grid[0][1];
        \`\`\`
        
        # Collections Framework
        
        \`\`\`java
        // ArrayList
        List<String> list = new ArrayList<>();
        list.add("Item1");
        list.remove(0);
        
        // HashMap
        Map<String, Integer> map = new HashMap<>();
        map.put("Alice", 25);
        int age = map.get("Alice");
        
        // HashSet
        Set<String> set = new HashSet<>();
        set.add("Item1");
        \`\`\`
      `
    },
    {
      id: 'strings',
      title: 'String Operations',
      shortDesc: 'String, StringBuilder, StringBuffer',
      content: `
        # String Class
        
        Immutable - creates new object on modification
        
        \`\`\`java
        String str = "Hello";
        
        // Common methods
        int length = str.length();
        char c = str.charAt(0); // 'H'
        String upper = str.toUpperCase(); // "HELLO"
        boolean contains = str.contains("ell"); // true
        String[] parts = "a,b,c".split(",");
        String sub = str.substring(1, 4); // "ell"
        \`\`\`
        
        # StringBuilder
        
        Mutable, faster for multiple concatenations
        
        \`\`\`java
        StringBuilder sb = new StringBuilder();
        sb.append("Hello");
        sb.append(" ");
        sb.append("World");
        String result = sb.toString(); // "Hello World"
        \`\`\`
        
        # equals() vs ==
        
        \`\`\`java
        String s1 = new String("Hello");
        String s2 = new String("Hello");
        
        s1 == s2;  // false (different objects)
        s1.equals(s2); // true (same content)
        
        // hashCode() for hashing
        int code = s1.hashCode();
        \`\`\`
      `
    },
    {
      id: 'oop',
      title: 'Object-Oriented Programming',
      shortDesc: 'Classes, Inheritance, Polymorphism',
      content: `
        # Classes & Objects
        
        \`\`\`java
        public class Person {
            private String name;
            private int age;
            
            // Constructor
            public Person(String name, int age) {
                this.name = name;
                this.age = age;
            }
            
            // Methods
            public void greet() {
                System.out.println("Hello, I'm " + name);
            }
        }
        
        // Usage
        Person p = new Person("Alice", 25);
        p.greet();
        \`\`\`
        
        # Inheritance
        
        \`\`\`java
        public class Employee extends Person {
            private String company;
            
            public Employee(String name, int age, String company) {
                super(name, age);
                this.company = company;
            }
        }
        \`\`\`
        
        # Polymorphism
        
        \`\`\`java
        public interface Animal {
            void makeSound();
        }
        
        public class Dog implements Animal {
            public void makeSound() {
                System.out.println("Woof!");
            }
        }
        
        // Usage
        Animal animal = new Dog();
        animal.makeSound();
        \`\`\`
      `
    },
    {
      id: 'exceptions',
      title: 'Exception Handling',
      shortDesc: 'try-catch, finally, custom exceptions',
      content: `
        # try-catch-finally
        
        \`\`\`java
        try {
            int[] arr = {1, 2};
            int num = arr[5]; // ArrayIndexOutOfBoundsException
        } catch (ArrayIndexOutOfBoundsException e) {
            System.out.println("Index out of bounds");
        } catch (Exception e) {
            System.out.println("General exception");
        } finally {
            System.out.println("Cleanup code");
        }
        \`\`\`
        
        # Checked vs Unchecked
        
        \`\`\`java
        // Checked - must handle
        public void readFile(String path) 
            throws IOException {
            BufferedReader reader = 
                new BufferedReader(new FileReader(path));
            reader.close();
        }
        
        // Unchecked - optional
        int result = 10 / 0; // ArithmeticException
        \`\`\`
        
        # Custom Exceptions
        
        \`\`\`java
        public class InsufficientFundsException 
            extends Exception {
            public InsufficientFundsException(String msg) {
                super(msg);
            }
        }
        \`\`\`
      `
    }
  ]

  return (
    <div className="min-h-screen bg-background dark:bg-background">
      {/* Navigation */}
      <nav className="sticky top-0 z-50 bg-background/95 dark:bg-background/95 backdrop-blur border-b border-border">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-4">
          <Link href="/" className="flex items-center gap-2 text-primary dark:text-accent hover:opacity-80">
            <ArrowLeft className="w-5 h-5" />
            <span>Back to Home</span>
          </Link>
        </div>
      </nav>

      <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-12">
        <div className="mb-12">
          <h1 className="text-5xl font-bold text-foreground dark:text-foreground mb-4">Java Fundamentals</h1>
          <p className="text-xl text-muted-foreground dark:text-muted-foreground max-w-2xl">
            Master core Java concepts from data types to object-oriented programming
          </p>
        </div>

        <Tabs defaultValue={topics[0].id} className="w-full">
          <TabsList className="grid w-full grid-cols-3 lg:grid-cols-6 mb-8 h-auto gap-2">
            {topics.map((topic) => (
              <TabsTrigger 
                key={topic.id} 
                value={topic.id}
                className="text-xs sm:text-sm whitespace-normal"
              >
                {topic.title.split(' ')[0]}
              </TabsTrigger>
            ))}
          </TabsList>

          {topics.map((topic) => (
            <TabsContent key={topic.id} value={topic.id} className="space-y-6">
              <Card className="p-8 bg-card dark:bg-card border-border">
                <div className="mb-6">
                  <h2 className="text-3xl font-bold text-foreground dark:text-foreground mb-2">
                    {topic.title}
                  </h2>
                  <p className="text-muted-foreground dark:text-muted-foreground">
                    {topic.shortDesc}
                  </p>
                </div>

                <div className="prose dark:prose-invert prose-sm max-w-none">
                  <div className="space-y-6 text-foreground dark:text-foreground">
                    {topic.content.split('\n\n').map((section, idx) => {
                      if (section.startsWith('#')) {
                        return (
                          <div key={idx}>
                            {section.startsWith('# ') && section.includes('##') === false && (
                              <h3 className="text-2xl font-bold mt-6 mb-3">
                                {section.replace('# ', '')}
                              </h3>
                            )}
                            {section.startsWith('## ') && (
                              <h4 className="text-lg font-semibold mt-4 mb-2">
                                {section.replace('## ', '')}
                              </h4>
                            )}
                          </div>
                        )
                      }
                      
                      if (section.startsWith('```')) {
                        const code = section
                          .replace(/```java\n?/g, '')
                          .replace(/```/g, '')
                          .trim()
                        
                        return (
                          <div key={idx} className="bg-secondary/50 dark:bg-secondary/30 rounded-lg p-4 border border-border overflow-x-auto">
                            <pre className="font-mono text-sm text-foreground dark:text-foreground">
                              {code}
                            </pre>
                          </div>
                        )
                      }

                      if (section.trim()) {
                        return (
                          <p key={idx} className="text-muted-foreground dark:text-muted-foreground leading-relaxed">
                            {section}
                          </p>
                        )
                      }

                      return null
                    })}
                  </div>
                </div>
              </Card>

              {/* Key Points */}
              <Card className="p-6 bg-secondary/50 dark:bg-secondary/30 border-border">
                <h3 className="text-lg font-semibold text-foreground dark:text-foreground mb-4">Key Takeaways</h3>
                <ul className="space-y-2 text-sm text-muted-foreground dark:text-muted-foreground">
                  {topic.id === 'data-types' && (
                    <>
                      <li>• Primitives stored on stack, faster but limited</li>
                      <li>• References stored on stack, objects on heap</li>
                      <li>• Type casting can be implicit or explicit</li>
                      <li>• Memory efficiency matters for primitives vs objects</li>
                    </>
                  )}
                  {topic.id === 'control-flow' && (
                    <>
                      <li>• if-else for conditional branching</li>
                      <li>• switch for multiple specific cases</li>
                      <li>• for loop for known iterations</li>
                      <li>• while for unknown iteration count</li>
                    </>
                  )}
                  {topic.id === 'arrays' && (
                    <>
                      <li>• Arrays have fixed size, allocated on heap</li>
                      <li>• Index out of bounds causes exceptions</li>
                      <li>• Collections (ArrayList, HashMap) are more flexible</li>
                      <li>• Choose right collection for performance</li>
                    </>
                  )}
                  {topic.id === 'strings' && (
                    <>
                      <li>• Strings are immutable in Java</li>
                      <li>• Use StringBuilder for multiple concatenations</li>
                      <li>• equals() compares content, == compares reference</li>
                      <li>• String interning optimizes memory for literals</li>
                    </>
                  )}
                  {topic.id === 'oop' && (
                    <>
                      <li>• Classes are blueprints, objects are instances</li>
                      <li>• Inheritance enables code reuse</li>
                      <li>• Polymorphism allows flexible coding</li>
                      <li>• Encapsulation protects internal state</li>
                    </>
                  )}
                  {topic.id === 'exceptions' && (
                    <>
                      <li>• try-catch for exception handling</li>
                      <li>• finally always executes for cleanup</li>
                      <li>• Checked exceptions must be handled</li>
                      <li>• Create custom exceptions for specific errors</li>
                    </>
                  )}
                </ul>
              </Card>
            </TabsContent>
          ))}
        </Tabs>
      </div>
    </div>
  )
}
