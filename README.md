# Smart Habit & Task Organizer

A feature-rich productivity application built with **Java Swing** and **SQLite**, designed to help users build positive habits and manage tasks effectively through gamification.

> **Course:** Object-Oriented Programming (OOP)  
> **Language:** Java (JDK 8+)  
> **Database:** SQLite (via JDBC)  
> **GUI Framework:** Java Swing

---

## Features

| Feature | Description |
|---|---|
| **User Authentication** | Register and login system with input validation |
| **Task Management** | Create, complete, and delete tasks with deadlines |
| **Habit Tracking** | Track daily habits with streak counting and best-streak records |
| **Priority System** | Assign priority levels: Low, Medium, High, Urgent (color-coded) |
| **Category System** | Organize items into: Work, Study, Health, Personal, Other |
| **Gamification Engine** | Earn XP, level up (1–10), and unlock rank titles |
| **Achievement Badges** | 8 unlockable badges for milestones (First Step, Week Warrior, Legend, etc.) |
| **Motivational Quotes** | Rotating inspirational quotes on the dashboard |
| **Smart Alerts** | Visual indicators for overdue tasks and tasks due today |
| **Progress Report Export** | Export a detailed `.txt` report with all stats and achievements |
| **Modern Dark Theme** | Hand-crafted dark UI with gradient headers and hover effects |

---

## Rank System

| Level | XP Required | Rank Title |
|:---:|:---:|:---:|
| 1–2 | 0 – 119 | Beginner |
| 3–4 | 120 – 349 | Apprentice |
| 5–6 | 350 – 749 | Achiever |
| 7–8 | 750 – 1499 | Master |
| 9–10 | 1500 – 2000+ | Grandmaster |

- Completing a **Task** awards **10 XP**
- Completing a **Habit** (daily) awards **5 XP**

---

## OOP Concepts Demonstrated

This project is structured to clearly demonstrate all core Object-Oriented Programming principles:

### 1. Abstraction
**File:** `model/Activity.java`  
The `Activity` class is declared as `abstract`. It cannot be instantiated directly — only its children (`Task`, `Habit`) can be created. It defines the common blueprint that all activities share, with abstract methods that force children to implement their own logic.

### 2. Inheritance
**Files:** `model/Task.java`, `model/Habit.java`  
Both `Task` and `Habit` extend `Activity` using the `extends` keyword. They inherit shared fields (`id`, `title`, `category`) and add their own unique fields (`deadline`/`priority` for Task, `streak`/`bestStreak` for Habit). The `super()` call in constructors invokes the parent constructor.

### 3. Encapsulation
**Files:** `model/User.java`, `model/Achievement.java`, all model classes  
All fields in every class are declared `private`. Access is controlled through public getter and setter methods. The `User.setXp()` method validates input before setting, and `User.getLevel()` is a computed property that calculates the level from XP rather than storing it directly.

### 4. Polymorphism

#### Method Overriding (Runtime Polymorphism)
**Files:** `model/Task.java`, `model/Habit.java`  
Both classes override `markCompleted()` from Activity. Task's version awards 10 XP and marks as permanently done. Habit's version awards 5 XP and tracks daily streaks. In `DashboardScreen.java`, we see dynamic dispatch:

```java
Activity activityToComplete = task;  // or habit
activityToComplete.markCompleted(db); // Java decides at RUNTIME which version to call
```

#### Method Overloading (Compile-time Polymorphism)
**Files:** `model/Task.java`, `model/Habit.java`  
Both classes have two constructors with different parameter lists — one for loading from the database (all fields) and one for creating new objects (fewer fields with defaults).

### 5. Interface
**Files:** `service/Completable.java`, `service/QuoteProvider.java`  
Two interfaces define contracts:
- `Completable` — implemented by `Activity`, requires `markCompleted()` and `getActivityType()`
- `QuoteProvider` — implemented by `MotivationalQuotes`, requires `getRandomQuote()`

Interfaces allow different classes to share a capability without sharing an inheritance chain.

### 6. Exception Handling
**Files:** `service/InvalidInputException.java`, `ui/LoginScreen.java`, `database/DatabaseManager.java`  
- **Custom Exception:** `InvalidInputException extends Exception` — our own exception class for input validation
- **try-catch:** Used throughout `DatabaseManager` for SQL errors and in `DashboardScreen` for file I/O
- **try-with-resources:** Used in `DatabaseManager` for automatic resource cleanup (`PreparedStatement`, `Connection`)
- **throw/throws:** `LoginScreen.validateInput()` throws `InvalidInputException` when input is invalid

