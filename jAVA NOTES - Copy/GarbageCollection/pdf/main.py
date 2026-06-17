in pdf file you create this pf here is code eck the skill file for PDF creation
Check the skill file for PDF creation
Understood — you want everything written as flowing prose paragraphs like a textbook, not bullet points. Let me rebuild the entire PDF with full narrative theory writing for every section.


Write the full prose-based PDF generation script
Write the full prose-based PDF generation script

Write the full prose-based PDF generation script
bash

Syntax highlighting has been disabled due to code size.
cat > /home/claude/gen_java_pdf_v2.py << 'PYEOF'
from reportlab.lib.pagesizes import A4
from reportlab.lib.styles import getSampleStyleSheet, ParagraphStyle
from reportlab.lib.units import mm
from reportlab.lib import colors
from reportlab.platypus import (
    SimpleDocTemplate, Paragraph, Spacer, PageBreak,
    Table, TableStyle, HRFlowable, KeepTogether
)
from reportlab.lib.enums import TA_LEFT, TA_CENTER, TA_JUSTIFY

OUTPUT = "/mnt/user-data/outputs/Modern_Java_Features_Deep_Dive.pdf"

C_DARK   = colors.HexColor("#1A1A2E")
C_BLUE   = colors.HexColor("#0F3460")
C_ACCENT = colors.HexColor("#E94560")
C_TEAL   = colors.HexColor("#16213E")
C_LIGHT  = colors.HexColor("#F5F5F5")
C_CODE   = colors.HexColor("#1E2433")
C_GREEN  = colors.HexColor("#1B6B3A")
C_YELLOW = colors.HexColor("#F4A261")
C_GRAY   = colors.HexColor("#6B7280")
C_WHITE  = colors.white
C_PURPLE = colors.HexColor("#6A1B9A")
C_AMBER  = colors.HexColor("#D4A017")

def make_styles():
    S = {}
    S['cover_title'] = ParagraphStyle('cover_title', fontName='Helvetica-Bold', fontSize=34,
        textColor=C_WHITE, alignment=TA_CENTER, spaceAfter=6, leading=42)
    S['cover_sub'] = ParagraphStyle('cover_sub', fontName='Helvetica', fontSize=14,
        textColor=colors.HexColor("#A0AEC0"), alignment=TA_CENTER, spaceAfter=5)
    S['cover_tag'] = ParagraphStyle('cover_tag', fontName='Helvetica-Oblique', fontSize=12,
        textColor=C_YELLOW, alignment=TA_CENTER, spaceAfter=4)
    S['section_label'] = ParagraphStyle('section_label', fontName='Helvetica-Bold', fontSize=10,
        textColor=C_ACCENT, spaceAfter=1, spaceBefore=8, leading=13)
    S['h_topic'] = ParagraphStyle('h_topic', fontName='Helvetica-Bold', fontSize=17,
        textColor=C_WHITE, spaceAfter=4, spaceBefore=4, leading=21)
    S['h2'] = ParagraphStyle('h2', fontName='Helvetica-Bold', fontSize=12,
        textColor=C_BLUE, spaceAfter=2, spaceBefore=5, leading=16)
    S['body'] = ParagraphStyle('body', fontName='Helvetica', fontSize=10,
        textColor=C_DARK, spaceAfter=5, leading=16, alignment=TA_JUSTIFY)
    S['body_indent'] = ParagraphStyle('body_indent', fontName='Helvetica', fontSize=10,
        textColor=C_DARK, spaceAfter=5, leading=16, alignment=TA_JUSTIFY, leftIndent=10)
    S['code'] = ParagraphStyle('code', fontName='Courier', fontSize=8.5,
        textColor=colors.HexColor("#ABB2BF"), spaceAfter=1, leading=13, leftIndent=8)
    S['code_comment'] = ParagraphStyle('code_comment', fontName='Courier', fontSize=8.5,
        textColor=colors.HexColor("#5C6370"), spaceAfter=1, leading=13, leftIndent=8)
    S['code_keyword'] = ParagraphStyle('code_keyword', fontName='Courier-Bold', fontSize=8.5,
        textColor=colors.HexColor("#C678DD"), spaceAfter=1, leading=13, leftIndent=8)
    S['q_text'] = ParagraphStyle('q_text', fontName='Helvetica-Bold', fontSize=10,
        textColor=C_DARK, spaceAfter=2, leading=15, spaceBefore=4)
    S['ans'] = ParagraphStyle('ans', fontName='Helvetica', fontSize=10,
        textColor=colors.HexColor("#1F2937"), spaceAfter=3, leading=16,
        leftIndent=12, alignment=TA_JUSTIFY)
    S['toc_section'] = ParagraphStyle('toc_section', fontName='Helvetica-Bold', fontSize=11,
        textColor=C_BLUE, spaceAfter=2, spaceBefore=5)
    S['toc_item'] = ParagraphStyle('toc_item', fontName='Helvetica', fontSize=10,
        textColor=C_DARK, spaceAfter=2, leading=14, leftIndent=12)
    return S

def banner(text, bg=C_BLUE, fg=C_WHITE, font_size=17):
    style = ParagraphStyle('_b', fontName='Helvetica-Bold', fontSize=font_size,
                           textColor=fg, alignment=TA_CENTER, leading=font_size+5)
    t = Table([[Paragraph(text, style)]], colWidths=[170*mm])
    t.setStyle(TableStyle([
        ('BACKGROUND', (0,0), (-1,-1), bg),
        ('TOPPADDING',    (0,0), (-1,-1), 10),
        ('BOTTOMPADDING', (0,0), (-1,-1), 10),
        ('LEFTPADDING',   (0,0), (-1,-1), 14),
        ('RIGHTPADDING',  (0,0), (-1,-1), 14),
    ]))
    return t

def section_box(label, text_paragraphs, S, bg, border):
    """label is short string; text_paragraphs is list of strings rendered as body prose."""
    label_style = ParagraphStyle('_sl', fontName='Helvetica-Bold', fontSize=9,
                                 textColor=border, leading=12)
    rows = [[Paragraph(label, label_style)]]
    for p in text_paragraphs:
        rows.append([Paragraph(p, S['body'])])
    t = Table(rows, colWidths=[166*mm])
    t.setStyle(TableStyle([
        ('BACKGROUND', (0,0), (-1,-1), bg),
        ('LINEABOVE',  (0,0), (-1,0),  3, border),
        ('TOPPADDING',    (0,0), (-1,-1), 5),
        ('BOTTOMPADDING', (0,0), (-1,-1), 5),
        ('LEFTPADDING',   (0,0), (-1,-1), 10),
        ('RIGHTPADDING',  (0,0), (-1,-1), 10),
    ]))
    return t

def code_block(lines, S):
    rows = [[Paragraph(line if line else " ", S['code'])] for line in lines]
    t = Table(rows, colWidths=[168*mm])
    t.setStyle(TableStyle([
        ('BACKGROUND', (0,0), (-1,-1), C_CODE),
        ('TOPPADDING',    (0,0), (-1,-1), 2),
        ('BOTTOMPADDING', (0,0), (-1,-1), 2),
        ('LEFTPADDING',   (0,0), (-1,-1), 8),
        ('RIGHTPADDING',  (0,0), (-1,-1), 8),
    ]))
    return t

def hr():
    return HRFlowable(width="100%", thickness=0.5,
                      color=colors.HexColor("#CBD5E1"), spaceAfter=3, spaceBefore=3)

# ═══════════════════════════════════════════════════════════════
# ALL TOPIC DATA — full prose paragraphs, no bullet lists
# ═══════════════════════════════════════════════════════════════

