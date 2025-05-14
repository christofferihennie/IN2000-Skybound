# Diagrams and Models for Skybound App

### Activity Diagram: Configure Launch Criteria

#### Why an Activity Diagram?

Configuring the safety launch criteria is an important part of our user interaction. Here the user
has
to make multiple choices and configurations. An Activity diagram is perfect for modeling this
feature
because it maps the choices and overall flow in an easy to understand way.

#### Whats Included in the Diagram?

Scope: The user flow of the "Configure Launch Criteria" feature, showing choices and how this
affects the end outcome.

Goal: The goal with this diagram is to simplify this feature so its easier to understand.

```mermaid
flowchart TD
    Start([Start]) --> OpenSettings[Open Settings Screen]
    OpenSettings-->ChangeLaunchWindow{Change Launch Window Time Range?}
    ChangeLaunchWindow --> |Yes|UpdateLaunchWindow[Update Launch Window]
    ChangeLaunchWindow --> |No|KeepLaunchWindow[Keep Old Launch Window]
    UpdateLaunchWindow--> OpenWeatherConditions
  KeepLaunchWindow --> OpenWeatherConditions{Change Weather Conditions?}
    OpenWeatherConditions -->|Yes| OpenWeatherConditionsScreen[Open Weather Condition Screen]
    OpenWeatherConditions -->|No| FetchOldWeatherConditions[Use Old Weather Conditions]
    FetchOldWeatherConditions --> UseGPS{Use Saved Location?}

    OpenWeatherConditionsScreen --> AdjustSliders{Adjust Weather Sliders?}
    AdjustSliders -->|Yes| UpdateSortingLogic[Update Sorting Logic]
    AdjustSliders -->|No| UseSameSortingLogic[Do Not Update Sorting Logic]

    UpdateSortingLogic --> UseGPS
    UseSameSortingLogic --> UseGPS

    UseGPS -->|Yes| FetchGPS[Fetch Location Of Saved]
    UseGPS -->|No| PickCustom[Add Custom Location]
    PickCustom --> AddToLocation[Add to Location-database]
    FetchGPS --> ApplySettings[Apply Settings]
    PickCustom --> ApplySettings
    ApplySettings --> ComputeWindows[Recompute Launch Windows]
    ComputeWindows --> End([Done])
    AddToLocation --> LocationDao([LocationDatabase])
```

<br/>

### Use Case Diagram: Select a Launch Window in LaunchScreen and Change Settings

#### Why a Use Case Diagram?

The Launch Screen and Settings screen is where user perform two off the apps core tasks, finding
launch windows to
favorite and setting the parameters that will decide whether or not a launch window is considered
safe or not.
A use case Diagram visually abstracts these two features to a simpler representation. Easier
understood by
others.

#### Whats Included in the Diagram?

* Use case 1: The choices the user has in the launch screen, when browsing launch windows
* Use case 2: The choices the user has in the settings screen
* Actors: User of Skybound app, MET-API
* Goal is to visually represent the choices a user has within the two uses cases

![](ModelDiagrams/UseCaseLaunchScreen.png)

### Textual description of Use Case Diagram: Browse Launches and Change Settings

##### Use Case 1: Browse Launches

Actors:

* User
* MET-API

Preconditions:

* The user is on the Launch Screen.
* The system has successfully fetched and displayed the list of launch windows, each in a color box
  based of safety.

Post conditions:

* The launch-window list is resorted if the user changed the color filter or sort order.
* Any selected window is saved as a favorite and sent to home screen.
* Detailed weather data is shown for if the user chose to click a launch window card

Main Flow

1. Change Safety Color (optional)

* User selects a color from the switcher (e.g. “Green”).
* System updates the launch-window list to show only windows from the selected color.

2. View Launch Details (optional)

* User taps a launch window card.
* System navigates to the Detailed Forecast Screen and displays the selected window’s weather.

3. Sort Launches By Criteria (optional)

* User chooses a sort criteria (e.g. “Temperature”, “Date”) from the sort menu.
* System reorders the list accordingly.

4. Add Launch to Favorites(optional):

* User taps the “star” icon on a card.
* System saves the favorite in the database and highlights the star icon.

<br/>

