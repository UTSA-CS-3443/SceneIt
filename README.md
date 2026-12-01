# SceneIt

SceneIt is a personal desktop application for tracking movies & TV shows you've watched, or want to watch! Watched entries include a rating from 1 to 5 and can have one optional favorite-scene called a Sceneit. Each Sceneit has a description where you can write your thoughts on your favorite scene. General notes are stored separately from Sceneit descriptions - a Watched entry can have the general overall review notes, and its notes for the Sceneit.

Built by team **GitHappens** for **UTSA CS 3443**.

## Technologies

* Java
* JavaFX
* FXML
* CSS
* Maven
* Apache Commons CSV

## Contributors

* Alex Torres
* Lina Nguyen
* Isabel Rosel
* Cameron Pumphrey

## Features

* Browse Want to Watch, Watched, and SceneIt lists
* Add movies and TV-show entries, edit entries, and delete entries
* Double-click an entry from the list to view its details
* Record media type, log date, status, media title, genre, release year, rating, notes, and optional Sceneit description
* Several "sort by" features: title (A-Z), title (Z-A), date (newest/oldest), rating (highest/lowest)
* Save changes automatically to local CSV files

**TV seasons** are stored as separate entries. For example, use "Stranger Things Season 1" as the title.

Rating sorting is unavailable on **Want to Watch** because those entries have no rating.

## Requirements

* JDK 21 is recommended. Both the project SDK and Maven runner should use JDK 21
* Git to clone the repository
* Internet access for the first build to download Maven and dependencies; once those dependencies are cached, the application works offline

The Maven wrapper is included, so a separate Maven installation or JavaFX SDK download is unnecessary.

## Getting started in IntelliJ IDEA

1. Clone the repository in your terminal

   ```bash
   git clone https://github.com/UTSA-CS-3443/SceneIt.git
   ```
2. Open the cloned `SceneIt` folder in IntelliJ IDEA and allow Maven dependencies to load
3. Select JDK 21 under **File > Project Structure > Project SDK**
4. Open `SceneitApplication.java` and click the green Run button beside the class

Keep the included `data` folder in the project root. If the application cannot find the CSV files, set the run configuration's **Working directory** to the project root, the folder containing `pom.xml` and `data`.

## Required data files

Keep the data folder in the project root with both included files.

* `data/media.csv` stores media entries, with the format: (ID, date, type, title, release year, genre, watch status, rating, notes)
* `data/scenes.csv` stores Sceneit descriptions linked to their owning media IDs, with the format: (mediaId, description)

Keep the headers intact. Dates in the CSV use `YYYY-MM-DD`. The application loads these files at startup and writes changes after add, edit, and delete actions.

## Using the application

1. Click "Continue" on the welcome screen to proceed to the main screen - "Watched" list will open by default
2. Use the three tabs to choose which entry list to display
3. Use "Add new entry" from Watched or Want to Watch to create an entry
4. Double-click an item from the list to view its details, or use its three-dot menu to edit or delete it
5. Use "Sort by" to rearrange the current list based on your preferred sorting view

**Deleting a SceneIt** removes the favorite scene and keeps the Watched media entry. **Deleting a Watched entry** also deletes its associated SceneIt, if one exists.

## Known issues

* FXML files declare JavaFX API version 26 while the project uses JavaFX 21.0.6. This produces a console warning. The previously tested workflows loaded successfully on Windows
* The application expects the data folder and valid CSV files to exist. Missing files, malformed records, or an incorrect working directory can prevent startup
* When switching from a rating-sorted tab to Want to Watch, rating sorting is skipped. Choose a title or date sort to set a defined order for that list
* Saving updates two CSV files separately. An interrupted or failed write can leave the files inconsistent. Keep a backup of important data

