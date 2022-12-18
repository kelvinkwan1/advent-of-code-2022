package day18

import Day
import Lines
import kotlin.math.abs

class Day18 : Day() {
    override fun part1(input: Lines): Any {
        val cubes = input.map { it.split(",").map(String::toInt).let { (x, y, z) -> Cube(x, y, z) } }
        val xy = mutableMapOf<Pair<Int, Int>, MutableList<Int>>()
        val yz = mutableMapOf<Pair<Int, Int>, MutableList<Int>>()
        val xz = mutableMapOf<Pair<Int, Int>, MutableList<Int>>()

        cubes.forEach {
            xy.getOrPut(it.xy()) { mutableListOf() }.add(it.z)
            yz.getOrPut(it.yz()) { mutableListOf() }.add(it.x)
            xz.getOrPut(it.xz()) { mutableListOf() }.add(it.y)
        }

        var touching = 0
        touching += xy.map { (_, queue) ->
            queue.sorted().windowed(2, 1).map { if (it[1] - it[0] == 1) 1 else 0 }.sum()
        }.sum()
        touching += yz.map { (_, queue) ->
            queue.sorted().windowed(2, 1).map { if (it[1] - it[0] == 1) 1 else 0 }.sum()
        }.sum()
        touching += xz.map { (_, queue) ->
            queue.sorted().windowed(2, 1).map { if (it[1] - it[0] == 1) 1 else 0 }.sum()
        }.sum()
        return 6 * cubes.size - 2 * touching
    }

