package io.github.mef45.aisling.model

enum class ListMode {
    EDIT,
    SHOPPING;

    companion object {
        val DEFAULT = EDIT

        fun fromName(name: String?): ListMode {
            return entries.find { it.name == name } ?: DEFAULT
        }
    }
}
