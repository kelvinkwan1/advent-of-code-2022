package day16

import Day
import Lines

class Day16 : Day() {
    override fun part1(input: Lines): Any {
        val volcano = Volcano(input)
//        volcano.valves.values.forEach {
//            println(it)
//        }
        volcano.createBranches(volcano.valves.get("AA")!!, listOf("AA"), 30)
            .forEach {
                println(it)
            }
//        return 0
        return volcano.simulate()
    }

    override fun part2(input: Lines): Any {
        TODO("Not yet solved")
    }

    data class Valve(val name: String) {
        var connections = emptyList<String>()
        var rate = 0
        var opened = false

        override fun toString(): String {
            return "name:$name, connection:${connections}, rate:$rate"
        }

        override fun equals(other: Any?): Boolean {
            return other is Valve && name == other.name
        }

        /** Returns the valve and the minutes to get there. */
        fun getMostRewardValve(minutes: Int): Pair<Valve, ValveReport> {
            return this to ValveReport(0, 0)
        }
//            // find all branches
//            val branches = mutableListOf<List<Valve>>()
//            for (value in connections) {
//                val branch = mutableListOf<Valve>()
//                val visited = mutableSetOf<Valve>()
//                var currentValve = this
//                branch.add(currentValve)
//                visited.add(currentValve)
//
//                currentValve = value
//                branch.add(currentValve)
//                visited.add(currentValve)
//
//                while ()
//
//                    for (value in currentValve.connections) {
//                        if (value !in branch) {
//                            currentValve = value
//                            branch.add(currentValve)
//                            visited.add(currentValve)
//
//
//                        }
//                    }
//
//
//            }


//            // breadth first search of valves and calculate the pressure release until the end once opened.
//            val queue: ArrayDeque<Valve> = ArrayDeque(connection.toMutableList())
//            val visited = mutableMapOf<Valve, ValveReport>()
//
//            var minuteToValve = 0
//            while (queue.isNotEmpty()) {
//                minuteToValve += 1
//                repeat(queue.size) {
//                    val valve = queue.removeFirst()
//                    val timeSpent = minuteToValve + minuteToOpen
//                    val reward = if (valve.opened) 0 else maxOf(0, minutes - timeSpent) * valve.rate
//                    visited.put(valve, ValveReport(reward, timeSpent))
//                    valve.connection.forEach { adjacent ->
//                        if (adjacent !in visited.keys) {
//                            queue += adjacent
//                        }
//                    }
//                }
//            }
//            val entry = visited.entries.maxBy { it.value.reward }
//            return entry.key to entry.value
//        }

        fun findMostRewardValve(minutes: Int, valves: List<Valve>): Pair<Valve, ValveReport> {
            var minuteToValve = 0
            return valves.map { valve ->
                minuteToValve += 1
                val timeSpent = minuteToValve + minuteToOpen
                val reward = if (valve.opened) 0 else maxOf(0, minutes - timeSpent) * valve.rate
                valve to ValveReport(reward, timeSpent)
            }.maxBy { it.second.reward }
        }

        companion object {
            val minuteToOpen = 1
        }
    }

    data class ValveReport(val reward: Int, val timeToSpend: Int)

    class Volcano(input: Lines) {
        val regex = """Valve ([A-Z]*) has flow rate=(\d+); tunnels? leads? to valves? ([A-Z, ]*)""".toRegex()
        val valves = mutableMapOf<String, Valve>()

        init {
            for (line in input) {
                println(line)
                regex.matchEntire(line)?.also { println(it) }?.groupValues?.let { (_, name, rate, connections) ->
                    val valve = valves.getOrPut(name) { Valve(name) }
                    valve.rate = rate.toInt()
                    valve.connections = connections.split(", ")
                } ?: error("parse error")
            }
        }


        fun createBranches(valve: Valve, visited: List<String>, minutes: Int): List<List<String>> {
            val branches = mutableListOf<List<String>>()
            valve.connections.forEach { adjacent ->
                if (adjacent !in visited) {
                    val newVisited = visited.toMutableList().apply { add(adjacent) }
                    val adjValve = valves.get(adjacent) ?: error("no valve found")
                    // if adjacent's all connections are visited, it means this is the end of the branch
                    if ((adjValve.connections intersect visited).size == adjValve.connections.size) { // || minutes <= 0) {
                            println("adjacent: ${adjacent}")
                            println("adjacent.connections: ${valves.get(adjacent)!!.connections}")
                            println("visited: ${visited}")
                            println("")
                        branches.add(newVisited.toList())
                    } else {
                        branches.addAll(createBranches(valves.get(adjacent)!!, newVisited.toList(), minutes - 1))
                    }
                }
            }
            return branches.toList()
        }

