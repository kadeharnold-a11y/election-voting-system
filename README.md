# election-voting-system
A Java-based Community Election Voting System for student government elections
# VoteWise Election System

A Java election demo with a Swing GUI and a separate console menu. The election data is kept in memory and is lost when the application closes.

## Requirements

- JDK 8 or later
- PowerShell opened in the project folder

## Run the GUI

The GUI entry point is `ElectionGUI`. In VS Code, open `ElectionGUI.java` and click **Run** above its `main` method.

Or compile and run from PowerShell:

```powershell
$sources = Get-ChildItem -Filter *.java | ForEach-Object { $_.FullName }
javac $sources
if ($LASTEXITCODE -eq 0) { java ElectionGUI }
```

### Admin setup

Use the temporary demo credentials:

- Admin ID: `admin`
- Password: `admin123`

After signing in:

1. Create an election by entering its title and position.
2. Open **Manage Election** to register candidates and voters.
3. Click **Open Voting**.

### Voter flow

1. Sign out of the admin account and choose **Voter Access**.
2. Log in with credentials created by the admin.
3. Choose a first preference. Second and third preferences are optional, but candidates cannot be repeated.
4. Click **Submit Vote**. Each voter may submit only once.

### Calculate and view results

After voting, sign out of voter access, log in as admin, and close voting. Open **Results**, select a counting method, and click **Calculate Results**.

- **First Past The Post** counts each ballot's first preference.
- **Ranked Choice** uses the ordered preferences to transfer votes.

The admin sees the vote-count table and winner. After voting is closed and the admin calculates results, voters can open **Results** to see only the published winner. A new accepted vote or candidate registration invalidates the published result, so the admin must calculate it again.

## Run the console menu

`Main` is a separate console application; it does not use the GUI's role-specific screens.

```powershell
$sources = Get-ChildItem -Filter *.java | ForEach-Object { $_.FullName }
javac $sources
if ($LASTEXITCODE -eq 0) { java Main }
```

## Demo limitations

- Election, voter, candidate, and ballot data is not saved between runs.
- The admin credentials are hard-coded and the role check is only a demo GUI gate. Do not use it to protect a real election.
