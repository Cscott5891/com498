import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.regex.Pattern;

// DataStore - saves and loads players and match history as plain text.
public class DataStore {
    public static final String SEPARATOR = "|";
    private static final String SEPARATOR_REGEX = Pattern.quote(SEPARATOR);

    private DataStore() {
    }

    public static boolean savePlayers(String fileName, Player[] players, int count) {
        String temp = fileName + ".tmp";
        try (PrintWriter out = new PrintWriter(new FileWriter(temp))) {
            for (int i = 0; i < count; i++) {
                Player player = players[i];
                out.println(player.getName() + SEPARATOR
                        + player.getMatchesPlayed() + SEPARATOR
                        + player.getWins());
            }
            if (out.checkError()) return false;
        } catch (IOException e) {
            return false;
        }
        return replaceFile(temp, fileName);
    }

    public static int loadPlayers(String fileName, Player[] players) {
        File file = new File(fileName);
        if (!file.exists()) return 0;

        int count = 0;
        try (BufferedReader in = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = in.readLine()) != null && count < players.length) {
                String[] parts = line.split(SEPARATOR_REGEX, -1);
                if (parts.length != 3) continue;

                try {
                    String name = parts[0].trim();
                    int played = Integer.parseInt(parts[1].trim());
                    int wins = Integer.parseInt(parts[2].trim());
                    if (name.isEmpty() || nameAlreadyExists(players, count, name)
                            || played < 0 || wins < 0 || wins > played) {
                        continue;
                    }
                    players[count] = new Player(name, played, wins);
                    count++;
                } catch (IllegalArgumentException e) {
                    // Skip malformed player records.
                }
            }
        } catch (IOException e) {
            return count;
        }
        return count;
    }

    public static boolean saveMatches(String fileName, MatchResult[] matches, int count) {
        String temp = fileName + ".tmp";
        try (PrintWriter out = new PrintWriter(new FileWriter(temp))) {
            for (int i = 0; i < count; i++) {
                MatchResult match = matches[i];
                out.println(match.getPlayer1() + SEPARATOR
                        + match.getPlayer2() + SEPARATOR
                        + match.getScore1() + SEPARATOR
                        + match.getScore2() + SEPARATOR
                        + match.isSimulated());
            }
            if (out.checkError()) return false;
        } catch (IOException e) {
            return false;
        }
        return replaceFile(temp, fileName);
    }

    public static int loadMatches(String fileName, MatchResult[] matches) {
        File file = new File(fileName);
        if (!file.exists()) return 0;

        int count = 0;
        try (BufferedReader in = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = in.readLine()) != null && count < matches.length) {
                String[] parts = line.split(SEPARATOR_REGEX, -1);
                if (parts.length != 5) continue;

                try {
                    String player1 = parts[0].trim();
                    String player2 = parts[1].trim();
                    int score1 = Integer.parseInt(parts[2].trim());
                    int score2 = Integer.parseInt(parts[3].trim());
                    String flag = parts[4].trim();
                    if (player1.isEmpty() || player2.isEmpty()
                            || !(flag.equals("true") || flag.equals("false"))) {
                        continue;
                    }
                    matches[count] = new MatchResult(player1, player2, score1, score2,
                            flag.equals("true"));
                    count++;
                } catch (NumberFormatException e) {
                    // Skip malformed match records.
                }
            }
        } catch (IOException e) {
            return count;
        }
        return count;
    }

    private static boolean nameAlreadyExists(Player[] players, int count, String name) {
        for (int i = 0; i < count; i++) {
            if (players[i].getName().equalsIgnoreCase(name)) return true;
        }
        return false;
    }

    private static boolean replaceFile(String source, String target) {
        try {
            Files.move(new File(source).toPath(), new File(target).toPath(),
                    StandardCopyOption.REPLACE_EXISTING);
            return true;
        } catch (IOException e) {
            return false;
        }
    }
}
