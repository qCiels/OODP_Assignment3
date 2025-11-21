package SmartHomeSystem;
import java.util.ArrayList;
import java.util.List;

// ===================== Receivers (given base system) =====================

class Light {
    public void turnOn() { System.out.println("Light is ON"); }
    public void turnOff() { System.out.println("Light is OFF"); }
}

class AirConditioner {
    public void turnOn() { System.out.println("AC is ON"); }
    public void turnOff() { System.out.println("AC is OFF"); }
}

class DoorLock {
    public void lock() { System.out.println("Door is Locked"); }
    public void unlock() { System.out.println("Door is Unlocked"); }
}

class MusicPlayer {
    public void play() { System.out.println("Music is Playing"); }
    public void stop() { System.out.println("Music Stopped"); }
}

// ===================== Command Abstraction =====================

/**
 * Generic command abstraction for smart home operations.
 */
interface Command {
    void execute();
    void undo();
}

// ===================== Command History (Undo / Redo) =====================

/**
 * Stores the sequence of executed commands and supports back/forward navigation.
 */
class CommandStorage {
    private final List<Command> history = new ArrayList<>();
    private int cursor = -1; // points to the last executed command in history

    public void record(Command command) {
        // If we are not at the end, remove all commands ahead of cursor
        if (cursor < history.size() - 1) {
            for (int i = history.size() - 1; i > cursor; i--) {
                history.remove(i);
            }
        }
        history.add(command);
        cursor = history.size() - 1;
    }

    /**
     * Move one step back in history and return the command to undo, or null if none.
     */
    public Command stepBack() {
        if (cursor < 0) {
            return null;
        }
        Command cmd = history.get(cursor);
        cursor--;
        return cmd;
    }

    /**
     * Move one step forward in history and return the command to redo, or null if none.
     */
    public Command stepForward() {
        if (cursor + 1 >= history.size()) {
            return null;
        }
        cursor++;
        return history.get(cursor);
    }
}

// ===================== Invoker =====================

/**
 * Central controller that triggers commands and manages history.
 */
class SmartHomeInvoker {
    private final CommandStorage log = new CommandStorage();

    /**
     * Execute a command, then record it in history.
     */
    public void submit(Command command) {
        command.execute();
        log.record(command);
    }

    /**
     * Undo the last executed command if available.
     */
    public void undoLast() {
        Command cmd = log.stepBack();
        if (cmd != null) {
            cmd.undo();
        } else {
            System.out.println("[HomeConsole] Nothing to undo.");
        }
    }

    /**
     * Redo the last undone command if available.
     */
    public void redoLast() {
        Command cmd = log.stepForward();
        if (cmd != null) {
            cmd.execute();
        } else {
            System.out.println("[HomeConsole] Nothing to redo.");
        }
    }
}

// ===================== Scheduler =====================

/**
 * Executes a command after a simulated delay.
 */
class Scheduler {
    public void runLater(Command command, int delayMillis) {
        Thread t = new Thread(() -> {
            try {
                Thread.sleep(delayMillis);
                command.execute();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });
        t.start();
    }
}

// ===================== Macro Command =====================

/**
 * Represents a routine composed of multiple commands.
 */
class MacroCommand implements Command {
    private final List<Command> steps = new ArrayList<>();

    public void addStep(Command cmd) {
        steps.add(cmd);
    }

    public void removeStep(Command cmd) {
        steps.remove(cmd);
    }

    @Override
    public void execute() {
        for (Command cmd : steps) {
            cmd.execute();
        }
    }

    @Override
    public void undo() {
        for (int i = steps.size() - 1; i >= 0; i--) {
            steps.get(i).undo();
        }
    }
}

// ===================== Concrete Commands =====================

// ---- Light Commands ----

class LightOnAction implements Command {
    private final Light light;

    public LightOnAction(Light light) {
        this.light = light;
    }

    @Override
    public void execute() {
        light.turnOn();
    }

    @Override
    public void undo() {
        light.turnOff();
    }
}

class LightOffAction implements Command {
    private final Light light;