        fun getNextValve(valve: Valve, minutes: Int): Pair<Valve, Int> {
            val branches = createBranches(valve, listOf(valve.name), 30)
            var maxReward = 0
            var maxRewardValve: Valve = valve
            var timeToValve = 0
            for (branch in branches) {
                println("Checking branch: $branch")
                // Compare [opening ith now then opening j-th] vs [opening j-th first then come back to open i-th]
                for (i in branch.indices) {
                    for (j in i + 1 until branch.size) {
                        val valveAtI = valves[branch[i]] ?: error("not found")
                        val valveAtJ = valves[branch[j]] ?: error("not found")
                        val minutesToJ = j - i
                        val minutesAtJ = minutes - minutesToJ

                        if (!valveAtI.opened) {
                            // open i-th on the way
                            var minutesAfterOpeningI = minutes - i - 1
                            val pressureReleasedAtI = valveAtI.rate * maxOf(0, minutesAfterOpeningI)
                            val pressureReleasedAtJ = if (valveAtJ.opened) {
                                0
                            } else {
                                valveAtJ.rate * maxOf(0, minutesAfterOpeningI - minutesToJ - 1)
                            }
                            val reward = pressureReleasedAtI + pressureReleasedAtJ
//                            println("on the way from ${valveAtI.name} to ${valveAtJ.name} pressureReleasedAtI=$reward")
                            if (reward > maxReward) {
                                maxReward = reward
                                maxRewardValve = valveAtI
                                timeToValve = i
                                println("on the way from ${valveAtI.name} to ${valveAtJ.name} pressureReleasedAtI=$reward")
                                println("Setting current maxValve to ${maxRewardValve.name} timeToValve=$timeToValve, maxReward=$maxReward")
                            }
                        }

                        if (!valveAtJ.opened) {
                            // open i-th on the way back
                            var minutesAfterOpeningJ = minutes - minutesToJ - 1
                            val pressureReleasedAtJ = valveAtJ.rate * maxOf(0, minutesAfterOpeningJ)
                            val pressureReleasedAtI = if (valveAtI.opened) {
                                0
                            } else {
                                valveAtI.rate * maxOf(0, minutesAfterOpeningJ - minutesToJ - 1)
                            }
                            val reward = pressureReleasedAtI + pressureReleasedAtJ
//                            println("on the way back from ${valveAtI.name} to ${valveAtJ.name} pressureReleasedAtI=$reward")
                            if (reward > maxReward) {
                                maxReward = reward
                                maxRewardValve = valveAtJ
                                timeToValve = j
                                println("on the way back from ${valveAtI.name} to ${valveAtJ.name} pressureReleasedAtI=$reward")
                                println("Setting current maxValve to ${maxRewardValve.name} timeToValve=$timeToValve, maxReward=$maxReward")
                            }
                        }
//                        println("---")
                    }
                }
            }
            return maxRewardValve to timeToValve
        }

        fun simulate(): Int {
            var minutes = 30
            val startValve = valves.get("AA") ?: error("Cannot find start valve")
            var pressureReleased = 0
            val visited = mutableListOf<String>()

            val debug = mutableListOf<String>()
            var (valve, timeToValve) = getNextValve(startValve, minutes)
            while (minutes > 0) {
                // Go and open
                require(!valve.opened) // make sure this is not already open.
                minutes = minutes - timeToValve - 1
                pressureReleased += valve.rate * maxOf(0, minutes)
                valve.opened = true
                visited.add(valve.name)
                println("minutes:$minutes At ${valve} and opened. Gained ${valve.rate * maxOf(0, minutes)}")
                debug.add("minutes:$minutes At ${valve} and opened. Gained ${valve.rate * maxOf(0, minutes)}")
                val (nextValve, timeToNextValve) = getNextValve(valve, minutes)
                if (valve == nextValve && nextValve.opened) {
                    println("No need to advance")
                    break
                } else {
                    valve = nextValve
                    timeToValve = timeToNextValve
                }
            }
            println(visited)
            debug.forEach { println(it) }
            return pressureReleased


//            branches.forEach { branch ->
//                val (valve, valveReport) = startValve.findMostRewardValve(minutes, branch)
//                println("branch: ${branch.map { it.name }}: valve: $valve $valveReport")
//            }

//
//            while (minutes > 0 && valveReport.timeToSpend > 0) {
//                println("current minute: $minutes, pressure=$pressureReleased, currentValve=$currentValve, valveReport=$valveReport")
//                pressureReleased += valveReport.reward
//                minutes -= valveReport.timeToSpend
//                currentValve.copy(opened = true)
//                currentValve.getMostRewardValve(minutes).let {
//                    currentValve = it.first
//                    valveReport = it.second
//                }
//            }
//            println("current minute: $minutes, pressure=$pressureReleased")
//            return pressureReleased
        }
    }
}