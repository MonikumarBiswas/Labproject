package com.ebookmanagement.pattern.command;

import com.ebookmanagement.pattern.singleton.AuditLogger;
import org.springframework.stereotype.Component;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * ============================================================
 * DESIGN PATTERN: COMMAND (the invoker)
 * ============================================================
 * The invoker runs commands without knowing their details, and
 * keeps a history stack so the last action can be undone.
 *
 * It also uses the SINGLETON AuditLogger to record each action,
 * showing two patterns cooperating.
 *
 * Note: history is kept per-invoker. Because this is a Spring
 * singleton bean, it provides a simple app-level "undo last
 * collection change" for demonstration purposes.
 * ============================================================
 */
@Component
public class CollectionCommandInvoker {

    // Stack of executed commands per user; key is user email, value is the deque.
    private final java.util.Map<String, java.util.Deque<Command>> historyPerUser = new java.util.concurrent.ConcurrentHashMap<>();

    /** Runs a command and remembers it so it can be undone later. */
    public void run(String userEmail, Command command) {
        command.execute();
        historyPerUser.computeIfAbsent(userEmail, k -> new java.util.ArrayDeque<>()).push(command);
        AuditLogger.getInstance().log(command.describe());
    }

    /** Undoes the most recent command for the specified user, if any. */
    public boolean undoLast(String userEmail) {
        java.util.Deque<Command> history = historyPerUser.get(userEmail);
        if (history == null || history.isEmpty()) {
            return false;
        }
        Command last = history.pop();
        last.undo();
        AuditLogger.getInstance().log("UNDO: " + last.describe());
        return true;
    }

    public boolean hasHistory(String userEmail) {
        java.util.Deque<Command> history = historyPerUser.get(userEmail);
        return history != null && !history.isEmpty();
    }
}
