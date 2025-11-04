package adapter;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;

public class GitHubEventAdapter {
    private static final String RESET = "\u001B[0m";
    private static final String BLUE = "\u001B[34m";
    public static final String RED = "\u001B[31m";
    private static final String YELLOW = "\u001B[33m";
    private static final String GREEN = "\u001B[32m";
    private static final String BOLD = "\u001B[1m";
    private static final String CYAN = "\u001B[36m";

    public String adapt(JsonArray body) {
        StringBuilder stringBuilder = new StringBuilder("");

        for (JsonElement element : body) {
            JsonObject event = element.getAsJsonObject();
            String type = event.get("type").getAsString();
            String repoName = BOLD + event.get("repo").getAsJsonObject().get("name").getAsString() + RESET + "\t";
            String createdAt = event.get("created_at").getAsString();
            LocalDateTime date = LocalDateTime.parse(createdAt.substring(0, createdAt.length() - 1));
            long days = Duration.between(date, LocalDateTime.now()).toDays();


            boolean hasPayload = event.has("payload");
            String activity = "";

            switch (type) {
                case "PushEvent":
                    if (hasPayload) {
                        JsonObject payload = event.get("payload").getAsJsonObject();

                        if (payload.has("commits")) {
                            int countCommits = event.get("payload").getAsJsonObject().get("commits").getAsJsonArray().size();
                            activity =  "\n" + BLUE + "- Pushed " + RESET + countCommits + " commits to " + repoName
                                    + "(" + days + " days ago)";
                        } else {
                            activity =  "\n" + BLUE + "- Pushed " + RESET + " a commit to " + repoName
                                    + "(" + days + " days ago)";
                        }
                    } else {
                        activity = "\n" + BLUE + "- Pushed " + RESET + "a commit to " + repoName  + "(" + days + " days ago)";
                    }
                    break;

                case "IssuesEvent":
                    if (hasPayload) {
                        activity = event.get("payload").getAsJsonObject().get("action").equals("opened") ?
                                "\n" + GREEN + "- Opened " + RESET + "a new issue in " + repoName  + "(" + days + " days ago)"
                                : "\n" + RED + "- Closed " + RESET + "an issue in " + repoName  + "(" + days + " days ago)";
                    } else {
                        activity = "\n- Updated an issue in " + repoName  + "(" + days + " days ago)";
                    }
                    break;


                case "PullRequestEvent":
                    if (hasPayload) {
                        if (event.get("payload").getAsJsonObject().has("merged")) {
                            activity = event.get("payload").getAsJsonObject().get("merged").equals(true) ?
                                    "\n" + GREEN + "- Opened " + RESET + "a pull request in " + RESET + repoName
                                            + "(" + days + " days ago)"
                                    : "\n" + RED + "- Merged " + RESET + "a pull request in " + RESET + repoName
                                        + "(" + days + " days ago)";
                        }
                    } else {
                        activity = "\n- Updated a pull request in " + repoName  + "(" + days + " days ago)";
                    }
                    break;


                case "WatchEvent":
                    activity = "\n" + YELLOW + "- Starred " + RESET + repoName + "\t"  + "(" + days + " days ago)";
                    break;

                case "ForkEvent":
                    activity = "\n" + CYAN + "- Forked " + RESET + repoName  + "(" + days + " days ago)";
                    break;
            }
            stringBuilder.append(activity);
        }

        return stringBuilder.toString();
    }


    public String addFilterEventType(String adaptedOutput, String eventType) {
        StringBuilder contentFiltered = new StringBuilder("");

        if (!eventType.equalsIgnoreCase("push") &&
                !eventType.equalsIgnoreCase("issue") &&
                !eventType.equalsIgnoreCase("pull") &&
                !eventType.equalsIgnoreCase("star") &&
                !eventType.equalsIgnoreCase("fork")) {
            return "Error: event type not found (push, issue, pull, star, fork)";
        }

        for (String line : adaptedOutput.split("\n")) {
            String lowerCaseLine = line.toLowerCase();

            if (eventType.equalsIgnoreCase("push") && lowerCaseLine.contains("pushed")) {
                contentFiltered.append(line).append("\n");

            } else if (eventType.equalsIgnoreCase("issue") && lowerCaseLine.contains("issue")) {
                contentFiltered.append(line).append("\n");

            } else if (eventType.equalsIgnoreCase("pull") && lowerCaseLine.contains("pull")) {
                contentFiltered.append(line).append("\n");

            } else if (eventType.equalsIgnoreCase("star") && lowerCaseLine.contains("starred")) {
                contentFiltered.append(line).append("\n");

            } else if (eventType.equalsIgnoreCase("fork") && lowerCaseLine.contains("forked")) {
                contentFiltered.append(line).append("\n");
            }
        }

        if (contentFiltered.isEmpty()) {
            contentFiltered.append("No " + eventType + " found in the recent user activity");
        }

        return contentFiltered.toString();
    }

}
