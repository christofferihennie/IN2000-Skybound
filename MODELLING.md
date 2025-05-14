
# Diagrams and Models for skybound App


### Activity Diagram: Configure Launch Criteria

#### Why an Activity Diagram?
Configuring the safety launch criteria is an important part of our user interaction. Here the user has
to make multiple choices and configurations. An Activity diagram is perfect for modeling this feature
because it maps the choices and overall flow in an easy to understand way.

#### Whats Included in the Diagram?

This diagram scopes only the “Configure Launch Criteria” feature, showing the user journey from opening the settings screen through every decision until the user is finished. The goal with this diagram is
to simplify the feature to a visual representation understood by all.


```mermaid
flowchart TD
    Start([Start]) --> OpenSettings[Open Settings Screen]
    OpenSettings --> OpenWeatherConditions{Change Weather Conditions?}
    OpenWeatherConditions -->|Yes| OpenWeatherConditionsScreen[Open Weather Condition Screen]
    OpenWeatherConditions -->|No| FetchOldWeatherConditions[Use Old Weather Conditions]
    FetchOldWeatherConditions --> UseGPS{Use Saved Location?}

    OpenWeatherConditionsScreen --> AdjustSliders{Adjust Weather Sliders?}
    AdjustSliders -->|Yes| UpdateSortingLogic[Update Sorting Logic]
    AdjustSliders -->|No| UseSameSortingLogic[Do Not Update Sorting Logic]

%% Both branches now point back to the saved‐location decision
    UpdateSortingLogic --> UseGPS
    UseSameSortingLogic --> UseGPS

    UseGPS -->|Yes| FetchGPS[Fetch Location Of Saved]
    UseGPS -->|No| PickCustom[Add Custom Location]
    FetchGPS --> ApplySettings[Apply Settings]
    PickCustom --> ApplySettings
    ApplySettings --> ComputeWindows[Recompute Time Windows]
    ComputeWindows --> End([Done])
```

### Use Case Diagram: Select a Launch Window in LaunchScreen

#### Why a Use Case Diagram?

The Launch Screen is where user perform one of the apps core tasks, finding launch windows to
favorite.
A use case Diagram abstracts these features to a format easy to understand and comprehend.

#### Whats Included in the Diagram?
* Scope: The choices the user has in the launch screen, when looking for a launch window to favorite
* Actor: User of skybound app
* Use-Cases: 4 primary actions the user can take
* Goal is to visually represent the choices a user has when it comes to picking a launch window

```mermaid
flowchart LR
%% Actors
    User((User))

%% Use‐case boundary
    subgraph Skybound [Skybound App]
        direction TB
        SLW(Change Color List)
        VLD(View Launch Window Details)
        FAW(Favorite a Launch Window)
        CH(Change weather condtions in Settings)
    end
    
%% Associations
    User --> FAW
    User  --> SLW
    
    User --include--> VLD
    User --extend--> CH
   
```
#### Textual description of Use Case Diagram: User Choices In Launch Screen

Primary Actor:
* User

Preconditions:
* The user is on the Launch Screen.
* The system has successfully fetched and displayed the list of launch windows, each played in a color box based of safety.

Postconditions:
* The launch-window list is resorted if the user changed the color filter or sort order.
* Any selected window is saved as a favorite and sent to homescreen.
* Detailed weather data is shown for if the user chose to click a launch window card

Main Flow
1. Filter by Color
* User selects a color from the switcher (e.g. “Green”).
* System updates the launch-window list to show only windows from the selected color.
2. View Details
* User taps a launch window card.
* System navigates to the Detailed Forecast Screen and displays the selected window’s weather.
3. Sort by Value
* User chooses a sort critria (e.g. “Temperature”, “Date”) from the sort menu.
* System reorders the list accordingly.
4. Favorite a Window
* User taps the “star” icon on a card.
* System saves the favorite in the database and highlights the star icon.


### Sequence Diagram: Display Ground Weather data in DetailedForecastScreen

#### Why a Sequence Diagram?
Throughout our app we have focused on using the MVVM pattern. A sequence diagram is a great way to display how we use this pattern
as well as show the different steps the data must take from our initial API call to displaying the formatted data on screen.

#### Whats Included in the Diagram?
* Scope: The neccessary steps to display ground weather data in Detailed Forecast Screen
* System components (UI, ViewModel, Repository, DataSource, MET-API)
* Methods and alternative flows
* The goal is to display our apps architecture for how we retrieve data from out API, in a visually
  easy to understand format.

