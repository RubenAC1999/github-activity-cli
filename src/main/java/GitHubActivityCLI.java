import adapter.GitHubEventAdapter;
import com.google.gson.JsonArray;
import com.google.gson.JsonParser;
import connection.GitHubApiClient;

import java.io.IOException;

public class GitHubActivityCLI {
    private static final String RESET  = "\u001B[0m";
    private static final String BLUE = "\u001B[34m";
    private static final String BOLD = "\u001B[1m";

    public static void printHelp() {
        System.out.println(BOLD + BLUE + "GitHub Activity CLI" + RESET);
        System.out.println("---------------------------------------------");
        System.out.println("A simple CLI tool that fetches and displays a GitHub user's public activity.\n");

        System.out.println(BOLD + "Usage:" + RESET);
        System.out.println("  " + "gh-activity <username>" + "               Display user activity");
        System.out.println("  " + "gh-activity --help" +  "                  Show this help message\n");

        System.out.println(BOLD + "Options:" + RESET);
        System.out.println("  " + "--type <EventType>" + "    Filter by event type (push, issues, pull-request, star, fork");
        System.out.println("  " + "--repo <repoName>" + "     Show only events from a specific repository\n");

        System.out.println(BOLD + "Examples:" + RESET);
        System.out.println("  gh-activity kamranahmedse");
        System.out.println("  gh-activity torvalds --type PushEvent");
        System.out.println("  gh-activity tpope --repo tpope/vim-pathogen");
    }

    public static void main(String[] args) throws IOException, InterruptedException {
        GitHubApiClient client = new GitHubApiClient();
        GitHubEventAdapter adapter = new GitHubEventAdapter();
        String command = args[0];

        switch(command) {
            case "help" -> printHelp();
            default -> {
                if (args.length == 0) printHelp();

                String json = client.getResponse(args[0]).body();

                JsonArray jsonBody = JsonParser.parseString(json).getAsJsonArray();
                String contentAdapted = adapter.adapt(jsonBody);

                if (args.length == 3) {
                    if (args[1].equals("--type")) {
                        System.out.println(adapter.addFilterEventType(contentAdapted, args[2]));
                    }

                } else {
                    System.out.println(BOLD + args[0] + RESET + " last activity.");
                    System.out.println("-------------------------------------------------");
                    System.out.println(contentAdapted);
                }
            }
        }
    }
}
