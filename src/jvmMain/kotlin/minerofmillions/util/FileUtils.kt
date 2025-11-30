package minerofmillions.util

import java.io.File

fun Iterable<File>.deleteAll() = forEach(File::delete)
fun Iterable<File>.deleteAllRecursively() = forEach(File::deleteRecursively)

fun Array<File>.deleteAll() = forEach(File::delete)
fun Array<File>.deleteAllRecursively() = forEach(File::deleteRecursively)

fun File.resolve(vararg relatives: String) = relatives.fold(this) { acc, s -> acc.resolve(relative = s) }
fun File.resolve(vararg relatives: File) = relatives.fold(this) { acc, s -> acc.resolve(relative = s) }