##### Use Case 2: Change Settings

Actor:

* User

Preconditions:

* The user is on the Settings Screen.
* Current settings have been loaded.

Post conditions:

* New settings are registered in system and a new fetch is made to the weather API
* If the user changed their preferred location, the app includes Retrieve Weather Data for that new
  location.

Main Flow

1. Change Weather Conditions: User adjust thresholds and values for weather data
2. Change Location: User Changes location, by either switching to another saved location or creates
   a new one.
3. Change Height of Rocket: User sets in the height of the rocket

<br/>

### Sequence Diagram: Display Ground Weather data in DetailedForecastScreen

#### Why a Sequence Diagram?

Throughout our app we have focused on using the MVVM pattern. A sequence diagram is a great way to
display how we use this pattern
as well as show the different steps the data must take from our initial API call to displaying the
formatted data on screen.

#### Whats Included in the Diagram?

* Scope: The necessary steps to display ground weather data in Detailed Forecast Screen
* System components (UI, ViewModel, Repository, DataSource, MET-API)
* Methods and alternative flows
* The goal is to clarify our apps architecture for how we retrieve data from the MET-API visually

```mermaid
sequenceDiagram
    participant UI      as DetailedForecastScreen
    participant VM      as ViewModel
    participant Repo    as locationForecastRepository
    participant DataSrc as LocationForecastDataSource
    participant API     as MET-API

    UI->>VM: onNavigationToScreen(time)
    VM->>Repo: getDetailedFourHourForecast(time)

    Repo->>DataSrc: fetchNowForecast(time, lat, lon)
    DataSrc->>API: GET /forecast?time=…&lat=…&lon=…
    alt API success
        API-->>DataSrc: Weather Forecast Data 
        DataSrc-->>Repo: Weather Forecast Data
    else API error
        API-->>DataSrc: error/timeout
        DataSrc-->>Repo: throw Error
    end

    alt repo success
        Repo-->>VM: Weather Forecast Data
    else repo error
        Repo-->>VM: throw Error
    end

    alt data available
        VM-->>UI: viewModel Io state updates with Weather data
    else error occurred
        VM-->>UI: showError("Unable to load forecast")
    end
```

#### Textual description of Sequence Diagram: Display Ground Weather data in DetailedForecastScreen

Actors:
System components (UI, ViewModel, Repository, DataSource, MET-API)

Preconditions:
The user has navigated to the detail screen with a valid time parameter.

Post condition:
The screen shows either the forecast or an error message.

Main Flow:

1. User opens the Detailed Forecast screen (onNavigationToScreen(time)).
2. ViewModel calls getDetailedFourHourForecast(time) on the locationForecastRepository.
3. Repository calls fetchNowForecast(time, lat, lon) on the LocationForecastDataSource.
4. DataSource sends an HTTP request to the MET-API
5. MET-API returns the weather data.
6. DataSource parses the data into a LocationForecastResponse and returns it to the Repository.
7. Repository maps LocationForecastResponse to a LaunchWindowForecast data class and returns it to
   the ViewModel.
8. ViewModel updates its UI state:
9. DetailedScreen observes the state change and displays the detailed four hour forecast.

<br/>

### Class Diagram: Display Ground Weather data in DetailedForecastScreen

#### Why a Class Diagram?

This diagram is for the same feature above, and its purpose is to reflect the the sequence diagram.
Simplifying the feature even more.

#### Whats Included in the Class Diagram?

Scope: The files and interactions between them to display ground weather data in Detailed Forecast
Screen

