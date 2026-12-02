# 🐼 Bunk Buddy

Bunk Buddy is an attendance tracker for college students. It follows the
real class timetable, lets you mark each class as present or absent, and
tells you whether you can safely miss the next one.

## What it does
- Shows the day's classes from the timetable, including 2-period labs
- Marks each class present or absent with one tap
- Calculates attendance per subject and overall
- Shows how many classes you can miss, or must attend to reach 75%
- Colours subjects 🟢 safe (85%+), 🟡 risky (75% to below 85%), 🔴 shortage (below 75%)
- Adds funny quotes, party poppers and a bomb effect, plus a panda that reacts to your attendance
- Includes a "What if?" calculator and a starting count for classes already held
- Has login, so every user keeps their own attendance
- Works as a website and as a terminal menu, using the same Java code and data

## Built with
Java (built-in HttpServer), HTML, CSS, JavaScript, JUnit 5

## Java concepts used
Packages, abstract class with 3-level inheritance, interface (default, static
and private methods), overloaded constructors, 2D arrays, recursion, inner class,
custom exceptions with try-catch-finally, multithreading (synchronized,
wait/notify, join), enum, wrapper classes, string parsing, JUnit tests