package hotelhub.command;

import java.math.*;
import java.time.*;
import java.util.*;
public interface Command { void execute(); void undo(); default String name() { return getClass().getSimpleName(); } }
