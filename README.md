<div align="center">

<img src="docs/markivo-logo.svg" alt="Markivo Logo" width="112" height="112" />

# Markivo

**Offline-First Academic Marks & Class Register Manager for Professors**

[![Kotlin](https://img.shields.io/badge/Kotlin-2.2.10-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)](https://kotlinlang.org/)
[![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?style=for-the-badge&logo=jetpackcompose&logoColor=white)](https://developer.android.com/jetpack/compose)
[![Room Database](https://img.shields.io/badge/Room-2.7.0%20(WAL)-3DDC84?style=for-the-badge&logo=android&logoColor=black)](https://developer.android.com/training/data-storage/room)
[![Min SDK](https://img.shields.io/badge/Min%20SDK-24%20(Android%207.0)-0F172A?style=for-the-badge)](https://developer.android.com/about/versions/nougat)
[![Target SDK](https://img.shields.io/badge/Target%20SDK-36-4F46E5?style=for-the-badge)](https://developer.android.com/about/versions)
[![Offline First](https://img.shields.io/badge/100%25-Offline--First-10B981?style=for-the-badge)](#privacy--offline-first-guarantee)

<p align="center">
  A sleek, notebook-style university internal marks register designed to replace paper gradebooks and messy spreadsheets.<br/>
  Built with modern Android architecture, real-time analytics, smart bulk roster import, and instant A4 PDF &amp; Excel-ready CSV exports.
</p>

[Features](#-key-features) •
[App Workflow](#-app-workflow) •
[Tech Stack](#-tech-stack) •
[Architecture](#-architecture--data-model) •
[Getting Started](#-getting-started) •
[Author](#-author--support)

</div>

---

## 📖 Overview

**Markivo** gives university professors, lecturers, and educators a fast, tactile, and completely offline workspace to manage class registers, internal assessments, and student scores on the go.

Every subject section lives in its own organized digital **Register**, complete with smart roster importing, dual-mode grading (spreadsheet grid or individual scorecard), automated pass/fail summaries, and one-tap **PDF / CSV** sharing—all backed by local SQLite storage with zero internet dependency.

---

## ✨ Key Features

### 📊 Academic Dashboard
- **Real-Time Overview:** Instantly view total active class registers, unique student count, and class-wise average performance.
- **Quick Actions:** Jump straight to creating a new class register, entering marks, or generating a class report sheet.

### 📚 Organized Class Registers
- **Structured Metadata:** Categorize registers by **Class/Section**, **Subject Name & Code**, **Department**, **Program** (`B.Tech`, `M.Tech`, `Diploma`, `Vocational`, or custom), **Semester**, and **Academic Year**.
- **Instant Search & Multi-Filtering:** Filter registers dynamically by department, program, academic year, or live search query.
- **Customizable Taxonomies:** Add or remove departments, academic years, and programs directly inline during register creation.

### 👥 Smart Student Roster Management
- **Bulk-Paste Parser:** Paste raw student lists directly from WhatsApp, Excel, or text files (CSV, tab, semicolon, or numbered lines). Markivo automatically:
  - Skips common header rows (`Sr.No`, `Roll No`, `Name`, etc.).
  - Detects roll numbers vs. student names heuristically.
  - Auto-generates `REG-XXX` roll numbers if omitted.
  - Flags duplicate roll numbers or short names in a live preview before saving.
- **Cross-Register Roster Copy:** Reuse an existing student roster from another class register in one tap.

### 📝 Flexible Assessments & Scheduling
- **Custom Assessments:** Define any internal evaluation (`IA1`, `IA2`, `Quiz`, `Lab`, `Midterm`) with custom maximum marks.
- **Optional Calendar Date Tagging:** Attach an assessment date via the native Android Calendar picker so you always remember when an exam or quiz was conducted.

### ⚡ Dual-Mode Marks Grading
- **Roster Marks Grid:** Spreadsheet-style matrix for rapid batch score entry across all students and assessments.
- **Individual Grading View:** Focused student-by-student scorecard displaying live obtained marks, percentage, `Pass` / `Fail` / `Pending` status, quick prev/next navigation, and one-tap **Absent** marking.

### 📄 Professional Reports & Exports
- **Dual Report Perspectives:** Switch between **Class-Wise Summary** and **Student-Wise Detailed Sheet**.
- **A4 PDF Report Generation:** Programmatically renders clean, multi-page A4 `PdfDocument` sheets featuring academic headers, summary KPIs (`Total Students`, `Pass %`, `Academic Year`), alternating row shading, and timestamped page footers.
- **Excel-Ready CSV Export:** Exports UTF-8 with BOM (`\uFEFF`) CSV files for seamless compatibility with Microsoft Excel and Google Sheets, shared securely via `FileProvider`.

### 🎨 Polished UX & Data Portability
- **Glassmorphism & Aurora Neon Design:** Custom Material 3 palette with **System**, **Light**, and **Dark** theme modes.
- **Full JSON Backup & Restore:** Export your entire local database (`notebooks`, `students`, `assessments`, `marks`, `dropdownItems`) as a portable JSON file and restore it anytime.
- **Diagnostics-Ready Issue Reporter:** Built-in bug report screen that attaches app version, OS/SDK level, device model, screen metrics, and hardware telemetry automatically to an email intent (with clipboard backup).

---

## 🧭 App Workflow

```mermaid
flowchart LR
    A[📊 Dashboard] --> B[📚 Class Registers]
    A --> C[➕ New Register]
    A --> D[⚙️ Settings & Backup]
    B --> E[📖 Inside Register]
    C --> E
    E --> F[👥 Students\nSingle / Bulk Paste / Copy]
    E --> G[📝 Assessments\nMax Marks + Calendar Date]
    E --> H[✏️ Marks Entry\nGrid Matrix or Individual Card]
    E --> I[📄 Reports\nA4 PDF & UTF-8 CSV Export]
```

<!--
## 📱 Screenshots
Once you upload screenshots to `docs/screenshots/` (or drag & drop them in GitHub's editor), remove these comment tags:

| Dashboard | Class Registers | Marks Grid | Reports & PDF |
| :---: | :---: | :---: | :---: |
| <img src="docs/screenshots/dashboard.png" width="200" alt="Dashboard"/> | <img src="docs/screenshots/registers.png" width="200" alt="Class Registers"/> | <img src="docs/screenshots/marks_grid.png" width="200" alt="Marks Grid"/> | <img src="docs/screenshots/reports.png" width="200" alt="Reports"/> |
-->

---

## 🛠️ Tech Stack

| Category | Technology / Library | Version | Purpose |
| :--- | :--- | :--- | :--- |
| **Language** | Kotlin | `2.2.10` | 100% Kotlin codebase |
| **UI Framework** | Jetpack Compose + Material 3 | BOM `2024.09.00` | Declarative edge-to-edge UI |
| **Architecture** | MVVM (`AndroidViewModel`, `StateFlow`) | Lifecycle `2.8.7` | Reactive unidirectional state flow |
| **Local Database** | AndroidX Room (SQLite + WAL) | `2.7.0` | Offline-first relational storage |
| **Annotation Processing** | KSP (Kotlin Symbol Processing) | `2.3.5` | Room & Moshi code generation |
| **JSON Serialization** | Moshi (`moshi-kotlin`) | `1.15.2` | Complete database JSON backup/restore |
| **Concurrency** | Kotlin Coroutines & Flow | `1.10.2` | Off-main-thread I/O & reactive queries |
| **PDF & Sharing** | Android `PdfDocument` + `FileProvider` | Platform API | Multi-page A4 PDF & UTF-8 CSV export |
| **Testing** | JUnit 4, Robolectric, Roborazzi | `4.16.1` / `1.59.0` | Unit, JVM & Compose screenshot tests |

---

## 🏛️ Architecture & Data Model

Markivo follows a clean **MVVM + Repository** architecture backed by **Room** with **Write-Ahead Logging (WAL)** enabled for fast startup and safe concurrent reads/writes.

```mermaid
erDiagram
    NOTEBOOKS ||--o{ STUDENTS : contains
    NOTEBOOKS ||--o{ ASSESSMENTS : defines
    STUDENTS ||--o{ MARKS : receives
    ASSESSMENTS ||--o{ MARKS : scores

    NOTEBOOKS {
        int id PK
        string className
        string department
        string academicYear
        string subjectName
        string subjectCode
        string program
        int semester
        long createdAt
    }
    STUDENTS {
        int id PK
        int notebookId FK
        string name
        string rollNo
        string email
    }
    ASSESSMENTS {
        int id PK
        int notebookId FK
        string name
        int maxMarks
        long date
    }
    MARKS {
        int id PK
        int studentId FK
        int assessmentId FK
        double score
        boolean isAbsent
    }
    DROPDOWN_ITEMS {
        int id PK
        string type
        string value
    }
```

### 📂 Project Structure

```text
app/src/main/java/com/example/
├── MainActivity.kt              # Edge-to-edge entry point & dynamic theme host
├── data/
│   ├── AppDatabase.kt           # Room DB singleton (v4) with WAL & destructive fallback
│   ├── Dao.kt                   # Reactive Flow queries & transactional restore
│   ├── Entities.kt              # Notebook, Student, Assessment, Mark, DropdownItem
│   ├── Models.kt                # NotebookStats, ParsedStudentPreview, BackupData
│   └── Repository.kt            # Data abstraction & academic defaults seeding
├── viewmodel/
│   └── MarksViewModel.kt        # Screen state, bulk-paste parser, backup/restore logic
├── ui/
│   ├── Screens.kt               # All Compose screens, tabs, dialogs & report views
│   └── theme/
│       ├── Color.kt             # Aurora Neon Light & Dark Material 3 color tokens
│       ├── Theme.kt             # Custom ColorScheme & LocalDarkTheme provider
│       └── Type.kt              # Material 3 typography scale
└── utils/
    └── ReportExporter.kt        # A4 PdfDocument renderer, CSV writer & FileProvider share
```

---

## 🚀 Getting Started

### Prerequisites
- **Android Studio** Ladybug / Meerkat or newer
- **JDK 11** or higher
- **Android SDK** with Platform `36` installed

### Installation & Build

1. **Clone the repository**
   ```bash
   git clone https://github.com/<your-username>/markivo-android.git
   cd markivo-android
   ```

2. **Open in Android Studio**
   - Let Gradle sync dependencies automatically via `gradle/libs.versions.toml`.

3. **Build Debug APK via CLI**
   ```bash
   ./gradlew assembleDebug
   ```

4. **Install on a connected device or emulator**
   ```bash
   ./gradlew installDebug
   ```

---

## 🧪 Running Tests

Markivo uses **JUnit 4**, **Robolectric** for fast JVM Android framework tests, and **Roborazzi** for Compose UI screenshot verification:

```bash
# Run unit & Robolectric tests
./gradlew :app:testDebugUnitTest

# Verify Compose screenshot tests
./gradlew :app:verifyRoborazziDebug
```

---

## 🔒 Privacy & Offline-First Guarantee

- **Zero Telemetry & Zero Cloud Lock-In:** All academic records, student lists, and marks are stored strictly on-device in a local Room SQLite database.
- **Full Data Ownership:** Export a complete, human-readable JSON snapshot of your entire register database at any time via **Settings → Export Database Backup**.
- **Minimal Permissions:** Uses Android's standard `FileProvider` and system share sheets without requesting intrusive broad storage permissions.

---

## 👨‍💻 Author & Support

**Akash Pattanayak** — *App Developer & Designer*

- 💼 **LinkedIn:** [linkedin.com/in/akashpattanayak2006](https://www.linkedin.com/in/akashpattanayak2006/)
- 📧 **Support & Bug Reports:** [thesolotechfounder@gmail.com](mailto:thesolotechfounder@gmail.com)

---

<div align="center">
  <sub>Built with ❤️ for educators using Kotlin &amp; Jetpack Compose.</sub>
</div>
