public class CliArgumentParser {
    public SystemConfig parseArgs(String[] args) {
        SystemConfig config = new SystemConfig();
        if (args == null) return config;

        for (int i = 0; i < args.length; i++) {
            switch (args[i]) {
                case "--input":
                case "-i":
                    if (i + 1 < args.length) config.setInputFilePath(args[++i]);
                    break;
                case "--output":
                case "-o":
                    if (i + 1 < args.length) config.setAlertOutputPath(args[++i]);
                    break;
                case "--threads":
                case "-t":
                    if (i + 1 < args.length) {
                        config.setWorkerThreadCount(Integer.parseInt(args[++i]));
                    }
                    break;
                case "--autoblock":
                    config.setEnableAutoBlock(true);
                    break;
                case "--no-dashboard":
                    config.setEnableConsoleDashboard(false);
                    break;
                default:
                    break;
            }
        }
        return config;
    }

    public void printUsage() {
        System.out.println("Usage: java MainApp [--input <file>] [--output <file>] [--threads <n>] [--autoblock]");
    }
}