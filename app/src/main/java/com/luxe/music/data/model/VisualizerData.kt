package com.luxe.music.data.model

data class VisualizerData(
    val levels: IntArray
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is VisualizerData) return false
        return levels.contentEquals(other.levels)
    }

    override fun hashCode(): Int = levels.contentHashCode()
}