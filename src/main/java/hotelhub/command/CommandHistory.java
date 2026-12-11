package hotelhub.command;

import java.math.*;
import java.time.*;
import java.util.*;
import hotelhub.notification.AuditTrail;
import hotelhub.error.HotelException;
public final class CommandHistory {
    private final Deque<Command> undoStack=new ArrayDeque<>(),redoStack=new ArrayDeque<>(); private final AuditTrail audit;
    public CommandHistory(AuditTrail audit) { this.audit=audit; }
    public void execute(Command command) { command.execute(); undoStack.push(command); redoStack.clear(); audit.record("EXECUTE "+command.name()); }
    public void undo() { if(undoStack.isEmpty()) throw new HotelException("Nothing to undo"); Command c=undoStack.peek(); try { c.undo(); } catch(HotelException e) { audit.record("UNDO REFUSED "+c.name()+": "+e.getMessage()); throw e; } undoStack.pop(); redoStack.push(c); audit.record("UNDO "+c.name()); }
    public void redo() { if(redoStack.isEmpty()) throw new HotelException("Nothing to redo"); Command c=redoStack.peek(); c.execute(); redoStack.pop(); undoStack.push(c); audit.record("REDO "+c.name()); }
    public void clearRedo() { redoStack.clear(); }
}
