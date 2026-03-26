RecipeBook is an Android app built with Kotlin, designed for managing and exploring recipes. It leverages Jetpack libraries for a modern, scalable UI and includes unit testing setup for reliable development.

Features
Material Design components for intuitive user interface.

ConstraintLayout for flexible, responsive layouts.

Core KTX extensions for concise Kotlin code.

JUnit and Espresso for comprehensive testing.

Gradle version catalogs for streamlined dependency management.

Tech Stack
Language: Kotlin 1.9.0

Build Tool: Android Gradle Plugin 8.6.1

UI: AppCompat 1.7.0, Material 1.12.0, Activity 1.9.2

Layout: ConstraintLayout 2.1.4

Testing: JUnit 4.13.2, AndroidX JUnit 1.2.1, Espresso 3.6.1

Getting Started
Prerequisites
Android Studio (latest stable)

JDK 17 or higher

Android SDK API 34+

Installation
Clone the repository:

text
git clone https://github.com/yourusername/RecipeBook.git
Open the project in Android Studio.

Sync Gradle files and build the project.

Run on an emulator or physical device.

Project Structure
text
RecipeBook/
├── app/                 # Main application module
├── gradle.properties    # Gradle configurations
├── libs.versions.toml   # Dependency versions
├── settings.gradle.kts  # Project settings (rootProject.name = "RecipeBook")
├── build.gradle.kts     # Top-level build script
└── data_extraction_rules.xml  # Backup rules
Running Tests
Execute unit tests via Android Studio or Gradle:

text
./gradlew test
Contributing
Fork the project.

Create a feature branch (git checkout -b feature/AmazingFeature).

Commit changes (git commit -m 'Add some AmazingFeature').

Push to the branch (git push origin feature/AmazingFeature).

Open a Pull Request.
