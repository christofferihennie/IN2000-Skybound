# Architecture Documentation

## Table of Contents
- [1. Architecture Overview](#1-architecture-overview)
  - [1.1 Model-View-ViewModel](#11-model-view-viewmodel)
  - [1.2 Unidirectional Data Flow](#12-unidirectional-data-flow)
- [2. Technology Stack](#2-technology-stack)
  - [Jetpack compose and Material 3](#jetpack-compose-and-material-3)
  - [Hilt](#hilt)
  - [RoomDB](#roomdb)
  - [KotlinX DateTime](#kotlinx-datetime)
- [3. Android Version Compatibility](#3-android-version-compatibility)
- [4. Object-oriented principles](#4-object-oriented-principles)
  - [4.1 Low Coupling](#41-low-coupling)
  - [4.2 High Cohesion](#42-high-cohesion)
- [5. Extending the Application and maintaining the codebase](#5-extending-the-application-and-maintaining-the-codebase)

## 1. Architecture Overview

This project uses the Model-View-ViewModel (MVVM) design pattern, and Unidirectional Data Flow (UDF), we have chosen this approach to developing the application due to google official endorsement on how to develop android applications.

We have clearly separated each part of the app into two layers, one called data that handles the logic, and one called ui that handles the part that the user sees. The data layer is again separated into datasources which is where we fetch data fro different sources, and repositories where the data from the datasources is molded into the data that we want to show the user. In the ui layer each screen is it's own package and the layer it self consists of both a view which is what the user sees and interacts with and a viewModel which takes the data from the repository and connects it to the view.

### 1.1 Model-View-ViewModel
Model-View-ViewModel (MVVM) is an architectural pattern that structures Android applications by separating concerns into three distinct components. The Model manages data and business logic, the View presents information to users through UI elements, and the ViewModel serves as an intermediary that processes data for display and handles UI-related logic.

In Android, MVVM operates through a unidirectional data flow where ViewModels expose observable data streams that Views passively consume. When users interact with the interface, the View delegates actions to the ViewModel, which communicates with the Model and updates its observable state. This approach is supported through Android's Architecture Components, particularly the ViewModel class, LiveData or Flow for reactive programming, and Data Binding for declarative UI updates.

Developers adopt MVVM in Android for several compelling reasons. It addresses the platform's configuration change challenges by preserving data across events like screen rotations. The pattern significantly improves testability by isolating UI logic in ViewModels that can be tested independently of Android components. MVVM also provides a consistent approach to concurrency management and reduces boilerplate code through data binding mechanisms.

MVVM has become the standard architecture for Android applications because it aligns perfectly with Google's recommended practices and provides elegant solutions to Android-specific development challenges, while promoting maintainable and scalable code organization.

By choosing this design pattern we could create the application in an efficient manner that made it easy to work together while also separate enough to minimize code collisions and made the data flow easy and intuitively. It made testing the application much easier and together with automated dependency injection fast to develop the features of the application in a safe manor.

### 1.2 Unidirectional Data Flow
Unidirectional Data Flow (UDF) is an architectural pattern that establishes a single-direction flow of data throughout an application. In this model, data travels predictably from a single source of truth through the various layers of an application, with state changes occurring in a controlled, cyclical manner.

In Android, UDF typically implements a cycle where the UI layer displays the current state and dispatches user actions (events), a middle layer processes these actions and updates the state, and the updated state flows back to the UI for rendering. Unlike bidirectional approaches where components freely communicate with each other, UDF enforces a strict one-way flow: state down, events up.

This pattern is particularly valuable in Android development because it addresses the platform's inherent complexity around lifecycle management and concurrency. By centralizing state management, UDF prevents inconsistencies that commonly occur when multiple components independently modify shared data. The pattern provides predictable behavior across configuration changes like screen rotations, which frequently disrupt Android applications.

We choose UDF for this project because it offers excellent predictability and debuggability. With a single source of truth for application state, we could easily track how and why the UI changes, eliminating an entire class of state-related bugs. The pattern also simplified testing by clearly separating state management from presentation logic.

## 2. Technology Stack
We have in developing the app chosen to use these technologies to improve the development experience and ease of developing new features.

### Jetpack compose and Material 3
Jetpack compose is the ui toolkit we have used to build the ui in a responsive and clean manor. Using this toolkit together with the Material 3 ui library we have been able to create a ui that is easy to use and follows good UU practices. This has made the development much easier and allowed us to make rapid changes to ui when we saw that something was not working.

### Hilt
By using Hilt to have automatic dependency injection (DI) it allowed us to minimize boilerplate and easier change parts of classes by just changing the imports without manually update jhe DI. Even though it required a bit of setup and ease in time it has been a huge time saver during the development periode.

### RoomDB
By using RoomDB to have persistent storage we have been able to easily store the users inputs and improve responscity to the user. The database acts as both a user input storage and cache for the GRIB files which takes some time to fetch. It has made it easy to store both the conditions for launching rockets along with allowing us to have multiple launch locations at the same time.

### KotlinX DateTime
We opted to use this library to make the handling of times much easier, it has a lot of nice to haves and is well documented when working with dates and times. Which otherwise would have caused much headache.

## 3. Android Version Compatibility

Skybound targets Android API 35 (Android 15) and has a minimum SDK version of 27 (Android 8.1 Oreo).

**Rationale for these choices:**
- **Target SDK 35**: By targeting the latest Android version, we ensure the app takes advantage of the newest platform features, security improvements, and optimizations.
- **Minimum SDK 27**: This choice provides a balance between using modern Android features while still covering approximately 95% of active Android devices. Features introduced in Android 8.1+ are essential for the app's functionality and performance.

## 4. Object-oriented principles
To keep the project as clean, maintainable and extendable as possible we have prioritized using bests practices and essential OOP principles, focusing on using low coupling and high cohesion to achieve easy to understand code and data flow, while also making the code testable. By following the MVVM design pattern we could follow these principals easily and without much additional thought.

### 4.1 Low Coupling

Coupling is how connected and dependent different parts of the code are of each other. By having prioritizing low coupling we have strived to have each class as independent of others as possible, and with the emphasis on dependency injection in the MVVM design pattern we have been able to have the different parts "talk" to each other more easily and change the individual parts without having to make large modification to the code. 

The clear separation of concern achieved by using MVVM have also helped in lowering the coupling, which have made our development easier, and making maintainability in the future more accessible.

### 4.2 High Cohesion

We have during the development of the application kept especially in mind the use of high cohesion by making sure each function of the app has one, and only one responsibility. An example of this is that in the LocationForecastRepository the grouping of launch windows is handled by a separate function and not baked into the main function that gets the launch windows. This practice has made it easier for us to read and fix bugs in the code by clearly knowing what is happening where.

## 5. Extending the Application and maintaining the codebase

This application has been designed with future maintenance and extension in mind. The codebase follows a clear organization based on the MVVM architecture, which makes it straightforward to understand and modify. When working with this application, developers should maintain the established separation between data and UI layers.

The data layer contains all business logic and is structured into datasources (for external API connections and local storage), repositories (for transforming raw data into application-specific models), and the models themselves. Each repository focuses on a specific domain area of the application, making it clear where modifications should be made when extending functionality. When adding new features that require data from external sources, first implement the appropriate datasource, then connect it to a new or existing repository.

In the UI layer, each screen has its own package with a view component (Composable functions) and a ViewModel. The ViewModel serves as the bridge between UI and data layers, exposing state for the view to consume and processing UI events. When adding a new screen, create a new package in the ui directory with these components and update the navigation graph to include your screen.

Dependency injection with Hilt is used throughout the application to maintain loose coupling between components. When adding new classes that need dependencies, annotate them with the appropriate Hilt annotations (@Inject, @HiltViewModel, etc.) and define any necessary modules for complex dependencies. This approach allows for easier testing and component substitution.

For maintenance tasks, be aware that the application uses RoomDB for local storage. Database schema changes require proper migration strategies to prevent data loss. API-related changes should be isolated to the appropriate datasource implementations. The UI is built with Jetpack Compose and Material 3, so interface changes should follow these design systems for consistency.

Testing is an integral part of maintaining the application. ViewModels and Repositories have been designed to be easily testable through dependency injection. When making changes, ensure you update or add tests accordingly. Unit tests should focus on ViewModels and Repositories with mocked dependencies, while UI tests can verify the correct behavior of screens and user interactions.

By respecting the existing architecture and following these guidelines, you'll be able to maintain and extend the application in a way that preserves its quality and reliability. The unidirectional data flow pattern makes debugging easier as state changes are predictable and traceable from UI events through the system. Remember that high cohesion and low coupling are key principles that should guide any modifications to maintain the codebase's health over time.
