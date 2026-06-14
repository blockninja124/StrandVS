package com.blockninja.strand_vs

import java.util.LinkedList
import java.util.Queue

object TickScheduler {
    private val queue = LinkedList<Task>()

    fun schedule(delay: Int, run: Runnable) {
        queue.add(Task(run, delay))
    }

    fun onServerTick() {
        val iterator = queue.iterator()

        while (iterator.hasNext()) {
            val task = iterator.next()
            task.timeTillTrigger--

            if (task.timeTillTrigger <= 0) {
                task.run.run()
                iterator.remove()
            }
        }
    }

    data class Task(
        val run: Runnable,
        var timeTillTrigger: Int
    )
}