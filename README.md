# GitHub Activity CLI

A simple **command-line Java app** that fetches and displays a GitHub user's recent public activity — made entirely in **pure Java (no frameworks)**.

> Project inspired by [roadmap.sh — GitHub User Activity](https://roadmap.sh/projects/github-user-activity).

---

## Features

- Fetches recent public events for any GitHub user  
- Supports filtering by event type (`push`, `issue`, `pull`, `star`, `fork`)  
- Colored terminal output (ANSI colors)  
- Displays how many days ago each event happened  
- Built **without frameworks**, using:
  - `java.net.http.HttpClient` for API requests
  - `Gson` for JSON parsing

---

## Usage

### Run directly (from .jar)

```bash
java -jar github-activity-cli.jar <username>
```

![example](https://github.com/RubenAC1999/github-activity-cli/blob/main/assets/example.png)

### Filter by event type 
```bash
java -jar github-activity.jar <username> --type <event_type>
```

![example_type](https://github.com/RubenAC1999/github-activity-cli/blob/main/assets/type_example.png)