TOPICS = [
{
"version": "Java 8  (March 2014)",
"version_intro_paras": [
    "Java 8 was released in March 2014 and stands as the single most transformative Java release since generics were introduced in Java 5. Before Java 8, Java was a strictly object-oriented language — every piece of code had to live inside a class, and passing behaviour from one part of a program to another required creating anonymous inner classes, which were notoriously verbose and difficult to read. Java 8 changed all of that by introducing first-class support for functional programming.",
    "The release brought together several tightly related features that collectively shift how Java developers think about code. Lambda expressions allow developers to write anonymous functions inline. Functional interfaces provide the type system glue that makes lambdas type-safe. The Streams API gives a declarative, pipeline-based approach to processing data. Method references provide a clean shorthand for the common case where a lambda simply calls an existing method. The Optional class addresses the long-standing problem of NullPointerException by making the possibility of absence explicit in the type system. Alongside these, Java 8 also introduced a new Date/Time API, the default and static interface methods, and significant improvements to the Collections framework.",
    "For engineers who lived through the transition, Java 8 felt like learning a new language built on familiar ground. For engineers starting today, understanding these features deeply is not optional — they are the foundation of every modern Java codebase, every popular framework (Spring Boot, Project Reactor, Quarkus), and every Java job interview. The following sections cover each feature the way a principal engineer would explain it to a bright new hire: not just the syntax, but the reasoning, the design decisions, and the production-level patterns.",
],
"topics": [

# ─────────────────────────────────────────────────────────────────────────
{
"title": "Topic 1: Lambda Expressions",
"what_paras": [
    "A lambda expression is an anonymous function — a piece of executable code that has no name, no class declaration, and no visibility modifier, but that can be stored in a variable, passed as a method argument, returned from a method, and invoked later. The concept comes from lambda calculus (1930s mathematics) and has been the foundation of functional programming languages like Lisp, Haskell, and ML for decades. Java 8 finally brought this concept to the JVM.",
    "Before lambdas, if you wanted to pass behaviour into a method in Java, you had to create an anonymous inner class. Consider the simple act of sorting a list of strings by length. You would write: Collections.sort(names, new Comparator<String>() { public int compare(String a, String b) { return Integer.compare(a.length(), b.length()); } }); This is six lines of boilerplate for one line of actual logic. Java's anonymous inner classes forced you to wrap every piece of behaviour in a class construct, even when you had no intention of reusing that class anywhere. Lambda expressions eliminate this ceremony entirely.",
],
"why_paras": [
    "The fundamental insight behind lambdas is that behaviour — not just data — should be a first-class value in a programming language. When behaviour is a value, you can do things that are extremely difficult otherwise: you can pass a sorting strategy into a generic sort method, you can pass a filtering condition into a search method, you can build pipelines where each stage is defined by a function passed in at runtime. This is the open/closed principle expressed at the language level — code is open for behaviour extension without modification.",
    "Beyond expressiveness, lambdas enable an entirely different architectural style. Instead of building large class hierarchies to represent different strategies or policies, you can pass a lambda. Instead of implementing the Command pattern with a class-per-command, you can represent each command as a lambda of type Runnable or Supplier. The codebase becomes flatter, more composable, and easier to test because pure functions (lambdas with no side effects) are trivially testable.",
],
"how_paras": [
    "The syntax of a lambda expression has three parts separated by an arrow (->). On the left side are the parameters, enclosed in parentheses. On the right side is the body, which is either a single expression (whose value is automatically returned) or a block of statements enclosed in braces. For example: (String a, String b) -> a.compareTo(b) is a lambda that compares two strings. The types can often be inferred by the compiler, allowing you to write (a, b) -> a.compareTo(b) instead. When there is exactly one parameter and the type is inferred, even the parentheses are optional: x -> x * x.",
    "Internally, the Java compiler does not create an anonymous class for each lambda. Instead, it uses the invokedynamic bytecode instruction introduced in Java 7. The first time a lambda call site is encountered at runtime, the JVM's bootstrap mechanism (LambdaMetafactory) dynamically generates a class that implements the target functional interface. Subsequent calls reuse this generated class. The important consequence is that non-capturing lambdas (lambdas that reference no external variables) can be represented as singleton instances, avoiding heap allocation entirely — making lambdas more efficient than equivalent anonymous inner classes.",
    "A lambda can capture variables from its enclosing scope, but only if those variables are effectively final — meaning their value is never changed after the point of capture. This restriction exists because the lambda may be invoked later in a different thread or at a different point in time, and allowing mutable captures would create race conditions and inconsistent observations. The compiler enforces this: if you try to modify a local variable inside a lambda or after a lambda captures it, you will get a compile-time error. Instance fields and static fields do not have this restriction because they are accessed through an object reference, not directly copied.",
    "The 'this' keyword behaves differently inside a lambda versus an anonymous inner class. Inside an anonymous class, 'this' refers to the anonymous class instance itself, which means to access the outer class from inside an anonymous class, you must write OuterClass.this. Inside a lambda, there is no anonymous class instance — 'this' refers directly to the enclosing instance. This is almost always what developers actually want, and it removes a common source of confusion.",
],
"when_paras": [
    "Lambda expressions are appropriate wherever you need to pass behaviour as a parameter, store it in a variable, or return it from a method — and where the behaviour is concise enough to be expressed inline rather than as a named method. The clearest candidates are: custom sort orders (list.sort(...)), event handlers, callbacks, stream operations (filter, map, reduce), and anywhere the Java standard library expects a functional interface. As a rule of thumb, if a lambda exceeds three to four lines, consider extracting it into a private named method and referencing that method instead — this improves testability and readability.",
],
"code": [
    "// Before Java 8: Anonymous inner class (verbose, hard to read)",
    "Collections.sort(names, new Comparator<String>() {",
    "    @Override",
    "    public int compare(String a, String b) {",
    "        return Integer.compare(a.length(), b.length());",
    "    }",
    "});",
    "",
    "// Java 8+: Lambda expression (same logic, 1 line)",
    "names.sort((a, b) -> Integer.compare(a.length(), b.length()));",
    "",
    "// No-parameter lambda assigned to Runnable",
    "Runnable task = () -> System.out.println(\"Running in background\");",
    "new Thread(task).start();",
    "",
    "// Lambda capturing an effectively-final variable",
    "String greeting = \"Hello\";   // effectively final — never reassigned",
    "Consumer<String> greeter = name -> System.out.println(greeting + \", \" + name);",
    "greeter.accept(\"Alice\");   // prints: Hello, Alice",
    "",
    "// Block body lambda (multi-statement)",
    "Function<List<Integer>, Integer> sumPositives = numbers -> {",
    "    int total = 0;",
    "    for (int n : numbers) {",
    "        if (n > 0) total += n;",
    "    }",
    "    return total;",
    "};",
    "",
    "// Comparator chaining with lambdas",
    "employees.sort(",
    "    Comparator.comparing((Employee e) -> e.getDepartment())",
    "              .thenComparingDouble(e -> e.getSalary())",
    ");",
],
"pitfalls_paras": [
    "The most common mistake with lambdas is attempting to modify a local variable inside a lambda or after it has been captured. Because captured variables must be effectively final, this will result in a compilation error. The fix is usually to refactor: either compute what you need before the lambda and store it in a final variable, or switch to a different approach (such as using an AtomicInteger for counters inside lambdas that need mutation).",
    "A subtler issue arises with exception handling. The standard functional interfaces in java.util.function do not declare checked exceptions, so if your lambda body throws a checked exception, the code will not compile against those interfaces. The cleanest solution for production code is to create a custom functional interface that declares the exception, then write a utility wrapper method that translates checked exceptions to unchecked ones for use with standard interfaces.",
    "Overusing lambdas for complex logic is another pitfall. When a lambda grows to fifteen or twenty lines of nested logic, it is significantly harder to read, name, test, and debug than a named private method. The debugger also shows lambda bodies as anonymous, making stack traces harder to interpret. Prefer short, expressive lambdas and extract complex behaviour into named methods.",
],
"insight_paras": [
    "At the architectural level, lambdas change how you design APIs. A well-designed API in Java 8+ does not expose its implementation strategy — it accepts a lambda that defines the strategy. For example, a repository method like findAll(Predicate<Entity> filter) is far more powerful than separate findAllActive(), findAllByAge(int age) methods. The first form is open for extension without modification: callers define any combination of filtering logic without the repository needing to anticipate it.",
    "Lambdas are also the key to eliminating the Strategy, Command, and Callback design patterns as separate classes. When each of these patterns reduces to a single method interface (which all three do), a lambda is sufficient — and more honest, because it does not hide a simple behaviour behind a class name that implies something more complex.",
],
"questions": [
    ("Question 1: What is a lambda expression and what fundamental problem was it designed to solve in Java?",
     "A lambda expression is an anonymous function — a block of code that can be stored as a value and passed around without a name or class declaration. The problem it was designed to solve is the excessive verbosity of anonymous inner classes. Before Java 8, the only way to pass behaviour into a method was to wrap it in an anonymous class that implemented an interface. For something as simple as a sort comparator, this required five to six lines of boilerplate. Lambda expressions reduce this to a single concise expression while also enabling the functional programming patterns (higher-order functions, function composition, pipelines) that have been standard in other languages for decades."),
    ("Question 2: What does 'effectively final' mean, and why must captured local variables satisfy this condition?",
     "A variable is effectively final if it is never reassigned after its initial declaration, even if it is not explicitly declared with the 'final' keyword. Lambdas must capture effectively final local variables because of the execution model: a lambda may be stored and invoked long after the method that created it has returned, at which point the local variable no longer exists on the stack. The JVM handles this by copying the value of the variable into the lambda at the time of capture. If the variable could be reassigned later, the lambda's copy would become stale, leading to inconsistent behaviour. Allowing mutation would also create severe thread-safety issues when lambdas are used with parallel streams or executed on different threads. The restriction is a deliberate safety guarantee."),
    ("Question 3: How does the JVM implement lambda expressions internally, and why is this more efficient than anonymous inner classes?",
     "The JVM uses the invokedynamic bytecode instruction to implement lambdas. When the JVM encounters a lambda call site for the first time, it invokes a bootstrap method called LambdaMetafactory.metafactory, which generates a class at runtime that implements the target functional interface and delegates to the lambda body. Crucially, this generation happens once per call site, and subsequent calls reuse the generated class. For lambdas that capture no external variables, the JVM can represent the entire lambda as a single static method and return the same instance every time, completely avoiding heap allocation. Anonymous inner classes, by contrast, always create a new .class file at compile time and a new object instance every time they are instantiated, adding both compile-time size and runtime GC pressure."),
    ("Question 4: How does 'this' behave differently inside a lambda versus inside an anonymous inner class?",
     "Inside an anonymous inner class, 'this' refers to the instance of the anonymous class itself. This means if you want to access the enclosing outer class from inside an anonymous class, you must use the awkward OuterClass.this syntax. Inside a lambda expression, however, there is no anonymous class instance — 'this' refers directly to the enclosing instance of whatever class contains the lambda. This is almost always what developers actually want, and it removes a consistent source of confusion. The reason is that a lambda is not a class — it is a method in disguise. It executes as if it were a method of the enclosing class, so 'this' retains its natural meaning."),
    ("Question 5: Why do lambdas not work with interfaces that have more than one abstract method?",
     "A lambda expression is an implementation of a single abstract method — it is a body of code that satisfies exactly one method signature. If an interface has two abstract methods, the lambda would be ambiguous: which method is it implementing? The compiler has no way to know. This is why Java enforces the Single Abstract Method (SAM) rule for lambda targets: a lambda can only be used where a functional interface (exactly one abstract method) is expected. The @FunctionalInterface annotation allows you to declare this intent explicitly and get a compile-time error if someone accidentally adds a second abstract method to your interface."),
    ("Question 6: Can a lambda expression throw a checked exception? How do you handle this in practice?",
     "A lambda expression can throw a checked exception, but only if the target functional interface's abstract method declares that exception in its throws clause. The standard interfaces in java.util.function (like Function, Consumer, Predicate) do not declare any checked exceptions. This means if your lambda body contains code that throws a checked exception — for example, an I/O operation — it will not compile against standard functional interfaces. The practical solutions are: first, wrap the checked exception in an unchecked RuntimeException inside the lambda (quick but loses type information); second, create a custom functional interface annotated with @FunctionalInterface that declares the throws clause (cleanest, but requires a new type); or third, write a utility 'sneaky throws' wrapper method that rethrows checked exceptions without declaring them (works but bypasses the exception type system, use with care)."),
    ("Question 7: What is the difference between a statement lambda and an expression lambda?",
     "An expression lambda has a body that is a single expression, and the value of that expression is implicitly returned. For example: x -> x * x computes and returns x squared. A statement lambda has a body enclosed in curly braces with one or more statements, and a return statement is required if the functional interface method has a non-void return type. For example: x -> { int squared = x * x; System.out.println(squared); return squared; }. Expression lambdas are preferred when possible because they are more concise and communicate that the lambda is a pure transformation with no side effects. Statement lambdas are necessary when you need to do multiple things or when local variables are required."),
    ("Question 8: How would you implement a retry mechanism using lambda expressions?",
     "A retry mechanism is a perfect use case for lambdas because the 'thing to retry' is a piece of behaviour that varies. You would define something like: public static <T> T withRetry(int maxAttempts, Supplier<T> operation) { for (int i = 0; i < maxAttempts; i++) { try { return operation.get(); } catch (RuntimeException e) { if (i == maxAttempts - 1) throw e; } } throw new IllegalStateException(); }. The caller then passes the operation as a lambda: String result = withRetry(3, () -> httpClient.get(url)); This design is far superior to inheritance-based retry (Template Method pattern) because the retry logic is separated from the business logic without requiring a class hierarchy."),
    ("Question 9: Why is debugging lambda expressions harder than debugging regular methods, and how do you mitigate this?",
     "Lambda expressions are compiled as synthetic methods with generated names like lambda$methodName$0, which appear in stack traces in an obscure way. When an exception is thrown inside a lambda, the stack trace shows these synthetic names rather than meaningful method names, making it harder to identify where the failure occurred. The JVM's debugger also has difficulty setting breakpoints inside some lambda forms. To mitigate this: first, keep lambdas short — complex logic should be extracted to named private methods that are referenced via method references. Second, use peek() in stream pipelines during debugging (but remove it in production). Third, give complex lambdas meaningful context by assigning them to well-named variables before passing them."),
    ("Question 10: Write a lambda-based implementation of the Observer pattern and explain why it is superior to the class-based approach.",
     "With lambdas, the Observer interface reduces to Consumer<Event>: public class EventBus { private final List<Consumer<Event>> listeners = new ArrayList<>(); public void subscribe(Consumer<Event> listener) { listeners.add(listener); } public void publish(Event event) { listeners.forEach(l -> l.accept(event)); } }. Callers subscribe with lambdas: bus.subscribe(e -> log.info(\"Event: \" + e)); bus.subscribe(e -> metrics.increment(e.getType())); This is superior to the class-based approach because: there is no need to create a named class for each observer; the observer logic lives at the call site rather than in a separate file; observers are naturally stateless pure functions when written as lambdas; and the same bus works for any event type without modification, since the behaviour is passed in rather than hardcoded. The result is less code, greater flexibility, and cleaner separation of concerns."),
],
},

# ─────────────────────────────────────────────────────────────────────────
{
"title": "Topic 2: Functional Interfaces",
"what_paras": [
    "A functional interface is any Java interface that has exactly one abstract method. This single constraint is what makes it possible for a lambda expression to implement that interface: the lambda body provides the implementation of the one method. Java 8 introduced the @FunctionalInterface annotation, which is not required but serves as both documentation and a compile-time safety net — if you mark an interface with this annotation and accidentally add a second abstract method, the compiler will report an error immediately.",
    "Java 8 shipped a comprehensive package, java.util.function, containing over forty standard functional interfaces organised around four fundamental patterns. Understanding these four patterns deeply is more important than memorising all forty interfaces, because the rest are simply variations and specialisations of the same four ideas.",
],
"why_paras": [
    "Functional interfaces are the bridge between the object-oriented type system and the functional programming model. Every lambda expression in Java has a type, and that type is always a functional interface. When you write names.sort((a, b) -> a.compareTo(b)), the lambda (a, b) -> a.compareTo(b) has type Comparator<String>. Comparator is a functional interface. The compiler infers this from the context — the type of the parameter being passed — and checks that the lambda's signature matches the interface's abstract method.",
    "Before Java 8, every library that needed to accept callback behaviour had to define its own single-method interface. Spring had InitializingBean, Hibernate had Interceptor, Swing had ActionListener — all fundamentally the same concept dressed in different names. The java.util.function package standardises these patterns so that libraries can interoperate. A method that returns a Predicate<T> can feed directly into another method that accepts a Predicate<T>, regardless of which library provided which piece.",
],
"how_paras": [
    "The four fundamental functional interfaces are Predicate, Function, Consumer, and Supplier. Predicate<T> represents a test: it takes a value of type T and returns a boolean. Its abstract method is test(T t). It is used for filtering, validation, and conditional logic. Predicate provides default methods and(), or(), and negate() that compose predicates using short-circuit boolean logic.",
    "Function<T,R> represents a transformation: it takes a value of type T and returns a value of type R. Its abstract method is apply(T t). It is the most general transformation interface. Function provides andThen(Function) which applies first this function then the given one, and compose(Function) which applies the given function first then this one. UnaryOperator<T> is a specialisation where the input and output types are the same.",
    "Consumer<T> represents a side-effectful action: it takes a value of type T and returns void. Its abstract method is accept(T t). Consumer is used when you want to do something with a value — print it, store it, send it over a network — without producing a result. Consumer provides andThen(Consumer) which chains two consumers sequentially. BiConsumer<T,U> accepts two arguments.",
    "Supplier<T> represents a source: it takes no arguments and produces a value of type T. Its abstract method is get(). Supplier is used for lazy evaluation — deferring computation until the value is actually needed — and for factory patterns. A Supplier<Connection> might open a database connection only when get() is called, not when the Supplier itself is created.",
    "Beyond these four, the package includes BiFunction<T,U,R> (two inputs, one output), BinaryOperator<T> (BiFunction where all three types are the same), and a complete set of primitive specialisations: IntPredicate, LongFunction, DoubleConsumer, IntSupplier, and so on. These primitive specialisations exist to avoid the performance cost of boxing primitive values into their object equivalents. When processing arrays of millions of integers, IntFunction<R> is significantly more efficient than Function<Integer,R> because no Integer objects are created on the heap.",
],
"when_paras": [
    "The decision of which functional interface to use follows naturally from the shape of the operation you are describing. If you are testing a condition, use Predicate. If you are transforming data from one type to another, use Function. If you are consuming data for a side effect, use Consumer. If you are producing data from nothing, use Supplier. When in doubt, start with the most constrained interface that fits, because more constrained types communicate more intent.",
    "When none of the forty-plus built-in interfaces precisely fits your domain, create a custom @FunctionalInterface. This is particularly valuable when the method name carries semantic meaning that the generic names cannot convey. A Validator<T> with method validate(T value) is more self-documenting than Function<T, ValidationResult>. The @FunctionalInterface annotation ensures the interface can always be implemented with a lambda.",
],
"code": [
    "import java.util.function.*;",
    "",
    "// Predicate<T> — test a condition, returns boolean",
    "Predicate<String> isBlank    = String::isBlank;",
    "Predicate<String> isNotBlank = isBlank.negate();",
    "Predicate<String> longEnough = s -> s.length() >= 8;",
    "Predicate<String> validPassword = isNotBlank.and(longEnough);",
    "System.out.println(validPassword.test(\"secret123\")); // true",
    "System.out.println(validPassword.test(\"abc\"));       // false",
    "",
    "// Function<T,R> — transform T into R",
    "Function<String, Integer> strLen  = String::length;",
    "Function<Integer, String> itoa    = n -> \"Length=\" + n;",
    "Function<String, String>  pipeline = strLen.andThen(itoa);",
    "System.out.println(pipeline.apply(\"Java\"));   // Length=4",
    "",
    "// Consumer<T> — side effect, no return",
    "Consumer<String> printer    = System.out::println;",
    "Consumer<String> upperPrint = s -> System.out.println(s.toUpperCase());",
    "Consumer<String> both       = printer.andThen(upperPrint);",
    "both.accept(\"hello\");  // hello  then  HELLO",
    "",
    "// Supplier<T> — produce a value lazily",
    "Supplier<List<String>> listFactory = ArrayList::new;",
    "Supplier<LocalDateTime> now        = LocalDateTime::now; // evaluated on get()",
    "System.out.println(now.get()); // current time at call",
    "",
    "// BiFunction<T,U,R> — two inputs, one output",
    "BiFunction<String, Integer, String> repeat = (s, n) -> s.repeat(n);",
    "System.out.println(repeat.apply(\"ab\", 3)); // ababab",
    "",
    "// Custom @FunctionalInterface with default composition",
    "@FunctionalInterface",
    "interface Validator<T> {",
    "    boolean validate(T value);",
    "    default Validator<T> and(Validator<T> other) {",
    "        return value -> this.validate(value) && other.validate(value);",
    "    }",
    "}",
    "Validator<String> notNull  = s -> s != null;",
    "Validator<String> notEmpty = s -> !s.isEmpty();",
    "Validator<String> valid    = notNull.and(notEmpty);",
    "System.out.println(valid.validate(\"ok\"));  // true",
],
"pitfalls_paras": [
    "The most common performance mistake is using boxed functional interfaces like Function<Integer,Integer> when an IntUnaryOperator would suffice. Each call to Function<Integer,Integer> boxes the int into an Integer object on the heap, which creates GC pressure in hot paths. Always prefer primitive specialisations — IntPredicate, IntFunction, LongConsumer, DoubleSupplier — when dealing with numeric data in performance-sensitive code.",
    "A subtle misunderstanding involves orElse versus orElseGet when working with Optional (discussed in the next topic), but the same principle applies to Supplier in general: orElse(expression) always evaluates the expression, even when the Optional has a value. orElseGet(Supplier) only evaluates the Supplier when needed. This difference matters enormously when the expression is an expensive computation or a side-effectful operation.",
    "Developers sometimes create a new custom @FunctionalInterface for every scenario, even when a standard one fits perfectly. This creates an unnecessarily large custom type vocabulary. Before creating a custom interface, verify that Predicate, Function, Consumer, Supplier, or their Bi variants do not already express your intent. Custom interfaces are justified when: the standard names are too generic to be meaningful, the interface needs default composition methods, or the interface needs to declare checked exceptions.",
],
"insight_paras": [
    "The power of functional interfaces at the architectural level is that they let you design APIs around capabilities rather than implementations. Consider a generic retry utility that accepts a Supplier<T> as the operation to retry and a Predicate<Exception> as the condition under which to retry. This one method handles every retriable operation in your entire codebase without knowing anything about what those operations do. You can compose these at the call site: withRetry(3, () -> http.get(url), e -> e instanceof TimeoutException). This composability is the essence of functional design.",
    "In domain-driven design, custom functional interfaces serve as explicit vocabulary. A PricingRule defined as @FunctionalInterface interface PricingRule { Money apply(Order order, Customer customer); } is more expressive than Function<Pair<Order,Customer>, Money> and communicates the domain concept clearly. When you see employees.sort(Comparator.comparing(Employee::getDepartment).thenComparing(Employee::getSalary)), the chain of well-named functional compositions reads almost like an English sentence, which is exactly the goal.",
],
"questions": [
    ("Question 1: What exactly makes an interface a 'functional interface', and what is the purpose of the @FunctionalInterface annotation?",
     "An interface is a functional interface if it has exactly one abstract method, regardless of how many default methods, static methods, or methods inherited from Object it has. Comparator<T>, for example, is a functional interface — its one abstract method is compare(T o1, T o2) — even though it has many default methods like thenComparing() and reversed(). The @FunctionalInterface annotation does not create a functional interface; it only validates one. If you annotate an interface that has zero or two abstract methods, the compiler will report an error. Its value is documentation and safety: it communicates your intent to readers and protects your interface from accidental addition of a second abstract method by a future contributor."),
    ("Question 2: Explain the difference between Predicate.and() and Predicate.or(), including short-circuit evaluation.",
     "Predicate.and(other) returns a composed predicate that represents a logical AND: it returns true only if both the first predicate AND the other predicate return true. Because it uses short-circuit evaluation, if the first predicate returns false, the second predicate is never evaluated. Predicate.or(other) represents a logical OR: it returns true if either predicate returns true, short-circuiting by not evaluating the second predicate if the first already returned true. This short-circuit behaviour is important for performance (avoiding expensive evaluations when possible) and for correctness (the second predicate might throw an exception for certain inputs that the first predicate would have filtered out). The order of predicates in a chain therefore matters when predicates have varying costs or error conditions."),
    ("Question 3: What is the difference between Function.andThen() and Function.compose()?",
     "Both methods return a composed Function that applies two functions in sequence, but they differ in which function is applied first. f.andThen(g) creates a new function that first applies f, then applies g to the result: the mathematical form is g(f(x)). f.compose(g) creates a new function that first applies g, then applies f: the mathematical form is f(g(x)). Concretely: if doubler = x -> x * 2 and adder = x -> x + 3, then doubler.andThen(adder).apply(5) = adder(10) = 13, while doubler.compose(adder).apply(5) = doubler(8) = 16. In most pipeline scenarios, andThen reads more naturally because it follows the temporal sequence of operations: 'do this, then do that'."),
    ("Question 4: Why are primitive-specialised functional interfaces like IntPredicate and LongFunction important from a performance perspective?",
     "Generic types in Java use type erasure and require reference types. Function<Integer,Integer> must work with Integer objects, not raw int primitives. Every time you pass an int to such a function, the JVM autoboxes it — wrapping it in an Integer object on the heap. Every time the result is used as an int, it is unboxed. For code that processes millions of numeric values (financial calculations, data science pipelines, game physics), this constant boxing and unboxing creates millions of short-lived Integer objects per second, flooding the garbage collector with work. IntUnaryOperator, IntPredicate, IntFunction, and their Long and Double equivalents operate directly on primitive types with no boxing. In a microbenchmark processing one million integers, the difference between Function<Integer,Integer> and IntUnaryOperator can easily be two to five times faster throughput."),
    ("Question 5: How can you chain multiple Consumer operations, and in what order do they execute?",
     "Consumer<T>.andThen(Consumer<T> after) returns a composed Consumer that executes this consumer first, then the after consumer, in that order. The execution is strictly sequential, left to right. If any consumer throws an exception, the subsequent consumers in the chain are not executed, and the exception propagates to the caller. You can chain any number: Consumer<Order> log = o -> logger.info(o.toString()); Consumer<Order> save = o -> repo.save(o); Consumer<Order> notify = o -> emailService.send(o.getEmail()); Consumer<Order> pipeline = log.andThen(save).andThen(notify); pipeline.accept(order); This processes log, then save, then notify — and if save throws, notify is skipped."),
    ("Question 6: What is a BiFunction, and how does it differ from Function?",
     "BiFunction<T,U,R> represents a function that takes two arguments of types T and U and returns a result of type R. Function<T,R> takes one argument. BiFunction is used when a transformation genuinely requires two inputs: combining two objects, merging a key and a value, comparing two entities and producing a result. BiFunction provides andThen(Function<R,V>) which applies a second single-argument function to the result, but it does not provide compose() because there is no natural way to pre-compose a BiFunction with a single Function. BinaryOperator<T> is the special case of BiFunction where all three types are the same, which is used for reduction operations like summing or finding maximum."),
    ("Question 7: How would you design an API that uses functional interfaces to implement a configurable validation pipeline?",
     "Define a custom functional interface: @FunctionalInterface interface Rule<T> { ValidationResult check(T value); default Rule<T> and(Rule<T> next) { return value -> { ValidationResult r = this.check(value); return r.isValid() ? next.check(value) : r; }; } }. This enables composing rules: Rule<User> emailRule = u -> validateEmail(u.getEmail()); Rule<User> ageRule = u -> u.getAge() >= 18 ? ValidationResult.ok() : ValidationResult.fail(\"Under 18\"); Rule<User> fullRule = emailRule.and(ageRule); result = fullRule.check(user); This pipeline stops at the first failure (short-circuit). New rules can be added without modifying existing ones, which satisfies the Open/Closed Principle perfectly."),
    ("Question 8: What is the difference between Supplier<T> and a factory method, and when would you choose one over the other?",
     "A factory method is a static method on a class that creates and returns an object — it is compiled into a specific class and cannot be passed around as a value. A Supplier<T> is a zero-argument function that produces a T — it is a first-class value that can be stored in a variable, passed as a parameter, or returned from a method. When you need to defer object creation until it is actually needed (lazy initialisation), pass the factory strategy to a generic component, or switch between different creation strategies at runtime, Supplier is the right choice. If the creation logic is fixed and always used in the same way, a static factory method is simpler. The two are not mutually exclusive: you can create a Supplier by referencing a factory method as a constructor or method reference, like Supplier<User> s = User::new;"),
    ("Question 9: Explain how Predicate.not() introduced in Java 11 improves code readability compared to negate().",
     "Before Java 11, negating a predicate required either negate() on an existing Predicate instance or writing a lambda with a negation: list.stream().filter(s -> !s.isBlank()). With a method reference, you had to first assign the predicate: Predicate<String> blank = String::isBlank; and then use blank.negate(). Java 11 introduced the static Predicate.not(predicate) method that wraps any predicate in its negation inline: list.stream().filter(Predicate.not(String::isBlank)). This is significantly more readable than either alternative when method references are in use, because it reads naturally from left to right without creating an intermediate variable and without breaking the flow of the stream expression."),
    ("Question 10: How do functional interfaces relate to the Strategy design pattern, and why are lambdas a better implementation of Strategy in most cases?",
     "The Strategy pattern defines a family of algorithms, encapsulates each one in a class, and makes them interchangeable. In classic Java, this means an interface (say, SortStrategy) and multiple classes implementing it (QuickSortStrategy, MergeSortStrategy). When you want to pass a strategy, you instantiate one of these classes. With functional interfaces, SortStrategy becomes a functional interface — essentially Comparator — and each strategy is a lambda or method reference passed at the call site. The lambda version is superior in most practical cases because: there is no need to name trivial one-method classes; the strategy definition is co-located with its usage, making the code easier to read; lambdas are not independently testable (but neither are anonymous strategy classes); and the composition methods of functional interfaces (and, or, andThen) allow building complex strategies from simple ones without class hierarchies."),
],
},

# ─────────────────────────────────────────────────────────────────────────
{
"title": "Topic 3: Optional<T>",
"what_paras": [
    "Optional<T> is a container class introduced in Java 8 that explicitly represents a value that may or may not be present. It wraps a single value — or nothing at all — and provides a rich API for working with that possible absence in a functional, null-safe way. Its full class name is java.util.Optional<T>, and it lives in the java.util package alongside the rest of the collections framework.",
    "The crucial design point to understand is what Optional is and is not intended for. It is a return type — a way for a method to communicate to its caller that the result might not exist. It is not a general replacement for null, not meant as a field type, not meant as a method parameter type, and not meant as a collection element. Using it outside these bounds creates more problems than it solves.",
],
"why_paras": [
    "NullPointerException has been called the 'billion-dollar mistake' by Tony Hoare, the computer scientist who invented the null reference. In Java code prior to Optional, every method that might return no result either returned null or threw an exception. If it returned null, every caller had to remember to check for null before using the result. When a caller forgot, the program crashed with a NullPointerException at the point of use, which might be far from the origin of the null, making the bug hard to diagnose. And since null carried no information — it could not tell you why there was no result — these checks became mechanical noise disconnected from business logic.",
    "Optional forces the caller to confront the possibility of absence at the type system level. When a method returns Optional<User>, the type itself says: 'there might not be a user here'. The caller cannot simply call methods on the result without unwrapping it first. The API for unwrapping — orElse, orElseGet, orElseThrow, ifPresent, map, flatMap — all require the caller to specify what to do in the empty case. This transforms null handling from a runtime-discovered bug into a compile-time-forced design decision.",
],
"how_paras": [
    "Creating an Optional is straightforward. Optional.of(value) wraps a non-null value and throws NullPointerException immediately if the value is null. Optional.ofNullable(value) creates an Optional wrapping the value if non-null, or an empty Optional if null — this is the safe version to use when you are not certain the value is non-null. Optional.empty() creates an empty Optional without any value.",
    "Consuming an Optional safely should almost never involve get(). While get() exists and returns the value or throws NoSuchElementException if empty, it offers no advantage over a null check and is considered an antipattern. The preferred consumption methods are: orElse(defaultValue) which returns the value if present or a specified default if not; orElseGet(Supplier) which is the same but evaluates the Supplier lazily, computing the default only when needed; orElseThrow(ExceptionSupplier) which throws a specific meaningful exception when empty; and ifPresent(Consumer) which runs an action only when a value is present.",
    "Optional's real power lies in its transformation methods, which allow chaining without null checks. map(Function) applies a function to the value if present and wraps the result in a new Optional. If the mapping function returns null, map returns Optional.empty() rather than wrapping null, preserving null safety. flatMap(Function) is used when the mapping function itself returns an Optional, preventing the double-wrapping of Optional<Optional<T>> that map would produce. filter(Predicate) returns the Optional unchanged if the value satisfies the predicate, or Optional.empty() if it does not.",
    "Java 9 added three valuable methods to Optional. or(Supplier<Optional<T>>) returns the current Optional if non-empty, or the Optional produced by the Supplier if empty — enabling fallback chains across multiple data sources. ifPresentOrElse(Consumer, Runnable) handles both the present and absent cases in a single call, eliminating the need for an if-else around isPresent(). stream() converts the Optional to a Stream of zero or one element, which is invaluable for flattening collections of Optionals in stream pipelines using flatMap(Optional::stream).",
],
"when_paras": [
    "The canonical and endorsed use of Optional is as the return type of methods that perform a lookup or query that may produce no result. Repository methods like findById(long id) returning Optional<User> are the archetypal example. This pattern makes it immediately clear to every caller that the user might not exist, and forces them to decide what to do in that case — right at the call site, with domain-appropriate context.",
    "Optional should not be used as a method parameter type. If a parameter is sometimes absent, use method overloading to provide a version without that parameter. Should not be used as a field type in domain objects or entities because Optional is not Serializable, which breaks Java serialization, Hibernate mapping, and many frameworks. Should not be used inside collections — a collection of Optional<T> should instead be a collection of T from which absent values have already been filtered. And should not be used with primitives — use OptionalInt, OptionalLong, and OptionalDouble to avoid boxing overhead.",
],
"code": [
    "import java.util.Optional;",
    "",
    "// --- Creating Optional ---",
    "Optional<String> present  = Optional.of(\"Hello\");        // value present",
    "Optional<String> empty    = Optional.empty();              // explicitly empty",
    "Optional<String> nullable = Optional.ofNullable(null);     // safely wraps null -> empty",
    "",
    "// --- Safe consumption (preferred) ---",
    "String val1 = present.orElse(\"default\");                  // Hello",
    "String val2 = empty.orElseGet(() -> computeDefault());     // lazy: runs only if empty",
    "String val3 = empty.orElseThrow(() ->",
    "    new UserNotFoundException(\"User not found\"));          // throws if empty",
    "",
    "// --- Functional pipeline with map/flatMap ---",
    "// findUserById returns Optional<User>",
    "// User.getAddress() returns Optional<Address>",
    "Optional<String> city = findUserById(42)",
    "    .filter(User::isActive)             // keep only active users",
    "    .flatMap(User::getAddress)          // unwrap Optional<Address> correctly",
    "    .map(Address::getCity)              // extract city string",
    "    .map(String::trim);                 // clean it up",
    "String cityName = city.orElse(\"Unknown\");",
    "",
    "// --- Java 9: or() for fallback chains ---",
    "Optional<Config> config = loadFromFile(\"app.yaml\")",
    "    .or(() -> loadFromEnvVars())",
    "    .or(() -> Optional.of(Config.defaults()));",
    "",
    "// --- Java 9: ifPresentOrElse ---",
    "findUserById(id).ifPresentOrElse(",
    "    user -> log.info(\"Found: \" + user.getName()),",
    "    ()   -> log.warn(\"User not found for id \" + id)",
    ");",
    "",
    "// --- Java 9: stream() — integrate with stream pipelines ---",
    "// Flatten a list of Optional<String> into a Stream<String> (empty Optionals discarded)",
    "List<String> results = ids.stream()",
    "    .map(this::findById)              // Stream<Optional<String>>",
    "    .flatMap(Optional::stream)        // Stream<String>, empties removed",
    "    .collect(Collectors.toList());",
],
"pitfalls_paras": [
    "The most dangerous antipattern is using Optional.get() without a prior isPresent() check, or worse, trusting that an Optional will always have a value in a certain context. Optional.get() throws NoSuchElementException if the Optional is empty — this is no better than a NullPointerException and completely defeats the purpose of Optional. Always use orElse, orElseGet, or orElseThrow. If you find yourself calling get() frequently, it is a sign that you are not yet thinking in the Optional model.",
    "A performance trap lurks in orElse versus orElseGet. Many developers write optional.orElse(expensiveService.compute()) thinking the expression is only evaluated if the Optional is empty. This is wrong. orElse(expression) evaluates the expression unconditionally, every time, regardless of whether the Optional is present. Only orElseGet(() -> expensiveService.compute()) is lazy. This distinction is critical when the default computation involves database queries, network calls, or complex calculations.",
    "Optional should not be used as a field type in domain objects for several reasons. It is not Serializable, which causes failures when the object needs to be serialised for caching (Redis, Memcached), messaging (Kafka, JMS), or persistence (Hibernate). It adds a layer of heap indirection — every Optional is itself an object wrapping another object. And it creates confusion about the domain model: if a field is sometimes absent, this is better modelled as a nullable field internally with an Optional-returning accessor method.",
],
"insight_paras": [
    "The functional chaining style of Optional transforms how you write lookup logic. The classic null-check chain — if (user != null && user.getAddress() != null && user.getAddress().getCity() != null) { return user.getAddress().getCity(); } return 'Unknown'; — becomes: return findUser(id).flatMap(User::getAddress).map(Address::getCity).orElse('Unknown');. This is not just shorter; it is more correct, because it does not evaluate getAddress() twice (as the null-check version does), and it correctly handles the case where getAddress() might return a populated Address with a null city field.",
    "At the architectural level, Optional as a return type is a formal contract in your API. In Domain-Driven Design, a repository should return Optional<T> for findById and similar single-result queries, but should return an empty collection (never null, never Optional) for findAll and list queries. This distinction is semantic: findById can legitimately have no result; findAll has a result (even if that result is an empty list). Encoding this distinction in the type system makes the API self-documenting and removes entire classes of caller-side bugs.",
],
"questions": [
    ("Question 1: What is the fundamental difference between Optional.of() and Optional.ofNullable(), and when should each be used?",
     "Optional.of(value) is a strict wrapper: it creates an Optional containing the given value and immediately throws NullPointerException if the value is null. Its purpose is to express a postcondition: 'this value is definitely not null; if it somehow is, that is a programming error that should fail loudly right here'. Optional.ofNullable(value) is a lenient wrapper: it creates a non-empty Optional if the value is non-null, or an empty Optional if it is null. Its purpose is to bridge the gap between null-returning legacy APIs and the Optional-based functional world. Use ofNullable() when calling third-party or legacy code whose nullability you cannot control, and use of() when you know the value is non-null and want the program to fail immediately if that expectation is violated."),
    ("Question 2: Why is Optional.get() considered an antipattern, and what should be used instead?",
     "Optional.get() retrieves the value if present but throws NoSuchElementException if the Optional is empty. This is exactly the same problem as calling a method on a null reference — you get a runtime exception at the point of use rather than a compile-time error. The whole point of Optional is to force callers to handle the empty case explicitly. Using get() without checking isPresent() first bypasses this guarantee. The alternatives are: orElse(defaultValue) for a static default, orElseGet(Supplier) for a lazily computed default, orElseThrow(ExceptionSupplier) for a domain-specific exception, or ifPresent(Consumer) / ifPresentOrElse(Consumer, Runnable) for side-effectful handling. Only use get() when you have just called isPresent() in the immediately preceding line, and even then ifPresent() is cleaner."),
    ("Question 3: Explain the critical performance difference between orElse() and orElseGet().",
     "This is one of the most consequential distinctions in the Optional API. optional.orElse(expression) evaluates expression eagerly — unconditionally, every single time, regardless of whether the Optional has a value. If expression is a database query, a network call, or even just new ArrayList<>(), it runs every time, even when the Optional is non-empty and the default will never be used. optional.orElseGet(() -> expression) evaluates the Supplier lazily — only when the Optional is empty. The performance difference in a hot code path that processes thousands of non-empty Optionals per second can be dramatic if the default computation is expensive. The rule is: use orElse() only for literals and simple constant expressions; use orElseGet() for everything else."),
    ("Question 4: What is the difference between map() and flatMap() in Optional, and when does using the wrong one cause a problem?",
     "map(Function<T,R>) applies a function to the Optional's value (if present) and wraps the result in a new Optional<R>. It is the right choice when the mapping function returns a plain value. flatMap(Function<T,Optional<R>>) is used when the mapping function itself returns an Optional<R>. If you used map() with a function that returns Optional, you would get Optional<Optional<R>> — a doubly-wrapped Optional that is difficult to work with. The classic example: user.getAddress() returns Optional<Address>. If you write userOptional.map(User::getAddress), you get Optional<Optional<Address>>, which requires an additional call to get() or flatMap() to unwrap. Writing userOptional.flatMap(User::getAddress) gives you Optional<Address> directly, which is what you want."),
    ("Question 5: Why should Optional not be used as a field type in Java classes?",
     "There are three concrete reasons. First, Optional does not implement java.io.Serializable. Any class with an Optional field cannot be serialised using Java's built-in serialisation mechanism, which breaks integration with frameworks like Hibernate (which uses bytecode manipulation that can involve serialisation), caches like Redis, message queues like JMS or Kafka, and HTTP session storage. Second, Optional is a reference type on the heap — every Optional field is an additional object allocation and GC-visible pointer, which matters in high-throughput systems. Third, it creates a confused domain model: an entity like User with Optional<Address> address as a field implies that the absence of an address is a normal domain condition, but also that the User object itself is mutable (since Optional fields can be set to present or empty), which conflicts with the value-based semantics Optional implies. The clean pattern is: keep the field nullable internally (private Address address;) and return Optional from the accessor: public Optional<Address> getAddress() { return Optional.ofNullable(address); }"),
    ("Question 6: What did Java 9 add to Optional and why are those additions significant?",
     "Java 9 added three methods that substantially improved Optional's usefulness in functional pipelines. The first is or(Supplier<Optional<T>>), which returns the current Optional if non-empty, or the Optional produced by the supplier if empty. This enables elegant fallback chains: findInCache(id).or(() -> findInDatabase(id)).or(() -> Optional.of(DEFAULT)). The second is ifPresentOrElse(Consumer, Runnable), which handles both the present and absent cases in a single expression rather than requiring an if-isPresent() else block. The third is stream(), which returns a Stream containing either zero elements (if empty) or one element (if present). This integrates Optional seamlessly with stream pipelines: ids.stream().map(this::findById).flatMap(Optional::stream) turns a Stream<Optional<T>> into a Stream<T> with all empty Optionals automatically filtered out — without calling filter(Optional::isPresent).map(Optional::get) which was the verbose pre-Java-9 workaround."),
    ("Question 7: How does Optional relate to null-safety features in other modern languages?",
     "Kotlin has nullable types built into its type system: String is never null, String? can be null. The compiler enforces null safety — you cannot call methods on String? without explicit null handling using the safe-call operator (?.) or the Elvis operator (?:). Optional in Java is a library solution, not a language-level one: developers can still return null from methods that claim to return Optional<T>, and callers can still call isPresent() and then get() without actually handling the absent case meaningfully. Kotlin's approach is stricter and catches more bugs at compile time. Java's approach is more compatible with the vast existing codebase of null-returning legacy code and gives developers more flexibility. The fundamental tradeoff is enforcement versus pragmatism, and it reflects the different design philosophies of the two languages."),
    ("Question 8: Write an Optional-based lookup chain that searches a user in cache, then database, then creates a default.",
     "UserCache cache = ...; UserRepository repo = ...; long userId = 42; Optional<User> user = cache.findById(userId).or(() -> repo.findById(userId)).or(() -> { User defaultUser = User.createGuest(userId); return Optional.of(defaultUser); }); user.ifPresentOrElse(u -> log.info(\"Serving user: \" + u.getName()), () -> log.warn(\"Even default creation failed\")); This pattern is clean because each source is completely encapsulated, the chain short-circuits on the first success, and the handling of both present and absent cases is at the end in one place, separated from the lookup logic."),
    ("Question 9: How do you handle an Optional inside a Stream pipeline efficiently in Java 9+?",
     "The idiomatic Java 9+ approach uses Optional.stream(). When you have a list of identifiers and want to look up each one but keep only those that exist: List<String> userNames = userIds.stream().map(repo::findById).flatMap(Optional::stream).map(User::getName).collect(Collectors.toList()); The flatMap(Optional::stream) step converts each Optional<User> into either a zero-element stream (if empty) or a one-element stream (if present), and flatMap flattens these into a single Stream<User>. Before Java 9, this required: .filter(Optional::isPresent).map(Optional::get) which is more verbose and requires knowing to use filter-then-get — a pattern that is easy to get wrong."),
    ("Question 10: What is the relationship between Optional and functional programming's Maybe monad?",
     "Optional<T> is Java's implementation of the Maybe monad from functional programming. A monad is a design pattern for chaining computations that may fail or produce no result. Maybe<T> in Haskell (and Option<T> in Scala) represents a value of type T that might be absent. The map() method on Optional corresponds to fmap in Haskell — applying a function to the value inside the container without unwrapping it. The flatMap() method corresponds to bind (>>=) — chaining computations that themselves might produce empty results without getting nested containers. Optional satisfies the three monad laws: left identity (Optional.of(x).flatMap(f) equals f.apply(x)), right identity (o.flatMap(Optional::of) equals o), and associativity. Understanding this connection helps explain why Optional works the way it does — the API is not arbitrary; it is derived from mathematical properties that guarantee predictable composition."),
],
},

# ─────────────────────────────────────────────────────────────────────────
{
"title": "Topic 4: The Streams API",
"what_paras": [
    "The Streams API, introduced in Java 8 as part of the java.util.stream package, provides a declarative, functional approach to processing sequences of elements. A stream is not a data structure — it does not store elements the way a List or Set does. Instead, it is a pipeline through which elements flow from a source, are transformed by a series of intermediate operations, and ultimately produce a result via a terminal operation. The key philosophical shift is from 'how to iterate' (imperative) to 'what to compute' (declarative).",
    "Streams are built around three key properties. They are lazy: intermediate operations are not executed until a terminal operation is called. They are sequential by default but can be made parallel with a single method call. And they are consumed once: once a terminal operation has been called on a stream, the stream is exhausted and cannot be reused — attempting to do so throws IllegalStateException.",
],
"why_paras": [
    "The traditional approach to processing a collection in Java involved explicit for-loops, mutable accumulator variables, and temporary intermediate collections. To filter a list of employees, extract their salaries, sort them, and compute the average, you might write fifteen lines of imperative code with three separate loops and two intermediate ArrayLists. This code is not wrong, but it is difficult to read because the high-level intent (compute average salary of active employees sorted by department) is buried in the mechanics of iteration.",
    "Streams separate the what from the how. You express your intent as a chain of well-named operations — filter, map, sorted, collect — and the runtime handles the iteration. This has three concrete benefits. First, readability: the code reads like a description of the problem rather than a solution algorithm. Second, optimisation: the stream runtime can fuse operations, avoid creating intermediate collections, and short-circuit evaluation when possible. Third, parallelism: calling .parallelStream() instead of .stream() distributes the work across all CPU cores without any changes to the pipeline itself.",
],
"how_paras": [
    "Every stream pipeline consists of three parts. The source creates the stream from existing data: Collection.stream(), Arrays.stream(array), Stream.of(elements), Stream.generate(Supplier), Stream.iterate(seed, function), or IntStream.range(start, end). Intermediate operations transform the stream and return a new stream, allowing chaining. They are lazy — they register the transformation but do not execute it. Terminal operations consume the stream, trigger execution of the entire pipeline, and produce a result or a side effect.",
    "The most commonly used intermediate operations are: filter(Predicate) which removes elements that do not match the condition; map(Function) which transforms each element into another type or value; flatMap(Function) which transforms each element into a stream and flattens all resulting streams into one; sorted() and sorted(Comparator) which sort elements; distinct() which removes duplicates; limit(n) and skip(n) which control the size of the stream; and peek(Consumer) which allows inspecting elements for debugging without modifying them.",
    "Terminal operations materialise the pipeline. collect(Collector) is the most powerful, converting the stream into a collection, map, string, or custom aggregation. forEach(Consumer) performs a side effect on each element. reduce(identity, BinaryOperator) accumulates all elements into a single result. count() returns the number of elements. min(Comparator) and max(Comparator) find the extreme values. findFirst() and findAny() return the first or any matching element as an Optional. anyMatch, allMatch, and noneMatch test whether conditions hold across the stream and short-circuit as soon as possible.",
    "The Collectors utility class is essential to mastering streams. Collectors.toList(), toSet(), and toMap() convert streams to collections. Collectors.groupingBy(classifier) groups elements into a Map<K, List<T>>. Collectors.partitioningBy(predicate) splits elements into a Map<Boolean, List<T>>. Collectors.joining(delimiter, prefix, suffix) concatenates string elements. Collectors.counting(), summingInt(), averagingDouble() produce numeric aggregations. Collectors.groupingBy with a downstream collector enables complex nested aggregations in a single stream pass.",
    "Parallel streams use the ForkJoinPool.commonPool() to split the source, process chunks concurrently, and combine results. The split strategy depends on the source: ArrayList splits efficiently; LinkedList does not. The combination step requires that the BinaryOperator used in reduce() be associative — the result must be the same regardless of the order in which partial results are combined. Parallel streams are most effective for CPU-bound operations on large datasets with stateless transformations. They are harmful for small datasets, I/O-bound work, or operations with shared mutable state.",
],
"when_paras": [
    "Streams are the right choice when you are performing one or more transformations on a collection and the pipeline can be expressed declaratively. When you need the result to flow into another pipeline, streams compose naturally. When you might want to switch to parallel processing in the future, streams make that transition trivial. Use traditional for-loops when: you need to modify the source collection during iteration, you need early exit with complex state (though findFirst/anyMatch handle many cases), or when the operation is so simple that a stream would add no clarity.",
],
"code": [
    "import java.util.stream.*;",
    "import java.util.*;",
    "",
    "// Basic pipeline: filter -> map -> collect",
    "List<Employee> seniors = employees.stream()",
    "    .filter(e -> e.getYearsOfExperience() >= 5)",
    "    .filter(Employee::isActive)",
    "    .sorted(Comparator.comparing(Employee::getName))",
    "    .collect(Collectors.toList());",
    "",
    "// flatMap: one-to-many transformation",
    "// Each department has a list of employees; get all employees flat",
    "List<Employee> allEmployees = departments.stream()",
    "    .flatMap(dept -> dept.getEmployees().stream())",
    "    .distinct()",
    "    .collect(Collectors.toList());",
    "",
    "// reduce: custom aggregation",
    "Optional<BigDecimal> totalSalary = employees.stream()",
    "    .map(Employee::getSalary)",
    "    .reduce(BigDecimal::add);",
    "",
    "// Collectors.groupingBy with downstream collector",
    "Map<String, Double> avgSalaryByDept = employees.stream()",
    "    .collect(Collectors.groupingBy(",
    "        Employee::getDepartment,",
    "        Collectors.averagingDouble(e -> e.getSalary().doubleValue())",
    "    ));",
    "",
    "// Collectors.joining — build a CSV line",
    "String csv = employees.stream()",
    "    .map(Employee::getName)",
    "    .collect(Collectors.joining(\", \", \"[\", \"]\"));",
    "",
    "// Infinite stream with lazy evaluation",
    "// Generate first 10 Fibonacci numbers",
    "Stream.iterate(new long[]{0, 1}, f -> new long[]{f[1], f[0] + f[1]})",
    "    .limit(10)",
    "    .map(f -> f[0])",
    "    .forEach(System.out::println);",
    "",
    "// Parallel stream — CPU-bound large dataset",
    "OptionalDouble avgAge = employees.parallelStream()",
    "    .mapToInt(Employee::getAge)",
    "    .average();",
    "",
    "// Java 12: Collectors.teeing — two collectors in one pass",
    "record Stats(double sum, long count) {}",
    "Stats stats = employees.stream()",
    "    .collect(Collectors.teeing(",
    "        Collectors.summingDouble(e -> e.getSalary().doubleValue()),",
    "        Collectors.counting(),",
    "        Stats::new",
    "    ));",
    "double average = stats.sum() / stats.count();",
],
"pitfalls_paras": [
    "The single most common stream mistake is attempting to reuse a stream after its terminal operation has been called. A stream is a one-time-use pipeline, not a reusable view of the data. If you call collect() on a stream and then try to call another terminal operation on the same stream, you will get IllegalStateException: stream has already been operated upon or closed. If you need to process the same data multiple times, call stream() again from the original source collection.",
    "Modifying the source collection while a stream pipeline is processing it — whether in an intermediate operation or a terminal operation — leads to ConcurrentModificationException or undefined behaviour. This includes calling list.remove() inside a filter predicate or a forEach. The correct pattern is to collect your results first, then modify the source based on the results.",
    "Stateful lambdas inside parallel stream pipelines are a subtle source of race conditions. If a lambda captures and modifies shared mutable state — an external counter, a shared list — concurrent execution by multiple threads will produce incorrect results. All lambda operations in a parallel stream should be stateless: their result should depend only on their input, not on any shared external state.",
    "The performance characteristics of parallel streams are often misunderstood. For a list of 100 elements, the overhead of splitting work, scheduling ForkJoinPool tasks, and merging results typically takes longer than simply processing the elements sequentially. Parallel streams provide throughput benefits only for large datasets (usually 100,000 or more elements) with CPU-bound, stateless operations. Always benchmark with your actual data and hardware before committing to parallel streams.",
],
"insight_paras": [
    "At the architecture level, think of stream pipelines as queries expressed in Java code. Collectors.groupingBy() with a downstream collector gives you the equivalent of SQL GROUP BY with aggregate functions — but type-safe, with IDE support, and integrated with the rest of your Java code. For generating reports and analytics, a single carefully constructed stream pipeline can often replace multiple database queries and intermediate data manipulations.",
    "Stream laziness enables a powerful pattern called short-circuit pipelines. findFirst(), anyMatch(), and limit() all short-circuit — they stop consuming elements as soon as their condition is satisfied. This means Stream.iterate(1, n -> n+1).filter(n -> isPrime(n)).findFirst() will correctly find the first prime without generating all integers first. Designing your pipelines with laziness in mind — putting the most selective filter first, using limit() when you only need a subset — can dramatically reduce the amount of work done, especially for large or infinite sources.",
],
"questions": [
    ("Question 1: Explain the difference between intermediate and terminal operations and why this distinction matters.",
     "Intermediate operations (filter, map, flatMap, sorted, distinct, limit, skip, peek) are lazy: they do not process any elements. Instead, they register a transformation on the pipeline and return a new Stream representing the pipeline-so-far. No actual work happens. Terminal operations (collect, forEach, reduce, count, findFirst, min, max, anyMatch, allMatch, noneMatch) trigger execution of the entire pipeline from source to result. This distinction matters for two reasons. First, it enables optimisation: the runtime can fuse multiple operations (for example, filter followed by map followed by limit) into a single traversal of the source, avoiding the creation of intermediate collections. Second, it enables short-circuiting: a terminal operation like findFirst() can stop the pipeline after processing the very first matching element, even if the source has millions of elements."),
    ("Question 2: What is the difference between map() and flatMap(), and when must you use flatMap?",
     "map(Function<T,R>) applies a function to each element and produces a new stream where each element has been replaced by the function's result. It is a one-to-one transformation: one input element, one output element. flatMap(Function<T,Stream<R>>) applies a function to each element that produces a stream of results, then flattens all those streams into a single output stream. It is a one-to-many transformation. You must use flatMap whenever a single input element corresponds to zero or more output elements. The canonical example is words.stream().flatMap(word -> Arrays.stream(word.split(''))) which splits each word into characters and produces a flat stream of all characters from all words. If you used map() instead, you would get a Stream<Stream<Character>> which cannot be further processed as a flat sequence."),
    ("Question 3: Explain how stream laziness works with a concrete example involving an infinite stream.",
     "Stream.iterate(1, n -> n + 1) creates an infinite stream of integers starting at 1. If streams were eager, calling iterate would immediately try to generate all integers, looping forever. Because streams are lazy, iterate() does not generate any elements at all — it creates a pipeline stage that knows how to generate the next element on demand. When you chain .filter(n -> n % 2 == 0).map(n -> n * n).limit(5).collect(toList()), the collect terminal operation pulls elements through the pipeline one by one: generate 1 (fails filter), generate 2 (passes filter, map to 4), generate 3 (fails filter), generate 4 (passes filter, map to 16), and so on until limit(5) is satisfied. Only 9 elements are generated from the infinite source — just enough to produce 5 even squares. This demonstrates how laziness transforms an impossible infinite computation into a perfectly finite one."),
    ("Question 4: How does Collectors.groupingBy() work with downstream collectors?",
     "Collectors.groupingBy(classifier) takes a Function that maps each element to a key and produces a Map<K, List<T>> where each key maps to the list of elements that produced that key. With a downstream collector, groupingBy(classifier, downstream), the downstream collector is applied to each group. For example, groupingBy(Employee::getDepartment, Collectors.averagingDouble(Employee::getSalary)) groups employees by department and then computes the average salary within each group, producing a Map<String, Double>. You can nest downstream collectors: groupingBy(dept, groupingBy(Employee::getLevel)) produces a Map<String, Map<String, List<Employee>>> — employees grouped by department, then by level within each department. This nesting can express complex aggregations in a single pass without any temporary collections."),
    ("Question 5: What is the difference between findFirst() and findAny(), and when does the distinction matter?",
     "findFirst() always returns the first element in the stream's encounter order — for an ordered stream like a List, this is guaranteed to be the first element that passes all preceding filter stages. findAny() is permitted to return any element that passes the pipeline — it makes no guarantee about which element is returned. For sequential streams, findAny() typically returns the first element, but this is an implementation detail, not a contract. The distinction matters critically for parallel streams: findFirst() on a parallel stream requires the threads to coordinate to determine which partial result was 'first', adding synchronisation overhead. findAny() on a parallel stream allows whichever thread finishes first to return its result with no coordination, providing significantly better performance. Use findFirst() when the specific ordering matters; use findAny() when any matching element is acceptable and you want optimal parallel performance."),
    ("Question 6: Explain reduce() and the significance of the identity element.",
     "reduce(T identity, BinaryOperator<T> accumulator) combines all elements of the stream into a single result by repeatedly applying the accumulator to the running result and the next element. The identity is the starting value — it is returned as the result for an empty stream. For summing integers, the identity is 0 (because 0 + x = x for any x). For multiplying, it is 1 (because 1 * x = x). For string concatenation, it is the empty string. The mathematical requirement for the identity is: identity op x equals x for all x. If this property does not hold, reduce() on a parallel stream will produce wrong results because the identity is used as the starting value for each sub-computation before the results are merged. The overload without an identity, reduce(BinaryOperator<T>), returns Optional<T> to handle the empty stream case correctly."),
    ("Question 7: When should you use parallel streams, and what conditions make them dangerous?",
     "Parallel streams are beneficial when: the dataset is large (typically 100,000 or more elements), the operations are CPU-bound and stateless, the source splits efficiently (ArrayList yes, LinkedList no), and the combining step is cheap. They are dangerous when: lambdas capture and modify shared mutable state (race conditions), operations have order-dependent semantics and the stream is ordered (coordination overhead), the operations are I/O-bound (more threads do not help when they are all waiting on the same I/O), or the dataset is small (threading overhead dominates). The most important rule: benchmark first. Many developers who introduced parallel streams into production code expecting a speedup found that the small dataset size or I/O bottleneck made it slower. Never add parallelism as a premature optimisation."),
    ("Question 8: How do you convert between arrays and streams, including primitive streams?",
     "To create a stream from an array of objects, use Arrays.stream(array) or Stream.of(array). For primitive arrays, use Arrays.stream(intArray) which returns an IntStream, Arrays.stream(longArray) for LongStream, and Arrays.stream(doubleArray) for DoubleStream. To convert a stream back to an array, use stream.toArray() for Object[], or stream.toArray(SomeType[]::new) for a typed array, or intStream.toArray() for int[]. The primitive streams (IntStream, LongStream, DoubleStream) are important because they avoid boxing overhead and provide specialised methods like sum(), average(), summaryStatistics(), and range(). To box a primitive stream into an object stream: IntStream.of(1,2,3).boxed() returns a Stream<Integer>. To unbox: stream.mapToInt(Integer::intValue) returns an IntStream."),
    ("Question 9: Explain Collectors.toMap() including how to handle duplicate keys and how to specify the map implementation.",
     "Collectors.toMap(keyMapper, valueMapper) converts a stream into a Map where each element's key and value are provided by the two functions. If two elements produce the same key, it throws IllegalStateException. To handle duplicates, use the three-argument form: toMap(keyMapper, valueMapper, mergeFunction) where mergeFunction decides how to combine two values that map to the same key — for example, (existing, replacement) -> existing keeps the first, and (a, b) -> a + b merges string values. To control the Map implementation, use the four-argument form: toMap(keyMapper, valueMapper, mergeFunction, LinkedHashMap::new) which uses a LinkedHashMap instead of the default HashMap, preserving insertion order. A common production pattern: employees.stream().collect(toMap(Employee::getId, e -> e, (a, b) -> a, TreeMap::new)) creates a sorted TreeMap of employees by ID, keeping the first encountered on duplicates."),
    ("Question 10: What is Collectors.teeing() and what problem does it solve elegantly?",
     "Collectors.teeing(downstream1, downstream2, merger), introduced in Java 12, applies two collectors simultaneously to the same stream and then combines their results using the merger function. The problem it solves is computing two different aggregations in a single pass without collecting to a list first. For example, computing both the sum and count of salaries to calculate the average previously required either collecting to a list (two passes), or using summaryStatistics() (which only works for numeric types). With teeing: employees.stream().collect(Collectors.teeing(Collectors.summingDouble(Employee::getSalary), Collectors.counting(), (sum, count) -> sum / count)) computes the average in a single, elegant stream pass. This is particularly valuable for processing large streams where materialising an intermediate list would be memory-prohibitive."),
],
},

# ─────────────────────────────────────────────────────────────────────────
{
"title": "Topic 5: Method References",
"what_paras": [
    "A method reference is a compact, readable way to refer to an existing method (or constructor) and use it as a lambda expression. They use the double-colon (::) syntax and can be thought of as lambdas where the body is a single method call with the lambda's parameters passed directly to that method. The compiler validates that the referenced method's signature is compatible with the target functional interface at compile time.",
    "There are four kinds of method references. Each kind corresponds to a different way of referencing a method based on whether it is static or instance-level, and whether a specific instance is captured or the instance comes from the lambda's parameter.",
],
"why_paras": [
    "Method references exist because a significant fraction of lambda expressions in real code have exactly one job: call an existing method and pass through the parameters. When you write s -> s.toUpperCase(), you are not doing anything special — you are just delegating to String.toUpperCase(). Writing String::toUpperCase communicates the same thing more clearly: 'for each element, call toUpperCase on it'. The method reference removes the noise of parameter declaration and explicit invocation, letting the reader focus on the semantic content: what method is being applied.",
    "Beyond conciseness, method references improve refactoring safety. If you rename a method, a method reference pointing to it will break at compile time, helping you find all usages. A lambda that calls the method by name (s -> s.renamedMethod()) will also break, but the error is slightly more obscure. Method references make the relationship between the stream pipeline and the domain model explicit.",
],
"how_paras": [
    "The first kind is a static method reference, written as ClassName::staticMethodName. It is equivalent to a lambda that calls the static method with the lambda's parameters: Integer::parseInt is equivalent to (s) -> Integer.parseInt(s), and it can be used wherever a Function<String, Integer> is expected. The second kind is a bound instance method reference, written as instance::instanceMethodName. A specific object instance is captured at the time the reference is created, and that same instance is used for all calls: System.out::println captures the System.out PrintStream and is equivalent to x -> System.out.println(x).",
    "The third kind is an unbound instance method reference, written as ClassName::instanceMethodName. No instance is captured; instead, the first parameter of the lambda becomes the receiver of the method call. String::toUpperCase is equivalent to (s) -> s.toUpperCase() — for each String s passed in, call toUpperCase on that s. This kind is used extensively in stream map() operations. The fourth kind is a constructor reference, written as ClassName::new. It is equivalent to a lambda that creates a new instance of the class: ArrayList::new is equivalent to () -> new ArrayList<>(), and String::new is equivalent to (chars) -> new String(chars).",
],
"when_paras": [
    "Use a method reference whenever a lambda expression's body is exactly a single method call with no intermediate transformations and the parameters are passed through unchanged. The decision is purely one of readability: if the method reference is more expressive than the lambda, use the reference. If the method name does not clearly communicate the intent — for example, if you are using a method reference in a context where the operation is not obvious from the name alone — a descriptive lambda might serve readers better. The golden rule is: code is read far more often than it is written, so optimize for readability, not brevity.",
],
"code": [
    "// 1. Static method reference: ClassName::staticMethod",
    "//    Equivalent lambda: s -> Integer.parseInt(s)",
    "Function<String, Integer> parser = Integer::parseInt;",
    "List<Integer> numbers = List.of(\"1\",\"2\",\"3\").stream()",
    "    .map(Integer::parseInt)",
    "    .collect(Collectors.toList()); // [1, 2, 3]",
    "",
    "// 2. Bound instance method reference: instance::method",
    "//    Captures a specific object; equivalent to x -> logger.log(x)",
    "Logger logger = Logger.getLogger(\"app\");",
    "Consumer<String> logInfo = logger::info;",
    "Consumer<String> printer = System.out::println; // captured System.out",
    "",
    "// 3. Unbound instance method reference: ClassName::method",
    "//    First parameter becomes the receiver; equivalent to s -> s.toUpperCase()",
    "List<String> upper = List.of(\"hello\",\"world\").stream()",
    "    .map(String::toUpperCase)     // s -> s.toUpperCase()",
    "    .collect(Collectors.toList()); // [HELLO, WORLD]",
    "",
    "// Sorting with unbound method reference",
    "employees.sort(Comparator.comparing(Employee::getName)     // e -> e.getName()",
    "                         .thenComparingInt(Employee::getAge)); // e -> e.getAge()",
    "",
    "// 4. Constructor reference: ClassName::new",
    "//    Equivalent lambda: () -> new ArrayList<>()",
    "Supplier<List<String>>     listFactory = ArrayList::new;",
    "Function<String, StringBuilder> sbFactory  = StringBuilder::new;",
    "",
    "// Constructor reference as a stream collector",
    "// toArray with typed array constructor",
    "String[] arr = names.stream().toArray(String[]::new);",
    "",
    "// Constructor reference to create DTOs from entities",
    "List<UserDTO> dtos = users.stream()",
    "    .map(UserDTO::new)   // assumes UserDTO(User user) constructor exists",
    "    .collect(Collectors.toList());",
],
"pitfalls_paras": [
    "Overloaded methods can cause ambiguity with method references. System.out::println seems straightforward, but println is overloaded for boolean, int, long, float, double, char, char[], Object, and String. When you use System.out::println as a Consumer<String>, the compiler correctly resolves it to println(String). But when used as Consumer<Object>, the compiler might not resolve it unambiguously. In such cases, the compiler will report an error and you must either use an explicit lambda with a cast or specify the target type explicitly.",
    "Method references cannot be used when the lambda body requires any transformation of the parameters before passing them. If you need to call a method with different parameters than what the functional interface provides — for example, wrapping the argument in a different object, or passing a constant alongside the parameter — you must use a lambda. Trying to shoehorn complex logic into a method reference by creating a new method just to have something to reference is over-engineering; a lambda is cleaner in such cases.",
],
"insight_paras": [
    "In production codebases, method references serve as living documentation of the transformation pipeline. A stream pipeline reading employees.stream().filter(Employee::isActive).sorted(Comparator.comparing(Employee::getDepartment)).map(Employee::getName).collect(toList()) communicates a complete data transformation story entirely through the names of the methods involved, with no noise. Compare this to the equivalent for-loop code and the improvement in readability is immediately apparent. When designing domain objects, think about which methods will be used as method references in streams — giving them clear, verb-phrase names improves every pipeline that uses them.",
],
"questions": [
    ("Question 1: Describe all four types of method references with concrete examples of each.",
     "The first type is a static method reference: ClassName::staticMethod. Integer::parseInt references the static parseInt method and is equivalent to the lambda s -> Integer.parseInt(s). It is used wherever a Function<String,Integer> is expected. The second type is a bound instance method reference: specificInstance::instanceMethod. System.out::println captures the specific System.out object and is equivalent to x -> System.out.println(x). The third type is an unbound instance method reference: ClassName::instanceMethod. String::toUpperCase does not capture an object; the first lambda parameter becomes the object on which the method is called, equivalent to s -> s.toUpperCase(). The fourth type is a constructor reference: ClassName::new. ArrayList::new is equivalent to () -> new ArrayList<>() and can be used wherever a Supplier<ArrayList> or a compatible interface is expected."),
    ("Question 2: What is the fundamental difference between a bound and an unbound instance method reference?",
     "In a bound instance method reference (instance::method), a specific object instance is captured at the point where the reference is created and stored. Every call to the resulting functional interface invokes the method on that same captured instance. System.out::println always calls println on the specific PrintStream object that was System.out at the time the reference was created. In an unbound instance method reference (ClassName::method), no instance is captured. Instead, the instance comes from the first argument passed to the functional interface at call time. String::toUpperCase receives a String s as its parameter and calls toUpperCase on that s. This is why unbound references can be used as Function<String,String> while bound references look more like Consumer-shaped interfaces where the instance is fixed."),
    ("Question 3: When would a method reference fail to compile where an equivalent lambda would succeed?",
     "Method references fail when: the compiler cannot resolve which overload of the method to use for the given functional interface context, the method is not accessible (private or different package), or the method's parameter types do not align with the functional interface signature after accounting for the instance. The classic overload ambiguity case: List<String> list = ...; list.stream().forEach(System.out::println) works fine because Consumer<String> tells the compiler to use println(String). But Function<Object,Void> f = System.out::println would fail because the compiler cannot determine whether you mean println(Object), println(String), or another overload. An explicit lambda like x -> System.out.println(x) resolves this because the compiler can see the assignment context more clearly."),
    ("Question 4: How do constructor references work with generic types and with array creation?",
     "For generic types, the compiler infers the type parameter from the target functional interface. Supplier<ArrayList<String>> factory = ArrayList::new; — the compiler infers that ArrayList::new should create an ArrayList<String> based on the Supplier<ArrayList<String>> target type. For parameterised constructors: BiFunction<String,Integer,StringBuilder> sb = StringBuilder::new; references the StringBuilder(String s, int capacity) constructor because the BiFunction signature matches. For arrays: int[]::new is a constructor reference for int arrays with a given size. It matches IntFunction<int[]>: IntFunction<int[]> arrayFactory = int[]::new; and is used in stream.toArray(String[]::new) to create a properly typed String array."),
    ("Question 5: Can you use a method reference to call a method that throws a checked exception? How?",
     "You can use a method reference to a method that throws a checked exception, but only when the target functional interface's abstract method declares the same (or a compatible) checked exception in its throws clause. Files.readAllLines(Path path) throws IOException. You can use Files::readAllLines as a reference where the target interface declares throws IOException: ThrowingFunction<Path,List<String>> reader = Files::readAllLines; where ThrowingFunction is a custom @FunctionalInterface that declares throws IOException. You cannot use it with standard Function<Path,List<String>> because Function.apply() does not declare IOException. This constraint is the compiler enforcing that exception handling obligations declared by a method are not silently swallowed at the call site."),
    ("Question 6: How does the compiler choose which method reference to use when a method is overloaded?",
     "The compiler uses the target functional interface's abstract method signature to disambiguate overloaded method references. The method reference must match the exact parameter types of the functional interface's abstract method. For bound references like obj::method, the compiler matches the functional interface parameter types against the method's parameter types (excluding the receiver). For unbound references like ClassName::method, the compiler matches the functional interface's first parameter type against the class type and subsequent parameters against the method's parameter types. If multiple overloads match the target type, the compiler reports an ambiguity error, and you must either use an explicit lambda or cast the method reference target to a specific functional interface type."),
    ("Question 7: What is the performance difference between a method reference and its equivalent lambda?",
     "There is no meaningful performance difference between a method reference and its equivalent lambda at the bytecode level. Both are compiled using invokedynamic. The JVM's JIT compiler optimises both in the same way — after warmup, calling List.of('a','b').stream().map(String::toUpperCase) and .map(s -> s.toUpperCase()) generates equivalent machine code. Method references are preferred for readability reasons, not performance reasons. The one indirect performance consideration is that non-capturing lambdas and method references can both be represented as singletons by the JVM, avoiding per-call object allocation, but this is true of both forms equally."),
    ("Question 8: How are method references useful when mapping entities to DTOs in a service layer?",
     "Constructor references are the cleanest tool for DTO mapping when there is a constructor that accepts the entity. If UserDTO has a UserDTO(User user) constructor, the mapping pipeline becomes: users.stream().map(UserDTO::new).collect(toList()). The code reads exactly like its intent: 'for each User, create a new UserDTO'. This is cleaner than users.stream().map(u -> new UserDTO(u)).collect(toList()) and far cleaner than a for-loop. For more complex mapping, unbound method references to a mapper class's instance method work well: UserMapper mapper = new UserMapper(); users.stream().map(mapper::toDTO).collect(toList()). The mapper::toDTO reference captures the specific mapper instance, so any mapper state or configuration is preserved across all calls."),
    ("Question 9: Explain how method references interact with Comparator factory methods.",
     "The Comparator class provides static factory methods that accept method references and create Comparators, enabling very readable sort expressions. Comparator.comparing(Employee::getName) creates a Comparator that sorts Employees by name — the method reference Employee::getName is an unbound instance reference used as a key extractor Function<Employee,String>. Chaining: Comparator.comparing(Employee::getDepartment).thenComparing(Employee::getName).thenComparingInt(Employee::getAge) creates a multi-key comparator entirely from method references. The entire sort logic reads like an English sentence: sort by department, then by name, then by age. Reversing: Comparator.comparing(Employee::getSalary).reversed() sorts by salary descending. These patterns are idiomatic Java 8+ and replace verbose multi-field Comparator implementations."),
    ("Question 10: What are the best practices for deciding between a method reference and a lambda in code reviews?",
     "The primary criterion is readability in context. Prefer a method reference when: the method name clearly communicates the intent of the transformation (String::trim, Employee::getName, Integer::parseInt), when it is used in a long pipeline where brevity reduces cognitive load, and when the method is not from a lambda-internal computation but from a named domain method. Prefer a lambda when: the transformation involves multiple steps that cannot be expressed as a single method call, when the method name is ambiguous or not self-explanatory, when debugging needs to be done (lambdas can have peek() inserted more naturally), or when the reference would require creating a new helper method whose only purpose is to have a name. The anti-pattern to avoid is creating a private helper method solely to convert a multi-line lambda into a method reference — if the logic is complex, the named method is genuinely cleaner, but do it because the method name adds meaning, not just to enable the :: syntax."),
],
},
]
},

# ─────────────────────── JAVA 17 ──────────────────────────────────────────
{
"version": "Java 17  (September 2021) — Long-Term Support",
"version_intro_paras": [
    "Java 17 was released in September 2021 and holds special significance as the second major LTS release since Java 11. For the Java ecosystem, LTS releases are milestones — they are the versions that enterprises standardise on, that cloud providers certify, and that frameworks like Spring Boot and Quarkus align their own releases with. Many organisations that had remained on Java 8 chose Java 17 as their first migration target, skipping eight intermediate versions entirely.",
    "Java 17 is the culmination of the OpenJDK 'Project Amber', a multi-year effort to improve Java's expressiveness through targeted language enhancements. Features that were previewed in Java 14, 15, and 16 — Records, Sealed Classes, and Pattern Matching for instanceof — all became final and permanent in Java 17. This consolidation makes Java 17 a coherent, stable platform rather than a collection of preview experiments.",
    "The most philosophically significant shift in Java 17 is the move toward data-oriented programming. Records and Sealed Classes together give Java the ability to model closed data hierarchies — algebraic data types — that have been a staple of functional and ML-family languages for decades. When combined with Pattern Matching (finalised in Java 17 and extended further in Java 21), Java gains the ability to perform exhaustive type analysis at compile time, eliminating entire categories of runtime errors. The following two topics explain these features in depth.",
],
"topics": [

{
"title": "Topic 6: Records",
"what_paras": [
    "Records are a special kind of class, introduced as a preview in Java 14 and finalised in Java 16, designed specifically for classes whose primary purpose is to hold immutable data. Declared with the 'record' keyword, a record is a transparent data carrier: its entire state is defined by its components (declared in the header), and the compiler generates all the boilerplate that would otherwise accompany a data class — the canonical constructor, private final fields, public accessor methods, equals(), hashCode(), and toString().",
    "A record declaration looks like this: public record Point(double x, double y) { }. That single line generates a class with two private final fields x and y, a constructor that accepts both, accessor methods x() and y() (note: not getX() — records use the component name directly), equals() that compares x and y structurally, hashCode() based on both fields, and a toString() that produces Point[x=3.0, y=4.0]. The equivalent traditional Java class would be at least forty to fifty lines of code, none of which carries meaningful information beyond 'this class holds x and y'.",
],
"why_paras": [
    "The boilerplate problem in Java data classes is severe and well-documented. Before records, a three-field value object required a constructor, three private final fields, three getters, an equals() that checked the class and compared each field, a hashCode() that combined all fields, and a toString(). Writing these correctly is mechanical, but getting equals() and hashCode() wrong is a frequent source of bugs — especially hashCode(), which is often inconsistently implemented. Frameworks like Lombok existed precisely to generate this boilerplate through annotation processing, but this required a build-time dependency and added complexity to the build toolchain.",
    "Records are also a semantic statement. When you declare something as a record, you are saying: 'this type is defined entirely by its data'. There is nothing hidden, nothing mutable, no behaviour beyond what is evident from the component list. This makes records naturally suitable for use as API response types, domain events, query parameters, configuration holders, and any other case where the data IS the object. The immutability guarantee also makes records inherently thread-safe — no synchronisation is needed when sharing records across threads.",
],
"how_paras": [
    "The components declared in the record header — the list in parentheses — define everything: the fields, the canonical constructor parameters, and the accessor method names. The compiler generates all the code. You can customise several aspects. A compact canonical constructor omits the parameter list and allows you to validate or normalise the incoming values before they are assigned to the fields. In a compact constructor, you write your validation logic in the body, and the field assignments happen implicitly at the end. You can also override the generated equals(), hashCode(), or toString() with your own implementation if the default behaviour is not appropriate.",
    "Records can have additional instance methods (computed properties, utility operations), static methods (factory methods, utility functions), and static fields (constants). They can implement any number of interfaces. They cannot, however, extend any class (because they implicitly extend java.lang.Record, and Java uses single class inheritance), and they cannot declare instance fields beyond their components. They are implicitly final — no class can extend a record.",
    "The accessor methods in records use the component name directly, without a 'get' prefix. For a record Point(double x, double y), the accessors are p.x() and p.y(), not p.getX(). This aligns with Kotlin's property syntax and with the functional programming convention where accessor calls resemble function application rather than method invocation. Note that some frameworks — particularly Jackson for JSON serialisation — expect JavaBean-style getters by default and will require configuration to work with record-style accessors.",
],
"when_paras": [
    "Records are the right choice whenever you are modelling a type whose identity and equality are entirely determined by its data — what domain-driven design calls a Value Object. Data Transfer Objects (DTOs) moving between layers, command objects representing user actions, query result types, coordinates and measurements, API response models, configuration parameter holders, and domain events are all excellent candidates for records. Anything you would previously have annotated with Lombok's @Value is a strong candidate for a record.",
    "Records are not appropriate for mutable domain entities that need setter injection (JPA entities, JavaBeans for data binding), for types that must extend a parent class, or for types where the computation of equality needs to consider something beyond the declared components. If your type needs to change its state after creation, it is not a value object and should not be a record.",
],
"code": [
    "// Minimal record — replaces 50+ lines of boilerplate",
    "public record Point(double x, double y) {}",
    "",
    "Point p = new Point(3.0, 4.0);",
    "System.out.println(p.x());          // 3.0   (accessor, NOT getX())",
    "System.out.println(p.y());          // 4.0",
    "System.out.println(p);              // Point[x=3.0, y=4.0]",
    "System.out.println(p.equals(new Point(3.0, 4.0))); // true",
    "",
    "// Compact canonical constructor: validate and normalise before assignment",
    "public record Person(String name, int age) {",
    "    public Person {                  // no parameter list — implicit",
    "        Objects.requireNonNull(name, \"name must not be null\");",
    "        if (age < 0 || age > 150) throw new IllegalArgumentException(\"Invalid age: \" + age);",
    "        name = name.strip();         // normalise: reassign before implicit field-set",
    "    }",
    "}",
    "",
    "// Instance methods and static factory",
    "public record Range(int min, int max) {",
    "    public Range {",
    "        if (min > max) throw new IllegalArgumentException(\"min \" + min + \" > max \" + max);",
    "    }",
    "    public int span()           { return max - min; }",
    "    public boolean contains(int v) { return v >= min && v <= max; }",
    "    public static Range of(int min, int max) { return new Range(min, max); }",
    "}",
    "",
    "// Records implementing interfaces",
    "public interface Printable { void print(); }",
    "public record Invoice(String id, BigDecimal amount) implements Printable {",
    "    public void print() { System.out.println(\"Invoice \" + id + \": \" + amount); }",
    "}",
    "",
    "// Records as API response DTOs",
    "public record UserResponse(long id, String username, String email, Instant createdAt) {}",
    "",
    "// Defensive deep copy in compact constructor for mutable fields",
    "public record Snapshot(List<String> items) {",
    "    public Snapshot {",
    "        items = List.copyOf(items); // deep-immutable: reject mutations to original list",
    "    }",
    "}",
],
"pitfalls_paras": [
    "Records are shallowly immutable, not deeply immutable. The references to component values are final and cannot be reassigned, but if a component is a mutable object (like a List or an array), the contents of that object can still be changed. record Container(List<String> items) {} allows items.add('new') to modify the list because the final reference did not change, only the list contents. To achieve deep immutability, use List.copyOf() or Collections.unmodifiableList() in the compact constructor and return a defensive copy from the accessor. This is a subtle but critical distinction for thread-safety.",
    "Records are not compatible with JPA (@Entity) for several reasons: JPA requires a no-args constructor, which records do not have by default; JPA proxies extend entity classes, but records are final; and JPA's lazy loading mechanism requires mutable fields. Do not use records as database entities. Use them as JPA projections (Spring Data supports this), DTOs, or anywhere outside the persistence layer.",
    "The Jackson JSON library by default looks for JavaBean-style getters (getX(), isY()). Records expose their data through component accessor methods (x(), y()), which Jackson does not recognise automatically. To serialise and deserialise records with Jackson, you need either the jackson-modules-java17 module (which adds record support), or the @JsonProperty annotation on constructor parameters, or configuring the ObjectMapper's visibility to include FIELD access.",
],
"insight_paras": [
    "From a principal engineer's perspective, records change the architecture of the data layer. In a well-designed layered application, data flows between layers as immutable value objects. Records make this pattern trivially cheap to implement. An incoming API request becomes a record. The parsed domain command becomes a record. The query result becomes a record. The API response becomes a record. No setters, no accidental mutation across layers, no defensive copying needed between layers (as long as all components are themselves immutable or defensively copied in the compact constructor).",
    "The most powerful combination in Java 17 is records + sealed classes + pattern matching. These three features together give Java the ability to express algebraic data types — sum types. A Result type is either a Success or a Failure: sealed interface Result<T> permits Result.Success<T>, Result.Failure<T> { record Success<T>(T value) implements Result<T> {} record Failure<T>(String error, Throwable cause) implements Result<T> {} }. Consumers of this API must handle both cases and get a compile error if they miss one. This eliminates an entire class of bugs where error cases are silently swallowed.",
],
"questions": [
    ("Question 1: What does a record automatically generate and why does each generated member matter?",
     "A record automatically generates six things. First, private final fields for each declared component — the fields are automatically final, ensuring the record is immutable. Second, a canonical constructor that accepts all components as parameters in declaration order — this is the only constructor created by default, ensuring consistent initialisation. Third, public accessor methods named after each component (x() not getX()) — providing read access without the JavaBean naming convention. Fourth, equals() that performs structural equality by comparing all components using their own equals() methods — ensuring that two records with the same data are considered equal regardless of object identity. Fifth, hashCode() consistent with equals() — ensuring records work correctly as Map keys and Set elements. Sixth, toString() that produces a readable representation like Point[x=3.0, y=4.0] — making debugging and logging straightforward. Together, these six generated members mean you get a complete, correct, consistent data class with zero boilerplate."),
    ("Question 2: What is a compact canonical constructor and how does it differ from a regular canonical constructor?",
     "A compact canonical constructor is a constructor declaration inside a record that has no explicit parameter list. It implicitly receives all the record's components as parameters, processes them (typically for validation and normalisation), and then the compiler appends the implicit field assignments at the end of the constructor body. You can reassign the component parameters inside the compact constructor (name = name.strip()), and the modified value is what gets assigned to the field. A regular canonical constructor in a record would need to redeclare all parameters and explicitly assign them: public Point(double x, double y) { this.x = x; this.y = y; }. The compact constructor is cleaner because it does not repeat the component names and the field assignments are guaranteed to happen after any validation, making it impossible to accidentally forget to assign a field."),
    ("Question 3: Why are records not suitable as JPA entities, and what should be used instead?",
     "Three fundamental incompatibilities exist. First, JPA requires a no-argument constructor so that the framework can instantiate entity objects before populating their fields via reflection or bytecode manipulation — records' canonical constructor takes all fields as arguments, and records have no default no-args constructor. Second, JPA persistence providers like Hibernate create runtime proxies by subclassing entities to implement lazy loading — records are implicitly final, so they cannot be subclassed. Third, JPA entities must be mutable because the framework sets field values after instantiation and tracks dirty state for update operations — records are immutable. The correct pattern is to use standard mutable classes with @Entity and all the required JPA annotations, and to use records only for DTOs (Data Transfer Objects) that cross layer boundaries, for Spring Data JPA interface projections that return records directly from JPQL queries, and for API response and request models."),
    ("Question 4: How do you achieve deep immutability in a record that contains a mutable component?",
     "Records are shallowly immutable: the component references are final, but the objects they point to can still be mutable. For a record like record Snapshot(List<String> items) {}, calling snapshot.items().add('new') would modify the list. To achieve deep immutability, use the compact constructor to replace the mutable component with an unmodifiable defensive copy: public record Snapshot(List<String> items) { public Snapshot { items = List.copyOf(items); } }. List.copyOf() creates an unmodifiable copy, so neither the original list (which the caller might still hold) nor the record's internal list can be modified. For mutable objects like arrays, copy manually: this.data = Arrays.copyOf(data, data.length). Similarly, the accessor should return an unmodifiable view if the component type is mutable."),
    ("Question 5: How do records work with Java's serialisation mechanism?",
     "Records support Java serialisation when they implement java.io.Serializable, but with a critical difference from regular classes. For regular classes, Java deserialization bypasses the constructor and directly sets field values through reflection, which means invariants established in the constructor can be violated. For records, deserialization always goes through the canonical constructor. This means if your compact constructor validates that age >= 0, a deserialized record will also be validated — a security and correctness improvement. Records also cannot declare a readObject() or writeObject() method; their serialised form is defined by their components. This makes record serialization simpler and safer than regular class serialisation, at the cost of some flexibility."),
    ("Question 6: How are accessor methods in records different from JavaBean getters, and why does this matter?",
     "Record accessors are named after the component itself: for record Point(double x, double y), the accessors are p.x() and p.y(). JavaBean getters follow the convention getX() and getY() (or isX() for boolean properties). This matters in practice for several reasons. Jackson's ObjectMapper by default uses JavaBean naming and will not find record accessors unless configured to look for field access or unless you use Jackson modules with record support. Spring MVC's data binding, Hibernate's property access, and some reflection-based libraries all default to JavaBean naming. When integrating records with such frameworks, you must either configure the framework to recognise record-style accessors, add @JsonProperty annotations on the constructor parameters, or use a recent version of the framework that explicitly supports records."),
    ("Question 7: Can records implement interfaces, and what are the limitations?",
     "Yes, records can implement any number of interfaces. This is the primary way to add polymorphism to record-based hierarchies. The canonical pattern is: sealed interface Shape permits Circle, Rectangle { double area(); } record Circle(double radius) implements Shape { public double area() { return Math.PI * radius * radius; } } record Rectangle(double w, double h) implements Shape { public double area() { return w * h; } }. The limitation is that records cannot extend classes (other than the implicit java.lang.Record). If you need a record to participate in a class hierarchy, you must use an interface. Records also cannot be abstract — they are always concrete and final."),
    ("Question 8: How do you implement a 'wither' pattern for records to create modified copies?",
     "Because records are immutable, the standard way to 'update' a record is to create a new record with some fields changed. The wither pattern adds named methods for this: public record Person(String name, int age) { public Person withName(String newName) { return new Person(newName, this.age); } public Person withAge(int newAge) { return new Person(this.name, newAge); } }. Usage: Person updated = original.withName('Alice'). This pattern is verbose for records with many fields. Libraries like Immutables can generate these methods automatically. Some developers use a builder pattern: record Person(String name, int age) { static Builder builder() { return new Builder(); } // Builder inner class }. Java does not yet have built-in 'with' syntax for records, though proposals exist."),
    ("Question 9: How do records integrate with Java's Pattern Matching features in Java 21?",
     "Java 21 introduced record patterns, which allow destructuring a record directly in an instanceof check or switch expression. Instead of: if (shape instanceof Circle c) { double r = c.radius(); } you can write: if (shape instanceof Circle(double r)) { }. The pattern Circle(double r) simultaneously checks that shape is a Circle and binds its radius component to the variable r. In switch: switch (shape) { case Circle(double r) -> Math.PI * r * r; case Rectangle(double w, double h) -> w * h; }. Record patterns can be nested: case Address(City(String name), String zip) -> name extracts the city name from a nested record structure in one pattern. This integration between records and pattern matching is the completion of Java's algebraic data type story."),
    ("Question 10: What is the difference between a record and a Lombok @Value class?",
     "Both achieve similar goals — generating an immutable data class with minimal boilerplate — but through different mechanisms with different trade-offs. Lombok @Value uses annotation processing at compile time to generate getters (following JavaBean naming getX()), a constructor, equals(), hashCode(), and toString() into the compiled class file. Records are a JVM-native language feature: the compiler handles them without a build plugin, and the generated members are part of the Java specification. Records use component-naming for accessors (x() not getX()), while Lombok uses JavaBean naming. Records are deeply integrated with JVM features like serialisation safety, pattern matching, and reflective APIs like record.getRecordComponents(). Lombok requires an annotation processor, which adds build complexity and sometimes causes issues with incremental compilation or IDE integration. For new code on Java 16+, records are preferred. Lombok @Value remains relevant when JavaBean-style naming is required or when working on a codebase that already uses Lombok extensively."),
],
},

{
"title": "Topic 7: Sealed Classes",
"what_paras": [
    "Sealed classes and interfaces, finalised in Java 17 (JEP 409), are a language feature that allows a class or interface to explicitly control which other classes are permitted to extend or implement it. A sealed class declares its complete list of permitted subclasses using the 'permits' clause. Every class in that list must be in the same package (or the same module). Every permitted subclass must declare one of three modifiers: final (no further extension allowed), sealed (further restricted with its own permits), or non-sealed (reopening the hierarchy for unrestricted extension).",
    "The conceptual model behind sealed classes is the closed world assumption: for the sealed type, the set of possible implementations is completely known and exhaustively enumerable. This stands in contrast to regular abstract classes and interfaces, which operate under an open world assumption: anyone can extend them, and you can never enumerate all possible implementations.",
],
"why_paras": [
    "Before sealed classes, there was no way in Java to express 'these are the only possible implementations of this interface — nothing else can implement it'. If you wanted to handle all cases of a type hierarchy in a switch statement, you needed a default case because the compiler could not guarantee that your cases covered everything. Even if you knew the hierarchy was closed in practice (you controlled all the source code), the compiler did not know that.",
    "The consequence was that exhaustiveness was either enforced manually (and fragile — adding a new implementation silently broke the switch) or not enforced at all (and callers could silently ignore new cases). Sealed classes solve this by making the closed-world assumption part of the language: when you switch on a sealed type and provide a case for every permitted subclass, the compiler can verify that the switch is exhaustive and does not require a default case. And critically, when you add a new permitted subclass, every existing exhaustive switch fails to compile immediately, forcing you to handle the new case everywhere.",
],
"how_paras": [
    "To declare a sealed class, you add the 'sealed' modifier and a 'permits' clause listing all permitted direct subclasses. For example: public sealed interface Shape permits Circle, Rectangle, Triangle { double area(); }. Each named subclass — Circle, Rectangle, Triangle — must explicitly declare its relationship to the sealed parent with one of the three modifier choices. Declaring a subclass as 'final' means the hierarchy ends there: no class can extend Circle. Declaring a subclass as 'sealed' continues the restriction with a new permits list. Declaring a subclass as 'non-sealed' explicitly opens up that branch of the hierarchy to unrestricted extension.",
    "The permits clause can be omitted when all permitted subclasses are defined in the same source file as the sealed class. The compiler infers the list from the classes in the file that declare the sealed class as their parent. This is convenient for small hierarchies defined in a single file. When subclasses are in separate files (which is the norm for production code), the permits clause must be explicit.",
    "Sealed interfaces are particularly powerful because they can be implemented by records. A sealed interface Shape permits Circle, Rectangle where Circle and Rectangle are both records creates a compact, immutable, exhaustively-checkable data hierarchy. This combination — sealed interface + records + pattern matching switch — is Java's implementation of algebraic data types (also called sum types or discriminated unions in other languages).",
],
"when_paras": [
    "Sealed classes are appropriate whenever you are modelling a closed domain concept — one whose set of possible variants is fixed by the domain itself and will not be extended by third-party code. Order statuses (Pending, Processing, Shipped, Delivered, Cancelled), payment types (CreditCard, BankTransfer, Cash), operation results (Success, Failure, Pending), network message types, AST node types for a parser or DSL, and similar fixed-cardinality domain concepts are all excellent candidates. Sealed classes are not appropriate for designed extension points — any type you intend for others to extend (plugin interfaces, extension points in a framework) should remain open.",
],
"code": [
    "// Sealed interface with record implementations (algebraic data type)",
    "public sealed interface Shape permits Circle, Rectangle, Triangle {}",
    "public record Circle   (double radius)              implements Shape {}",
    "public record Rectangle(double width, double height) implements Shape {}",
    "public record Triangle (double base,  double height) implements Shape {}",
    "",
    "// Exhaustive switch — no default needed because compiler verifies all cases",
    "double area = switch (shape) {",
    "    case Circle    c -> Math.PI * c.radius() * c.radius();",
    "    case Rectangle r -> r.width() * r.height();",
    "    case Triangle  t -> 0.5 * t.base() * t.height();",
    "}; // If Triangle is added and this switch is missing it, compiler error here",
    "",
    "// Result type: sealed interface + records = safe error handling",
    "public sealed interface Result<T> permits Result.Ok, Result.Err {",
    "    record Ok <T>(T value)              implements Result<T> {}",
    "    record Err<T>(String message, Throwable cause) implements Result<T> {}",
    "",
    "    static <T> Result<T> of(Supplier<T> supplier) {",
    "        try   { return new Ok<>(supplier.get()); }",
    "        catch (Exception e) { return new Err<>(e.getMessage(), e); }",
    "    }",
    "}",
    "",
    "// Using Result: exhaustive handling enforced at compile time",
    "Result<User> result = userService.findById(42);",
    "String message = switch (result) {",
    "    case Result.Ok <User> ok  -> \"Welcome, \" + ok.value().name();",
    "    case Result.Err<User> err -> \"Error: \" + err.message();",
    "};",
    "",
    "// Multi-level sealed hierarchy",
    "sealed interface Notification permits EmailNotification, SmsNotification, PushNotification {}",
    "record EmailNotification(String to, String subject, String body) implements Notification {}",
    "record SmsNotification  (String phone, String text)              implements Notification {}",
    "sealed interface PushNotification permits IosPush, AndroidPush   implements Notification {}",
    "record IosPush    (String deviceToken, String payload)           implements PushNotification {}",
    "record AndroidPush(String fcmToken,    String data)              implements PushNotification {}",
],
"pitfalls_paras": [
    "A common confusion is thinking that sealed classes prevent instantiation. They do not. Sealed classes only restrict subclassing. Instances of permitted subclasses can still be created freely. The restriction is architectural: you control the hierarchy shape, not the number of instances.",
    "When using sealed types with pattern matching switch, the compiler only enforces exhaustiveness for switch expressions (which must produce a value). Switch statements do not have this requirement — you can write a switch statement that handles only some cases without a compiler error. For exhaustive handling to be enforced, always use switch expressions.",
    "The permits clause requires all permitted subclasses to be in the same package or module as the sealed type. This means you cannot create a sealed hierarchy where some implementations live in different packages without also having them in the same module. This is by design — if a subclass could be in an arbitrary external package, the closed-world guarantee would be weakened.",
],
"insight_paras": [
    "Sealed classes change how you model error handling and domain states in a fundamental way. The traditional Java pattern for representing success-or-failure is either throwing an exception (which is invisible in method signatures and skipped in call chains) or returning null (which is the billion-dollar mistake). With sealed classes and records: sealed interface Result<T> permits Success<T>, Failure gives you a return type that makes the possibility of failure visible and forces callers to handle it. The switch on this type is exhaustive — you cannot accidentally forget to handle the failure case. This is the equivalent of Rust's Result<T,E> or Haskell's Either a b, and it is far safer than exceptions for non-exceptional failures like 'user not found' or 'validation failed'.",
    "At the architecture level, sealed classes enable the Visitor pattern to be replaced entirely. The classic Visitor pattern requires modifying every visitor interface and every concrete visitor class when a new shape is added to the hierarchy. With sealed classes + pattern matching switch, adding a new Shape subclass causes a compile error at every switch expression that processed Shapes, guiding you to every place that needs updating. This is better than the Visitor pattern because it requires no modification to the hierarchy itself and no new classes — just updating the switch expressions.",
],
"questions": [
    ("Question 1: What problem do sealed classes solve that regular abstract classes and interfaces cannot?",
     "Regular abstract classes and interfaces operate under the open world assumption: the set of their subclasses is unbounded, because anyone can add a new subclass at any time in any package. This means that a switch statement or set of instanceof checks can never be proven exhaustive — there might always be a subclass you did not know about. Sealed classes solve this by declaring a complete, finite list of permitted subclasses. The compiler now knows the closed world: every possible subtype is listed. This enables exhaustive switch expressions (no default needed), compile-time detection of missed cases when new subclasses are added, and clearer API contracts that tell users the full set of possible implementations."),
    ("Question 2: Explain the three modifiers that a permitted subclass must declare.",
     "Every direct subclass (or sub-interface) listed in a sealed type's permits clause must declare one of three modifiers. The 'final' modifier means the subclass is the end of the line — it cannot be extended further. This is appropriate for leaf nodes of the hierarchy, and is the natural choice for record implementations since records are implicitly final anyway. The 'sealed' modifier means the subclass continues the restriction, declaring its own permits clause for its own permitted subclasses. This is used for multi-level hierarchies where an intermediate type needs its own closed set of extensions. The 'non-sealed' modifier means the subclass explicitly opts out of the restriction and opens itself for unrestricted extension by anyone. This might seem to defeat the purpose, but it is useful when you want most of the hierarchy closed but need one specific extension point open for plugin or extension use cases."),
    ("Question 3: How do sealed classes enable exhaustive switch expressions, and what happens when you add a new permitted subclass?",
     "When you write a switch expression over a sealed type, the compiler knows all possible subtypes from the permits clause. If your switch has a case for every permitted subtype, the compiler recognizes the switch as exhaustive and does not require a default case. If you miss any case, you get a compile error: 'the switch expression does not cover all possible input values'. When you add a new permitted subclass to the sealed interface, every existing exhaustive switch expression that does not include a case for the new type becomes a compile error. This is the intended behaviour — it forces you to make a conscious decision about how every switch should handle the new case, preventing the silent omissions that plague type-based dispatch in object-oriented code."),
    ("Question 4: What is the difference between sealed classes and enums for representing a fixed set of types?",
     "Enums represent a fixed set of constant instances — all instances of a given enum type are the same class, and the set of instances is defined once. You cannot have an enum constant carry different data from other constants in a type-safe way (you can use fields, but all constants have the same field structure). Sealed classes represent a fixed set of types — each permitted subclass is a different class with potentially completely different fields and behaviour. A Shape sealed type can have Circle with a radius, Rectangle with width and height, and Triangle with base and height — fundamentally different data shapes. Enums are appropriate for sets of named constants (days of the week, status codes, directions). Sealed classes are appropriate for sets of structurally different types that share a common interface."),
    ("Question 5: Can a sealed interface be implemented by both records and regular classes at the same time?",
     "Yes. A sealed interface's permitted implementations can be a mix of records, regular final classes, regular sealed classes, and non-sealed classes. For example: sealed interface Event permits UserCreated, OrderPlaced, SystemEvent { } record UserCreated(String username, Instant at) implements Event {} record OrderPlaced(long orderId, BigDecimal total) implements Event {} non-sealed class SystemEvent implements Event {} // open for extension. In this hierarchy, UserCreated and OrderPlaced are records (immutable, concise, suitable for domain events), while SystemEvent is a non-sealed class that infrastructure code can extend for system-level events. The sealed interface enforces that the domain event vocabulary is either UserCreated, OrderPlaced, or some subtype of SystemEvent."),
    ("Question 6: How do sealed classes relate to the concept of algebraic data types in functional programming?",
     "Algebraic data types (ADTs) have two forms in functional programming. Product types combine multiple values together (equivalent to a class or record with multiple fields — the set of values is the Cartesian product of all field value sets). Sum types represent a choice between alternatives (equivalent to a sealed hierarchy — a value of the sum type is exactly one of the permitted alternatives). Sealed interfaces in Java implement sum types. sealed interface Tree<T> permits Tree.Leaf<T>, Tree.Node<T> {} is a sum type representing a binary tree that is either a Leaf or a Node. Records implement product types. Together, sealed interfaces + records give Java algebraic data types, enabling the kind of recursive data structures, type-safe state machines, and exhaustive case analysis that were previously only natural in languages like Haskell, ML, Rust, and Scala."),
    ("Question 7: How do sealed classes replace the Visitor pattern?",
     "The Visitor pattern provides a mechanism to add new operations to a type hierarchy without modifying the hierarchy's classes, by double-dispatching through an accept() method on each class and a visit() method on the Visitor. The problem is adding a new type to the hierarchy: you must add accept() to the new type, add visit() to the Visitor interface, and update every concrete Visitor implementation — potentially many files. With sealed classes + pattern matching switch: adding a new permitted subclass causes a compile error at every switch expression that handles the sealed type. You update those switch expressions — and only those — with no changes to any Visitor interface or other visitor implementations. The code is also simpler: no accept() methods on the hierarchy, no separate visitor interfaces, just a switch that reads like data processing logic. Sealed classes make the Visitor pattern largely unnecessary for internal hierarchies."),
    ("Question 8: What are the packaging constraints on sealed classes and their permitted subclasses?",
     "All permitted subclasses must be in the same package as the sealed class if the sealed class is in the unnamed module or if both are in named modules where the permitted subclass's package is accessible. For named modules, permitted subclasses can be in different packages within the same module, but not in different modules. This constraint enforces the invariant that the sealed class's author controls the complete hierarchy — an external library in a different package cannot silently add to the hierarchy. When the permits clause is omitted (inferring from same-file definitions), all implied permitted subclasses must be in the same source file as the sealed class."),
    ("Question 9: How would you model a payment processing domain using sealed classes and records?",
     "sealed interface PaymentMethod permits CreditCard, BankTransfer, DigitalWallet {} record CreditCard(String cardNumber, String holderName, YearMonth expiry) implements PaymentMethod {} record BankTransfer(String iban, String bic, String bankName) implements PaymentMethod {} record DigitalWallet(String walletId, String provider) implements PaymentMethod {} Then in the payment processor: BigDecimal fee = switch (paymentMethod) { case CreditCard cc -> calculateCreditCardFee(cc.cardNumber()); case BankTransfer bt -> calculateBankTransferFee(bt.iban()); case DigitalWallet dw -> calculateWalletFee(dw.walletId()); }; The switch is exhaustive, records are immutable, and adding a new PaymentMethod immediately causes compiler errors at every switch that does not handle it."),
    ("Question 10: What happens to pattern matching switch exhaustiveness when non-sealed is used in a hierarchy?",
     "When one of the permitted subclasses is declared non-sealed, the compiler loses the ability to enumerate all descendants of that branch. A switch expression over the sealed type can still be exhaustive, but it must include either a case for the non-sealed subclass itself or a default case to cover all possible extensions of the non-sealed subclass. For example: sealed interface Shape permits Circle, OpenShape {} record Circle(double r) implements Shape {} non-sealed class OpenShape implements Shape {} switch expression over Shape must have either a case OpenShape os -> ... that handles all OpenShape instances including unknown subclasses, or a default. The compiler treats the non-sealed class as an opaque open extension point, so you cannot exhaustively enumerate what it might contain."),
],
},
]
},

# ─────────────────────────── JAVA 21 ──────────────────────────────────────
{
"version": "Java 21  (September 2023) — Long-Term Support",
"version_intro_paras": [
    "Java 21, released in September 2023, is the third LTS release in the modern Java cadence and arguably the most feature-rich LTS since Java 8. The headline production feature is Virtual Threads (JEP 444), which fundamentally transforms Java's concurrency model by enabling millions of lightweight threads without native OS thread overhead. For the data-processing and type-safety story, Java 21 finalises Pattern Matching for Switch (JEP 441) and Record Patterns (JEP 440), completing the algebraic data type vision that began with records and sealed classes in Java 17.",
    "Java 21 also introduces Sequenced Collections (JEP 431), which retrofits the existing collections framework with a uniform API for ordered access. Preview features in Java 21 include Unnamed Classes and Instance Main Methods (JEP 463), String Templates (JEP 430), and Unnamed Patterns and Variables (JEP 443). These preview features require the --enable-preview flag to use and may be refined before being finalised.",
    "For engineers upgrading from Java 17, the migration to Java 21 is relatively smooth — there are few breaking changes and significant gains in expressiveness (pattern matching, record patterns) and performance (virtual threads, JVM improvements). For engineers on Java 8 or 11, Java 21 represents a transformational leap that touches every layer of application development.",
],
"topics": [

{
"title": "Topic 8: Pattern Matching for Switch",
"what_paras": [
    "Pattern Matching for Switch, finalised in Java 21 (JEP 441), extends Java's switch expressions and statements to support type patterns, guarded patterns (using 'when' clauses), null patterns, and record patterns. Before this feature, switch could only match against values of primitive types, their wrappers, String, and enum constants — matching by equality. With pattern matching, switch can match against types, structural shapes, and conditional predicates.",
    "The feature is the synthesis of two previously separate Java enhancements. The instanceof pattern matching introduced in Java 16 allowed writing 'if (obj instanceof String s) { s.length() }' to simultaneously check the type and bind the checked value to a variable. Pattern matching for switch brings the same capability to switch, with the added power of exhaustiveness checking against sealed types and the ability to add when clauses for additional conditions.",
],
"why_paras": [
    "The traditional approach to type-based dispatch in Java was an if-else chain of instanceof checks: if (shape instanceof Circle) { Circle c = (Circle) shape; ... } else if (shape instanceof Rectangle) { Rectangle r = (Rectangle) shape; ... } else { throw new IllegalArgumentException(); }. This is verbose, repetitive (you write the type name three times for each case: the instanceof check, the cast, and the typed variable), not exhaustive (the compiler does not help you catch missing cases), and the default IllegalArgumentException is a runtime bomb rather than a compile-time guarantee.",
    "Pattern matching switch collapses this pattern into a single expression, eliminates redundant casts, enforces exhaustiveness for sealed types, and introduces guards (when clauses) for conditions that go beyond type checking. The result is code that reads like a direct expression of the domain logic rather than a type-casting ceremony.",
],
"how_paras": [
    "The syntax uses the same switch expression syntax introduced in Java 14, extended with type patterns in the case labels. A type pattern is: case TypeName variableName -> expression. If the switched value is an instance of TypeName, the case matches and the value is bound to variableName within the case arm. The type check and the variable binding happen atomically — no explicit cast is needed.",
    "A guarded pattern adds a boolean condition: case TypeName variableName when condition -> expression. The case matches only if both the type pattern matches and the boolean condition is true. Multiple cases with the same type pattern but different guards are allowed and evaluated in declaration order — this means more specific guards must come before less specific ones, and the compiler enforces that no case is dominated (unreachable) by a preceding case.",
    "Pattern matching switch handles null explicitly through the case null -> pattern. Without this, a switch on a null value throws NullPointerException, just like classic switch. Adding case null provides a controlled path for null inputs. You can also combine case null, default -> to handle both null and all unmatched types in a single arm.",
    "When the switched type is a sealed interface or class, the compiler performs exhaustiveness checking automatically. If you provide a case for every permitted subtype, no default case is required. If you add a new permitted subtype to the sealed type, every switch expression that was previously exhaustive will fail to compile at the missing case — forcing you to handle the new case everywhere. This compile-time guarantee is the most important practical benefit of combining sealed types with pattern matching switch.",
],
"when_paras": [
    "Pattern matching switch is the right tool whenever you need to perform different operations based on the runtime type of an object, especially when working with sealed hierarchies. Expression evaluators for AST nodes, command processors for sealed command hierarchies, rendering logic for different notification types, transformation logic for API response variants — all of these benefit enormously from pattern matching switch. It also cleanly replaces the Visitor pattern for internal hierarchies.",
],
"code": [
    "// Basic type pattern switch — replaces cascading instanceof",
    "static String describe(Object obj) {",
    "    return switch (obj) {",
    "        case Integer i  -> String.format(\"Integer with value %d\", i);",
    "        case String  s  -> String.format(\"String of length %d\", s.length());",
    "        case double[]d  -> String.format(\"double[] of length %d\", d.length);",
    "        case null       -> \"null value\";",
    "        default         -> \"Other: \" + obj.getClass().getSimpleName();",
    "    };",
    "}",
    "",
    "// Guarded patterns — when clause adds extra condition",
    "static String classify(Number n) {",
    "    return switch (n) {",
    "        case Integer i when i < 0   -> \"negative integer\";",
    "        case Integer i when i == 0  -> \"zero\";",
    "        case Integer i              -> \"positive integer: \" + i;",
    "        case Double  d when d.isNaN()  -> \"not-a-number double\";",
    "        case Double  d when d.isInfinite() -> \"infinite double\";",
    "        case Double  d              -> String.format(\"double: %.2f\", d);",
    "        default                     -> \"other number\";",
    "    };",
    "}",
    "",
    "// Sealed hierarchy — exhaustive, no default needed",
    "sealed interface Expr permits Num, Add, Mul, Neg {}",
    "record Num(double value)       implements Expr {}",
    "record Add(Expr left, Expr r)  implements Expr {}",
    "record Mul(Expr left, Expr r)  implements Expr {}",
    "record Neg(Expr operand)       implements Expr {}",
    "",
    "static double eval(Expr e) {",
    "    return switch (e) {",
    "        case Num(double v)          -> v;",
    "        case Add(Expr l, Expr r)    -> eval(l) + eval(r);",
    "        case Mul(Expr l, Expr r)    -> eval(l) * eval(r);",
    "        case Neg(Expr op)           -> -eval(op);",
    "    }; // exhaustive over sealed Expr — no default needed",
    "}",
    "",
    "// Evaluating: -(2 + 3) * 4  = -20",
    "Expr expr = new Mul(new Neg(new Add(new Num(2), new Num(3))), new Num(4));",
    "System.out.println(eval(expr)); // -20.0",
],
"pitfalls_paras": [
    "The dominance rule is a frequent source of compiler errors for new users. In a pattern matching switch, cases are evaluated from top to bottom and the first matching case wins. A more general case (case Number n) dominates a more specific case (case Integer i) because Integer is a Number, so Integer values would match the Number case first and never reach the Integer case. The compiler reports this as 'case label is dominated by a preceding case label'. Always order from most specific to most general.",
    "Null handling in switch requires explicit attention. A classic switch on a null value throws NullPointerException. A pattern matching switch also throws NullPointerException unless you include case null -> in the switch. This is a common source of production bugs when gradually migrating from instanceof-chain code to pattern matching switch without adding null handling.",
    "Pattern matching switch is available for switch expressions (which produce a value) with full exhaustiveness checking. It is also available for switch statements, but switch statements do not enforce exhaustiveness — you can omit cases without a compiler error. For maximum safety, always prefer switch expressions over statements when using pattern matching.",
],
"insight_paras": [
    "The recursive eval() example in the code section above is the clearest demonstration of pattern matching's power. An expression evaluator that handles four kinds of expressions, including recursive ones, in six lines of code — with compile-time guarantee that every expression type is handled — would have required a Visitor pattern with four classes and a Visitor interface in pre-Java-21 Java. This compression of complexity is what happens when the language features are well-aligned with the programming patterns they enable.",
    "At the architecture level, pattern matching switch makes functional decomposition first-class in Java. You can define what operations a sealed type supports in terms of functions (switch expressions) rather than methods on the type. This separates data (the record types in the sealed hierarchy) from operations (the switch expressions that process them), which is exactly the opposite of OOP's encapsulation principle — and both approaches have their place. Records are appropriate for 'data that travels'; operations in switch expressions are appropriate for 'processing that varies by context' where you don't want to bake the processing logic into the data types themselves.",
],
"questions": [
    ("Question 1: What is a type pattern in a switch expression and how does it differ from classic switch matching?",
     "A type pattern consists of a type name and a variable binding: case Circle c -> ... . When the switched expression's runtime type is Circle (or a subtype), the case matches and the value is bound to the variable c with static type Circle within the case arm. No explicit cast is needed. Classic switch can only match by value equality against primitives, their wrappers, String, or enum constants. It cannot check types. Type patterns extend switch to work with any reference type, performing the type check and variable binding as a single atomic operation. The bound variable is only in scope within the case arm."),
    ("Question 2: What is a guarded pattern and why must more specific guards precede less specific ones?",
     "A guarded pattern adds a boolean condition using the 'when' keyword after the type pattern: case Integer i when i > 0 -> 'positive'. The case matches only if the type matches AND the guard is true. Multiple cases with the same type pattern but different guards are evaluated in order: the first matching guard wins. If a less-specific guard (case Integer i -> 'any integer') precedes a more-specific one (case Integer i when i > 0 -> 'positive'), the less-specific case dominates — every integer, including positives, would match it first, making the more-specific guard unreachable. The compiler reports this as a dominance error to prevent such unreachable code."),
    ("Question 3: How does pattern matching switch interact with sealed classes to provide exhaustiveness guarantees?",
     "When you switch on a sealed type and provide a type pattern case for every permitted subtype, the compiler verifies exhaustiveness and allows the switch expression without a default case. This is possible because the compiler knows the complete list of permitted subtypes from the sealed declaration. If you add a new permitted subtype to the sealed type, every existing switch expression that was exhaustive over the old set of types becomes non-exhaustive, and the compiler reports an error at each such switch. This compile-time feedback forces you to handle the new type everywhere it is processed, preventing silent omissions that would otherwise be discovered at runtime."),
    ("Question 4: What is a record pattern and how does it enable deep destructuring?",
     "A record pattern simultaneously checks the type and destructures the record's components: case Point(int x, int y) -> ... checks that the value is a Point and binds its x and y components to variables. This eliminates the need to call accessor methods after the type check. Record patterns can be nested: case Address(City(String cityName, String countryCode), String zip) -> ... descends into both the Address and the nested City record, extracting cityName and countryCode in a single pattern. The depth of nesting can be arbitrary. Record patterns work only with record types because records guarantee the existence of canonical constructor components with known names and types."),
    ("Question 5: How do you handle null values safely in a pattern matching switch?",
     "Without explicit null handling, a pattern matching switch throws NullPointerException when the switched value is null — same as classic switch. To handle null safely, add case null -> as a case arm: switch (obj) { case null -> 'null value'; case String s -> 'String: ' + s; default -> 'other'; }. You can also combine: case null, default -> 'null or unknown'. The null case, when present, must precede any type pattern cases or a compiler error about dominance may result. For APIs that receive nullable input from external sources, always include case null handling in pattern matching switches."),
    ("Question 6: Write a pattern matching switch that processes a sealed notification hierarchy and explain the exhaustiveness.",
     "sealed interface Notification permits Email, Sms, Push {} record Email(String to, String body) implements Notification {} record Sms(String phone, String text) implements Notification {} record Push(String deviceId, String payload) implements Notification {} String send(Notification n) { return switch (n) { case Email(String to, String body) -> emailService.send(to, body); case Sms(String phone, String text) -> smsService.send(phone, text); case Push(String id, String payload) -> pushService.send(id, payload); }; } No default is needed because Email, Sms, and Push are the only permitted subtypes of Notification. If a new permitted subtype is added, this switch will fail to compile, forcing the developer to add handling for the new notification type."),
    ("Question 7: How does pattern matching for switch replace the Visitor pattern?",
     "The Visitor pattern requires: an accept(Visitor) method on every type in the hierarchy, a Visitor interface with a visit() method for each type, and a concrete Visitor class for each operation. Adding a new type requires modifying the Visitor interface and all concrete Visitor classes. With pattern matching switch: the switch expression itself is the operation, the type patterns correspond to the visit() methods, and the switch body is the concrete Visitor. Adding a new sealed type causes compile errors at every switch, guiding you to each place needing update. There are no accept() methods to add to the hierarchy, no Visitor interface to maintain, and no separate files for each operation — just a switch expression co-located with the code that uses it."),
    ("Question 8: What is the dominance rule and how does the compiler enforce it?",
     "The dominance rule states that in a pattern matching switch, no case pattern may be unreachable due to a preceding case that already matches all values the later case could match. A case T t dominates a case S s if every S is also a T (i.e., S is a subtype of T), because any S value would match T first. Similarly, an unguarded case T t dominates a guarded case T t when condition because any T value — including those satisfying the condition — would match the unguarded case first. The compiler enforces this by reporting 'case label is dominated by a preceding case label' whenever a case is provably unreachable. This prevents bugs where developers write seemingly valid guards that are silently never evaluated."),
    ("Question 9: How do pattern matching switch expressions differ from pattern matching switch statements in terms of exhaustiveness?",
     "A switch expression must be exhaustive: every possible input value must be covered by some case arm, or the expression cannot produce a value and the code does not compile. This is checked even for non-sealed types — you need a default case. A switch statement is not required to be exhaustive: missing cases simply fall through without executing anything. For pattern matching with sealed types, this means: use switch expressions for guaranteed exhaustiveness checking, use switch statements only when you intentionally want to handle some cases and ignore others (which is a less common pattern). For safety and correctness, pattern matching switch expressions are strongly preferred."),
    ("Question 10: How would you implement a type-safe expression evaluator using sealed classes, records, and pattern matching?",
     "Define the sealed expression hierarchy: sealed interface Expr permits Literal, Add, Multiply, Negate, Variable {} record Literal(double value) implements Expr {} record Add(Expr left, Expr right) implements Expr {} record Multiply(Expr left, Expr right) implements Expr {} record Negate(Expr operand) implements Expr {} record Variable(String name) implements Expr {} Then implement evaluation: static double eval(Expr expr, Map<String,Double> env) { return switch (expr) { case Literal(double v) -> v; case Variable(String name) -> env.getOrDefault(name, 0.0); case Add(Expr l, Expr r) -> eval(l, env) + eval(r, env); case Multiply(Expr l, Expr r) -> eval(l, env) * eval(r, env); case Negate(Expr op) -> -eval(op, env); }; } This evaluator is exhaustive (compiler-verified), recursive, and handles all expression types without a single explicit cast or instanceof check."),
],
},

{
"title": "Topic 9: Unnamed Patterns and Variables",
"what_paras": [
    "Unnamed patterns and variables, introduced as a preview in Java 21 (JEP 443) and finalised in Java 22 (JEP 456), allow using the underscore character '_' as a placeholder for a variable or pattern component that you are intentionally not using. In a pattern match, writing case Point(int x, _) means 'match a Point and bind its x component to x, but ignore the second component entirely'. In a variable declaration, writing var _ = sideEffectMethod() means 'call this method for its side effect but discard the return value'.",
    "This feature is a precision tool for communicating programmer intent. The use of '_' is not merely a naming choice — it is a structural signal to the compiler, the IDE, and other developers that the value was considered and consciously discarded. The compiler enforces this: you cannot read a '_' variable after it is declared, preventing accidental use of a value you intended to discard.",
],
"why_paras": [
    "Before unnamed variables, the alternatives were to use a placeholder name like 'ignored', 'unused', or 'dummy', which required inventing a name for something you did not care about, and still resulted in IDE warnings about unused variables. In pattern matching, ignoring a component required binding it to a variable name even if you never used it, adding noise to the pattern. The underscore convention from Python, Haskell, and Rust — where '_' universally means 'I know this is here but I do not need it' — is now formalised in Java.",
],
"how_paras": [
    "In pattern matching contexts, '_' can appear as a component pattern: case Point(int x, _) ignores the y component entirely. It can appear as the entire type pattern on a case arm: case Circle _ -> 'some circle' binds no variable at all but matches any Circle. Multiple '_' can appear in the same pattern and the same scope: for (var _ : items) { count++; } uses '_' as the loop variable when you only want the iteration count.",
    "In catch blocks, '_' can replace the exception variable: catch (IOException _) { log.error('IO failure'); } makes it explicit that the exception detail is irrelevant to this error handling path. In try-with-resources, it can replace the resource variable when you only need the resource's cleanup behaviour, not a reference to it. These uses signal to reviewers: 'I knew an exception was thrown; I just don't need the exception object'.",
],
"when_paras": [
    "Use '_' whenever a variable is syntactically required but semantically irrelevant. Common cases: catch blocks where the exception type alone tells you what happened, for-each loops that count iterations, record destructuring patterns where only some components are relevant, try-with-resources where the resource is used implicitly (auto-closed) but never accessed directly, and side-effect method calls whose return value is irrelevant to the logic.",
],
"code": [
    "// Unnamed variable in catch — exception detail not needed",
    "try {",
    "    int result = Integer.parseInt(userInput);",
    "    process(result);",
    "} catch (NumberFormatException _) {",
    "    // We only need to know the format was wrong; the exception details are irrelevant",
    "    respondWithError(\"Please enter a valid number\");",
    "}",
    "",
    "// Multiple unnamed in the same scope (each _ is independent)",
    "try { connect(); } catch (IOException _) { retry(); }",
    "try { connect(); } catch (SQLException _) { fallback(); }",
    "",
    "// Unnamed in for-each — counting iterations without using the element",
    "int count = 0;",
    "for (var _ : expensiveCollection) { count++; }",
    "",
    "// Unnamed pattern in record destructuring",
    "record RGB(int red, int green, int blue) {}",
    "// We only care about the red channel",
    "if (colour instanceof RGB(int r, _, _)) {",
    "    System.out.println(\"Red intensity: \" + r);",
    "}",
    "",
    "// Unnamed in switch — ignoring components",
    "String category = switch (pixel) {",
    "    case RGB(int r, _, _) when r > 200 -> \"highly red\";",
    "    case RGB(_, int g, _) when g > 200 -> \"highly green\";",
    "    case RGB _                          -> \"other colour\";",
    "};",
],
"pitfalls_paras": [
    "In Java 21, unnamed variables are a preview feature requiring the --enable-preview compiler and JVM flag. Finalisation happened in Java 22. If your team is on Java 21 without enabling preview features, this syntax will not compile. Check which Java version your build is targeting and whether preview features are enabled before using '_'.",
    "The underscore was a valid identifier in Java 8 and earlier. Java 9 reserved it as a keyword in preparation for this feature. Any code using '_' as a variable or field name in Java 8 must be updated before migrating to Java 9 or later. IDE tools and the compiler provide clear error messages for these occurrences.",
],
"insight_paras": [
    "Unnamed variables are a readability feature at the code review level. When a reviewer sees 'catch (Exception _)', they immediately understand: the handler is intentional, the exception type was checked, and the detail was consciously discarded. This is different from 'catch (Exception e)' where e is never used — which looks like it might be an oversight, and generates an IDE warning. The '_' eliminates the ambiguity and suppresses the warning correctly, without requiring @SuppressWarnings('unused').",
],
"questions": [
    ("Question 1: What is the purpose of unnamed variables and how do they differ from a variable named 'ignored'?",
     "Unnamed variables use '_' to explicitly signal that a value is intentionally discarded. This communicates to the compiler, IDE, and future readers that the developer considered the value and made a conscious decision not to use it. A variable named 'ignored' is semantically just a regular variable with a conventional name — the compiler still warns about it being unused, IDEs still include it in autocomplete, and it can accidentally be read or modified later in the scope. '_' is enforced: you cannot read a '_' variable after declaring it, making accidental use impossible. The distinction is the difference between a convention and a language contract."),
    ("Question 2: Can '_' appear multiple times in the same scope, and why is this allowed when regular variable names cannot?",
     "Yes, '_' can appear multiple times in the same scope: catch (IOException _) {} catch (SQLException _) {} for (var _ : list1) {} for (var _ : list2) {} are all valid. This is allowed precisely because '_' is not a variable with an identity — it is a discard placeholder. Regular variables have a name that uniquely identifies them within a scope, so two variables with the same name would be ambiguous. Because '_' represents 'no identity', multiple occurrences do not create any ambiguity. Each '_' is independent — it is not the same variable appearing twice; it is a fresh discard each time."),
    ("Question 3: How do unnamed patterns work in nested record destructuring?",
     "Unnamed patterns use '_' to skip entire components or sub-components in a record pattern. For a deeply nested structure: record Order(Customer customer, List<Item> items, Address shippingAddress) {} record Customer(String name, String email) {}. If you only need the customer name: case Order(Customer(String name, _), _, _) -> name extracts the name from the nested Customer record and ignores the customer email, the items list, and the shipping address entirely. Each '_' at a component position means 'there is a component here with a specific type; I acknowledge it exists; I do not need to bind it to a name'. The compiler still verifies the structural shape of the pattern against the record's declared components."),
    ("Question 4: In what contexts can unnamed variables be used?",
     "Unnamed variables can be used in: local variable declarations (var _ = expr), for-each loop iteration variables (for (var _ : collection) {}), catch block exception variables (catch (Exception _) {}), try-with-resources resource variables (try (var _ = openResource()) {}), and pattern binding variables in instanceof and switch patterns (case Point(int x, _) -> x). They cannot be used for: method parameter names, field names, class names, or type parameter names. They also cannot be the left-hand side of a regular assignment expression — they are write-once, read-never."),
    ("Question 5: How does the '_' underscore behaviour differ between Java 8 and Java 9+?",
     "In Java 8 and earlier, underscore '_' was a valid identifier — you could have a field named _, a local variable named _, a method named _(), and it was simply an unusual naming choice. Some codebases, particularly those following certain coding conventions or generated code, actually used _ as a variable name. Starting in Java 9, _ was reserved as a keyword and cannot be used as an identifier. Any Java 8 code that uses _ as a variable or field name will produce a compile error when compiled with Java 9+ compatibility. Migration tools and IDEs flag these occurrences automatically. The reservation in Java 9 was explicitly made in preparation for JEP 443's unnamed variables."),
    ("Question 6: How do unnamed variables reduce noise in test code?",
     "In test code, you often need to call a method to verify it throws an exception, but you do not care about the exception object: var _ = assertThrows(ValidationException.class, () -> service.validate(null)); The assertThrows result (the thrown exception) is verified by the assertion itself; you do not need to inspect it further. Without unnamed variables: ValidationException ex = assertThrows(...) but ex is never used — IDE warns, @SuppressWarnings is needed, or you must write a comment explaining why. With '_', the intent is clear and no suppression is needed. Similarly, in setup methods that return configuration objects: var _ = mockito.when(mock.call()).thenReturn(val); where only the side effect of configuring the mock matters."),
    ("Question 7: Can you use unnamed patterns to implement a 'wildcard' match in a switch?",
     "An unnamed type pattern case T _ -> matches any value of type T and binds nothing. This is similar to the default case but type-specific: case Shape _ -> 'some shape' matches any Shape without naming the specific subtype. This is useful when you want to add a fallback case for a sealed type that handles all cases uniformly but need to distinguish from a true default that might also catch values of other types. However, for a true catch-all in a switch, default -> is clearer and more conventional. Unnamed type patterns are most valuable in partial pattern matching where most components are relevant but one is consistently irrelevant."),
    ("Question 8: What is the compiler flag required to use unnamed variables in Java 21?",
     "In Java 21, unnamed variables (JEP 443) are a preview feature. To use them, you must compile with javac --enable-preview --release 21 and run with java --enable-preview. In Maven, add <compilerArgs><arg>--enable-preview</arg></compilerArgs> to the maven-compiler-plugin configuration and <jvmArguments>--enable-preview</jvmArguments> to the maven-surefire-plugin if running tests. In Gradle, add compileJava.options.compilerArgs += ['--enable-preview'] and test.jvmArgs += '--enable-preview'. Preview features are fully functional but may change syntax or semantics before being finalised. In Java 22, JEP 456 finalised unnamed variables, removing the need for --enable-preview."),
    ("Question 9: How do unnamed variables help make code more resilient to refactoring?",
     "When a record gains a new component through refactoring, every pattern that explicitly binds all components needs to be updated. If a record Point(int x, int y) gains a third component to become Point(int x, int y, int z), every pattern case Point(int x, int y) fails to compile — a good safety net. But in code that only needed x, the fix is case Point(int x, _, _) which binds only x and ignores the two unnamed components. This is more resilient than case Point(int x, int y, int z) where y and z are bound but never used — which would generate unused variable warnings and has to be maintained as new components are added."),
    ("Question 10: How does Java's '_' compare to wildcard patterns in Scala and Rust?",
     "In Scala, _ is used extensively: as a wildcard type parameter, as an ignored variable in pattern matching, as a placeholder in function literals (list.map(_ + 1)), and as a wildcard import. Scala's _ is more overloaded and context-dependent. In Rust, _ is used exclusively as an ignored binding in pattern matching: match point { Point { x, y: _ } => x } ignores y. Java's unnamed variable is closest to Rust's _ — it is specifically and only for ignoring bindings, not for other syntactic purposes. This narrowness makes Java's _ more predictable. Haskell also uses _ in pattern matching as 'don't care', which is the original source of the convention across languages. Java's formalisation follows this established cross-language consensus."),
],
},

{
"title": "Topic 10: Unnamed Classes and Instance Main Methods",
"what_paras": [
    "Unnamed classes and instance main methods, introduced as a preview in Java 21 (JEP 463), address one of the most frequently cited barriers to Java for newcomers: the ceremony required to write even the simplest program. Traditional Java requires declaring a class, a public static void main method, and a String[] parameter before you can write a single line of executable logic. For someone learning programming for the first time, or for an experienced developer writing a quick prototype, this overhead is disproportionate to the task.",
    "With unnamed classes, a Java source file can contain method and field declarations directly without wrapping them in a class declaration. If the file contains a method named main(), that method serves as the entry point. The method can be an instance method (no static keyword) and can omit the String[] args parameter if not needed.",
],
"why_paras": [
    "The traditional 'Hello, World' in Java — public class HelloWorld { public static void main(String[] args) { System.out.println(\"Hello, World!\"); } } — requires understanding six distinct Java concepts before executing a single statement: class declarations, access modifiers, static methods, void return type, method parameters, and array types. For Python, the equivalent is one line: print('Hello, World!'). This is not a minor convenience issue — it affects how Java is taught and how quickly new programmers can be productive.",
    "Beyond learning contexts, unnamed classes serve scripting and tooling use cases. Java has had single-file source execution since Java 11 (java Hello.java), but still required the class wrapper and traditional main signature. Unnamed classes extend this simplicity to the source file itself, making Java viable for short scripts, prototypes, and command-line tools without the full project-setup overhead of a Maven or Gradle build.",
],
"how_paras": [
    "An unnamed class is any Java source file that contains top-level method or field declarations without an enclosing class declaration. The JVM treats the file as if all its contents were inside a class whose name matches the file name. If the file contains a main() method — either static or instance, with or without String[] args — it is executable. The JVM looks for main methods in priority order: static void main(String[]) first, then static void main(), then void main(String[]), then void main() with no parameters.",
    "Unnamed classes can have instance fields and helper methods declared at the top level of the file, just as if they were inside a class. They can use imports. They cannot have a package declaration (unnamed classes live in the unnamed package), cannot implement interfaces or extend classes (no extends or implements clause), and cannot be imported by other classes.",
],
"when_paras": [
    "Unnamed classes are appropriate for learning exercises, quick proof-of-concept programs, command-line scripts, and one-off utility programs that do not need to be part of a project structure. They are not appropriate for production code, library code, or any code that needs to be called from other classes. Production code benefits from explicit structure, package declarations, and clearly defined accessibility — none of which unnamed classes provide.",
],
"code": [
    "// Traditional Java Hello World (Java 1 through 20)",
    "public class Hello {",
    "    public static void main(String[] args) {",
    "        System.out.println(\"Hello, World!\");",
    "    }",
    "}",
    "",
    "// Java 21 Unnamed Class — no class wrapper, instance main",
    "void main() {",
    "    System.out.println(\"Hello, World!\");",
    "}",
    "",
    "// Unnamed class with instance fields and helper methods",
    "String appName = \"Demo\";",
    "int version = 1;",
    "",
    "void main() {",
    "    greet(\"Developer\");",
    "    System.out.printf(\"%s v%d started%n\", appName, version);",
    "}",
    "",
    "void greet(String name) {",
    "    System.out.println(\"Hello, \" + name + \"!\");",
    "}",
    "",
    "// Compiled and run with:",
    "// javac --enable-preview --release 21 Demo.java",
    "// java  --enable-preview Demo",
    "",
    "// Or single-file execution (Java 11+ with preview):",
    "// java --enable-preview --source 21 Demo.java",
],
"pitfalls_paras": [
    "Unnamed classes are a preview feature in Java 21 and require --enable-preview. They are not intended for production use. Using them in a production codebase creates several problems: they cannot be in a named package (making organisation impossible), they cannot be referenced by other classes (preventing reuse), and they lack the explicit structure that makes large codebases navigable.",
    "Since unnamed classes live in the unnamed package, they cannot use the import statement to import from other unnamed classes. Each unnamed class is isolated. This makes them suitable only for completely standalone programs with no dependencies other than the standard library (and third-party JARs on the classpath).",
],
"insight_paras": [
    "From a language design perspective, unnamed classes are the culmination of Java's effort to reduce on-boarding friction. Java 9 introduced JShell for interactive exploration. Java 11 added single-file source execution. Java 21's unnamed classes go one step further: even within a source file, the class wrapper is optional. This progression shows a deliberate strategy to make Java approachable at multiple levels of formality without changing the language's fundamentals for production code. For engineers mentoring juniors or running workshops, unnamed classes are a practical tool for reducing the initial cognitive load.",
],
"questions": [
    ("Question 1: What is the minimal runnable Java program possible in Java 21 with unnamed classes?",
     "The minimal runnable Java program in Java 21 with unnamed classes enabled is: void main() { } — this is a valid, compilable, runnable Java program. If you want it to actually do something: void main() { System.out.println(\"Hello\"); }. No class declaration, no access modifiers, no static keyword, no String[] parameter. The file name must end in .java and follow Java naming conventions for the compilation tools to work correctly. To compile: javac --enable-preview --release 21 Hello.java. To run: java --enable-preview Hello."),
    ("Question 2: What are instance main methods and how do they differ from traditional static main methods?",
     "A traditional main method is declared as public static void main(String[] args) — it is a static method belonging to the class, not to any instance. An instance main method is declared without the static keyword: void main() or void main(String[] args). When an instance main method is used as the entry point, the JVM creates an instance of the class (using a no-args constructor) and calls main() on that instance. This enables using instance fields and instance methods naturally from main, and removes the need to understand static before writing your first Java program. The JVM searches for main methods in priority order: static with args, static without args, instance with args, instance without args."),
    ("Question 3: What are the limitations of unnamed classes compared to named classes?",
     "Unnamed classes have several significant limitations. They cannot have a package declaration — they are always in the unnamed package. They cannot extend any class (no extends clause). They cannot implement any interface (no implements clause). They cannot be referenced by name from other classes, making them non-reusable. They cannot declare inner classes. They cannot have a constructor declaration other than the implicit default constructor. These limitations collectively mean unnamed classes are purely for standalone scripts and learning exercises, not for any code that needs to be part of a larger system."),
    ("Question 4: How does this feature relate to Java 11's single-file source execution?",
     "Java 11 introduced the ability to run a single .java file directly with 'java Hello.java' without an explicit compilation step. The file still required a traditional class declaration and static void main. Java 21's unnamed classes go further by eliminating the class declaration itself. The two features compose well: 'java --enable-preview --source 21 Hello.java' on a file containing just 'void main() { System.out.println(\"Hello\"); }' will compile and execute it in one step. This makes Java suitable for the same use cases as Python or Ruby scripts for simple tasks, without requiring a build system."),
    ("Question 5: Why was 'public static void main(String[] args)' considered problematic for beginners?",
     "The traditional main signature requires understanding six independent concepts: the 'public' access modifier (visibility rules), 'static' (class-level vs instance-level distinction), 'void' (return types), 'main' (special method name known to the JVM), 'String[]' (array types), and 'args' (conventional parameter name). None of these are specific to the logic of the program; they are all JVM infrastructure. A beginner asking 'what does public static void mean' before they have written any logic is confronting accidental complexity — complexity from implementation details, not from the problem being solved. Unnamed classes and instance main methods defer these concepts to later in the learning journey."),
    ("Question 6: Can unnamed classes use third-party libraries?",
     "Yes — unnamed classes can use any class on the classpath, including third-party libraries. The classpath is specified at compile and run time just as for any Java program. An unnamed class can import com.fasterxml.jackson.databind.ObjectMapper and use it normally: import com.fasterxml.jackson.databind.ObjectMapper; void main() throws Exception { var mapper = new ObjectMapper(); System.out.println(mapper.writeValueAsString(Map.of('key', 'value'))); }. The limitation is only on the unnamed class's own structure (no package, no extends/implements), not on what it can consume."),
    ("Question 7: How does the JVM determine which main method to call when an unnamed class has multiple?",
     "The JVM searches for main methods in a specific priority order: first, a static void main(String[] args) method (traditional signature), then a static void main() method with no args, then a void main(String[] args) instance method, and finally a void main() instance method with no args. The first one found in this priority order is used as the entry point. If you have both a static and instance main method in an unnamed class, the static one takes precedence. This priority order ensures backward compatibility: existing code with traditional static main will continue to work without modification."),
    ("Question 8: What happens to accessibility modifiers in unnamed classes?",
     "You can use public, protected, private, or package-private access modifiers on methods and fields in unnamed classes, and they are syntactically valid. However, since unnamed classes cannot be imported, extended, or accessed by name from other classes, the modifiers have no practical effect on external visibility — there is no 'external' for an unnamed class. The modifiers might affect how the generated class is accessed reflectively, but for typical use cases, they are irrelevant. You can simply omit them and use package-private access for everything."),
    ("Question 9: Can an unnamed class be in the same source file as a named class?",
     "No. An unnamed class is the entire content of the source file — there is no class declaration wrapping the top-level declarations, and you cannot mix top-level method declarations with a named class declaration in the same file. If a source file contains a class declaration, it is a regular named class file. If a source file contains top-level method declarations without a class wrapper, it is an unnamed class. These two forms are mutually exclusive within a single file."),
    ("Question 10: What is the expected long-term role of unnamed classes in the Java ecosystem?",
     "The JDK Enhancement Proposal 463 positions unnamed classes as a 'low-ceremony' entry point for Java, explicitly targeting three scenarios: educational use (teaching programming with Java without boilerplate), scripting (running Java source files as scripts), and exploratory coding (quick prototypes and experiments). The consensus among Java architects is that unnamed classes will remain a specialised feature for these scenarios rather than becoming a production idiom. Production code benefits from the explicitness that named classes, package declarations, and access modifiers provide. However, unnamed classes may become important for cloud-native serverless functions and CLI tools where a minimal Java function is deployed as a single file, especially as Project Leyden's ahead-of-time compilation improves startup times for such scripts."),
],
},

{
"title": "Topic 11: String Templates",
"what_paras": [
    "String Templates, introduced as a preview feature in Java 21 (JEP 430), provide a structured, extensible mechanism for embedding expressions into string literals. Unlike simple string interpolation (as found in Kotlin, JavaScript, and Python), Java's String Templates route the interpolation through a template processor — an object that receives the template's literal parts and expression values and produces a result. The STR processor (built-in) produces a String by simple concatenation. Custom processors can produce any type and can validate, transform, or sanitise the values.",
    "The syntax uses a processor followed by a string containing embedded expressions in curly braces prefixed by a backslash: STR.\"Hello, \\{name}! You have \\{messageCount} messages.\". The processor is separated from the string literal by a dot. The embedded expressions can be arbitrary Java expressions — method calls, ternary expressions, arithmetic — evaluated at runtime.",
],
"why_paras": [
    "Java has historically offered several string composition mechanisms, each with significant drawbacks. String concatenation using '+' is verbose, creates many intermediate String objects in the absence of JIT optimisation, and produces code that is harder to read than the intent. String.format() is compact but not type-safe: format strings are not validated by the compiler, and mismatches between format specifiers and arguments are runtime errors. The formatted() method (Java 15) is better but has the same fundamental limitation. MessageFormat is powerful but verbose and uses an unfamiliar syntax.",
    "The deeper problem with all existing approaches is security. When strings include dynamic user input — as they universally do in SQL queries, HTML content, shell commands, and URLs — string concatenation is the primary vector for injection attacks. There is no language-level mechanism to distinguish 'trusted string literal' from 'untrusted user input' in a concatenated string. Template processors solve this: a safe SQL processor can receive the literal parts and the values separately, substitute bind parameters for the values, and never concatenate user input directly into a query string.",
],
"how_paras": [
    "The STR template processor is a built-in static constant that converts a StringTemplate into a String by concatenating the literal fragments with the string representations of the embedded expressions. It is the most commonly used processor and directly replaces string concatenation in most cases. STR.\"The answer is \\{6 * 7}.\" is equivalent to \"The answer is \" + (6 * 7) + \".\" but more readable and slightly more efficient.",
    "The FMT processor, also built-in, interprets embedded expressions as printf-style format specifiers. FMT.\"Balance: %,.2f\\{balance}\" formats balance as a comma-separated decimal with two decimal places. The format specifiers follow the same rules as String.format() but are embedded directly in the string with their values.",
    "The RAW processor returns the StringTemplate object itself rather than a String. StringTemplate has two components: a list of string fragments (the literal parts between the embedded expressions) and a list of values (the results of evaluating the expressions). Custom template processors implement the StringTemplate.Processor functional interface, which receives the StringTemplate and produces a result of any type. A custom HTML processor could escape all values for safe embedding in HTML. A custom SQL processor could create a PreparedStatement with bind parameters, completely eliminating the possibility of SQL injection at the language level.",
],
"when_paras": [
    "For simple string interpolation — embedding variable values in message strings, log messages, debugging output — STR replaces both '+' concatenation and String.format(). For formatted numeric output, FMT provides printf-style formatting inline. For security-sensitive contexts — building SQL queries, constructing HTML, forming shell commands — a custom processor is the correct choice, because STR simply concatenates and provides no injection safety. Do not use STR for SQL queries and call it secure; the security benefit requires a custom processor.",
],
"code": [
    "// NOTE: --enable-preview is required for Java 21",
    "",
    "// STR processor — basic interpolation",
    "String name = \"Alice\";",
    "int score   = 95;",
    "String msg  = STR.\"Hello, \\{name}! Your score is \\{score}.\";",
    "// Hello, Alice! Your score is 95.",
    "",
    "// Expressions in templates (not just variables)",
    "double price = 9.99;",
    "int    qty   = 3;",
    "String receipt = STR.\"Total: $\\{price * qty} for \\{qty} items\";",
    "// Total: $29.97 for 3 items",
    "",
    "// Ternary expression inside template",
    "String status = STR.\"User is \\{user.isActive() ? \"active\" : \"inactive\"}\";",
    "",
    "// FMT processor — printf-style formatting",
    "String formatted = FMT.\"Balance: %,.2f\\{balance} as of %tF\\{LocalDate.now()}\";",
    "",
    "// Multi-line template with text block",
    "String json = STR.",
    "    \"\"\"",
    "    {",
    "        \\\"name\\\":  \\\"\\{name}\\\",",
    "        \\\"score\\\": \\{score},",
    "        \\\"active\\\": \\{user.isActive()}",
    "    }",
    "    \"\"\";",
    "",
    "// Custom SQL processor (conceptual — prevents injection)",
    "// SqlQuery q = SQL.\"SELECT * FROM users WHERE email = \\{email}\";",
    "// The SQL processor creates: PreparedStatement + [email as bind param]",
    "// Never concatenates email directly into the SQL string",
    "// This is the key security benefit that STR does NOT provide",
],
"pitfalls_paras": [
    "The most dangerous misconception about String Templates is that STR provides injection safety. It does not. STR.\"SELECT * FROM users WHERE id = \\{userId}\" is exactly equivalent to \"SELECT * FROM users WHERE id = \" + userId — the userId value is converted to a string and concatenated. If userId contains SQL code, it will be executed. The injection safety benefit of String Templates comes exclusively from custom processors that handle the literal parts and values separately. Using STR for SQL is as dangerous as string concatenation.",
    "String Templates are a preview feature in Java 21 and were still a preview in Java 22. The feature's design received community feedback and may be refined before being finalised. In particular, the STR and FMT processor naming and the \\{} syntax within text blocks has been discussed. Do not use String Templates in library code meant to compile against multiple Java versions without confirming that the feature is stable in your target version.",
],
"insight_paras": [
    "The architectural significance of String Templates is not the STR processor — that is just syntax sugar for concatenation. The significance is the template processor model, which separates the literal structure of a string from the runtime values embedded in it. This separation is what makes injection safety possible at the language level. A SQL query is not just a string — it is a structured thing with a fixed schema (the SQL literal parts) and variable data (the user-provided values). By passing these two things separately to a processor that knows the distinction, you can build a system where SQL injection is not merely discouraged but architecturally impossible. This is the same insight that parametrised queries have always embodied, but now expressed as a language feature rather than an API discipline.",
],
"questions": [
    ("Question 1: What is a template processor and why is it the key design decision in String Templates?",
     "A template processor is an object that implements StringTemplate.Processor<T, E> — a functional interface that takes a StringTemplate and produces a result of type T. Every String Template expression uses a processor: STR, FMT, RAW, or a custom one. The processor receives the template as a structured object containing two lists: the literal string fragments (the parts that never change) and the values (the results of evaluating the embedded expressions). The processor decides how to combine these. The key design decision is that the processor, not the language, decides what to do with the values. This enables injection-safe processors: a SQL processor can use the values as bind parameters in a PreparedStatement rather than concatenating them into the query string."),
    ("Question 2: What is the difference between the STR and FMT built-in processors?",
     "STR is a simple interpolation processor: it calls toString() on each embedded value and concatenates the fragments and values in order to produce a String. No formatting is applied; numbers are converted by Integer.toString() or similar. FMT is a formatting processor that treats embedded expressions as if they were arguments to String.format(). It looks for printf-style format specifiers in the fragment immediately preceding each value: the text %,.2f before \\{balance} tells FMT to format balance as a comma-separated decimal with two places. FMT uses Locale.ROOT by default. STR is appropriate for all general string building; FMT is appropriate when precise numeric or date formatting is needed inline."),
    ("Question 3: How do String Templates help prevent SQL injection?",
     "String concatenation for SQL — 'SELECT * FROM users WHERE id = ' + id — is vulnerable because if id contains SQL code like '1 OR 1=1', the query becomes 'SELECT * FROM users WHERE id = 1 OR 1=1', returning all users. A custom SQL processor receives the template structure: literal parts ['SELECT * FROM users WHERE id = ', ''] and values [id]. Instead of concatenating, the processor builds: query = 'SELECT * FROM users WHERE id = ?' and a parameter list [id]. The user-supplied value never appears in the SQL string — it is always a bind parameter. This makes injection structurally impossible. The language enforces the separation of code (the SQL literal) and data (the values), rather than leaving it as a developer discipline."),
    ("Question 4: Are String Templates finalised in Java 21, and what is their current status?",
     "String Templates are a preview feature in Java 21 (JEP 430) and remained a preview in Java 22. As of early 2024, the JDK team was still gathering feedback on the feature's design, particularly around the processor API and the syntax. Preview features require --enable-preview to use and may change syntax or semantics before being finalised. They are not recommended for use in library code published to Maven Central or in production applications that must compile against the final Java specification. Monitor the OpenJDK JEP tracker for the finalisation of JEP 430 (or a successor JEP) before committing to this feature in production code."),
    ("Question 5: How do you write a custom template processor?",
     "A template processor implements StringTemplate.Processor<T, E extends Throwable> by providing a process(StringTemplate st) method. The StringTemplate has two methods: fragments() returning a List<String> of the literal parts, and values() returning a List<Object> of the evaluated expression values. The processor interleaves them to produce a result: StringTemplate.Processor<String, RuntimeException> UPPER = st -> { var sb = new StringBuilder(); var frags = st.fragments(); var vals = st.values(); for (int i = 0; i < vals.size(); i++) { sb.append(frags.get(i)); sb.append(vals.get(i).toString().toUpperCase()); } sb.append(frags.get(frags.size() - 1)); return sb.toString(); }; String result = UPPER.\"hello \\{name}, goodbye \\{farewell}\";"),
    ("Question 6: Can String Templates be used inside text blocks?",
     "Yes — the template processor syntax works with text blocks, combining Java 15's text block feature with Java 21's String Templates. You use a text block string as the template literal: STR.'\\\"\\\"\\\"    {\\n        \\\"name\\\": \\\"\\{name}\\\",\\n        \\\"age\\\": \\{age}\\n    }\\n    \\\"\\'\\\"'. Text block indentation stripping and trailing-whitespace rules apply to the literal parts of the template. The embedded \\{expressions} are evaluated normally. This combination is ideal for generating multi-line JSON, XML, HTML, or SQL where the structure is fixed and the values are dynamic."),
    ("Question 7: What is the RAW processor and when is it useful?",
     "The RAW processor returns the StringTemplate object itself rather than a processed String. This is useful when you want to pass the template's structure to another system for processing, when you want to inspect or log the template before processing, or when you are building a library that accepts templates as inputs. For example, a test framework might accept a template and format it differently based on the test output format. RAW.\"Hello \\{name}\" returns a StringTemplate whose fragments() is ['Hello ', ''] and values() is [name]. The consumer of this StringTemplate can then process it however is appropriate for its context."),
    ("Question 8: How do String Templates compare to Kotlin's string interpolation?",
     "Kotlin's string interpolation is simpler: \\\"Hello, \\$name\\\" or \\\"Result: \\${2 + 2}\\\" — expressions are always evaluated to strings and concatenated. There is no processor model; the interpolation always produces a String. Kotlin's approach is more convenient for the common case (simple interpolation) but provides no mechanism for injection safety or alternative output types. Java's approach requires an explicit processor (STR, FMT, or custom) at the cost of slightly more syntax, but gains the ability to produce any type and to separate literal parts from values. For security-sensitive code, Java's template processor model is fundamentally more powerful. For casual string building, Kotlin's \\$name syntax is more ergonomic."),
    ("Question 9: Can you use complex expressions inside \\{} in a String Template?",
     "Yes — any Java expression that produces a value can appear inside \\{}: method calls, ternary operators, arithmetic, lambda calls, and even switch expressions. STR.\"Result: \\{numbers.stream().mapToInt(Integer::intValue).sum()}\". However, complex expressions inside a template literal significantly hurt readability. The best practice is to compute complex values in named variables first and embed only the variable: int total = numbers.stream().mapToInt(Integer::intValue).sum(); String msg = STR.\"Total: \\{total}\". This keeps the template readable and the computation separately understandable and testable."),
    ("Question 10: How do String Templates affect the performance of string construction?",
     "The STR processor is implemented to be at least as efficient as StringBuilder-based concatenation. The JVM can optimise the known structure of a String Template (fixed literal parts, variable values) into a pre-sized StringBuilder append chain or similar construct. String Templates should be slightly more efficient than '+' concatenation in a loop (which can create many intermediate String objects) but roughly equivalent to a well-written StringBuilder-based approach. The primary motivation for String Templates is expressiveness and safety, not performance. For extreme performance requirements, StringBuilder with pre-allocated capacity is still the most predictable approach, but String Templates with STR are appropriate for all other string construction needs."),
],
},

{
"title": "Topic 12: Sequenced Collections",
"what_paras": [
    "Sequenced Collections, introduced in Java 21 (JEP 431), add three new interfaces to the Java Collections Framework that represent collections with a well-defined encounter order: SequencedCollection<E>, SequencedSet<E>, and SequencedMap<K,V>. These interfaces provide a uniform API for accessing the first and last elements of an ordered collection, adding elements at either end, removing elements from either end, and obtaining a reversed view of the collection. Unlike the features covered in previous topics, Sequenced Collections is a finalised, production-ready feature in Java 21.",
    "These interfaces are retrofitted onto the existing collections hierarchy. List extends SequencedCollection. LinkedHashSet implements SequencedSet. LinkedHashMap and TreeMap implement SequencedMap. Deque extends SequencedCollection. This means that code using ArrayList, LinkedList, LinkedHashSet, LinkedHashMap, and TreeMap gains access to the new uniform API immediately, without any changes to how these collections are created or used.",
],
"why_paras": [
    "Before Java 21, accessing the first or last element of different ordered collection types required using different, inconsistent APIs. For a List, getting the first element was list.get(0) and the last was list.get(list.size() - 1). For a Deque, it was deque.getFirst() and deque.getLast(). For a SortedSet, it was sortedSet.first() and sortedSet.last(). None of these had a common interface type — you could not write a generic method that accepted 'any ordered collection' and called 'give me the first element' on it without knowing the specific type. There was also no standard way to get a reversed view of any ordered collection.",
    "This inconsistency was not merely an aesthetic issue — it was a practical obstacle to writing generic algorithms that operate on ordered data from either end. A method that processes elements in both forward and reverse order had to either accept a List specifically, copy to a new List and reverse it, or write duplicate code. Sequenced Collections solve this by providing a single interface that all ordered collections implement, with a consistent API for end-access and reversal.",
],
"how_paras": [
    "SequencedCollection<E> adds the following methods to the Collection interface: addFirst(E e) inserts an element at the beginning, addLast(E e) appends an element at the end, getFirst() returns the first element (throws NoSuchElementException if empty), getLast() returns the last element, removeFirst() removes and returns the first element, removeLast() removes and returns the last element, and reversed() returns a reversed view of the collection. The reversed view is a live view — it reflects changes to the original collection and modifications through the view affect the original.",
    "SequencedSet<E> extends both SequencedCollection<E> and Set<E>, adding the same first/last/reversed API to ordered sets. LinkedHashSet and TreeSet implement SequencedSet. For LinkedHashSet, 'first' means the element inserted earliest that has not been removed; for TreeSet, 'first' means the element with the smallest value according to the comparator.",
    "SequencedMap<K,V> adds a parallel API for maps: firstEntry() and lastEntry() return Map.Entry<K,V> for the first and last entries, putFirst(K,V) and putLast(K,V) insert entries at the beginning or end (moving existing entries if the key already exists), sequencedKeySet() returns a SequencedSet<K>, sequencedValues() returns a SequencedCollection<V>, sequencedEntrySet() returns a SequencedSet<Map.Entry<K,V>>, and reversed() returns a reversed view of the map.",
],
"when_paras": [
    "SequencedCollection is the right type to use in method signatures whenever you need 'a collection with a defined order and access to both ends'. This is more expressive than List (too specific) and more precise than Collection (too general). Use it for: implementing double-ended algorithms that process from both ends, building LRU caches that need removeLast(), implementing sliding windows over ordered data, and writing utility methods that should work with both List and Deque. The reversed() method is particularly useful for algorithms that need to iterate in both directions without copying data.",
],
"code": [
    "import java.util.*;",
    "",
    "// SequencedCollection API on ArrayList",
    "SequencedCollection<String> list = new ArrayList<>(List.of(\"B\", \"C\", \"D\"));",
    "list.addFirst(\"A\");  // [A, B, C, D]",
    "list.addLast(\"E\");   // [A, B, C, D, E]",
    "System.out.println(list.getFirst()); // A",
    "System.out.println(list.getLast());  // E",
    "list.removeFirst();  // [B, C, D, E]",
    "list.removeLast();   // [B, C, D]",
    "",
    "// reversed() — a live view, not a copy",
    "SequencedCollection<String> reversed = list.reversed();",
    "System.out.println(reversed.getFirst()); // D  (was last in original)",
    "reversed.forEach(System.out::println);   // D, C, B  (reversed order)",
    "// Modifications via reversed view affect original:",
    "reversed.addFirst(\"E\");  // prepend to reversed = append to original",
    "System.out.println(list); // [B, C, D, E]",
    "",
    "// SequencedSet with LinkedHashSet",
    "SequencedSet<String> ordered = new LinkedHashSet<>();",
    "ordered.add(\"banana\"); ordered.add(\"apple\"); ordered.add(\"cherry\");",
    "System.out.println(ordered.getFirst()); // banana  (first inserted)",
    "System.out.println(ordered.getLast());  // cherry  (last inserted)",
    "",
    "// SequencedMap with LinkedHashMap",
    "SequencedMap<String, Integer> map = new LinkedHashMap<>();",
    "map.put(\"one\", 1); map.put(\"two\", 2); map.put(\"three\", 3);",
    "System.out.println(map.firstEntry()); // one=1",
    "System.out.println(map.lastEntry());  // three=3",
    "map.putFirst(\"zero\", 0);  // {zero=0, one=1, two=2, three=3}",
    "map.putLast(\"four\", 4);   // {zero=0, one=1, two=2, three=3, four=4}",
    "",
    "// LRU cache pattern using SequencedMap",
    "class LRUCache<K,V> {",
    "    private final int capacity;",
    "    private final SequencedMap<K,V> store = new LinkedHashMap<>();",
    "",
    "    public void put(K key, V value) {",
    "        store.remove(key);        // remove if exists (to re-insert at end)",
    "        store.putLast(key, value); // insert as most-recently-used",
    "        if (store.size() > capacity) store.pollFirstEntry(); // evict LRU",
    "    }",
    "}",
],
"pitfalls_paras": [
    "The reversed() method returns a view, not a copy. This is efficient (O(1)) but means that modifications to either the original collection or the reversed view are visible in both. If you iterate the reversed view while also modifying the original collection, you will encounter ConcurrentModificationException. If you need an independent copy in reverse order, create a new collection from the view: new ArrayList<>(list.reversed()).",
    "Calling getFirst() or getLast() on an empty SequencedCollection throws NoSuchElementException. Unlike Optional-returning methods, there is no null-safe getter. Always check isEmpty() before calling these methods on collections whose emptiness is possible, or use a try-catch if you expect the collection to be non-empty and want the exception for truly unexpected emptiness.",
    "For sorted collections (TreeSet, TreeMap), addFirst() and addLast() have constrained semantics. TreeSet maintains sorted order, so addFirst(element) only succeeds if element is less than or equal to the current first element according to the comparator. If you try to addFirst() an element that would not naturally be first, the behaviour depends on the implementation — for TreeSet it throws ClassCastException or IllegalArgumentException. These methods are most safely used on insertion-ordered collections (LinkedHashSet, LinkedHashMap, ArrayList, LinkedList) where the order is by insertion time.",
],
"insight_paras": [
    "The most practically valuable addition in Sequenced Collections is the reversed() view. Before Java 21, getting a reversed view of an ArrayList required either Collections.reverse() (which mutates the original), creating a new ArrayList and calling Collections.sort() with reversed comparator, or iterating from the end with a manual index counter. reversed() provides an O(1) view that is bidirectional: you can iterate it forward (which is the original's backward), add to its front (which adds to the original's back), and it reflects all changes to the original. This is exactly the right tool for algorithms that need bidirectional traversal, such as palindrome detection, reverse-iteration utilities, and producing output in reverse chronological order.",
    "At the API design level, replacing List with SequencedCollection in method signatures that only need ordered-with-end-access is a meaningful improvement. A method signature like public T processOrdered(SequencedCollection<T> data) is more expressive than public T processOrdered(List<T> data) because it communicates exactly the capability required (ordered, with end access) and accepts a broader range of inputs (ArrayList, LinkedList, Deque). This is the Liskov Substitution Principle applied correctly: accept the most general type that satisfies your requirements.",
],
"questions": [
    ("Question 1: What problem do Sequenced Collections solve in the Java Collections Framework?",
     "Before Java 21, different ordered collection types exposed their ordering through inconsistent, incompatible APIs. Getting the first element of a List required list.get(0); for a Deque it was deque.getFirst(); for a SortedSet it was sortedSet.first(). There was no common interface that said 'this is an ordered collection with defined first and last elements'. This inconsistency prevented writing generic methods that worked with any ordered collection type. It also meant there was no standard way to get a reversed view of a collection — every collection type had different (or no) support for reversal. Sequenced Collections solve this by introducing SequencedCollection, SequencedSet, and SequencedMap as common supertypes with a uniform API."),
    ("Question 2: What is the difference between SequencedCollection, SequencedSet, and SequencedMap?",
     "SequencedCollection<E> extends Collection<E> and adds methods for first/last element access, insertion at either end, removal from either end, and reversed(). It is implemented by List, Deque, and their implementations. SequencedSet<E> extends both SequencedCollection<E> and Set<E>, combining ordered-access semantics with set uniqueness — no duplicates. LinkedHashSet (insertion order) and TreeSet (sort order) implement it. SequencedMap<K,V> extends Map<K,V> and adds first/last entry access, putFirst/putLast for ordered insertion, sequenced views for keys/values/entries, and reversed(). LinkedHashMap and TreeMap implement it."),
    ("Question 3: What does reversed() return and how does it differ from creating a reversed copy?",
     "reversed() returns a live view of the original collection in reverse order. It is O(1) — no elements are copied, no new collection is allocated. The view and the original are backed by the same data: changes to the original appear in the reversed view, and changes made through the reversed view affect the original. addFirst(x) on the reversed view is equivalent to addLast(x) on the original, because 'first' in the reversed view is 'last' in the original. In contrast, new ArrayList<>(list.reversed()) creates an independent copy of the elements in reversed order. O(n) allocation and copying, but the copy is independent of the original. Use the view when you need to iterate or access without creating copies; use the copy when you need independence."),
    ("Question 4: How does putFirst() work on a SequencedMap like LinkedHashMap?",
     "putFirst(key, value) inserts or moves the entry to the beginning of the map's encounter order. If the key does not exist in the map, it is inserted with the given value as the first entry. If the key already exists with a different value, it is updated and moved to the front. This allows implementing usage-tracking patterns: every time a key is accessed, putFirst it to mark it as most recently used. Conversely, putLast(key, value) moves or inserts the entry at the end — marking it as least recently used. For a LRU cache: on access, call putFirst to promote; to evict the least recently used, call pollFirstEntry() on the reversed map or check lastEntry() and remove it."),
    ("Question 5: For which collection implementations does addFirst() and addLast() have constrained behaviour?",
     "For insertion-order collections (ArrayList, LinkedList, ArrayDeque, LinkedHashSet, LinkedHashMap), addFirst and addLast work exactly as expected: they add the element at the beginning or end of the insertion-order sequence. For sort-order collections (TreeSet, TreeMap), the behaviour is constrained: the collection maintains sort order, so addFirst(element) only succeeds if element would naturally be the smallest element according to the sort order. If you call treeSet.addFirst(element) where element is not smaller than the current first element, the implementation may throw an exception or violate the sorted order invariant. For these collections, addFirst and addLast should be understood as 'add, which happens to be at the front/back because of the sort order' — they are not operations to place elements at arbitrary positions."),
    ("Question 6: How do Sequenced Collections integrate with the Stream API?",
     "SequencedCollection extends Collection, which has stream() and spliterator(). A reversed view from reversed() also extends Collection, so reversed().stream() produces a Stream in reverse order. This is a significant improvement over pre-Java-21 approaches: you no longer need to copy to a list, call Collections.reverse(), then stream. list.reversed().stream().map(...).collect(toList()) iterates the list in reverse order as a stream pipeline without any copying. The stream produced from reversed() respects the reverse encounter order, so findFirst() on a reversed stream returns the last element of the original collection."),
    ("Question 7: How would you use Sequenced Collections to implement a simple LRU cache?",
     "LinkedHashMap can be constructed with accessOrder=true: new LinkedHashMap<K,V>(capacity, 0.75f, true). This causes it to move an entry to the end when it is accessed. With SequencedMap: every get(key) call internally moves the key to the end (most recently used). To evict: lruMap.pollFirstEntry() removes and returns the least recently used entry (the one at the beginning, which was moved to the front least recently). Override removeEldestEntry or simply check size: if (map.size() > capacity) map.pollFirstEntry(). The SequencedMap API makes this pattern more explicit: map.firstEntry() to inspect the LRU candidate, map.pollFirstEntry() to evict it."),
    ("Question 8: What is sequencedKeySet() and how does it differ from keySet()?",
     "keySet() on a Map returns a Set<K> — a set with no defined order (even if the underlying map is ordered). sequencedKeySet() on a SequencedMap returns a SequencedSet<K> — a set that preserves the map's encounter order and provides getFirst(), getLast(), and reversed(). For a LinkedHashMap, sequencedKeySet().getFirst() returns the key of the first-inserted entry. sequencedKeySet().reversed() iterates keys in reverse insertion order. This is important when you want to process map keys in a guaranteed order using the sequenced API rather than relying on the iteration order of the regular keySet() (which is ordered for LinkedHashMap but not contractually guaranteed by the Map interface)."),
    ("Question 9: Which pre-existing collection classes gained the SequencedCollection interface in Java 21?",
     "ArrayList implements SequencedCollection through List. LinkedList implements SequencedCollection through both List and Deque. ArrayDeque implements SequencedCollection through Deque. LinkedHashSet implements SequencedSet. TreeSet implements SequencedSet (with sort-order semantics). LinkedHashMap implements SequencedMap. TreeMap implements SequencedMap. HashSet and HashMap do not implement SequencedSet or SequencedMap because they have no defined encounter order. Vector, Stack, and legacy collections also gained the interfaces through inheritance. All these changes are backward compatible — existing code continues to work unchanged."),
    ("Question 10: How do you safely call getFirst() and getLast() without risking NoSuchElementException?",
     "Both getFirst() and getLast() throw NoSuchElementException for empty collections. The safe patterns are: (1) Check before calling: if (!collection.isEmpty()) { T first = collection.getFirst(); }. (2) Use a try-catch: try { return collection.getFirst(); } catch (NoSuchElementException e) { return defaultValue; }. (3) Convert to Optional: Optional<T> first = collection.isEmpty() ? Optional.empty() : Optional.of(collection.getFirst()). (4) Use stream with findFirst: collection.stream().findFirst() returns Optional<T> and returns empty for empty collections. Option (1) is the most readable for null-tolerant code. Option (4) is the cleanest for functional pipelines that already use Optional."),
],
},

]
},
]