    override fun part2(input: Lines): Any {
        val cubes = input.map { it.split(",").map(String::toInt).let { (x, y, z) -> Cube(x, y, z) } }.toMutableList()
        val xy = mutableMapOf<Pair<Int, Int>, MutableList<Int>>()
        val yz = mutableMapOf<Pair<Int, Int>, MutableList<Int>>()
        val xz = mutableMapOf<Pair<Int, Int>, MutableList<Int>>()

        cubes.forEach {
            xy.getOrPut(it.xy()) { mutableListOf() }.add(it.z)
            yz.getOrPut(it.yz()) { mutableListOf() }.add(it.x)
            xz.getOrPut(it.xz()) { mutableListOf() }.add(it.y)
        }

        val trappedCubes = mutableSetOf<Cube>()

        val minX = cubes.minOf { it.x }
        val minY = cubes.minOf { it.y }
        val minZ = cubes.minOf { it.z }
        val maxX = cubes.maxOf { it.x }
        val maxY = cubes.maxOf { it.y }
        val maxZ = cubes.maxOf { it.z }

        for (x in minX + 1 until maxX) {
            for (y in minY + 1 until maxY) {
                for (z in minZ + 1 until maxZ) {
                    val cube = Cube(x, y, z)
                    if (cubes.contains(cube)) {
                        continue
                    }
                    // check xy
                    println("checking z=$z for in xy ${xy.get(x to y)?.sorted()}")
                    val zIndex = xy.get(x to y)?.sorted()?.indexOfFirst { it > z } ?: continue
                    val z1 = xy.get(x to y)?.get(zIndex - 1)!!
                    val z2 = xy.get(x to y)?.get(zIndex)!!
                    val dz = z2 - z1 - 1 // delta
                    val zs = (z1 + 1 until z2).toList()

                    if (
                    // check xy
                        (xy.get(x to y)?.containsAll(listOf(z1, z1 + dz + 1)) == true) &&
                        (xy.get(x - dz to y)?.containsAll(zs) == true) &&
                        (xy.get(x + dz to y)?.containsAll(zs) == true) &&
                        (xy.get(x to y - dz)?.containsAll(zs) == true) &&
                        (xy.get(x to y + dz)?.containsAll(zs) == true)
                    ) {
                        // continue
                    } else {
                        continue
                    }

                    // check yz
                    val xIndex = yz.get(y to z)?.sorted()?.indexOfFirst { it > x } ?: continue
                    val x1 = yz.get(y to z)?.get(xIndex - 1)!!
                    val x2 = yz.get(y to z)?.get(xIndex)!!
                    val dx = x2 - x1 - 1 // delta
                    val xs = (x1 + 1 until x2).toList()
                    if (
                        (yz.get(y to z)?.containsAll(listOf(x1, x1 + dx + 1)) == true) &&
                        (yz.get(y - dx to z)?.containsAll(xs) == true) &&
                        (yz.get(y + dx to z)?.containsAll(xs) == true) &&
                        (yz.get(y to z - dx)?.containsAll(xs) == true) &&
                        (yz.get(y to z + dx)?.containsAll(xs) == true)
                    )  {
                        // continue
                    } else {
                        continue
                    }

                    // check xz
                    val yIndex = xz.get(x to z)?.sorted()?.indexOfFirst { it > y } ?: continue
                    val y1 = yz.get(x to z)?.get(yIndex - 1)!!
                    val y2 = yz.get(x to z)?.get(yIndex)!!
                    val dy = y2 - y1 - 1 // delta
                    val ys = (y1 + 1 until y2).toList()
                    if (
                        (yz.get(x to z)?.containsAll(listOf(y1, y1 + dy + 1)) == true) &&
                        (yz.get(x - dy to z)?.containsAll(ys) == true) &&
                        (yz.get(x + dy to z)?.containsAll(ys) == true) &&
                        (yz.get(x to z - dy)?.containsAll(ys) == true) &&
                        (yz.get(x to z + dy)?.containsAll(ys) == true)
                    )  {
                        // continue
                    } else {
                        continue
                    }
                    println("ADDING CUBE")
                    trappedCubes.add(cube)
                }
            }
        }

        println("After first pass: cubes $trappedCubes")


        xy.forEach { (surface, queue) ->
            queue.sorted().windowed(2, 1).forEach { (z1, z2) ->
                val d = z2 - z1 - 1 // delta
                val x = surface.first
                val y = surface.second
                val zs = (z1 + 1 until z2).toList()
                if (
                    (xy.get(x to y)?.containsAll(listOf(z1, z1 + d + 1)) == true) &&
                    (xy.get(x - d to y)?.containsAll(zs) == true) &&
                    (xy.get(x + d to y)?.containsAll(zs) == true) &&
                    (xy.get(x to y - d)?.containsAll(zs) == true) &&
                    (xy.get(x to y + d)?.containsAll(zs) == true)
                ) {
                    trappedCubes.addAll(zs.map { Cube(x, y, it) })
                }
            }
        }


        yz.forEach { (surface, queue) ->
            queue.sorted().windowed(2, 1).forEach { (x1, x2) ->
                val d = x2 - x1 - 1 // delta
                val y = surface.first
                val z = surface.second
                val xs = (x1 + 1 until x2).toList()
                if (
                    (yz.get(y to z)?.containsAll(listOf(x1, x1 + d + 1)) == true) &&
                    (yz.get(y - d to z)?.containsAll(xs) == true) &&
                    (yz.get(y + d to z)?.containsAll(xs) == true) &&
                    (yz.get(y to z - d)?.containsAll(xs) == true) &&
                    (yz.get(y to z + d)?.containsAll(xs) == true)
                ) {
                    trappedCubes.addAll(xs.map { Cube(it, y, z) })
                }
            }
        }

        xz.forEach { (surface, queue) ->
            queue.sorted().windowed(2, 1).forEach { (y1, y2) ->
                val d = y2 - y1 - 1 // delta
                val x = surface.first
                val z = surface.second
                val ys = (y1 + 1 until y2).toList()
                if (
                    (yz.get(x to z)?.containsAll(listOf(y1, y1 + d + 1)) == true) &&
                    (yz.get(x - d to z)?.containsAll(ys) == true) &&
                    (yz.get(x + d to z)?.containsAll(ys) == true) &&
                    (yz.get(x to z - d)?.containsAll(ys) == true) &&
                    (yz.get(x to z + d)?.containsAll(ys) == true)
                ) {
                    trappedCubes.addAll(ys.map { Cube(x, it, z) })
                }
            }
        }

        xz.clear()
        yz.clear()
        xz.clear()

// fill cubes

        println("intercept ${cubes.intersect(trappedCubes)}")

        println(cubes.size)
        cubes.addAll(trappedCubes)
        println(cubes.size)

        cubes.forEach {
            xy.getOrPut(it.xy()) { mutableListOf() }.add(it.z)
            yz.getOrPut(it.yz()) { mutableListOf() }.add(it.x)
            xz.getOrPut(it.xz()) { mutableListOf() }.add(it.y)
        }

        var touching = 0
        touching += xy.map { (_, queue) ->
            queue.sorted().windowed(2, 1).map { if (it[1] - it[0] == 1) 1 else 0 }.sum()
        }.sum()
        touching += yz.map { (_, queue) ->
            queue.sorted().windowed(2, 1).map { if (it[1] - it[0] == 1) 1 else 0 }.sum()
        }.sum()
        touching += xz.map { (_, queue) ->
            queue.sorted().windowed(2, 1).map { if (it[1] - it[0] == 1) 1 else 0 }.sum()
        }.sum()

        println(trappedCubes)
        return 6 * cubes.size - 2 * touching
    }

    data class Cube(val x: Int, val y: Int, val z: Int) {
        fun xy() = x to y
        fun yz() = y to z
        fun xz() = x to z
    }
}

private fun Pair<Int, Int>.delta() = abs(first - second)