```mermaid
classDiagram

    class MET-API {
        +String fetchForecastJson(time: Instant, double lat, double lon)
    }

    class LocationForecastResponse {
        + geometry: _LocationForecastGeometry
        +properties: _LocationForecastProperties
    }

    class LocationForecastDataSource {
        +LocationForecastResponse fetchNowForecast(Instant time, double lat, double lon)
    }
    LocationForecastDataSource -- MET-API
    LocationForecastDataSource .. LocationForecastResponse

    class locationForecastRepository {
        +LaunchWindowForecastDetails getDetailedFourHourForecast(Instant time)
    }
    locationForecastRepository -- LocationForecastDataSource
    locationForecastRepository .. LaunchWindowForecastDetails

    class LaunchWindowForecastDetails {
        +Instant fromTime
        +Instant toTime
        +Int Temperature
        +Double precipitationAmount
        + int windStrength
        + ......
    }

    class DetailedForecastScreenViewModel {
        +LiveData<UiState> uiState
        +void getDetailedFourHourForecast(Instant time)
    }
    DetailedForecastScreenViewModel -- locationForecastRepository
    DetailedForecastScreenViewModel .. LaunchWindowForecastDetails
    

    class DetailedForecastScreen {
        +void onNavigationToScreen(Instant time)
    }
    DetailedForecastScreen -- DetailedForecastScreenViewModel
```

<br/>

### Activity Diagram: Manage & Monitor Favorite Launch Windows in HomeScreen

#### Why an Activity Diagram?

The home screens is filled with a lot of important decisions a user can take. An Activity
diagram is great for displaying user flows in a organized and easy to understand visualization.

#### Whats Included in the Activity Diagram?

Scope: The “Manage & Monitor Favorite Launch Windows in HomeScreen” user flow
feature.

The goal with this diagram is to map out all the choices and illustrate how a user flow works within
the home screen.

```mermaid
flowchart TD
    Start([Start])--> OpenHome[Open Home Screen]
    OpenHome--> CheckChanges{Favorites Changed Safety Color?}
    CheckChanges-->|Yes|ShowWarning[Highlight Changed Windows]
    
    CheckChanges --> |No| NavigateToDetails
    ShowWarning --> RemoveNotificationMarker?{Remove Notification marker?}
    RemoveNotificationMarker? -->|Yes|RemoveHighlight[Remove Highlight for window]
    RemoveNotificationMarker? --> |No| NavigateToDetails
    RemoveHighlight -->NavigateToDetails{Click on a favorite?}
    NavigateToDetails --->|Yes|ViewDetails[Navigate to Detailed Screen for favorite]
    NavigateToDetails --> |No|RemoveFavorite?{Remove Favorite?}
    ViewDetails --> RemoveFavorite?

    RemoveFavorite?-->|Yes| RemoveFav[Remove from Favorites and Home Screen]
    RemoveFavorite?-->|No| End
    RemoveFav --> End
```

<br/>

### Sequence Diagram: Displaying Air Weather Data in DetailedScreen

#### Why a Sequence Diagram?

Displaying Air weather data is a complicated process with many intertwining files, methods and
classes. A Sequence Diagram lays out all these steps, showing which files talk to which. Making
the
overall process easier to understand.

#### Whats included in the Sequence Diagram?

* Scope: How Air Weather data is retrieved from the MET-API all the way to the user
* The goal of this diagram is to highlight each interaction and alternative routes, the data takes
  along this process

```mermaid
sequenceDiagram
  participant User
  participant UI  as DetailedForecastScreen
  participant VM  as DetailedScreenViewModel
  participant Repo as IsobaricGribForecastRepository
  participant ReadGrib as readIsobaricGribData
  participant GC as GribCache
  participant DS  as IsobaricGribDataSource
  participant API as MET-API
  participant GC as GribDataCacheRepository
  

    User->>UI: User clicks a weather Card
    UI->>VM: onNavigateToDetailedScreen(time)
    VM->>Repo: fetchOverlappingIsobaricGribFiles(time, lat, lon)
    Repo->>DS: fetchAvailableGribFiles()
    DS->>API: GET /grib/available
    API-->>DS: ListAvailableGribFileResponse
    DS-->>Repo: ListAvailableGribFileResponse
    alt Grib file exists in cache
    Repo->>GC: fetchGribFileData(chosenFile)
    GC-->>Repo: GRIB file
    else No Grib file in cache
    Repo->>DS: fetchGribFileData(chosenFile)
    
    
    DS->>API: GET fileUrl
    API-->>DS: GRIB file 
    DS-->>Repo: GRIB file
    end
    Repo->>ReadGrib: ReadGribFile(GRIB file, lat, lon)
    ReadGrib -->> Repo: List<MeteorologyData>
    Repo-->>VM: Air Weather data
    VM-->>UI: Update UiState to contain Grib Air data



```