```mermaid
sequenceDiagram
    participant UI      as DetailedForecastScreen
    participant VM      as ViewModel
    participant Repo    as locationForecastRepository
    participant DataSrc as LocationForecastDataSource
    participant API     as MET-API

    UI->>VM: onNavigationToScreen(time)
    VM->>Repo: getDetailedFourHourForecast(time)

%% DataSource ↔ API
    Repo->>DataSrc: fetchNowForecast(time, lat, lon)
    DataSrc->>API: GET /forecast?time=…&lat=…&lon=…
    alt API success
        API-->>DataSrc: Weather Forecast Data 
        DataSrc-->>Repo: Weather Forecast Data
    else API error
        API-->>DataSrc: error/timeout
        DataSrc-->>Repo: throw Error
    end

%% Repository outcome
    alt repo success
        Repo-->>VM: Weather Forecast Data
    else repo error
        Repo-->>VM: throw Error
    end

%% ViewModel → UI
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

Postcondition:
The screen shows either the forecast or an error message.

Main Flow:
1. User opens the Detailed Forecast screen (onNavigationToScreen(time)).
2. ViewModel calls getDetailedFourHourForecast(time) on the locationForecastRepository.
3. Repository calls fetchNowForecast(time, lat, lon) on the LocationForecastDataSource.
4. DataSource sends an HTTP request to the MET-API
5. MET-API returns the weather data.
6. DataSource parses the data into a LocationForecastResponse and returns it to the Repository.
7. Repository maps LocationForecastResponse to a LaunchWindowForecast data class and returns it to the ViewModel.
8. ViewModel updates its UI state:
9. DetailedScreen observes the state change and displays the detailed four hour forecast.

### Class Diagram: Display Ground Weather data in DetailedForecastScreen

#### Why a Class Diagram?
This diagram is for the same feature above, and its purpose is to reflect the the sequence diagram. Simplyfying the feature even more.

#### Whats Included in the Class Diagram?
Scope: The files and interactions between them to display ground weather data in Detailed Forecast Screen

```mermaid
classDiagram
%% External API client
    class MET-APIClient {
        +String fetchForecastJson(time: Instant, double lat, double lon)
    }

%% Raw response from the API
    class LocationForecastResponse {
        + geometry: _LocationForecastGeometry
        +properties: _LocationForecastProperties
    }

%% DataSource layer
    class LocationForecastDataSource {
        +LocationForecastResponse fetchNowForecast(Instant time, double lat, double lon)
    }
    LocationForecastDataSource -- MET-APIClient
    LocationForecastDataSource .. LocationForecastResponse

%% Repository layer
    class locationForecastRepository {
        +LaunchWindowForecastDetails getDetailedFourHourForecast(Instant time)
    }
    locationForecastRepository -- LocationForecastDataSource
    locationForecastRepository .. LaunchWindowForecastDetails

%% Feature-specific domain model
    class LaunchWindowForecastDetails {
        +Instant fromTime
        +Instant toTime
        +Int Temperature
        +Double precipitationAmount
        + int windStrength
        + ......
    }

%% Presentation layer
    class DetailedForecastScreenViewModel {
        +LiveData<UiState> uiState
        +void getDetailedFourHourForecast(Instant time)
    }
    DetailedForecastScreenViewModel -- locationForecastRepository
    DetailedForecastScreenViewModel .. LaunchWindowForecastDetails
    

%% UI layer
    class DetailedForecastScreen {
        +void onNavigationToScreen(Instant time)
    }
    DetailedForecastScreen -- DetailedForecastScreenViewModel
```

## Need to fill in more info here later

### Activity Diagram: Manage & Monitor Favorite Launch Windows in HomeScreen
```mermaid
flowchart TD
    Start([Start])--> OpenHome[Open Home Screen]
    OpenHome--> CheckChanges{Favorites Changed Safety Color?}
    CheckChanges-->|Yes|ShowWarning[Highlight Changed Windows]
    
    CheckChanges --> |No| NavigateToDetails
    ShowWarning --> RemoveNotificationMarker?{Remove Notification marker?}
    RemoveNotificationMarker? -->|Yes|RemoveHiglight[Remove Highlight for window]
    RemoveNotificationMarker? --> |No| NavigateToDetails
    RemoveHiglight -->NavigateToDetails{Click on a favorit?}
    NavigateToDetails --->|Yes|ViewDetails[Navigate to Detailed Screen for favorite]
    NavigateToDetails --> |No|RemoveFavorite?{Remove Favorite?}
    ViewDetails --> RemoveFavorite?

    RemoveFavorite?-->|Yes| RemoveFav[Remove from Favorites and homescreen]
    RemoveFavorite?-->|No| End
    RemoveFav --> End
    

```