    public LightOffAction(Light light) {
        this.light = light;
    }

    @Override
    public void execute() {
        light.turnOff();
    }

    @Override
    public void undo() {
        light.turnOn();
    }
}

// ---- AirConditioner Commands ----

class AcOnAction implements Command {
    private final AirConditioner ac;

    public AcOnAction(AirConditioner ac) {
        this.ac = ac;
    }

    @Override
    public void execute() {
        ac.turnOn();
    }

    @Override
    public void undo() {
        ac.turnOff();
    }
}

class AcStopAction implements Command {
    private final AirConditioner ac;

    public AcStopAction(AirConditioner ac) {
        this.ac = ac;
    }

    @Override
    public void execute() {
        ac.turnOff();
    }

    @Override
    public void undo() {
        ac.turnOn();
    }
}

// ---- DoorLock Commands ----

class LockDoorAction implements Command {
    private final DoorLock lock;

    public LockDoorAction(DoorLock lock) {
        this.lock = lock;
    }

    @Override
    public void execute() {
        lock.lock();
    }

    @Override
    public void undo() {
        lock.unlock();
    }
}

class UnlockDoorAction implements Command {
    private final DoorLock lock;

    public UnlockDoorAction(DoorLock lock) {
        this.lock = lock;
    }

    @Override
    public void execute() {
        lock.unlock();
    }

    @Override
    public void undo() {
        lock.lock();
    }
}

// ---- MusicPlayer Commands ----

class PlayMusicCommand implements Command {
    private final MusicPlayer player;

    public PlayMusicCommand(MusicPlayer player) {
        this.player = player;
    }

    @Override
    public void execute() {
        player.play();
    }

    @Override
    public void undo() {
        player.stop();
    }
}

class StopMusicCommand implements Command {
    private final MusicPlayer player;

    public StopMusicCommand(MusicPlayer player) {
        this.player = player;
    }

    @Override
    public void execute() {
        player.stop();
    }

    @Override
    public void undo() {
        player.play();
    }
}

// ===================== Client / Demo =====================

public class SmartHomeController {
    public static void main(String[] args) {
        // Receivers
        Light livingRoomLight = new Light();
        AirConditioner mainAc = new AirConditioner();
        DoorLock frontDoor = new DoorLock();
        MusicPlayer stereo = new MusicPlayer();

        // Concrete commands
        Command lightOn = new LightOnAction(livingRoomLight);
        Command lightOff = new LightOffAction(livingRoomLight);

        Command acOn = new AcOnAction(mainAc);
        Command acOff = new AcStopAction(mainAc);

        Command doorUnlock = new UnlockDoorAction(frontDoor);
        Command doorLock = new LockDoorAction(frontDoor);

        Command musicPlay = new PlayMusicCommand(stereo);
        Command musicStop = new StopMusicCommand(stereo);

        // Invoker
        SmartHomeInvoker console = new SmartHomeInvoker();

        // Basic execution and undo/redo
        console.submit(lightOn);
        console.submit(acOn);
        console.submit(doorUnlock);
        console.submit(musicPlay);

        System.out.println("--- Undo two actions ---");
        console.undoLast(); // undo musicPlay
        console.undoLast(); // undo doorUnlock

        System.out.println("--- Redo one action ---");
        console.redoLast(); // redo doorUnlock

        // Macro routine (e.g., Night routine)
        MacroCommand nightRoutine = new MacroCommand();
        nightRoutine.addStep(lightOff);
        nightRoutine.addStep(acOff);
        nightRoutine.addStep(doorLock);
        nightRoutine.addStep(musicStop);

        System.out.println("--- Execute Night Routine ---");
        console.submit(nightRoutine);

        System.out.println("--- Undo Night Routine ---");
        console.undoLast(); // undo the whole routine (internally undoes each step)

        // Scheduler example
        Scheduler timer = new Scheduler();
        System.out.println("--- Scheduling AC ON after delay ---");
        timer.runLater(acOn, 2000); // 2-second delay (runs on separate thread)
    }
}
