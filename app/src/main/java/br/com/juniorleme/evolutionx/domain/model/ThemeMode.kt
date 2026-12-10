package br.com.juniorleme.evolutionx.domain.model

/** Preferência de tema escolhida em Configurações. */
enum class ThemeMode(val storageKey: String) {
    SYSTEM("system"),
    LIGHT("light"),
    DARK("dark"),
    ;

    companion object {
        /** Valores ausentes ou desconhecidos caem em [SYSTEM]. */
        fun fromStorageKey(key: String?): ThemeMode =
            entries.firstOrNull { it.storageKey == key } ?: SYSTEM
    }
}
