# Movie Catalog App - Android Final Project

## Project Overview
**Movie Catalog** is a modern Android application built following standard Android development guidelines and Best Practices. The application allows users to browse a dynamic catalog of movies, search and filter records, view detailed information, add new movies, update existing entries, and delete items with interactive gestures.

---

## Key Features & Functional Requirements

### 1. Dynamic UI & Views (ConstraintLayout & RecyclerView)
* **Flexible Layouts:** Designed using `ConstraintLayout` and `CardView` for modern visual aesthetics.
* **RecyclerView & Adapter:** Implemented with `ListAdapter` and `DiffUtil` for smooth list rendering.
* **Linear / Grid Layout Switcher:** Users can toggle between **Linear (List)** and **Grid (2-column)** layouts via a toolbar button.
* **SharedPreferences Persistence:** The user's layout preference (Linear vs. Grid) is saved in `SharedPreferences` and restored automatically upon app restart.
* **Custom UI Components:** Custom gradient button (`bg_custom_button.xml`), styled rating badges, category chips, and rounded search input bars.

### 2. Activities & Navigation
* **`MainActivity`:** Displays the movie catalog with dynamic search/filter, layout toggle button, swipe-to-delete, and FloatingActionButton to add movies.
* **`DetailsActivity`:** Shows full details for the selected movie (Poster, Title, Rating, Genre, Director, Year, Synopsis). Contains explicit & implicit intent triggers.
* **`AddEditActivity`:** Form activity for adding a new movie or editing an existing movie.
* **Explicit Intents:** Used to pass `EXTRA_MOVIE_ID` between `MainActivity`, `DetailsActivity`, and `AddEditActivity`.
* **Implicit Intents:**
  1. `Intent.ACTION_VIEW`: Opens the movie trailer URL in an external web browser.
  2. `Intent.ACTION_SEND`: Shares movie info (Title, Rating, Synopsis) via system share dialog.

### 3. Room Database & Modern Architecture
* **Room Entity (`Movie.java`):** `@Entity(tableName = "movies")` containing 8 fields: `id`, `title`, `category`, `description`, `rating`, `year`, `director`, `imageUri`, `webUrl`.
* **Room DAO (`MovieDao.java`):** `@Dao` defining `@Insert`, `@Update`, `@Delete`, `getAllMovies()`, `searchMovies()`, and `getMovieById()`.
* **Room Database (`MovieDatabase.java`):** Thread-safe Room database singleton pre-populated with sample movies on first run.
* **Repository (`MovieRepository.java`):** Abstraction layer executing background database operations using `ExecutorService`.
* **ViewModel (`MovieViewModel.java`):** Manages UI data using `AndroidViewModel` and exposes `LiveData<List<Movie>>`.
* **LiveData Observation:** UI components observe LiveData, ensuring instant updates whenever database records change.

### 4. Extra Credit / Advanced Features
* **Swipe-to-Delete:** `ItemTouchHelper` attached to RecyclerView allowing users to swipe items to delete them instantly from Room database with Toast confirmation.
* **Real-time Search & Filter:** Dynamic filter in `MainActivity` filtering movies by Title or Genre instantly as the user types.

---

## Project Structure
```text
com.example.mob1_finalproject_v1/
├── Movie.java             # Room Entity
├── MovieDao.java          # Room Data Access Object
├── MovieDatabase.java     # Room Database Singleton
├── MovieRepository.java   # Data Repository
├── MovieViewModel.java    # ViewModel exposing LiveData
├── MovieAdapter.java      # RecyclerView Adapter (Linear & Grid support)
├── MainActivity.java      # Catalog main screen (List/Grid & Search)
├── DetailsActivity.java   # Movie Details screen (Intents & Actions)
└── AddEditActivity.java   # Form for Insert and Update operations
```

---

## Setup & Build Instructions

1. **Open in Android Studio:**
   * Open Android Studio and choose `File > Open`, then select this project folder (`MOB1FinalProjectV1`).

2. **Build Project:**
   * Run Gradle sync and build the application via `Build > Make Project` or using Gradle:
     ```bash
     ./gradlew assembleDebug
     ```

3. **Run on Device / Emulator:**
   * Select your target emulator or connected physical Android device (API 24+) and click **Run (Shift+F10)**.

4. **APK Location:**
   * After building, the generated APK will be located at:
     `app/build/outputs/apk/debug/app-debug.apk`

---

## Video Presentation Guide (8–10 Minutes Script)

1. **Introduction (1 Min):**
   * Introduce yourself, the project title (**Movie Catalog App**), and state the target platform and requirements fulfilled.

2. **UI & Layout Demonstration (2 Mins):**
   * Demonstrate `MainActivity` with RecyclerView.
   * Toggle between **Linear View** and **Grid View** using the toolbar button. Show that the app remembers your choice when closed and reopened (SharedPreferences).
   * Showcase search/filter functionality by typing movie titles or genres.

3. **CRUD Operations & Room Database (3 Mins):**
   * **Add Movie:** Click the FloatingActionButton `+`, fill in the form in `AddEditActivity`, click Save, and show the Toast message and new entry appearing in the list.
   * **Read Details:** Tap a movie to open `DetailsActivity`.
   * **Edit Movie:** Tap Edit, change fields (e.g., rating or synopsis), save, and show live updates.
   * **Delete Movie:** Show the confirmation dialog delete action in `DetailsActivity` or swipe-to-delete in `MainActivity`.

4. **Intents Demonstration (1 Min):**
   * **Explicit Intent:** Show passing movie ID from list -> details -> edit screens.
   * **Implicit Intent:** Tap "Watch Trailer" to launch the browser (`Intent.ACTION_VIEW`) and tap "Share Movie" (`Intent.ACTION_SEND`).

5. **Architecture Code Walkthrough (2 Mins):**
   * Briefly open and explain `Movie` (Entity), `MovieDao` (DAO), `MovieDatabase`, `MovieRepository`, `MovieViewModel`, and LiveData observation in `MainActivity`.
