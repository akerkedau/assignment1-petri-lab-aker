# Petri Lab: Grow Your First Colony

OOP (Java) · Assignment 1

## 1. What the program does

The program simulates a small colony of microbes in a Petri dish. A `Microbe` eats food, burns energy every tick according to its size, divides into two when it has at least 80 energy, and dies when its energy drops to 0. A `PetriDish` keeps the microbes in a fixed-size array and moves time forward one tick at a time: first every microbe lives, then every microbe tries to divide, and the daughters are added to the end of the array. Both classes protect their data: every field is private, and invalid values (blank names, energy outside 0–100, size outside 0.5–10.0, NaN, bad capacity) are replaced with defaults or rejected, so the program never crashes. `Main` runs a demo with 6 microbes of 3 species, and `PetriTests` checks the rules with 33 normal, boundary and invalid cases.

## 2. How to compile and run

Java 17 or newer. From the project root:

```bash
javac -d out src/*.java
java -cp out Main
java -cp out PetriTests
```

## 3. Screenshots

Class diagram (`docs/classes.png`):

![Class diagram](docs/classes.png)

`Main` output: the invalid microbe, the first division at tick 1, the death of `Giant` at tick 7 and `removeDead()`:

![Main output, part 1](docs/screenshots/main-output-1.png)
![Main output, part 2](docs/screenshots/main-output-2.png)

All tests pass (`passed: 33, failed: 0`):

![Tests passing](docs/screenshots/tests-passing.png)

## 4. Questions

**Why is there no setter for species, energy and generation?**
Each of these values has its own rule for how it can change, and a setter would let any code break that rule.
- `species` is `final`. A microbe cannot turn into another species, and a daughter always has the parent's species.
- `energy` must change only through the microbe's own behaviour: `eat()` raises it (never above 100), `live()` lowers it and kills the microbe at 0, and `divide()` halves it. With `setEnergy(100)` you could, for example, give energy to a dead microbe or skip the cost of dividing.
- `generation` is 1 for a new microbe and is set only by `divide()` (parent + 1). A setter would let the family history be faked.

So the object controls its own state, and the only way to change it is through methods that keep it valid. That is encapsulation.

**Why does `tick()` save `before`, even though a daughter (energy ≤ 50) could not divide in its first tick anyway?**
In the divide loop `count` grows every time a daughter is added. If the loop ran up to `count`, it would also visit the new daughters. Today that happens to be harmless only because a daughter has at most 50 energy and cannot divide. But the code would then be correct by coincidence: if a rule changed (for example the threshold became 40, or a daughter got more energy), daughters would divide in the same tick they were born, their daughters too, and one tick could fill the whole dish. Saving `before` states the rule directly in the code: only the microbes that were in the dish when the tick started take part in it, and daughters start from the next tick. Both loops (live and divide) use the same fixed bound, so the loop never depends on a value that changes inside it.

**One bug I met and how I fixed it**
In `eat()` the first version was `if (energy + food > 100) energy = 100; else energy += food;`. The test `eat(Integer.MAX_VALUE)` failed: `energy + food` overflowed to a negative number, so the check was false and energy became negative. The fix compares food with the free space instead of adding first: `if (food >= 100 - energy) energy = 100;`. `100 - energy` is always between 0 and 100, so it cannot overflow.

## 5. AI use

Tool: I used AI as an assistant to help me understand java concepts and clarify the requirements of the assignment. When I had problems with my code like errors while running or while uploading the project to github, I sent screenshots of said errors, and it showed me how to fix them. It also explained the difficult parts of the project work and helped me check and debug the code.
