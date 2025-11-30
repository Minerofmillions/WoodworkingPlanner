package minerofmillions.util

import kotlin.math.pow
import kotlin.math.roundToLong

fun Double.round(places: Int): Double = 10.0.pow(places).let {
    times(it).roundToLong() / it
}