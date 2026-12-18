import java.io.BufferedReader;
import java.io.InputStreamReader;

public static void processCommand(String[] args) {
    if (args.length == 0) {
        throw new IllegalArgumentException("No commands provided.");
    }

    String command = args[0];

    if (!command.equals("read") && !command.equals("kill")) {
        throw new IllegalArgumentException("Invalid command.");
    }

    if (command.equals("read")) {
        ProcessBuilder builder = new ProcessBuilder("lsof", "-nP", "-iTCP", "-sTCP:LISTEN", "-r", "1");
        try {
            Process process = builder.start();

            try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
                String line;

                System.out.print("\033[2J\033[H");

                while ((line = reader.readLine()) != null) {
                    if (line.equals("=======")) {
                        System.out.print("\033[J");
                        System.out.print("\033[H");
                        System.out.flush();
                    } else {
                        System.out.print("\033[2K");
                        System.out.println(line);
                    }
                }
            }
            ;

        } catch (IOException e) {
            System.out.println(e.getLocalizedMessage());
        }
    }

    if (command.equals("kill")) {
        
        if (args[1] == null) {
            throw new IllegalArgumentException("PID not passed.");
        }

        String pid = args[1];

        ProcessBuilder builder = new ProcessBuilder("kill", pid);
        try {
            Process process = builder.start();

            try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
                String line;

                while ((line = reader.readLine()) != null) {
                    System.out.println(line);
                }
            }
            ;

        } catch (IOException e) {
            System.out.println(e.getLocalizedMessage());
        }
    }
}

public static void main(String[] args) {
    processCommand(args);
}