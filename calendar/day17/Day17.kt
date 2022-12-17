package day17

import Day
import Lines

class Day17 : Day() {
    override fun part1(input: Lines): Any {
        val tetris = Tetris(input.single())
        return tetris.runUntil(2022) + 1
    }

    override fun part2(input: Lines): Any {
        val tetris = Tetris(input.single())
        return tetris.runUntilWithLargeInput(6000).also { tetris.visualize() }
    }

    class Tetris(val input: String) {
        var rockCount = 0
        var currentShape: Shape = Shape.FIVE(0)
        val floor = listOf(0, -1, 1, -1, 2, -1, 3, -1, 4, -1, 5, -1, 6, -1).asRocks()
        val restedRocks = mutableSetOf<Rock>().apply { addAll(floor) }

        fun getHighestY(): Int {
            return restedRocks.maxOf { it.y }//highestRocks.maxOf { it.y }
        }

        fun visualize() {
            val maxY = getHighestY()
            for (y in maxY downTo 0) {
                for (x in 0..6) {
                    print(
                        if (restedRocks.contains(Rock(x, y))) {
                            if (currentShape.rocks.contains(Rock(x, y))) {
                                "@"
                            } else {
                                "#"
                            }
                        } else {
                            "."
                        }
                    )
                }
//                print(" $y")
                println()
            }
        }

        fun runUntil(endingRock: Int): Int {
            currentShape = generateNextShape()
            rockCount++

            var directions = input.toList()
            var index = 0
            var direction = directions[0]
            while (true) {
                // push
                val dx = if (direction == '<') -1 else 1
                if (
                    currentShape.rocks.none { it.x + dx < 0 || it.x + dx > 6 } && // cannot move into wall
                    (currentShape.rocks.map { it.copy(x = it.x + dx) } intersect restedRocks).isEmpty() // cannot move into other rocks
                ) {
                    // valid move. update rocks position
                    currentShape.rocks.forEach { it.x = it.x + dx }
                }

                // down & check collision
                val dy = -1
                if ((currentShape.rocks.map { it.copy(y = it.y + dy) } intersect restedRocks).isNotEmpty()) {
                    // collide
                    restedRocks.addAll(currentShape.rocks)
                    if (rockCount >= endingRock) {
                        return getHighestY()
                    }
                    currentShape = generateNextShape()
                    rockCount++
                } else {
                    // valid move. update rocks position
                    currentShape.rocks.forEach { it.y = it.y + dy }
                }
                index = (index + 1) % directions.size
                direction = directions[index]
            }
        }


        fun runUntilWithLargeInput(endingRock: Long): Int {
            currentShape = generateNextShape()
            rockCount++

            // find repeat pattern

            var directions = input.toList()
            var index = 0
            var direction = directions[0]
            while (true) {
                // push
                val dx = if (direction == '<') -1 else 1
                if (
                    currentShape.rocks.none { it.x + dx < 0 || it.x + dx > 6 } && // cannot move into wall
                    (currentShape.rocks.map { it.copy(x = it.x + dx) } intersect restedRocks).isEmpty() // cannot move into other rocks
                ) {
                    // valid move. update rocks position
                    currentShape.rocks.forEach { it.x = it.x + dx }
                }

                // down & check collision
                val dy = -1
                if ((currentShape.rocks.map { it.copy(y = it.y + dy) } intersect restedRocks).isNotEmpty()) {
                    // collide
                    restedRocks.addAll(currentShape.rocks)

                    // After resting rocks. Check if the current rested rocks have same pattern
                    // TODO: there is a pattern after some y. but not sure how to extract that imformation
                    if (checkPattern()) {
                        visualize()
                        return 0
                    }

                    if (rockCount >= endingRock) {
                        return getHighestY()
                    }

                    currentShape = generateNextShape()
                    rockCount++
                } else {
                    // valid move. update rocks position
                    currentShape.rocks.forEach { it.y = it.y + dy }
                }
                index = (index + 1) % directions.size
                direction = directions[index]
            }
        }

        fun checkPattern(): Boolean {
            val height = getHighestY() + 1
            if (height % 2 != 0) {
                return false
            }
            val adjustedTopHalf = restedRocks.filter { it.y >= height / 2 }.map { it.copy(y = it.y - height / 2) }
            val bottomHalf = restedRocks.filter { it.y < height / 2 }
            if (adjustedTopHalf == bottomHalf) {
                return true
            } else {
                return false
            }
        }

        fun generateNextShape(): Shape {
            val nextY = getHighestY() + 4
            return when (currentShape) {
                is Shape.ONE -> Shape.TWO(nextY)
                is Shape.TWO -> Shape.THREE(nextY)
                is Shape.THREE -> Shape.FOUR(nextY)
                is Shape.FOUR -> Shape.FIVE(nextY)
                is Shape.FIVE -> Shape.ONE(nextY)
            }
        }
    }


    sealed class Shape(open val y: Int, val rocks: List<Rock>) {
        class ONE(y: Int) : Shape(y, listOf(2, 0, 3, 0, 4, 0, 5, 0).asRocks())
        class TWO(y: Int) : Shape(y, listOf(2, 1, 3, 1, 3, 0, 3, 2, 4, 1).asRocks())
        class THREE(y: Int) : Shape(y, listOf(2, 0, 3, 0, 4, 0, 4, 1, 4, 2).asRocks())
        class FOUR(y: Int) : Shape(y, listOf(2, 0, 2, 1, 2, 2, 2, 3).asRocks())
        class FIVE(y: Int) : Shape(y, listOf(2, 0, 3, 0, 2, 1, 3, 1).asRocks())

        init {
            rocks.forEach { it.y += y }
        }
    }

    data class Rock(var x: Int, var y: Int)

}

private fun List<Int>.asRocks(): List<Day17.Rock> = this.windowed(2, 2).map { Day17.Rock(it[0], it[1]) }