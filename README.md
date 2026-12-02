# SceneIt 🎬

SceneIt is a personal desktop application for tracking media, specifically movies & TV shows you've watched, or want to watch! Watched entries include a rating from 1 to 5 and can have one optional favorite-scene called a SceneIt. Each SceneIt has a description where you can write your thoughts on your favorite scene. General notes are stored separately from SceneIt descriptions - a Watched entry can have the general overall review notes, and its notes for the SceneIt.

Built by team **GitHappens** for **UTSA CS 3443** during Fall 2026

## Contributors 👤

* Alex Torres
* Lina Nguyen
* Isabel Rosel
* Cameron Pumphrey

## Technologies 🤖

* Java
* JavaFX
* FXML
* CSS
* Maven
* Apache Commons CSV

## UML diagram

[View the SceneIt UML diagram](uml_diagram/SceneIt_UML.pdf)



## Features ⭐

* Organize movies and TV seasons into Want to Watch and Watched lists
* Add, edit, and delete media entries
* Double-click an entry to view its details
* Record ratings, general review notes, and an optional favorite scene called a SceneIt
* Browse all entries with a favorite scene in the SceneIt tab
* Sort entries by title, log date, or rating in ascending or descending order
* Automatically save changes to local CSV files and reload them when the app starts

**NOTES:**

* **TV seasons** are stored as **separate** entries. For example, two separate entries may exist with the titles: "Stranger Things Season 1" and "Stranger Things Season 2"
* Rating sorting is unavailable on **Want to Watch** because those entries have no rating

## Requirements ✅

* **JDK 21** selected as the Project SDK and the application’s run JRE
* **IntelliJ IDEA** for the setup instructions below
* **Internet access** for the initial Maven dependency download; the app works offline afterward
* The included **data folder**, containing `media.csv` and `scenes.csv`, kept in the project root
* **Git** if cloning the repository; alternatively, download and extract the ZIP from GitHub

## Getting started in IntelliJ IDEA

1. Clone the repository in your terminal

   ```bash
   git clone https://github.com/UTSA-CS-3443/SceneIt.git
   ```
2. Open the cloned `SceneIt` folder in IntelliJ IDEA and allow Maven dependencies to load
3. Make sure JDK 21 is selected under **File > Project Structure > Project SDK**
4. Open `SceneitApplication.java` and run it

Keep the included `data` folder in the project root. If the application cannot find the CSV files, set the run configuration's **Working directory** to the project root folder "SceneIt" - the folder containing `pom.xml` and `data`

## Required data files

Keep the data folder in the project root with both included files.

* `data/media.csv` stores media entries, with the format: (ID, date, type, title, release year, genre, watch status, rating, notes)
* `data/scenes.csv` stores SceneIt descriptions linked to their owning media IDs, with the format: (mediaId, description)

Keep the headers intact. Dates in the CSV use `YYYY-MM-DD`. The application loads these files at startup and writes changes after add, edit, and delete actions

## Using the application

1. Click "Continue" on the welcome screen to proceed to the main screen - "Watched" list will open by default
2. Use the three tabs to choose which entry list to display
3. Use "Add new entry" from Watched or Want to Watch to create an entry
4. Double-click an item from the list to view its details, or use its three-dot menu to either edit or delete the entry
5. Use "Sort by" to rearrange the current list based on your preferred sorting view

*NOTE*: **Deleting a SceneIt** removes the favorite scene and keeps the Watched media entry. **Deleting a Watched entry** also deletes its associated SceneIt, if one exists.

## Known issues

* No known issues were found during our testing
* Startup requires the included `data` folder, valid CSV files, and the correct working directory, as described in the setup instructions

