MAZE QUEST - ORGANIZED EDITION
==============================

Maze Quest is a Java Swing maze adventure with one consolidated Item Shop.
The game uses one fixed mouse character throughout the game. No character
collection or character purchase system is included.

MAIN MENU
---------
1. PLAY: Choose Normal or Challenge, then select a stage from the visual 12-level map.
2. CHANGE WORLD: Select an unlocked world or spend coins to unlock another.
3. ITEM SHOP: One place to buy hint tokens, extra-move packs, and undo tokens.
4. HOW TO PLAY: Read the controls, rewards, and maze rules.
5. PLAYER SUMMARY: View coin balance, victories, and available hint tokens.

GAMEPLAY
--------
- Twelve maze sizes (11x11 through 33x33) with randomly generated layouts.
- Visual 12-level map with individual themed thumbnails and stage names for each world.
- Level 1 starts unlocked; later levels unlock after the previous level is completed.
- Completed stages show a green check and best star rating; locked stages show a lock.
- Level progress is read from the existing local maze-records.properties file.
- Normal mode provides an extra-move allowance and three free hints.
- Challenge mode uses the shortest-path move allowance and disables hints.
- Move with the arrow keys or W/A/S/D.
- P pauses/resumes; R opens the new-maze confirmation; H uses a hint; V shows
  the solution (practice/unrated); Escape asks to return to the main menu.
- Restart reuses the same maze. A new maze generates a fresh layout.
- Timer, move counter, progress bar, and optional movement trail.
- World-specific blocked hazards and collectible treasure cells.
- Each collected treasure adds 5 coins after a rated victory.
- Normal victories award 10 coins; Challenge victories award 20 coins.
- Three hints are free per Normal maze. Extra hint tokens cost 15 coins.
- Move packs: +5 for 15 coins, +10 for 25 coins, +20 for 45 coins. Each
  purchased move becomes one individual use in the right-side game controls.
  Every click on Add 1 Move consumes one token and adds exactly one move.
- Undo packs: 1 for 10 coins, 3 for 25 coins, 5 for 40 coins. Each purchased
  undo becomes one individual use in the right-side game controls. Every click
  reverses exactly one previous valid move and restores the move count.
- Purchased Add 1 Move and Undo Last Move buttons appear only while their
  respective token balances are above zero, and show the remaining quantity.
  The buttons are not shown as use actions inside Item Shop.
- Purchased move and undo controls work in both Normal and Challenge modes;
  Challenge still disables hints and solution reveal.
- The gameplay side panel, Item Shop, and result popup are vertically scrollable. Dialogs can be closed with the window close button.
- Viewing the complete solution makes the run practice/unrated.
- Victory dialog shows celebration, star rating, moves, hints, and earned coins.

WORLDS
------
- Classic: free; arcade pillars and midnight palette.
- Forest: unlock for 40 coins; forest hazards and green palette.
- Ice: unlock for 80 coins; crystal hazards and icy palette.
- Volcano: unlock for 120 coins; lava-rock hazards and fiery palette.
- Unlocked worlds remain available in the local player profile.

PROJECT STRUCTURE
-----------------
- GameWindow.java: main Swing window, navigation, shop, and game flow.
- GameSession.java: one run's state, rules, hints, undo, and star rating.
- Maze.java: grid representation, movement validation, BFS path, hazards,
  and treasure collection.
- MazeGenerator.java: randomized maze generation.
- MazePanel.java: maze board rendering and player/treasure/hazard drawing.
- Player.java: player position and movement.
- UserStore.java: local player profile, coins, item tokens, and world unlocks.
- ScoreStore.java: best star records.
- Theme.java, WorldBackdrop.java, WorldMark.java: shared theme and world visuals.
- WorldSelectorDialog.java: dedicated world selection and unlock screen.
- CelebrationPanel.java, StarsPanel.java: victory presentation.
- Main.java: alternate launcher; GameWindow.java is the recommended GUI entry.

RUN IN VS CODE / TERMINAL
-------------------------
Open a terminal in the project folder and run:

    javac -encoding UTF-8 src/*.java
    java -cp src GameWindow

DATA FILES
----------
The game creates maze-users.properties and maze-records.properties in its
working directory. Keep these files to preserve local player coins, tokens,
world unlocks, and score records. Data is stored locally, not synced between
computers. Any old character-related profile values are ignored by the game.

VALIDATION
----------
- All Java source files compile with the installed JDK.
- Automated maze-generation and gameplay regression suite passed.
- GUI startup smoke test: window launched successfully in a virtual display.

RUN REGRESSION TESTS
--------------------
From the project folder:

    javac -encoding UTF-8 src/*.java TestMazeQuest.java
    java -cp src;. TestMazeQuest

See FEATURE_CHECK_REPORT.txt for the fixes and validation performed.

LEVEL MAP / PROGRESSION
----------------------
- Starting either Normal or Challenge opens a visual 12-level selection map.
- Every level has its own illustrated thumbnail, title, and stage identity.
- The selected stage also changes the in-game board palette and terrain details; the map is not just a cosmetic label.
- Maze size increases from 11x11 to 33x33 across the 12 stages. Later stages have fewer alternate passages and more off-route world hazards, while the guaranteed route stays clear.
- Level 1 is available from the beginning. The next level unlocks after the
  previous level has a saved star result in either mode.
- Completed cards show a green completion mark and the best star rating.
- The next playable card is highlighted; future stages show a lock overlay.
- Progress uses the existing maze-records.properties file and survives restart.
- The same level map is used for both modes; the chosen mode is shown in its header.
