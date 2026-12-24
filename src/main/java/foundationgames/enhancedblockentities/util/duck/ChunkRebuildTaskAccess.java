package foundationgames.enhancedblockentities.util.duck;

import java.util.ArrayList;
import java.util.List;

public interface ChunkRebuildTaskAccess {
    Runnable enhanced_bes$getTaskAfterRebuild();

    void enhanced_bes$setTaskAfterRebuild(Runnable task);

    default void enhanced_bes$appendTaskAfterRebuild(Runnable task) {
        var existing = this.enhanced_bes$getTaskAfterRebuild();
        if (existing == null) {
            this.enhanced_bes$setTaskAfterRebuild(task);
        } else if (existing instanceof TaskChain chain) {
            chain.tasks.add(task);
        } else {
            var chain = new TaskChain(existing);
            chain.tasks.add(task);
            this.enhanced_bes$setTaskAfterRebuild(chain);
        }
    }

    default void enhanced_bes$runAfterRebuildTask() {
        var task = this.enhanced_bes$getTaskAfterRebuild();

        if (task != null) {
            this.enhanced_bes$setTaskAfterRebuild(null);
            task.run();
        }
    }

    final class TaskChain implements Runnable {
        private final List<Runnable> tasks = new ArrayList<>();

        private TaskChain(Runnable first) {
            this.tasks.add(first);
        }

        @Override
        public void run() {
            for (int i = 0; i < this.tasks.size(); i++) {
                this.tasks.get(i).run();
            }
        }
    }
}
