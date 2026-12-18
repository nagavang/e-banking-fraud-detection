package org.poo.cb;

/**
 * Invoker of the Command pattern. Parses one input line, finds the command
 * and runs it. Error handling lives here once, instead of a try/catch copied
 * into every command as in the original project.
 */
final class CommandInvoker {
    private final CommandRegistry registry;
    private final BankContext context;

    CommandInvoker(CommandRegistry registry, BankContext context) {
        this.registry = registry;
        this.context = context;
    }

    void run(String line) {
        if (line == null || line.isBlank()) {
            return; // the original crashed on an empty last line
        }
        String[] args = line.trim().split(" ");
        Command command = args.length < 2 ? null : registry.find(args[0] + " " + args[1]);
        if (command == null) {
            System.out.println("Command not found");
            return;
        }
        try {
            command.execute(args, context);
        } catch (Exceptions e) {
            // Expected business error: print the message the specification asks for.
            System.out.println(e.getMessage().strip());
        } catch (RuntimeException e) {
            System.out.println("Error: " + String.valueOf(e.getMessage()).strip());
        }
    }
}
