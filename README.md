# TEAM 13 - Skybound (Project Ignis)

## Team Members
- Maria Malmstedt Andersen
- Markus Thomas Anglero
- Christopher Frølich-Braathen
- Christoffer Istamboulian Hennie
- Halvard Nese
- Julie Nordland

---

## Documentation
The project is thoroughly documented, with all important classes, functions, and methods explained using consistent docstrings. These docstrings describe each function's purpose, parameters, and return values for easy understanding.

- **ARCHITECTURE.md**  
  Describes the overall structure of the project, including components, their interactions, and technologies used (programming languages, frameworks, libraries). Also includes guidelines for maintenance and future extension.

- **MODELING.md**  
  Contains diagrams (class, sequence, etc.) that visualize the system's design, components, relationships, and data flow.

- **README.md**  
  Provides an overview of the project, build and run instructions, and a summary of key technologies.

---

## Getting Started

### How to Build and Run the Application

1. Clone the repository to your local machine.
2. Open the project in Android Studio.
3. Run the application on an emulator or physical device.  
   _Recommended: Emulator with API level 34 (used for development and testing)._
4. The application will start without requiring any API keys.

---

## Dependencies

- The project requires minimal user-side dependencies.
- By default, only internet access is needed.
- If you wish to use the contacts section, you may grant permission to dial phone numbers provided by the user.

---

## Libraries

Descriptions of libraries used in the project that are not part of the standard Android compendium:

### NetCDF-Java

- Used to read GRIB files (large binary weather data files) fetched from MET.
- We found it to be the only library capable of reading these files.
- [NetCDF-Java Documentation](https://www.unidata.ucar.edu/software/netcdf-java/)

### RoomDB

- An abstraction layer over SQLite provided by Android Jetpack.
- Simplifies database access while leveraging SQLite's full power.
- Used to persist user settings, favorite locations, cached weather data, and other relevant information for data consistency and offline access.
- [RoomDB Documentation](https://developer.android.com/training/data-storage/room)

### Kotlinx Datetime

- A multiplatform date and time library for Kotlin.
- Provides a modern API for date/time manipulation, parsing, and formatting.
- Used for parsing timestamps from weather data, managing time zones, and displaying user-friendly date/time information in the UI.
- [Kotlinx Datetime Documentation](https://github.com/Kotlin/kotlinx-datetime)