### 7. Enum
**Files:** `model/Priority.java`, `model/Category.java`  
Java enums with fields, constructors, and methods. Each constant (`LOW`, `MEDIUM`, `HIGH`, `URGENT`) carries its own label and color — demonstrating that enums are special classes.

### 8. Collections Framework
**Used throughout:** `ArrayList`, `List` for storing tasks, habits, achievements, and quotes. Enhanced for-loops for iteration.

---

## Project Structure

```
Smart Habit & Task Organizer/
│
├── Main.java                          # Entry point
├── compile.bat                        # Compile script
├── run.bat                            # Run script
├── setup.sql                          # Database schema reference
│
├── model/                             # Data Layer
│   ├── Activity.java                  # Abstract base class
│   ├── Task.java                      # Extends Activity
│   ├── Habit.java                     # Extends Activity
│   ├── User.java                      # User with XP/Level system
│   ├── Achievement.java               # Badge data class
│   ├── Priority.java                  # Enum (LOW → URGENT)
│   └── Category.java                  # Enum (WORK → OTHER)
│
├── service/                           # Business Logic Layer
│   ├── Completable.java               # Interface
│   ├── QuoteProvider.java             # Interface
│   ├── MotivationalQuotes.java        # Implements QuoteProvider
│   ├── GamificationEngine.java        # XP/Level/Achievement logic
│   └── InvalidInputException.java     # Custom exception
│
├── database/                          # Persistence Layer
│   └── DatabaseManager.java           # SQLite CRUD operations
│
├── ui/                                # Presentation Layer
│   ├── AppTheme.java                  # Colors, fonts, UI helpers
│   ├── RoundedPanel.java              # Custom painted panel
│   ├── LoginScreen.java               # Login/Register screen
│   └── DashboardScreen.java           # Main dashboard
│
└── lib/
    └── sqlite-jdbc.jar                # SQLite JDBC driver
```

---

## Class Diagram

```
                    ┌─────────────────────┐
                    │   «interface»        │
                    │   Completable        │
                    │─────────────────────│
                    │ + markCompleted(db)  │
                    │ + getActivityType()  │
                    └────────┬────────────┘
                             │ implements
                    ┌────────▼────────────┐
                    │   «abstract»        │
                    │   Activity          │
                    │─────────────────────│
                    │ - id: int           │
                    │ - userId: int       │
                    │ - title: String     │
                    │ - category: Category│
                    │ - completed: boolean│
                    └────────┬────────────┘
                             │ extends
              ┌──────────────┴──────────────┐
              │                             │
     ┌────────▼────────┐          ┌────────▼────────┐
     │     Task        │          │     Habit       │
     │─────────────────│          │─────────────────│
     │ - deadline      │          │ - streak        │
     │ - priority      │          │ - bestStreak    │
     │─────────────────│          │ - lastCompleted │
     │ + markCompleted │          │─────────────────│
     │   → 10 XP       │          │ + markCompleted │
     │                 │          │   → 5 XP+streak │
     └─────────────────┘          └─────────────────┘

     ┌─────────────────┐   ┌─────────────────────────┐
     │     User        │   │  «interface»             │
     │─────────────────│   │  QuoteProvider            │
     │ - username      │   │─────────────────────────│
     │ - password      │   │ + getRandomQuote()       │
     │ - xp            │   └─────────┬───────────────┘
     │─────────────────│             │ implements
     │ + getLevel()    │   ┌─────────▼───────────────┐
     │ + getRankTitle()│   │  MotivationalQuotes      │
     └─────────────────┘   └─────────────────────────┘
```

---

## How to Run

### Prerequisites
- **Java JDK 8** or higher installed
- `JAVA_HOME` set and `javac`/`java` available in PATH

### Steps

1. **Compile:**
   ```
   compile.bat
   ```
   Or manually:
   ```
   javac -cp ".;lib/*" model\*.java service\*.java database\*.java ui\*.java Main.java
   ```

2. **Run:**
   ```
   run.bat
   ```
   Or manually:
   ```
   java -cp ".;lib/*" Main
   ```

3. **Usage:**
   - Register a new account or login
   - Add tasks with priority and category
   - Add daily habits to track
   - Complete tasks/habits to earn XP and level up
   - Check your achievement badges
   - Export your progress report

---

## Technologies Used

| Technology | Purpose |
|---|---|
| **Java SE** | Core programming language |
| **Java Swing** | GUI framework |
| **SQLite** | Lightweight embedded database |
| **JDBC** | Database connectivity |

---

## Screenshots

The application features a modern dark theme with:
- Gradient header with user rank and XP progress bar
- Color-coded task priorities (green → red)
- Streak tracking for daily habits
- Achievement badges system
- Motivational quotes that change on each visit

---

## License

This project was developed as a semester final project for an Object-Oriented Programming course.