# ═══════════════════════════════════════════════════════════════
# PDF CONSTRUCTION
# ═══════════════════════════════════════════════════════════════

def build_pdf():
    S = make_styles()
    doc = SimpleDocTemplate(
        OUTPUT, pagesize=A4,
        leftMargin=20*mm, rightMargin=20*mm,
        topMargin=20*mm, bottomMargin=20*mm,
        title="Modern Java Features — Principal Engineer's Deep Dive",
        author="Sadhaka On Campus"
    )
    story = []

    # ── COVER ────────────────────────────────────────────────
    story.append(Spacer(1, 28*mm))
    cb = Table([[Paragraph(
        "Modern Java Features<br/>Complete Theory Reference",
        S['cover_title']
    )]], colWidths=[170*mm])
    cb.setStyle(TableStyle([
        ('BACKGROUND', (0,0),(-1,-1), C_DARK),
        ('TOPPADDING',    (0,0),(-1,-1), 22),
        ('BOTTOMPADDING', (0,0),(-1,-1), 22),
    ]))
    story.append(cb)
    story.append(Spacer(1, 5*mm))
    story.append(Paragraph("Java 8  ·  Java 17  ·  Java 21", S['cover_sub']))
    story.append(Spacer(1, 3*mm))
    story.append(Paragraph("Sadhaka On Campus — Core Java Module", S['cover_tag']))
    story.append(Spacer(1, 6*mm))
    story.append(Paragraph(
        "12 Topics — Each written in full prose theory mode: What, Why, How, When, Code, "
        "Pitfalls, Principal Engineer Insights, and 10 deep-dive Q&amp;A questions with detailed answers.",
        S['cover_sub']
    ))
    story.append(Spacer(1, 10*mm))
    ab = Table([[Paragraph(
        "<b>Written for Both Freshers and Senior Engineers</b><br/>"
        "Every explanation is complete narrative prose — no bullet points — "
        "so you can read and deeply understand each concept from first principles.",
        ParagraphStyle('_ab', fontName='Helvetica', fontSize=11,
                       textColor=C_DARK, alignment=TA_CENTER, leading=16)
    )]], colWidths=[170*mm])
    ab.setStyle(TableStyle([
        ('BACKGROUND', (0,0),(-1,-1), C_YELLOW),
        ('TOPPADDING',    (0,0),(-1,-1), 10),
        ('BOTTOMPADDING', (0,0),(-1,-1), 10),
    ]))
    story.append(ab)
    story.append(PageBreak())

    # ── TOPICS ────────────────────────────────────────────────
    for ver in TOPICS:
        # Version banner
        vb = Table([[Paragraph(ver['version'], S['h_topic'])]], colWidths=[170*mm])
        vb.setStyle(TableStyle([
            ('BACKGROUND', (0,0),(-1,-1), C_DARK),
            ('TOPPADDING',    (0,0),(-1,-1), 14),
            ('BOTTOMPADDING', (0,0),(-1,-1), 14),
            ('LEFTPADDING',   (0,0),(-1,-1), 14),
        ]))
        story.append(vb)
        story.append(Spacer(1, 4*mm))
        for p in ver['version_intro_paras']:
            story.append(Paragraph(p, S['body']))
        story.append(PageBreak())

        for topic in ver['topics']:
            # Topic banner
            tb = Table([[Paragraph(topic['title'], S['h_topic'])]], colWidths=[170*mm])
            tb.setStyle(TableStyle([
                ('BACKGROUND', (0,0),(-1,-1), C_BLUE),
                ('TOPPADDING',    (0,0),(-1,-1), 10),
                ('BOTTOMPADDING', (0,0),(-1,-1), 10),
                ('LEFTPADDING',   (0,0),(-1,-1), 14),
            ]))
            story.append(tb)
            story.append(Spacer(1, 3*mm))

            BG_WHAT   = colors.HexColor("#EBF8FF")
            BG_WHY    = colors.HexColor("#F0FFF4")
            BG_HOW    = colors.HexColor("#FFFFF0")
            BG_WHEN   = colors.HexColor("#FFF5F5")
            BG_PIT    = colors.HexColor("#FFFBEB")
            BG_INSIGHT= colors.HexColor("#F5F3FF")

            for label, key, bg, border in [
                ("WHAT IS IT?",               "what_paras",    BG_WHAT,    C_BLUE),
                ("WHY DOES IT EXIST?",        "why_paras",     BG_WHY,     C_GREEN),
                ("HOW DOES IT WORK?",         "how_paras",     BG_HOW,     C_AMBER),
                ("WHEN TO USE IT?",           "when_paras",    BG_WHEN,    C_ACCENT),
            ]:
                if key in topic:
                    box = section_box(label, topic[key], S, bg=bg, border=border)
                    story.append(box)
                    story.append(Spacer(1, 2*mm))

            # Code
            if "code" in topic:
                story.append(Paragraph("Code Example", S['h2']))
                story.append(code_block(topic['code'], S))
                story.append(Spacer(1, 2*mm))

            # Pitfalls
            if "pitfalls_paras" in topic:
                box = section_box("COMMON PITFALLS AND MISTAKES", topic['pitfalls_paras'],
                                   S, bg=BG_PIT, border=C_AMBER)
                story.append(box)
                story.append(Spacer(1, 2*mm))

            # Insight
            if "insight_paras" in topic:
                box = section_box("PRINCIPAL ENGINEER PERSPECTIVE", topic['insight_paras'],
                                   S, bg=BG_INSIGHT, border=C_PURPLE)
                story.append(box)
                story.append(Spacer(1, 3*mm))

            # Q&A
            story.append(hr())
            qa_banner = Table([[Paragraph(
                "Questions and Answers — " + topic['title'],
                ParagraphStyle('_qa', fontName='Helvetica-Bold', fontSize=11,
                               textColor=C_WHITE, alignment=TA_CENTER)
            )]], colWidths=[170*mm])
            qa_banner.setStyle(TableStyle([
                ('BACKGROUND', (0,0),(-1,-1), C_ACCENT),
                ('TOPPADDING',    (0,0),(-1,-1), 7),
                ('BOTTOMPADDING', (0,0),(-1,-1), 7),
            ]))
            story.append(qa_banner)
            story.append(Spacer(1, 3*mm))

            for q, a in topic['questions']:
                story.append(Paragraph(q, S['q_text']))
                ans_box = Table([[Paragraph(a, S['ans'])]], colWidths=[168*mm])
                ans_box.setStyle(TableStyle([
                    ('BACKGROUND', (0,0),(-1,-1), colors.HexColor("#F9FAFB")),
                    ('LINEBEFORE', (0,0),(0,-1),  3, C_ACCENT),
                    ('TOPPADDING',    (0,0),(-1,-1), 5),
                    ('BOTTOMPADDING', (0,0),(-1,-1), 5),
                    ('LEFTPADDING',   (0,0),(-1,-1), 10),
                    ('RIGHTPADDING',  (0,0),(-1,-1), 10),
                ]))
                story.append(ans_box)
                story.append(Spacer(1, 2*mm))

            story.append(PageBreak())

    # ── CLOSING REFERENCE TABLE ──────────────────────────────
    story.append(banner("Quick Reference Summary — All 12 Topics", C_DARK))
    story.append(Spacer(1, 4*mm))
    tdata = [
        [Paragraph("<b>Topic</b>", S['body']),
         Paragraph("<b>Java</b>", S['body']),
         Paragraph("<b>Core Purpose</b>", S['body']),
         Paragraph("<b>Key Rule</b>", S['body'])],
        ["Lambda", "8", "Pass behaviour as a value", "Captured vars must be effectively final"],
        ["Functional Interfaces", "8", "Type-safe behaviour abstraction", "Prefer built-in types over custom"],
        ["Optional<T>", "8", "Return type for possibly-absent values", "Never use as field or parameter type"],
        ["Streams API", "8", "Declarative data processing pipelines", "Streams are lazy and consumed once"],
        ["Method References", "8", "Shorthand for single-method lambdas", "Choose for readability, not terseness"],
        ["Records", "17", "Immutable data-carrier classes", "Not for JPA entities; use for DTOs"],
        ["Sealed Classes", "17", "Closed, exhaustively checkable hierarchies", "Combine with records and switch"],
        ["Pattern Matching Switch", "21", "Type-safe exhaustive dispatch", "More specific patterns first always"],
        ["Unnamed Patterns/_", "21*", "Discard unused variables explicitly", "Preview — needs --enable-preview (Java 21)"],
        ["Unnamed Classes", "21*", "Low-ceremony scripts and prototypes", "Not for production code"],
        ["String Templates", "21*", "Processor-model string interpolation", "Custom processor needed for SQL safety"],
        ["Sequenced Collections", "21", "Uniform first/last API for ordered collections", "reversed() is a live view, not a copy"],
    ]
    t = Table(tdata, colWidths=[38*mm, 14*mm, 64*mm, 56*mm])
    t.setStyle(TableStyle([
        ('BACKGROUND', (0,0),(-1,0), C_BLUE),
        ('TEXTCOLOR',  (0,0),(-1,0), C_WHITE),
        ('FONTNAME',   (0,0),(-1,0), 'Helvetica-Bold'),
        ('FONTSIZE',   (0,0),(-1,-1), 8.5),
        ('ROWBACKGROUNDS', (0,1),(-1,-1), [colors.white, colors.HexColor("#EBF5FB")]),
        ('GRID',  (0,0),(-1,-1), 0.5, colors.HexColor("#CBD5E1")),
        ('TOPPADDING',    (0,0),(-1,-1), 4),
        ('BOTTOMPADDING', (0,0),(-1,-1), 4),
        ('LEFTPADDING',   (0,0),(-1,-1), 5),
        ('VALIGN', (0,0),(-1,-1), 'TOP'),
    ]))
    story.append(t)
    story.append(Spacer(1, 3*mm))
    story.append(Paragraph("* Preview feature in Java 21 — requires --enable-preview flag.", S['body']))
    story.append(Spacer(1, 8*mm))

    # Final note
    fn = Table([[Paragraph(
        "As a principal engineer once said: 'Java 8 taught us to think in transformations. "
        "Java 17 taught us that impossible states should be unrepresentable. "
        "Java 21 taught us that the compiler should enforce every contract we can express.' "
        "Master these twelve features — not just their syntax, but their design rationale and production implications — "
        "and you will write Java that is safer, clearer, and more maintainable than code written before 2020.",
        S['body']
    )]], colWidths=[170*mm])
    fn.setStyle(TableStyle([
        ('BACKGROUND', (0,0),(-1,-1), colors.HexColor("#F5F3FF")),
        ('LINEABOVE',  (0,0),(-1,0),  3, C_PURPLE),
        ('TOPPADDING',    (0,0),(-1,-1), 12),
        ('BOTTOMPADDING', (0,0),(-1,-1), 12),
        ('LEFTPADDING',   (0,0),(-1,-1), 14),
        ('RIGHTPADDING',  (0,0),(-1,-1), 14),
    ]))
    story.append(fn)

    doc.build(story)
    print("PDF built:", OUTPUT)

build_pdf()
PYEOF
echo "Script written"